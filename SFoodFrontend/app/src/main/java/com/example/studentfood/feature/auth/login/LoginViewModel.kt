package com.example.studentfood.feature.auth.login

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.domain.model.user.User
import com.example.studentfood.domain.repository.user.UserRepository
import com.example.studentfood.domain.usecase.auth.AuthUseCases
import com.example.studentfood.domain.usecase.user.GetCurrentUserUseCase
import com.example.studentfood.domain.usecase.user.UpdateProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * ViewModel Kotlin chuẩn Compose cho màn hình Đăng nhập & Đăng ký,
 * dùng StateFlow cho [LoginUiState] và Channel cho [LoginEvent].
 */
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authUseCases: AuthUseCases,
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val updateProfileUseCase: UpdateProfileUseCase,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _events = Channel<LoginEvent>(Channel.BUFFERED)
    val events: Flow<LoginEvent> = _events.receiveAsFlow()

    private var hasInitializedMode = false
    private var hasCheckedSession = false

    fun initialize(initialRegisterMode: Boolean) {
        if (!hasInitializedMode) {
            hasInitializedMode = true
            _uiState.update { it.copy(isLoginMode = !initialRegisterMode) }
        }
        if (!hasCheckedSession) {
            hasCheckedSession = true
            checkLoginStatus()
        }
    }

    fun onModeChange(isLoginMode: Boolean) {
        _uiState.update {
            if (it.isLoginMode == isLoginMode) it
            else it.copy(
                isLoginMode = isLoginMode,
                emailError = null,
                passwordError = null,
                confirmPasswordError = null
            )
        }
    }

    fun onEmailChange(value: String) {
        if (value.length > LoginValidator.MAX_EMAIL_LENGTH) return
        _uiState.update {
            it.copy(
                email = value,
                emailError = null,
                passwordError = null,
                confirmPasswordError = null
            )
        }
    }

    fun onPasswordChange(value: String) {
        if (value.length > LoginValidator.MAX_PASSWORD_LENGTH) return
        _uiState.update {
            it.copy(
                password = value,
                emailError = null,
                passwordError = null,
                confirmPasswordError = null
            )
        }
    }

    fun onConfirmPasswordChange(value: String) {
        if (value.length > LoginValidator.MAX_PASSWORD_LENGTH) return
        _uiState.update {
            it.copy(
                confirmPassword = value,
                confirmPasswordError = null
            )
        }
    }

    fun submitAuth() {
        val state = _uiState.value
        val validation = LoginValidator.validateAuthInputs(
            email = state.email,
            password = state.password,
            confirmPassword = state.confirmPassword,
            isLoginMode = state.isLoginMode
        )

        if (!validation.isValid) {
            _uiState.update {
                it.copy(
                    emailError = validation.emailError,
                    passwordError = validation.passwordError,
                    confirmPasswordError = validation.confirmPasswordError
                )
            }
            return
        }

        val email = state.email.trim()
        val password = state.password.trim()
        if (state.isLoginMode) {
            loginWithEmailPassword(email, password)
        } else {
            registerWithEmailPassword(email, password)
        }
    }

    fun submitForgotPassword() {
        val email = _uiState.value.email
        val error = LoginValidator.validateForgotPasswordEmail(email)
        if (error != null) {
            _uiState.update {
                it.copy(
                    emailError = error,
                    passwordError = null,
                    confirmPasswordError = null
                )
            }
            return
        }
        sendPasswordResetEmail(email.trim())
    }

    fun checkLoginStatus() {
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            try {
                val user = withContext(Dispatchers.IO) {
                    getCurrentUserUseCase.execute(GetCurrentUserUseCase.Params.cache()).await()
                }
                _uiState.update { it.copy(isLoading = false) }
                sendEvent(LoginEvent.AuthSuccess(user = user, fromRegister = false))
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    private fun loginWithEmailPassword(email: String, password: String) {
        _uiState.update {
            it.copy(
                isLoading = true,
                emailError = null,
                passwordError = null,
                confirmPasswordError = null
            )
        }
        viewModelScope.launch {
            try {
                val user = withContext(Dispatchers.IO) {
                    authUseCases.loginWithEmailPassword(email, password).await()
                }
                _uiState.update { it.copy(isLoading = false) }
                sendEvent(LoginEvent.AuthSuccess(user = user, fromRegister = false))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFormAuthError(e.message)
            }
        }
    }

    private fun registerWithEmailPassword(email: String, password: String) {
        _uiState.update {
            it.copy(
                isLoading = true,
                emailError = null,
                passwordError = null,
                confirmPasswordError = null
            )
        }
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    authUseCases.sendRegisterOtp(email).await()
                }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        emailError = null,
                        passwordError = null,
                        confirmPasswordError = null
                    )
                }
                sendEvent(
                    LoginEvent.ShowToast(
                        "Mã OTP 6 chữ số đã được gửi tới email của bạn."
                    )
                )
                sendEvent(LoginEvent.RequireEmailOtp(email = email, password = password))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFormAuthError(e.message)
            }
        }
    }

    fun signInWithGoogle(idToken: String) {
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            try {
                val user = withContext(Dispatchers.IO) {
                    authUseCases.signInWithGoogle(idToken).await()
                }
                _uiState.update { it.copy(isLoading = false) }
                sendEvent(LoginEvent.AuthSuccess(user = user, fromRegister = false))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val msg = e.message ?: "Lỗi không xác định"
                Log.e(TAG, "Firebase rejected Google credential: $msg")
                _uiState.update { it.copy(isLoading = false) }
                sendEvent(LoginEvent.ShowToast("Không đăng nhập được bằng Google: $msg"))
            }
        }
    }

    private fun sendPasswordResetEmail(email: String) {
        _uiState.update {
            it.copy(
                isLoading = true,
                emailError = null,
                passwordError = null,
                confirmPasswordError = null
            )
        }
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    authUseCases.sendPasswordResetEmail(email).await()
                }
                _uiState.update { it.copy(isLoading = false) }
                sendEvent(
                    LoginEvent.ShowToast(
                        "Link đặt lại mật khẩu đã được gửi đến email của bạn."
                    )
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFormAuthError(e.message)
            }
        }
    }

    fun completeUserProfile(user: User) {
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    userRepository.updateRole(user.userId, user.role).await()
                    if ((user.role == User.Role.STUDENT && user.studentProfile != null) ||
                        (user.role == User.Role.OWNER && user.ownerProfile != null)
                    ) {
                        userRepository.insert(user).await()
                    }
                    updateProfileUseCase.execute(user).await()
                }
                _uiState.update { it.copy(isLoading = false) }
                if (result.isSuccess()) {
                    sendEvent(
                        LoginEvent.AuthSuccess(
                            user = result.getUser(),
                            fromRegister = false
                        )
                    )
                } else {
                    handleFormAuthError(result.getMessage())
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFormAuthError("Lỗi đồng bộ dữ liệu: ${e.message}")
            }
        }
    }

    fun logout() {
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    authUseCases.logout().await()
                }
                _uiState.update { it.copy(isLoading = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFormAuthError(e.message)
            }
        }
    }

    private fun handleFormAuthError(errorMessage: String?) {
        val mapped = LoginValidator.mapBackendError(errorMessage)
        _uiState.update {
            it.copy(
                isLoading = false,
                emailError = mapped?.emailError,
                passwordError = mapped?.passwordError,
                confirmPasswordError = mapped?.confirmPasswordError
            )
        }
        if (mapped == null && !errorMessage.isNullOrBlank()) {
            sendEvent(LoginEvent.ShowToast(errorMessage))
        }
    }

    private fun sendEvent(event: LoginEvent) {
        viewModelScope.launch {
            _events.send(event)
        }
    }

    companion object {
        private const val TAG = "LoginViewModel"
    }
}
