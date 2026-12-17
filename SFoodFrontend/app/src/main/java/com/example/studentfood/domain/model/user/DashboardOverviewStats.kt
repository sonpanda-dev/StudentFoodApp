package com.example.studentfood.domain.model.user

/**
 * Thống kê tổng quan cho màn Admin Dashboard: tổng số user, owner, place và tỷ lệ tăng trưởng.
 */
class DashboardOverviewStats @JvmOverloads constructor(
    @JvmField val totalUsers: Int,
    @JvmField val totalOwners: Int,
    @JvmField val totalPlaces: Int,
    @JvmField val usersGrowth: String? = "+0.0%",
    @JvmField val ownersGrowth: String? = "+0.0%",
    @JvmField val placesGrowth: String? = "+0.0%"
)
