package com.example.studentfood.domain.model.user

/**
 * Thống kê nội dung cho màn Admin Dashboard: review, post, comment, active user.
 */
class DashboardContentStats(
    @JvmField val totalReviews: Int,
    @JvmField val totalPosts: Int,
    @JvmField val totalComments: Int,
    @JvmField val activeUsers: Int
) 