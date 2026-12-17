package com.example.studentfood.feature.admin.navigation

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
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.domain.repository.user.UserRepository
import com.example.studentfood.feature.admin.approval.AdminApprovalRoute
import com.example.studentfood.feature.admin.approval.AdminApprovalViewModel
import com.example.studentfood.feature.admin.approval.ApprovalTab
import com.example.studentfood.feature.admin.approval.contribution.AdminPlaceContributionsViewModel
import com.example.studentfood.feature.admin.approval.edit.AdminEditsViewModel
import com.example.studentfood.feature.admin.approval.menu.AdminMenuContributionsViewModel
import com.example.studentfood.feature.admin.approval.owner.AdminOwnerClaimsViewModel
import com.example.studentfood.feature.admin.approval.promotion.AdminPromotionsViewModel
import com.example.studentfood.feature.admin.approval.report.AdminReportsViewModel
import com.example.studentfood.feature.admin.approval.suggestion.AdminSuggestionsViewModel
import com.example.studentfood.feature.admin.dashboard.AdminDashboardRoute
import com.example.studentfood.feature.admin.dashboard.AdminDashboardViewModel
import com.example.studentfood.feature.admin.banners.AdminBannersScreen
import com.example.studentfood.feature.admin.banners.AdminBannersViewModel
import com.example.studentfood.feature.admin.categories.AdminCategoriesScreen
import com.example.studentfood.feature.admin.categories.AdminCategoriesViewModel
import com.example.studentfood.feature.admin.community.AdminCommunityRoute
import com.example.studentfood.feature.admin.community.AdminCommunityViewModel
import com.example.studentfood.feature.admin.places.AdminPlacesScreen
import com.example.studentfood.feature.admin.places.AdminPlacesViewModel
import com.example.studentfood.feature.admin.reviews.AdminReviewsScreen
import com.example.studentfood.feature.admin.reviews.AdminReviewsViewModel
import com.example.studentfood.feature.admin.system.AdminSystemScreen
import com.example.studentfood.feature.admin.system.AdminSystemViewModel
import com.example.studentfood.feature.admin.tags.AdminTagsScreen
import com.example.studentfood.feature.admin.tags.AdminTagsViewModel
import com.example.studentfood.feature.admin.universities.AdminUniversitiesScreen
import com.example.studentfood.feature.admin.universities.AdminUniversitiesViewModel
import com.example.studentfood.feature.admin.users.AdminActiveUsersRoute
import com.example.studentfood.feature.admin.users.AdminActiveUsersViewModel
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
import com.example.studentfood.feature.community.friends.chat.SquadChatRoute
import com.example.studentfood.feature.community.friends.chat.SquadChatViewModel
import com.example.studentfood.feature.community.friends.detail.FoodieSquadDetailRoute
import com.example.studentfood.feature.community.friends.detail.FoodieSquadDetailViewModel
import com.example.studentfood.feature.community.navigation.CommunityNavRoute
import com.example.studentfood.feature.community.search.CommunitySearchRoute
import com.example.studentfood.feature.community.search.CommunitySearchViewModel
import com.example.studentfood.feature.home.header.location.LocationViewModel
import com.example.studentfood.feature.home.navigation.HomeNavRoute
import com.example.studentfood.feature.home.notification.NotificationDetailScreen
import com.example.studentfood.feature.home.notification.NotificationRoute
import com.example.studentfood.feature.home.notification.NotificationViewModel
import com.example.studentfood.feature.place.PlaceUiMapper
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
import com.example.studentfood.feature.student.nearby.map.LocationPickerRoute
import com.example.studentfood.feature.student.saved.SavedRoute
import com.example.studentfood.feature.student.saved.SavedViewModel
import com.example.studentfood.core.ui.components.FullScreenImageViewer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets

private const val ADMIN_KEY_NOTIFICATIONS_ENABLED = "notifications_enabled"

fun NavHostController.navigateToAdminTab(tab: AdminTab) {
    navigate(tab.graphRoute) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun AdminNavGraph(
    navController: NavHostController,
    activity: FragmentActivity,
    locationViewModel: LocationViewModel,
    deps: StudentNavDeps,
    callbacks: StudentNavCallbacks,
    unreadNotificationCount: Int,
    targetApprovalTab: ApprovalTab,
    onPendingCountChanged: (Int) -> Unit,
    onCommunityPendingCountChanged: (Int) -> Unit = {},
    onNavigateToApprovalTab: (ApprovalTab) -> Unit,
    onNavigateToUsersTab: () -> Unit,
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
                    } else null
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
        startDestination = AdminTab.Dashboard.graphRoute,
        modifier = modifier
    ) {
        // 1. DASHBOARD GRAPH
        adminDashboardNestedGraph(
            navController = navController,
            hiltFactory = hiltFactory,
            unreadNotificationCount = unreadNotificationCount,
            onPendingCountChanged = onPendingCountChanged,
            onNavigateToApprovalTab = onNavigateToApprovalTab,
            onNavigateToUsersTab = onNavigateToUsersTab,
            navigateToPlaceDetail = navigateToPlaceDetail
        )

        // 2. APPROVAL GRAPH
        adminApprovalNestedGraph(
            navController = navController,
            hiltFactory = hiltFactory,
            targetApprovalTab = targetApprovalTab,
            onPendingCountChanged = onPendingCountChanged,
            navigateToPlaceDetail = navigateToPlaceDetail
        )

        // 3. USERS GRAPH
        adminUsersNestedGraph(
            navController = navController,
            hiltFactory = hiltFactory
        )

        // 4. COMMUNITY MANAGEMENT GRAPH (DEDICATED ADMIN TAB)
        adminCommunityNestedGraph(
            navController = navController,
            hiltFactory = hiltFactory,
            deps = deps,
            callbacks = callbacks,
            onCommunityPendingCountChanged = onCommunityPendingCountChanged,
            navigateToPlaceDetail = navigateToPlaceDetail,
            openShareChooser = openShareChooser
        )

        // 5. PROFILE GRAPH
        adminProfileNestedGraph(
            navController = navController,
            activity = activity,
            hiltFactory = hiltFactory,
            deps = deps,
            callbacks = callbacks,
            navigateToPlaceDetail = navigateToPlaceDetail,
            openShareChooser = openShareChooser
        )

        // SHARED CROSS-TAB DESTINATIONS
        adminSharedDestinations(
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
// TAB 1: DASHBOARD
// =================================================================================================
private fun NavGraphBuilder.adminDashboardNestedGraph(
    navController: NavHostController,
    hiltFactory: ViewModelProvider.Factory,
    unreadNotificationCount: Int,
    onPendingCountChanged: (Int) -> Unit,
    onNavigateToApprovalTab: (ApprovalTab) -> Unit,
    onNavigateToUsersTab: () -> Unit,
    navigateToPlaceDetail: (Place?, String, Double, Double, String?) -> Unit
) {
    navigation(
        route = AdminGraph.DASHBOARD,
        startDestination = AdminNavRoute.Dashboard.route
    ) {
        composable(route = AdminNavRoute.Dashboard.route) { entry ->
            val dashboardVm: AdminDashboardViewModel =
                viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            AdminDashboardRoute(
                viewModel = dashboardVm,
                unreadNotificationCount = unreadNotificationCount,
                onPendingCountChanged = onPendingCountChanged,
                onOpenApproval = onNavigateToApprovalTab,
                onOpenUsers = onNavigateToUsersTab,
                onOpenBanners = { navController.navigate(AdminNavRoute.Banners.route) },
                onOpenCategories = { navController.navigate(AdminNavRoute.Categories.route) },
                onOpenUniversities = { navController.navigate(AdminNavRoute.Universities.route) },
                onOpenTags = { navController.navigate(AdminNavRoute.Tags.route) },
                onOpenPlaces = { navController.navigate(AdminNavRoute.Places.route) },
                onOpenReviews = { navController.navigate(AdminNavRoute.Reviews.route) },
                onOpenSystem = { navController.navigate(AdminNavRoute.System.route) },
                onOpenNotifications = { navController.navigate(HomeNavRoute.Notification.route) }
            )
        }

        composable(route = AdminNavRoute.Banners.route) { entry ->
            val context = LocalContext.current
            val bannersVm: AdminBannersViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            val state by bannersVm.state.collectAsState()
            AdminBannersScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onRefresh = bannersVm::load,
                onUploadImage = { uri, done -> bannersVm.uploadImage(context.contentResolver, uri, done) },
                onSave = { banner, title, url, action, target, order, active, start, end ->
                    bannersVm.save(banner?.id, title, url, action, target, order, active, start, end)
                },
                onToggle = bannersVm::toggle,
                onDelete = bannersVm::delete,
                onMoveItem = bannersVm::moveItem,
                onSaveOrder = bannersVm::saveOrder
            )
        }

        composable(route = AdminNavRoute.Categories.route) { entry ->
            val categoriesVm: AdminCategoriesViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            val state by categoriesVm.state.collectAsState()
            AdminCategoriesScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onRefresh = categoriesVm::load,
                onSave = categoriesVm::save,
                onToggle = categoriesVm::toggle,
                onDelete = categoriesVm::delete,
                onMoveItem = categoriesVm::moveItem,
                onSaveOrder = categoriesVm::saveOrder
            )
        }

        composable(route = AdminNavRoute.Universities.route) { entry ->
            val uniVm: AdminUniversitiesViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            AdminUniversitiesScreen(
                viewModel = uniVm,
                onBack = { navController.popBackStack() }
            )
        }

        composable(route = AdminNavRoute.Tags.route) { entry ->
            val tagsVm: AdminTagsViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            AdminTagsScreen(
                viewModel = tagsVm,
                onBack = { navController.popBackStack() }
            )
        }

        composable(route = AdminNavRoute.Places.route) { entry ->
            val placesVm: AdminPlacesViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            AdminPlacesScreen(
                viewModel = placesVm,
                onBack = { navController.popBackStack() },
                onOpenPlaceDetail = { placeId -> navigateToPlaceDetail(null, placeId, 0.0, 0.0, null) }
            )
        }

        composable(route = AdminNavRoute.Reviews.route) { entry ->
            val reviewsVm: AdminReviewsViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            AdminReviewsScreen(
                viewModel = reviewsVm,
                onBack = { navController.popBackStack() },
                onOpenPlaceDetail = { placeId -> navigateToPlaceDetail(null, placeId, 0.0, 0.0, null) },
                onOpenUserProfile = { userId -> navController.navigate(StudentNavRoute.PublicUserProfile.createRoute(userId)) },
                onOpenImageFull = { url -> navController.navigate(StudentNavRoute.ImageFull.createRoute(url)) }
            )
        }

        composable(route = AdminNavRoute.System.route) { entry ->
            val systemVm: AdminSystemViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            AdminSystemScreen(
                viewModel = systemVm,
                onBack = { navController.popBackStack() }
            )
        }

        composable(route = HomeNavRoute.Notification.route) { entry ->
            val notificationVm: NotificationViewModel =
                viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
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
    }
}

// =================================================================================================
// TAB 2: APPROVAL CENTER
// =================================================================================================
private fun NavGraphBuilder.adminApprovalNestedGraph(
    navController: NavHostController,
    hiltFactory: ViewModelProvider.Factory,
    targetApprovalTab: ApprovalTab,
    onPendingCountChanged: (Int) -> Unit,
    navigateToPlaceDetail: (Place?, String, Double, Double, String?) -> Unit
) {
    navigation(
        route = AdminGraph.APPROVAL,
        startDestination = AdminNavRoute.Approval.route
    ) {
        composable(route = AdminNavRoute.Approval.route) { entry ->
            val approvalVm: AdminApprovalViewModel =
                viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            val suggestionsVm: AdminSuggestionsViewModel =
                viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            val editsVm: AdminEditsViewModel =
                viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            val reportsVm: AdminReportsViewModel =
                viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            val claimsVm: AdminOwnerClaimsViewModel =
                viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            val contributionsVm: AdminPlaceContributionsViewModel =
                viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            val promotionsVm: AdminPromotionsViewModel =
                viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            val menuContributionsVm: AdminMenuContributionsViewModel =
                viewModel(viewModelStoreOwner = entry, factory = hiltFactory)

            AdminApprovalRoute(
                approvalViewModel = approvalVm,
                suggestionsViewModel = suggestionsVm,
                editsViewModel = editsVm,
                reportsViewModel = reportsVm,
                claimsViewModel = claimsVm,
                contributionsViewModel = contributionsVm,
                promotionsViewModel = promotionsVm,
                menuContributionsViewModel = menuContributionsVm,
                initialTab = targetApprovalTab,
                onPendingCountChanged = onPendingCountChanged,
                onOpenPlaceDetail = { placeId ->
                    navigateToPlaceDetail(null, placeId, 0.0, 0.0, null)
                },
                onOpenUserProfile = { userId ->
                    navController.navigate(StudentNavRoute.PublicUserProfile.createRoute(userId))
                },
                onOpenImageFull = { url ->
                    navController.navigate(StudentNavRoute.ImageFull.createRoute(url))
                }
            )
        }
    }
}

// =================================================================================================
// TAB 3: USER MANAGEMENT
// =================================================================================================
private fun NavGraphBuilder.adminUsersNestedGraph(
    navController: NavHostController,
    hiltFactory: ViewModelProvider.Factory
) {
    navigation(
        route = AdminGraph.USERS,
        startDestination = AdminNavRoute.Users.route
    ) {
        composable(route = AdminNavRoute.Users.route) { entry ->
            val usersVm: AdminActiveUsersViewModel =
                viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            AdminActiveUsersRoute(
                viewModel = usersVm,
                onOpenUserProfile = { userId, reviewCount ->
                    navController.navigate(
                        StudentNavRoute.PublicUserProfile.createRoute(userId, reviewCount)
                    )
                }
            )
        }
    }
}

// =================================================================================================
// TAB 4: COMMUNITY MANAGEMENT (DEDICATED ADMIN MODERATION)
// =================================================================================================
private fun NavGraphBuilder.adminCommunityNestedGraph(
    navController: NavHostController,
    hiltFactory: ViewModelProvider.Factory,
    deps: StudentNavDeps,
    callbacks: StudentNavCallbacks,
    onCommunityPendingCountChanged: (Int) -> Unit,
    navigateToPlaceDetail: (Place?, String, Double, Double, String?) -> Unit,
    openShareChooser: (Context, String?, String) -> Unit
) {
    navigation(
        route = AdminGraph.COMMUNITY,
        startDestination = AdminNavRoute.Community.route
    ) {
        composable(route = AdminNavRoute.Community.route) { entry ->
            val adminCommunityVm: AdminCommunityViewModel =
                viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            AdminCommunityRoute(
                viewModel = adminCommunityVm,
                onPendingReportsChanged = onCommunityPendingCountChanged,
                onOpenUserProfile = { userId ->
                    navController.navigate(StudentNavRoute.PublicUserProfile.createRoute(userId))
                },
                onOpenPlaceDetail = { placeId ->
                    navigateToPlaceDetail(null, placeId, 0.0, 0.0, null)
                },
                onOpenImageFull = { imageUrl ->
                    navController.navigate(StudentNavRoute.ImageFull.createRoute(imageUrl))
                },
                onOpenVideoPlayer = callbacks.onOpenVideoPlayer,
                onOpenPostComment = callbacks.onOpenPostComment,
                onOpenSquadDetail = { squadId ->
                    navController.navigate(CommunityNavRoute.SquadDetail.createRoute(squadId))
                }
            )
        }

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
                userName = user?.fullName?.takeIf { it.isNotBlank() } ?: "Quản trị viên",
                userEmail = user?.email.orEmpty(),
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
                onShareText = { text -> openShareChooser(context, null, text) }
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
                currentUserId = resolveAdminUserId(deps.userRepository),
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
                currentUserId = resolveAdminUserId(deps.userRepository),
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
                    key = "admin_my_posts_create_${postToEdit?.postId ?: "new"}",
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
// TAB 5: PROFILE
// =================================================================================================
private fun NavGraphBuilder.adminProfileNestedGraph(
    navController: NavHostController,
    activity: FragmentActivity,
    hiltFactory: ViewModelProvider.Factory,
    deps: StudentNavDeps,
    callbacks: StudentNavCallbacks,
    navigateToPlaceDetail: (Place?, String, Double, Double, String?) -> Unit,
    openShareChooser: (Context, String?, String) -> Unit
) {
    navigation(
        route = AdminGraph.PROFILE,
        startDestination = StudentNavRoute.ProfileMain.route
    ) {
        composable(route = StudentNavRoute.ProfileMain.route) { entry ->
            val context = LocalContext.current
            val profileVm: ProfileViewModel = viewModel(viewModelStoreOwner = entry, factory = hiltFactory)
            ProfileRoute(
                viewModel = profileVm,
                hostActivityProvider = { activity },
                onOpenEditProfile = { navController.navigate(StudentNavRoute.EditProfile.route) },
                onSelectOwnerManageTab = { navController.navigateToAdminTab(AdminTab.Dashboard) },
                onNavigateMenuItem = { itemId, _, _ ->
                    when (itemId) {
                        ProfileMenuIds.NOTIFICATION -> navController.navigate(HomeNavRoute.Notification.route)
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
                mutableStateOf(prefs.getBoolean(ADMIN_KEY_NOTIFICATIONS_ENABLED, true))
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
                    prefs.edit().putBoolean(ADMIN_KEY_NOTIFICATIONS_ENABLED, enabled).apply()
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
                            putExtra(Intent.EXTRA_SUBJECT, "[StudentFood] Hỗ trợ Quản trị viên")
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
                    readAdminRawUtf8(context, R.raw.terms) to readAdminRawUtf8(context, R.raw.privacy_policy)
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
private fun NavGraphBuilder.adminSharedDestinations(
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

private fun resolveAdminUserId(userRepository: UserRepository): String {
    val uid = userRepository.getCurrentUserId()
    if (!uid.isNullOrBlank()) return uid
    return userRepository.getCurrentUser()?.userId.orEmpty()
}

private fun readAdminRawUtf8(context: Context, @RawRes resId: Int): String {
    return try {
        context.resources.openRawResource(resId).use { inputStream ->
            BufferedReader(InputStreamReader(inputStream, StandardCharsets.UTF_8)).use { it.readText() }
        }
    } catch (_: Exception) {
        ""
    }
}
