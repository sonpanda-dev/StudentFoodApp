package com.example.studentfood.domain.model.place

import java.io.Serializable

/**
 * Model PlaceReport: Báo cáo lỗi thông tin địa điểm từ người dùng.
 */
class PlaceReport : Serializable {
    enum class ReportType {
        CLOSED,
        WRONG_LOCATION,
        WRONG_NAME,
        INCORRECT_INFO,
        DUPLICATE,
        OTHER
    }

    enum class Status {
        PENDING,
        REVIEWING,
        RESOLVED,
        REJECTED,
        REQUEST_MORE_INFO
    }

    enum class ResolutionAction {
        PLACE_UPDATED,
        PLACE_HIDDEN,
        PLACE_DELETED,
        DUPLICATE_MERGED,
        INFO_IGNORED
    }

    @JvmField
    var reportId: Long = 0
    @JvmField
    var placeId: String? = null
    @JvmField
    var reportedBy: String? = null
    @JvmField
    var reportType: ReportType? = null
    @JvmField
    var reportTypeCustom: String? = null
    @JvmField
    var description: String? = null
    @JvmField
    var correctInfoJson: String? = null
    @JvmField
    var evidenceImages: MutableList<String?>? = null
    @JvmField
    var status: Status? = Status.PENDING
    @JvmField
    var reviewedBy: String? = null
    @JvmField
    var adminNote: String? = null
    @JvmField
    var resolutionAction: ResolutionAction? = null
    @JvmField
    var createdAt: Long
    @JvmField
    var updatedAt: Long
    @JvmField
    var resolvedAt: Long = 0

    init {
        val now = System.currentTimeMillis()
        this.createdAt = now
        this.updatedAt = now
    }

    fun getEvidenceImages(): MutableList<String?>? = evidenceImages
    fun setEvidenceImages(evidenceImages: MutableList<String?>?) { this.evidenceImages = evidenceImages }
}
