package com.example.studentfood.domain.model.user

import java.util.Objects

class Friend(
    @JvmField val userId: String?,
    @JvmField val name: String?,
    @JvmField val avatarUrl: String?,
    @JvmField val establishedAt: Long
) {
    override fun equals(o: Any?): Boolean {
        if (this === o) return true
        if (o == null || javaClass != o.javaClass) return false
        val friend = o as Friend
        return userId == friend.userId
    }

    override fun hashCode(): Int {
        return Objects.hash(userId)
    }
}
