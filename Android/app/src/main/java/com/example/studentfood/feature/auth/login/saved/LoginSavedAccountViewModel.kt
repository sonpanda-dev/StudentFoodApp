package com.example.studentfood.feature.auth.login.saved

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.domain.model.auth.SavedAccountData
import com.example.studentfood.domain.model.user.User
import com.example.studentfood.domain.repository.auth.AuthRepository
import com.example.studentfood.domain.repository.common.AppStateRepository
import com.example.studentfood.domain.repository.user.UserRepository
import com.example.studentfood.domain.usecase.auth.AuthUseCases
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
 * UI State của màn hình Đăng nhập nhanh tài khoản đã lưu.
 */
data class LoginSavedUiState(
    val savedAccount: SavedAccountData? = null,
    val hasLoaded: Boolean = false,
    val password: String = "",
    val passwordError: String? = null,
    val isLoading: Boolean = false
)

/**
 * Sự kiện một lần phát từ [LoginSavedAccountViewModel].
 */
sealed interface LoginSavedEvent {
    data class LoginSuccess(val role: User.Role?) : LoginSavedEvent
    data object NoSavedAccount : LoginSavedEvent
    data class ShowToast(val message: String) : LoginSavedEvent
}

/**
 * ViewModel Kotlin chuẩn Compose cho màn hình đăng nhập nhanh tài khoản đã lưu.
 */
@HiltViewModel
class LoginSavedAccountViewModel @Inject constructor(
    private val authUseCases: AuthUseCases,
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val appStateRepository: AppStateRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginSavedUiState())
    val uiState: StateFlow<LoginSavedUiState> = _uiState.asStateFlow()

    private val _events = Channel<LoginSavedEvent>(Channel.BUFFERED)
    val events: Flow<LoginSavedEvent> = _events.receiveAsFlow()

    fun loadSavedAccount() {
        val data = authUseCases.getSavedAccount()
        _uiState.update { it.copy(savedAccount = data, hasLoaded = true) }
        if (data == null) {
            sendEvent(LoginSavedEvent.NoSavedAccount)
        }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null) }
    }

    fun setLoading(loading: Boolean) {
        _uiState.update { it.copy(isLoading = loading) }
    }

    fun loginWithPassword(emptyPasswordError: String) {
        val state = _uiState.value
        val saved = state.savedAccount
        if (saved == null || saved.email.isNullOrBlank()) {
            sendEvent(LoginSavedEvent.ShowToast("Không tìm thấy thông tin tài khoản đã lưu"))
            return
        }

        val trimmed = state.password.trim()
        if (trimmed.isEmpty()) {
            _uiState.update { it.copy(passwordError = emptyPasswordError) }
            return
        }

        _uiState.update { it.copy(isLoading = true, passwordError = null) }

        viewModelScope.launch {
            try {
                val user = withContext(Dispatchers.IO) {
                    authUseCases.loginWithEmailPassword(saved.email, trimmed).await()
                }
                _uiState.update { it.copy(isLoading = false) }
                userRepository.saveUserSession(user)
                sendEvent(LoginSavedEvent.ShowToast("Đăng nhập thành công!"))
                sendEvent(LoginSavedEvent.LoginSuccess(user.role))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val msg = e.message ?: "Đăng nhập thất bại"
                _uiState.update { it.copy(isLoading = false, passwordError = msg) }
                sendEvent(LoginSavedEvent.ShowToast(msg))
            }
        }
    }

    fun loginWithGoogle(idToken: String) {
        _uiState.update { it.copy(isLoading = true, passwordError = null) }

        viewModelScope.launch {
            try {
                val user = withContext(Dispatchers.IO) {
                    authUseCases.signInWithGoogle(idToken).await()
                }
                _uiState.update { it.copy(isLoading = false) }
                userRepository.saveUserSession(user)
                sendEvent(LoginSavedEvent.ShowToast("Đăng nhập thành công!"))
                sendEvent(LoginSavedEvent.LoginSuccess(user.role))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val msg = "Lỗi đăng nhập Google: ${e.message}"
                _uiState.update { it.copy(isLoading = false) }
                sendEvent(LoginSavedEvent.ShowToast(msg))
            }
        }
    }

    fun loginWithBiometric() {
        val saved = _uiState.value.savedAccount
        if (saved == null) {
            sendEvent(LoginSavedEvent.ShowToast("Không tìm thấy tài khoản đã lưu"))
            return
        }

        val refreshToken = appStateRepository.getRefreshToken()
        if (refreshToken.isNullOrBlank()) {
            val prompt = if (saved.isGoogleAccount()) {
                "Phiên đăng nhập đã hết hạn. Vui lòng bấm \"Tiếp tục với Google\" để xác thực lại."
            } else {
                "Phiên đăng nhập đã hết hạn. Vui lòng nhập mật khẩu để đăng nhập lại."
            }
            _uiState.update {
                it.copy(
                    isLoading = false,
                    passwordError = if (!saved.isGoogleAccount()) prompt else null
                )
            }
            sendEvent(LoginSavedEvent.ShowToast(prompt))
            return
        }

        _uiState.update { it.copy(isLoading = true, passwordError = null) }

        viewModelScope.launch {
            try {
                val user = withContext(Dispatchers.IO) {
                    authRepository.refreshSession().await()
                }
                _uiState.update { it.copy(isLoading = false) }
                userRepository.saveUserSession(user)
                sendEvent(LoginSavedEvent.ShowToast("Đăng nhập thành công!"))
                sendEvent(LoginSavedEvent.LoginSuccess(user.role))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Biometric refreshSession failed", e)
                val fallbackPrompt = if (saved.isGoogleAccount()) {
                    "Không thể khôi phục phiên (${e.message}). Vui lòng bấm \"Tiếp tục với Google\"."
                } else {
                    "Phiên đã hết hạn (${e.message}). Vui lòng nhập mật khẩu."
                }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        passwordError = if (!saved.isGoogleAccount()) fallbackPrompt else null
                    )
                }
                sendEvent(LoginSavedEvent.ShowToast(fallbackPrompt))
            }
        }
    }

    fun sendPasswordResetEmail() {
        val saved = _uiState.value.savedAccount
        if (saved == null || saved.email.isNullOrBlank()) {
            sendEvent(LoginSavedEvent.ShowToast("Không tìm thấy email của tài khoản đã lưu"))
            return
        }

        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    authUseCases.sendPasswordResetEmail(saved.email).await()
                }
                _uiState.update { it.copy(isLoading = false) }
                sendEvent(
                    LoginSavedEvent.ShowToast(
                        "Đã gửi link đặt lại mật khẩu đến: ${saved.email}"
                    )
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false) }
                sendEvent(LoginSavedEvent.ShowToast("Lỗi gửi link: ${e.message}"))
            }
        }
    }

    fun clearSavedAccount() {
        userRepository.clearSavedAccount()
    }

    private fun sendEvent(event: LoginSavedEvent) {
        viewModelScope.launch {
            _events.send(event)
        }
    }

    companion object {
        private const val TAG = "LoginSavedAccountVM"
    }
}
