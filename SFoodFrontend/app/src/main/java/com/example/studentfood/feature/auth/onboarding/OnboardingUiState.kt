package com.example.studentfood.feature.auth.onboarding

import com.example.studentfood.domain.model.common.OnboardingItem

/**
 * UI State cho màn hình Onboarding.
 */
data class OnboardingUiState(
    val items: List<OnboardingItem> = emptyList(),
    val currentPage: Int = 0,
    val isLoading: Boolean = false
)

/**
 * Sự kiện một lần khi người dùng hoàn thành hoặc bỏ qua Onboarding.
 */
sealed interface OnboardingEvent {
    data object Completed : OnboardingEvent
    data object Skipped : OnboardingEvent
}
