package com.example.studentfood.feature.owner.navigation

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.annotation.RawRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.ViewModelProvider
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
import com.example.studentfood.core.location.PlaceTransferHolder
import com.example.studentfood.core.utils.DarkModeAnimationHelper
import com.example.studentfood.domain.model.common.Notification
import com.example.studentfood.domain.model.community.Post
import com.example.studentfood.domain.model.place.CategoryFilter
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.domain.model.place.Review
import com.example.studentfood.domain.repository.user.UserRepository
import com.example.studentfood.feature.community.CommunityRoute
import com.example.studentfood.feature.community.CommunityTab
import com.example.studentfood.feature.community.CommunityViewModel
import com.example.studentfood.feature.community.chat.detail.ChatDetailRoute
import com.example.studentfood.feature.community.chat.detail.ChatDetailViewModel
import com.example.studentfood.feature.community.chat.list.ChatListRoute
import com.example.studentfood.feature.community.chat.list.ChatListViewModel
import com.example.studentfood.feature.community.feed.PostFeedRoute
import com.example.studentfood.feature.community.feed.PostViewModel
import com.example.studentfood.feature.community.feed.create.CreatePostSheet
import com.example.studentfood.feature.community.feed.create.CreatePostViewModel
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
import com.example.studentfood.feature.owner.manage.ManagePlaceRoute
import com.example.studentfood.feature.owner.manage.ManagePlaceViewModel
import com.example.studentfood.feature.owner.manage.edit.OwnerEditPlaceRoute
import com.example.studentfood.feature.owner.manage.edit.OwnerEditPlaceViewModel
import com.example.studentfood.feature.owner.manage.link_place.LinkPlaceRoute
import com.example.studentfood.feature.owner.manage.link_place.LinkPlaceViewModel
import com.example.studentfood.feature.owner.manage.link_place.claim.OwnerClaimTransferHolder
import com.example.studentfood.feature.owner.manage.link_place.claim.PlaceClaimRoute
import com.example.studentfood.feature.owner.manage.link_place.claim.PlaceClaimViewModel
import com.example.studentfood.feature.owner.manage.menu.ManageMenuRoute
import com.example.studentfood.feature.owner.manage.voucher.OwnerCreateVoucherRoute
import com.example.studentfood.feature.owner.manage.voucher.OwnerCreateVoucherViewModel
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
import com.example.studentfood.feature.profile.PublicProfileSocialViewModel
import com.example.studentfood.feature.profile.PublicUserProfileRoute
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
import com.example.studentfood.feature.student.navigation.StudentNavCallbacks
import com.example.studentfood.feature.student.navigation.StudentNavDeps
import com.example.studentfood.feature.student.navigation.StudentNavRoute
import com.example.studentfood.core.ui.components.FullScreenImageViewer
import com.example.studentfood.feature.student.nearby.map.LocationPickerRoute
import com.example.studentfood.feature.student.saved.SavedRoute
import com.example.studentfood.feature.student.saved.SavedViewModel
import com.example.studentfood.feature.home.weather.WeatherFoodSuggestionRoute
import com.example.studentfood.feature.home.weather.WeatherSuggestionViewModel
import com.example.studentfood.feature.home.weather.WeatherViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets
import java.util.Locale

private const val OWNER_KEY_NOTIFICATIONS_ENABLED = "notifications_enabled"

fun NavHostController.navigateToOwnerTab(tab: OwnerTab) {
    navigate(tab.graphRoute) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

/**
 * NavHost Compose DUY NHẤT cho toàn bộ vai trò Chủ quán (Owner), chia thành 4 nested graph
 * (`Home`, `Manage`, `Community`, `Profile`) + các màn hình dùng chung xuyên tab.
 */
@Composable
fun OwnerNavGraph(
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
        startDestination = OwnerTab.Manage.graphRoute,
        modifier = modifier
    ) {
        // 1. HOME NESTED GRAPH
        ownerHomeNestedGraph(
            navController = navController,
            hiltFactory = hiltFactory,
            locationViewModel = locationViewModel,
            placeViewModel = placeViewModel,
            weatherViewModel = weatherViewModel,
            callbacks = callbacks,
            navigateToPlaceDetail = navigateToPlaceDetail,
            openShareChooser = openShareChooser
        )

        // 2. MANAGE NESTED GRAPH (Tab mặc định của Chủ quán)
        ownerManageNestedGraph(
            navController = navController,
            hiltFactory = hiltFactory,
            locationViewModel = locationViewModel,
            deps = deps,
            navigateToPlaceDetail = navigateToPlaceDetail
        )

        // 3. COMMUNITY NESTED GRAPH
        ownerCommunityNestedGraph(
            navController = navController,
            hiltFactory = hiltFactory,
            deps = deps,
            callbacks = callbacks,
            navigateToPlaceDetail = navigateToPlaceDetail,
            openShareChooser = openShareChooser
        )

        // 4. PROFILE NESTED GRAPH
        ownerProfileNestedGraph(
            navController = navController,
            activity = activity,
            hiltFactory = hiltFactory,
            deps = deps,
            callbacks = callbacks,
            navigateToPlaceDetail = navigateToPlaceDetail,
            openShareChooser = openShareChooser
        )

        // SHARED CROSS-TAB DESTINATIONS
        ownerSharedDestinations(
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
// TAB 1: HOME
// =================================================================================================
private fun NavGraphBuilder.ownerHomeNestedGraph(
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
        route = OwnerGraph.HOME,
        startDestination = HomeNavRoute.Feed.route
    ) {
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
                onNavigateToAllCategories = { navController.navigate(HomeNavRoute.AllCategories.createRoute()) },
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
                onNavigateToBudgetFiltered = { maxPrice ->
                    val label = if (maxPrice >= 1000) "Ăn ngon dưới ${maxPrice / 1000}K" else "Lọc theo ngân sách"
                    navController.navigate(
                        HomeNavRoute.CategoryDetail.createRoute(
                            categoryName = label,
                            maxPrice = maxPrice
                        )
                    )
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

        composable(route = HomeNavRoute.Location.route) {
            LocationRoute(
                locationViewModel = locationViewModel,
                onBack = { navController.popBackStack() },
                onOpenMap = { navController.navigate(HomeNavRoute.Map.route) },
                onLocationConfirmed = { address, latLng ->
                    if (latLng != null) locationViewModel.setManualLocation(latLng, address)
                    navController.popBackStack()
                }
            )
        }

        composable(route = HomeNavRoute.Map.route) {
            MapRoute(
                locationViewModel = locationViewModel,
                weatherViewModel = weatherViewModel,
                placeViewModel = placeViewModel,
                onBack = { navController.popBackStack() },
                onConfirmLocation = { address, latLng ->
                    if (latLng != null) locationViewModel.setManualLocation(latLng, address)
                    val popped = navController.popBackStack(HomeNavRoute.Feed.route, inclusive = false)
                    if (!popped) navController.popBackStack()
                }
            )
        }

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

        composable(
            route = HomeNavRoute.AllCategories.route,
            arguments = listOf(navArgument(HomeNavRoute.AllCategories.ARG_TAB) {
                type = NavType.StringType
                defaultValue = ""
            })
        ) { entry ->
            val allCatVm: AllCategoriesViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            val tabRaw = entry.arguments?.getString(HomeNavRoute.AllCategories.ARG_TAB)
            AllCategoriesRoute(
                viewModel = allCatVm,
                initialTabIndex = resolveOwnerCategoryTabIndex(tabRaw),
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

        composable(
            route = HomeNavRoute.CategoryDetail.route,
            arguments = listOf(
                navArgument(HomeNavRoute.CategoryDetail.ARG_CATEGORY_ID) { type = NavType.StringType; defaultValue = "" },
                navArgument(HomeNavRoute.CategoryDetail.ARG_CATEGORY_NAME) { type = NavType.StringType; defaultValue = "" },
                navArgument(HomeNavRoute.CategoryDetail.ARG_SEARCH_QUERY) { type = NavType.StringType; defaultValue = "" },
                navArgument(HomeNavRoute.CategoryDetail.ARG_MAX_PRICE) { type = NavType.IntType; defaultValue = -1 }
            )
        ) { entry ->
            val detailVm: CategoryDetailViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            val args = entry.arguments
            val categoryId = args?.getString(HomeNavRoute.CategoryDetail.ARG_CATEGORY_ID)?.let(Uri::decode)?.takeIf { it.isNotBlank() }
            val categoryName = args?.getString(HomeNavRoute.CategoryDetail.ARG_CATEGORY_NAME)?.let(Uri::decode)?.takeIf { it.isNotBlank() }
            val searchQuery = args?.getString(HomeNavRoute.CategoryDetail.ARG_SEARCH_QUERY)?.let(Uri::decode)?.takeIf { it.isNotBlank() }
            val initialMaxPrice = args?.getInt(HomeNavRoute.CategoryDetail.ARG_MAX_PRICE, -1) ?: -1

            LaunchedEffect(initialMaxPrice) {
                if (initialMaxPrice > 0) {
                    val f = CategoryFilter().apply { maxPrice = initialMaxPrice.toFloat() }
                    detailVm.updateFilters(f)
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
                                    refId,
                                    noti.getTitle().orEmpty().ifBlank { "Trò chuyện" }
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

        composable(
            route = HomeNavRoute.NotificationDetail.route,
            arguments = listOf(
                navArgument(HomeNavRoute.NotificationDetail.ARG_TITLE) { type = NavType.StringType; defaultValue = "" },
                navArgument(HomeNavRoute.NotificationDetail.ARG_CONTENT) { type = NavType.StringType; defaultValue = "" },
                navArgument(HomeNavRoute.NotificationDetail.ARG_TIME) { type = NavType.LongType; defaultValue = 0L }
            )
        ) { entry ->
            val args = entry.arguments
            NotificationDetailScreen(
                title = args?.getString(HomeNavRoute.NotificationDetail.ARG_TITLE)?.let(Uri::decode).orEmpty(),
                content = args?.getString(HomeNavRoute.NotificationDetail.ARG_CONTENT)?.let(Uri::decode).orEmpty(),
                timeMillis = args?.getLong(HomeNavRoute.NotificationDetail.ARG_TIME) ?: 0L,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = StudentNavRoute.WeatherSuggestion.route,
            arguments = listOf(
                navArgument(StudentNavRoute.WeatherSuggestion.ARG_LAT) { type = NavType.StringType; defaultValue = "0.0" },
                navArgument(StudentNavRoute.WeatherSuggestion.ARG_LNG) { type = NavType.StringType; defaultValue = "0.0" },
                navArgument(StudentNavRoute.WeatherSuggestion.ARG_CITY_NAME) { type = NavType.StringType; defaultValue = "" }
            )
        ) { entry ->
            val weatherSuggestionVm: WeatherSuggestionViewModel =
                viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            val args = entry.arguments
            WeatherFoodSuggestionRoute(
                viewModel = weatherSuggestionVm,
                locationViewModel = locationViewModel,
                weatherViewModel = weatherViewModel,
                initialLat = args?.getString(StudentNavRoute.WeatherSuggestion.ARG_LAT)?.let(Uri::decode)?.toDoubleOrNull() ?: 0.0,
                initialLng = args?.getString(StudentNavRoute.WeatherSuggestion.ARG_LNG)?.let(Uri::decode)?.toDoubleOrNull() ?: 0.0,
                initialCityName = args?.getString(StudentNavRoute.WeatherSuggestion.ARG_CITY_NAME)?.let(Uri::decode)?.takeIf { it.isNotBlank() },
                onBack = { navController.popBackStack() },
                onPlaceClick = { placeId, distanceLabel ->
                    navigateToPlaceDetail(null, placeId, 0.0, 0.0, distanceLabel)
                }
            )
        }
    }
}

// =================================================================================================
// TAB 2: MANAGE PLACE (Chủ quán)
// =================================================================================================
private fun NavGraphBuilder.ownerManageNestedGraph(
    navController: NavHostController,
    hiltFactory: ViewModelProvider.Factory,
    locationViewModel: LocationViewModel,
    deps: StudentNavDeps,
    navigateToPlaceDetail: (Place?, String, Double, Double, String?) -> Unit
) {
    navigation(
        route = OwnerGraph.MANAGE,
        startDestination = OwnerNavRoute.ManagePlace.route
    ) {
        // 2.1 DASHBOARD QUẢN LÝ QUÁN
        composable(route = OwnerNavRoute.ManagePlace.route) { entry ->
            val manageVm: ManagePlaceViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            ManagePlaceRoute(
                viewModel = manageVm,
                onNavigateToPlaceDetail = { place, pid ->
                    navigateToPlaceDetail(place, pid, 0.0, 0.0, null)
                },
                onNavigateToEditPlace = { pid, createMode ->
                    navController.navigate(OwnerNavRoute.EditPlace.createRoute(pid, createMode))
                },
                onNavigateToManageMenu = { pid ->
                    navController.navigate(OwnerNavRoute.ManageMenu.createRoute(pid))
                },
                onNavigateToCreateVoucher = { pid ->
                    navController.navigate(OwnerNavRoute.CreateVoucher.createRoute(pid))
                },
                onNavigateToReviews = { pid, totalReviews ->
                    navController.navigate(
                        StudentNavRoute.Review.createRoute(
                            placeId = pid,
                            restaurantId = pid,
                            totalReviews = totalReviews
                        )
                    )
                },
                onNavigateToOwnerClaims = {
                    navController.navigate(StudentNavRoute.OwnerClaims.route)
                },
                onNavigateToLinkPlace = {
                    navController.navigate(OwnerNavRoute.LinkPlace.route)
                }
            )
        }

        // 2.2 QUẢN LÝ THỰC ĐƠN
        composable(
            route = OwnerNavRoute.ManageMenu.route,
            arguments = listOf(navArgument(OwnerNavRoute.ManageMenu.ARG_RESTAURANT_ID) {
                type = NavType.StringType
            })
        ) { entry ->
            val detailVm: PlaceDetailViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            val restaurantId = entry.arguments?.getString(OwnerNavRoute.ManageMenu.ARG_RESTAURANT_ID)
                ?.let(Uri::decode)
            ManageMenuRoute(
                viewModel = detailVm,
                restaurantId = restaurantId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // 2.3 CHỈNH SỬA / TẠO MỚI QUÁN ĂN
        composable(
            route = OwnerNavRoute.EditPlace.route,
            arguments = listOf(
                navArgument(OwnerNavRoute.EditPlace.ARG_RESTAURANT_ID) {
                    type = NavType.StringType
                    defaultValue = ""
                },
                navArgument(OwnerNavRoute.EditPlace.ARG_IS_CREATE_MODE) {
                    type = NavType.BoolType
                    defaultValue = false
                }
            )
        ) { entry ->
            val editVm: OwnerEditPlaceViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            val args = entry.arguments
            val restaurantId = args?.getString(OwnerNavRoute.EditPlace.ARG_RESTAURANT_ID)
                ?.let(Uri::decode)?.takeIf { it.isNotBlank() }
            val isCreateMode = args?.getBoolean(OwnerNavRoute.EditPlace.ARG_IS_CREATE_MODE, false) ?: false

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

            OwnerEditPlaceRoute(
                viewModel = editVm,
                locationViewModel = locationViewModel,
                placeId = restaurantId,
                isCreateMode = isCreateMode,
                pickedLocation = pickedLocation,
                onPickedLocationConsumed = {
                    entry.savedStateHandle[StudentNavRoute.KEY_PICKED_LAT] = null
                    entry.savedStateHandle[StudentNavRoute.KEY_PICKED_LNG] = null
                    entry.savedStateHandle[StudentNavRoute.KEY_PICKED_ADDRESS] = null
                },
                onOpenLocationPicker = { lat, lng, addr ->
                    navController.navigate(StudentNavRoute.LocationPicker.createRoute(lat, lng, addr))
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // 2.4 TẠO KHUYẾN MÃI / VOUCHER
        composable(
            route = OwnerNavRoute.CreateVoucher.route,
            arguments = listOf(navArgument(OwnerNavRoute.CreateVoucher.ARG_RESTAURANT_ID) {
                type = NavType.StringType
            })
        ) { entry ->
            val voucherVm: OwnerCreateVoucherViewModel =
                viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            val placeId = entry.arguments?.getString(OwnerNavRoute.CreateVoucher.ARG_RESTAURANT_ID)
                ?.let(Uri::decode)
            OwnerCreateVoucherRoute(
                viewModel = voucherVm,
                placeId = placeId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // 2.5 LIÊN KẾT ĐỊA ĐIỂM CÓ SẴN
        composable(route = OwnerNavRoute.LinkPlace.route) { entry ->
            val linkVm: LinkPlaceViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            LinkPlaceRoute(
                viewModel = linkVm,
                onBackClick = { navController.popBackStack() },
                onConfirmClaimPlace = { place ->
                    OwnerClaimTransferHolder.setForPlace(place)
                    navController.navigate(OwnerNavRoute.PlaceClaim.route)
                }
            )
        }

        // 2.6 GỬI / CHỈNH SỬA YÊU CẦU XÁC THỰC CHỦ SỞ HỮU (CLAIM)
        composable(route = OwnerNavRoute.PlaceClaim.route) { entry ->
            val claimVm: PlaceClaimViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            val initialPlace = remember(entry.id) { OwnerClaimTransferHolder.pendingPlace }
            val initialClaim = remember(entry.id) { OwnerClaimTransferHolder.pendingClaim }
            PlaceClaimRoute(
                viewModel = claimVm,
                userRepository = deps.userRepository,
                initialPlace = initialPlace,
                initialClaim = initialClaim,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // 2.7 DANH SÁCH YÊU CẦU CỦA TÔI
        composable(route = StudentNavRoute.OwnerClaims.route) { entry ->
            val claimVm: PlaceClaimViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            OwnerClaimsRoute(
                viewModel = claimVm,
                userRepository = deps.userRepository,
                onNavigateBack = { navController.popBackStack() },
                onOpenClaimDetail = { claim ->
                    OwnerClaimTransferHolder.setForClaim(claim)
                    navController.navigate(OwnerNavRoute.PlaceClaim.route)
                }
            )
        }
    }
}

// =================================================================================================
// TAB 3: COMMUNITY
// =================================================================================================
private fun NavGraphBuilder.ownerCommunityNestedGraph(
    navController: NavHostController,
    hiltFactory: ViewModelProvider.Factory,
    deps: StudentNavDeps,
    callbacks: StudentNavCallbacks,
    navigateToPlaceDetail: (Place?, String, Double, Double, String?) -> Unit,
    openShareChooser: (Context, String?, String) -> Unit
) {
    navigation(
        route = OwnerGraph.COMMUNITY,
        startDestination = StudentNavRoute.CommunityMain.route
    ) {
        composable(
            route = StudentNavRoute.CommunityMain.route,
            arguments = listOf(
                navArgument(StudentNavRoute.CommunityMain.ARG_TAB) { type = NavType.IntType; defaultValue = 0 },
                navArgument(StudentNavRoute.CommunityMain.ARG_POST_ID) { type = NavType.StringType; defaultValue = "" },
                navArgument(StudentNavRoute.CommunityMain.ARG_VIDEO_POST_ID) { type = NavType.StringType; defaultValue = "" },
                navArgument(StudentNavRoute.CommunityMain.ARG_FROM_SAVED) { type = NavType.BoolType; defaultValue = false }
            )
        ) { entry ->
            val context = LocalContext.current
            val communityVm: CommunityViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            val user = deps.userRepository.getCurrentUser()
            val args = entry.arguments

            CommunityRoute(
                communityViewModel = communityVm,
                userName = user?.fullName?.takeIf { it.isNotBlank() } ?: "Chủ quán",
                userEmail = user?.email.orEmpty(),
                visibleTabs = CommunityTab.OWNER_TABS,
                isOwnerMode = true,
                initialTab = args?.getInt(StudentNavRoute.CommunityMain.ARG_TAB, 0) ?: 0,
                initialTargetPostId = args?.getString(StudentNavRoute.CommunityMain.ARG_POST_ID)?.let(Uri::decode)?.takeIf { it.isNotBlank() },
                initialTargetVideoPostId = args?.getString(StudentNavRoute.CommunityMain.ARG_VIDEO_POST_ID)?.let(Uri::decode)?.takeIf { it.isNotBlank() },
                fromSaved = args?.getBoolean(StudentNavRoute.CommunityMain.ARG_FROM_SAVED, false) ?: false,
                onShowBottomNavChanged = callbacks.onCommunityShowBottomNavChanged,
                onReturnToSaved = { navController.popBackStack() },
                onOpenLogin = callbacks.onNavigateToLogin,
                onOpenSelectUniversity = callbacks.onNavigateToSelectUniversity,
                onOpenSearch = { navController.navigate(CommunityNavRoute.Search.route) },
                onOpenChatList = { navController.navigate(CommunityNavRoute.ChatList.route) },
                onOpenChatDetail = { uid, name ->
                    navController.navigate(CommunityNavRoute.ChatDetail.createRoute(uid, name))
                },
                onOpenMyPosts = { navController.navigate(StudentNavRoute.PostFeed.createRoute(myPostsOnly = true)) },
                onOpenSavedPosts = { navController.navigate(StudentNavRoute.SavedMain.createRoute("posts")) },
                onOpenSavedVideos = { navController.navigate(StudentNavRoute.SavedMain.createRoute("videos")) },
                onOpenMyReviews = { navController.navigate(StudentNavRoute.Review.createRoute(myReviews = true)) },
                onOpenSettings = { navController.navigate(StudentNavRoute.Settings.route) },
                onOpenSquadDetail = { squad ->
                    navController.navigate(CommunityNavRoute.SquadDetail.createRoute(squad.id ?: "sq_1"))
                },
                onOpenComment = callbacks.onOpenPostComment,
                onSharePost = { post ->
                    val shareText = "${post.userName.orEmpty()} chia sẻ:\n${post.content.orEmpty()}\n\n— Từ app StudentFood"
                    openShareChooser(context, "Chia sẻ từ StudentFood", shareText)
                },
                onOpenUserProfile = { userId, reviewCount ->
                    navController.navigate(StudentNavRoute.PublicUserProfile.createRoute(userId, reviewCount))
                },
                onOpenPlaceDetail = { place, placeId, refLat, refLng ->
                    navigateToPlaceDetail(place, placeId, refLat, refLng, null)
                },
                onOpenImageFull = { imageUrl ->
                    navController.navigate(StudentNavRoute.ImageFull.createRoute(imageUrl))
                },
                onOpenVideoPlayer = callbacks.onOpenVideoPlayer,
                onShareText = { text -> openShareChooser(context, null, text) },
                onGoToManagePlace = { navController.navigateToOwnerTab(OwnerTab.Manage) }
            )
        }

        composable(route = CommunityNavRoute.Search.route) { entry ->
            val context = LocalContext.current
            val searchVm: CommunitySearchViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            CommunitySearchRoute(
                viewModel = searchVm,
                onBack = { navController.popBackStack() },
                onOpenSquadDetail = { squad ->
                    navController.navigate(CommunityNavRoute.SquadDetail.createRoute(squad.id ?: "sq_1"))
                },
                onOpenUserProfile = { uid, reviewCount ->
                    navController.navigate(StudentNavRoute.PublicUserProfile.createRoute(uid, reviewCount))
                },
                onOpenComment = callbacks.onOpenPostComment,
                onSharePost = { post ->
                    openShareChooser(context, "Chia sẻ từ StudentFood", post.content.orEmpty())
                },
                onOpenImageFull = { url -> navController.navigate(StudentNavRoute.ImageFull.createRoute(url)) },
                onOpenVideoPlayer = callbacks.onOpenVideoPlayer
            )
        }

        composable(route = CommunityNavRoute.ChatList.route) { entry ->
            val chatListVm: ChatListViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            ChatListRoute(
                viewModel = chatListVm,
                currentUserId = resolveOwnerUserId(deps.userRepository),
                onBack = { navController.popBackStack() },
                onOpenChatDetail = { uid, name ->
                    navController.navigate(CommunityNavRoute.ChatDetail.createRoute(uid, name))
                }
            )
        }

        composable(
            route = CommunityNavRoute.ChatDetail.route,
            arguments = listOf(
                navArgument("userId") { type = NavType.StringType },
                navArgument("userName") { type = NavType.StringType; defaultValue = "Trò chuyện" }
            )
        ) { entry ->
            val chatDetailVm: ChatDetailViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            ChatDetailRoute(
                viewModel = chatDetailVm,
                currentUserId = resolveOwnerUserId(deps.userRepository),
                receiverId = entry.arguments?.getString("userId")?.let(Uri::decode).orEmpty(),
                receiverName = entry.arguments?.getString("userName")?.let(Uri::decode).orEmpty().ifBlank { "Trò chuyện" },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = StudentNavRoute.PostFeed.route,
            arguments = listOf(navArgument(StudentNavRoute.PostFeed.ARG_MY_POSTS_ONLY) {
                type = NavType.BoolType
                defaultValue = true
            })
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
                    openShareChooser(context, "Chia sẻ từ StudentFood", post.content.orEmpty())
                },
                onOpenUserProfile = { uid ->
                    navController.navigate(StudentNavRoute.PublicUserProfile.createRoute(uid))
                },
                onOpenImageFull = { url -> navController.navigate(StudentNavRoute.ImageFull.createRoute(url)) },
                onOpenVideoPlayer = callbacks.onOpenVideoPlayer
            )

            if (postSheetOpen) {
                val createVm: CreatePostViewModel = viewModel(
                    key = "owner_my_posts_create_${postToEdit?.postId ?: "new"}",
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

        composable(
            route = CommunityNavRoute.SquadDetail.route,
            arguments = listOf(navArgument("squadId") { type = NavType.StringType })
        ) { entry ->
            val squadVm: FoodieSquadDetailViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            FoodieSquadDetailRoute(
                viewModel = squadVm,
                squadId = entry.arguments?.getString("squadId")?.let(Uri::decode) ?: "sq_1",
                onBack = { navController.popBackStack() },
                onOpenSquadChat = { id, name, emoji, memberCount ->
                    navController.navigate(CommunityNavRoute.SquadChat.createRoute(id, name, emoji, memberCount))
                },
                onOpenPlaceDetail = { placeId -> navigateToPlaceDetail(null, placeId, 0.0, 0.0, null) },
                onOpenUserProfile = { uid -> navController.navigate(StudentNavRoute.PublicUserProfile.createRoute(uid)) }
            )
        }

        composable(
            route = CommunityNavRoute.SquadChat.route,
            arguments = listOf(
                navArgument("squadId") { type = NavType.StringType; defaultValue = "sq_1" },
                navArgument("squadName") { type = NavType.StringType; defaultValue = "Hội nhóm ẩm thực" },
                navArgument("squadEmoji") { type = NavType.StringType; defaultValue = "🍢" },
                navArgument("memberCount") { type = NavType.IntType; defaultValue = 48 }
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
    }
}

// =================================================================================================
// TAB 4: PROFILE
// =================================================================================================
private fun NavGraphBuilder.ownerProfileNestedGraph(
    navController: NavHostController,
    activity: FragmentActivity,
    hiltFactory: ViewModelProvider.Factory,
    deps: StudentNavDeps,
    callbacks: StudentNavCallbacks,
    navigateToPlaceDetail: (Place?, String, Double, Double, String?) -> Unit,
    openShareChooser: (Context, String?, String) -> Unit
) {
    navigation(
        route = OwnerGraph.PROFILE,
        startDestination = StudentNavRoute.ProfileMain.route
    ) {
        composable(route = StudentNavRoute.ProfileMain.route) { entry ->
            val context = LocalContext.current
            val profileVm: ProfileViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            ProfileRoute(
                viewModel = profileVm,
                hostActivityProvider = { activity },
                onOpenEditProfile = { navController.navigate(StudentNavRoute.EditProfile.route) },
                onSelectOwnerManageTab = { navController.navigateToOwnerTab(OwnerTab.Manage) },
                onNavigateMenuItem = { itemId, _, _ ->
                    when (itemId) {
                        ProfileMenuIds.NOTIFICATION -> navController.navigate(HomeNavRoute.Notification.route)
                        ProfileMenuIds.MY_CLAIMS -> navController.navigate(StudentNavRoute.OwnerClaims.route)
                        ProfileMenuIds.MY_POSTS -> navController.navigate(StudentNavRoute.PostFeed.createRoute(myPostsOnly = true))
                        ProfileMenuIds.SAVED_POSTS -> navController.navigate(StudentNavRoute.SavedMain.createRoute("posts"))
                        ProfileMenuIds.SAVED_VIDEOS -> navController.navigate(StudentNavRoute.SavedMain.createRoute("videos"))
                        ProfileMenuIds.JOINED_GROUPS -> navController.navigate(StudentNavRoute.CommunityMain.createRoute(tab = 2))
                        ProfileMenuIds.MY_REVIEW -> navController.navigate(StudentNavRoute.Review.createRoute(myReviews = true))
                        ProfileMenuIds.FAVORITES -> navController.navigate(StudentNavRoute.SavedMain.createRoute("places"))
                        ProfileMenuIds.ACTIVITY_HISTORY -> navController.navigate(StudentNavRoute.SavedMain.createRoute("all"))
                        ProfileMenuIds.PROMOTION, ProfileMenuIds.SUPPORT -> navController.navigate(StudentNavRoute.HelpCenter.route)
                        ProfileMenuIds.POLICY -> navController.navigate(StudentNavRoute.TermsPolicy.route)
                        ProfileMenuIds.SETTINGS -> navController.navigate(StudentNavRoute.Settings.route)
                    }
                },
                onRedirectToLogin = callbacks.onNavigateToLogin
            )
        }

        composable(route = StudentNavRoute.EditProfile.route) { entry ->
            val editVm: EditProfileViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            val currentUser = remember { deps.userRepository.getCurrentUser() }
            EditProfileRoute(
                viewModel = editVm,
                initialUser = currentUser,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = StudentNavRoute.PublicUserProfile.route,
            arguments = listOf(
                navArgument(StudentNavRoute.PublicUserProfile.ARG_USER_ID) { type = NavType.StringType },
                navArgument(StudentNavRoute.PublicUserProfile.ARG_REVIEW_COUNT) { type = NavType.IntType; defaultValue = 0 }
            )
        ) { entry ->
            val socialVm: PublicProfileSocialViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            PublicUserProfileRoute(
                viewModel = socialVm,
                userId = entry.arguments?.getString(StudentNavRoute.PublicUserProfile.ARG_USER_ID)?.let(Uri::decode),
                reviewCount = entry.arguments?.getInt(StudentNavRoute.PublicUserProfile.ARG_REVIEW_COUNT) ?: 0,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToChat = { targetId, targetName ->
                    navController.navigate(CommunityNavRoute.ChatDetail.createRoute(targetId, targetName))
                },
                onOpenCommentSheet = callbacks.onOpenPostComment,
                onOpenImageFull = { url -> navController.navigate(StudentNavRoute.ImageFull.createRoute(url)) },
                onOpenVideoPlayer = callbacks.onOpenVideoPlayer
            )
        }

        composable(
            route = StudentNavRoute.SavedMain.route,
            arguments = listOf(navArgument(StudentNavRoute.SavedMain.ARG_FILTER) {
                type = NavType.StringType
                defaultValue = "all"
            })
        ) { entry ->
            val context = LocalContext.current
            val savedVm: SavedViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            SavedRoute(
                viewModel = savedVm,
                initialFilterKey = entry.arguments?.getString(StudentNavRoute.SavedMain.ARG_FILTER)?.let(Uri::decode) ?: "all",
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
                onOpenImageFull = { url -> navController.navigate(StudentNavRoute.ImageFull.createRoute(url)) },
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
                onShareText = { subject, text -> openShareChooser(context, subject, text) }
            )
        }

        composable(route = StudentNavRoute.Settings.route) {
            val context = LocalContext.current
            val prefs = remember(context) {
                context.getSharedPreferences(DarkModeAnimationHelper.PREF_NAME, Context.MODE_PRIVATE)
            }
            var isDarkMode by remember { mutableStateOf(DarkModeAnimationHelper.isDarkMode(context)) }
            var notificationsEnabled by remember {
                mutableStateOf(prefs.getBoolean(OWNER_KEY_NOTIFICATIONS_ENABLED, true))
            }
            SettingsScreen(
                isDarkMode = isDarkMode,
                notificationsEnabled = notificationsEnabled,
                onBackClick = { navController.popBackStack() },
                onPersonalInfoClick = {
                    if (deps.userRepository.getCurrentUser() == null) {
                        Toast.makeText(context, "Vui lòng đăng nhập để xem thông tin cá nhân", Toast.LENGTH_SHORT).show()
                    } else {
                        navController.navigate(StudentNavRoute.EditProfile.route)
                    }
                },
                onPrivacyClick = { navController.navigate(StudentNavRoute.TermsPolicy.route) },
                onNotificationsToggle = { enabled ->
                    notificationsEnabled = enabled
                    prefs.edit().putBoolean(OWNER_KEY_NOTIFICATIONS_ENABLED, enabled).apply()
                    Toast.makeText(context, if (enabled) "Đã bật thông báo" else "Đã tắt thông báo", Toast.LENGTH_SHORT).show()
                },
                onDarkModeToggle = { enabled ->
                    isDarkMode = enabled
                    DarkModeAnimationHelper.startCloseCurtainAnimation(activity, enabled)
                },
                onFeedbackClick = { navController.navigate(StudentNavRoute.Feedback.route) },
                onAboutClick = { navController.navigate(StudentNavRoute.About.route) }
            )
        }

        composable(route = StudentNavRoute.HelpCenter.route) {
            val context = LocalContext.current
            HelpCenterScreen(
                onBackClick = { navController.popBackStack() },
                onFaqClick = { navController.navigate(StudentNavRoute.Faq.route) },
                onFeedbackClick = { navController.navigate(StudentNavRoute.Feedback.route) },
                onCallSupportClick = {
                    runCatching { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:19001234"))) }
                },
                onEmailSupportClick = {
                    runCatching {
                        val intent = Intent(Intent.ACTION_SENDTO).apply {
                            data = Uri.parse("mailto:support@studentfood.vn")
                            putExtra(Intent.EXTRA_SUBJECT, "[StudentFood] Hỗ trợ Chủ quán")
                        }
                        context.startActivity(intent)
                    }
                }
            )
        }

        composable(route = StudentNavRoute.About.route) {
            val context = LocalContext.current
            val versionName = remember(context) {
                runCatching {
                    context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0.0"
                }.getOrDefault("1.0.0")
            }
            AboutScreen(
                versionName = versionName,
                onBackClick = { navController.popBackStack() },
                onTermsClick = { navController.navigate(StudentNavRoute.TermsPolicy.route) },
                onPrivacyClick = { navController.navigate(StudentNavRoute.TermsPolicy.route) },
                onWebsiteClick = {
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.facebook.com/sonbanda11")))
                    }
                }
            )
        }

        composable(route = StudentNavRoute.Feedback.route) {
            val context = LocalContext.current
            FeedbackScreen(
                onBackClick = { navController.popBackStack() },
                onSubmitFeedback = { typeLabel, _ ->
                    Toast.makeText(context, "Cảm ơn góp ý ($typeLabel) của bạn!", Toast.LENGTH_LONG).show()
                    navController.popBackStack()
                }
            )
        }

        composable(route = StudentNavRoute.TermsPolicy.route) {
            val context = LocalContext.current
            var termsText by remember { mutableStateOf("") }
            var privacyText by remember { mutableStateOf("") }
            LaunchedEffect(Unit) {
                val (terms, privacy) = withContext(Dispatchers.IO) {
                    readOwnerRawUtf8(context, R.raw.terms) to readOwnerRawUtf8(context, R.raw.privacy_policy)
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
// SHARED CROSS-TAB DESTINATIONS
// =================================================================================================
private fun NavGraphBuilder.ownerSharedDestinations(
    navController: NavHostController,
    hiltFactory: ViewModelProvider.Factory,
    locationViewModel: LocationViewModel,
    deps: StudentNavDeps,
    callbacks: StudentNavCallbacks,
    latestReviewCommentEvent: ReviewCommentEvent?,
    onReviewCommentEventConsumed: () -> Unit
) {
    composable(
        route = StudentNavRoute.PlaceDetail.route,
        arguments = listOf(
            navArgument(StudentNavRoute.PlaceDetail.ARG_PLACE_ID) { type = NavType.StringType },
            navArgument(StudentNavRoute.PlaceDetail.ARG_LAT) { type = NavType.StringType; defaultValue = "0.0" },
            navArgument(StudentNavRoute.PlaceDetail.ARG_LNG) { type = NavType.StringType; defaultValue = "0.0" },
            navArgument(StudentNavRoute.PlaceDetail.ARG_DISTANCE) { type = NavType.StringType; defaultValue = "" },
            navArgument(StudentNavRoute.PlaceDetail.ARG_HAS_HOLDER) { type = NavType.BoolType; defaultValue = false }
        )
    ) { entry ->
        val detailVm: PlaceDetailViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
        val highlightVm: PlaceHighlightViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
        val args = entry.arguments
        val placeId = args?.getString(StudentNavRoute.PlaceDetail.ARG_PLACE_ID)?.let(Uri::decode).orEmpty()
        val lat = args?.getString(StudentNavRoute.PlaceDetail.ARG_LAT)?.let(Uri::decode)?.toDoubleOrNull() ?: 0.0
        val lng = args?.getString(StudentNavRoute.PlaceDetail.ARG_LNG)?.let(Uri::decode)?.toDoubleOrNull() ?: 0.0
        val distance = args?.getString(StudentNavRoute.PlaceDetail.ARG_DISTANCE)?.let(Uri::decode)?.takeIf { it.isNotBlank() }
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
                    StudentNavRoute.Review.createRoute(placeId = pid, totalReviews = totalReviews)
                )
            },
            onNavigateToReport = { pid, placeName, placeAddress ->
                navController.navigate(
                    StudentNavRoute.ReportPlace.createRoute(pid, placeName, placeAddress)
                )
            },
            onNavigateToSuggest = { navController.navigate(StudentNavRoute.SuggestPlace.route) },
            onOpenImageFull = { imageUrl ->
                navController.navigate(StudentNavRoute.ImageFull.createRoute(imageUrl))
            }
        )
    }

    composable(
        route = StudentNavRoute.Review.route,
        arguments = listOf(
            navArgument(StudentNavRoute.Review.ARG_PLACE_ID) { type = NavType.StringType; defaultValue = "" },
            navArgument(StudentNavRoute.Review.ARG_RESTAURANT_ID) { type = NavType.StringType; defaultValue = "" },
            navArgument(StudentNavRoute.Review.ARG_TOTAL_REVIEWS) { type = NavType.IntType; defaultValue = -1 },
            navArgument(StudentNavRoute.Review.ARG_MY_REVIEWS) { type = NavType.BoolType; defaultValue = false },
            navArgument(StudentNavRoute.Review.ARG_REVIEW_ID) { type = NavType.StringType; defaultValue = "" }
        )
    ) { entry ->
        val reviewVm: ReviewViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
        val args = entry.arguments
        val placeId = args?.getString(StudentNavRoute.Review.ARG_PLACE_ID)?.let(Uri::decode)?.takeIf { it.isNotBlank() }
        val restaurantId = args?.getString(StudentNavRoute.Review.ARG_RESTAURANT_ID)?.let(Uri::decode)?.takeIf { it.isNotBlank() } ?: placeId

        ReviewRoute(
            viewModel = reviewVm,
            userRepository = deps.userRepository,
            reviewRepository = deps.reviewRepository,
            favoriteRepository = deps.favoriteRepository,
            interactionSyncManager = deps.interactionSyncManager,
            tagApiService = deps.tagApiService,
            placeId = placeId,
            restaurantId = restaurantId,
            knownTotalReviews = args?.getInt(StudentNavRoute.Review.ARG_TOTAL_REVIEWS, -1) ?: -1,
            forceMyReviews = args?.getBoolean(StudentNavRoute.Review.ARG_MY_REVIEWS, false) ?: false,
            highlightReviewId = args?.getString(StudentNavRoute.Review.ARG_REVIEW_ID)?.let(Uri::decode)?.takeIf { it.isNotBlank() },
            latestCommentEvent = latestReviewCommentEvent,
            onCommentEventConsumed = onReviewCommentEventConsumed,
            onNavigateBack = { navController.popBackStack() },
            onOpenCommentSheet = callbacks.onOpenReviewComment,
            onOpenImageFull = { url -> navController.navigate(StudentNavRoute.ImageFull.createRoute(url)) },
            onOpenVideoPlayer = callbacks.onOpenVideoPlayer,
            onFinishForLogin = callbacks.onFinishActivity
        )
    }

    composable(route = StudentNavRoute.SuggestPlace.route) { entry ->
        val suggestVm: SuggestPlaceViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
        val pickedLat by entry.savedStateHandle.getStateFlow<Double?>(StudentNavRoute.KEY_PICKED_LAT, null).collectAsState()
        val pickedLng by entry.savedStateHandle.getStateFlow<Double?>(StudentNavRoute.KEY_PICKED_LNG, null).collectAsState()
        val pickedAddress by entry.savedStateHandle.getStateFlow<String?>(StudentNavRoute.KEY_PICKED_ADDRESS, null).collectAsState()
        val pickedLocation = remember(pickedLat, pickedLng, pickedAddress) {
            if (pickedLat != null && pickedLng != null) PickedLocationResult(pickedLat!!, pickedLng!!, pickedAddress) else null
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
            onOpenLocationPicker = { lat, lng, addr ->
                navController.navigate(StudentNavRoute.LocationPicker.createRoute(lat, lng, addr))
            },
            onNavigateBack = { navController.popBackStack() }
        )
    }

    composable(
        route = StudentNavRoute.LocationPicker.route,
        arguments = listOf(
            navArgument(StudentNavRoute.LocationPicker.ARG_LAT) { type = NavType.StringType; defaultValue = "" },
            navArgument(StudentNavRoute.LocationPicker.ARG_LNG) { type = NavType.StringType; defaultValue = "" },
            navArgument(StudentNavRoute.LocationPicker.ARG_ADDRESS) { type = NavType.StringType; defaultValue = "" }
        )
    ) { entry ->
        val args = entry.arguments
        LocationPickerRoute(
            locationViewModel = locationViewModel,
            initialLatitude = args?.getString(StudentNavRoute.LocationPicker.ARG_LAT)?.let(Uri::decode)?.toDoubleOrNull(),
            initialLongitude = args?.getString(StudentNavRoute.LocationPicker.ARG_LNG)?.let(Uri::decode)?.toDoubleOrNull(),
            initialAddress = args?.getString(StudentNavRoute.LocationPicker.ARG_ADDRESS)?.let(Uri::decode)?.takeIf { it.isNotBlank() },
            onBack = { navController.popBackStack() },
            onConfirm = { pickedLat, pickedLng, pickedAddress ->
                navController.previousBackStackEntry?.savedStateHandle?.apply {
                    set(StudentNavRoute.KEY_PICKED_LAT, pickedLat)
                    set(StudentNavRoute.KEY_PICKED_LNG, pickedLng)
                    set(StudentNavRoute.KEY_PICKED_ADDRESS, pickedAddress)
                }
                navController.popBackStack()
            }
        )
    }

    composable(
        route = StudentNavRoute.ReportPlace.route,
        arguments = listOf(
            navArgument(StudentNavRoute.ReportPlace.ARG_PLACE_ID) { type = NavType.StringType },
            navArgument(StudentNavRoute.ReportPlace.ARG_PLACE_NAME) { type = NavType.StringType; defaultValue = "" },
            navArgument(StudentNavRoute.ReportPlace.ARG_PLACE_ADDRESS) { type = NavType.StringType; defaultValue = "" }
        )
    ) { entry ->
        val reportVm: ReportPlaceViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
        val args = entry.arguments
        ReportPlaceRoute(
            viewModel = reportVm,
            userRepository = deps.userRepository,
            placeId = args?.getString(StudentNavRoute.ReportPlace.ARG_PLACE_ID)?.let(Uri::decode),
            placeName = args?.getString(StudentNavRoute.ReportPlace.ARG_PLACE_NAME)?.let(Uri::decode),
            placeAddress = args?.getString(StudentNavRoute.ReportPlace.ARG_PLACE_ADDRESS)?.let(Uri::decode)?.takeIf { it.isNotBlank() },
            onNavigateBack = { navController.popBackStack() }
        )
    }

    composable(
        route = StudentNavRoute.ImageFull.route,
        arguments = listOf(navArgument(StudentNavRoute.ImageFull.ARG_URL) {
            type = NavType.StringType
            defaultValue = ""
        })
    ) { entry ->
        FullScreenImageViewer(
            imageUrl = entry.arguments?.getString(StudentNavRoute.ImageFull.ARG_URL)?.let(Uri::decode).orEmpty(),
            onClose = { navController.popBackStack() }
        )
    }
}

private fun resolveOwnerUserId(userRepository: UserRepository): String {
    val uid = userRepository.getCurrentUserId()
    if (!uid.isNullOrBlank()) return uid
    return userRepository.getCurrentUser()?.userId.orEmpty()
}

private fun resolveOwnerCategoryTabIndex(raw: String?): Int {
    return when (raw?.trim()?.lowercase(Locale.getDefault())) {
        "restaurant", "nha_hang" -> 1
        "drink", "cafe", "quan_nuoc" -> 2
        "fastfood", "fast_food", "do_an_nhanh" -> 3
        "market", "cho", "sieu_thi" -> 4
        else -> 0
    }
}

private fun readOwnerRawUtf8(context: Context, @RawRes resId: Int): String {
    return try {
        context.resources.openRawResource(resId).use { inputStream ->
            BufferedReader(InputStreamReader(inputStream, StandardCharsets.UTF_8)).use { it.readText() }
        }
    } catch (_: Exception) {
        ""
    }
}
