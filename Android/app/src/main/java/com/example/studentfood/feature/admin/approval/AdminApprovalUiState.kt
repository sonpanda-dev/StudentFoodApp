package com.example.studentfood.feature.admin.approval

import com.example.studentfood.domain.model.user.AdminClaimsStats

enum class ApprovalTab(val index: Int, val label: String, val shortLabel: String) {
    SUGGESTIONS(0, "Đề xuất quán", "Đề xuất"),
    EDITS(1, "Chỉnh sửa", "Sửa TT"),
    REPORTS(2, "Báo cáo vi phạm", "Báo cáo"),
    CLAIMS(3, "Làm chủ quán", "Chủ quán"),
    CONTRIBUTIONS(4, "Đóng góp ảnh", "Ảnh mới"),
    PROMOTIONS(5, "Duyệt ưu đãi", "Ưu đãi"),
    MENU_CONTRIBUTIONS(6, "Đóng góp món", "Món mới");

    companion object {
        fun fromIndex(index: Int): ApprovalTab =
            entries.firstOrNull { it.index == index } ?: SUGGESTIONS
    }
}

data class AdminApprovalUiState(
    val stats: AdminClaimsStats = AdminClaimsStats(0, 0, 0, 0, 0),
    val pendingPromotions: Int = 0,
    val pendingMenuContributions: Int = 0,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    val totalPendingAll: Int
        get() = stats.totalPending + pendingPromotions + pendingMenuContributions

    fun pendingCountFor(tab: ApprovalTab): Int = when (tab) {
        ApprovalTab.SUGGESTIONS -> stats.pendingSuggestions
        ApprovalTab.EDITS -> stats.pendingEdits
        ApprovalTab.REPORTS -> stats.pendingReports
        ApprovalTab.CLAIMS -> stats.pendingClaims
        ApprovalTab.CONTRIBUTIONS -> stats.pendingContributions
        ApprovalTab.PROMOTIONS -> pendingPromotions
        ApprovalTab.MENU_CONTRIBUTIONS -> pendingMenuContributions
    }
}
