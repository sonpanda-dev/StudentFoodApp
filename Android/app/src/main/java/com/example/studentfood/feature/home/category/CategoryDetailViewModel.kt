package com.example.studentfood.feature.home.category

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.core.common.InteractionSyncManager
import com.example.studentfood.core.location.LocationUtils
import com.example.studentfood.domain.model.place.CategoryFilter
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.domain.usecase.place.GetCategoryPlacesUseCase
import com.example.studentfood.feature.place.PlaceUiMapper
import org.maplibre.android.geometry.LatLng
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

        // 2. Khoảng cách (500m, 1km, 3km)
        if (currentFilter.maxDistanceKm > 0f) {
            val uLat = userLatLng?.latitude ?: 0.0
            val uLng = userLatLng?.longitude ?: 0.0
            if (uLat != 0.0 || uLng != 0.0) {
                val distKm = placeDistance(place, uLat, uLng)
                if (distKm > currentFilter.maxDistanceKm.toDouble()) return false
            }
        }

        // 3. Thời điểm (Sáng / Trưa / Tối / Đêm)
        val activeTimeSlot = currentFilter.timeSlot?.takeIf { it.isNotBlank() }
            ?: if (currentFilter.isNightFoodOnly) CategoryFilter.TIME_LATE_NIGHT else null
        if (activeTimeSlot != null && !matchesTimeSlot(place, activeTimeSlot)) return false

        // 4. Nhu cầu ăn uống (Ăn no / Ăn vặt / Uống nước)
        if (!currentFilter.mealNeed.isNullOrBlank() && !matchesMealNeed(place, currentFilter.mealNeed!!)) {
            return false
        }

        // 5. Đi cùng ai (Một mình / Đi đôi / Nhóm bạn)
        val activeGroupSize = currentFilter.groupSize?.takeIf { it.isNotBlank() }
            ?: if (currentFilter.isGroupFriendlyOnly) CategoryFilter.GROUP_FRIENDS else null
        if (activeGroupSize != null && !matchesGroupSize(place, activeGroupSize)) return false

        // 6. Tiện ích quán
        if (currentFilter.isSeatingOnly && !hasSeating(place)) return false
        if (currentFilter.isWifiOnly && !hasAmenity(place, "wi-fi", "wifi") && !place.studyFriendly) return false
        if ((currentFilter.isParkingOnly || currentFilter.isFreeParkingOnly) &&
            !hasAmenity(place, "đỗ xe", "gửi xe", "đậu xe", "parking")
        ) return false
        if (currentFilter.isAirConditionerOnly &&
            !hasAmenity(place, "điều hòa", "máy lạnh", "air_conditioning")
        ) return false
        if (currentFilter.isQrPaymentOnly &&
            !hasAmenity(place, "chuyển khoản", "qr", "thẻ", "payment", "momo")
        ) return false
        if (currentFilter.isDeliveryOnly && !hasAmenity(place, "giao hàng")) return false

        if (currentFilter.isStudentFavOnly && place.rating < 3.5f) return false
        if (currentFilter.isStudySpaceOnly && !isStudyFriendly(place)) return false
        if (currentFilter.isQuickMealOnly && !isQuickMeal(place)) return false

        // 1. Ngân sách (Dưới 20K, 20–35K, 35–50K, Trên 50K hoặc tùy chỉnh)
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
            place.spotType,
            place.amenities?.filterNotNull()?.joinToString(" "),
            place.categoryNames?.filterNotNull()?.joinToString(" ")
        ).joinToString(" ").lowercase(Locale.getDefault())
    }

    private fun hasSeating(place: Place): Boolean {
        if (hasAmenity(place, "chỗ ngồi", "bàn", "rộng", "phòng", "máy lạnh", "điều hòa")) return true
        return !place.spotType.equals("MOBILE_CART", ignoreCase = true)
    }

    private fun matchesTimeSlot(place: Place, slot: String): Boolean {
        val normalized = slot.uppercase(Locale.getDefault())
        val slots = place.timeSlots.orEmpty().filterNotNull().map { it.uppercase(Locale.getDefault()) }
        if (slots.isNotEmpty()) {
            if (normalized == CategoryFilter.TIME_NOON &&
                (slots.contains("NOON") || slots.contains("LUNCH") || slots.contains("AFTERNOON"))
            ) return true
            if (slots.contains(normalized)) return true
        }
        if (normalized == CategoryFilter.TIME_LATE_NIGHT) {
            if (place.is24h || isNightFood(place.openingHours)) return true
            val text = buildSearchableText(place)
            return text.contains("đêm") || text.contains("khuya") || text.contains("24h") || text.contains("24/7")
        }
        if (place.is24h) return true
        val oh = place.openingHours
        if (!oh.isNullOrBlank() && oh.contains("-")) {
            val parsed = runCatching {
                val parts = oh.split("-")
                val openH = parts[0].trim().split(":")[0].trim().toInt()
                val closeH = parts[1].trim().split(":")[0].trim().toInt()
                val effectiveClose = if (closeH < openH) closeH + 24 else closeH
                when (normalized) {
                    CategoryFilter.TIME_MORNING -> openH <= 10 && effectiveClose >= 7
                    CategoryFilter.TIME_NOON -> openH <= 13 && effectiveClose >= 11
                    CategoryFilter.TIME_EVENING -> openH <= 21 && effectiveClose >= 18
                    else -> true
                }
            }.getOrNull()
            if (parsed != null) return parsed
        }
        if (normalized == CategoryFilter.TIME_MORNING) {
            val text = buildSearchableText(place)
            return text.contains("sáng") || text.contains("bánh mì") || text.contains("xôi") ||
                text.contains("phở") || text.contains("bún") || text.contains("cháo")
        }
        return true
    }

    private fun matchesMealNeed(place: Place, need: String): Boolean {
        val text = buildSearchableText(place)
        return when (need.uppercase(Locale.getDefault())) {
            CategoryFilter.NEED_FILLING -> {
                place.type == Place.PlaceType.RESTAURANT ||
                    place.type == Place.PlaceType.CANTEEN ||
                    listOf("cơm", "bún", "phở", "mì", "lẩu", "nướng", "xôi", "cháo", "buffet").any { text.contains(it) }
            }
            CategoryFilter.NEED_SNACK -> {
                place.type == Place.PlaceType.STREET_FOOD ||
                    place.type == Place.PlaceType.FAST_FOOD ||
                    place.type == Place.PlaceType.BAKERY ||
                    listOf("ăn vặt", "vỉa hè", "bánh mì", "chè", "gà rán", "xiên", "nem", "bánh tráng", "kem").any { text.contains(it) }
            }
            CategoryFilter.NEED_DRINK -> {
                place.type == Place.PlaceType.CAFE ||
                    listOf("trà sữa", "cà phê", "cafe", "coffee", "đồ uống", "nước ép", "sinh tố", "trà chanh", "matcha").any { text.contains(it) }
            }
            else -> true
        }
    }

    private fun matchesGroupSize(place: Place, group: String): Boolean {
        val text = buildSearchableText(place)
        return when (group.uppercase(Locale.getDefault())) {
            CategoryFilter.GROUP_SOLO -> {
                place.type == Place.PlaceType.CANTEEN ||
                    place.type == Place.PlaceType.FAST_FOOD ||
                    place.type == Place.PlaceType.STREET_FOOD ||
                    place.type == Place.PlaceType.CAFE ||
                    place.studyFriendly ||
                    listOf("cơm", "bún", "phở", "bánh mì", "xôi", "một mình", "nhanh").any { text.contains(it) }
            }
            CategoryFilter.GROUP_COUPLE -> {
                place.type == Place.PlaceType.CAFE ||
                    place.type == Place.PlaceType.RESTAURANT ||
                    place.type == Place.PlaceType.BAKERY ||
                    listOf("trà sữa", "cà phê", "cafe", "lẩu", "nướng", "hẹn hò", "view", "chill").any { text.contains(it) }
            }
            CategoryFilter.GROUP_FRIENDS -> isGroupFriendly(place)
            else -> true
        }
    }

    private fun isStudyFriendly(place: Place): Boolean {
        if (place.studyFriendly) return true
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
        if (place.groupFriendly) return true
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
            CategoryFilter.SORT_CHEAPEST -> places.sortBy { if (it.minPrice > 0f) it.minPrice else Float.MAX_VALUE }
            CategoryFilter.SORT_POPULAR -> places.sortByDescending { it.totalReviews }
            CategoryFilter.SORT_NEAREST -> places.sortBy { placeDistance(it, uLat, uLng) }
            CategoryFilter.SORT_TOP_RATED -> places.sortByDescending { it.rating }
            CategoryFilter.SORT_GOOD_AND_CHEAP -> places.sortByDescending { valueScore(it) }
            else -> places.sortByDescending { it.rating * log10((it.totalReviews + 5).toDouble()) }
        }
    }

    private fun valueScore(place: Place): Double {
        val rating = if (place.rating > 0f) place.rating.toDouble() else 3.5
        val price = when {
            place.minPrice > 0f -> place.minPrice.toDouble()
            place.maxPrice > 0f -> place.maxPrice.toDouble()
            else -> 35000.0
        }
        val priceBonus = (60000.0 / price.coerceAtLeast(15000.0)).coerceIn(0.4, 2.5)
        return rating * 2.0 + priceBonus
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
    maxDistanceKm = source.maxDistanceKm
    sortMode = source.sortMode
    timeSlot = source.timeSlot
    mealNeed = source.mealNeed
    groupSize = source.groupSize
    studentScenario = source.studentScenario
    isPartner = source.isPartner
    isOpenOnly = source.isOpenOnly
    isSeatingOnly = source.isSeatingOnly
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
