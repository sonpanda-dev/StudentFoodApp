package com.example.studentfood.feature.student.nearby

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.core.location.LocationUtils
import com.example.studentfood.data.remote.datasource.RestaurantRemoteDataSource
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.domain.model.user.University
import com.example.studentfood.domain.repository.common.CategoryRepository
import com.example.studentfood.domain.repository.common.UniversityRepository
import com.example.studentfood.domain.usecase.place.PlaceUseCases
import com.example.studentfood.feature.place.PlaceUiMapper
import com.example.studentfood.feature.place.PlaceUiState
import com.example.studentfood.feature.place.place_detail.PlaceOpenStatus
import com.google.android.gms.maps.model.LatLng
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.asFlow
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * ViewModel quản lý trạng thái bản đồ, bộ lọc và danh sách địa điểm của màn hình Lân cận.
 */
@HiltViewModel
class NearbyViewModel @Inject constructor(
    private val placeUseCases: PlaceUseCases?,
    private val categoryRepository: CategoryRepository?,
    private val universityRepository: UniversityRepository?,
    private val restaurantRemoteDataSource: RestaurantRemoteDataSource?
) : ViewModel() {

    private var loadPlacesJob: Job? = null

    private val _uiState = MutableStateFlow(NearbyUiState())
    val uiState: StateFlow<NearbyUiState> = _uiState.asStateFlow()

    init {
        loadCategories()
        loadUniversities()
    }

    var savedSheetSnap: NearbySheetSnap = NearbySheetSnap.HALF

    val userLocation: LatLng?
        get() = _uiState.value.userLocation

    // ===================== MAP & LOCATION STATE =====================

    fun updateCurrentAddress(address: String?) {
        val cleaned = address?.trim().orEmpty()
        if (cleaned.isEmpty()) return
        _uiState.update { state ->
            if (state.currentAddress == cleaned) state else state.copy(currentAddress = cleaned)
        }
    }

    fun updateUserLocation(latLng: LatLng?) {
        _uiState.update { state ->
            val updated = state.copy(userLocation = latLng)
            updated.copy(filteredPlaces = computeFilteredPlaces(updated))
        }
    }

    fun updateLocatingState(isLocating: Boolean) {
        _uiState.update { state ->
            if (state.isLocating == isLocating) state else state.copy(isLocating = isLocating)
        }
    }

    fun animateToLocation(latLng: LatLng?) {
        if (latLng == null) return
        _uiState.update { it.copy(animateCameraTo = latLng) }
    }

    fun moveCamera(latLng: LatLng?) {
        if (latLng == null) return
        _uiState.update { it.copy(moveCameraTo = latLng) }
    }

    fun clearCameraCommands() {
        _uiState.update { state ->
            if (state.animateCameraTo == null && state.moveCameraTo == null) {
                state
            } else {
                state.copy(animateCameraTo = null, moveCameraTo = null)
            }
        }
    }

    // ===================== FILTERS =====================

    fun selectCategory(categoryId: String?) {
        _uiState.update { state ->
            if (state.selectedCategoryId == categoryId) {
                state
            } else {
                val updated = state.copy(selectedCategoryId = categoryId)
                updated.copy(filteredPlaces = computeFilteredPlaces(updated))
            }
        }
    }

    /**
     * Kiểm tra Place có khớp danh mục đang chọn (dùng cho marker manager trên bản đồ).
     */
    fun matchesSelectedCategory(place: Place?): Boolean {
        val state = _uiState.value
        val category = state.categories.firstOrNull { it.categoryId == state.selectedCategoryId }
        return PlaceUiMapper.matchesBackendCategory(
            place,
            state.selectedCategoryId,
            category?.categoryName
        )
    }

    private fun loadCategories() {
        val repo = categoryRepository ?: return
        viewModelScope.launch {
            try {
                val categories = withContext(Dispatchers.IO) {
                    repo.getActive().await()
                }
                val sorted = categories
                    .filter { it.isActive }
                    .sortedBy { it.sortOrder }
                _uiState.update { state ->
                    val updated = state.copy(categories = sorted)
                    updated.copy(filteredPlaces = computeFilteredPlaces(updated))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                Log.w(TAG, "Error loading categories: ${throwable.message}")
            }
        }
    }

    // ===================== CAMPUS MODE =====================

    /**
     * Tải danh sách trường đại học đang hoạt động từ backend (fallback cache local).
     */
    private fun loadUniversities() {
        val repo = universityRepository ?: return
        viewModelScope.launch {
            try {
                val universities = withContext(Dispatchers.IO) {
                    repo.getAllActiveUniversities().await()
                }
                val sorted = universities.orEmpty()
                    .filter { it.isActive }
                    .sortedBy { it.shortName?.takeIf { s -> s.isNotBlank() } ?: it.name.orEmpty() }
                _uiState.update { it.copy(universities = sorted) }
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                Log.w(TAG, "Error loading universities, try cache: ${throwable.message}")
                try {
                    val cached = withContext(Dispatchers.IO) {
                        repo.getCachedUniversities().await()
                    }
                    _uiState.update {
                        it.copy(universities = cached.orEmpty().filter { u -> u.isActive })
                    }
                } catch (ce: CancellationException) {
                    throw ce
                } catch (_: Exception) {
                    Log.w(TAG, "Error loading cached universities")
                }
            }
        }
    }

    /**
     * Chọn trường để xem quán ăn quanh trường (Campus Mode).
     * Truyền null để quay về vị trí hiện tại của người dùng.
     */
    fun selectUniversity(university: University?) {
        if (university == null) {
            exitCampusMode()
            return
        }
        _uiState.update { state ->
            val updated = state.copy(selectedUniversity = university)
            updated.copy(filteredPlaces = computeFilteredPlaces(updated))
        }
        val lat = university.latitude
        val lng = university.longitude
        if (lat != null && lng != null && (lat != 0.0 || lng != 0.0)) {
            animateToLocation(LatLng(lat, lng))
            loadNearbyPlaces(lat, lng, CAMPUS_SEARCH_RADIUS_METERS, true)
        }
    }

    /**
     * Thoát Campus Mode: quay về danh sách quán quanh vị trí hiện tại.
     */
    fun exitCampusMode() {
        val loc = _uiState.value.userLocation
        _uiState.update { state ->
            val updated = state.copy(selectedUniversity = null)
            updated.copy(filteredPlaces = computeFilteredPlaces(updated))
        }
        if (loc != null) {
            loadNearbyPlaces(loc.latitude, loc.longitude, DEFAULT_SEARCH_RADIUS_METERS, true)
        }
    }

    // ===================== FILTERS =====================

    fun selectBudget(maxPriceVnd: Int?) {
        _uiState.update { state ->
            val updated = state.copy(budgetMaxPrice = maxPriceVnd)
            updated.copy(filteredPlaces = computeFilteredPlaces(updated))
        }
    }

    fun toggleDistanceUnder500m() {
        _uiState.update { state ->
            val updated = state.copy(distanceUnder500m = !state.distanceUnder500m)
            updated.copy(filteredPlaces = computeFilteredPlaces(updated))
        }
    }

    fun toggleOpenNow() {
        _uiState.update { state ->
            val updated = state.copy(openNow = !state.openNow)
            updated.copy(filteredPlaces = computeFilteredPlaces(updated))
        }
    }

    fun toggleOpenAfter22h() {
        _uiState.update { state ->
            val updated = state.copy(openAfter22h = !state.openAfter22h)
            updated.copy(filteredPlaces = computeFilteredPlaces(updated))
        }
    }

    fun toggleHighRating() {
        _uiState.update { state ->
            val updated = state.copy(highRating = !state.highRating)
            updated.copy(filteredPlaces = computeFilteredPlaces(updated))
        }
    }

    fun toggleStreetFoodOnly() {
        _uiState.update { state ->
            val updated = state.copy(streetFoodOnly = !state.streetFoodOnly)
            updated.copy(filteredPlaces = computeFilteredPlaces(updated))
        }
    }

    fun toggleStudentDeal() {
        _uiState.update { state ->
            val updated = state.copy(hasStudentDeal = !state.hasStudentDeal)
            updated.copy(filteredPlaces = computeFilteredPlaces(updated))
        }
    }

    fun toggleGroupFriendly() {
        _uiState.update { state ->
            val updated = state.copy(groupFriendlyOnly = !state.groupFriendlyOnly)
            updated.copy(filteredPlaces = computeFilteredPlaces(updated))
        }
    }

    fun toggleStudyFriendly() {
        _uiState.update { state ->
            val updated = state.copy(studyFriendlyOnly = !state.studyFriendlyOnly)
            updated.copy(filteredPlaces = computeFilteredPlaces(updated))
        }
    }

    fun toggleSortMode() {
        _uiState.update { state ->
            val next = if (state.sortMode == NearbySortMode.DISTANCE) {
                NearbySortMode.RATING
            } else {
                NearbySortMode.DISTANCE
            }
            val updated = state.copy(sortMode = next)
            updated.copy(filteredPlaces = computeFilteredPlaces(updated))
        }
    }

    fun resetFilters() {
        _uiState.update { state ->
            val updated = state.copy(
                selectedCategoryId = null,
                budgetMaxPrice = null,
                distanceUnder500m = false,
                openNow = false,
                openAfter22h = false,
                highRating = false,
                streetFoodOnly = false,
                hasStudentDeal = false,
                groupFriendlyOnly = false,
                studyFriendlyOnly = false,
                sortMode = NearbySortMode.DISTANCE
            )
            updated.copy(filteredPlaces = computeFilteredPlaces(updated))
        }
    }

    // ===================== PLACES DATA SYNC =====================

    fun syncPlacesFromSharedState(placeUiState: PlaceUiState?, isLoading: Boolean) {
        // Campus Mode dùng nguồn dữ liệu riêng quanh trường, không ghi đè bằng state dùng chung
        if (_uiState.value.isCampusMode) return
        val source = collectSourcePlaces(placeUiState)
        _uiState.update { state ->
            val updated = state.copy(
                sourcePlaces = source,
                isLoading = isLoading
            )
            updated.copy(filteredPlaces = computeFilteredPlaces(updated))
        }
    }

    fun loadNearbyPlaces(lat: Double, lng: Double, radiusMeters: Int, forceRefresh: Boolean) {
        if (placeUseCases == null) {
            Log.w(TAG, "PlaceUseCases is null - not injected")
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        loadPlacesJob?.cancel()
        loadPlacesJob = viewModelScope.launch {
            try {
                placeUseCases.getNearbyPlaces(lat, lng, radiusMeters, forceRefresh)
                    .asFlow()
                    .flowOn(Dispatchers.IO)
                    .collect { places ->
                        val nonNullPlaces = places?.filterNotNull().orEmpty()
                        _uiState.update { state ->
                            val updated = state.copy(
                                sourcePlaces = nonNullPlaces,
                                isLoading = false,
                                errorMessage = null
                            )
                            updated.copy(filteredPlaces = computeFilteredPlaces(updated))
                        }
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                Log.e(TAG, "Error loading places: ${throwable.message}")
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = throwable.message ?: "Không thể tải danh sách địa điểm"
                    )
                }
            }
        }
    }

    // ===================== QUICK INFO SHEET =====================

    fun showQuickInfo(place: Place) {
        _uiState.update { it.copy(selectedPlace = place) }
    }

    fun dismissQuickInfo() {
        _uiState.update { state ->
            if (state.selectedPlace == null) state else state.copy(selectedPlace = null)
        }
    }

    fun clearError() {
        _uiState.update { state ->
            if (state.errorMessage == null) state else state.copy(errorMessage = null)
        }
    }

    fun clearActionMessage() {
        _uiState.update { state ->
            if (state.actionMessage == null) state else state.copy(actionMessage = null)
        }
    }

    // ===================== STREET FOOD PIN & LIVE STATUS (HƯỚNG A) =====================

    fun pinStreetFoodSpot(
        payload: StreetFoodPinPayload,
        onSuccess: (Place) -> Unit = {}
    ) {
        val remote = restaurantRemoteDataSource
        if (remote == null) {
            _uiState.update { it.copy(errorMessage = "Không thể kết nối máy chủ để ghim quán") }
            return
        }
        _uiState.update { it.copy(isPinningStreetSpot = true, errorMessage = null) }

        val body = hashMapOf<String, Any>(
            "name" to payload.name,
            "spotType" to payload.spotType,
            "landmarkHint" to payload.landmarkHint,
            "address" to payload.address,
            "timeSlots" to payload.timeSlots,
            "openingHours" to payload.openingHours,
            "minPrice" to payload.minPrice,
            "maxPrice" to payload.maxPrice,
            "cuisine" to payload.cuisine,
            "latitude" to payload.latitude,
            "longitude" to payload.longitude
        )
        _uiState.value.selectedUniversity?.id?.takeIf { it.isNotBlank() }?.let { uniId ->
            body["universityId"] = uniId
        }

        viewModelScope.launch {
            try {
                val savedPlace = withContext(Dispatchers.IO) {
                    remote.pinStreetFoodSpot(body).await()
                }
                _uiState.update { state ->
                    state.copy(
                        isPinningStreetSpot = false,
                        actionMessage = "Đã gửi yêu cầu thêm quán! Chờ Admin duyệt để hiển thị lên bản đồ."
                    )
                }
                onSuccess(savedPlace)
            } catch (e: CancellationException) {
                throw e
            } catch (err: Exception) {
                Log.e(TAG, "Error pinning street-food spot: ${err.message}")
                _uiState.update {
                    it.copy(
                        isPinningStreetSpot = false,
                        errorMessage = err.message ?: "Không thể ghim quán vỉa hè. Vui lòng đăng nhập lại."
                    )
                }
            }
        }
    }

    fun reportLiveStatus(place: Place, status: String) {
        val placeId = place.placeId ?: return
        val remote = restaurantRemoteDataSource ?: return
        if (_uiState.value.isReportingLiveStatus) return

        _uiState.update { it.copy(isReportingLiveStatus = true, errorMessage = null) }

        viewModelScope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    remote.reportLiveStatus(placeId, status).await()
                }
                val updatedLiveStatus = result["liveStatus"]?.toString() ?: status
                val updatedAt = result["liveStatusUpdatedAt"]?.toString()
                val reporter = result["liveStatusReporterName"]?.toString() ?: "Sinh viên"
                val isOpen = (result["isOpenNow"] as? Boolean) ?: (updatedLiveStatus == "SELLING_NOW")

                fun patch(p: Place): Place {
                    if (p.placeId != placeId) return p
                    val copy = Place(p)
                    copy.liveStatus = updatedLiveStatus
                    copy.liveStatusUpdatedAt = updatedAt
                    copy.liveStatusReporterName = reporter
                    copy.isActive = isOpen || updatedLiveStatus != "CLOSED_TODAY"
                    return copy
                }

                val statusLabel = when (updatedLiveStatus) {
                    "SELLING_NOW" -> "Đang bán"
                    "SOLD_OUT" -> "Sắp hết hàng"
                    "CLOSED_TODAY" -> "Hôm nay nghỉ"
                    else -> updatedLiveStatus
                }

                _uiState.update { state ->
                    val updatedSources = state.sourcePlaces.map(::patch)
                    val updatedSelected = state.selectedPlace?.let(::patch)
                    val nextState = state.copy(
                        sourcePlaces = updatedSources,
                        selectedPlace = updatedSelected,
                        isReportingLiveStatus = false,
                        actionMessage = "Đã báo \"$statusLabel\" (+3 điểm thưởng)"
                    )
                    nextState.copy(filteredPlaces = computeFilteredPlaces(nextState))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (err: Exception) {
                Log.e(TAG, "Error reporting live status: ${err.message}")
                _uiState.update {
                    it.copy(
                        isReportingLiveStatus = false,
                        errorMessage = err.message ?: "Không thể cập nhật trạng thái quán"
                    )
                }
            }
        }
    }

    // ===================== INTERNAL FILTER ENGINE =====================

    private fun collectSourcePlaces(placeUiState: PlaceUiState?): List<Place> {
        if (placeUiState == null) return emptyList()
        if (!placeUiState.allPlaces.isNullOrEmpty()) {
            return placeUiState.allPlaces.filterNotNull()
        }
        val merged = LinkedHashMap<String, Place>()
        appendUniquePlaces(merged, placeUiState.restaurant)
        appendUniquePlaces(merged, placeUiState.cafe)
        appendUniquePlaces(merged, placeUiState.fastFood)
        appendUniquePlaces(merged, placeUiState.markets)
        return merged.values.toList()
    }

    private fun appendUniquePlaces(
        target: MutableMap<String, Place>,
        list: List<Place?>?
    ) {
        if (list == null) return
        for (place in list) {
            val id = place?.placeId ?: continue
            if (!target.containsKey(id)) {
                target[id] = place
            }
        }
    }

    private fun computeFilteredPlaces(state: NearbyUiState): List<Place> {
        // Điểm tham chiếu khoảng cách: ưu tiên tọa độ trường khi ở Campus Mode
        val refLat: Double
        val refLng: Double
        val uni = state.selectedUniversity
        if (uni != null && uni.hasCoordinates()) {
            refLat = uni.latitude!!
            refLng = uni.longitude!!
        } else {
            refLat = state.userLocation?.latitude ?: 0.0
            refLng = state.userLocation?.longitude ?: 0.0
        }
        val hasLocation = refLat != 0.0 || refLng != 0.0

        val filtered = state.sourcePlaces.filter { place ->
            // Hướng A: Lọc bỏ siêu thị / chợ / cửa hàng tiện lợi (kể cả bản ghi cache cũ)
            if (place.type == Place.PlaceType.SUPERMARKET ||
                place.type == Place.PlaceType.MARKET ||
                place.type == Place.PlaceType.CONVENIENCE
            ) {
                return@filter false
            }
            val category = state.categories.firstOrNull { it.categoryId == state.selectedCategoryId }
            if (!PlaceUiMapper.matchesBackendCategory(
                    place,
                    state.selectedCategoryId,
                    category?.categoryName
                )
            ) {
                return@filter false
            }
            val budget = state.budgetMaxPrice
            if (budget != null && !PlaceUiMapper.matchesBudget(place, budget)) {
                return@filter false
            }
            if (state.distanceUnder500m && hasLocation) {
                val lat = place.lat
                val lon = place.lon
                if (lat != null && lon != null &&
                    LocationUtils.calculateDistance(refLat, refLng, lat, lon) > 0.5
                ) {
                    return@filter false
                }
            }
            if (state.openNow) {
                val status = PlaceOpenStatus.fromPlace(place)
                if (status.type != PlaceOpenStatus.Type.OPEN &&
                    status.type != PlaceOpenStatus.Type.CLOSING_SOON &&
                    status.type != PlaceOpenStatus.Type.CLOSING_IN_MINUTES
                ) {
                    return@filter false
                }
            }
            if (state.openAfter22h && !PlaceUiMapper.closesAfter22h(place)) {
                return@filter false
            }
            if (state.highRating && place.rating < 4.0f) {
                return@filter false
            }
            if (state.streetFoodOnly && !place.isStreetSpot) {
                return@filter false
            }
            if (state.hasStudentDeal && !PlaceUiMapper.hasStudentDeal(place)) {
                return@filter false
            }
            if (state.groupFriendlyOnly && !PlaceUiMapper.isGroupFriendly(place)) {
                return@filter false
            }
            if (state.studyFriendlyOnly && !PlaceUiMapper.isStudyFriendly(place)) {
                return@filter false
            }
            true
        }

        return when (state.sortMode) {
            NearbySortMode.RATING -> filtered.sortedWith(
                compareByDescending<Place> { it.rating }
                    .thenByDescending { it.totalReviews }
            )
            NearbySortMode.DISTANCE -> {
                if (!hasLocation) {
                    filtered.sortedByDescending { it.rating }
                } else {
                    filtered.sortedBy { place ->
                        val lat = place.lat
                        val lon = place.lon
                        if (lat != null && lon != null) {
                            LocationUtils.calculateDistance(refLat, refLng, lat, lon)
                        } else {
                            Double.MAX_VALUE
                        }
                    }
                }
            }
        }
    }

    companion object {
        private const val TAG = "NearbyViewModel"
        private const val DEFAULT_SEARCH_RADIUS_METERS = 1500
        private const val CAMPUS_SEARCH_RADIUS_METERS = 1200
    }
}
