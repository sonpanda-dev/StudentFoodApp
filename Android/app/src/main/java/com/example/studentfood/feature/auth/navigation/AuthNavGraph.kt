package com.example.studentfood.feature.auth.navigation

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.studentfood.domain.model.user.User
import com.example.studentfood.feature.auth.login.LoginRoute
import com.example.studentfood.feature.auth.login.LoginViewModel
import com.example.studentfood.feature.auth.login.saved.LoginSavedAccountViewModel
import com.example.studentfood.feature.auth.login.saved.LoginSavedRoute
import com.example.studentfood.feature.auth.onboarding.OnboardingRoute
import com.example.studentfood.feature.auth.onboarding.OnboardingViewModel
import com.example.studentfood.feature.auth.profilesetup.ProfileSetupViewModel
import com.example.studentfood.feature.auth.splash.SplashRoute
import com.example.studentfood.feature.auth.splash.SplashViewModel
import com.example.studentfood.feature.auth.university.SelectUniversityRoute
import com.example.studentfood.feature.auth.university.SelectUniversityViewModel

/**
 * Single Jetpack Compose Navigation graph for the entire Auth feature.
 */
@Composable
fun AuthNavGraph(
    startDestination: String = AuthRoute.Splash.route,
    profileSetupViewModel: ProfileSetupViewModel,
    onNavigateToMainByRole: (User.Role?) -> Unit,
    onNavigateToGuestMode: () -> Unit,
    onFinishAuthFlow: () -> Unit
) {
    val navController = rememberNavController()
    val activity = LocalContext.current as ComponentActivity
    val hiltFactory = activity.defaultViewModelProviderFactory
    val isStandaloneSelectUniversity = startDestination == AuthRoute.SelectUniversity.route

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // 1. SPLASH
        composable(route = AuthRoute.Splash.route) { backStackEntry ->
            val splashViewModel: SplashViewModel = viewModel(
                viewModelStoreOwner = backStackEntry,
                factory = hiltFactory
            )
            SplashRoute(
                viewModel = splashViewModel,
                onNavigateToOnboarding = {
                    navController.navigate(AuthRoute.Onboarding.route) {
                        popUpTo(AuthRoute.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToSavedLogin = {
                    navController.navigate(AuthRoute.LoginSaved.route) {
                        popUpTo(AuthRoute.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.navigate(AuthRoute.Login.createRoute(registerMode = false)) {
                        popUpTo(AuthRoute.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToMainByRole = onNavigateToMainByRole
            )
        }

        // 2. ONBOARDING
        composable(route = AuthRoute.Onboarding.route) { backStackEntry ->
            val onboardingViewModel: OnboardingViewModel = viewModel(
                viewModelStoreOwner = backStackEntry,
                factory = hiltFactory
            )
            OnboardingRoute(
                viewModel = onboardingViewModel,
                onComplete = {
                    navController.navigate(AuthRoute.Login.createRoute(registerMode = false)) {
                        popUpTo(AuthRoute.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        // 3. SAVED ACCOUNT QUICK LOGIN
        composable(route = AuthRoute.LoginSaved.route) { backStackEntry ->
            val savedViewModel: LoginSavedAccountViewModel = viewModel(
                viewModelStoreOwner = backStackEntry,
                factory = hiltFactory
            )
            LoginSavedRoute(
                viewModel = savedViewModel,
                onSwitchToNormalLogin = {
                    navController.navigate(AuthRoute.Login.createRoute(registerMode = false)) {
                        launchSingleTop = true
                    }
                },
                onLoginSuccess = onNavigateToMainByRole
            )
        }

        // 4. LOGIN / REGISTER + PROFILE SETUP SHEETS
        composable(
            route = AuthRoute.Login.route,
            arguments = listOf(
                navArgument(AuthRoute.Login.ARG_REGISTER_MODE) {
                    type = NavType.BoolType
                    defaultValue = false
                }
            )
        ) { backStackEntry ->
            val initialRegisterMode =
                backStackEntry.arguments?.getBoolean(AuthRoute.Login.ARG_REGISTER_MODE) ?: false
            val loginViewModel: LoginViewModel = viewModel(
                viewModelStoreOwner = backStackEntry,
                factory = hiltFactory
            )
            LoginRoute(
                loginViewModel = loginViewModel,
                profileSetupViewModel = profileSetupViewModel,
                initialRegisterMode = initialRegisterMode,
                onNavigateToSelectUniversity = {
                    navController.navigate(AuthRoute.SelectUniversity.route) {
                        launchSingleTop = true
                    }
                },
                onNavigateToRoleHome = { role ->
                    if (role == null) {
                        onNavigateToGuestMode()
                    } else {
                        onNavigateToMainByRole(role)
                    }
                }
            )
        }

        // 5. SELECT UNIVERSITY
        composable(route = AuthRoute.SelectUniversity.route) { backStackEntry ->
            val universityViewModel: SelectUniversityViewModel = viewModel(
                viewModelStoreOwner = backStackEntry,
                factory = hiltFactory
            )
            val setupUser = profileSetupViewModel.user
            LaunchedEffect(setupUser) {
                if (setupUser != null) {
                    universityViewModel.setUser(setupUser)
                }
            }
            SelectUniversityRoute(
                viewModel = universityViewModel,
                onBack = {
                    if (isStandaloneSelectUniversity) {
                        onFinishAuthFlow()
                    } else {
                        navController.popBackStack()
                    }
                },
                onUniversitySelected = { updatedUser ->
                    if (isStandaloneSelectUniversity) {
                        onFinishAuthFlow()
                    } else {
                        if (updatedUser != null) {
                            profileSetupViewModel.onUniversitySelected(updatedUser)
                        }
                        navController.popBackStack()
                    }
                }
            )
        }
    }
}
