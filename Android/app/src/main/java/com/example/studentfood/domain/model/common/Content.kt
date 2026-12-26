package com.example.studentfood.domain.model.common

import java.io.Serializable

/**
 * Base class cho Post, Review, Comment.
 * Chứa dữ liệu cốt lõi và các trường dùng chung cho UI.
 */
abstract class Content : Serializable {
    enum class Type {
        POST, REVIEW, COMMENT
    }

    // ================== GETTERS & SETTERS ==================
    // ================== PERSISTENCE FIELDS (DB) ==================
    @JvmField
    var id: String? = null
    @JvmField
    var userId: String? = null
    @JvmField
    var title: String? = null
    @JvmField
    var content: String? = null
    @JvmField
    var createdAt: Long // Mapped to COL_REV_TIMESTAMP, COL_POST_DATE, etc.
    @JvmField
    var updatedAt: Long
    @JvmField
    var isDeleted: Boolean

    // ================== UI / JOINED FIELDS (RUNTIME) ==================
    @JvmField
    var userName: String? = null
    @JvmField
    var userAvatar: String? = null
    @JvmField
    var userBadge: String? = null
    var images: MutableList<Image>? = ArrayList()
        set(value) {
            field = value ?: ArrayList()
        }

    init {
        val now = System.currentTimeMillis()
        this.createdAt = now
        this.updatedAt = now
        this.isDeleted = false
    }

    abstract val contentType: Type?

    open val displayTitle: String?
        get() {
            if (title != null && !title!!.trim { it <= ' ' }.isEmpty()) {
                return title!!.trim { it <= ' ' }
            }
            return ""
        }

    val authorName: String?
        get() = this.userName

    val authorAvatar: String?
        get() = this.userAvatar

    val imageUrls: MutableList<String?>
        get() {
            val urls: MutableList<String?> = ArrayList()
            images?.forEach { img ->
                if (img.type != Image.ImageType.VIDEO) {
                    urls.add(img.getImageValue())
                }
            }
            return urls
        }

    open val videoUrl: String?
        get() {
            images?.forEach { img ->
                if (img.type == Image.ImageType.VIDEO) {
                    return img.getImageValue()
                }
            }
            return null
        }

    fun hasVideo(): Boolean {
        return this.videoUrl != null
    }

    fun hasImages(): Boolean {
        return !images.isNullOrEmpty()
    }

    protected abstract val deletedContentMessage: String?
}
