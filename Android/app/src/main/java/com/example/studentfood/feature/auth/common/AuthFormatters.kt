package com.example.studentfood.feature.auth.common

import android.content.Context
import android.net.Uri
import com.example.studentfood.R

/**
 * Pure Compose/Coil resolver mirroring `AvatarUtils.resolveAvatarSource` so that
 * `android.resource://...`, drawable names (`ic_avt1`), HTTP(S) URLs, and content/file URIs
 * all load reliably in Coil `AsyncImage`.
 */
fun resolveAvatarModel(context: Context, avatarUrl: String?): Any {
    if (avatarUrl.isNullOrBlank()) {
        return R.drawable.ic_user_bg
    }

    val url = avatarUrl.trim()

    if (url.startsWith("android.resource://")) {
        val lastSlash = url.lastIndexOf('/')
        if (lastSlash != -1 && lastSlash < url.length - 1) {
            val possibleName = url.substring(lastSlash + 1)
            possibleName.toIntOrNull()?.let { return it }
            val resId = context.resources.getIdentifier(possibleName, "drawable", context.packageName)
            if (resId != 0) return resId
        }
        return Uri.parse(url)
    }

    if (url.startsWith("ic_avt") || url.startsWith("ic_user") || !url.contains("/")) {
        val resId = context.resources.getIdentifier(url, "drawable", context.packageName)
        if (resId != 0) return resId
    }

    if (url.startsWith("http://") || url.startsWith("https://")) {
        return url
    }

    if (url.startsWith("content://") || url.startsWith("file://")) {
        return Uri.parse(url)
    }

    val fallbackResId = context.resources.getIdentifier(url, "drawable", context.packageName)
    if (fallbackResId != 0) return fallbackResId

    return url
}

/**
 * Masks an email address for display (e.g., `nguyen***@gmail.com`).
 */
fun maskEmail(email: String?, visiblePrefixChars: Int = 3): String {
    if (email.isNullOrBlank() || !email.contains("@")) {
        return email.orEmpty()
    }
    val atIndex = email.indexOf('@')
    val username = email.substring(0, atIndex)
    val domain = email.substring(atIndex)
    return if (username.length <= visiblePrefixChars) {
        "$username***$domain"
    } else {
        "${username.substring(0, visiblePrefixChars)}***$domain"
    }
}
