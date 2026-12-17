package com.example.studentfood.feature.home

import androidx.compose.runtime.Immutable
import com.example.studentfood.domain.model.common.Weather
import com.example.studentfood.domain.model.place.Category
import com.example.studentfood.feature.home.banner.BannerItem
import com.example.studentfood.feature.home.common.components.HomePlaceCardModel
import com.example.studentfood.feature.home.leaderboard.LeaderboardUiModel

/**
 * UI model bất biến cho thẻ Ưu đãi sinh viên đang áp dụng tại quán trên Home.
 */
@Immutable
data class StudentDealUiModel(
    val promoId: String,
    val placeId: String,
    val placeName: String,
    val title: String,
    val description: String?,
    val promoCode: String?,
    val discountBadge: String,
    val conditionText: String,
    val expiryText: String?,
    val confirmCount: Int = 0
)

/**
 * UI model bất biến cho quán ăn đang trending quanh trường/khu vực.
 */
@Immutable
data class TrendingPlaceUiModel(
    val placeId: String,
    val name: String,
    val address: String,
    val coverPhotoUrl: String,
    val ratingText: String,
    val reason: String,
    val priceText: String?,
    val cuisine: String?
)

/**
 * UI model bất biến cho món ăn đang được sinh viên quan tâm quanh trường.
 */
@Immutable
data class TrendingDishUiModel(
    val itemId: String,
    val name: String,
    val placeId: String,
    val placeName: String,
    val priceText: String?,
    val imageUrl: String,
    val mentionCount: Int
)

/**
 * Trạng thái hiển thị bất biến (immutable) cho màn hình chính Home.
 * Đánh dấu [@Immutable] để Compose Compiler bỏ qua (skip) recomposition cho các section không đổi.
 */
@Immutable
data class HomeUiState(
    val selectedAddress: String = "Đang xác định vị trí...",
    val userLat: Double = 0.0,
    val userLng: Double = 0.0,
    val unreadNotificationCount: Int = 0,
    val isRefreshing: Boolean = false,
    val userName: String? = null,
    val universityName: String? = null,
    val selectedBudgetMaxPrice: Int? = null,
    val banners: List<BannerItem> = emptyList(),
    val isBannersLoading: Boolean = true,
    val weather: Weather? = null,
    val categories: List<Category> = emptyList(),
    val isCategoriesLoading: Boolean = true,
    val studentDeals: List<StudentDealUiModel> = emptyList(),
    val isDealsLoading: Boolean = false,
    val trendingPlaces: List<TrendingPlaceUiModel> = emptyList(),
    val trendingDishes: List<TrendingDishUiModel> = emptyList(),
    val isTrendingLoading: Boolean = false,
    val leaderboard: LeaderboardUiModel? = null,
    val isLeaderboardLoading: Boolean = true,
    val topRatedCards: List<HomePlaceCardModel> = emptyList(),
    val featuredCards: List<HomePlaceCardModel> = emptyList(),
    val nearbyCards: List<HomePlaceCardModel> = emptyList(),
    val budgetCards: List<HomePlaceCardModel> = emptyList(),
    val selectedCategoryId: String? = null,
    val isPlacesLoading: Boolean = true
)
