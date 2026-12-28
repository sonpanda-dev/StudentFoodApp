package com.example.studentfood.domain.model.place

import com.example.studentfood.domain.model.common.Image
import java.io.Serializable
import java.util.Locale
import kotlin.math.max

/**
 * Model Review: Đánh giá của người dùng cho Place / MenuItem / Post.
 */
class Review : Serializable {
    enum class TargetType {
        PLACE,
        MENU_ITEM,
        POST;

        companion object {
            @JvmStatic
            fun fromString(value: String?): TargetType {
                if (value == null) return TargetType.PLACE
                when (value.trim { it <= ' ' }.uppercase(Locale.getDefault())) {
                    "MENU", "MENU_ITEM" -> return TargetType.MENU_ITEM
                    "POST" -> return TargetType.POST
                    "PLACE" -> return TargetType.PLACE
                    else -> return TargetType.PLACE
                }
            }
        }
    }

    @JvmField
    var reviewId: String? = null
    @JvmField
    var userId: String? = null
    @JvmField
    var authorName: String? = null
    @JvmField
    var authorAvatar: String? = null
    @JvmField
    var title: String? = null
    @JvmField
    var reviewText: String? = null
    @JvmField
    var timestamp: Long
    @JvmField
    var updatedAt: Long

    @JvmField
    var targetId: String? = null
    @JvmField
    var targetType: TargetType? = TargetType.PLACE
    @JvmField
    var rating: Float = 0f
    @JvmField
    var tasteRating: Float? = null
    @JvmField
    var portionRating: Float? = null
    @JvmField
    var hygieneRating: Float? = null
    @JvmField
    var priceRating: Float? = null
    @JvmField
    var spaceRating: Float? = null
    @JvmField
    var serviceRating: Float? = null
    @JvmField
    var spentAmount: Long? = null
    @JvmField
    var orderedItems: MutableList<String>? = null
    @JvmField
    var diningMode: String? = null
    @JvmField
    var visitTimeSlot: String? = null
    @JvmField
    var visitedAt: String? = null
    @JvmField
    var authorUniversity: String? = null
    @JvmField
    var authorBadge: String? = null
    @JvmField
    var isVerifiedCheckin: Boolean = false
    @JvmField
    var helpfulCount: Int = 0
    @JvmField
    var isHelpful: Boolean = false
    @JvmField
    var trustScore: Int = 0
    @JvmField
    var trustLevel: String? = null
    @JvmField
    var trustBadges: MutableList<String>? = null
    @JvmField
    var reportCount: Int = 0
    @JvmField
    var isReportedByMe: Boolean = false
    @JvmField
    var ownerReply: String? = null
    var ownerReplyTime: Long = 0
    @JvmField
    var likeCount: Int = 0
    @JvmField
    var dislikeCount: Int = 0
    @JvmField
    var commentCount: Int = 0
    @JvmField
    var saveCount: Int = 0
    @JvmField
    var shareCount: Int = 0
    var isEdited: Boolean = false
    var isLiked: Boolean = false
    var isSaved: Boolean = false
    var isShared: Boolean = false
    @JvmField
    var tag: String? = null
    @JvmField
    var placeName: String? = null
    @JvmField
    var placeAddress: String? = null
    @JvmField
    var images: MutableList<Image?>? = null

    init {
        val now = System.currentTimeMillis()
        this.timestamp = now
        this.updatedAt = now
    }

    val targetTypeString: String?
        get() = if (targetType != null) targetType!!.name else null

    // Java-friendly accessors (properties are @JvmField so no accessors are generated)
    fun getReviewId(): String? = reviewId
    fun setReviewId(reviewId: String?) { this.reviewId = reviewId }
    fun getAuthorName(): String? = authorName
    fun setAuthorName(authorName: String?) { this.authorName = authorName }
    fun getAuthorAvatar(): String? = authorAvatar
    fun setAuthorAvatar(authorAvatar: String?) { this.authorAvatar = authorAvatar }
    fun getReviewText(): String? = reviewText
    fun setReviewText(reviewText: String?) { this.reviewText = reviewText }
    fun getTimestamp(): Long = timestamp
    fun setTimestamp(timestamp: Long) { this.timestamp = timestamp }
    fun getReplyTimestamp(): Long = ownerReplyTime
    fun setReplyTimestamp(ownerReplyTime: Long) { this.ownerReplyTime = ownerReplyTime }
    fun getImages(): MutableList<Image?>? = images
    fun setImages(images: MutableList<Image?>?) { this.images = images }

    fun toggleLike() {
        this.isLiked = !this.isLiked
        likeCount = max(0, likeCount + (if (this.isLiked) 1 else -1))
    }

    fun toggleShare() {
        this.isShared = !this.isShared
        shareCount = max(0, shareCount + (if (this.isShared) 1 else -1))
    }

    fun toggleSave() {
        this.isSaved = !this.isSaved
        saveCount = max(0, saveCount + (if (this.isSaved) 1 else -1))
    }

    fun toggleHelpful() {
        this.isHelpful = !this.isHelpful
        helpfulCount = max(0, helpfulCount + (if (this.isHelpful) 1 else -1))
    }

    val displayTitle: String
        get() {
            if (title != null && !title!!.trim { it <= ' ' }.isEmpty()) {
                return title!!.trim { it <= ' ' }
            }
            if (this.reviewText != null && !reviewText!!.trim { it <= ' ' }.isEmpty()) {
                val plain = reviewText!!.trim { it <= ' ' }
                return if (plain.length > 60) plain.substring(0, 60) + "..." else plain
            }
            return ""
        }

    val imageUrls: MutableList<String?>
        get() {
            val urls: MutableList<String?> =
                ArrayList<String?>()
            if (images != null) {
                for (img in images) {
                    if (img != null && img.getImageValue() != null && !img.getImageValue()!!
                            .trim { it <= ' ' }.isEmpty()
                    ) {
                        urls.add(img.getImageValue())
                    }
                }
            }
            return urls
        }

    val videoUrl: String?
        get() {
            if (images != null) {
                for (img in images) {
                    if (img != null && img.isVideo && img.getImageValue() != null) {
                        return img.getImageValue()
                    }
                }
            }
            return null
        }
}
