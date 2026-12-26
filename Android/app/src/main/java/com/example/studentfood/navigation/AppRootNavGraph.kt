package com.example.studentfood.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.fragment.app.FragmentActivity
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.studentfood.domain.model.community.Post
import com.example.studentfood.domain.model.place.Review
import com.example.studentfood.domain.model.user.User
import com.example.studentfood.feature.admin.navigation.AdminAppScaffold
import com.example.studentfood.feature.auth.navigation.AuthNavGraph
import com.example.studentfood.feature.auth.navigation.AuthRoute
import com.example.studentfood.feature.auth.profilesetup.ProfileSetupViewModel
import com.example.studentfood.feature.home.header.location.LocationViewModel
import com.example.studentfood.feature.owner.navigation.OwnerAppScaffold
import com.example.studentfood.feature.place.PlaceViewModel
import com.example.studentfood.feature.place.place_detail.review.ReviewCommentEvent
import com.example.studentfood.feature.student.navigation.StudentAppScaffold
import com.example.studentfood.feature.student.navigation.StudentDeepLink
import com.example.studentfood.feature.student.navigation.StudentNavDeps
import com.example.studentfood.feature.home.weather.WeatherViewModel

/**
 * Các tuyến gốc (Root destinations) của toàn bộ ứng dụng Single-Activity:
 * Auth -> Student / Owner / Admin nằm trong 1 Root NavHost duy nhất.
 */
sealed class AppRootRoute(val route: String) {
    data object Auth : AppRootRoute("root_auth?action={action}") {
        const val ARG_ACTION = "action"
        const val ACTION_SPLASH = "SPLASH"
        const val ACTION_LOGIN = "LOGIN"
        const val ACTION_LOGIN_SAVED = "LOGIN_SAVED"
        const val ACTION_REGISTER = "REGISTER"
        const val ACTION_SELECT_UNIVERSITY = "SELECT_UNIVERSITY"

        fun createRoute(action: String = ACTION_SPLASH): String = "root_auth?action=$action"
    }

    data object Student : AppRootRoute("root_student")
    data object Owner : AppRootRoute("root_owner")
    data object Admin : AppRootRoute("root_admin")
}

sealed class RootNavCommand(val eventId: Long = System.nanoTime()) {
    data class OpenAuth(val action: String) : RootNavCommand()
    data class OpenRole(val role: User.Role) : RootNavCommand()
}

/**
 * Actions cấp Root cho phép mọi màn hình con điều hướng thẳng qua Root NavController
 * (ví dụ đăng xuất -> Login, chọn trường -> SelectUniversity) mà không cần tạo Activity mới.
 */
data class AppRootActions(
    val openLogin: () -> Unit = {},
    val openSelectUniversity: () -> Unit = {}
)

val LocalAppRootActions = compositionLocalOf { AppRootActions() }

@Composable
fun AppRootNavGraph(
    activity: FragmentActivity,
    initialAuthAction: String,
    pendingRootCommand: RootNavCommand?,
    onRootCommandConsumed: () -> Unit,
    profileSetupViewModel: ProfileSetupViewModel,
    locationViewModel: LocationViewModel,
    placeViewModel: PlaceViewModel,
    weatherViewModel: WeatherViewModel,
    deps: StudentNavDeps,
    unreadNotificationCount: Int,
    isOffline: Boolean,
    pendingDeepLink: StudentDeepLink?,
    onDeepLinkConsumed: () -> Unit,
    latestReviewCommentEvent: ReviewCommentEvent?,
    onReviewCommentEventConsumed: () -> Unit,
    onSessionActivated: () -> Unit,
    onOpenAiAssistant: () -> Unit,
    onOpenPostComment: (Post) -> Unit,
    onOpenReviewComment: (Review) -> Unit,
    onOpenVideoPlayer: (String) -> Unit,
    onFinishActivity: () -> Unit
) {
    val rootNavController = rememberNavController()

    val navigateToRole: (User.Role?) -> Unit = { role ->
        onSessionActivated()
        val targetRoute = when (role ?: User.Role.STUDENT) {
            User.Role.ADMIN -> AppRootRoute.Admin.route
            User.Role.OWNER -> AppRootRoute.Owner.route
            else -> AppRootRoute.Student.route
        }
        rootNavController.navigate(targetRoute) {
            popUpTo(0) { inclusive = true }
            launchSingleTop = true
        }
    }

    val navigateToGuestMode: () -> Unit = {
        rootNavController.navigate(AppRootRoute.Student.route) {
            popUpTo(0) { inclusive = true }
            launchSingleTop = true
        }
    }

    val navigateToLogin: () -> Unit = {
        val targetAction = if (deps.userRepository.getSavedAccount() != null) {
            AppRootRoute.Auth.ACTION_LOGIN_SAVED
        } else {
            AppRootRoute.Auth.ACTION_LOGIN
        }
        rootNavController.navigate(AppRootRoute.Auth.createRoute(targetAction)) {
            popUpTo(0) { inclusive = true }
            launchSingleTop = true
        }
    }

    val navigateToSelectUniversity: () -> Unit = {
        rootNavController.navigate(
            AppRootRoute.Auth.createRoute(AppRootRoute.Auth.ACTION_SELECT_UNIVERSITY)
        ) {
            launchSingleTop = true
        }
    }

    // Xử lý lệnh điều hướng cấp Root từ Intent (Email Link login, Deep Link, v.v.)
    LaunchedEffect(pendingRootCommand?.eventId) {
        val cmd = pendingRootCommand ?: return@LaunchedEffect
        when (cmd) {
            is RootNavCommand.OpenRole -> navigateToRole(cmd.role)
            is RootNavCommand.OpenAuth -> {
                if (cmd.action == AppRootRoute.Auth.ACTION_SELECT_UNIVERSITY) {
                    navigateToSelectUniversity()
                } else {
                    rootNavController.navigate(AppRootRoute.Auth.createRoute(cmd.action)) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
        }
        onRootCommandConsumed()
    }

    val rootActions = AppRootActions(
        openLogin = navigateToLogin,
        openSelectUniversity = navigateToSelectUniversity
    )

    androidx.compose.runtime.CompositionLocalProvider(
        LocalAppRootActions provides rootActions
    ) {
        NavHost(
            navController = rootNavController,
            startDestination = AppRootRoute.Auth.createRoute(initialAuthAction)
        ) {
            // 1. LUỒNG XÁC THỰC (Splash / Onboarding / Login / Saved / SelectUniversity)
            composable(
                route = AppRootRoute.Auth.route,
                arguments = listOf(
                    navArgument(AppRootRoute.Auth.ARG_ACTION) {
                        type = NavType.StringType
                        defaultValue = AppRootRoute.Auth.ACTION_SPLASH
                    }
                )
            ) { entry ->
                val action = entry.arguments
                    ?.getString(AppRootRoute.Auth.ARG_ACTION)
                    ?.uppercase()
                    ?: AppRootRoute.Auth.ACTION_SPLASH

                val authStartDest = when (action) {
                    AppRootRoute.Auth.ACTION_LOGIN -> AuthRoute.Login.createRoute(registerMode = false)
                    AppRootRoute.Auth.ACTION_LOGIN_SAVED -> AuthRoute.LoginSaved.route
                    AppRootRoute.Auth.ACTION_REGISTER -> AuthRoute.Login.createRoute(registerMode = true)
                    AppRootRoute.Auth.ACTION_SELECT_UNIVERSITY -> AuthRoute.SelectUniversity.route
                    else -> AuthRoute.Splash.route
                }

                AuthNavGraph(
                    startDestination = authStartDest,
                    profileSetupViewModel = profileSetupViewModel,
                    onNavigateToMainByRole = navigateToRole,
                    onNavigateToGuestMode = navigateToGuestMode,
                    onFinishAuthFlow = {
                        if (!rootNavController.popBackStack()) {
                            onFinishActivity()
                        }
                    }
                )
            }

            // 2. VAI TRÒ SINH VIÊN (STUDENT)
            composable(route = AppRootRoute.Student.route) {
                StudentAppScaffold(
                    activity = activity,
                    locationViewModel = locationViewModel,
                    placeViewModel = placeViewModel,
                    weatherViewModel = weatherViewModel,
                    deps = deps,
                    unreadNotificationCount = unreadNotificationCount,
                    isOffline = isOffline,
                    pendingDeepLink = pendingDeepLink,
                    onDeepLinkConsumed = onDeepLinkConsumed,
                    latestReviewCommentEvent = latestReviewCommentEvent,
                    onReviewCommentEventConsumed = onReviewCommentEventConsumed,
                    onOpenAiAssistant = onOpenAiAssistant,
                    onOpenPostComment = onOpenPostComment,
                    onOpenReviewComment = onOpenReviewComment,
                    onOpenVideoPlayer = onOpenVideoPlayer,
                    onNavigateToLogin = navigateToLogin,
                    onNavigateToSelectUniversity = navigateToSelectUniversity,
                    onFinishActivity = onFinishActivity
                )
            }

            // 3. VAI TRÒ CHỦ QUÁN (OWNER)
            composable(route = AppRootRoute.Owner.route) {
                OwnerAppScaffold(
                    activity = activity,
                    locationViewModel = locationViewModel,
                    placeViewModel = placeViewModel,
                    weatherViewModel = weatherViewModel,
                    deps = deps,
                    unreadNotificationCount = unreadNotificationCount,
                    latestReviewCommentEvent = latestReviewCommentEvent,
                    onReviewCommentEventConsumed = onReviewCommentEventConsumed,
                    onOpenAiAssistant = onOpenAiAssistant,
                    onOpenPostComment = onOpenPostComment,
                    onOpenReviewComment = onOpenReviewComment,
                    onOpenVideoPlayer = onOpenVideoPlayer,
                    onNavigateToLogin = navigateToLogin,
                    onNavigateToSelectUniversity = navigateToSelectUniversity,
                    onFinishActivity = onFinishActivity
                )
            }

            // 4. VAI TRÒ QUẢN TRỊ VIÊN (ADMIN)
            composable(route = AppRootRoute.Admin.route) {
                AdminAppScaffold(
                    activity = activity,
                    locationViewModel = locationViewModel,
                    deps = deps,
                    unreadNotificationCount = unreadNotificationCount,
                    latestReviewCommentEvent = latestReviewCommentEvent,
                    onReviewCommentEventConsumed = onReviewCommentEventConsumed,
                    onOpenPostComment = onOpenPostComment,
                    onOpenReviewComment = onOpenReviewComment,
                    onOpenVideoPlayer = onOpenVideoPlayer,
                    onNavigateToLogin = navigateToLogin,
                    onNavigateToSelectUniversity = navigateToSelectUniversity,
                    onFinishActivity = onFinishActivity
                )
            }
        }
    }
}
