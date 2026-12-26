package com.example.studentfood.feature.auth.university

import com.example.studentfood.domain.model.user.University
import com.example.studentfood.domain.model.user.User

/**
 * UI State duy nhất của màn hình Chọn trường đại học.
 */
data class SelectUniversityUiState(
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val isConfirming: Boolean = false,
    val errorMessage: String? = null,
    val universities: List<University> = emptyList(),
    val selectedUniversity: University? = null
)

/**
 * Sự kiện một lần phát từ [SelectUniversityViewModel].
 */
sealed interface SelectUniversityEvent {
    data class UniversityConfirmed(val updatedUser: User?) : SelectUniversityEvent
    data class ShowError(val message: String) : SelectUniversityEvent
}
