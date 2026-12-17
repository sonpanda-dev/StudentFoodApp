package com.example.studentfood.domain.model.place

import java.io.Serializable

/**
 * Domain model representing a place ownership claim request
 */
class PlaceClaim : Serializable {
    @JvmField
    var claimId: Int = 0
    @JvmField
    var ownerId: String? = null
    @JvmField
    var placeId: String? = null
    @JvmField
    var placeName: String? = null
    @JvmField
    var address: String? = null
    @JvmField
    var phone: String? = null
    @JvmField
    var proofImage: String? = null
    @JvmField
    var proofImages: MutableList<String>? = null
    @JvmField
    var note: String? = null
    @JvmField
    var status: String? = null
    @JvmField
    var reviewedBy: String? = null
    @JvmField
    var rejectReason: String? = null
    @JvmField
    var createdAt: Long = 0
    @JvmField
    var updatedAt: Long = 0

    constructor()
}
