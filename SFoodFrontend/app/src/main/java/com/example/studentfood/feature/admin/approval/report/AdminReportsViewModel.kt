package com.example.studentfood.feature.admin.approval.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.data.remote.datasource.AdminRemoteDataSource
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
import org.json.JSONArray
import javax.inject.Inject

data class AdminReportItem(
    val reportId: Long,
    val targetType: String, // PLACE, USER, POST, REVIEW, COMMENT
    val targetId: String,
    val targetName: String?,
    val reportedByUserId: String?,
    val reporterName: String?,
    val reportType: String,
    val reportTypeCustom: String?,
    val description: String?,
    val evidenceImages: List<String>,
    val status: String, // PENDING, REVIEWING, RESOLVED, REJECTED
    val adminNote: String?,
    val resolutionAction: String?,
    val createdAt: Long
)

data class AdminReportsUiState(
    val items: List<AdminReportItem> = emptyList(),
    val selectedStatus: String = "PENDING",
    val selectedTargetType: String = "ALL",
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val processingId: Long? = null,
    val toastMessage: String? = null,
    val errorMessage: String? = null
)

@HiltViewModel
class AdminReportsViewModel @Inject constructor(
    private val adminRemoteDataSource: AdminRemoteDataSource,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminReportsUiState())
    val uiState: StateFlow<AdminReportsUiState> = _uiState.asStateFlow()

    init {
        loadReports()
    }

    fun selectStatus(status: String) {
        if (_uiState.value.selectedStatus == status) return
        _uiState.update { it.copy(selectedStatus = status) }
        loadReports(isRefresh = false)
    }

    fun selectTargetType(targetType: String) {
        if (_uiState.value.selectedTargetType == targetType) return
        _uiState.update { it.copy(selectedTargetType = targetType) }
        loadReports(isRefresh = false)
    }

    fun loadReports(isRefresh: Boolean = false) {
        val statusParam = _uiState.value.selectedStatus.takeUnless { it == "ALL" }
        val targetParam = _uiState.value.selectedTargetType.takeUnless { it == "ALL" }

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
                    val page = adminRemoteDataSource.getReports(statusParam, targetParam, 0, 50).await()
                    page.content.orEmpty().mapNotNull { mapRemoteReport(it) }
                }
                _uiState.update {
                    it.copy(
                        items = list,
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
                        errorMessage = "Không thể tải danh sách báo cáo: ${e.message}"
                    )
                }
            }
        }
    }

    fun resolveReport(
        report: AdminReportItem,
        adminNote: String,
        resolutionAction: String,
        onSuccess: () -> Unit = {}
    ) {
        submitResolution(
            report = report,
            action = "RESOLVED",
            resolutionAction = resolutionAction.ifBlank { "INFO_IGNORED" },
            adminNote = adminNote,
            successMessage = "Đã xử lý báo cáo vi phạm",
            onSuccess = onSuccess
        )
    }

    fun rejectReport(
        report: AdminReportItem,
        reason: String,
        onSuccess: () -> Unit = {}
    ) {
        submitResolution(
            report = report,
            action = "REJECTED",
            resolutionAction = "INFO_IGNORED",
            adminNote = reason,
            successMessage = "Đã từ chối báo cáo",
            onSuccess = onSuccess
        )
    }

    private fun submitResolution(
        report: AdminReportItem,
        action: String,
        resolutionAction: String,
        adminNote: String,
        successMessage: String,
        onSuccess: () -> Unit
    ) {
        val adminId = userRepository.getCurrentUser()?.userId
        if (adminId.isNullOrBlank()) {
            _uiState.update { it.copy(toastMessage = "Không tìm thấy thông tin quản trị viên") }
            return
        }

        _uiState.update { it.copy(processingId = report.reportId) }

        val body = hashMapOf<String, Any>(
            "action" to action,
            "resolutionAction" to resolutionAction,
            "adminNote" to adminNote
        )

        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    adminRemoteDataSource.resolveReport(report.reportId.toString(), body).await()
                }
                _uiState.update { it.copy(processingId = null, toastMessage = successMessage) }
                onSuccess()
                loadReports(isRefresh = true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        processingId = null,
                        toastMessage = "Xử lý thất bại: ${e.message}"
                    )
                }
            }
        }
    }

    fun consumeToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    private fun mapRemoteReport(m: Map<String, Any?>?): AdminReportItem? {
        if (m == null) return null
        val id = (m["reportId"] as? Number)?.toLong() ?: return null
        val imagesRaw = m["evidenceImages"]
        val images = when (imagesRaw) {
            is List<*> -> imagesRaw.mapNotNull { it?.toString()?.takeIf { s -> s.isNotBlank() && s != "null" } }
            is String -> parseJsonImages(imagesRaw)
            else -> emptyList()
        }
        return AdminReportItem(
            reportId = id,
            targetType = str(m["targetType"]) ?: "PLACE",
            targetId = str(m["targetId"]).orEmpty(),
            targetName = str(m["targetName"]),
            reportedByUserId = str(m["reportedByUserId"]),
            reporterName = str(m["reporterName"]),
            reportType = str(m["reportType"]) ?: "OTHER",
            reportTypeCustom = str(m["reportTypeCustom"]),
            description = str(m["description"]),
            evidenceImages = images,
            status = str(m["status"]) ?: "PENDING",
            adminNote = str(m["adminNote"]),
            resolutionAction = str(m["resolutionAction"]),
            createdAt = AdminFormatters.parseTimestamp(m["createdAt"])
        )
    }

    private fun parseJsonImages(json: String?): List<String> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            List(arr.length()) { arr.optString(it) }.filter { it.isNotBlank() }
        }.getOrDefault(emptyList())
    }

    private fun str(v: Any?): String? = v?.toString()?.takeIf { it.isNotBlank() && it != "null" }
}
