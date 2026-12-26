package com.example.studentfood.domain.model.place

import java.io.Serializable

/**
 * Model PlaceContribution: Ảnh/đóng góp từ cộng đồng cho địa điểm.
 */
class PlaceContribution : Serializable {
    enum class ImageCategory {
        FOOD,
        MENU,
        EXTERIOR,
        INTERIOR,
        OTHER
    }

    enum class Status {
        PENDING,
        APPROVED,
        REJECTED
    }

    @JvmField
    var contributionId: String? = null
    @JvmField
    var placeId: String? = null
    @JvmField
    var placeName: String? = null
    @JvmField
    var userId: String? = null
    @JvmField
    var userName: String? = null
    @JvmField
    var userAvatar: String? = null
    @JvmField
    var imageUrl: String? = null
    @JvmField
    var description: String? = null
    @JvmField
    var category: ImageCategory? = ImageCategory.OTHER
    @JvmField
    var status: Status? = Status.PENDING
    @JvmField
    var photoLat: Double? = null
    @JvmField
    var photoLon: Double? = null
    @JvmField
    var distanceToPlace: Double = 0.0
    var isGpsVerified: Boolean = false
    var voteScore: Int = 0
    var voteCount: Int = 0
    var reviewedBy: String? = null
    var rejectionReason: String? = null
    var createdAt: Long
    var updatedAt: Long

    init {
        val now = System.currentTimeMillis()
        this.createdAt = now
        this.updatedAt = now
    }

    fun hasValidGps(): Boolean {
        return photoLat != null && photoLon != null && photoLat != 0.0 && photoLon != 0.0
    }
}
