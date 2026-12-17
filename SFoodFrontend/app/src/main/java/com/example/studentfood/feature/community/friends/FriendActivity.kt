package com.example.studentfood.feature.community.friends

class FriendActivity(
    val id: String?,
    val userId: String?,
    @JvmField val userName: String?,
    val userAvatar: String?,
    val actionText: String?,
    val placeId: String?,
    @JvmField val placeName: String?,
    val placeAddress: String?,
    val placeImage: String?,
    val rating: Float,
    @JvmField val comment: String?,
    val timeAgo: String?,
    @JvmField var likeCount: Int,
    @JvmField var isLiked: Boolean
)
