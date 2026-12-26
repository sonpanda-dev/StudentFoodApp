package com.example.studentfood.domain.model.place

/**
 * Domain model representing an AI place recommendation
 */
class AiPlaceRecommendation {
    @JvmField
    var placeId: String? = null
    @JvmField
    var placeName: String? = null
    @JvmField
    var shortDescription: String? = null
    @JvmField
    var imageUrl: String? = null
    @JvmField
    var rating: Float = 0f
    @JvmField
    var totalReviews: Int = 0
    @JvmField
    var priceRange: String? = null
    @JvmField
    var cuisine: String? = null
    @JvmField
    var address: String? = null
    @JvmField
    var reason: String? = null
    @JvmField
    var latitude: Double? = null
    @JvmField
    var longitude: Double? = null
}
