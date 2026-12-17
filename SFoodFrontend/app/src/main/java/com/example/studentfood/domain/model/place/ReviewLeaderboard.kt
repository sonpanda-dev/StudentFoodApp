package com.example.studentfood.domain.model.place

import com.example.studentfood.domain.model.common.LeaderboardItem
import kotlin.math.max

class ReviewLeaderboard : LeaderboardItem {
    @JvmField
    var reviewId: String? = null
    @JvmField
    var reviewerId: String? = null
    override var rank: Int = 0
    override var title: String? = null
    override var imageUrl: String? = null
    @JvmField
    var reviewerUniversity: String? = null
    @JvmField
    var targetPlaceName: String? = null
    @JvmField
    var rating: Float = 0f
    @JvmField
    var reviewContent: String? = null
    @JvmField
    var reviewTitle: String? = null
    private var likeCount = 0
    private var commentCount = 0
    private var shareCount = 0
    private var saveCount = 0
    override var score: Double = 0.0
    private var address: String? = null
    @JvmField
    var imageUrls: MutableList<String?>? = null
    @JvmField
    var isLiked: Boolean = false
    @JvmField
    var isSaved: Boolean = false
    @JvmField
    var isShared: Boolean = false

    constructor()

    @JvmOverloads
    constructor(
        reviewId: String?,
        rank: Int,
        reviewerName: String?,
        reviewerAvatar: String?,
        reviewerUniversity: String?,
        targetPlaceName: String?,
        rating: Float,
        reviewContent: String?,
        likeCount: Int,
        commentCount: Int = max(1, likeCount / 4),
        shareCount: Int = max(1, likeCount / 8),
        saveCount: Int = max(1, likeCount / 6)
    ) {
        this.reviewId = reviewId
        this.rank = rank
        this.title = reviewerName
        this.imageUrl = reviewerAvatar
        this.reviewerUniversity = reviewerUniversity
        this.targetPlaceName = targetPlaceName
        this.rating = rating
        this.reviewContent = reviewContent
        this.likeCount = likeCount
        this.commentCount = commentCount
        this.shareCount = shareCount
        this.saveCount = saveCount
        this.score = calculateScore()
    }

    // Tiêu chí đánh giá bài review tuần: Lượng Like, Share, Comment, Save
    // Trọng số: Like x 1 + Comment x 2 + Share x 3 + Save x 3
    private fun calculateScore(): Double {
        return (likeCount * 1.0) + (commentCount * 2.0) + (shareCount * 3.0) + (saveCount * 3.0)
    }

    override val id: String?
        get() = if (reviewId != null) reviewId else ""

    override val itemType: Int
        get() = LeaderboardItem.Companion.TYPE_REVIEW

    override val isRestaurant: Boolean
        get() = false

    fun getLikeCount(): Int {
        return likeCount
    }

    fun setLikeCount(likeCount: Int) {
        this.likeCount = likeCount
        this.score = calculateScore()
    }

    fun getCommentCount(): Int {
        return commentCount
    }

    fun setCommentCount(commentCount: Int) {
        this.commentCount = commentCount
        this.score = calculateScore()
    }

    fun getShareCount(): Int {
        return shareCount
    }

    fun setShareCount(shareCount: Int) {
        this.shareCount = shareCount
        this.score = calculateScore()
    }

    fun getSaveCount(): Int {
        return saveCount
    }

    fun setSaveCount(saveCount: Int) {
        this.saveCount = saveCount
        this.score = calculateScore()
    }

    fun getAddress(): String {
        return (if (!address.isNullOrEmpty()) address else (if (targetPlaceName != null) targetPlaceName else ""))!!
    }

    fun setAddress(address: String?) {
        this.address = address
    }

    val displayTitle: String
        get() {
            if (reviewTitle != null && !reviewTitle!!.trim { it <= ' ' }.isEmpty()) {
                return reviewTitle!!.trim { it <= ' ' }
            }
            return ""
        }

    // Java-friendly aliases
    fun getReviewerName(): String? = title
    fun setReviewerName(reviewerName: String?) { this.title = reviewerName }
    fun getReviewerAvatar(): String? = imageUrl
    fun setReviewerAvatar(reviewerAvatar: String?) { this.imageUrl = reviewerAvatar }
    fun getImageUrls(): MutableList<String?>? = imageUrls
    fun setImageUrls(imageUrls: MutableList<String?>?) { this.imageUrls = imageUrls }
}
