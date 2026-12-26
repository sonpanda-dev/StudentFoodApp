package com.example.studentfood.domain.model.common

/**
 * Domain model representing a user interaction (like, dislike, share, view, save)
 */
class Interaction {
    enum class RefType {
        PLACE, POST, REVIEW, COMMENT, USER, GROUP, VIDEO;

        companion object {
            @JvmStatic
            fun fromString(value: String?): RefType {
                return try {
                    valueOf(value ?: "POST")
                } catch (e: Exception) {
                    POST
                }
            }
        }
    }

    enum class InteractionType {
        LIKE, DISLIKE, SHARE, VIEW, SAVE, FOLLOW;

        companion object {
            @JvmStatic
            fun fromString(value: String?): InteractionType {
                return try {
                    valueOf(value ?: "VIEW")
                } catch (e: Exception) {
                    VIEW
                }
            }
        }
    }

    @JvmField
    var interactionId: String? = null
    @JvmField
    var userId: String? = null
    @JvmField
    var refId: String? = null
    @JvmField
    var refType: RefType? = null
    @JvmField
    var interactionType: InteractionType? = null
    @JvmField
    var createdAt: Long = 0
    @JvmField
    var updatedAt: Long = 0

    constructor()

    fun getInteractionId(): String? = interactionId
    fun setInteractionId(id: String?) { interactionId = id }

    fun getUserId(): String? = userId
    fun setUserId(id: String?) { userId = id }

    fun getRefId(): String? = refId
    fun setRefId(id: String?) { refId = id }

    fun getRefType(): RefType? = refType
    fun setRefType(type: RefType?) { refType = type }

    fun getInteractionType(): InteractionType? = interactionType
    fun setInteractionType(type: InteractionType?) { interactionType = type }

    fun getCreatedAt(): Long = createdAt
    fun setCreatedAt(time: Long) { createdAt = time }

    fun getUpdatedAt(): Long = updatedAt
    fun setUpdatedAt(time: Long) { updatedAt = time }
}
