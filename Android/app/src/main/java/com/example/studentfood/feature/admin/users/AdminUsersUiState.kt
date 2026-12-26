package com.example.studentfood.feature.admin.users

import com.example.studentfood.domain.model.user.User

data class AdminManagedUser(
    val userId: String,
    val username: String?,
    val fullName: String?,
    val email: String?,
    val avatarUrl: String?,
    val role: User.Role,
    val accountStatus: String = "ACTIVE", // ACTIVE, BANNED, PENDING
    val universityName: String? = null,
    val reviewCount: Int = 0,
    val lastAccessAt: Long = 0L,
    val createdAt: Long = 0L
) {
    val isBanned: Boolean
        get() = accountStatus.equals("BANNED", ignoreCase = true)

    val isAdmin: Boolean
        get() = role == User.Role.ADMIN
}

enum class AdminUserRoleTab(val label: String) {
    ALL("Tất cả"),
    STUDENT("Sinh viên"),
    OWNER("Chủ quán"),
    ADMIN("Admin")
}

enum class AdminUserQuickFilter(val label: String) {
    ALL("Tất cả"),
    ONLINE("Đang online"),
    MINUTES("Vài phút trước"),
    HOURS("Vài giờ trước"),
    DAYS("Vài ngày trước"),
    BANNED("Đã khóa")
}

data class AdminUsersUiState(
    val allUsers: List<AdminManagedUser> = emptyList(),
    val filteredUsers: List<AdminManagedUser> = emptyList(),
    val searchQuery: String = "",
    val selectedRoleTab: AdminUserRoleTab = AdminUserRoleTab.ALL,
    val selectedQuickFilter: AdminUserQuickFilter = AdminUserQuickFilter.ALL,
    val totalCount: Int = 0,
    val onlineCount: Int = 0,
    val bannedCount: Int = 0,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val processingUserId: String? = null,
    val toastMessage: String? = null,
    val errorMessage: String? = null
)
