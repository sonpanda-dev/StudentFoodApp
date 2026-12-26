package com.example.studentfood.domain.model.community

import java.io.Serializable

class FoodieSquadMember : Serializable {
    @JvmField
    var userId: String? = null
    @JvmField
    var name: String? = null
    @JvmField
    var avatarUrl: String? = null
    @JvmField
    var university: String? = null
    @JvmField
    var role: String? = null // "Trưởng nhóm", "Thành viên tích cực", "Thành viên"
    var reviewCount: Int = 0
    @JvmField
    var isFollowing: Boolean = false

    constructor()

    constructor(
        userId: String?,
        name: String?,
        avatarUrl: String?,
        university: String?,
        role: String?,
        reviewCount: Int,
        isFollowing: Boolean
    ) {
        this.userId = userId
        this.name = name
        this.avatarUrl = avatarUrl
        this.university = university
        this.role = role
        this.reviewCount = reviewCount
        this.isFollowing = isFollowing
    }
}
