package com.example.studentfood.feature.auth.login

import android.util.Patterns

/**
 * Kết quả validate form đăng nhập / đăng ký.
 */
data class LoginValidationResult(
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null
) {
    val isValid: Boolean
        get() = emailError == null && passwordError == null && confirmPasswordError == null
}

/**
 * Bộ kiểm tra dữ liệu đầu vào và ánh xạ lỗi backend về đúng ô nhập liệu.
 */
object LoginValidator {

    const val MAX_EMAIL_LENGTH = 50
    const val MAX_PASSWORD_LENGTH = 30
    private const val MIN_PASSWORD_LENGTH = 6

    fun validateAuthInputs(
        email: String,
        password: String,
        confirmPassword: String,
        isLoginMode: Boolean
    ): LoginValidationResult {
        val trimmedEmail = email.trim()
        val trimmedPassword = password.trim()
        val trimmedConfirm = confirmPassword.trim()

        if (trimmedEmail.isEmpty()) {
            return LoginValidationResult(emailError = "Vui lòng nhập địa chỉ email")
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            return LoginValidationResult(emailError = "Email không đúng định dạng")
        }
        if (trimmedPassword.isEmpty()) {
            return LoginValidationResult(passwordError = "Vui lòng nhập mật khẩu")
        }
        if (trimmedPassword.length < MIN_PASSWORD_LENGTH) {
            return LoginValidationResult(passwordError = "Mật khẩu phải chứa ít nhất 6 ký tự")
        }
        if (!isLoginMode) {
            if (trimmedConfirm.isEmpty()) {
                return LoginValidationResult(confirmPasswordError = "Vui lòng xác nhận mật khẩu")
            }
            if (trimmedPassword != trimmedConfirm) {
                return LoginValidationResult(confirmPasswordError = "Mật khẩu xác nhận không khớp")
            }
        }
        return LoginValidationResult()
    }

    fun validateForgotPasswordEmail(email: String): String? {
        val trimmed = email.trim()
        return if (trimmed.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(trimmed).matches()) {
            "Vui lòng nhập Email hợp lệ để nhận link đặt lại mật khẩu"
        } else {
            null
        }
    }

    /**
     * Phân loại thông báo lỗi từ server vào đúng trường nhập liệu (hoặc trả về null nếu cần hiển thị Toast).
     */
    fun mapBackendError(errorMessage: String?): LoginValidationResult? {
        if (errorMessage.isNullOrBlank()) return null
        val lower = errorMessage.lowercase()
        return when {
            lower.contains("email") || lower.contains("user") ->
                LoginValidationResult(emailError = errorMessage)

            lower.contains("confirm password") || lower.contains("mật khẩu xác nhận") ->
                LoginValidationResult(confirmPasswordError = errorMessage)

            lower.contains("password") || lower.contains("mật khẩu") ->
                LoginValidationResult(passwordError = errorMessage)

            else -> null
        }
    }
}
