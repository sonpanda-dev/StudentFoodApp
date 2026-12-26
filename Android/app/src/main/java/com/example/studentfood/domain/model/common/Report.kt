package com.example.studentfood.domain.model.common

import java.io.Serializable

/**
 * Model Report: Báo cáo vi phạm (Review, Post, Comment).
 */
class Report : Serializable {
    enum class ReportTargetType {
        REVIEW, POST, COMMENT
    }

    enum class ReportStatus {
        PENDING, RESOLVED, REJECTED
    }

    @JvmField
    var reportId: String? = null
    @JvmField
    var userId: String? = null // Người báo cáo
    @JvmField
    var targetId: String? = null // Đối tượng bị báo cáo (ReviewId, PostId, CommentId)
    @JvmField
    var targetType: ReportTargetType? = null // REVIEW, POST, COMMENT
    @JvmField
    var reason: String? = null
    @JvmField
    var status: ReportStatus? // PENDING, RESOLVED, REJECTED
    @JvmField
    var createdAt: Long

    init {
        this.createdAt = System.currentTimeMillis()
        this.status = ReportStatus.PENDING
    }
}
