package com.example.studentfood.domain.model.community

import com.example.studentfood.domain.model.common.Content
import java.util.Objects

class Post : Content() {
    @JvmField
    var location: String? = null // Tên địa điểm hiển thị
    @JvmField
    var locationId: String? = null // Khóa ngoại từ DB
    @JvmField
    var placeId: String? = null // Khóa ngoại từ DB
    @JvmField
    var universityId: String? = null // Mã trường đại học
    @JvmField
    var universityName: String? = null // Tên trường đại học
    @JvmField
    var universityShortName: String? = null // Tên viết tắt trường (UTC, HUST, NEU...)

    @JvmField
    var likeCount: Int = 0
    @JvmField
    var dislikeCount: Int = 0
    @JvmField
    var commentCount: Int = 0
    @JvmField
    var shareCount: Int = 0
    @JvmField
    var saveCount: Int = 0
    @JvmField
    var isEdited: Boolean = false
    @JvmField
    var isLiked: Boolean = false
    @JvmField
    var isSaved: Boolean = false
    @JvmField
    var isShared: Boolean = false
    @JvmField
    var isFollowing: Boolean = false

    enum class Visibility {
        PUBLIC, FRIENDS, PRIVATE
    }

    // Getters & Setters
    @JvmField
    var visibility: Visibility? = Visibility.PUBLIC

    override val contentType: Content.Type?
        get() = Type.POST

    override val deletedContentMessage: String?
        get() = "Bài viết này không còn tồn tại."

    override val displayTitle: String?
        get() = super.displayTitle

    fun toggleSave() {
        this.isSaved = !this.isSaved
        if (this.isSaved) {
            this.saveCount++
        } else if (this.saveCount > 0) {
            this.saveCount--
        }
    }

    override fun equals(o: Any?): Boolean {
        if (this === o) return true
        if (o !is Post) return false
        val post = o
        return id == post.id
    }

    override fun hashCode(): Int {
        return Objects.hash(id)
    }

    var postId: String?
        // Alias methods for compatibility
        get() = id
        set(value) {
            id = value
        }

    var timestamp: Long
        get() = createdAt
        set(value) {
            createdAt = value
        }

    var rating: Float = 0f

    fun toggleLike() {
        this.isLiked = !this.isLiked
        if (this.isLiked) this.likeCount++
        else this.likeCount--
    }

    fun toggleShare() {
        this.isShared = !this.isShared
        if (this.isShared) {
            this.shareCount++
        } else if (this.shareCount > 0) {
            this.shareCount--
        }
    }

    override var videoUrl: String? = null
        get() = field ?: super.videoUrl
}
