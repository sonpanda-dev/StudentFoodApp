package com.example.studentfood.domain.model.chat

import com.example.studentfood.domain.model.place.AiPlaceRecommendation

/**
 * ChatMessage model - Đại diện cho một tin nhắn trong cuộc trò chuyện
 * Có thể là tin nhắn của USER hoặc AI
 */
class ChatMessage {
    enum class MessageType {
        USER,
        AI,
        PLACE_RECOMMENDATION
    }

    @JvmField
    var messageType: MessageType?
    @JvmField
    var content: String?
    @JvmField
    var timestamp: Long
    @JvmField
    var placeRecommendations: MutableList<AiPlaceRecommendation?>? = null

    constructor(messageType: MessageType?, content: String?) {
        this.messageType = messageType
        this.content = content
        this.timestamp = System.currentTimeMillis()
    }

    constructor(
        messageType: MessageType?,
        content: String?,
        placeRecommendations: MutableList<AiPlaceRecommendation?>?
    ) {
        this.messageType = messageType
        this.content = content
        this.placeRecommendations = placeRecommendations
        this.timestamp = System.currentTimeMillis()
    }

    companion object {
        @JvmStatic
        fun user(text: String?): ChatMessage {
            return ChatMessage(MessageType.USER, text)
        }

        @JvmStatic
        fun ai(text: String?): ChatMessage {
            return ChatMessage(MessageType.AI, text)
        }

        @JvmStatic
        fun placeRecommendation(
            text: String?,
            recommendations: MutableList<AiPlaceRecommendation?>?
        ): ChatMessage {
            return ChatMessage(MessageType.PLACE_RECOMMENDATION, text, recommendations)
        }
    }
}
