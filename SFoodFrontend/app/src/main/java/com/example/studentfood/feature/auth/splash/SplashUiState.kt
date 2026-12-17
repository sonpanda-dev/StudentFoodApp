package com.example.studentfood.feature.auth.splash

import com.example.studentfood.domain.model.user.User

/**
 * UI State của màn hình Splash.
 */
data class SplashUiState(
    val isChecking: Boolean = true
)

/**
 * Sự kiện điều hướng một lần từ Splash.
 */
sealed interface SplashEvent {
    data object NavigateToOnboarding : SplashEvent
    data class NavigateToMain(val role: User.Role?) : SplashEvent
    data object NavigateToSavedLogin : SplashEvent
    data object NavigateToLogin : SplashEvent
}
