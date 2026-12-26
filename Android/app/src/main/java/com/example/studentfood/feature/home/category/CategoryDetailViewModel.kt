package com.example.studentfood.feature.home.category

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.core.common.InteractionSyncManager
import com.example.studentfood.core.location.LocationUtils
import com.example.studentfood.domain.model.place.CategoryFilter
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.domain.usecase.place.GetCategoryPlacesUseCase
import com.example.studentfood.feature.place.PlaceUiMapper
import com.google.android.gms.maps.model.LatLng
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.asFlow
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject
import kotlin.math.log10

@HiltViewModel
class CategoryDetailViewModel @Inject constructor(
    private val getCategoryPlacesUseCase: GetCategoryPlacesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CategoryUiState())
    val uiState: StateFlow<CategoryUiState> = _uiState.asStateFlow()

    private val originalPlaces = mutableListOf<Place>()

    private var categoryId: String? = null
    private var categoryName: String? = null
    private var searchQuery: String? = null
    private var currentFilter = CategoryFilter()
    private var userLatLng: LatLng? = null
    private var initialized = false

    init {
        viewModelScope.launch {
            try {
                InteractionSyncManager.getInstance().observeInteractions()
                    .asFlow()
                    .collect { event ->
                        if (event?.targetType == InteractionSyncManager.TargetType.PLACE &&
                            event.actionType == InteractionSyncManager.ActionType.CHECKIN
                        ) {
                            val updated = PlaceUiMapper.cloneWithUpdatedCheckIn(
                                originalPlaces,
                                event.targetId,
                                event.newCount
                            )
                            if (updated !== originalPlaces) {
                                originalPlaces.clear()
                                originalPlaces.addAll(updated.filterNotNull())
                                applyFilterAndSort()
                            }
                        }
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Ignore interaction stream errors
            }
        }
    }

    fun init(categoryId: String?, categoryName: String?, searchQuery: String?) {
        if (initialized && this.categoryId == categoryId && this.searchQuery == searchQuery) return
        initialized = true
        this.categoryId = categoryId
        this.categoryName = categoryName
        this.searchQuery = searchQuery
        loadPlaces()
    }

    fun reload() {
        loadPlaces()
    }

    private fun loadPlaces() {
        _uiState.update {
            it.copy(
                isLoading = true,
                error = null,
                categoryName = categoryName,
                searchQuery = searchQuery,
                filter = copyFilter(currentFilter)
            )
        }

        viewModelScope.launch {
            try {
                val places = withContext(Dispatchers.IO) {
                    getCategoryPlacesUseCase.execute(categoryId, searchQuery).await()
                }
                originalPlaces.clear()
                originalPlaces.addAll(places.orEmpty().filterNotNull())
                applyFilterAndSort()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Không thể tải danh sách quán ăn",
                        categoryName = categoryName,
                        searchQuery = searchQuery,
                        filter = copyFilter(currentFilter)
                    )
                }
            }
        }
    }

    fun updateLocation(latLng: LatLng?) {
        if (latLng == null) return
        this.userLatLng = latLng
        if (originalPlaces.isNotEmpty()) {
            applyFilterAndSort()
        }
    }

    fun updateFilters(filter: CategoryFilter) {
        this.currentFilter = copyFilter(filter)
        applyFilterAndSort()
    }

    fun mutateFilter(block: CategoryFilter.() -> Unit) {
        val next = copyFilter(currentFilter).apply(block)
        updateFilters(next)
    }

    private fun applyFilterAndSort() {
        val filtered = originalPlaces.filter { isValid(it) }.toMutableList()
        sortPlaces(filtered)
        _uiState.update {
            it.copy(
                isLoading = false,
                places = filtered,
                error = null,
                filter = copyFilter(currentFilter),
                categoryName = categoryName,
                searchQuery = searchQuery
            )
        }
    }

    private fun isValid(place: Place): Boolean {
        if (currentFilter.minRating > 0 && place.rating < currentFilter.minRating) return false
        if (currentFilter.isPartner && place.verificationStatus != Place.VerificationStatus.APPROVED) return false
        if (currentFilter.isOpenOnly && !isPlaceOpen(place.openingHours, place.isActive)) return false

        if (currentFilter.isWifiOnly && !hasAmenity(place, "wi-fi", "wifi")) return false
        if ((currentFilter.isParkingOnly || currentFilter.isFreeParkingOnly) &&
            !hasAmenity(place, "đỗ xe", "gửi xe", "parking")
        ) return false
        if (currentFilter.isAirConditionerOnly &&
            !hasAmenity(place, "điều hòa", "máy lạnh", "air_conditioning")
        ) return false
        if (currentFilter.isQrPaymentOnly &&
            !hasAmenity(place, "chuyển khoản", "qr", "thẻ", "payment")
        ) return false
        if (currentFilter.isDeliveryOnly && !hasAmenity(place, "giao hàng")) return false

        if (currentFilter.isNightFoodOnly && !isNightFood(place.openingHours)) return false
        if (currentFilter.isStudentFavOnly && place.rating < 3.5f) return false
        if (currentFilter.isStudySpaceOnly && !isStudyFriendly(place)) return false
        if (currentFilter.isQuickMealOnly && !isQuickMeal(place)) return false
        if (currentFilter.isGroupFriendlyOnly && !isGroupFriendly(place)) return false

        val hasMaxPriceFilter = currentFilter.maxPrice > 0f && currentFilter.maxPrice < Float.MAX_VALUE
        val hasMinPriceFilter = currentFilter.minPrice > 0f
        if (hasMaxPriceFilter && !PlaceUiMapper.matchesBudget(place, currentFilter.maxPrice.toInt())) {
            return false
        }
        if (hasMinPriceFilter) {
            val upperPrice = if (place.maxPrice > 0f) place.maxPrice else place.minPrice
            if (upperPrice <= 0f || upperPrice < currentFilter.minPrice) {
                return false
            }
        }

        return true
    }

    private fun buildSearchableText(place: Place): String {
        return listOfNotNull(
            place.name,
            place.cuisine,
            place.description,
            place.type?.displayName,
            place.amenities?.filterNotNull()?.joinToString(" ")
        ).joinToString(" ").lowercase(Locale.getDefault())
    }

    private fun isStudyFriendly(place: Place): Boolean {
        if (hasAmenity(place, "wi-fi", "wifi", "ổ cắm", "học bài", "yên tĩnh")) return true
        if (place.type == Place.PlaceType.CAFE) return true
        val text = buildSearchableText(place)
        return text.contains("học bài") || text.contains("deadline") || text.contains("ổ cắm") || text.contains("cà phê") || text.contains("cafe")
    }

    private fun isQuickMeal(place: Place): Boolean {
        if (place.type == Place.PlaceType.FAST_FOOD ||
            place.type == Place.PlaceType.STREET_FOOD ||
            place.type == Place.PlaceType.CANTEEN ||
            place.type == Place.PlaceType.BAKERY
        ) return true
        val text = buildSearchableText(place)
        return text.contains("bánh mì") || text.contains("xôi") || text.contains("cơm") ||
                text.contains("nhanh") || text.contains("mang đi") || text.contains("bún") || text.contains("phở")
    }

    private fun isGroupFriendly(place: Place): Boolean {
        if (hasAmenity(place, "nhóm", "rộng", "bàn lớn", "đặt bàn", "phòng riêng")) return true
        val text = buildSearchableText(place)
        return text.contains("lẩu") || text.contains("nướng") || text.contains("bbq") ||
                text.contains("buffet") || text.contains("nhóm") || text.contains("gà rán") || text.contains("pizza")
    }

    private fun hasAmenity(place: Place, vararg keywords: String): Boolean {
        val amenities = place.amenities.orEmpty().filterNotNull()
        if (amenities.isEmpty()) return false
        return amenities.any { amenity ->
            val lower = amenity.lowercase(Locale.getDefault())
            keywords.any { lower.contains(it) }
        }
    }

    private fun isPlaceOpen(openingHours: String?, isActive: Boolean): Boolean {
        if (!isActive) return false
        if (openingHours.isNullOrBlank() || !openingHours.contains("-")) return true
        return runCatching {
            val parts = openingHours.split("-")
            val openParts = parts[0].trim().split(":")
            val closeParts = parts[1].trim().split(":")
            val openMin = openParts[0].trim().toInt() * 60 + openParts[1].trim().toInt()
            val closeMin = closeParts[0].trim().toInt() * 60 + closeParts[1].trim().toInt()
            val now = Calendar.getInstance()
            val currentMin = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
            if (closeMin >= openMin) currentMin in openMin..closeMin
            else currentMin >= openMin || currentMin <= closeMin
        }.getOrDefault(isActive)
    }

    private fun isNightFood(openingHours: String?): Boolean {
        if (openingHours.isNullOrBlank() || !openingHours.contains("-")) return false
        return runCatching {
            val closeHour = openingHours.split("-")[1].trim().split(":")[0].trim().toInt()
            closeHour >= 22 || closeHour <= 4
        }.getOrDefault(false)
    }

    private fun sortPlaces(places: MutableList<Place>) {
        val uLat = userLatLng?.latitude ?: 0.0
        val uLng = userLatLng?.longitude ?: 0.0
        when (currentFilter.sortMode) {
            1 -> places.sortBy { if (it.minPrice > 0f) it.minPrice else Float.MAX_VALUE }
            2 -> places.sortByDescending { it.totalReviews }
            3 -> places.sortBy { placeDistance(it, uLat, uLng) }
            4 -> places.sortByDescending { it.rating }
            else -> places.sortByDescending { it.rating * log10((it.totalReviews + 5).toDouble()) }
        }
    }

    private fun placeDistance(place: Place, uLat: Double, uLng: Double): Double {
        val lat = place.lat
        val lon = place.lon
        if (lat == null || lon == null || (uLat == 0.0 && uLng == 0.0)) return Double.MAX_VALUE
        return LocationUtils.calculateDistance(uLat, uLng, lat, lon)
    }
}

fun copyFilter(source: CategoryFilter): CategoryFilter = CategoryFilter().apply {
    minPrice = source.minPrice
    maxPrice = source.maxPrice
    minRating = source.minRating
    sortMode = source.sortMode
    isPartner = source.isPartner
    isOpenOnly = source.isOpenOnly
    isWifiOnly = source.isWifiOnly
    isParkingOnly = source.isParkingOnly
    isDeliveryOnly = source.isDeliveryOnly
    isStudentFavOnly = source.isStudentFavOnly
    isNightFoodOnly = source.isNightFoodOnly
    isAirConditionerOnly = source.isAirConditionerOnly
    isFreeParkingOnly = source.isFreeParkingOnly
    isQrPaymentOnly = source.isQrPaymentOnly
    isStudySpaceOnly = source.isStudySpaceOnly
    isQuickMealOnly = source.isQuickMealOnly
    isGroupFriendlyOnly = source.isGroupFriendlyOnly
}
