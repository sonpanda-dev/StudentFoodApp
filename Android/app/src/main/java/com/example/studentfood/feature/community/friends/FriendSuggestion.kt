package com.example.studentfood.feature.community.friends

class FriendSuggestion(
    @JvmField var userId: String?,
    @JvmField var name: String?,
    var avatarUrl: String?,
    @JvmField var university: String?,
    @JvmField var foodPreference: String?,
    @JvmField var reviewCount: Int,
    @JvmField var isFollowing: Boolean,
    var isTopContributor: Boolean
)
