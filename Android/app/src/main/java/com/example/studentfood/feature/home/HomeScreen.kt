package com.example.studentfood.feature.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.studentfood.R
import com.example.studentfood.domain.model.common.Weather
import com.example.studentfood.domain.model.place.Category
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.domain.model.place.Place.PlaceType
import com.example.studentfood.feature.home.banner.BannerItem
import com.example.studentfood.feature.home.banner.HomeBannerSection
import com.example.studentfood.feature.home.category.HomeCategorySection
import com.example.studentfood.feature.home.budget.FoodBudgetSection
import com.example.studentfood.feature.home.budget.StudentNeedDiscoverySection
import com.example.studentfood.feature.home.budget.StudentNeedScenarioItem
import com.example.studentfood.feature.home.compare.HomeDishCompareSection
import com.example.studentfood.feature.home.common.components.HomeCampusTrendingSection
import com.example.studentfood.feature.home.common.components.HomePlaceFilterRow
import com.example.studentfood.feature.home.common.components.HomePlaceHorizontalCard
import com.example.studentfood.feature.home.common.components.HomePlaceHorizontalShimmer
import com.example.studentfood.feature.home.common.components.HomePlaceVerticalCard
import com.example.studentfood.feature.home.common.components.HomePlaceVerticalShimmer
import com.example.studentfood.feature.home.common.components.HomeSectionHeader
import com.example.studentfood.feature.home.common.components.HomeStudentDealsSection
import com.example.studentfood.feature.home.header.HomeHeaderSection
import com.example.studentfood.feature.home.leaderboard.HomeLeaderboardHeader
import com.example.studentfood.feature.home.leaderboard.HomeLeaderboardPagerContent
import com.example.studentfood.core.ui.components.StudentEmptyState
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentTheme
import com.example.studentfood.feature.home.common.components.HomePlaceCardModel
import com.example.studentfood.feature.home.common.components.toHomePlaceCardModel

/**
 * Phân loại contentType cho LazyColumn màn Home (tương đương viewType của ConcatAdapter)
 * giúp Compose tái sử dụng slot composition khi cuộn giữa các mục khác nhau.
 */
private object HomeFeedContentType {
    const val HEADER = "header"
    const val SCENARIOS = "scenarios"
    const val BUDGET = "budget"
    const val DISH_COMPARE = "dish_compare"
    const val BANNER = "banner"
    const val CATEGORIES = "categories"
    const val DEALS = "deals"
    const val TRENDING = "trending"
    const val LEADERBOARD_HEADER = "leaderboard_header"
    const val LEADERBOARD = "leaderboard"
    const val HORIZONTAL_PLACES = "horizontal_places"
    const val FILTER_HEADER = "filter_header"
    const val PLACE_SHIMMER = "place_shimmer"
    const val PLACE_EMPTY = "place_empty"
    const val PLACE_VERTICAL = "place_vertical"
    const val BOTTOM_SPACER = "bottom_spacer"
}

/**
 * Stateless UI cho màn hình Home (đồng bộ nền [StudentAmbientBackground] kiểu Onboarding).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    listState: LazyListState = rememberLazyListState(),
    onRefresh: () -> Unit,
    onLogoClick: () -> Unit,
    onLocationClick: () -> Unit,
    onSearchClick: () -> Unit,
    onFilterClick: () -> Unit,
    onNotificationClick: () -> Unit,
    onWeatherClick: (Weather) -> Unit,
    onBannerClick: (BannerItem) -> Unit,
    onCategoryClick: (Category) -> Unit,
    onAllCategoriesClick: () -> Unit,
    onLeaderboardViewAllClick: () -> Unit,
    onLeaderboardUserClick: (String) -> Unit,
    onLeaderboardPlaceClick: (String) -> Unit,
    onFilterSelected: (String?) -> Unit,
    onBudgetSelected: (Int?) -> Unit,
    onPlaceClick: (String) -> Unit,
    onViewAllBudgetClick: ((Int) -> Unit)? = null,
    onScenarioClick: (StudentNeedScenarioItem) -> Unit = { onFilterClick() },
    onDishCompareClick: (String) -> Unit = {},
    onDealClick: (StudentDealUiModel) -> Unit = { onPlaceClick(it.placeId) }
) {
    val dimens = StudentTheme.dimens
    val nearbySectionTitle = remember(uiState.selectedCategoryId, uiState.categories) {
        val name = uiState.categories
            .firstOrNull { it.categoryId == uiState.selectedCategoryId }
            ?.categoryName
            ?.takeIf { it.isNotBlank() }
        if (name != null) "$name gần đây" else "Quán xá gần đây"
    }
    // Giữ nguyên trạng thái cuộn của các section ngang khi cuộn dọc (tránh khởi tạo lại khi vào viewport)
    // Dùng holder thường (non-State) cho bannerPage để banner tự chuyển trang không trigger recompose HomeScreen
    val categoryScrollState = rememberScrollState()
    val bannerPageHolder = remember { object { var page = 0 } }
    val leaderboardPagerState = rememberPagerState(pageCount = { 5 })
    val featuredRowState = rememberLazyListState()
    val highlightedCards = remember(uiState.featuredCards, uiState.topRatedCards) {
        uiState.featuredCards.ifEmpty { uiState.topRatedCards }
    }
    val isParentScrolling = remember(listState) { { listState.isScrollInProgress } }

    // StudentAppScaffold đã cung cấp StudentAmbientBackground nên không bọc thêm lần 2 (tránh overdraw gradient toàn màn)
    PullToRefreshBox(
        isRefreshing = uiState.isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 104.dp)
        ) {
            // 1. HEADER (Logo, Notification, Location, Animated Search)
            item(key = "home_header", contentType = HomeFeedContentType.HEADER) {
                HomeHeaderSection(
                    selectedAddress = uiState.selectedAddress,
                    unreadNotificationCount = uiState.unreadNotificationCount,
                    onLogoClick = onLogoClick,
                    onLocationClick = onLocationClick,
                    onSearchClick = onSearchClick,
                    onFilterClick = onFilterClick,
                    onNotificationClick = onNotificationClick
                )
            }

            // 2. BANNER CAROUSEL (Student Greeting + Weather + Promo từ Admin)
            item(key = "home_banner", contentType = HomeFeedContentType.BANNER) {
                Spacer(modifier = Modifier.height(dimens.spacingS))
                HomeBannerSection(
                    banners = uiState.banners,
                    weather = uiState.weather,
                    isLoading = uiState.isBannersLoading,
                    onWeatherClick = onWeatherClick,
                    onBannerClick = onBannerClick,
                    userName = uiState.userName,
                    universityName = uiState.universityName,
                    onChangeLocationClick = onLocationClick,
                    initialPage = bannerPageHolder.page,
                    onPageSettled = { page -> bannerPageHolder.page = page },
                    isParentScrolling = isParentScrolling
                )
            }

            // 2.5. STUDENT NEED SCENARIOS ("Bạn đang cần tìm quán kiểu nào?" — 6 kịch bản nhu cầu sinh viên)
            item(key = "home_student_scenarios", contentType = HomeFeedContentType.SCENARIOS) {
                Spacer(modifier = Modifier.height(dimens.spacingXl))
                StudentNeedDiscoverySection(
                    onScenarioClick = onScenarioClick,
                    onOpenFullFilterClick = onFilterClick
                )
            }

            // 3. FOOD BUDGET (chọn ngân sách ăn uống của sinh viên)
            item(key = "home_budget", contentType = HomeFeedContentType.BUDGET) {
                Spacer(modifier = Modifier.height(dimens.spacingXl))
                FoodBudgetSection(
                    selectedBudgetMaxPrice = uiState.selectedBudgetMaxPrice,
                    budgetCards = uiState.budgetCards,
                    isLoading = uiState.isPlacesLoading,
                    onBudgetSelected = onBudgetSelected,
                    onPlaceClick = onPlaceClick,
                    onViewAllBudgetClick = onViewAllBudgetClick
                )
            }

            // 3.5. DISH PRICE & PORTION COMPARISON (Priority #3 — Feature 1.3)
            item(key = "home_dish_compare", contentType = HomeFeedContentType.DISH_COMPARE) {
                Spacer(modifier = Modifier.height(dimens.spacingXl))
                HomeDishCompareSection(onOpenDishCompare = onDishCompareClick)
            }

            // 5. CATEGORIES (2-Row Horizontal Scroll — không dùng LazyHorizontalGrid lồng nhau)
            item(key = "home_categories", contentType = HomeFeedContentType.CATEGORIES) {
                Spacer(modifier = Modifier.height(dimens.spacingXl))
                HomeCategorySection(
                    categories = uiState.categories,
                    isLoading = uiState.isCategoriesLoading,
                    onCategoryClick = onCategoryClick,
                    onAllCategoriesClick = onAllCategoriesClick,
                    scrollState = categoryScrollState
                )
            }

            // 6. STUDENT DEALS (Ưu đãi sinh viên đang còn hiệu lực từ backend)
            if (uiState.isDealsLoading || uiState.studentDeals.isNotEmpty()) {
                item(key = "home_student_deals", contentType = HomeFeedContentType.DEALS) {
                    Spacer(modifier = Modifier.height(dimens.spacingXl))
                    HomeStudentDealsSection(
                        deals = uiState.studentDeals,
                        isLoading = uiState.isDealsLoading,
                        onDealClick = onDealClick
                    )
                }
            }

            // 7. CAMPUS FOOD TRENDING ("Sinh viên đang ăn gì tuần này?" — chỉ hiển thị món hot)
            if (uiState.isTrendingLoading || uiState.trendingDishes.isNotEmpty()) {
                item(key = "home_campus_trending", contentType = HomeFeedContentType.TRENDING) {
                    Spacer(modifier = Modifier.height(dimens.spacingXl))
                    HomeCampusTrendingSection(
                        universityName = uiState.universityName,
                        dishes = uiState.trendingDishes,
                        isLoading = uiState.isTrendingLoading,
                        onPlaceClick = onPlaceClick
                    )
                }
            }

                // 6a. WEEKLY LEADERBOARD HEADER (tách item riêng để giảm tải 1 frame khi cuộn tới)
                item(key = "home_leaderboard_header", contentType = HomeFeedContentType.LEADERBOARD_HEADER) {
                    Spacer(modifier = Modifier.height(dimens.spacingXl))
                    HomeLeaderboardHeader(onViewAllClick = onLeaderboardViewAllClick)
                    Spacer(modifier = Modifier.height(10.dp))
                }

                // 6b. WEEKLY LEADERBOARD PAGER (đã cố định chiều cao & làm phẳng Surface)
                item(key = "home_leaderboard", contentType = HomeFeedContentType.LEADERBOARD) {
                    HomeLeaderboardPagerContent(
                        leaderboard = uiState.leaderboard,
                        isLoading = uiState.isLeaderboardLoading,
                        onViewAllClick = onLeaderboardViewAllClick,
                        onUserClick = onLeaderboardUserClick,
                        onPlaceClick = onLeaderboardPlaceClick,
                        pagerState = leaderboardPagerState,
                        isParentScrolling = isParentScrolling
                    )
                }

                // 5. QUÁN NGON NỔI BẬT GẦN BẠN (gộp "Được đánh giá cao" & "Top nổi bật" tránh lặp)
                if (uiState.isPlacesLoading || highlightedCards.isNotEmpty()) {
                    item(key = "home_places_featured", contentType = HomeFeedContentType.HORIZONTAL_PLACES) {
                        Spacer(modifier = Modifier.height(dimens.spacingXl))
                        HomePlaceHorizontalSection(
                            title = "Quán ngon nổi bật gần bạn",
                            badgeText = if (highlightedCards.isNotEmpty()) {
                                "${highlightedCards.size} quán"
                            } else {
                                null
                            },
                            cards = highlightedCards,
                            isLoading = uiState.isPlacesLoading && highlightedCards.isEmpty(),
                            onPlaceClick = onPlaceClick,
                            rowState = featuredRowState
                        )
                    }
                }

                // 5c. NEARBY / FILTERED PLACES HEADER + FILTER CHIPS
                item(key = "home_places_filter_header", contentType = HomeFeedContentType.FILTER_HEADER) {
                    Spacer(modifier = Modifier.height(dimens.spacingXl))
                    HomeSectionHeader(
                        title = nearbySectionTitle,
                        badgeText = if (uiState.nearbyCards.isNotEmpty()) {
                            "${uiState.nearbyCards.size} quán"
                        } else {
                            null
                        }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    HomePlaceFilterRow(
                        categories = uiState.categories,
                        selectedCategoryId = uiState.selectedCategoryId,
                        onFilterSelected = onFilterSelected,
                        isLoading = uiState.isCategoriesLoading
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                // 6. NEARBY / FILTERED PLACES VERTICAL LIST
                if (uiState.isPlacesLoading && uiState.nearbyCards.isEmpty()) {
                    item(key = "home_places_shimmer", contentType = HomeFeedContentType.PLACE_SHIMMER) {
                        HomePlaceVerticalShimmer(
                            count = 4,
                            modifier = Modifier.padding(vertical = dimens.spacing2xs)
                        )
                    }
                } else if (uiState.nearbyCards.isEmpty()) {
                    item(key = "home_places_empty", contentType = HomeFeedContentType.PLACE_EMPTY) {
                        StudentEmptyState(
                            title = "Chưa tìm thấy quán ăn phù hợp",
                            message = "Thử chọn bộ lọc khác hoặc thay đổi vị trí tìm kiếm nhé",
                            icon = Icons.Rounded.Storefront,
                            inCard = true,
                            modifier = Modifier.padding(horizontal = dimens.spacingL),
                            contentPadding = PaddingValues(horizontal = dimens.spacingXl, vertical = dimens.spacing2xl)
                        )
                    }
                } else {
                    items(
                        items = uiState.nearbyCards,
                        key = { it.id },
                        contentType = { HomeFeedContentType.PLACE_VERTICAL }
                    ) { card ->
                        HomePlaceVerticalCard(
                            card = card,
                            onClick = { onPlaceClick(card.id) },
                            modifier = Modifier.padding(
                                horizontal = dimens.spacingS,
                                vertical = 5.dp
                            )
                        )
                    }
                }

                // 7. Bottom navigation inset clearance
                item(key = "home_bottom_spacer", contentType = HomeFeedContentType.BOTTOM_SPACER) {
                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .height(dimens.spacingL)
                    )
                }
            }
        }
}

@Composable
private fun HomePlaceHorizontalSection(
    title: String,
    badgeText: String? = null,
    cards: List<HomePlaceCardModel>,
    isLoading: Boolean,
    onPlaceClick: (String) -> Unit,
    rowState: LazyListState = rememberLazyListState()
) {
    val dimens = StudentTheme.dimens
    if (!isLoading && cards.isEmpty()) return

    Column(modifier = Modifier.fillMaxWidth()) {
        HomeSectionHeader(title = title, badgeText = badgeText)
        Spacer(modifier = Modifier.height(10.dp))
        if (isLoading) {
            HomePlaceHorizontalShimmer()
        } else {
            LazyRow(
                state = rowState,
                contentPadding = PaddingValues(horizontal = dimens.spacingS),
                horizontalArrangement = Arrangement.spacedBy(dimens.spacingM)
            ) {
                items(
                    items = cards,
                    key = { "${title}_${it.id}" },
                    contentType = { "home_place_horizontal_card" }
                ) { card ->
                    HomePlaceHorizontalCard(
                        card = card,
                        onClick = { onPlaceClick(card.id) }
                    )
                }
            }
        }
    }
}

// ==================== PREVIEWS ====================

private fun previewHomeUiState(): HomeUiState {
    val samplePlace1 = Place().apply {
        placeId = "p1"
        name = "Bún Đậu Mắm Tôm Phố Cổ"
        address = "12 Xuân Thủy, Cầu Giấy"
        rating = 4.9f
        totalReviews = 152
        minPrice = 30000f
        maxPrice = 55000f
        checkInCount = 48
        type = PlaceType.RESTAURANT
        verificationStatus = Place.VerificationStatus.APPROVED
    }
    val samplePlace2 = Place().apply {
        placeId = "p2"
        name = "Trà Sữa Ô Long Nhà Làm"
        address = "68 Chùa Láng, Đống Đa"
        rating = 4.7f
        totalReviews = 89
        minPrice = 22000f
        maxPrice = 42000f
        checkInCount = 26
        type = PlaceType.CAFE
    }
    return HomeUiState(
        selectedAddress = "144 Xuân Thủy, Cầu Giấy, Hà Nội",
        unreadNotificationCount = 5,
        banners = listOf(BannerItem("1", R.drawable.img_banner1)),
        isBannersLoading = false,
        weather = Weather(28f, 68f, "Clear", "Trời quang", "Hà Nội", 0L, 0L, 0L, 21.0285, 105.8542),
        categories = listOf(
            Category("1", "Cơm văn phòng"),
            Category("2", "Bún & Phở"),
            Category("3", "Trà sữa"),
            Category("4", "Cà phê"),
            Category("5", "Đồ ăn vặt"),
            Category("6", "Bánh mì"),
            Category("7", "Lẩu & Nướng"),
            Category("8", "Gà rán")
        ),
        isCategoriesLoading = false,
        isLeaderboardLoading = false,
        topRatedCards = listOf(
            samplePlace1.toHomePlaceCardModel(0.0, 0.0),
            samplePlace2.toHomePlaceCardModel(0.0, 0.0)
        ),
        featuredCards = listOf(
            samplePlace2.toHomePlaceCardModel(0.0, 0.0),
            samplePlace1.toHomePlaceCardModel(0.0, 0.0)
        ),
        nearbyCards = listOf(
            samplePlace1.toHomePlaceCardModel(0.0, 0.0),
            samplePlace2.toHomePlaceCardModel(0.0, 0.0)
        ),
        isPlacesLoading = false
    )
}

@Preview(showBackground = true, showSystemUi = true, name = "Home Screen - Light")
@Composable
private fun HomeScreenLightPreview() {
    StudentTheme(darkTheme = false) {
        HomeScreen(
            uiState = previewHomeUiState(),
            onRefresh = {},
            onLogoClick = {},
            onLocationClick = {},
            onSearchClick = {},
            onFilterClick = {},
            onNotificationClick = {},
            onWeatherClick = {},
            onBannerClick = {},
            onCategoryClick = {},
            onAllCategoriesClick = {},
            onLeaderboardViewAllClick = {},
            onLeaderboardUserClick = {},
            onLeaderboardPlaceClick = {},
            onFilterSelected = {},
            onBudgetSelected = {},
            onPlaceClick = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Home Screen - Dark")
@Composable
private fun HomeScreenDarkPreview() {
    StudentTheme(darkTheme = true) {
        HomeScreen(
            uiState = previewHomeUiState(),
            onRefresh = {},
            onLogoClick = {},
            onLocationClick = {},
            onSearchClick = {},
            onFilterClick = {},
            onNotificationClick = {},
            onWeatherClick = {},
            onBannerClick = {},
            onCategoryClick = {},
            onAllCategoriesClick = {},
            onLeaderboardViewAllClick = {},
            onLeaderboardUserClick = {},
            onLeaderboardPlaceClick = {},
            onFilterSelected = {},
            onBudgetSelected = {},
            onPlaceClick = {}
        )
    }
}
