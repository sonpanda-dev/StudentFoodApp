package com.example.studentfood.feature.admin.dashboard

import com.example.studentfood.domain.model.user.AdminClaimsStats
import com.example.studentfood.domain.model.user.AdminRecentActivity
import com.example.studentfood.domain.model.user.DashboardContentStats
import com.example.studentfood.domain.model.user.DashboardOverviewStats

enum class ChartPeriod(val days: Int, val label: String) {
    SEVEN_DAYS(7, "7 ngày"),
    FOURTEEN_DAYS(14, "14 ngày"),
    THIRTY_DAYS(30, "30 ngày")
}

data class AdminDashboardUiState(
    val adminName: String = "Quản trị viên",
    val adminStaffId: String? = null,
    val adminLevel: Int = 1,
    val overviewStats: DashboardOverviewStats = DashboardOverviewStats(0, 0, 0, "+0.0%", "+0.0%", "+0.0%"),
    val contentStats: DashboardContentStats = DashboardContentStats(0, 0, 0, 0),
    val pendingStats: AdminClaimsStats = AdminClaimsStats(0, 0, 0, 0, 0),
    val chartData: List<Float> = emptyList(),
    val selectedPeriod: ChartPeriod = ChartPeriod.SEVEN_DAYS,
    val recentActivities: List<AdminRecentActivity> = emptyList(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null
)
