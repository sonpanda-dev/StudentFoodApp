package com.example.studentfood.domain.model.place

/**
 * Domain model representing a user check-in at a place
 */
class CheckIn {
    @JvmField
    var checkinId: String? = null
    @JvmField
    var userId: String? = null
    @JvmField
    var placeId: String? = null
    @JvmField
    var checkinTime: Long = 0
    @JvmField
    var note: String? = null
    @JvmField
    var createdAt: Long = 0
    @JvmField
    var latitude: Double? = null
    @JvmField
    var longitude: Double? = null

    constructor()
}
