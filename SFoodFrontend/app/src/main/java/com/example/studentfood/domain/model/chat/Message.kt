package com.example.studentfood.domain.model.chat

import java.io.Serializable

/**
 * Model Message: Tin nhắn trong cuộc hội thoại.
 */
class Message : Serializable {
    enum class MessageType {
        TEXT, IMAGE, VIDEO, FILE, AUDIO
    }

    @JvmField
    var messageId: String? = null
    @JvmField
    var conversationId: String? = null
    @JvmField
    var senderId: String? = null
    @JvmField
    var recipientId: String? = null
    @JvmField
    var content: String? = null
    @JvmField
    var type: MessageType?
    @JvmField
    var isRead: Boolean = false
    @JvmField
    var createdAt: Long

    init {
        this.createdAt = System.currentTimeMillis()
        this.type = MessageType.TEXT
    }
}
