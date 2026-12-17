package com.example.studentfood.feature.home.notification

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.domain.repository.common.NotificationRepository
import com.example.studentfood.domain.repository.user.UserRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.asFlow
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val notificationRepository: NotificationRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotificationUiState())
    val uiState: StateFlow<NotificationUiState> = _uiState.asStateFlow()

    private var notificationsJob: Job? = null
    private var unreadJob: Job? = null
    private var currentUserId: String? = null

    init {
        initForCurrentUser()
    }

    fun initForCurrentUser() {
        val userId = resolveCurrentUserId()
        if (userId.isNullOrBlank()) {
            _uiState.update {
                it.copy(
                    notifications = emptyList(),
                    unreadCount = 0,
                    isLoading = false
                )
            }
            return
        }
        if (userId == currentUserId && notificationsJob?.isActive == true) return

        currentUserId = userId
        notificationsJob?.cancel()
        unreadJob?.cancel()
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        notificationsJob = viewModelScope.launch {
            try {
                notificationRepository.getByUser(userId)
                    .asFlow()
                    .flowOn(Dispatchers.IO)
                    .collect { result ->
                        val list = result.orEmpty().filterNotNull()
                        _uiState.update {
                            it.copy(
                                notifications = list,
                                unreadCount = list.count { n -> !n.isRead() },
                                isLoading = false,
                                errorMessage = null
                            )
                        }
                        observeUnreadCount(userId)
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Không thể tải danh sách thông báo"
                    )
                }
            }
        }
    }

    fun refresh() {
        val uid = currentUserId ?: resolveCurrentUserId()
        if (uid.isNullOrBlank()) return
        if (uid != currentUserId) {
            initForCurrentUser()
        } else {
            observeUnreadCount(uid)
        }
    }

    private fun observeUnreadCount(userId: String) {
        unreadJob?.cancel()
        unreadJob = viewModelScope.launch {
            try {
                notificationRepository.observeUnreadCount(userId)
                    .asFlow()
                    .flowOn(Dispatchers.IO)
                    .collect { count ->
                        _uiState.update { it.copy(unreadCount = count ?: 0) }
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Ignore unread count stream errors
            }
        }
    }

    fun markAsRead(notificationId: String?) {
        if (notificationId.isNullOrBlank()) return
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    notificationRepository.markAsRead(notificationId).await()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.update { it.copy(errorMessage = "Không thể cập nhật trạng thái thông báo") }
            }
        }
    }

    fun deleteNotification(notificationId: String?) {
        if (notificationId.isNullOrBlank()) return
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    notificationRepository.deleteById(notificationId).await()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.update { it.copy(errorMessage = "Không thể xóa thông báo") }
            }
        }
    }

    fun consumeError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun resolveCurrentUserId(): String? {
        userRepository.getCurrentUserId()?.takeIf { it.isNotBlank() }?.let { return it }
        userRepository.getCurrentUser()?.userId?.takeIf { it.isNotBlank() }?.let { return it }
        return FirebaseAuth.getInstance().currentUser?.uid?.takeIf { it.isNotBlank() }
    }
}
