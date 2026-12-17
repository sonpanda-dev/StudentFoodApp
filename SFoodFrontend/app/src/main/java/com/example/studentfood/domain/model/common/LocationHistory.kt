package com.example.studentfood.domain.model.common

/**
 * LocationHistory model - Represents a saved location in search history.
 */
class LocationHistory(
    @JvmField

    val address: String,
    @JvmField

    val latitude: Double,

    @JvmField
    val longitude: Double
)