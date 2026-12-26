package com.example.studentfood.domain.model.common

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Domain model representing a notification
 */
class Notification {
    enum class NotificationType {
        SYSTEM,
        FRIEND,
        CHAT,
        GROUP,
        POST,
        REVIEW,
        PLACE,
        COMMENT,
        LIKE,
        FOLLOW,
        MENTION
    }

    @JvmField
    var notificationId: String? = null
    @JvmField
    var userId: String? = null
    @JvmField
    var refId: String? = null
    @JvmField
    var refType: String? = null
    @JvmField
    var actionType: String? = null
    @JvmField
    var title: String? = null
    @JvmField
    var content: String? = null
    @JvmField
    var type: NotificationType? = null
    @JvmField
    var isRead: Boolean = false
    @JvmField
    var sendDate: Long = 0
    @JvmField
    var senderAvatar: Image? = null

    constructor()

    constructor(
        notificationId: String?,
        userId: String?,
        title: String?,
        content: String?,
        type: NotificationType?
    ) {
        this.notificationId = notificationId
        this.userId = userId
        this.title = title
        this.content = content
        this.type = type
        this.sendDate = System.currentTimeMillis()
    }

    constructor(
        notificationId: String?,
        userId: String?,
        title: String?,
        content: String?,
        type: NotificationType?,
        refId: String?,
        isRead: Boolean,
        sendDate: Long
    ) {
        this.notificationId = notificationId
        this.userId = userId
        this.title = title
        this.content = content
        this.type = type
        this.refId = refId
        this.isRead = isRead
        this.sendDate = sendDate
    }

    // ================= GETTERS / SETTERS =================

    fun getNotificationId(): String? = notificationId
    fun setNotificationId(id: String?) { notificationId = id }

    fun getUserId(): String? = userId
    fun setUserId(id: String?) { userId = id }

    fun getRefId(): String? = refId
    fun setRefId(id: String?) { refId = id }

    fun getRefType(): String? = refType
    fun setRefType(type: String?) { refType = type }

    fun getActionType(): String? = actionType
    fun setActionType(type: String?) { actionType = type }

    fun getTitle(): String? = title
    fun setTitle(t: String?) { title = t }

    fun getContent(): String? = content
    fun setContent(c: String?) { content = c }

    fun getType(): NotificationType? = type
    fun setType(t: NotificationType?) { type = t }

    fun isRead(): Boolean = isRead
    fun setRead(read: Boolean) { isRead = read }

    fun getSendDate(): Long = sendDate
    fun setSendDate(date: Long) { sendDate = date }

    fun getSenderAvatar(): Image? = senderAvatar
    fun setSenderAvatar(avatar: Image?) { senderAvatar = avatar }

    fun getAvatarUrl(): String? {
        return senderAvatar?.getImageValue()
    }

    fun getTypeValue(): String? {
        return type?.name
    }

    fun setTypeFromString(value: String?) {
        if (value == null) {
            type = NotificationType.SYSTEM
            return
        }
        try {
            type = NotificationType.valueOf(value.uppercase())
        } catch (e: Exception) {
            type = NotificationType.SYSTEM
        }
    }

    fun getTimeAgo(): String {
        if (sendDate <= 0) return ""
        val now = System.currentTimeMillis()
        val diff = now - sendDate

        val minutes = TimeUnit.MILLISECONDS.toMinutes(diff)
        val hours = TimeUnit.MILLISECONDS.toHours(diff)
        val days = TimeUnit.MILLISECONDS.toDays(diff)

        return when {
            minutes < 1 -> "Vừa xong"
            minutes < 60 -> "$minutes phút trước"
            hours < 24 -> "$hours giờ trước"
            days < 7 -> "$days ngày trước"
            else -> {
                val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                sdf.format(Date(sendDate))
            }
        }
    }
}
