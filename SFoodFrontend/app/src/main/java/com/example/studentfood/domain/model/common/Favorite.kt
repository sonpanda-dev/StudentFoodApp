package com.example.studentfood.domain.model.common

/**
 * Domain model representing a user's favorite item
 */
class Favorite {
    enum class TargetType {
        PLACE, ITEM_FOOD, POST, REVIEW, USER, GROUP, VIDEO;

        companion object {
            @JvmStatic
            fun fromString(value: String?): TargetType {
                return try {
                    valueOf(value ?: "PLACE")
                } catch (e: Exception) {
                    PLACE
                }
            }
        }
    }

    @JvmField
    var favoriteId: String? = null
    @JvmField
    var userId: String? = null
    @JvmField
    var targetId: String? = null
    @JvmField
    var targetType: TargetType? = null
    @JvmField
    var createdAt: Long = 0

    constructor()

    fun getFavoriteId(): String? = favoriteId
    fun setFavoriteId(id: String?) { favoriteId = id }

    fun getUserId(): String? = userId
    fun setUserId(id: String?) { userId = id }

    fun getTargetId(): String? = targetId
    fun setTargetId(id: String?) { targetId = id }

    fun getTargetType(): TargetType? = targetType
    fun setTargetType(type: TargetType?) { targetType = type }

    fun getTargetTypeString(): String? = targetType?.name

    fun getCreatedAt(): Long = createdAt
    fun setCreatedAt(time: Long) { createdAt = time }
}
