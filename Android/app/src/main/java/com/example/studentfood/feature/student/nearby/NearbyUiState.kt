package com.example.studentfood.feature.student.nearby

import com.example.studentfood.domain.model.place.Category
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.domain.model.user.University
import org.maplibre.android.geometry.LatLng

/**
 * Ba mức neo (snap) của BottomSheet trên màn hình Lân cận.
 */
enum class NearbySheetSnap {
    COLLAPSED,
    HALF,
    EXPANDED
}

/**
 * Tiêu chí sắp xếp danh sách quán trong BottomSheet.
 */
enum class NearbySortMode {
    DISTANCE,
    RATING,
    PRICE_ASC
}

/**
 * Trạng thái bất biến (immutable) đại diện cho toàn bộ UI của màn hình Lân cận.
 */
data class NearbyUiState(
    val currentAddress: String = "",
    val userLocation: LatLng? = null,
    val animateCameraTo: LatLng? = null,
    val moveCameraTo: LatLng? = null,
    val selectedCategoryId: String? = null,
    val categories: List<Category> = emptyList(),
    // Bán kính tìm kiếm quanh trường / vị trí hiện tại (km)
    val radiusKm: Double = 2.0,
    // Bộ lọc ngân sách chuẩn sinh viên (ALL | UNDER_20K | 20_35K | 35_50K | OVER_50K)
    val budgetOptionId: String = "ALL",
    // Bộ lọc nhanh dành cho sinh viên
    val budgetMaxPrice: Int? = null,
    val distanceUnder500m: Boolean = false,
    val openNow: Boolean = false,
    val openAfter22h: Boolean = false,
    val highRating: Boolean = false,
    val streetFoodOnly: Boolean = false,
    val hasStudentDeal: Boolean = false,
    val groupFriendlyOnly: Boolean = false,
    val studyFriendlyOnly: Boolean = false,
    val sortMode: NearbySortMode = NearbySortMode.DISTANCE,
    // Campus Mode: danh sách trường + trường đang chọn
    val universities: List<University> = emptyList(),
    val selectedUniversity: University? = null,
    val selectedPlace: Place? = null,
    val selectedPlacePreview: NearbyPlacePreviewUi? = null,
    val isPreviewLoading: Boolean = false,
    val verifiedOpenCountInRadius: Int = 0,
    val sourcePlaces: List<Place> = emptyList(),
    val filteredPlaces: List<Place> = emptyList(),
    val isLoading: Boolean = false,
    val isLocating: Boolean = false,
    val isPinningStreetSpot: Boolean = false,
    val isReportingLiveStatus: Boolean = false,
    val actionMessage: String? = null,
    val errorMessage: String? = null
) {
    val hasActiveQuickFilters: Boolean
        get() = budgetOptionId != "ALL" || budgetMaxPrice != null || distanceUnder500m ||
            openNow || openAfter22h || highRating || streetFoodOnly || hasStudentDeal ||
            groupFriendlyOnly || studyFriendlyOnly || selectedCategoryId != null

    val isCampusMode: Boolean
        get() = selectedUniversity != null
}
