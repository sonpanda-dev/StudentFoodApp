package com.example.studentfood.domain.model.chat

class ChatPreview {
    @JvmField
    var userId: String? = null
    @JvmField
    var userName: String? = null
    @JvmField
    var userAvatar: String? = null
    @JvmField
    var lastMessage: String? = null
    var lastMessageTimestamp: Long = 0
        private set
    @JvmField
    var unreadCount: Int = 0

    constructor()

    constructor(
        userId: String?,
        userName: String?,
        userAvatar: String?,
        lastMessage: String?,
        lastMessageTimestamp: Long,
        unreadCount: Int
    ) {
        this.userId = userId
        this.userName = userName
        this.userAvatar = userAvatar
        this.lastMessage = lastMessage
        this.lastMessageTimestamp = lastMessageTimestamp
        this.unreadCount = unreadCount
    }

    fun setTimestamp(lastMessageTimestamp: Long) {
        this.lastMessageTimestamp = lastMessageTimestamp
    }
}
