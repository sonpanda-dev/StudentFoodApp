package com.example.studentfood.domain.model.common

/**
 * Domain model đại diện cho một món ăn đang thịnh hành quanh trường.
 */
data class TrendingDish(
    val itemId: String,
    val name: String,
    val placeId: String = "",
    val placeName: String = "",
    val price: Double = 0.0,
    val imageUrl: String = "",
    val mentionCount: Int = 0
)
