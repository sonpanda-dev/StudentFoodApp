package com.example.studentfood.feature.auth.login

import com.example.studentfood.domain.model.user.User

/**
 * UI State duy nhất của màn hình Đăng nhập / Đăng ký.
 */
data class LoginUiState(
    val isLoginMode: Boolean = true,
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val isLoading: Boolean = false
)

/**
 * Sự kiện một lần phát từ [LoginViewModel] (không lưu lại khi xoay màn hình / recompose).
 */
sealed interface LoginEvent {
    data class AuthSuccess(val user: User?, val fromRegister: Boolean) : LoginEvent
    data class RequireEmailOtp(val email: String, val password: String) : LoginEvent
    data class ShowToast(val message: String) : LoginEvent
}
