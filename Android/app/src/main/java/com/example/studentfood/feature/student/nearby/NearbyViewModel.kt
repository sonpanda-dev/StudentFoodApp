package com.example.studentfood.feature.student.nearby

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.core.location.LocationUtils
import com.example.studentfood.data.remote.api.MenuApiService
import com.example.studentfood.data.remote.datasource.RestaurantRemoteDataSource
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.domain.model.user.University
import com.example.studentfood.domain.repository.common.CategoryRepository
import com.example.studentfood.domain.repository.common.UniversityRepository
import com.example.studentfood.domain.repository.review.ReviewRepository
import com.example.studentfood.domain.usecase.place.PlaceUseCases
import com.example.studentfood.feature.place.PlaceUiMapper
import com.example.studentfood.feature.place.PlaceUiState
import org.maplibre.android.geometry.LatLng
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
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
import kotlin.math.roundToInt
import kotlin.math.roundToLong

/**
 * ViewModel quản lý trạng thái bản đồ, bộ lọc và danh sách địa điểm của màn hình Lân cận.
 */
@HiltViewModel
class NearbyViewModel @Inject constructor(
    private val placeUseCases: PlaceUseCases?,
    private val categoryRepository: CategoryRepository?,
    private val universityRepository: UniversityRepository?,
    private val restaurantRemoteDataSource: RestaurantRemoteDataSource?,
    private val menuApiService: MenuApiService?,
    private val reviewRepository: ReviewRepository?
) : ViewModel() {

    private var loadPlacesJob: Job? = null
    private var previewJob: Job? = null
    private val previewCache = HashMap<String, NearbyPlacePreviewUi>()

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
            applyComputedState(state.copy(userLocation = latLng))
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
            val radiusMeters = (_uiState.value.radiusKm * 1000.0).roundToInt().coerceAtLeast(CAMPUS_SEARCH_RADIUS_METERS)
            loadNearbyPlaces(lat, lng, radiusMeters, true)
        }
    }

    /**
     * Thoát Campus Mode: quay về danh sách quán quanh vị trí hiện tại.
     */
    fun exitCampusMode() {
        val loc = _uiState.value.userLocation
        _uiState.update { state ->
            applyComputedState(state.copy(selectedUniversity = null))
        }
        if (loc != null) {
            val radiusMeters = (_uiState.value.radiusKm * 1000.0).roundToInt().coerceAtLeast(DEFAULT_SEARCH_RADIUS_METERS)
            loadNearbyPlaces(loc.latitude, loc.longitude, radiusMeters, true)
        }
    }

    // ===================== FILTERS =====================

    fun selectRadius(radiusKm: Double) {
        val clamped = radiusKm.coerceIn(0.5, 5.0)
        _uiState.update { state ->
            applyComputedState(
                state.copy(
                    radiusKm = clamped,
                    distanceUnder500m = clamped <= 0.5
                )
            )
        }
        val state = _uiState.value
        val anchor = resolveActiveAnchor(state)
        if (anchor != null) {
            val meters = (clamped * 1000.0).roundToInt().coerceAtLeast(1500)
            loadNearbyPlaces(anchor.latitude, anchor.longitude, meters, false)
        }
    }

    fun selectBudgetOption(optionId: String) {
        _uiState.update { state ->
            val nextId = if (state.budgetOptionId == optionId && optionId != "ALL") "ALL" else optionId
            val legacyMax = NearbyMapHelpers.BUDGET_OPTIONS.firstOrNull { it.id == nextId }?.maxPriceVnd
            applyComputedState(
                state.copy(
                    budgetOptionId = nextId,
                    budgetMaxPrice = if (nextId == "ALL") null else legacyMax
                )
            )
        }
    }

    fun selectBudget(maxPriceVnd: Int?) {
        val mappedId = when (maxPriceVnd) {
            20_000 -> "UNDER_20K"
            30_000, 35_000 -> "20_35K"
            50_000 -> "35_50K"
            else -> "ALL"
        }
        _uiState.update { state ->
            applyComputedState(
                state.copy(
                    budgetOptionId = mappedId,
                    budgetMaxPrice = maxPriceVnd
                )
            )
        }
    }

    fun toggleDistanceUnder500m() {
        val next = !_uiState.value.distanceUnder500m
        selectRadius(if (next) 0.5 else 2.0)
    }

    fun toggleOpenNow() {
        _uiState.update { state ->
            applyComputedState(state.copy(openNow = !state.openNow))
        }
    }

    fun toggleOpenAfter22h() {
        _uiState.update { state ->
            applyComputedState(state.copy(openAfter22h = !state.openAfter22h))
        }
    }

    fun toggleHighRating() {
        _uiState.update { state ->
            applyComputedState(state.copy(highRating = !state.highRating))
        }
    }

    fun toggleStreetFoodOnly() {
        _uiState.update { state ->
            applyComputedState(state.copy(streetFoodOnly = !state.streetFoodOnly))
        }
    }

    fun toggleStudentDeal() {
        _uiState.update { state ->
            applyComputedState(state.copy(hasStudentDeal = !state.hasStudentDeal))
        }
    }

    fun toggleGroupFriendly() {
        _uiState.update { state ->
            applyComputedState(state.copy(groupFriendlyOnly = !state.groupFriendlyOnly))
        }
    }

    fun toggleStudyFriendly() {
        _uiState.update { state ->
            applyComputedState(state.copy(studyFriendlyOnly = !state.studyFriendlyOnly))
        }
    }

    fun toggleSortMode() {
        _uiState.update { state ->
            val next = when (state.sortMode) {
                NearbySortMode.DISTANCE -> NearbySortMode.RATING
                NearbySortMode.RATING -> NearbySortMode.PRICE_ASC
                NearbySortMode.PRICE_ASC -> NearbySortMode.DISTANCE
            }
            applyComputedState(state.copy(sortMode = next))
        }
    }

    fun resetFilters() {
        _uiState.update { state ->
            applyComputedState(
                state.copy(
                    selectedCategoryId = null,
                    budgetOptionId = "ALL",
                    budgetMaxPrice = null,
                    radiusKm = 2.0,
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
            )
        }
    }

    // ===================== PLACES DATA SYNC =====================

    fun syncPlacesFromSharedState(placeUiState: PlaceUiState?, isLoading: Boolean) {
        // Campus Mode dùng nguồn dữ liệu riêng quanh trường, không ghi đè bằng state dùng chung
        if (_uiState.value.isCampusMode) return
        val source = collectSourcePlaces(placeUiState)
        _uiState.update { state ->
            applyComputedState(
                state.copy(
                    sourcePlaces = source,
                    isLoading = isLoading
                )
            )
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
                            applyComputedState(
                                state.copy(
                                    sourcePlaces = nonNullPlaces,
                                    isLoading = false,
                                    errorMessage = null
                                )
                            )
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

    // ===================== QUICK INFO SHEET + INSTANT MAP PREVIEW =====================

    fun showQuickInfo(place: Place) {
        val placeId = place.placeId
        val cached = placeId?.let { previewCache[it] }
        val fallbackAvg = NearbyMapHelpers.resolveEffectiveAveragePriceVnd(place)

        _uiState.update {
            it.copy(
                selectedPlace = place,
                selectedPlacePreview = cached ?: NearbyPlacePreviewUi(
                    placeId = placeId.orEmpty(),
                    avgPriceVnd = fallbackAvg
                ),
                isPreviewLoading = cached == null && !placeId.isNullOrBlank() && !placeId.startsWith("osm_")
            )
        }

        if (cached != null || placeId.isNullOrBlank() || placeId.startsWith("osm_")) {
            return
        }

        previewJob?.cancel()
        previewJob = viewModelScope.launch {
            val loaded = withContext(Dispatchers.IO) {
                fetchInstantPlacePreview(place, placeId)
            }
            previewCache[placeId] = loaded
            _uiState.update { state ->
                if (state.selectedPlace?.placeId == placeId) {
                    state.copy(selectedPlacePreview = loaded, isPreviewLoading = false)
                } else {
                    state
                }
            }
        }
    }

    fun dismissQuickInfo() {
        previewJob?.cancel()
        _uiState.update { state ->
            if (state.selectedPlace == null) {
                state
            } else {
                state.copy(
                    selectedPlace = null,
                    selectedPlacePreview = null,
                    isPreviewLoading = false
                )
            }
        }
    }

    private suspend fun fetchInstantPlacePreview(place: Place, placeId: String): NearbyPlacePreviewUi =
        coroutineScope {
            val menuDeferred = async {
                runCatching {
                    val api = menuApiService ?: return@runCatching emptyList<NearbyFeaturedDishUi>()
                    val res = api.getRestaurantMenu(placeId, false).await()
                    val data = res?.getData() ?: return@runCatching emptyList<NearbyFeaturedDishUi>()
                    parseFeaturedDishesFromMenuMap(data)
                }.getOrDefault(emptyList())
            }

            val reviewsDeferred = async {
                runCatching {
                    val repo = reviewRepository ?: return@runCatching Pair(emptyList<NearbyReviewSnippetUi>(), null as Long?)
                    val pkg = repo.getReviewData(placeId, 0, 0).await()
                    val list = pkg?.reviews.orEmpty()
                    val snippets = list.take(3).map { rv ->
                        val firstImg = rv.images.orEmpty().firstNotNullOfOrNull { img ->
                            img?.url?.takeIf { it.isNotBlank() } ?: img?.getImageValue()?.takeIf { it.isNotBlank() }
                        }
                        NearbyReviewSnippetUi(
                            reviewId = rv.reviewId ?: System.identityHashCode(rv).toString(),
                            authorName = rv.authorName?.takeIf { it.isNotBlank() } ?: "Sinh viên",
                            authorUniversity = rv.authorUniversity?.takeIf { it.isNotBlank() },
                            rating = rv.rating,
                            spentAmountVnd = rv.spentAmount?.takeIf { it > 0L },
                            portionRating = rv.portionRating?.takeIf { it > 0f },
                            diningMode = rv.diningMode?.takeIf { it.isNotBlank() },
                            content = rv.reviewText?.trim().orEmpty(),
                            photoUrl = firstImg,
                            isVerifiedCheckin = rv.isVerifiedCheckin
                        )
                    }
                    val avgSpent = pkg?.avgSpentAmount?.takeIf { it > 0L }
                        ?: list.mapNotNull { it.spentAmount?.takeIf { v -> v > 0L } }
                            .takeIf { it.isNotEmpty() }
                            ?.average()
                            ?.roundToLong()
                    Pair(snippets, avgSpent)
                }.getOrDefault(Pair(emptyList(), null))
            }

            val dishes = menuDeferred.await()
            val (reviews, avgSpentFromReviews) = reviewsDeferred.await()

            val dishPrices = dishes.mapNotNull { it.priceVnd?.takeIf { p -> p > 0L } }
            val avgPrice = when {
                dishPrices.isNotEmpty() -> dishPrices.average().roundToLong()
                else -> NearbyMapHelpers.resolveEffectiveAveragePriceVnd(place)
            }

            val photos = LinkedHashSet<String>()
            dishes.forEach { d -> d.photoUrl?.takeIf { it.isNotBlank() }?.let(photos::add) }
            reviews.forEach { r -> r.photoUrl?.takeIf { it.isNotBlank() }?.let(photos::add) }
            PlaceUiMapper.getAvatarUrl(place)?.takeIf { it.isNotBlank() }?.let(photos::add)
            place.images.orEmpty().forEach { img ->
                val url = img?.url?.takeIf { it.isNotBlank() } ?: img?.getImageValue()?.takeIf { it.isNotBlank() }
                if (url != null) photos.add(url)
            }

            NearbyPlacePreviewUi(
                placeId = placeId,
                avgPriceVnd = avgPrice,
                avgSpentFromReviewsVnd = avgSpentFromReviews,
                featuredDishes = dishes.take(6),
                foodPhotos = photos.take(8).toList(),
                recentReviews = reviews
            )
        }

    @Suppress("UNCHECKED_CAST")
    private fun parseFeaturedDishesFromMenuMap(data: Map<String, Any?>): List<NearbyFeaturedDishUi> {
        val rawItems = ArrayList<Map<String, Any?>>()
        val categories = data["categories"] as? List<*>
        categories?.forEach { catObj ->
            val catMap = catObj as? Map<*, *> ?: return@forEach
            val items = catMap["items"] as? List<*> ?: return@forEach
            items.forEach { itemObj ->
                (itemObj as? Map<String, Any?>)?.let(rawItems::add)
            }
        }
        val uncategorized = data["uncategorizedItems"] as? List<*>
        uncategorized?.forEach { itemObj ->
            (itemObj as? Map<String, Any?>)?.let(rawItems::add)
        }

        return rawItems.mapNotNull { m ->
            val name = (m["name"] ?: m["itemName"])?.toString()?.trim()?.takeIf { it.isNotBlank() }
                ?: return@mapNotNull null
            val id = (m["itemId"] ?: m["id"])?.toString()?.takeIf { it.isNotBlank() } ?: name
            val price = (m["price"] as? Number)?.toDouble()?.roundToLong()?.takeIf { it > 0L }
            val photo = (m["imageUrl"] ?: m["photoUrl"])?.toString()?.trim()?.takeIf { it.isNotBlank() }
            val isSig = (m["isSignature"] as? Boolean) ?: (m["signature"] as? Boolean) ?: false
            val recCount = (m["recommendCount"] as? Number)?.toInt() ?: 0
            NearbyFeaturedDishUi(
                itemId = id,
                name = name,
                priceVnd = price,
                photoUrl = photo,
                isSignature = isSig,
                recommendCount = recCount
            )
        }.sortedWith(
            compareByDescending<NearbyFeaturedDishUi> { it.isSignature }
                .thenByDescending { it.recommendCount }
                .thenBy { it.priceVnd ?: Long.MAX_VALUE }
        ).take(6)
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

    private fun resolveActiveAnchor(state: NearbyUiState): LatLng? {
        val uni = state.selectedUniversity
        if (uni != null && uni.hasCoordinates()) {
            return LatLng(uni.latitude!!, uni.longitude!!)
        }
        return state.userLocation
    }

    private fun applyComputedState(state: NearbyUiState): NearbyUiState {
        val anchor = resolveActiveAnchor(state)
        val refLat = anchor?.latitude ?: 0.0
        val refLng = anchor?.longitude ?: 0.0
        val hasLocation = refLat != 0.0 || refLng != 0.0
        val effectiveRadius = if (state.distanceUnder500m) 0.5 else state.radiusKm

        val verifiedOpenCount = state.sourcePlaces.count { place ->
            if (place.type == Place.PlaceType.SUPERMARKET ||
                place.type == Place.PlaceType.MARKET ||
                place.type == Place.PlaceType.CONVENIENCE
            ) {
                return@count false
            }
            if (hasLocation) {
                val lat = place.lat
                val lon = place.lon
                if (lat != null && lon != null &&
                    LocationUtils.calculateDistance(refLat, refLng, lat, lon) > effectiveRadius
                ) {
                    return@count false
                }
            }
            val openEval = NearbyMapHelpers.evaluateReliableOpenStatus(place)
            openEval.hasReliableHours && openEval.isVerifiedOpen
        }

        return state.copy(
            filteredPlaces = computeFilteredPlaces(state),
            verifiedOpenCountInRadius = verifiedOpenCount
        )
    }

    private fun computeFilteredPlaces(state: NearbyUiState): List<Place> {
        // Điểm tham chiếu khoảng cách: ưu tiên tọa độ trường khi ở Campus Mode
        val anchor = resolveActiveAnchor(state)
        val refLat = anchor?.latitude ?: 0.0
        val refLng = anchor?.longitude ?: 0.0
        val hasLocation = refLat != 0.0 || refLng != 0.0
        val effectiveRadius = if (state.distanceUnder500m) 0.5 else state.radiusKm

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
            if (state.budgetOptionId != "ALL") {
                if (!NearbyMapHelpers.matchesBudgetOption(place, state.budgetOptionId)) {
                    return@filter false
                }
            } else {
                val legacyBudget = state.budgetMaxPrice
                if (legacyBudget != null && !PlaceUiMapper.matchesBudget(place, legacyBudget)) {
                    return@filter false
                }
            }
            if (hasLocation) {
                val lat = place.lat
                val lon = place.lon
                if (lat != null && lon != null &&
                    LocationUtils.calculateDistance(refLat, refLng, lat, lon) > effectiveRadius
                ) {
                    return@filter false
                }
            }
            if (state.openNow) {
                // Trung thực dữ liệu giờ mở cửa: chỉ giữ quán có dữ liệu tin cậy & xác nhận đang mở
                val openEval = NearbyMapHelpers.evaluateReliableOpenStatus(place)
                if (!openEval.hasReliableHours || !openEval.isVerifiedOpen) {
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
            NearbySortMode.PRICE_ASC -> filtered.sortedBy { place ->
                NearbyMapHelpers.resolveEffectiveAveragePriceVnd(place) ?: Long.MAX_VALUE
            }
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
