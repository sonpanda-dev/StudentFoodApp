package com.example.studentfood.feature.auth.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.domain.repository.common.AppStateRepository
import com.example.studentfood.domain.repository.user.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel xử lý kiểm tra trạng thái mở ứng dụng và Auto-login.
 */
@HiltViewModel
class SplashViewModel @Inject constructor(
    private val appStateRepository: AppStateRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SplashUiState())
    val uiState: StateFlow<SplashUiState> = _uiState.asStateFlow()

    private val _events = Channel<SplashEvent>(Channel.BUFFERED)
    val events: Flow<SplashEvent> = _events.receiveAsFlow()

    private var hasChecked = false

    fun startSplashCheck() {
        if (hasChecked) return
        hasChecked = true

        viewModelScope.launch {
            delay(SPLASH_DELAY_MS)
            val event = resolveNextDestination()
            _uiState.value = SplashUiState(isChecking = false)
            _events.send(event)
        }
    }

    private fun resolveNextDestination(): SplashEvent {
        // 1. Lần đầu mở App
        if (userRepository.isFirstTimeLaunch()) {
            return SplashEvent.NavigateToOnboarding
        }

        // 2. Phiên đăng nhập hợp lệ
        val token = appStateRepository.getAuthToken()
        val hasToken = !token.isNullOrEmpty()
        val isLoggedIn = appStateRepository.isLoggedIn()
        val currentUser = userRepository.getCurrentUser()

        if (isLoggedIn && hasToken && currentUser != null) {
            return SplashEvent.NavigateToMain(currentUser.role)
        }

        // 3. Có tài khoản đã lưu trên thiết bị
        val savedAccount = userRepository.getSavedAccount()
        if (savedAccount != null) {
            return SplashEvent.NavigateToSavedLogin
        }

        // 4. Chưa đăng nhập
        return SplashEvent.NavigateToLogin
    }

    companion object {
        private const val SPLASH_DELAY_MS = 1900L
    }
}
