package com.example.studentfood.feature.admin.approval.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.data.remote.api.PlaceEditSuggestionApiService
import com.example.studentfood.domain.repository.user.UserRepository
import com.example.studentfood.feature.admin.common.AdminFormatters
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

data class AdminEditItem(
    val editSuggestionId: Long,
    val placeId: String,
    val placeName: String?,
    val suggestedBy: String?,
    val suggesterName: String?,
    val newPlaceName: String?,
    val newAddress: String?,
    val newLatitude: Double?,
    val newLongitude: Double?,
    val newPhone: String?,
    val newWebsite: String?,
    val newOpeningHours: String?,
    val newPriceRange: String?,
    val newCuisine: String?,
    val newDescription: String?,
    val newPlaceType: String?,
    val editReason: String?,
    val status: String,
    val reviewNote: String?,
    val createdAt: Long
)

data class AdminEditsUiState(
    val items: List<AdminEditItem> = emptyList(),
    val selectedStatus: String = "PENDING",
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val processingId: Long? = null,
    val toastMessage: String? = null,
    val errorMessage: String? = null
)

@HiltViewModel
class AdminEditsViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val placeEditSuggestionApiService: PlaceEditSuggestionApiService
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminEditsUiState())
    val uiState: StateFlow<AdminEditsUiState> = _uiState.asStateFlow()

    init {
        loadEdits()
    }

    fun selectStatus(status: String) {
        if (_uiState.value.selectedStatus == status) return
        _uiState.update { it.copy(selectedStatus = status) }
        loadEdits(isRefresh = false)
    }

    fun loadEdits(isRefresh: Boolean = false) {
        val statusParam = _uiState.value.selectedStatus.takeUnless { it == "ALL" }
        _uiState.update {
            it.copy(
                isLoading = !isRefresh && it.items.isEmpty(),
                isRefreshing = isRefresh,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            try {
                val items = withContext(Dispatchers.IO) {
                    val res = placeEditSuggestionApiService.getAdminEditSuggestions(statusParam, 0, 50).await()
                    val list = mutableListOf<AdminEditItem>()
                    val rows = if (res != null && res.isSuccess && res.data != null) res.data.content else null
                    rows?.forEach { row ->
                        mapToItem(row)?.let(list::add)
                    }
                    list.toList()
                }
                _uiState.update {
                    it.copy(
                        items = items,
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
                        errorMessage = "Không thể tải danh sách chỉnh sửa: ${e.message}"
                    )
                }
            }
        }
    }

    fun approveEdit(edit: AdminEditItem, onSuccess: () -> Unit = {}) {
        reviewEditOnBackend(edit, "APPROVED", "Đã duyệt", "Đã phê duyệt và áp dụng chỉnh sửa", true, onSuccess)
    }

    fun rejectEdit(edit: AdminEditItem, reason: String, onSuccess: () -> Unit = {}) {
        reviewEditOnBackend(edit, "REJECTED", reason, "Đã từ chối yêu cầu chỉnh sửa", false, onSuccess)
    }

    fun requestMoreInfo(edit: AdminEditItem, message: String, onSuccess: () -> Unit = {}) {
        reviewEditOnBackend(edit, "REQUEST_MORE_INFO", message, "Đã gửi yêu cầu bổ sung thông tin", false, onSuccess)
    }

    private fun reviewEditOnBackend(
        edit: AdminEditItem,
        status: String,
        reviewNote: String,
        successMessage: String,
        markApplied: Boolean,
        onSuccess: () -> Unit
    ) {
        val adminId = userRepository.getCurrentUser()?.userId
        if (adminId.isNullOrBlank()) {
            _uiState.update { it.copy(toastMessage = "Không tìm thấy thông tin quản trị viên") }
            return
        }

        _uiState.update { it.copy(processingId = edit.editSuggestionId) }
        val body = hashMapOf<String, String>(
            "status" to status,
            "reviewNote" to reviewNote
        )

        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    val res = placeEditSuggestionApiService.reviewEditSuggestion(edit.editSuggestionId, body).await()
                    if (res == null || !res.isSuccess) {
                        throw RuntimeException(res?.message ?: "Cập nhật trạng thái thất bại")
                    }
                }
                _uiState.update { it.copy(processingId = null, toastMessage = successMessage) }
                onSuccess()
                loadEdits(isRefresh = true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        processingId = null,
                        toastMessage = "Thao tác thất bại: ${e.message}"
                    )
                }
            }
        }
    }

    fun consumeToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    private fun mapToItem(m: Map<String?, Any?>?): AdminEditItem? {
        if (m == null) return null
        val id = (m["editSuggestionId"] as? Number)?.toLong() ?: return null
        return AdminEditItem(
            editSuggestionId = id,
            placeId = str(m["placeId"]).orEmpty(),
            placeName = str(m["placeName"]),
            suggestedBy = str(m["suggestedBy"]),
            suggesterName = str(m["suggesterName"]),
            newPlaceName = str(m["newPlaceName"]),
            newAddress = str(m["newAddress"]),
            newLatitude = dbl(m["newLatitude"]),
            newLongitude = dbl(m["newLongitude"]),
            newPhone = str(m["newPhone"]),
            newWebsite = str(m["newWebsite"]),
            newOpeningHours = str(m["newOpeningHours"]),
            newPriceRange = str(m["newPriceRange"]),
            newCuisine = str(m["newCuisine"]),
            newDescription = str(m["newDescription"]),
            newPlaceType = str(m["newPlaceType"]),
            editReason = str(m["editReason"]),
            status = str(m["status"]) ?: "PENDING",
            reviewNote = str(m["reviewNote"]),
            createdAt = AdminFormatters.parseTimestamp(m["createdAt"])
        )
    }

    private fun str(v: Any?): String? = v?.toString()?.takeIf { it.isNotBlank() && it != "null" }
    private fun dbl(v: Any?): Double? = when (v) {
        is Number -> v.toDouble()
        null -> null
        else -> v.toString().toDoubleOrNull()
    }
}
