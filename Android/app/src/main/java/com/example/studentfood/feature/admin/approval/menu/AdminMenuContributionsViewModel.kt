package com.example.studentfood.feature.admin.approval.menu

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

data class AdminMenuContributionItem(
    val contributionId: String,
    val placeId: String?,
    val placeName: String,
    val userId: String?,
    val contributorName: String,
    val categoryName: String,
    val dishName: String,
    val price: Double,
    val description: String?,
    val photoUrl: String?,
    val status: String,
    val rejectionReason: String?,
    val createdAt: Long
)

data class AdminMenuContributionsUiState(
    val items: List<AdminMenuContributionItem> = emptyList(),
    val selectedStatus: String = "PENDING",
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val processingId: String? = null,
    val errorMessage: String? = null,
    val toastMessage: String? = null
)

@HiltViewModel
class AdminMenuContributionsViewModel @Inject constructor(
    private val adminRemoteDataSource: AdminRemoteDataSource
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminMenuContributionsUiState())
    val uiState: StateFlow<AdminMenuContributionsUiState> = _uiState.asStateFlow()

    init {
        loadItems(isRefresh = false)
    }

    fun selectStatus(status: String) {
        if (_uiState.value.selectedStatus == status) return
        _uiState.update { it.copy(selectedStatus = status) }
        loadItems(isRefresh = false)
    }

    fun loadItems(isRefresh: Boolean = false) {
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
                    val page = adminRemoteDataSource.getAdminMenuContributions(_uiState.value.selectedStatus, 0, 50).await()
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
                        errorMessage = "Không thể tải đóng góp món: ${e.message}"
                    )
                }
            }
        }
    }

    fun review(item: AdminMenuContributionItem, status: String, reason: String? = null, onSuccess: () -> Unit = {}) {
        _uiState.update { it.copy(processingId = item.contributionId) }
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    adminRemoteDataSource.reviewAdminMenuContribution(item.contributionId, status, reason).await()
                }
                _uiState.update {
                    it.copy(
                        processingId = null,
                        toastMessage = if (status == "APPROVED") "Đã duyệt và thêm món \"${item.dishName}\"" else "Đã từ chối đóng góp món"
                    )
                }
                onSuccess()
                loadItems(isRefresh = true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(processingId = null, toastMessage = "Xử lý thất bại: ${e.message}") }
            }
        }
    }

    fun consumeToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    private fun mapItem(m: Map<String, Any?>?): AdminMenuContributionItem? {
        if (m == null) return null
        val id = str(m["contributionId"]) ?: return null
        return AdminMenuContributionItem(
            contributionId = id,
            placeId = str(m["placeId"]),
            placeName = str(m["placeName"]) ?: "Quán ăn",
            userId = str(m["userId"]),
            contributorName = str(m["contributorName"]) ?: "Sinh viên",
            categoryName = str(m["categoryName"]) ?: "Món chính",
            dishName = str(m["dishName"]) ?: "Món ăn",
            price = (m["price"] as? Number)?.toDouble() ?: 0.0,
            description = str(m["description"]),
            photoUrl = str(m["photoUrl"]),
            status = str(m["status"])?.uppercase(Locale.ROOT) ?: "PENDING",
            rejectionReason = str(m["rejectionReason"]),
            createdAt = AdminFormatters.parseTimestamp(m["createdAt"])
        )
    }

    private fun str(v: Any?): String? = v?.toString()?.takeIf { it.isNotBlank() && !it.equals("null", ignoreCase = true) }
}
