package com.example.studentfood.feature.student.navigation

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RawRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asFlow
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.example.studentfood.R
import com.example.studentfood.core.common.Constants
import com.example.studentfood.core.common.InteractionSyncManager
import com.example.studentfood.core.location.GeocodingHelper
import com.example.studentfood.core.location.LocationHelper
import com.example.studentfood.core.location.PlaceTransferHolder
import com.example.studentfood.core.utils.DarkModeAnimationHelper
import com.example.studentfood.data.remote.api.TagApiService
import com.example.studentfood.data.remote.datasource.StorageDataSource
import com.example.studentfood.domain.model.common.Notification
import com.example.studentfood.domain.model.community.Post
import com.example.studentfood.domain.model.place.CategoryFilter
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.domain.model.place.Review
import com.example.studentfood.domain.repository.common.FavoriteRepository
import com.example.studentfood.domain.repository.menu.MenuItemRepository
import com.example.studentfood.domain.repository.place.PlaceContributionRepository
import com.example.studentfood.domain.repository.review.ReviewRepository
import com.example.studentfood.domain.repository.user.UserRepository
import com.example.studentfood.feature.community.CommunityRoute
import com.example.studentfood.feature.community.CommunityViewModel
import com.example.studentfood.feature.community.chat.detail.ChatDetailRoute
import com.example.studentfood.feature.community.chat.detail.ChatDetailViewModel
import com.example.studentfood.feature.community.chat.list.ChatListRoute
import com.example.studentfood.feature.community.chat.list.ChatListViewModel
import com.example.studentfood.feature.community.feed.PostFeedRoute
import com.example.studentfood.feature.community.feed.PostViewModel
import com.example.studentfood.feature.community.feed.create.CreatePostSheet
import com.example.studentfood.feature.community.feed.create.CreatePostViewModel
import com.example.studentfood.feature.community.friends.chat.FoodBuddyChatRoute
import com.example.studentfood.feature.community.friends.chat.FoodBuddyChatViewModel
import com.example.studentfood.feature.community.friends.chat.SquadChatRoute
import com.example.studentfood.feature.community.friends.chat.SquadChatViewModel
import com.example.studentfood.feature.community.friends.detail.FoodieSquadDetailRoute
import com.example.studentfood.feature.community.friends.detail.FoodieSquadDetailViewModel
import com.example.studentfood.feature.community.navigation.CommunityNavRoute
import com.example.studentfood.feature.community.search.CommunitySearchRoute
import com.example.studentfood.feature.community.search.CommunitySearchViewModel
import com.example.studentfood.feature.home.HomeRoute
import com.example.studentfood.feature.home.HomeViewModel
import com.example.studentfood.feature.home.category.AllCategoriesRoute
import com.example.studentfood.feature.home.category.AllCategoriesViewModel
import com.example.studentfood.feature.home.category.CategoryDetailRoute
import com.example.studentfood.feature.home.category.CategoryDetailViewModel
import com.example.studentfood.feature.home.category.FilterCategoryScreen
import com.example.studentfood.feature.home.category.copyFilter
import com.example.studentfood.feature.home.compare.DishComparisonRoute
import com.example.studentfood.feature.home.compare.DishComparisonViewModel
import com.example.studentfood.feature.home.header.location.LocationRoute
import com.example.studentfood.feature.home.header.location.LocationViewModel
import com.example.studentfood.feature.home.header.map.MapRoute
import com.example.studentfood.feature.home.header.search.SearchRoute
import com.example.studentfood.feature.home.header.search.SearchViewModel
import com.example.studentfood.feature.home.leaderboard.LeaderboardRoute
import com.example.studentfood.feature.home.leaderboard.LeaderboardViewModel
import com.example.studentfood.feature.home.navigation.HomeNavRoute
import com.example.studentfood.feature.home.notification.NotificationDetailScreen
import com.example.studentfood.feature.home.notification.NotificationRoute
import com.example.studentfood.feature.home.notification.NotificationViewModel
import com.example.studentfood.feature.owner.manage.link_place.claim.PlaceClaimViewModel
import com.example.studentfood.feature.place.PlaceUiMapper
import com.example.studentfood.feature.place.PlaceViewModel
import com.example.studentfood.feature.place.place_detail.PlaceDetailRoute
import com.example.studentfood.feature.place.place_detail.PlaceDetailViewModel
import com.example.studentfood.feature.place.place_detail.highlight.PlaceHighlightViewModel
import com.example.studentfood.feature.place.place_detail.report.ReportPlaceRoute
import com.example.studentfood.feature.place.place_detail.report.ReportPlaceViewModel
import com.example.studentfood.feature.place.place_detail.review.ReviewCommentEvent
import com.example.studentfood.feature.place.place_detail.review.ReviewRoute
import com.example.studentfood.feature.place.place_detail.review.ReviewViewModel
import com.example.studentfood.feature.place.place_detail.suggest.PickedLocationResult
import com.example.studentfood.feature.place.place_detail.suggest.SuggestPlaceRoute
import com.example.studentfood.feature.place.place_detail.suggest.SuggestPlaceViewModel
import com.example.studentfood.feature.profile.ProfileMenuIds
import com.example.studentfood.feature.profile.ProfileRoute
import com.example.studentfood.feature.profile.ProfileViewModel
import com.example.studentfood.feature.profile.points.PointsTitlesRoute
import com.example.studentfood.feature.profile.PublicProfileSocialViewModel
import com.example.studentfood.feature.profile.PublicUserProfileRoute
import com.example.studentfood.feature.profile.claim.BecomeOwnerRoute
import com.example.studentfood.feature.profile.claim.BecomeOwnerViewModel
import com.example.studentfood.feature.profile.claim.OwnerClaimsRoute
import com.example.studentfood.feature.profile.info.EditProfileRoute
import com.example.studentfood.feature.profile.info.EditProfileViewModel
import com.example.studentfood.feature.profile.other.AboutScreen
import com.example.studentfood.feature.profile.other.DEFAULT_FAQ_ITEMS
import com.example.studentfood.feature.profile.other.FaqScreen
import com.example.studentfood.feature.profile.other.FeedbackScreen
import com.example.studentfood.feature.profile.other.HelpCenterScreen
import com.example.studentfood.feature.profile.other.SettingsScreen
import com.example.studentfood.feature.profile.other.TermsPolicyScreen
import com.example.studentfood.feature.student.nearby.NearbyRoute
import com.example.studentfood.feature.student.nearby.NearbyViewModel
import com.example.studentfood.feature.student.nearby.QuickPinStreetFoodSheet
import com.example.studentfood.feature.student.nearby.map.LocationPickerRoute
import com.example.studentfood.feature.student.saved.SavedRoute
import com.example.studentfood.feature.student.saved.SavedViewModel
import com.example.studentfood.feature.home.weather.WeatherFoodSuggestionRoute
import com.example.studentfood.feature.home.weather.WeatherSuggestionViewModel
import com.example.studentfood.feature.home.weather.WeatherViewModel
import com.example.studentfood.core.ui.components.FullScreenImageViewer
import org.maplibre.android.geometry.LatLng
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets
import java.util.Locale

private const val KEY_NOTIFICATIONS_ENABLED = "notifications_enabled"

/**
 * Các dependency được Hilt inject từ [com.example.studentfood.feature.student.StudentMainActivity]
 * truyền xuống 1 NavHost duy nhất của vai trò Sinh viên.
 */
data class StudentNavDeps(
    val userRepository: UserRepository,
    val contributionRepository: PlaceContributionRepository,
    val menuItemRepository: MenuItemRepository,
    val storageDataSource: StorageDataSource,
    val reviewRepository: ReviewRepository,
    val favoriteRepository: FavoriteRepository,
    val interactionSyncManager: InteractionSyncManager,
    val tagApiService: TagApiService
)

/**
 * Callback tương tác với Activity host (mở BottomSheet bình luận, trình phát video, chia sẻ...).
 */
data class StudentNavCallbacks(
    val onOpenPostComment: (Post) -> Unit,
    val onOpenReviewComment: (Review) -> Unit,
    val onOpenVideoPlayer: (videoUrl: String) -> Unit,
    val onCommunityShowBottomNavChanged: (Boolean) -> Unit,
    val onNavigateToLogin: () -> Unit = {},
    val onNavigateToSelectUniversity: () -> Unit = {},
    val onFinishActivity: () -> Unit
)

/**
 * Chuyển tab Bottom Navigation chuẩn Compose multi-back-stack:
 * lưu trạng thái backstack của tab hiện tại và khôi phục tab đích.
 */
fun NavHostController.navigateToStudentTab(tab: StudentTab) {
    navigate(tab.graphRoute) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

/**
 * NavHost Compose DUY NHẤT cho toàn bộ vai trò Sinh viên, chia thành 5 nested graph (`navigation(...)`)
 * tương ứng với 5 tab Bottom Navigation (Home, Nearby, Community, Saved, Profile)
 * cùng các màn hình dùng chung xuyên tab (PlaceDetail, Review, SuggestPlace, ReportPlace, ImageFull, LocationPicker).
 */
@Composable
fun StudentNavGraph(
    navController: NavHostController,
    activity: FragmentActivity,
    locationViewModel: LocationViewModel,
    placeViewModel: PlaceViewModel,
    weatherViewModel: WeatherViewModel,
    deps: StudentNavDeps,
    callbacks: StudentNavCallbacks,
    latestReviewCommentEvent: ReviewCommentEvent?,
    onReviewCommentEventConsumed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hiltFactory: ViewModelProvider.Factory = remember(activity) {
        activity.defaultViewModelProviderFactory
    }

    val navigateToPlaceDetail: (Place?, String, Double, Double, String?) -> Unit =
        remember(navController) {
            { place, placeId, lat, lng, distance ->
                val resolvedId = place?.placeId?.takeIf { it.isNotBlank() } ?: placeId
                if (resolvedId.isNotBlank()) {
                    val hasHolder = place != null
                    if (place != null) {
                        PlaceTransferHolder.setPlace(place)
                    }
                    val resolvedDistance = distance ?: if (place != null && (lat != 0.0 || lng != 0.0)) {
                        PlaceUiMapper.getDistanceDisplay(place, lat, lng)
                    } else {
                        null
                    }
                    navController.navigate(
                        StudentNavRoute.PlaceDetail.createRoute(
                            placeId = resolvedId,
                            lat = lat,
                            lng = lng,
                            distance = resolvedDistance,
                            hasHolder = hasHolder
                        )
                    )
                }
            }
        }

    val openShareChooser: (Context, String?, String) -> Unit = remember {
        { ctx, subject, text ->
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                if (!subject.isNullOrBlank()) {
                    putExtra(Intent.EXTRA_SUBJECT, subject)
                }
                putExtra(Intent.EXTRA_TEXT, text)
            }
            ctx.startActivity(Intent.createChooser(intent, "Chia sẻ qua..."))
        }
    }

    NavHost(
        navController = navController,
        startDestination = StudentTab.Home.graphRoute,
        modifier = modifier
    ) {
        // ==================== 1. NESTED GRAPH: HOME ====================
        homeNestedGraph(
            navController = navController,
            hiltFactory = hiltFactory,
            locationViewModel = locationViewModel,
            placeViewModel = placeViewModel,
            weatherViewModel = weatherViewModel,
            callbacks = callbacks,
            navigateToPlaceDetail = navigateToPlaceDetail,
            openShareChooser = openShareChooser
        )

        // ==================== 2. NESTED GRAPH: NEARBY ====================
        nearbyNestedGraph(
            navController = navController,
            hiltFactory = hiltFactory,
            locationViewModel = locationViewModel,
            placeViewModel = placeViewModel,
            navigateToPlaceDetail = navigateToPlaceDetail,
            openShareChooser = openShareChooser
        )

        // ==================== 3. NESTED GRAPH: COMMUNITY ====================
        communityNestedGraph(
            navController = navController,
            hiltFactory = hiltFactory,
            deps = deps,
            callbacks = callbacks,
            navigateToPlaceDetail = navigateToPlaceDetail,
            openShareChooser = openShareChooser
        )

        // ==================== 4. NESTED GRAPH: SAVED ====================
        savedNestedGraph(
            navController = navController,
            hiltFactory = hiltFactory,
            callbacks = callbacks,
            navigateToPlaceDetail = navigateToPlaceDetail,
            openShareChooser = openShareChooser
        )

        // ==================== 5. NESTED GRAPH: PROFILE ====================
        profileNestedGraph(
            navController = navController,
            activity = activity,
            hiltFactory = hiltFactory,
            deps = deps,
            callbacks = callbacks,
            navigateToPlaceDetail = navigateToPlaceDetail
        )

        // ==================== SHARED CROSS-TAB DESTINATIONS ====================
        sharedStudentDestinations(
            navController = navController,
            hiltFactory = hiltFactory,
            locationViewModel = locationViewModel,
            deps = deps,
            callbacks = callbacks,
            latestReviewCommentEvent = latestReviewCommentEvent,
            onReviewCommentEventConsumed = onReviewCommentEventConsumed
        )
    }
}

// =================================================================================================
// TAB 1: HOME NESTED GRAPH
// =================================================================================================
private fun NavGraphBuilder.homeNestedGraph(
    navController: NavHostController,
    hiltFactory: ViewModelProvider.Factory,
    locationViewModel: LocationViewModel,
    placeViewModel: PlaceViewModel,
    weatherViewModel: WeatherViewModel,
    callbacks: StudentNavCallbacks,
    navigateToPlaceDetail: (Place?, String, Double, Double, String?) -> Unit,
    openShareChooser: (Context, String?, String) -> Unit
) {
    navigation(
        route = StudentGraph.HOME,
        startDestination = HomeNavRoute.Feed.route
    ) {
        // 1.1 HOME FEED
        composable(route = HomeNavRoute.Feed.route) { entry ->
            val homeVm: HomeViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            HomeRoute(
                homeViewModel = homeVm,
                locationViewModel = locationViewModel,
                placeViewModel = placeViewModel,
                weatherViewModel = weatherViewModel,
                onNavigateToLocation = { navController.navigate(HomeNavRoute.Location.route) },
                onNavigateToSearch = { navController.navigate(HomeNavRoute.Search.route) },
                onNavigateToFilterExplore = {
                    navController.navigate(
                        HomeNavRoute.CategoryDetail.createRoute(categoryName = "Lọc & khám phá quán ăn")
                    )
                },
                onNavigateToNotification = { navController.navigate(HomeNavRoute.Notification.route) },
                onNavigateToWeatherSuggestion = { weather ->
                    navController.navigate(
                        StudentNavRoute.WeatherSuggestion.createRoute(
                            lat = weather.lat,
                            lng = weather.lon,
                            cityName = weather.cityName
                        )
                    )
                },
                onNavigateToAllCategories = {
                    navController.navigate(HomeNavRoute.AllCategories.createRoute())
                },
                onNavigateToCategoryDetail = { category ->
                    navController.navigate(
                        HomeNavRoute.CategoryDetail.createRoute(
                            categoryId = category.categoryId,
                            categoryName = category.categoryName
                        )
                    )
                },
                onNavigateToLeaderboard = { navController.navigate(HomeNavRoute.Leaderboard.route) },
                onNavigateToPublicUserProfile = { userId ->
                    navController.navigate(StudentNavRoute.PublicUserProfile.createRoute(userId))
                },
                onNavigateToPlaceDetail = { place, lat, lng ->
                    navigateToPlaceDetail(place, place.placeId.orEmpty(), lat, lng, null)
                },
                onNavigateToPlaceDetailById = { placeId ->
                    navigateToPlaceDetail(null, placeId, 0.0, 0.0, null)
                },
                onNavigateToBudgetFiltered = { budgetCode ->
                    val budgetOpt = com.example.studentfood.feature.home.budget.resolveBudgetOption(budgetCode)
                    val label = budgetOpt?.let { "Quán ngon ${it.label}" }
                        ?: if (budgetCode >= 1000) "Ăn ngon dưới ${budgetCode / 1000}K" else "Lọc theo ngân sách"
                    navController.navigate(
                        HomeNavRoute.CategoryDetail.createRoute(
                            categoryName = label,
                            minPrice = budgetOpt?.minPrice,
                            maxPrice = budgetOpt?.maxPrice ?: budgetCode.takeIf { budgetOpt == null }
                        )
                    )
                },
                onNavigateToScenario = { scenarioItem ->
                    navController.navigate(
                        HomeNavRoute.CategoryDetail.createRoute(
                            categoryName = scenarioItem.title,
                            scenario = scenarioItem.id
                        )
                    )
                },
                onNavigateToDishCompare = { dishQuery ->
                    navController.navigate(HomeNavRoute.DishCompare.createRoute(dishQuery))
                },
                onNavigateToCategoryById = { categoryId ->
                    navController.navigate(
                        HomeNavRoute.CategoryDetail.createRoute(
                            categoryId = categoryId,
                            categoryName = "Khám phá danh mục"
                        )
                    )
                }
            )
        }

        // 1.15 DISH PRICE & PORTION COMPARISON (Priority #3 — Feature 1.3)
        composable(
            route = HomeNavRoute.DishCompare.route,
            arguments = listOf(
                navArgument(HomeNavRoute.DishCompare.ARG_QUERY) {
                    type = NavType.StringType
                    defaultValue = "Cơm gà"
                }
            )
        ) { entry ->
            val compareVm: DishComparisonViewModel = viewModel(
                viewModelStoreOwner = entry,
                factory = hiltFactory
            )
            val queryArg = entry.arguments?.getString(HomeNavRoute.DishCompare.ARG_QUERY)
                ?.let(Uri::decode)
                ?.takeIf { it.isNotBlank() }
                ?: "Cơm gà"
            val latLng = locationViewModel.getSelectedLatLng().value ?: locationViewModel.currentLatLng
            val address = locationViewModel.getSelectedAddress().value
            DishComparisonRoute(
                viewModel = compareVm,
                initialQuery = queryArg,
                userLat = latLng?.latitude,
                userLng = latLng?.longitude,
                areaLabel = address,
                onBack = { navController.popBackStack() },
                onOpenPlaceDetail = { pid ->
                    navigateToPlaceDetail(
                        null,
                        pid,
                        latLng?.latitude ?: 0.0,
                        latLng?.longitude ?: 0.0,
                        null
                    )
                }
            )
        }

        // 1.2 LOCATION SEARCH / PICKER
        composable(route = HomeNavRoute.Location.route) {
            LocationRoute(
                locationViewModel = locationViewModel,
                onBack = { navController.popBackStack() },
                onOpenMap = { navController.navigate(HomeNavRoute.Map.route) },
                onLocationConfirmed = { address, latLng ->
                    if (latLng != null) {
                        locationViewModel.setManualLocation(latLng, address)
                    }
                    navController.popBackStack()
                }
            )
        }

        // 1.3 HOME MAP PICKER
        composable(route = HomeNavRoute.Map.route) {
            MapRoute(
                locationViewModel = locationViewModel,
                weatherViewModel = weatherViewModel,
                placeViewModel = placeViewModel,
                onBack = { navController.popBackStack() },
                onConfirmLocation = { address, latLng ->
                    if (latLng != null) {
                        locationViewModel.setManualLocation(latLng, address)
                    }
                    val poppedToFeed = navController.popBackStack(HomeNavRoute.Feed.route, inclusive = false)
                    if (!poppedToFeed) {
                        navController.popBackStack()
                    }
                }
            )
        }

        // 1.4 SEARCH
        composable(route = HomeNavRoute.Search.route) { entry ->
            val searchVm: SearchViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            SearchRoute(
                viewModel = searchVm,
                locationViewModel = locationViewModel,
                onBack = { navController.popBackStack() },
                onNavigateToSearchResult = { query ->
                    navController.navigate(
                        HomeNavRoute.CategoryDetail.createRoute(
                            categoryId = null,
                            categoryName = "Tìm kiếm: $query",
                            searchQuery = query
                        )
                    )
                },
                onNavigateToCategory = { category ->
                    navController.navigate(
                        HomeNavRoute.CategoryDetail.createRoute(
                            categoryId = category.categoryId,
                            categoryName = category.categoryName
                        )
                    )
                },
                onNavigateToPlaceDetail = { place, lat, lng ->
                    navigateToPlaceDetail(place, place.placeId.orEmpty(), lat, lng, null)
                }
            )
        }

        // 1.5 ALL CATEGORIES
        composable(
            route = HomeNavRoute.AllCategories.route,
            arguments = listOf(
                navArgument(HomeNavRoute.AllCategories.ARG_TAB) {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) { entry ->
            val allCatVm: AllCategoriesViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            val tabRaw = entry.arguments?.getString(HomeNavRoute.AllCategories.ARG_TAB)
            AllCategoriesRoute(
                viewModel = allCatVm,
                initialTabIndex = resolveCategoryTabIndex(tabRaw),
                onBack = { navController.popBackStack() },
                onCategoryClick = { category ->
                    navController.navigate(
                        HomeNavRoute.CategoryDetail.createRoute(
                            categoryId = category.categoryId,
                            categoryName = category.categoryName
                        )
                    )
                }
            )
        }

        // 1.6 CATEGORY DETAIL / SEARCH RESULTS
        composable(
            route = HomeNavRoute.CategoryDetail.route,
            arguments = listOf(
                navArgument(HomeNavRoute.CategoryDetail.ARG_CATEGORY_ID) {
                    type = NavType.StringType
                    defaultValue = ""
                },
                navArgument(HomeNavRoute.CategoryDetail.ARG_CATEGORY_NAME) {
                    type = NavType.StringType
                    defaultValue = ""
                },
                navArgument(HomeNavRoute.CategoryDetail.ARG_SEARCH_QUERY) {
                    type = NavType.StringType
                    defaultValue = ""
                },
                navArgument(HomeNavRoute.CategoryDetail.ARG_MAX_PRICE) {
                    type = NavType.IntType
                    defaultValue = -1
                },
                navArgument(HomeNavRoute.CategoryDetail.ARG_MIN_PRICE) {
                    type = NavType.IntType
                    defaultValue = -1
                },
                navArgument(HomeNavRoute.CategoryDetail.ARG_SCENARIO) {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) { entry ->
            val detailVm: CategoryDetailViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            val args = entry.arguments
            val categoryId = args?.getString(HomeNavRoute.CategoryDetail.ARG_CATEGORY_ID)
                ?.let(Uri::decode)?.takeIf { it.isNotBlank() }
            val categoryName = args?.getString(HomeNavRoute.CategoryDetail.ARG_CATEGORY_NAME)
                ?.let(Uri::decode)?.takeIf { it.isNotBlank() }
            val searchQuery = args?.getString(HomeNavRoute.CategoryDetail.ARG_SEARCH_QUERY)
                ?.let(Uri::decode)?.takeIf { it.isNotBlank() }
            val initialMaxPrice = args?.getInt(HomeNavRoute.CategoryDetail.ARG_MAX_PRICE, -1) ?: -1
            val initialMinPrice = args?.getInt(HomeNavRoute.CategoryDetail.ARG_MIN_PRICE, -1) ?: -1
            val initialScenario = args?.getString(HomeNavRoute.CategoryDetail.ARG_SCENARIO)
                ?.let(Uri::decode)?.takeIf { it.isNotBlank() }

            LaunchedEffect(initialScenario, initialMinPrice, initialMaxPrice) {
                when {
                    !initialScenario.isNullOrBlank() -> {
                        val f = CategoryFilter().apply { applyScenario(initialScenario) }
                        detailVm.updateFilters(f)
                    }
                    initialMinPrice > 0 || initialMaxPrice > 0 -> {
                        val f = CategoryFilter().apply {
                            if (initialMinPrice > 0) minPrice = initialMinPrice.toFloat()
                            if (initialMaxPrice > 0) maxPrice = initialMaxPrice.toFloat()
                        }
                        detailVm.updateFilters(f)
                    }
                }
            }

            val returnedFilter by entry.savedStateHandle
                .getStateFlow<CategoryFilter?>(HomeNavRoute.KEY_FILTER_RESULT, null)
                .collectAsState()

            LaunchedEffect(returnedFilter) {
                val filter = returnedFilter ?: return@LaunchedEffect
                detailVm.updateFilters(filter)
                entry.savedStateHandle[HomeNavRoute.KEY_FILTER_RESULT] = null
            }

            CategoryDetailRoute(
                viewModel = detailVm,
                locationViewModel = locationViewModel,
                categoryId = categoryId,
                categoryName = categoryName,
                searchQuery = searchQuery,
                onBack = { navController.popBackStack() },
                onOpenAdvancedFilter = { currentFilter ->
                    entry.savedStateHandle[HomeNavRoute.KEY_FILTER_INITIAL] = copyFilter(currentFilter)
                    navController.navigate(HomeNavRoute.FilterCategory.route)
                },
                onPlaceClick = { place, lat, lng ->
                    navigateToPlaceDetail(place, place.placeId.orEmpty(), lat, lng, null)
                }
            )
        }

        // 1.7 FILTER CATEGORY
        composable(route = HomeNavRoute.FilterCategory.route) {
            val initialFilter = navController.previousBackStackEntry
                ?.savedStateHandle
                ?.get<CategoryFilter>(HomeNavRoute.KEY_FILTER_INITIAL)
                ?.let(::copyFilter)
                ?: CategoryFilter()

            FilterCategoryScreen(
                initialFilter = initialFilter,
                onBack = { navController.popBackStack() },
                onApplyFilter = { updated ->
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set(HomeNavRoute.KEY_FILTER_RESULT, updated)
                    navController.popBackStack()
                }
            )
        }

        // 1.8 LEADERBOARD
        composable(route = HomeNavRoute.Leaderboard.route) { entry ->
            val context = LocalContext.current
            val leaderboardVm: LeaderboardViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            LeaderboardRoute(
                viewModel = leaderboardVm,
                onBack = { navController.popBackStack() },
                onReviewComment = { item ->
                    val review = Review().apply {
                        setReviewId(item.id)
                        reviewText = item.reviewContent
                        authorName = item.getReviewerName()
                    }
                    callbacks.onOpenReviewComment(review)
                },
                onPostComment = { item ->
                    val post = Post().apply {
                        postId = item.id
                        content = item.contentSnippet
                        userName = item.authorName
                    }
                    callbacks.onOpenPostComment(post)
                },
                onShareText = { text -> openShareChooser(context, null, text) },
                onUserClick = { userId ->
                    navController.navigate(StudentNavRoute.PublicUserProfile.createRoute(userId))
                },
                onPlaceClick = { placeId ->
                    navigateToPlaceDetail(null, placeId, 0.0, 0.0, null)
                }
            )
        }

        // 1.9 NOTIFICATION LIST
        composable(route = HomeNavRoute.Notification.route) { entry ->
            val notificationVm: NotificationViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            NotificationRoute(
                viewModel = notificationVm,
                onBack = { navController.popBackStack() },
                onOpenNotification = { noti ->
                    val refId = noti.getRefId().orEmpty()
                    when {
                        noti.getType() == Notification.NotificationType.CHAT && refId.isNotEmpty() -> {
                            navController.navigate(
                                CommunityNavRoute.ChatDetail.createRoute(
                                    userId = refId,
                                    userName = noti.getTitle().orEmpty().ifBlank { "Trò chuyện" }
                                )
                            )
                        }
                        noti.getType() == Notification.NotificationType.FRIEND && refId.isNotEmpty() -> {
                            navController.navigate(StudentNavRoute.PublicUserProfile.createRoute(refId))
                        }
                        noti.getType() == Notification.NotificationType.GROUP && refId.isNotEmpty() -> {
                            navController.navigate(CommunityNavRoute.SquadDetail.createRoute(refId))
                        }
                        (noti.getType() == Notification.NotificationType.PLACE ||
                            "PLACE".equals(noti.getRefType(), ignoreCase = true)) && refId.isNotEmpty() -> {
                            navigateToPlaceDetail(null, refId, 0.0, 0.0, null)
                        }
                        (noti.getType() == Notification.NotificationType.REVIEW ||
                            "REVIEW".equals(noti.getRefType(), ignoreCase = true)) && refId.isNotEmpty() -> {
                            navController.navigate(StudentNavRoute.Review.createRoute(reviewId = refId))
                        }
                        noti.getType() == Notification.NotificationType.POST ||
                            "POST".equals(noti.getRefType(), ignoreCase = true) -> {
                            navController.navigate(StudentNavRoute.PostFeed.createRoute(myPostsOnly = false))
                        }
                        else -> {
                            navController.navigate(
                                HomeNavRoute.NotificationDetail.createRoute(
                                    title = noti.getTitle().orEmpty(),
                                    content = noti.getContent().orEmpty(),
                                    timeMillis = noti.getSendDate()
                                )
                            )
                        }
                    }
                }
            )
        }

        // 1.10 NOTIFICATION DETAIL
        composable(
            route = HomeNavRoute.NotificationDetail.route,
            arguments = listOf(
                navArgument(HomeNavRoute.NotificationDetail.ARG_TITLE) {
                    type = NavType.StringType
                    defaultValue = ""
                },
                navArgument(HomeNavRoute.NotificationDetail.ARG_CONTENT) {
                    type = NavType.StringType
                    defaultValue = ""
                },
                navArgument(HomeNavRoute.NotificationDetail.ARG_TIME) {
                    type = NavType.LongType
                    defaultValue = 0L
                }
            )
        ) { entry ->
            val args = entry.arguments
            val title = args?.getString(HomeNavRoute.NotificationDetail.ARG_TITLE)
                ?.let(Uri::decode).orEmpty()
            val content = args?.getString(HomeNavRoute.NotificationDetail.ARG_CONTENT)
                ?.let(Uri::decode).orEmpty()
            val timeMillis = args?.getLong(HomeNavRoute.NotificationDetail.ARG_TIME) ?: 0L

            NotificationDetailScreen(
                title = title,
                content = content,
                timeMillis = timeMillis,
                onBack = { navController.popBackStack() }
            )
        }

        // 1.11 WEATHER FOOD SUGGESTION
        composable(
            route = StudentNavRoute.WeatherSuggestion.route,
            arguments = listOf(
                navArgument(StudentNavRoute.WeatherSuggestion.ARG_LAT) {
                    type = NavType.StringType
                    defaultValue = "0.0"
                },
                navArgument(StudentNavRoute.WeatherSuggestion.ARG_LNG) {
                    type = NavType.StringType
                    defaultValue = "0.0"
                },
                navArgument(StudentNavRoute.WeatherSuggestion.ARG_CITY_NAME) {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) { entry ->
            val weatherSuggestionVm: WeatherSuggestionViewModel =
                viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            val args = entry.arguments
            val initialLat = args?.getString(StudentNavRoute.WeatherSuggestion.ARG_LAT)
                ?.let(Uri::decode)?.toDoubleOrNull() ?: 0.0
            val initialLng = args?.getString(StudentNavRoute.WeatherSuggestion.ARG_LNG)
                ?.let(Uri::decode)?.toDoubleOrNull() ?: 0.0
            val initialCity = args?.getString(StudentNavRoute.WeatherSuggestion.ARG_CITY_NAME)
                ?.let(Uri::decode)?.takeIf { it.isNotBlank() }

            WeatherFoodSuggestionRoute(
                viewModel = weatherSuggestionVm,
                locationViewModel = locationViewModel,
                weatherViewModel = weatherViewModel,
                initialLat = initialLat,
                initialLng = initialLng,
                initialCityName = initialCity,
                onBack = { navController.popBackStack() },
                onPlaceClick = { placeId, distanceLabel ->
                    navigateToPlaceDetail(null, placeId, 0.0, 0.0, distanceLabel)
                }
            )
        }
    }
}

// =================================================================================================
// TAB 2: NEARBY NESTED GRAPH
// =================================================================================================
private fun NavGraphBuilder.nearbyNestedGraph(
    navController: NavHostController,
    hiltFactory: ViewModelProvider.Factory,
    locationViewModel: LocationViewModel,
    placeViewModel: PlaceViewModel,
    navigateToPlaceDetail: (Place?, String, Double, Double, String?) -> Unit,
    openShareChooser: (Context, String?, String) -> Unit
) {
    navigation(
        route = StudentGraph.NEARBY,
        startDestination = StudentNavRoute.NearbyMain.route
    ) {
        composable(route = StudentNavRoute.NearbyMain.route) { entry ->
            val context = LocalContext.current
            val graphEntry = remember(entry) { navController.getBackStackEntry(StudentGraph.NEARBY) }
            val nearbyVm: NearbyViewModel = viewModel(viewModelStoreOwner = graphEntry, factory = hiltFactory)

            NearbyRoute(
                nearbyViewModel = nearbyVm,
                locationViewModel = locationViewModel,
                placeViewModel = placeViewModel,
                onSearchAddressClick = {
                    navController.navigate(HomeNavRoute.Location.route)
                },
                onNavigateToAddStreetFood = { lat, lng, address ->
                    navController.navigate(
                        StudentNavRoute.AddStreetFood.createRoute(lat, lng, address)
                    )
                },
                onNavigateToPlaceDetail = { place, refLat, refLng ->
                    navigateToPlaceDetail(place, place.placeId.orEmpty(), refLat, refLng, null)
                },
                onSharePlace = { shareText ->
                    openShareChooser(context, "Chia sẻ quán ăn", shareText)
                }
            )
        }

        composable(
            route = StudentNavRoute.AddStreetFood.route,
            arguments = listOf(
                navArgument(StudentNavRoute.AddStreetFood.ARG_LAT) {
                    type = NavType.StringType
                    defaultValue = "21.0282"
                },
                navArgument(StudentNavRoute.AddStreetFood.ARG_LNG) {
                    type = NavType.StringType
                    defaultValue = "105.8034"
                },
                navArgument(StudentNavRoute.AddStreetFood.ARG_ADDRESS) {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) { entry ->
            val context = LocalContext.current
            val graphEntry = remember(entry) { navController.getBackStackEntry(StudentGraph.NEARBY) }
            val nearbyVm: NearbyViewModel = viewModel(viewModelStoreOwner = graphEntry, factory = hiltFactory)
            val uiState by nearbyVm.uiState.collectAsState()

            val args = entry.arguments
            val initialLat = args?.getString(StudentNavRoute.AddStreetFood.ARG_LAT)?.toDoubleOrNull() ?: 21.0282
            val initialLng = args?.getString(StudentNavRoute.AddStreetFood.ARG_LNG)?.toDoubleOrNull() ?: 105.8034
            val initialAddress = args?.getString(StudentNavRoute.AddStreetFood.ARG_ADDRESS)?.let(Uri::decode).orEmpty()

            var resolvedLat by remember { mutableDoubleStateOf(initialLat) }
            var resolvedLng by remember { mutableDoubleStateOf(initialLng) }
            var resolvedAddress by remember { mutableStateOf(initialAddress) }
            var locationSyncVersion by remember { mutableIntStateOf(0) }
            var waitingForCurrentLoc by remember { mutableStateOf(false) }
            var sawGpsRequestStart by remember { mutableStateOf(false) }

            val liveLatLng by remember(locationViewModel) { locationViewModel.getSelectedLatLng().asFlow() }
                .collectAsState(initial = locationViewModel.getSelectedLatLng().value)
            val liveAddress by remember(locationViewModel) { locationViewModel.getSelectedAddress().asFlow() }
                .collectAsState(initial = locationViewModel.getSelectedAddress().value)
            val isLocatingGps by remember(locationViewModel) {
                locationViewModel.getCurrentLocationRequestInProgress().asFlow()
            }.collectAsState(initial = false)
            val geocodingHelper = remember(context) { GeocodingHelper(context) }

            fun applyCurrentLocation(target: LatLng) {
                resolvedLat = target.latitude
                resolvedLng = target.longitude
                geocodingHelper.getAddress(target) { addr ->
                    waitingForCurrentLoc = false
                    if (!addr.isNullOrBlank()) {
                        resolvedAddress = addr
                        locationSyncVersion++
                        Toast.makeText(context, "Đã lấy địa chỉ từ vị trí hiện tại", Toast.LENGTH_SHORT).show()
                    } else if (!liveAddress.isNullOrBlank() && liveAddress != "Đang xác định vị trí...") {
                        resolvedAddress = liveAddress!!
                        locationSyncVersion++
                        Toast.makeText(context, "Đã lấy địa chỉ từ vị trí hiện tại", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Không thể lấy tên địa chỉ tại vị trí này", Toast.LENGTH_SHORT).show()
                    }
                }
            }

            LaunchedEffect(waitingForCurrentLoc, isLocatingGps, liveLatLng, liveAddress) {
                if (!waitingForCurrentLoc) {
                    sawGpsRequestStart = false
                    return@LaunchedEffect
                }
                if (isLocatingGps == true) {
                    sawGpsRequestStart = true
                    return@LaunchedEffect
                }
                if (sawGpsRequestStart) {
                    sawGpsRequestStart = false
                    val target = locationViewModel.currentLatLng ?: liveLatLng
                    if (target != null) {
                        applyCurrentLocation(target)
                    } else {
                        waitingForCurrentLoc = false
                        Toast.makeText(context, "Chưa xác định được vị trí GPS hiện tại", Toast.LENGTH_SHORT).show()
                    }
                }
            }

            LaunchedEffect(waitingForCurrentLoc) {
                if (waitingForCurrentLoc) {
                    kotlinx.coroutines.delay(500L)
                    if (waitingForCurrentLoc && !sawGpsRequestStart && isLocatingGps != true) {
                        val target = locationViewModel.currentLatLng ?: liveLatLng
                        if (target != null) {
                            applyCurrentLocation(target)
                        } else {
                            waitingForCurrentLoc = false
                            Toast.makeText(context, "Chưa xác định được vị trí GPS hiện tại", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }

            val locationPermLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { granted ->
                if (granted) {
                    waitingForCurrentLoc = true
                    locationViewModel.getCurrentLocation()
                } else {
                    Toast.makeText(
                        context,
                        "Cần quyền vị trí để lấy địa chỉ hiện tại",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            LaunchedEffect(uiState.errorMessage) {
                val msg = uiState.errorMessage
                if (!msg.isNullOrBlank()) {
                    Toast.makeText(context, "Lỗi: $msg", Toast.LENGTH_SHORT).show()
                    nearbyVm.clearError()
                }
            }

            QuickPinStreetFoodSheet(
                latitude = resolvedLat,
                longitude = resolvedLng,
                currentAddress = resolvedAddress,
                isSubmitting = uiState.isPinningStreetSpot,
                isLocatingAddress = waitingForCurrentLoc || isLocatingGps == true,
                locationSyncVersion = locationSyncVersion,
                onUseCurrentLocation = {
                    if (!LocationHelper.hasLocationPermission(context)) {
                        locationPermLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                    } else {
                        waitingForCurrentLoc = true
                        locationViewModel.getCurrentLocation()
                    }
                },
                onDismiss = { navController.popBackStack() },
                onSubmit = { payload ->
                    nearbyVm.pinStreetFoodSpot(payload) {
                        navController.popBackStack()
                    }
                }
            )
        }
    }
}

// =================================================================================================
// TAB 3: COMMUNITY NESTED GRAPH
// =================================================================================================
private fun NavGraphBuilder.communityNestedGraph(
    navController: NavHostController,
    hiltFactory: ViewModelProvider.Factory,
    deps: StudentNavDeps,
    callbacks: StudentNavCallbacks,
    navigateToPlaceDetail: (Place?, String, Double, Double, String?) -> Unit,
    openShareChooser: (Context, String?, String) -> Unit
) {
    navigation(
        route = StudentGraph.COMMUNITY,
        startDestination = StudentNavRoute.CommunityMain.route
    ) {
        // 3.1 COMMUNITY MAIN (5 Tabs + Drawer)
        composable(
            route = StudentNavRoute.CommunityMain.route,
            arguments = listOf(
                navArgument(StudentNavRoute.CommunityMain.ARG_TAB) {
                    type = NavType.IntType
                    defaultValue = 0
                },
                navArgument(StudentNavRoute.CommunityMain.ARG_POST_ID) {
                    type = NavType.StringType
                    defaultValue = ""
                },
                navArgument(StudentNavRoute.CommunityMain.ARG_VIDEO_POST_ID) {
                    type = NavType.StringType
                    defaultValue = ""
                },
                navArgument(StudentNavRoute.CommunityMain.ARG_FROM_SAVED) {
                    type = NavType.BoolType
                    defaultValue = false
                }
            )
        ) { entry ->
            val context = LocalContext.current
            val communityVm: CommunityViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            val user = deps.userRepository.getCurrentUser()
            val userName = user?.fullName?.takeIf { it.isNotBlank() } ?: "Sinh viên"
            val userEmail = user?.email.orEmpty()

            val args = entry.arguments
            val initialTab = args?.getInt(StudentNavRoute.CommunityMain.ARG_TAB, 0) ?: 0
            val targetPostId = args?.getString(StudentNavRoute.CommunityMain.ARG_POST_ID)
                ?.let(Uri::decode)?.takeIf { it.isNotBlank() }
            val targetVideoPostId = args?.getString(StudentNavRoute.CommunityMain.ARG_VIDEO_POST_ID)
                ?.let(Uri::decode)?.takeIf { it.isNotBlank() }
            val fromSaved = args?.getBoolean(StudentNavRoute.CommunityMain.ARG_FROM_SAVED, false) ?: false

            CommunityRoute(
                communityViewModel = communityVm,
                userName = userName,
                userEmail = userEmail,
                initialTab = initialTab,
                initialTargetPostId = targetPostId,
                initialTargetVideoPostId = targetVideoPostId,
                fromSaved = fromSaved,
                onShowBottomNavChanged = callbacks.onCommunityShowBottomNavChanged,
                onReturnToSaved = {
                    if (!navController.popBackStack()) {
                        navController.navigateToStudentTab(StudentTab.Saved)
                    }
                },
                onOpenLogin = callbacks.onNavigateToLogin,
                onOpenSelectUniversity = callbacks.onNavigateToSelectUniversity,
                onOpenSearch = { navController.navigate(CommunityNavRoute.Search.route) },
                onOpenChatList = { navController.navigate(CommunityNavRoute.ChatList.route) },
                onOpenChatDetail = { uid, name ->
                    navController.navigate(CommunityNavRoute.ChatDetail.createRoute(uid, name))
                },
                onOpenMyPosts = {
                    navController.navigate(StudentNavRoute.PostFeed.createRoute(myPostsOnly = true))
                },
                onOpenSavedPosts = {
                    navController.navigate(StudentNavRoute.SavedMain.createRoute("posts"))
                },
                onOpenSavedVideos = {
                    navController.navigate(StudentNavRoute.SavedMain.createRoute("videos"))
                },
                onOpenMyReviews = {
                    navController.navigate(StudentNavRoute.Review.createRoute(myReviews = true))
                },
                onOpenSettings = {
                    navController.navigate(StudentNavRoute.Settings.route)
                },
                onOpenSquadDetail = { squad ->
                    navController.navigate(CommunityNavRoute.SquadDetail.createRoute(squad.id ?: "sq_1"))
                },
                onOpenComment = callbacks.onOpenPostComment,
                onSharePost = { post ->
                    val shareText = buildString {
                        if (!post.userName.isNullOrBlank()) append("${post.userName} chia sẻ:\n")
                        if (!post.displayTitle.isNullOrBlank()) append("${post.displayTitle}\n")
                        if (!post.content.isNullOrBlank()) append(post.content)
                        append("\n\n— Từ app StudentFood")
                    }
                    openShareChooser(context, "Chia sẻ từ StudentFood", shareText)
                },
                onOpenUserProfile = { userId, reviewCount ->
                    navController.navigate(
                        StudentNavRoute.PublicUserProfile.createRoute(userId, reviewCount)
                    )
                },
                onOpenPlaceDetail = { place, placeId, refLat, refLng ->
                    navigateToPlaceDetail(place, placeId, refLat, refLng, null)
                },
                onOpenImageFull = { imageUrl ->
                    navController.navigate(StudentNavRoute.ImageFull.createRoute(imageUrl))
                },
                onOpenVideoPlayer = callbacks.onOpenVideoPlayer,
                onShareText = { text -> openShareChooser(context, null, text) },
                onOpenFoodBuddyChat = { requestId ->
                    navController.navigate(CommunityNavRoute.FoodBuddyChat.createRoute(requestId))
                }
            )
        }

        // 3.2 COMMUNITY SEARCH
        composable(route = CommunityNavRoute.Search.route) { entry ->
            val context = LocalContext.current
            val searchVm: CommunitySearchViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            CommunitySearchRoute(
                viewModel = searchVm,
                onBack = { navController.popBackStack() },
                onOpenSquadDetail = { squad ->
                    navController.navigate(CommunityNavRoute.SquadDetail.createRoute(squad.id ?: "sq_1"))
                },
                onOpenUserProfile = { userId, reviewCount ->
                    navController.navigate(
                        StudentNavRoute.PublicUserProfile.createRoute(userId, reviewCount)
                    )
                },
                onOpenComment = callbacks.onOpenPostComment,
                onSharePost = { post ->
                    val shareText = "${post.userName.orEmpty()} chia sẻ:\n${post.content.orEmpty()}\n\n— Từ app StudentFood"
                    openShareChooser(context, "Chia sẻ từ StudentFood", shareText)
                },
                onOpenImageFull = { imageUrl ->
                    navController.navigate(StudentNavRoute.ImageFull.createRoute(imageUrl))
                },
                onOpenVideoPlayer = callbacks.onOpenVideoPlayer
            )
        }

        // 3.3 CHAT LIST
        composable(route = CommunityNavRoute.ChatList.route) { entry ->
            val chatListVm: ChatListViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            val currentUserId = resolveCurrentUserId(deps.userRepository)
            ChatListRoute(
                viewModel = chatListVm,
                currentUserId = currentUserId,
                onBack = { navController.popBackStack() },
                onOpenChatDetail = { uid, name ->
                    navController.navigate(CommunityNavRoute.ChatDetail.createRoute(uid, name))
                }
            )
        }

        // 3.4 CHAT DETAIL (1-1)
        composable(
            route = CommunityNavRoute.ChatDetail.route,
            arguments = listOf(
                navArgument("userId") { type = NavType.StringType },
                navArgument("userName") {
                    type = NavType.StringType
                    defaultValue = "Trò chuyện"
                }
            )
        ) { entry ->
            val chatDetailVm: ChatDetailViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            val currentUserId = resolveCurrentUserId(deps.userRepository)
            val receiverId = entry.arguments?.getString("userId")?.let(Uri::decode).orEmpty()
            val receiverName = entry.arguments?.getString("userName")?.let(Uri::decode).orEmpty()
                .ifBlank { "Trò chuyện" }

            ChatDetailRoute(
                viewModel = chatDetailVm,
                currentUserId = currentUserId,
                receiverId = receiverId,
                receiverName = receiverName,
                onBack = { navController.popBackStack() }
            )
        }

        // 3.5 MY POSTS / STANDALONE POST FEED
        composable(
            route = StudentNavRoute.PostFeed.route,
            arguments = listOf(
                navArgument(StudentNavRoute.PostFeed.ARG_MY_POSTS_ONLY) {
                    type = NavType.BoolType
                    defaultValue = true
                }
            )
        ) { entry ->
            val context = LocalContext.current
            val postVm: PostViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            val myPostsOnly = entry.arguments?.getBoolean(StudentNavRoute.PostFeed.ARG_MY_POSTS_ONLY, true) ?: true

            var postSheetOpen by remember { mutableStateOf(false) }
            var postToEdit by remember { mutableStateOf<Post?>(null) }

            PostFeedRoute(
                viewModel = postVm,
                myPostsOnly = myPostsOnly,
                showTopBar = true,
                reserveBottomNavSpace = false,
                onBack = { navController.popBackStack() },
                onOpenCreatePost = { edit ->
                    postToEdit = edit
                    postSheetOpen = true
                },
                onOpenComment = callbacks.onOpenPostComment,
                onSharePost = { post ->
                    val shareText = "${post.userName.orEmpty()} chia sẻ:\n${post.content.orEmpty()}\n\n— Từ app StudentFood"
                    openShareChooser(context, "Chia sẻ từ StudentFood", shareText)
                },
                onOpenUserProfile = { uid ->
                    navController.navigate(StudentNavRoute.PublicUserProfile.createRoute(uid))
                },
                onOpenImageFull = { imageUrl ->
                    navController.navigate(StudentNavRoute.ImageFull.createRoute(imageUrl))
                },
                onOpenVideoPlayer = callbacks.onOpenVideoPlayer
            )

            if (postSheetOpen) {
                val createVm: CreatePostViewModel = viewModel(
                    key = "student_my_posts_create_${postToEdit?.postId ?: "new"}",
                    viewModelStoreOwner = entry,
                    factory = hiltFactory
                )
                CreatePostSheet(
                    viewModel = createVm,
                    postToEdit = postToEdit,
                    onDismiss = {
                        postSheetOpen = false
                        postToEdit = null
                    },
                    onPostCreated = {
                        if (myPostsOnly) postVm.loadCurrentUserPosts() else postVm.loadAllPosts()
                    }
                )
            }
        }

        // 3.6 FOODIE SQUAD DETAIL
        composable(
            route = CommunityNavRoute.SquadDetail.route,
            arguments = listOf(navArgument("squadId") { type = NavType.StringType })
        ) { entry ->
            val squadVm: FoodieSquadDetailViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            val squadId = entry.arguments?.getString("squadId")?.let(Uri::decode) ?: "sq_1"

            FoodieSquadDetailRoute(
                viewModel = squadVm,
                squadId = squadId,
                onBack = { navController.popBackStack() },
                onOpenSquadChat = { id, name, emoji, memberCount ->
                    navController.navigate(
                        CommunityNavRoute.SquadChat.createRoute(id, name, emoji, memberCount)
                    )
                },
                onOpenPlaceDetail = { placeId ->
                    navigateToPlaceDetail(null, placeId, 0.0, 0.0, null)
                },
                onOpenUserProfile = { uid ->
                    navController.navigate(StudentNavRoute.PublicUserProfile.createRoute(uid))
                }
            )
        }

        // 3.7 SQUAD CHAT
        composable(
            route = CommunityNavRoute.SquadChat.route,
            arguments = listOf(
                navArgument("squadId") {
                    type = NavType.StringType
                    defaultValue = "sq_1"
                },
                navArgument("squadName") {
                    type = NavType.StringType
                    defaultValue = "Hội nhóm ẩm thực"
                },
                navArgument("squadEmoji") {
                    type = NavType.StringType
                    defaultValue = "🍢"
                },
                navArgument("memberCount") {
                    type = NavType.IntType
                    defaultValue = 48
                }
            )
        ) { entry ->
            val squadChatVm: SquadChatViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            val args = entry.arguments
            SquadChatRoute(
                viewModel = squadChatVm,
                squadId = args?.getString("squadId")?.let(Uri::decode) ?: "sq_1",
                squadName = args?.getString("squadName")?.let(Uri::decode) ?: "Hội nhóm ẩm thực",
                squadEmoji = args?.getString("squadEmoji")?.let(Uri::decode) ?: "🍢",
                memberCount = args?.getInt("memberCount") ?: 48,
                onBack = { navController.popBackStack() }
            )
        }

        // 3.8 FOOD BUDDY TEMPORARY GROUP CHAT
        composable(
            route = CommunityNavRoute.FoodBuddyChat.route,
            arguments = listOf(navArgument("requestId") { type = NavType.StringType })
        ) { entry ->
            val buddyChatVm: FoodBuddyChatViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            val requestId = entry.arguments?.getString("requestId")?.let(Uri::decode).orEmpty()
            FoodBuddyChatRoute(
                viewModel = buddyChatVm,
                requestId = requestId,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

// =================================================================================================
// TAB 4: SAVED NESTED GRAPH
// =================================================================================================
private fun NavGraphBuilder.savedNestedGraph(
    navController: NavHostController,
    hiltFactory: ViewModelProvider.Factory,
    callbacks: StudentNavCallbacks,
    navigateToPlaceDetail: (Place?, String, Double, Double, String?) -> Unit,
    openShareChooser: (Context, String?, String) -> Unit
) {
    navigation(
        route = StudentGraph.SAVED,
        startDestination = StudentNavRoute.SavedMain.route
    ) {
        composable(
            route = StudentNavRoute.SavedMain.route,
            arguments = listOf(
                navArgument(StudentNavRoute.SavedMain.ARG_FILTER) {
                    type = NavType.StringType
                    defaultValue = "all"
                }
            )
        ) { entry ->
            val context = LocalContext.current
            val savedVm: SavedViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            val initialFilter = entry.arguments?.getString(StudentNavRoute.SavedMain.ARG_FILTER)
                ?.let(Uri::decode) ?: "all"

            SavedRoute(
                viewModel = savedVm,
                initialFilterKey = initialFilter,
                onNavigateToPlaceDetail = { placeId, place ->
                    navigateToPlaceDetail(place, placeId, 0.0, 0.0, null)
                },
                onNavigateToCommunityPost = { post ->
                    val isVideo = post.hasVideo() || !post.videoUrl.isNullOrBlank()
                    navController.navigate(
                        StudentNavRoute.CommunityMain.createRoute(
                            tab = if (isVideo) 1 else 0,
                            postId = if (isVideo) null else post.postId,
                            videoPostId = if (isVideo) post.postId else null,
                            fromSaved = true
                        )
                    )
                },
                onOpenImageFull = { imageUrl ->
                    navController.navigate(StudentNavRoute.ImageFull.createRoute(imageUrl))
                },
                onOpenVideoPlayer = callbacks.onOpenVideoPlayer,
                onOpenPostComment = callbacks.onOpenPostComment,
                onOpenReviewComment = { review ->
                    val dummyPost = Post().apply {
                        postId = review.reviewId
                        userName = review.authorName
                        commentCount = review.commentCount
                    }
                    callbacks.onOpenPostComment(dummyPost)
                },
                onShareText = { subject, text ->
                    openShareChooser(context, subject, text)
                }
            )
        }
    }
}

// =================================================================================================
// TAB 5: PROFILE NESTED GRAPH
// =================================================================================================
private fun NavGraphBuilder.profileNestedGraph(
    navController: NavHostController,
    activity: FragmentActivity,
    hiltFactory: ViewModelProvider.Factory,
    deps: StudentNavDeps,
    callbacks: StudentNavCallbacks,
    navigateToPlaceDetail: (Place?, String, Double, Double, String?) -> Unit
) {
    navigation(
        route = StudentGraph.PROFILE,
        startDestination = StudentNavRoute.ProfileMain.route
    ) {
        // 5.1 PROFILE MAIN
        composable(route = StudentNavRoute.ProfileMain.route) { entry ->
            val context = LocalContext.current
            val graphEntry = remember(entry) { navController.getBackStackEntry(StudentGraph.PROFILE) }
            val profileVm: ProfileViewModel = viewModel(viewModelStoreOwner = graphEntry, factory = hiltFactory)

            ProfileRoute(
                viewModel = profileVm,
                hostActivityProvider = { activity },
                onOpenEditProfile = {
                    navController.navigate(StudentNavRoute.EditProfile.route)
                },
                onOpenPointsTitles = {
                    navController.navigate(StudentNavRoute.PointsTitles.route)
                },
                onSelectOwnerManageTab = {
                    Toast.makeText(
                        context,
                        "Tính năng quản lý cửa hàng thuộc giao diện Chủ quán",
                        Toast.LENGTH_SHORT
                    ).show()
                },
                onNavigateMenuItem = { itemId, _, _ ->
                    when (itemId) {
                        ProfileMenuIds.NOTIFICATION -> {
                            navController.navigate(HomeNavRoute.Notification.route)
                        }
                        ProfileMenuIds.MY_CLAIMS -> {
                            navController.navigate(StudentNavRoute.OwnerClaims.route)
                        }
                        ProfileMenuIds.BECOME_OWNER -> {
                            navController.navigate(StudentNavRoute.BecomeOwner.route)
                        }
                        ProfileMenuIds.MY_POSTS -> {
                            navController.navigate(StudentNavRoute.PostFeed.createRoute(myPostsOnly = true))
                        }
                        ProfileMenuIds.SAVED_POSTS -> {
                            navController.navigate(StudentNavRoute.SavedMain.createRoute("posts"))
                        }
                        ProfileMenuIds.SAVED_VIDEOS -> {
                            navController.navigate(StudentNavRoute.SavedMain.createRoute("videos"))
                        }
                        ProfileMenuIds.JOINED_GROUPS -> {
                            navController.navigate(StudentNavRoute.CommunityMain.createRoute(tab = 2))
                        }
                        ProfileMenuIds.MY_REVIEW -> {
                            navController.navigate(StudentNavRoute.Review.createRoute(myReviews = true))
                        }
                        ProfileMenuIds.FAVORITES -> {
                            navController.navigate(StudentNavRoute.SavedMain.createRoute("places"))
                        }
                        ProfileMenuIds.ACTIVITY_HISTORY -> {
                            navController.navigateToStudentTab(StudentTab.Saved)
                        }
                        ProfileMenuIds.PROMOTION -> {
                            navController.navigate(StudentNavRoute.SavedMain.createRoute("deals"))
                        }
                        ProfileMenuIds.SUPPORT -> {
                            navController.navigate(StudentNavRoute.HelpCenter.route)
                        }
                        ProfileMenuIds.POLICY -> {
                            navController.navigate(StudentNavRoute.TermsPolicy.route)
                        }
                        ProfileMenuIds.SETTINGS -> {
                            navController.navigate(StudentNavRoute.Settings.route)
                        }
                    }
                },
                onRedirectToLogin = callbacks.onNavigateToLogin
            )
        }

        // 5.2 EDIT PROFILE
        composable(route = StudentNavRoute.EditProfile.route) { entry ->
            val editVm: EditProfileViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            val currentUser = remember { deps.userRepository.getCurrentUser() }
            EditProfileRoute(
                viewModel = editVm,
                initialUser = currentUser,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // 5.2.5 ĐIỂM THƯỞNG & DANH HIỆU ĐIỂM
        composable(route = StudentNavRoute.PointsTitles.route) { entry ->
            val graphEntry = remember(entry) { navController.getBackStackEntry(StudentGraph.PROFILE) }
            val profileVm: ProfileViewModel = viewModel(viewModelStoreOwner = graphEntry, factory = hiltFactory)
            PointsTitlesRoute(
                viewModel = profileVm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // 5.3 PUBLIC USER PROFILE
        composable(
            route = StudentNavRoute.PublicUserProfile.route,
            arguments = listOf(
                navArgument(StudentNavRoute.PublicUserProfile.ARG_USER_ID) {
                    type = NavType.StringType
                },
                navArgument(StudentNavRoute.PublicUserProfile.ARG_REVIEW_COUNT) {
                    type = NavType.IntType
                    defaultValue = 0
                }
            )
        ) { entry ->
            val socialVm: PublicProfileSocialViewModel =
                viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            val userId = entry.arguments?.getString(StudentNavRoute.PublicUserProfile.ARG_USER_ID)
                ?.let(Uri::decode)
            val reviewCount = entry.arguments?.getInt(StudentNavRoute.PublicUserProfile.ARG_REVIEW_COUNT) ?: 0

            PublicUserProfileRoute(
                viewModel = socialVm,
                userId = userId,
                reviewCount = reviewCount,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToChat = { targetId, targetName ->
                    navController.navigate(CommunityNavRoute.ChatDetail.createRoute(targetId, targetName))
                },
                onOpenCommentSheet = callbacks.onOpenPostComment,
                onOpenImageFull = { imageUrl ->
                    navController.navigate(StudentNavRoute.ImageFull.createRoute(imageUrl))
                },
                onOpenVideoPlayer = callbacks.onOpenVideoPlayer
            )
        }

        // 5.4 BECOME OWNER
        composable(route = StudentNavRoute.BecomeOwner.route) { entry ->
            val becomeOwnerVm: BecomeOwnerViewModel =
                viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            BecomeOwnerRoute(
                viewModel = becomeOwnerVm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // 5.6 OWNER CLAIMS
        composable(route = StudentNavRoute.OwnerClaims.route) { entry ->
            val context = LocalContext.current
            val claimVm: PlaceClaimViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            OwnerClaimsRoute(
                viewModel = claimVm,
                userRepository = deps.userRepository,
                onNavigateBack = { navController.popBackStack() },
                onOpenClaimDetail = { claim ->
                    Toast.makeText(
                        context,
                        "Yêu cầu #${claim.claimId} • Trạng thái: ${claim.status.orEmpty()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            )
        }

        // 5.7 SETTINGS
        composable(route = StudentNavRoute.Settings.route) {
            val context = LocalContext.current
            val prefs = remember(context) {
                context.getSharedPreferences(DarkModeAnimationHelper.PREF_NAME, Context.MODE_PRIVATE)
            }
            var isDarkMode by remember { mutableStateOf(DarkModeAnimationHelper.isDarkMode(context)) }
            var notificationsEnabled by remember {
                mutableStateOf(prefs.getBoolean(KEY_NOTIFICATIONS_ENABLED, true))
            }

            SettingsScreen(
                isDarkMode = isDarkMode,
                notificationsEnabled = notificationsEnabled,
                onBackClick = { navController.popBackStack() },
                onPersonalInfoClick = {
                    if (deps.userRepository.getCurrentUser() == null) {
                        Toast.makeText(
                            context,
                            "Vui lòng đăng nhập để xem thông tin cá nhân",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        navController.navigate(StudentNavRoute.EditProfile.route)
                    }
                },
                onPrivacyClick = { navController.navigate(StudentNavRoute.TermsPolicy.route) },
                onNotificationsToggle = { enabled ->
                    notificationsEnabled = enabled
                    prefs.edit().putBoolean(KEY_NOTIFICATIONS_ENABLED, enabled).apply()
                    Toast.makeText(
                        context,
                        if (enabled) "Đã bật thông báo" else "Đã tắt thông báo",
                        Toast.LENGTH_SHORT
                    ).show()
                },
                onDarkModeToggle = { enabled ->
                    isDarkMode = enabled
                    DarkModeAnimationHelper.startCloseCurtainAnimation(activity, enabled)
                },
                onFeedbackClick = { navController.navigate(StudentNavRoute.Feedback.route) },
                onAboutClick = { navController.navigate(StudentNavRoute.About.route) }
            )
        }

        // 5.8 HELP CENTER
        composable(route = StudentNavRoute.HelpCenter.route) {
            val context = LocalContext.current
            HelpCenterScreen(
                onBackClick = { navController.popBackStack() },
                onFaqClick = { navController.navigate(StudentNavRoute.Faq.route) },
                onFeedbackClick = { navController.navigate(StudentNavRoute.Feedback.route) },
                onCallSupportClick = {
                    try {
                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:19001234")))
                    } catch (_: Exception) {
                        Toast.makeText(context, "Hotline hỗ trợ: 1900 1234", Toast.LENGTH_SHORT).show()
                    }
                },
                onEmailSupportClick = {
                    try {
                        val intent = Intent(Intent.ACTION_SENDTO).apply {
                            data = Uri.parse("mailto:support@studentfood.vn")
                            putExtra(Intent.EXTRA_SUBJECT, "[StudentFood] Yêu cầu hỗ trợ")
                        }
                        context.startActivity(intent)
                    } catch (_: Exception) {
                        Toast.makeText(
                            context,
                            "Email hỗ trợ: support@studentfood.vn",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            )
        }

        // 5.9 ABOUT
        composable(route = StudentNavRoute.About.route) {
            val context = LocalContext.current
            val versionName = remember(context) {
                try {
                    context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0.0"
                } catch (_: Exception) {
                    "1.0.0"
                }
            }
            AboutScreen(
                versionName = versionName,
                onBackClick = { navController.popBackStack() },
                onTermsClick = { navController.navigate(StudentNavRoute.TermsPolicy.route) },
                onPrivacyClick = { navController.navigate(StudentNavRoute.TermsPolicy.route) },
                onWebsiteClick = {
                    try {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, Uri.parse("https://www.facebook.com/sonbanda11"))
                        )
                    } catch (_: Exception) {
                        Toast.makeText(context, "Không tìm thấy trình duyệt web", Toast.LENGTH_SHORT).show()
                    }
                }
            )
        }

        // 5.10 FEEDBACK
        composable(route = StudentNavRoute.Feedback.route) {
            val context = LocalContext.current
            FeedbackScreen(
                onBackClick = { navController.popBackStack() },
                onSubmitFeedback = { typeLabel, _ ->
                    Toast.makeText(
                        context,
                        "Cảm ơn góp ý ($typeLabel) của bạn! Đội ngũ StudentFood đã ghi nhận.",
                        Toast.LENGTH_LONG
                    ).show()
                    navController.popBackStack()
                }
            )
        }

        // 5.11 TERMS & POLICY
        composable(route = StudentNavRoute.TermsPolicy.route) {
            val context = LocalContext.current
            var termsText by remember { mutableStateOf("") }
            var privacyText by remember { mutableStateOf("") }

            LaunchedEffect(Unit) {
                val (terms, privacy) = withContext(Dispatchers.IO) {
                    readRawUtf8(context, R.raw.terms) to readRawUtf8(context, R.raw.privacy_policy)
                }
                termsText = terms
                privacyText = privacy
            }

            TermsPolicyScreen(
                termsText = termsText,
                privacyText = privacyText,
                onBackClick = { navController.popBackStack() }
            )
        }

        // 5.12 FAQ
        composable(route = StudentNavRoute.Faq.route) {
            FaqScreen(
                items = DEFAULT_FAQ_ITEMS,
                onBackClick = { navController.popBackStack() },
                onContactSupportClick = { navController.navigate(StudentNavRoute.Feedback.route) }
            )
        }
    }
}

// =================================================================================================
// SHARED CROSS-TAB DESTINATIONS (Tự động ẩn Bottom Navigation)
// =================================================================================================
private fun NavGraphBuilder.sharedStudentDestinations(
    navController: NavHostController,
    hiltFactory: ViewModelProvider.Factory,
    locationViewModel: LocationViewModel,
    deps: StudentNavDeps,
    callbacks: StudentNavCallbacks,
    latestReviewCommentEvent: ReviewCommentEvent?,
    onReviewCommentEventConsumed: () -> Unit
) {
    // 1. PLACE DETAIL
    composable(
        route = StudentNavRoute.PlaceDetail.route,
        arguments = listOf(
            navArgument(StudentNavRoute.PlaceDetail.ARG_PLACE_ID) {
                type = NavType.StringType
            },
            navArgument(StudentNavRoute.PlaceDetail.ARG_LAT) {
                type = NavType.StringType
                defaultValue = "0.0"
            },
            navArgument(StudentNavRoute.PlaceDetail.ARG_LNG) {
                type = NavType.StringType
                defaultValue = "0.0"
            },
            navArgument(StudentNavRoute.PlaceDetail.ARG_DISTANCE) {
                type = NavType.StringType
                defaultValue = ""
            },
            navArgument(StudentNavRoute.PlaceDetail.ARG_HAS_HOLDER) {
                type = NavType.BoolType
                defaultValue = false
            }
        )
    ) { entry ->
        val detailVm: PlaceDetailViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
        val highlightVm: PlaceHighlightViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)

        val args = entry.arguments
        val placeId = args?.getString(StudentNavRoute.PlaceDetail.ARG_PLACE_ID)
            ?.let(Uri::decode).orEmpty()
        val lat = args?.getString(StudentNavRoute.PlaceDetail.ARG_LAT)
            ?.let(Uri::decode)?.toDoubleOrNull() ?: 0.0
        val lng = args?.getString(StudentNavRoute.PlaceDetail.ARG_LNG)
            ?.let(Uri::decode)?.toDoubleOrNull() ?: 0.0
        val distance = args?.getString(StudentNavRoute.PlaceDetail.ARG_DISTANCE)
            ?.let(Uri::decode)?.takeIf { it.isNotBlank() }
        val hasHolder = args?.getBoolean(StudentNavRoute.PlaceDetail.ARG_HAS_HOLDER, false) ?: false

        LaunchedEffect(entry.id) {
            val initBundle = Bundle().apply {
                classLoader = Place::class.java.classLoader
                putString(Constants.EXTRA_PLACE_ID, placeId)
                putString("place_id", placeId)
                putString("extra_place_id", placeId)
                putString("placeId", placeId)
                if (hasHolder) {
                    val cached = PlaceTransferHolder.getPlaceById(placeId)
                    if (cached != null) {
                        putParcelable(Constants.EXTRA_PLACE, cached)
                        putString(Constants.DATA_TYPE, Constants.TYPE_OSM_PLACE)
                    }
                }
                if (lat != 0.0 || lng != 0.0) {
                    putDouble(Constants.EXTRA_USER_LAT, lat)
                    putDouble(Constants.EXTRA_USER_LNG, lng)
                }
                if (!distance.isNullOrBlank()) {
                    putString(Constants.EXTRA_PLACE_DISTANCE, distance)
                }
            }
            detailVm.initFromBundle(initBundle)
        }

        PlaceDetailRoute(
            viewModel = detailVm,
            highlightViewModel = highlightVm,
            userRepository = deps.userRepository,
            contributionRepository = deps.contributionRepository,
            menuItemRepository = deps.menuItemRepository,
            storageDataSource = deps.storageDataSource,
            onNavigateBack = { navController.popBackStack() },
            onNavigateToReview = { pid, _, totalReviews ->
                navController.navigate(
                    StudentNavRoute.Review.createRoute(
                        placeId = pid,
                        totalReviews = totalReviews
                    )
                )
            },
            onNavigateToReport = { pid, placeName, placeAddress ->
                navController.navigate(
                    StudentNavRoute.ReportPlace.createRoute(
                        placeId = pid,
                        placeName = placeName,
                        placeAddress = placeAddress
                    )
                )
            },
            onNavigateToSuggest = {
                navController.navigate(StudentNavRoute.SuggestPlace.route)
            },
            onOpenImageFull = { imageUrl ->
                navController.navigate(StudentNavRoute.ImageFull.createRoute(imageUrl))
            }
        )
    }

    // 2. REVIEW
    composable(
        route = StudentNavRoute.Review.route,
        arguments = listOf(
            navArgument(StudentNavRoute.Review.ARG_PLACE_ID) {
                type = NavType.StringType
                defaultValue = ""
            },
            navArgument(StudentNavRoute.Review.ARG_RESTAURANT_ID) {
                type = NavType.StringType
                defaultValue = ""
            },
            navArgument(StudentNavRoute.Review.ARG_TOTAL_REVIEWS) {
                type = NavType.IntType
                defaultValue = -1
            },
            navArgument(StudentNavRoute.Review.ARG_MY_REVIEWS) {
                type = NavType.BoolType
                defaultValue = false
            },
            navArgument(StudentNavRoute.Review.ARG_REVIEW_ID) {
                type = NavType.StringType
                defaultValue = ""
            }
        )
    ) { entry ->
        val reviewVm: ReviewViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
        val args = entry.arguments
        val placeId = args?.getString(StudentNavRoute.Review.ARG_PLACE_ID)
            ?.let(Uri::decode)?.takeIf { it.isNotBlank() }
        val restaurantId = args?.getString(StudentNavRoute.Review.ARG_RESTAURANT_ID)
            ?.let(Uri::decode)?.takeIf { it.isNotBlank() } ?: placeId
        val totalReviews = args?.getInt(StudentNavRoute.Review.ARG_TOTAL_REVIEWS, -1) ?: -1
        val forceMyReviews = args?.getBoolean(StudentNavRoute.Review.ARG_MY_REVIEWS, false) ?: false
        val highlightReviewId = args?.getString(StudentNavRoute.Review.ARG_REVIEW_ID)
            ?.let(Uri::decode)?.takeIf { it.isNotBlank() }

        ReviewRoute(
            viewModel = reviewVm,
            userRepository = deps.userRepository,
            reviewRepository = deps.reviewRepository,
            favoriteRepository = deps.favoriteRepository,
            interactionSyncManager = deps.interactionSyncManager,
            tagApiService = deps.tagApiService,
            placeId = placeId,
            restaurantId = restaurantId,
            knownTotalReviews = totalReviews,
            forceMyReviews = forceMyReviews,
            highlightReviewId = highlightReviewId,
            latestCommentEvent = latestReviewCommentEvent,
            onCommentEventConsumed = onReviewCommentEventConsumed,
            onNavigateBack = { navController.popBackStack() },
            onOpenCommentSheet = callbacks.onOpenReviewComment,
            onOpenImageFull = { imageUrl ->
                navController.navigate(StudentNavRoute.ImageFull.createRoute(imageUrl))
            },
            onOpenVideoPlayer = callbacks.onOpenVideoPlayer,
            onFinishForLogin = callbacks.onFinishActivity
        )
    }

    // 3. SUGGEST PLACE
    composable(route = StudentNavRoute.SuggestPlace.route) { entry ->
        val suggestVm: SuggestPlaceViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
        val pickedLat by entry.savedStateHandle
            .getStateFlow<Double?>(StudentNavRoute.KEY_PICKED_LAT, null)
            .collectAsState()
        val pickedLng by entry.savedStateHandle
            .getStateFlow<Double?>(StudentNavRoute.KEY_PICKED_LNG, null)
            .collectAsState()
        val pickedAddress by entry.savedStateHandle
            .getStateFlow<String?>(StudentNavRoute.KEY_PICKED_ADDRESS, null)
            .collectAsState()

        val pickedLocation = remember(pickedLat, pickedLng, pickedAddress) {
            if (pickedLat != null && pickedLng != null) {
                PickedLocationResult(pickedLat!!, pickedLng!!, pickedAddress)
            } else {
                null
            }
        }

        SuggestPlaceRoute(
            viewModel = suggestVm,
            userRepository = deps.userRepository,
            pickedLocation = pickedLocation,
            onPickedLocationConsumed = {
                entry.savedStateHandle[StudentNavRoute.KEY_PICKED_LAT] = null
                entry.savedStateHandle[StudentNavRoute.KEY_PICKED_LNG] = null
                entry.savedStateHandle[StudentNavRoute.KEY_PICKED_ADDRESS] = null
            },
            onOpenLocationPicker = { lat, lng, address ->
                navController.navigate(StudentNavRoute.LocationPicker.createRoute(lat, lng, address))
            },
            onNavigateBack = { navController.popBackStack() }
        )
    }

    // 4. LOCATION PICKER (dùng chung cho SuggestPlace & Nearby)
    composable(
        route = StudentNavRoute.LocationPicker.route,
        arguments = listOf(
            navArgument(StudentNavRoute.LocationPicker.ARG_LAT) {
                type = NavType.StringType
                defaultValue = ""
            },
            navArgument(StudentNavRoute.LocationPicker.ARG_LNG) {
                type = NavType.StringType
                defaultValue = ""
            },
            navArgument(StudentNavRoute.LocationPicker.ARG_ADDRESS) {
                type = NavType.StringType
                defaultValue = ""
            }
        )
    ) { entry ->
        val args = entry.arguments
        val lat = args?.getString(StudentNavRoute.LocationPicker.ARG_LAT)
            ?.let(Uri::decode)?.toDoubleOrNull()
        val lng = args?.getString(StudentNavRoute.LocationPicker.ARG_LNG)
            ?.let(Uri::decode)?.toDoubleOrNull()
        val address = args?.getString(StudentNavRoute.LocationPicker.ARG_ADDRESS)
            ?.let(Uri::decode)?.takeIf { it.isNotBlank() }

        LocationPickerRoute(
            locationViewModel = locationViewModel,
            initialLatitude = lat,
            initialLongitude = lng,
            initialAddress = address,
            onBack = { navController.popBackStack() },
            onConfirm = { pickedLat, pickedLng, pickedAddress ->
                navController.previousBackStackEntry?.savedStateHandle?.apply {
                    set(StudentNavRoute.KEY_PICKED_LAT, pickedLat)
                    set(StudentNavRoute.KEY_PICKED_LNG, pickedLng)
                    set(StudentNavRoute.KEY_PICKED_ADDRESS, pickedAddress)
                }
                if (navController.previousBackStackEntry?.destination?.route == StudentNavRoute.NearbyMain.route) {
                    locationViewModel.setManualLocation(LatLng(pickedLat, pickedLng), pickedAddress)
                }
                navController.popBackStack()
            }
        )
    }

    // 5. REPORT PLACE
    composable(
        route = StudentNavRoute.ReportPlace.route,
        arguments = listOf(
            navArgument(StudentNavRoute.ReportPlace.ARG_PLACE_ID) {
                type = NavType.StringType
            },
            navArgument(StudentNavRoute.ReportPlace.ARG_PLACE_NAME) {
                type = NavType.StringType
                defaultValue = ""
            },
            navArgument(StudentNavRoute.ReportPlace.ARG_PLACE_ADDRESS) {
                type = NavType.StringType
                defaultValue = ""
            }
        )
    ) { entry ->
        val reportVm: ReportPlaceViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
        val args = entry.arguments
        val placeId = args?.getString(StudentNavRoute.ReportPlace.ARG_PLACE_ID)?.let(Uri::decode)
        val placeName = args?.getString(StudentNavRoute.ReportPlace.ARG_PLACE_NAME)?.let(Uri::decode)
        val placeAddress = args?.getString(StudentNavRoute.ReportPlace.ARG_PLACE_ADDRESS)
            ?.let(Uri::decode)?.takeIf { it.isNotBlank() }

        ReportPlaceRoute(
            viewModel = reportVm,
            userRepository = deps.userRepository,
            placeId = placeId,
            placeName = placeName,
            placeAddress = placeAddress,
            onNavigateBack = { navController.popBackStack() }
        )
    }

    // 6. FULLSCREEN IMAGE VIEWER
    composable(
        route = StudentNavRoute.ImageFull.route,
        arguments = listOf(
            navArgument(StudentNavRoute.ImageFull.ARG_URL) {
                type = NavType.StringType
                defaultValue = ""
            }
        )
    ) { entry ->
        val imageUrl = entry.arguments?.getString(StudentNavRoute.ImageFull.ARG_URL)
            ?.let(Uri::decode).orEmpty()
        FullScreenImageViewer(
            imageUrl = imageUrl,
            onClose = { navController.popBackStack() }
        )
    }
}

private fun resolveCurrentUserId(userRepository: UserRepository): String {
    val uid = userRepository.getCurrentUserId()
    if (!uid.isNullOrBlank()) return uid
    return userRepository.getCurrentUser()?.userId.orEmpty()
}

private fun resolveCategoryTabIndex(raw: String?): Int {
    return when (raw?.trim()?.lowercase(Locale.getDefault())) {
        "restaurant", "nha_hang" -> 1
        "drink", "cafe", "quan_nuoc" -> 2
        "fastfood", "fast_food", "do_an_nhanh" -> 3
        "market", "cho", "sieu_thi" -> 4
        else -> 0
    }
}

private fun readRawUtf8(context: Context, @RawRes resId: Int): String {
    return try {
        context.resources.openRawResource(resId).use { inputStream ->
            BufferedReader(InputStreamReader(inputStream, StandardCharsets.UTF_8)).use { reader ->
                reader.readText()
            }
        }
    } catch (_: Exception) {
        ""
    }
}
