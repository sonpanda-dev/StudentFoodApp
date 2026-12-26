package com.example.studentfood.feature.admin.approval.contribution

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.domain.model.common.Notification
import com.example.studentfood.domain.model.place.PlaceContribution
import com.example.studentfood.domain.repository.common.NotificationRepository
import com.example.studentfood.domain.repository.place.PlaceContributionRepository
import com.example.studentfood.domain.repository.user.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class AdminContributionsUiState(
    val items: List<PlaceContribution> = emptyList(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val processingId: String? = null,
    val toastMessage: String? = null,
    val errorMessage: String? = null
)

@HiltViewModel
class AdminPlaceContributionsViewModel @Inject constructor(
    private val contributionRepository: PlaceContributionRepository,
    private val userRepository: UserRepository,
    private val notificationRepository: NotificationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminContributionsUiState())
    val uiState: StateFlow<AdminContributionsUiState> = _uiState.asStateFlow()

    init {
        loadContributions()
    }

    fun loadContributions(isRefresh: Boolean = false) {
        _uiState.update {
            it.copy(
                isLoading = !isRefresh && it.items.isEmpty(),
                isRefreshing = isRefresh,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            try {
                val list = withContext(Dispatchers.IO) {
                    contributionRepository.getPendingContributions().await()
                }
                _uiState.update {
                    it.copy(
                        items = list.filterNotNull(),
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = "Không thể tải danh sách ảnh đóng góp: ${e.message}"
                    )
                }
            }
        }
    }

    fun approveContribution(contribution: PlaceContribution, onSuccess: () -> Unit = {}) {
        val adminId = resolveAdminId() ?: return
        val id = contribution.contributionId ?: return
        _uiState.update { it.copy(processingId = id) }

        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    contributionRepository.updateStatus(id, PlaceContribution.Status.APPROVED, adminId, null).await()
                }
                _uiState.update {
                    it.copy(
                        processingId = null,
                        toastMessage = "Đã phê duyệt ảnh đóng góp"
                    )
                }
                sendNotificationToContributor(contribution, approved = true, reason = null)
                onSuccess()
                loadContributions(isRefresh = true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        processingId = null,
                        toastMessage = "Phê duyệt thất bại: ${e.message}"
                    )
                }
            }
        }
    }

    fun rejectContribution(contribution: PlaceContribution, reason: String, onSuccess: () -> Unit = {}) {
        val adminId = resolveAdminId() ?: return
        val id = contribution.contributionId ?: return
        _uiState.update { it.copy(processingId = id) }

        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    contributionRepository.updateStatus(id, PlaceContribution.Status.REJECTED, adminId, reason).await()
                }
                _uiState.update {
                    it.copy(
                        processingId = null,
                        toastMessage = "Đã từ chối ảnh đóng góp"
                    )
                }
                sendNotificationToContributor(contribution, approved = false, reason = reason)
                onSuccess()
                loadContributions(isRefresh = true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        processingId = null,
                        toastMessage = "Từ chối thất bại: ${e.message}"
                    )
                }
            }
        }
    }

    fun consumeToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    private fun sendNotificationToContributor(
        contribution: PlaceContribution,
        approved: Boolean,
        reason: String?
    ) {
        val targetUserId = contribution.userId?.trim()
        if (targetUserId.isNullOrEmpty()) return

        val placeDisplayName = contribution.placeName?.takeIf { it.isNotBlank() } ?: "địa điểm"
        val notif = Notification().apply {
            setUserId(targetUserId)
            setType(Notification.NotificationType.PLACE)
            setRefId(contribution.placeId)
            setRefType("PLACE")
            setActionType("VIEW_PLACE")
            if (approved) {
                setTitle("Ảnh đóng góp đã được duyệt!")
                setContent("Ảnh bạn đóng góp cho \"$placeDisplayName\" đã được duyệt và hiển thị công khai.")
            } else {
                setTitle("Ảnh đóng góp chưa được duyệt")
                setContent("Ảnh bạn đóng góp cho \"$placeDisplayName\" bị từ chối: ${reason.orEmpty()}")
            }
        }

        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    notificationRepository.createNotification(notif).await()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // ignore notification failure
            }
        }
    }

    private fun resolveAdminId(): String? {
        val id = userRepository.getCurrentUser()?.userId
        if (id.isNullOrBlank()) {
            _uiState.update { it.copy(toastMessage = "Không tìm thấy thông tin quản trị viên") }
            return null
        }
        return id
    }
}
