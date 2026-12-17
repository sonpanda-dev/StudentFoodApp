package com.example.studentfood.domain.model.user

import java.io.Serializable

/**
 * Model Follow: Quan hệ theo dõi giữa người dùng.
 */
class Follow : Serializable {
    @JvmField
    var followerId: String? = null // Người bấm theo dõi
    @JvmField
    var followingId: String? = null // Người được theo dõi
    @JvmField
    var createdAt: Long

    init {
        this.createdAt = System.currentTimeMillis()
    }
}
