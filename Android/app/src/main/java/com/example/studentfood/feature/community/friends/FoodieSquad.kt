package com.example.studentfood.feature.community.friends

import java.io.Serializable

class FoodieSquad : Serializable {
    @JvmField
    var id: String? = null
    @JvmField
    var name: String? = null
    @JvmField
    var emoji: String? = null
    @JvmField
    var description: String? = null
    @JvmField
    var memberCount: Int = 0
    @JvmField
    var isJoined: Boolean = false
    @JvmField
    var category: String? = null
    @JvmField
    var location: String? = null
    var rules: String? = null
    var topPlaceIds: MutableList<String?> = ArrayList<String?>()
        set(topPlaceIds) {
            field = if (topPlaceIds != null) topPlaceIds else ArrayList<String?>()
        }
    var memberUserIds: MutableList<String?> = ArrayList<String?>()
        set(memberUserIds) {
            field =
                if (memberUserIds != null) memberUserIds else ArrayList<String?>()
        }

    constructor()

    constructor(
        id: String?,
        name: String?,
        emoji: String?,
        description: String?,
        memberCount: Int,
        isJoined: Boolean
    ) {
        this.id = id
        this.name = name
        this.emoji = emoji
        this.description = description
        this.memberCount = memberCount
        this.isJoined = isJoined
        this.category = "Ẩm thực"
        this.location = "Hà Nội"
    }

    constructor(
        id: String?,
        name: String?,
        emoji: String?,
        description: String?,
        memberCount: Int,
        isJoined: Boolean,
        category: String?,
        location: String?
    ) : this(id, name, emoji, description, memberCount, isJoined) {
        this.category = category
        this.location = location
    }
}
