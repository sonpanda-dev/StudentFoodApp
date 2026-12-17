package com.example.studentfood.domain.model.community

import com.example.studentfood.domain.model.user.User

/**
 * Domain model representing a comment on posts, reviews, or other comments
 */
class Comment {
    enum class TargetType {
        POST, REVIEW, COMMENT;

        companion object {
            @JvmStatic
            fun fromString(value: String?): TargetType {
                return try {
                    valueOf(value ?: "POST")
                } catch (e: Exception) {
                    POST
                }
            }
        }
    }

    companion object {
        const val MAX_COMMENT_LEVELS = 3
    }

    @JvmField
    var id: String? = null
    @JvmField
    var userId: String? = null
    @JvmField
    var content: String? = null
    @JvmField
    var createdAt: Long = 0
    @JvmField
    var updatedAt: Long = 0
    @JvmField
    var isDeleted: Boolean = false
    @JvmField
    var user: User? = null

    // Display fields
    @JvmField
    var userName: String? = null
    @JvmField
    var userAvatar: String? = null

    // Comment specific fields
    private var targetId: String? = null
    private var targetType: String? = null
    private var parentId: String? = null
    private var parentCommentId: String? = null
    private var replyToUserId: String? = null
    private var replyToUserName: String? = null
    private var likeCount: Int = 0
    private var dislikeCount: Int = 0
    private var isEdited: Boolean = false
    private var isLiked: Boolean = false
    private var replyCount: Int = 0
    private var depth: Int = 0
    private var imageUrls: List<String>? = null

    constructor()

    // ================= GETTERS / SETTERS =================

    fun getId(): String? = id
    fun setId(id: String?) { this.id = id }

    fun getCommentId(): String? = id
    fun setCommentId(id: String?) { this.id = id }

    fun getUserId(): String? = userId
    fun setUserId(id: String?) { userId = id }

    fun getContent(): String? = content
    fun setContent(c: String?) { content = c }

    fun getCreatedAt(): Long = createdAt
    fun setCreatedAt(time: Long) { createdAt = time }

    fun setTimestamp(time: Long) { createdAt = time }

    fun getTimestamp(): Long = createdAt

    fun getUpdatedAt(): Long = updatedAt
    fun setUpdatedAt(time: Long) { updatedAt = time }

    fun isDeleted(): Boolean = isDeleted
    fun setDeleted(deleted: Boolean) { isDeleted = deleted }

    fun getUser(): User? = user
    fun setUser(u: User?) { user = u }

    fun getTargetId(): String? = targetId
    fun setTargetId(id: String?) { targetId = id }

    fun getTargetType(): String? = targetType
    fun setTargetType(type: String?) { targetType = type }

    fun getParentId(): String? = parentId
    fun setParentId(id: String?) { parentId = id }

    fun getParentCommentId(): String? = parentCommentId ?: parentId
    fun setParentCommentId(id: String?) { parentCommentId = id; parentId = id }

    fun getReplyToUserId(): String? = replyToUserId
    fun setReplyToUserId(id: String?) { replyToUserId = id }

    fun getReplyToUserName(): String? = replyToUserName
    fun setReplyToUserName(name: String?) { replyToUserName = name }

    fun getLikeCount(): Int = likeCount
    fun setLikeCount(count: Int) { likeCount = count }

    fun getDislikeCount(): Int = dislikeCount
    fun setDislikeCount(count: Int) { dislikeCount = count }

    fun isEdited(): Boolean = isEdited
    fun setEdited(edited: Boolean) { isEdited = edited }

    fun isLiked(): Boolean = isLiked
    fun setLiked(liked: Boolean) { isLiked = liked }

    fun getReplyCount(): Int = replyCount
    fun setReplyCount(count: Int) { replyCount = count }

    fun getDepth(): Int = depth
    fun setDepth(d: Int) { depth = d }

    fun getImageUrls(): List<String>? = imageUrls
    fun setImageUrls(urls: List<String>?) { imageUrls = urls }
}
