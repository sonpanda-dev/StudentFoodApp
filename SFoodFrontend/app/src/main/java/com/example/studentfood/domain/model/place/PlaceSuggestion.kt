package com.example.studentfood.domain.model.place

import java.io.Serializable

/**
 * Model PlaceSuggestion: Đề xuất địa điểm mới từ cộng đồng.
 */
class PlaceSuggestion : Serializable {
    enum class SuggestionStatus {
        PENDING,
        APPROVED,
        REJECTED,
        REQUEST_MORE_INFO
    }

    @JvmField
    var suggestionId: Long = 0
    @JvmField
    var suggestedBy: String? = null
    var name: String? = null
    @JvmField
    var placeType: String? = null
    @JvmField
    var address: String? = null
    @JvmField
    var latitude: Double? = null
    @JvmField
    var longitude: Double? = null
    @JvmField
    var phone: String? = null
    @JvmField
    var website: String? = null
    @JvmField
    var openingHours: String? = null
    @JvmField
    var priceRange: String? = null
    @JvmField
    var cuisine: String? = null
    @JvmField
    var description: String? = null
    @JvmField
    var osmTags: String? = null
    @JvmField
    var reviewedBy: String? = null
    @JvmField
    var reviewNote: String? = null
    @JvmField
    var createdAt: Long
    @JvmField
    var updatedAt: Long
    @JvmField
    var approvedPlaceId: String? = null
    @JvmField
    var status: SuggestionStatus? = SuggestionStatus.PENDING
    @JvmField
    var images: MutableList<String?>? = null
    @JvmField
    var features: MutableList<String?>? = null

    init {
        val now = System.currentTimeMillis()
        this.createdAt = now
        this.updatedAt = now
    }

    val photoUrl: String?
        get() {
            if (images != null && !images!!.isEmpty()) {
                return images!!.get(0)
            }
            return null
        }

    // Java-friendly accessors
    fun getPlaceName(): String? = name
    fun setPlaceName(placeName: String?) { this.name = placeName }
    fun getImages(): MutableList<String?>? = images
    fun setImages(images: MutableList<String?>?) { this.images = images }
    fun getFeatures(): MutableList<String?>? = features
    fun setFeatures(features: MutableList<String?>?) { this.features = features }
}
