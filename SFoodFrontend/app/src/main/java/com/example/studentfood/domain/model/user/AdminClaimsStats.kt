package com.example.studentfood.domain.model.user

/**
 * Data Transfer Object (DTO) chứa số lượng thống kê yêu cầu xử lý của Admin.
 */
class AdminClaimsStats(
    @JvmField val pendingSuggestions: Int,
    @JvmField val pendingEdits: Int,
    @JvmField val pendingReports: Int,
    @JvmField val pendingClaims: Int,
    val pendingContributions: Int
) {
    @JvmField
    val totalPending: Int

    init {
        this.totalPending =
            pendingSuggestions + pendingEdits + pendingReports + pendingClaims + pendingContributions
    }
}