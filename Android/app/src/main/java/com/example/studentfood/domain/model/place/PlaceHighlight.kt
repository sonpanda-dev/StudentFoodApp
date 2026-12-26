package com.example.studentfood.domain.model.place

import java.io.Serializable

/**
 * Domain model representing a place highlight/featured content
 */
class PlaceHighlight : Serializable {
    @JvmField
    var id: String? = null
    @JvmField
    var placeId: String? = null
    @JvmField
    var title: String? = null
    @JvmField
    var content: String? = null
    @JvmField
    var coverImageUrl: String? = null
    @JvmField
    var createdAt: Long = 0
    @JvmField
    var updatedAt: Long = 0

    constructor()
}
