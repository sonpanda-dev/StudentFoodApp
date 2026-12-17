package com.example.studentfood.domain.model.community

import java.io.Serializable
import java.util.Locale

/**
 * Model CommunityGroup: Nhóm cộng đồng sinh viên chia sẻ về món ăn/địa điểm.
 */
class CommunityGroup() : Serializable {
    // ================== GETTERS & SETTERS ==================
    @JvmField
    var groupId: String? = null
    @JvmField
    var userId: String? = null // Creator / Owner của nhóm
    @JvmField
    var groupName: String? = null
    @JvmField
    var isActive: Boolean
    @JvmField
    var description: String? = null
    @JvmField
    var coverImageUrl: String? = null
    @JvmField
    var memberCount: Int = 0
    @JvmField
    var postCount: Int = 0
    @JvmField
    var category: String? = null
    @JvmField
    var createdAt: Long
    @JvmField
    var updatedAt: Long

    // UI state (Non-persistent)
    @JvmField
    var isJoined: Boolean = false

    init {
        val now = System.currentTimeMillis()
        this.createdAt = now
        this.updatedAt = now
        this.isActive = true
    }

    constructor(
        groupId: String?,
        groupName: String?,
        description: String?,
        coverImageUrl: String?,
        memberCount: Int,
        postCount: Int,
        category: String?
    ) : this() {
        this.groupId = groupId
        this.groupName = groupName
        this.description = description
        this.coverImageUrl = coverImageUrl
        this.memberCount = memberCount
        this.postCount = postCount
        this.category = category
    }

    val formattedMembers: String
        // ================== HELPER ==================
        get() {
            if (memberCount >= 1000) return String.format(
                Locale.getDefault(),
                "%.1fK thành viên",
                memberCount / 1000.0
            )
            return memberCount.toString() + " thành viên"
        }
}
