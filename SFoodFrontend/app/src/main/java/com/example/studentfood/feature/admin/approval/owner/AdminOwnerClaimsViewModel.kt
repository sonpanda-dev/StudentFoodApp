package com.example.studentfood.feature.admin.approval.owner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.data.remote.datasource.AdminRemoteDataSource
import com.example.studentfood.domain.model.user.OwnerProfile
import com.example.studentfood.domain.model.user.User
import com.example.studentfood.domain.repository.user.OwnerRepository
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

data class AdminClaimItem(
    val claimId: Int,
    val ownerId: String,
    val ownerName: String?,
    val placeId: String,
    val placeName: String?,
    val address: String?,
    val phone: String?,
    val proofImage: String?,
    val proofImages: List<String> = emptyList(),
    val note: String?,
    val status: String, // PENDING, DELETE_PENDING, APPROVED, REJECTED
    val rejectReason: String?,
    val createdAt: Long
) {
    val isDeleteRequest: Boolean
        get() = status.equals("DELETE_PENDING", ignoreCase = true)
}

data class AdminOwnerClaimsUiState(
    val items: List<AdminClaimItem> = emptyList(),
    val selectedStatus: String = "PENDING",
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val processingId: Int? = null,
    val toastMessage: String? = null,
    val errorMessage: String? = null
)

@HiltViewModel
class AdminOwnerClaimsViewModel @Inject constructor(
    private val adminRemoteDataSource: AdminRemoteDataSource,
    private val userRepository: UserRepository,
    private val ownerRepository: OwnerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminOwnerClaimsUiState())
    val uiState: StateFlow<AdminOwnerClaimsUiState> = _uiState.asStateFlow()

    init {
        loadClaims()
    }

    fun selectStatus(status: String) {
        if (_uiState.value.selectedStatus == status) return
        _uiState.update { it.copy(selectedStatus = status) }
        loadClaims(isRefresh = false)
    }

    fun loadClaims(isRefresh: Boolean = false) {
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
                    val page = adminRemoteDataSource.getClaims(statusParam, 0, 50).await()
                    page.content.orEmpty().mapNotNull { mapRemoteClaim(it) }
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
                        errorMessage = "Không thể tải hồ sơ chủ quán: ${e.message}"
                    )
                }
            }
        }
    }

    fun approveClaim(claim: AdminClaimItem, onSuccess: () -> Unit = {}) {
        val adminId = userRepository.getCurrentUser()?.userId
        if (adminId.isNullOrBlank()) {
            _uiState.update { it.copy(toastMessage = "Không tìm thấy thông tin quản trị viên") }
            return
        }

        _uiState.update { it.copy(processingId = claim.claimId) }

        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    adminRemoteDataSource.approveClaim(claim.claimId.toString()).await()
                    if (!claim.isDeleteRequest && claim.ownerId.isNotBlank()) {
                        try {
                            userRepository.syncUpdateRole(claim.ownerId, User.Role.OWNER).await()
                        } catch (e: CancellationException) {
                            throw e
                        } catch (_: Exception) {
                            // ignore role sync error
                        }
                        try {
                            val ownerProfile = OwnerProfile().apply {
                                userId = claim.ownerId
                                isVerified = true
                                val note = claim.note
                                if (note != null && note.contains("Giấy phép: ")) {
                                    businessLicense = note.substring(note.indexOf("Giấy phép: ") + 11)
                                }
                            }
                            ownerRepository.insert(ownerProfile)
                        } catch (e: CancellationException) {
                            throw e
                        } catch (_: Exception) {
                            // ignore local profile insert error
                        }
                    }
                }
                val msg = if (claim.isDeleteRequest) {
                    "Đã phê duyệt yêu cầu ẩn/xóa quán ăn"
                } else {
                    "Đã phê duyệt hồ sơ và nâng cấp quyền Chủ quán"
                }
                _uiState.update { it.copy(processingId = null, toastMessage = msg) }
                onSuccess()
                loadClaims(isRefresh = true)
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

    fun rejectClaim(claim: AdminClaimItem, reason: String, onSuccess: () -> Unit = {}) {
        val adminId = userRepository.getCurrentUser()?.userId
        if (adminId.isNullOrBlank()) {
            _uiState.update { it.copy(toastMessage = "Không tìm thấy thông tin quản trị viên") }
            return
        }

        _uiState.update { it.copy(processingId = claim.claimId) }

        val body = hashMapOf<String, Any>("reason" to reason)
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    adminRemoteDataSource.rejectClaim(claim.claimId.toString(), body).await()
                }
                _uiState.update {
                    it.copy(
                        processingId = null,
                        toastMessage = "Đã từ chối hồ sơ nhận quyền quán ăn"
                    )
                }
                onSuccess()
                loadClaims(isRefresh = true)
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

    private fun mapRemoteClaim(m: Map<String, Any?>?): AdminClaimItem? {
        if (m == null) return null
        val id = (m["claimId"] as? Number)?.toInt() ?: return null
        val proof = str(m["proofImage"]) ?: str(m["licenseUrl"])
        val proofImages = (m["proofImages"] as? List<*>)
            ?.mapNotNull { str(it) }
            ?.takeIf { it.isNotEmpty() }
            ?: proof?.let { listOf(it) }
            ?: emptyList()
        return AdminClaimItem(
            claimId = id,
            ownerId = str(m["ownerId"]).orEmpty(),
            ownerName = str(m["ownerName"]),
            placeId = str(m["placeId"]).orEmpty(),
            placeName = str(m["placeName"]),
            address = str(m["address"]),
            phone = str(m["phone"]),
            proofImage = proof,
            proofImages = proofImages,
            note = str(m["note"]) ?: str(m["additionalNotes"]),
            status = str(m["status"]) ?: "PENDING",
            rejectReason = str(m["rejectReason"]) ?: str(m["adminNotes"]),
            createdAt = AdminFormatters.parseTimestamp(m["createdAt"] ?: m["submittedAt"])
        )
    }

    private fun str(v: Any?): String? = v?.toString()?.takeIf { it.isNotBlank() && it != "null" }
}
