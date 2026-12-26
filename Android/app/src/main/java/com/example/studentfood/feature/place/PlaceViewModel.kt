package com.example.studentfood.feature.place

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.core.common.InteractionSyncManager
import com.example.studentfood.core.location.LocationUtils
import com.example.studentfood.data.repository.place.PlaceRepositoryImpl
import com.example.studentfood.data.repository.place.PlaceRepositoryImpl.SyncStatus
import com.example.studentfood.domain.model.place.Category
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.domain.model.place.Place.PlaceType
import com.example.studentfood.domain.repository.common.CategoryRepository
import com.example.studentfood.domain.repository.place.PlaceRepository
import com.example.studentfood.domain.usecase.place.FilterAndSortNearbyPlacesUseCase
import com.example.studentfood.domain.usecase.place.PlaceUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.math.max
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.asFlow
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext

@HiltViewModel
class PlaceViewModel @Inject constructor(
    private val placeUseCases: PlaceUseCases,
    private val placeRepository: PlaceRepository,
    private val filterAndSortUseCase: FilterAndSortNearbyPlacesUseCase,
    private val categoryRepository: CategoryRepository?
) : ViewModel() {

    private var activeLoadJob: Job? = null
    private val uiStateLiveData = MutableLiveData<PlaceUiState?>(PlaceUiState())
    private val allPoisLiveData = MutableLiveData<MutableList<Place?>?>()
    private val marketsLiveData = MutableLiveData<MutableList<Place?>?>()
    private val vendingLiveData = MutableLiveData<MutableList<Place?>?>()
    private val cafeLiveData = MutableLiveData<MutableList<Place?>?>()
    private val fastFoodLiveData = MutableLiveData<MutableList<Place?>?>()
    private val restaurantLiveData = MutableLiveData<MutableList<Place?>?>()
    private val nearbyPlacesLiveData = MutableLiveData<MutableList<Place?>?>()
    private val topRatedPlacesLiveData = MutableLiveData<MutableList<Place?>?>()
    private val featuredPlacesLiveData = MutableLiveData<MutableList<Place?>?>()
    private val isLoading = MutableLiveData<Boolean?>(false)
    private val errorMessage = MutableLiveData<String?>()

    private val selectedFilterCategory = MutableLiveData<PlaceType?>(null)
    private val selectedCategoryId = MutableLiveData<String?>(null)
    private val categoriesLiveData = MutableLiveData<List<Category>>(emptyList())
    private val filteredPlacesLiveData = MutableLiveData<MutableList<Place?>?>(ArrayList())

    private var lastLat = 0.0
    private var lastLng = 0.0
    private var lastRequestTime: Long = 0

    @Volatile
    private var isSyncing = false

    init {
        loadCategories()
        if (placeRepository is PlaceRepositoryImpl) {
            observeSyncStatus(placeRepository)
        }
        observeCheckInSync()
        Log.d(TAG, "PlaceViewModel initialized with radius: ${DEFAULT_SEARCH_RADIUS_METERS}m")
    }

    private fun observeCheckInSync() {
        viewModelScope.launch {
            try {
                InteractionSyncManager.getInstance().observeInteractions()
                    .asFlow()
                    .collect { event ->
                        if (event?.getTargetType() == InteractionSyncManager.TargetType.PLACE &&
                            event.getActionType() == InteractionSyncManager.ActionType.CHECKIN
                        ) {
                            onPlaceCheckInSynced(event.getTargetId(), event.getNewCount())
                        }
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (err: Exception) {
                Log.w(TAG, "Check-in sync error", err)
            }
        }
    }

    private fun onPlaceCheckInSynced(placeId: String?, newCheckInCount: Int) {
        if (placeId == null) return

        val updatedAll = PlaceUiMapper.cloneWithUpdatedCheckIn(allPoisLiveData.value, placeId, newCheckInCount)
        if (updatedAll !== allPoisLiveData.value) allPoisLiveData.value = updatedAll

        val updatedMarkets = PlaceUiMapper.cloneWithUpdatedCheckIn(marketsLiveData.value, placeId, newCheckInCount)
        if (updatedMarkets !== marketsLiveData.value) marketsLiveData.value = updatedMarkets

        val updatedVending = PlaceUiMapper.cloneWithUpdatedCheckIn(vendingLiveData.value, placeId, newCheckInCount)
        if (updatedVending !== vendingLiveData.value) vendingLiveData.value = updatedVending

        val updatedCafe = PlaceUiMapper.cloneWithUpdatedCheckIn(cafeLiveData.value, placeId, newCheckInCount)
        if (updatedCafe !== cafeLiveData.value) cafeLiveData.value = updatedCafe

        val updatedFastFood = PlaceUiMapper.cloneWithUpdatedCheckIn(fastFoodLiveData.value, placeId, newCheckInCount)
        if (updatedFastFood !== fastFoodLiveData.value) fastFoodLiveData.value = updatedFastFood

        val updatedRestaurant = PlaceUiMapper.cloneWithUpdatedCheckIn(restaurantLiveData.value, placeId, newCheckInCount)
        if (updatedRestaurant !== restaurantLiveData.value) restaurantLiveData.value = updatedRestaurant

        val updatedNearby = PlaceUiMapper.cloneWithUpdatedCheckIn(nearbyPlacesLiveData.value, placeId, newCheckInCount)
        if (updatedNearby !== nearbyPlacesLiveData.value) nearbyPlacesLiveData.value = updatedNearby

        val updatedTopRated = PlaceUiMapper.cloneWithUpdatedCheckIn(topRatedPlacesLiveData.value, placeId, newCheckInCount)
        if (updatedTopRated !== topRatedPlacesLiveData.value) topRatedPlacesLiveData.value = updatedTopRated

        val updatedFeatured = PlaceUiMapper.cloneWithUpdatedCheckIn(featuredPlacesLiveData.value, placeId, newCheckInCount)
        if (updatedFeatured !== featuredPlacesLiveData.value) featuredPlacesLiveData.value = updatedFeatured

        val updatedFiltered = PlaceUiMapper.cloneWithUpdatedCheckIn(filteredPlacesLiveData.value, placeId, newCheckInCount)
        if (updatedFiltered !== filteredPlacesLiveData.value) filteredPlacesLiveData.value = updatedFiltered

        val currentState = uiStateLiveData.value
        if (currentState != null) {
            uiStateLiveData.value = PlaceUiState(
                updatedAll, updatedMarkets, updatedVending, updatedCafe,
                updatedFastFood, updatedRestaurant, updatedNearby,
                updatedTopRated, updatedFeatured,
                currentState.isLoading, currentState.errorMessage
            )
        }
    }

    private fun observeSyncStatus(source: PlaceRepositoryImpl) {
        viewModelScope.launch {
            try {
                source.observeSyncStatus()
                    .asFlow()
                    .collect { status ->
                        if (status == null) return@collect
                        isSyncing = status.state == SyncStatus.State.SYNCING
                        if (isSyncing) {
                            if (!hasAnyData()) {
                                isLoading.value = true
                            }
                        } else {
                            isLoading.value = false
                        }

                        val currentState = uiStateLiveData.value
                        if (currentState != null) {
                            uiStateLiveData.value = PlaceUiState(
                                currentState.allPlaces,
                                currentState.markets,
                                currentState.vending,
                                currentState.cafe,
                                currentState.fastFood,
                                currentState.restaurant,
                                currentState.nearbyPlaces,
                                currentState.topRatedPlaces,
                                currentState.featuredPlaces,
                                isLoading.value == true,
                                if (status.state == SyncStatus.State.ERROR) status.message else null
                            )
                        }

                        if (status.state == SyncStatus.State.ERROR && !hasAnyData()) {
                            errorMessage.value = "Lỗi kết nối. Đang hiển thị dữ liệu ngoại tuyến."
                        }
                        applyFilter()
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (err: Exception) {
                Log.e(TAG, "Sync status error", err)
            }
        }
    }

    fun onLocationChanged(lat: Double, lng: Double, forceRefresh: Boolean) {
        Log.d(TAG, "onLocationChanged: $lat, $lng force=$forceRefresh")
        loadPlaces(lat, lng, DEFAULT_SEARCH_RADIUS_METERS, forceRefresh)
    }

    fun setFilterCategory(filterType: PlaceType?) {
        this.selectedFilterCategory.value = filterType
        this.selectedCategoryId.value = null
        applyFilter()
    }

    fun setFilterCategoryId(categoryId: String?) {
        this.selectedCategoryId.value = categoryId
        this.selectedFilterCategory.value = null
        applyFilter()
    }

    private fun loadCategories() {
        val repo = categoryRepository ?: return
        viewModelScope.launch {
            try {
                val categories = withContext(Dispatchers.IO) {
                    repo.getActive().await()
                }
                categoriesLiveData.value = categories
                    .filter { it.isActive }
                    .sortedBy { it.sortOrder }
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                Log.w(TAG, "Lỗi tải danh mục: " + throwable.message)
            }
        }
    }

    fun clearError() {
        errorMessage.value = null
    }

    private fun applyFilter() {
        val all = allPoisLiveData.value
        val filter = selectedFilterCategory.value
        val loading = isLoading.value == true

        if (all.isNullOrEmpty()) {
            if (!loading) {
                filteredPlacesLiveData.value = ArrayList()
            }
            return
        }

        val result: MutableList<Place?> = if (filter == null && selectedCategoryId.value.isNullOrBlank()) {
            ArrayList(all)
        } else {
            val categoryId = selectedCategoryId.value
            if (!categoryId.isNullOrBlank()) {
                val categoryName = categoriesLiveData.value
                    ?.firstOrNull { it.categoryId == categoryId }
                    ?.categoryName
                all.filter {
                    PlaceUiMapper.matchesBackendCategory(it, categoryId, categoryName)
                }.toMutableList()
            } else {
                val chipId = PlaceFilterUtils.getChipIdForFilter(filter)
                all.filter { PlaceUiMapper.matchesNearbyCategoryChip(it, chipId) }.toMutableList()
            }
        }

        if (lastLat != 0.0 && lastLng != 0.0) {
            result.sortWith { p1, p2 ->
                val dist1 = LocationUtils.calculateDistance(lastLat, lastLng, p1?.lat ?: 0.0, p1?.lon ?: 0.0)
                val dist2 = LocationUtils.calculateDistance(lastLat, lastLng, p2?.lat ?: 0.0, p2?.lon ?: 0.0)
                val comp = dist1.compareTo(dist2)
                if (comp != 0) comp else (p1?.name.orEmpty()).compareTo(p2?.name.orEmpty(), ignoreCase = true)
            }
        }

        filteredPlacesLiveData.value = result
    }

    @JvmOverloads
    fun loadPlaces(
        lat: Double,
        lng: Double,
        radiusMeters: Int = DEFAULT_SEARCH_RADIUS_METERS,
        forceRefresh: Boolean = false
    ) {
        val now = System.currentTimeMillis()
        val debounced = (now - lastRequestTime) < DEBOUNCE_MS
        val sameSpot = isSameSpot(lat, lng)

        if (!forceRefresh && sameSpot && hasAnyData()) {
            Log.d(TAG, "Minor movement (< 500m) — re-sorting existing places with new coordinates")
            lastLat = lat
            lastLng = lng
            reSortExistingPlaces(lat, lng)
            isLoading.value = false
            return
        }

        if (!forceRefresh && debounced && sameSpot) {
            Log.d(TAG, "Skip — debounced")
            return
        }

        cancelActiveLoadJob()

        lastLat = lat
        lastLng = lng
        lastRequestTime = now

        Log.d(TAG, "loadPlaces: $lat, $lng r=$radiusMeters force=$forceRefresh")

        if (!sameSpot) {
            resetPlacesForNewLocation()
        }

        isLoading.value = true
        errorMessage.value = null

        activeLoadJob = viewModelScope.launch {
            try {
                placeUseCases.getNearbyPlaces(lat, lng, radiusMeters, forceRefresh)
                    .asFlow()
                    .flowOn(Dispatchers.IO)
                    .collect { places ->
                        val result = withContext(Dispatchers.Default) {
                            val cleanPlaces = places?.filterNotNull()?.toMutableList() ?: ArrayList()
                            val homeResult = filterAndSortUseCase.execute(cleanPlaces, lat, lng).await()
                            val catResult = filterCategories(homeResult.allPlaces?.filterNotNull(), lat, lng)
                            catResult.all = homeResult.allPlaces?.filterNotNull()?.toMutableList()
                            catResult.nearby = homeResult.nearbyPlaces?.filterNotNull()?.toMutableList()
                            catResult.topRated = homeResult.topRatedPlaces?.filterNotNull()?.toMutableList()
                            catResult.featured = homeResult.featuredPlaces?.filterNotNull()?.toMutableList()
                            catResult
                        }
                        val hasPlaces = !result.all.isNullOrEmpty()
                        if (hasPlaces || !isSyncing) {
                            isLoading.value = false
                        }
                        updateUIState(result)
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (err: Exception) {
                isLoading.value = false
                Log.e(TAG, "Load error: ${err.message}")
                errorMessage.value = err.message
                loadFromRoomFallback(lat, lng)
            }
        }
    }

    fun resetPlacesForNewLocation() {
        allPoisLiveData.value = ArrayList()
        marketsLiveData.value = ArrayList()
        vendingLiveData.value = ArrayList()
        cafeLiveData.value = ArrayList()
        fastFoodLiveData.value = ArrayList()
        restaurantLiveData.value = ArrayList()
        nearbyPlacesLiveData.value = ArrayList()
        topRatedPlacesLiveData.value = ArrayList()
        featuredPlacesLiveData.value = ArrayList()
        filteredPlacesLiveData.value = ArrayList()
        isLoading.value = true
    }

    private fun loadFromRoomFallback(lat: Double, lng: Double) {
        Log.d(TAG, "Loading from Room as fallback")
        cancelActiveLoadJob()

        activeLoadJob = viewModelScope.launch {
            try {
                val places = withContext(Dispatchers.IO) {
                    placeRepository.getAll().await()
                }
                val result = withContext(Dispatchers.Default) {
                    val cleanPlaces = places?.filterNotNull()?.toMutableList() ?: ArrayList()
                    val homeResult = filterAndSortUseCase.execute(cleanPlaces, lat, lng).await()
                    val catResult = filterCategories(homeResult.allPlaces?.filterNotNull(), lat, lng)
                    catResult.all = homeResult.allPlaces?.filterNotNull()?.toMutableList()
                    catResult.nearby = homeResult.nearbyPlaces?.filterNotNull()?.toMutableList()
                    catResult.topRated = homeResult.topRatedPlaces?.filterNotNull()?.toMutableList()
                    catResult.featured = homeResult.featuredPlaces?.filterNotNull()?.toMutableList()
                    catResult
                }
                updateUIState(result)
            } catch (e: CancellationException) {
                throw e
            } catch (err: Exception) {
                Log.e(TAG, "Room fallback also failed: ${err.message}")
            }
        }
    }

    private fun updateUIState(result: PlaceFilterResult) {
        val all = result.all.toNullableList()
        val markets = result.markets.toNullableList()
        val vending = result.vending.toNullableList()
        val cafe = result.cafe.toNullableList()
        val fastFood = result.fastFood.toNullableList()
        val restaurant = result.restaurant.toNullableList()
        val nearby = result.nearby.toNullableList()
        val topRated = result.topRated.toNullableList()
        val featured = result.featured.toNullableList()

        Log.d(TAG, "Received ${all.size} places for UI")
        val loading = isLoading.value == true

        uiStateLiveData.value = PlaceUiState(
            all, markets, vending, cafe, fastFood, restaurant,
            nearby, topRated, featured, loading, null
        )

        allPoisLiveData.value = all
        marketsLiveData.value = markets
        vendingLiveData.value = vending
        cafeLiveData.value = cafe
        fastFoodLiveData.value = fastFood
        restaurantLiveData.value = restaurant
        nearbyPlacesLiveData.value = nearby
        topRatedPlacesLiveData.value = topRated
        featuredPlacesLiveData.value = featured

        applyFilter()
    }

    private fun List<Place>?.toNullableList(): MutableList<Place?> {
        return this?.mapTo(ArrayList()) { it } ?: ArrayList()
    }

    private fun cancelActiveLoadJob() {
        activeLoadJob?.cancel()
        activeLoadJob = null
    }

    private fun filterCategories(
        places: List<Place>?,
        lat: Double,
        lng: Double
    ): PlaceFilterResult {
        val result = PlaceFilterResult()
        result.all = places?.toMutableList() ?: ArrayList()
        result.markets = filter(
            places,
            PlaceType.MARKET,
            PlaceType.SUPERMARKET,
            PlaceType.CONVENIENCE,
            PlaceType.BAKERY
        )
        result.vending = filter(places, PlaceType.VENDING)
        result.cafe = filter(places, PlaceType.CAFE)
        result.fastFood = filter(places, PlaceType.FAST_FOOD, PlaceType.STREET_FOOD)
        result.restaurant = filter(places, PlaceType.RESTAURANT, PlaceType.CANTEEN)

        if (lat != 0.0 && lng != 0.0) {
            sortByDistance(result.markets, lat, lng)
            sortByDistance(result.vending, lat, lng)
            sortByDistance(result.cafe, lat, lng)
            sortByDistance(result.fastFood, lat, lng)
            sortByDistance(result.restaurant, lat, lng)
        }
        return result
    }

    private fun sortByDistance(list: MutableList<Place>?, lat: Double, lng: Double) {
        if (list == null || list.size <= 1) return
        list.sortWith { p1, p2 ->
            val dist1 = LocationUtils.calculateDistance(lat, lng, p1.lat ?: 0.0, p1.lon ?: 0.0)
            val dist2 = LocationUtils.calculateDistance(lat, lng, p2.lat ?: 0.0, p2.lon ?: 0.0)
            val comp = dist1.compareTo(dist2)
            if (comp != 0) comp else (p1.name.orEmpty()).compareTo(p2.name.orEmpty(), ignoreCase = true)
        }
    }

    fun refreshRatings() {
        val current = allPoisLiveData.value
        if (current.isNullOrEmpty()) return
        viewModelScope.launch {
            try {
                val updatedList = withContext(Dispatchers.IO) {
                    placeRepository.getAll().await()
                }
                val result = withContext(Dispatchers.Default) {
                    val map = HashMap<String, Place>()
                    updatedList?.forEach { p ->
                        val pid = p?.placeId
                        if (pid != null) map[pid] = p
                    }
                    val updatedCurrent = ArrayList<Place>(current.size)
                    for (p in current) {
                        if (p == null) continue
                        val updated = p.placeId?.let { map[it] }
                        if (updated != null) {
                            val mergedCheckIn = max(p.checkInCount, updated.checkInCount)
                            val changed = p.rating != updated.rating ||
                                p.totalReviews != updated.totalReviews ||
                                p.checkInCount != mergedCheckIn
                            if (changed) {
                                val copy = Place(p)
                                copy.rating = updated.rating
                                copy.totalReviews = updated.totalReviews
                                copy.checkInCount = mergedCheckIn
                                updatedCurrent.add(copy)
                            } else {
                                updatedCurrent.add(p)
                            }
                        } else {
                            updatedCurrent.add(p)
                        }
                    }
                    val lat = lastLat
                    val lng = lastLng
                    val homeResult = filterAndSortUseCase.execute(updatedCurrent, lat, lng).await()
                    val catResult = filterCategories(homeResult.allPlaces?.filterNotNull(), lat, lng)
                    catResult.all = homeResult.allPlaces?.filterNotNull()?.toMutableList()
                    catResult.nearby = homeResult.nearbyPlaces?.filterNotNull()?.toMutableList()
                    catResult.topRated = homeResult.topRatedPlaces?.filterNotNull()?.toMutableList()
                    catResult.featured = homeResult.featuredPlaces?.filterNotNull()?.toMutableList()
                    catResult
                }
                updateUIState(result)
            } catch (e: CancellationException) {
                throw e
            } catch (err: Exception) {
                Log.e(TAG, "Lỗi refresh ratings: ${err.message}")
            }
        }
    }

    fun forceLoadPlaces(lat: Double, lng: Double) {
        lastLng = 0.0
        lastLat = 0.0
        lastRequestTime = 0
        resetPlacesForNewLocation()
        loadPlaces(lat, lng, DEFAULT_SEARCH_RADIUS_METERS, true)
    }

    fun hasAnyData(): Boolean {
        val v = allPoisLiveData.value
        return !v.isNullOrEmpty()
    }

    fun isSameSpot(lat: Double, lng: Double): Boolean {
        if (lastLat == 0.0 && lastLng == 0.0) return false
        val distanceMeters = LocationUtils.calculateDistance(lat, lng, lastLat, lastLng) * 1000.0
        return distanceMeters < SIGNIFICANT_DISTANCE_THRESHOLD_METERS
    }

    fun hasValidData(lat: Double, lng: Double): Boolean = isSameSpot(lat, lng) && hasAnyData()

    private fun reSortExistingPlaces(lat: Double, lng: Double) {
        val current = allPoisLiveData.value?.filterNotNull()?.toMutableList()
        if (current.isNullOrEmpty()) return

        viewModelScope.launch {
            try {
                val result = withContext(Dispatchers.Default) {
                    val homeResult = filterAndSortUseCase.execute(current, lat, lng).await()
                    val catResult = filterCategories(homeResult.allPlaces?.filterNotNull(), lat, lng)
                    catResult.all = homeResult.allPlaces?.filterNotNull()?.toMutableList()
                    catResult.nearby = homeResult.nearbyPlaces?.filterNotNull()?.toMutableList()
                    catResult.topRated = homeResult.topRatedPlaces?.filterNotNull()?.toMutableList()
                    catResult.featured = homeResult.featuredPlaces?.filterNotNull()?.toMutableList()
                    catResult
                }
                updateUIState(result)
            } catch (e: CancellationException) {
                throw e
            } catch (err: Exception) {
                Log.w(TAG, "Error re-sorting existing places: ${err.message}")
            }
        }
    }

    private fun filter(all: List<Place>?, vararg types: PlaceType): MutableList<Place> {
        val out = ArrayList<Place>()
        if (all == null) return out
        for (p in all) {
            if (types.any { it == p.type }) {
                out.add(p)
            }
        }
        return out
    }

    private class PlaceFilterResult {
        var all: MutableList<Place>? = null
        var markets: MutableList<Place>? = null
        var vending: MutableList<Place>? = null
        var cafe: MutableList<Place>? = null
        var fastFood: MutableList<Place>? = null
        var restaurant: MutableList<Place>? = null
        var nearby: MutableList<Place>? = null
        var topRated: MutableList<Place>? = null
        var featured: MutableList<Place>? = null
    }

    fun getPlacesLiveData(): LiveData<MutableList<Place?>?> = filteredPlacesLiveData
    fun getUiState(): LiveData<PlaceUiState?> = uiStateLiveData
    fun getNearbyPlaces(): LiveData<MutableList<Place?>?> = nearbyPlacesLiveData
    fun getTopRatedPlaces(): LiveData<MutableList<Place?>?> = topRatedPlacesLiveData
    fun getFeaturedPlaces(): LiveData<MutableList<Place?>?> = featuredPlacesLiveData
    fun getAllPoisLiveData(): LiveData<MutableList<Place?>?> = allPoisLiveData
    fun getMarketsLiveData(): LiveData<MutableList<Place?>?> = marketsLiveData
    fun getVendingLiveData(): LiveData<MutableList<Place?>?> = vendingLiveData
    fun getCafeLiveData(): LiveData<MutableList<Place?>?> = cafeLiveData
    fun getFastFoodLiveData(): LiveData<MutableList<Place?>?> = fastFoodLiveData
    fun getRestaurantLiveData(): LiveData<MutableList<Place?>?> = restaurantLiveData
    fun getSelectedFilterCategory(): LiveData<PlaceType?> = selectedFilterCategory
    fun getSelectedCategoryId(): LiveData<String?> = selectedCategoryId
    fun getCategories(): LiveData<List<Category>> = categoriesLiveData
    fun getIsLoading(): LiveData<Boolean?> = isLoading
    fun getErrorMessage(): LiveData<String?> = errorMessage

    companion object {
        private const val TAG = "PlaceVM"
        const val DEFAULT_SEARCH_RADIUS_METERS: Int = 1000
        private const val DEBOUNCE_MS = 3000L
        const val SIGNIFICANT_DISTANCE_THRESHOLD_METERS: Double = 500.0
    }
}
