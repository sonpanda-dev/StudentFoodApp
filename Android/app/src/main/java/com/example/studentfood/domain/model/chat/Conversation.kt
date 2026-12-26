package com.example.studentfood.domain.model.chat

import java.io.Serializable

/**
 * Model Conversation: Cuộc hội thoại (Chat 1-1 hoặc Chat nhóm).
 */
class Conversation : Serializable {
    enum class ConversationType {
        DIRECT, GROUP
    }

    @JvmField
    var conversationId: String? = null
    @JvmField
    var type: ConversationType?
    @JvmField
    var createdAt: Long
    @JvmField
    var updatedAt: Long

    init {
        val now = System.currentTimeMillis()
        this.createdAt = now
        this.updatedAt = now
        this.type = ConversationType.DIRECT
    }
}
