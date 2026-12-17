package com.example.studentfood.domain.model.user

class AdminActiveUser {
    @JvmField
    var userId: String? = null
    @JvmField
    var username: String? = null
    @JvmField
    var fullName: String? = null
    @JvmField
    var email: String? = null
    @JvmField
    var avatarUrl: String? = null
    @JvmField
    var role: User.Role? = null
    @JvmField
    var reviewCount: Int = 0
    var createdAt: Long = 0
    @JvmField
    var lastAccessAt: Long = 0
}
