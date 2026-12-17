package com.example.studentfood.feature.admin.users

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.data.remote.datasource.AdminRemoteDataSource
import com.example.studentfood.domain.model.user.AdminActiveUser
import com.example.studentfood.domain.model.user.User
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
import java.text.Normalizer
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class AdminActiveUsersViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val adminRemoteDataSource: AdminRemoteDataSource
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminUsersUiState())
    val uiState: StateFlow<AdminUsersUiState> = _uiState.asStateFlow()

    init {
        loadUsers(isRefresh = false)
    }

    fun loadUsers(isRefresh: Boolean = false) {
        _uiState.update {
            it.copy(
                isLoading = !isRefresh && it.allUsers.isEmpty(),
                isRefreshing = isRefresh,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            try {
                val users = withContext(Dispatchers.IO) {
                    try {
                        adminRemoteDataSource.getUsers(null, null, null, 0, 100).await()
                            .content.orEmpty().mapNotNull { mapRemoteUser(it) }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        userRepository.getActiveUsersForAdmin().await()
                            .orEmpty().mapNotNull { mapLegacyActiveUser(it) }
                    }
                }
                val sorted = users.sortedWith(
                    compareByDescending<AdminManagedUser> { it.lastAccessAt }
                        .thenByDescending { it.createdAt }
                )
                applyStateWithUsers(sorted)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = "Không thể tải danh sách thành viên: ${e.message}"
                    )
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { state ->
            val updated = state.copy(searchQuery = query)
            updated.copy(filteredUsers = filterUsers(updated))
        }
    }

    fun selectRoleTab(tab: AdminUserRoleTab) {
        _uiState.update { state ->
            val updated = state.copy(selectedRoleTab = tab)
            updated.copy(filteredUsers = filterUsers(updated))
        }
    }

    fun selectQuickFilter(filter: AdminUserQuickFilter) {
        _uiState.update { state ->
            val updated = state.copy(selectedQuickFilter = filter)
            updated.copy(filteredUsers = filterUsers(updated))
        }
    }

    fun banUser(user: AdminManagedUser, reason: String) {
        updateUserStatus(user, "BANNED", reason, "Đã khóa tài khoản ${user.fullName ?: user.email}")
    }

    fun unbanUser(user: AdminManagedUser) {
        updateUserStatus(user, "ACTIVE", "Mở khóa bởi quản trị viên", "Đã mở khóa tài khoản ${user.fullName ?: user.email}")
    }

    private fun updateUserStatus(
        user: AdminManagedUser,
        newStatus: String,
        reason: String?,
        successMsg: String
    ) {
        if (user.isAdmin) {
            _uiState.update { it.copy(toastMessage = "Không thể thay đổi trạng thái tài khoản Admin") }
            return
        }

        _uiState.update { it.copy(processingUserId = user.userId) }

        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    adminRemoteDataSource.updateUserStatus(user.userId, newStatus, reason).await()
                }
                val updatedList = _uiState.value.allUsers.map { item ->
                    if (item.userId == user.userId) item.copy(accountStatus = newStatus) else item
                }
                applyStateWithUsers(updatedList, toastMessage = successMsg)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        processingUserId = null,
                        toastMessage = "Cập nhật trạng thái thất bại: ${e.message}"
                    )
                }
            }
        }
    }

    fun consumeToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    private fun applyStateWithUsers(
        users: List<AdminManagedUser>,
        toastMessage: String? = null
    ) {
        val now = System.currentTimeMillis()
        val online = users.count { UserActivityStatus.from(it.lastAccessAt, now).type == UserActivityStatus.Type.ONLINE }
        val banned = users.count { it.isBanned }

        _uiState.update { state ->
            val next = state.copy(
                allUsers = users,
                totalCount = users.size,
                onlineCount = online,
                bannedCount = banned,
                isLoading = false,
                isRefreshing = false,
                processingUserId = null,
                errorMessage = null,
                toastMessage = toastMessage ?: state.toastMessage
            )
            next.copy(filteredUsers = filterUsers(next))
        }
    }

    private fun filterUsers(state: AdminUsersUiState): List<AdminManagedUser> {
        val normalizedQuery = normalize(state.searchQuery.trim()).removePrefix("@")
        val now = System.currentTimeMillis()
        return state.allUsers.filter { user ->
            val roleOk = when (state.selectedRoleTab) {
                AdminUserRoleTab.ALL -> true
                AdminUserRoleTab.STUDENT -> user.role == User.Role.STUDENT
                AdminUserRoleTab.OWNER -> user.role == User.Role.OWNER
                AdminUserRoleTab.ADMIN -> user.role == User.Role.ADMIN
            }
            if (!roleOk) return@filter false

            val quickOk = when (state.selectedQuickFilter) {
                AdminUserQuickFilter.ALL -> true
                AdminUserQuickFilter.ONLINE -> UserActivityStatus.from(user.lastAccessAt, now).type == UserActivityStatus.Type.ONLINE
                AdminUserQuickFilter.MINUTES -> UserActivityStatus.from(user.lastAccessAt, now).type == UserActivityStatus.Type.MINUTES
                AdminUserQuickFilter.HOURS -> UserActivityStatus.from(user.lastAccessAt, now).type == UserActivityStatus.Type.HOURS
                AdminUserQuickFilter.DAYS -> UserActivityStatus.from(user.lastAccessAt, now).type == UserActivityStatus.Type.DAYS
                AdminUserQuickFilter.BANNED -> user.isBanned
            }
            if (!quickOk) return@filter false

            if (normalizedQuery.isEmpty()) return@filter true
            normalize(user.fullName).contains(normalizedQuery) ||
                normalize(user.username).contains(normalizedQuery) ||
                normalize(user.email).contains(normalizedQuery) ||
                normalize(user.universityName).contains(normalizedQuery)
        }
    }

    private fun mapRemoteUser(m: Map<String, Any?>?): AdminManagedUser? {
        if (m == null) return null
        val userId = str(m["userId"]) ?: return null
        val roleStr = str(m["role"])?.uppercase(Locale.ROOT)
        val role = when (roleStr) {
            "OWNER" -> User.Role.OWNER
            "ADMIN" -> User.Role.ADMIN
            else -> User.Role.STUDENT
        }
        return AdminManagedUser(
            userId = userId,
            username = str(m["username"]),
            fullName = str(m["fullName"]),
            email = str(m["email"]),
            avatarUrl = str(m["avatarUrl"]),
            role = role,
            accountStatus = str(m["status"])?.uppercase(Locale.ROOT) ?: "ACTIVE",
            universityName = str(m["universityName"]),
            reviewCount = (m["reviewCount"] as? Number)?.toInt() ?: 0,
            lastAccessAt = AdminFormatters.parseTimestamp(m["lastAccessAt"]),
            createdAt = AdminFormatters.parseTimestamp(m["createdAt"])
        )
    }

    private fun mapLegacyActiveUser(u: AdminActiveUser?): AdminManagedUser? {
        val id = u?.userId?.takeIf { it.isNotBlank() } ?: return null
        return AdminManagedUser(
            userId = id,
            username = u.username,
            fullName = u.fullName,
            email = u.email,
            avatarUrl = u.avatarUrl?.takeUnless { it.equals("null", ignoreCase = true) },
            role = u.role ?: User.Role.STUDENT,
            accountStatus = "ACTIVE",
            reviewCount = u.reviewCount,
            lastAccessAt = u.lastAccessAt,
            createdAt = u.createdAt
        )
    }

    private fun str(v: Any?): String? = v?.toString()?.takeIf { it.isNotBlank() && !it.equals("null", ignoreCase = true) }

    companion object {
        private fun normalize(s: String?): String {
            if (s == null) return ""
            val n = Normalizer.normalize(s, Normalizer.Form.NFD).replace("\\p{M}+".toRegex(), "")
            return n.replace('đ', 'd').replace('Đ', 'D').lowercase(Locale.ROOT)
        }
    }
}
