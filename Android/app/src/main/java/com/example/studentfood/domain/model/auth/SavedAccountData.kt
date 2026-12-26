package com.example.studentfood.domain.model.auth

import com.example.studentfood.domain.model.user.User

/**
 * Domain model representing a saved account for quick login
 */
class SavedAccountData {
    @JvmField
    var userId: String? = null
    @JvmField
    var email: String? = null
    @JvmField
    var fullName: String? = null
    @JvmField
    var avatarUrl: String? = null
    @JvmField
    var role: User.Role? = null
    @JvmField
    var universityName: String? = null
    @JvmField
    var isGoogleAccount: Boolean = false
    @JvmField
    var isBiometricEnabled: Boolean = false
    @JvmField
    var savedAt: Long = 0

    constructor()

    fun isGoogleAccount(): Boolean = isGoogleAccount
    fun setGoogleAccount(google: Boolean) { isGoogleAccount = google }
}
