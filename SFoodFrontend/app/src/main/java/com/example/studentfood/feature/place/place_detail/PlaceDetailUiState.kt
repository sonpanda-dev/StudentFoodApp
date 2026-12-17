package com.example.studentfood.feature.place.place_detail

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import com.example.studentfood.domain.model.place.MenuItem
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.domain.model.place.PlaceContribution
import com.example.studentfood.domain.model.place.PlaceHighlight
import com.example.studentfood.domain.model.place.Promotion

enum class CommunityPhotoFilter(val label: String) {
    ALL("Tất cả"),
    FOOD("Món ăn"),
    MENU("Menu"),
    SPACE("Không gian")
}

@Immutable
data class PlaceAmenityUi(
    @DrawableRes val iconRes: Int,
    val label: String
)

@Immutable
data class CampusTerritoryEntryUi(
    val universityId: String,
    val shortName: String,
    val name: String,
    val activityScore: Int,
    val checkInCount: Int,
    val reviewCount: Int
)

@Immutable
data class CampusTerritoryUi(
    val dominantShortName: String,
    val dominantName: String,
    val dominantScore: Int,
    val runnerUpShortName: String? = null,
    val pointsToFlip: Int = 0,
    val breakdown: List<CampusTerritoryEntryUi> = emptyList()
)

@Immutable
data class PlaceDetailUiState(
    val place: Place? = null,
    val isLoading: Boolean = false,
    val bannerUrls: List<String> = emptyList(),
    val descriptionImageUrls: List<String> = emptyList(),
    val placeName: String = "",
    val typeBadge: String = "Địa điểm",
    val priceRange: String? = null,
    val rating: Float = 0f,
    val totalReviews: Int = 0,
    val distanceDisplay: String = "",
    val openStatus: PlaceOpenStatus = PlaceOpenStatus.from(null, true),
    val isFavorite: Boolean = false,
    val checkInCount: Int = 0,
    val campusTerritory: CampusTerritoryUi? = null,
    val address: String? = null,
    val phone: String? = null,
    val website: String? = null,
    val openingHours: String? = null,
    val cuisine: String? = null,
    val amenities: List<PlaceAmenityUi> = emptyList(),
    val description: String? = null,
    val highlights: List<PlaceHighlight> = emptyList(),
    val deals: List<Promotion> = emptyList(),
    val isOwner: Boolean = false,
    val allContributions: List<PlaceContribution> = emptyList(),
    val selectedPhotoFilter: CommunityPhotoFilter = CommunityPhotoFilter.ALL,
    val menuGrouped: Map<String, List<MenuItem>> = emptyMap(),
    val selectedMenuCategoryIndex: Int = 0,
    val likedMenuItemCounts: Map<String, Int> = emptyMap()
) {
    val filteredContributions: List<PlaceContribution>
        get() = when (selectedPhotoFilter) {
            CommunityPhotoFilter.ALL -> allContributions
            CommunityPhotoFilter.FOOD -> allContributions.filter {
                it.category == PlaceContribution.ImageCategory.FOOD
            }
            CommunityPhotoFilter.MENU -> allContributions.filter {
                it.category == PlaceContribution.ImageCategory.MENU
            }
            CommunityPhotoFilter.SPACE -> allContributions.filter {
                it.category == PlaceContribution.ImageCategory.EXTERIOR ||
                    it.category == PlaceContribution.ImageCategory.INTERIOR
            }
        }

    val menuCategories: List<String>
        get() = menuGrouped.keys.toList()

    val currentMenuItems: List<MenuItem>
        get() {
            val cats = menuCategories
            if (cats.isEmpty()) return emptyList()
            val safeIndex = selectedMenuCategoryIndex.coerceIn(0, cats.lastIndex)
            return menuGrouped[cats[safeIndex]].orEmpty()
        }
}
