package com.example.studentfood.feature.admin.approval.promotion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.data.remote.datasource.AdminRemoteDataSource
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
import java.util.Locale
import javax.inject.Inject

data class AdminPromotionItem(
    val promoId: String,
    val placeId: String?,
    val placeName: String,
    val title: String,
    val description: String?,
    val dealTag: String?,
    val conditionText: String?,
    val promoCode: String?,
    val discountType: String,
    val discountValue: Double,
    val createdById: String?,
    val createdByName: String,
    val createdByRole: String,
    val approvalStatus: String, // PENDING, APPROVED, REJECTED
    val rejectionReason: String?,
    val isActive: Boolean,
    val confirmCount: Int,
    val reportExpiredCount: Int,
    val saveCount: Int,
    val createdAt: Long
)

data class AdminPromotionsUiState(
    val items: List<AdminPromotionItem> = emptyList(),
    val selectedStatus: String = "PENDING",
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val processingId: String? = null,
    val errorMessage: String? = null,
    val toastMessage: String? = null
)

@HiltViewModel
class AdminPromotionsViewModel @Inject constructor(
    private val adminRemoteDataSource: AdminRemoteDataSource
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminPromotionsUiState())
    val uiState: StateFlow<AdminPromotionsUiState> = _uiState.asStateFlow()

    init {
        loadPromotions(isRefresh = false)
    }

    fun selectStatus(status: String) {
        if (_uiState.value.selectedStatus == status) return
        _uiState.update { it.copy(selectedStatus = status) }
        loadPromotions(isRefresh = false)
    }

    fun loadPromotions(isRefresh: Boolean = false) {
        val status = _uiState.value.selectedStatus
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
                    val page = adminRemoteDataSource.getAdminPromotions(status, null, 0, 50).await()
                    page.content.orEmpty().mapNotNull { mapItem(it) }
                }
                _uiState.update {
                    it.copy(items = list, isLoading = false, isRefreshing = false, errorMessage = null)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = "Không thể tải danh sách ưu đãi: ${e.message}"
                    )
                }
            }
        }
    }

    fun approve(item: AdminPromotionItem, onSuccess: () -> Unit = {}) {
        _uiState.update { it.copy(processingId = item.promoId) }
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    adminRemoteDataSource.approvePromotion(item.promoId).await()
                }
                _uiState.update { it.copy(processingId = null, toastMessage = "Đã duyệt ưu đãi \"${item.title}\"") }
                onSuccess()
                loadPromotions(isRefresh = true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(processingId = null, toastMessage = "Duyệt thất bại: ${e.message}") }
            }
        }
    }

    fun reject(item: AdminPromotionItem, reason: String, onSuccess: () -> Unit = {}) {
        _uiState.update { it.copy(processingId = item.promoId) }
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    adminRemoteDataSource.rejectPromotion(item.promoId, reason).await()
                }
                _uiState.update { it.copy(processingId = null, toastMessage = "Đã từ chối ưu đãi") }
                onSuccess()
                loadPromotions(isRefresh = true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(processingId = null, toastMessage = "Từ chối thất bại: ${e.message}") }
            }
        }
    }

    fun toggleActive(item: AdminPromotionItem, active: Boolean, onSuccess: () -> Unit = {}) {
        _uiState.update { it.copy(processingId = item.promoId) }
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    adminRemoteDataSource.updatePromotionActive(item.promoId, active).await()
                }
                _uiState.update {
                    it.copy(
                        processingId = null,
                        toastMessage = if (active) "Đã bật lại ưu đãi" else "Đã tạm ẩn ưu đãi"
                    )
                }
                onSuccess()
                loadPromotions(isRefresh = true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(processingId = null, toastMessage = "Cập nhật thất bại: ${e.message}") }
            }
        }
    }

    fun delete(item: AdminPromotionItem, onSuccess: () -> Unit = {}) {
        _uiState.update { it.copy(processingId = item.promoId) }
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    adminRemoteDataSource.deleteAdminPromotion(item.promoId).await()
                }
                _uiState.update { it.copy(processingId = null, toastMessage = "Đã xóa ưu đãi") }
                onSuccess()
                loadPromotions(isRefresh = true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(processingId = null, toastMessage = "Xóa thất bại: ${e.message}") }
            }
        }
    }

    fun consumeToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    private fun mapItem(m: Map<String, Any?>?): AdminPromotionItem? {
        if (m == null) return null
        val id = str(m["promoId"]) ?: return null
        return AdminPromotionItem(
            promoId = id,
            placeId = str(m["placeId"]),
            placeName = str(m["placeName"]) ?: "Quán ăn",
            title = str(m["title"]) ?: "Ưu đãi",
            description = str(m["description"]),
            dealTag = str(m["dealTag"]),
            conditionText = str(m["conditionText"]),
            promoCode = str(m["promoCode"]),
            discountType = str(m["discountType"])?.uppercase(Locale.ROOT) ?: "INFO",
            discountValue = (m["discountValue"] as? Number)?.toDouble() ?: 0.0,
            createdById = str(m["createdById"]),
            createdByName = str(m["createdByName"]) ?: "Chủ quán",
            createdByRole = str(m["createdByRole"])?.uppercase(Locale.ROOT) ?: "OWNER",
            approvalStatus = str(m["approvalStatus"])?.uppercase(Locale.ROOT) ?: "APPROVED",
            rejectionReason = str(m["rejectionReason"]),
            isActive = (m["isActive"] as? Boolean) ?: true,
            confirmCount = (m["confirmCount"] as? Number)?.toInt() ?: 0,
            reportExpiredCount = (m["reportExpiredCount"] as? Number)?.toInt() ?: 0,
            saveCount = (m["saveCount"] as? Number)?.toInt() ?: 0,
            createdAt = AdminFormatters.parseTimestamp(m["createdAt"])
        )
    }

    private fun str(v: Any?): String? = v?.toString()?.takeIf { it.isNotBlank() && !it.equals("null", ignoreCase = true) }
}
