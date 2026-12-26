package com.example.studentfood.feature.admin.approval.suggestion

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.domain.model.place.PlaceSuggestion
import com.example.studentfood.domain.repository.place.PlaceSuggestionRepository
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

data class AdminSuggestionsUiState(
    val items: List<PlaceSuggestion> = emptyList(),
    val selectedStatus: String = "PENDING", // PENDING, REQUEST_MORE_INFO, APPROVED, REJECTED, ALL
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val processingKey: String? = null,
    val toastMessage: String? = null,
    val errorMessage: String? = null
)

@HiltViewModel
class AdminSuggestionsViewModel @Inject constructor(
    private val placeSuggestionRepository: PlaceSuggestionRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminSuggestionsUiState())
    val uiState: StateFlow<AdminSuggestionsUiState> = _uiState.asStateFlow()

    init {
        loadSuggestions()
    }

    fun selectStatus(status: String) {
        if (_uiState.value.selectedStatus == status) return
        _uiState.update { it.copy(selectedStatus = status) }
        loadSuggestions(isRefresh = false)
    }

    fun loadSuggestions(isRefresh: Boolean = false) {
        val statusFilter = _uiState.value.selectedStatus
        val domainStatus = when (statusFilter) {
            "ALL" -> null
            else -> runCatching { PlaceSuggestion.SuggestionStatus.valueOf(statusFilter) }
                .getOrDefault(PlaceSuggestion.SuggestionStatus.PENDING)
        }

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
                    placeSuggestionRepository.getByStatus(domainStatus).await()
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
                Log.e(TAG, "Không thể tải đề xuất quán ăn", e)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = "Không thể tải danh sách đề xuất: ${e.message}"
                    )
                }
            }
        }
    }

    fun approveSuggestion(suggestion: PlaceSuggestion, onSuccess: () -> Unit = {}) {
        reviewSuggestion(
            suggestion = suggestion,
            status = PlaceSuggestion.SuggestionStatus.APPROVED,
            note = "Đã duyệt",
            successMsg = "Đã phê duyệt đề xuất quán ăn",
            onSuccess = onSuccess
        )
    }

    fun rejectSuggestion(suggestion: PlaceSuggestion, reason: String, onSuccess: () -> Unit = {}) {
        reviewSuggestion(
            suggestion = suggestion,
            status = PlaceSuggestion.SuggestionStatus.REJECTED,
            note = reason,
            successMsg = "Đã từ chối đề xuất quán ăn",
            onSuccess = onSuccess
        )
    }

    fun requestMoreInfo(suggestion: PlaceSuggestion, message: String, onSuccess: () -> Unit = {}) {
        reviewSuggestion(
            suggestion = suggestion,
            status = PlaceSuggestion.SuggestionStatus.REQUEST_MORE_INFO,
            note = message,
            successMsg = "Đã gửi yêu cầu bổ sung thông tin",
            onSuccess = onSuccess
        )
    }

    private fun reviewSuggestion(
        suggestion: PlaceSuggestion,
        status: PlaceSuggestion.SuggestionStatus,
        note: String,
        successMsg: String,
        onSuccess: () -> Unit
    ) {
        val adminId = resolveAdminId() ?: return
        val key = suggestionKey(suggestion)
        _uiState.update { it.copy(processingKey = key) }

        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    placeSuggestionRepository.reviewByPlaceId(
                        suggestion.approvedPlaceId,
                        suggestion.suggestionId,
                        status,
                        adminId,
                        note
                    ).await()
                }
                _uiState.update { it.copy(processingKey = null, toastMessage = successMsg) }
                onSuccess()
                loadSuggestions(isRefresh = true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        processingKey = null,
                        toastMessage = "Thao tác thất bại: ${e.message}"
                    )
                }
            }
        }
    }

    fun consumeToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    fun suggestionKey(s: PlaceSuggestion): String =
        s.approvedPlaceId?.takeIf { it.isNotBlank() } ?: "sug_${s.suggestionId}"

    private fun resolveAdminId(): String? {
        val id = userRepository.getCurrentUser()?.userId
        if (id.isNullOrBlank()) {
            _uiState.update { it.copy(toastMessage = "Không tìm thấy thông tin quản trị viên") }
            return null
        }
        return id
    }

    companion object {
        private const val TAG = "AdminSuggestionsVM"
    }
}
