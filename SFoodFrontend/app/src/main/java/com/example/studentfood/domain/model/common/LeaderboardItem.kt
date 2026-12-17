package com.example.studentfood.domain.model.common

interface LeaderboardItem {
    val id: String?
    val rank: Int
    val title: String?
    val imageUrl: String?
    val score: Double
    val itemType: Int
    val isRestaurant: Boolean

    companion object {
        const val TYPE_REVIEW: Int = 0
        const val TYPE_POST: Int = 1
        const val TYPE_USER: Int = 2
        const val TYPE_PLACE: Int = 3
        const val TYPE_UNIVERSITY: Int = 4
    }
}
