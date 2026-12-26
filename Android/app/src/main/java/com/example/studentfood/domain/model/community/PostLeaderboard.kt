package com.example.studentfood.domain.model.community

import com.example.studentfood.domain.model.common.LeaderboardItem
import kotlin.math.max

class PostLeaderboard : LeaderboardItem {
    @JvmField
    var postId: String? = null
    @JvmField
    var authorId: String? = null
    override var rank: Int = 0
    @JvmField
    var authorName: String? = null
    override var imageUrl: String? = null
    @JvmField
    var authorUniversity: String? = null
    @JvmField
    var postTitle: String? = null
    @JvmField
    var contentSnippet: String? = null
    @JvmField
    var locationTag: String? = null
    private var likeCount = 0
    private var commentCount = 0
    private var shareCount = 0
    private var saveCount = 0
    override var score: Double = 0.0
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
        postId: String?,
        rank: Int,
        authorName: String?,
        authorAvatar: String?,
        authorUniversity: String?,
        postTitle: String?,
        contentSnippet: String?,
        locationTag: String?,
        likeCount: Int,
        commentCount: Int,
        shareCount: Int = max(1, likeCount / 6),
        saveCount: Int = max(1, likeCount / 5)
    ) {
        this.postId = postId
        this.rank = rank
        this.authorName = authorName
        this.imageUrl = authorAvatar
        this.authorUniversity = authorUniversity
        this.postTitle = postTitle
        this.contentSnippet = contentSnippet
        this.locationTag = locationTag
        this.likeCount = likeCount
        this.commentCount = commentCount
        this.shareCount = shareCount
        this.saveCount = saveCount
        this.score = calculateScore()
    }

    // Tiêu chí đánh giá bài post tuần: Lượng Like, Share, Comment, Save
    // Trọng số: Like x 1 + Comment x 2 + Share x 3 + Save x 3
    private fun calculateScore(): Double {
        return (likeCount * 1.0) + (commentCount * 2.0) + (shareCount * 3.0) + (saveCount * 3.0)
    }

    override val id: String?
        get() = if (postId != null) postId else ""

    override val title: String?
        get() = if (postTitle != null) postTitle else authorName

    override val itemType: Int
        get() = LeaderboardItem.TYPE_POST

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

    fun setAuthorAvatar(authorAvatar: String?) {
        this.imageUrl = authorAvatar
    }

    fun setImageUrls(imageUrls: MutableList<String?>?) {
        this.imageUrls = imageUrls
    }

    val displayTitle: String
        get() {
            if (postTitle != null && !postTitle!!.trim { it <= ' ' }.isEmpty()) {
                return postTitle!!.trim { it <= ' ' }
            }
            return ""
        }
}
