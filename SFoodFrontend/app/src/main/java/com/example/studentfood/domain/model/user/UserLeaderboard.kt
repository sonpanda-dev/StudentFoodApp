package com.example.studentfood.domain.model.user

import com.example.studentfood.domain.model.common.LeaderboardItem
import kotlin.math.max

class UserLeaderboard : LeaderboardItem {
    @JvmField
    var userId: String? = null
    override var title: String? = null
    override var imageUrl: String? = null
    @JvmField
    var university: String? = null
    override var rank: Int = 0
    override var score: Double = 0.0
    @JvmField
    var reviewCount: Int = 0 // Tổng review
    @JvmField
    var weeklyReviewCount: Int = 0 // Số bài review viết trong tuần
    @JvmField
    var averageReviewRating: Float = 0f // Điểm rating trung bình của review
    @JvmField
    var likeCount: Int = 0
    @JvmField
    var approvedPhotoCount: Int = 0
    @JvmField
    var checkInCount: Int = 0
    @JvmField
    var streak: Int = 0

    // Nâng cấp: Hiển thị thông tin sinh viên phong phú trên bảng xếp hạng Home
    @JvmField
    var featuredReview: String? = null // Review nổi bật của người dùng
    @JvmField
    var featuredPost: String? = null // Post / bài viết nổi bật của người dùng
    @JvmField
    var featuredPlace: String? = null // Quán quen / địa điểm nổi bật

    constructor()

    @JvmOverloads
    constructor(
        userId: String?, userName: String?, university: String?, avatarUrl: String?, rank: Int,
        reviewCount: Int, likeCount: Int, approvedPhotoCount: Int,
        checkInCount: Int, streak: Int,
        featuredReview: String? = "", featuredPost: String? = "", featuredPlace: String? = ""
    ) : this(
        userId,
        userName,
        university,
        avatarUrl,
        rank,
        reviewCount,
        max(1, reviewCount / 4),
        4.8f,
        likeCount,
        approvedPhotoCount,
        checkInCount,
        streak,
        featuredReview,
        featuredPost,
        featuredPlace
    )

    constructor(
        userId: String?, userName: String?, university: String?, avatarUrl: String?, rank: Int,
        reviewCount: Int, weeklyReviewCount: Int, averageReviewRating: Float,
        likeCount: Int, approvedPhotoCount: Int, checkInCount: Int, streak: Int,
        featuredReview: String?, featuredPost: String?, featuredPlace: String?
    ) {
        this.userId = userId
        this.title = userName
        this.university = university
        this.imageUrl = avatarUrl
        this.rank = rank
        this.reviewCount = reviewCount
        this.weeklyReviewCount = weeklyReviewCount
        this.averageReviewRating = averageReviewRating
        this.likeCount = likeCount
        this.approvedPhotoCount = approvedPhotoCount
        this.checkInCount = checkInCount
        this.streak = streak
        this.featuredReview = featuredReview
        this.featuredPost = featuredPost
        this.featuredPlace = featuredPlace
        this.score = calculateScore()
    }

    // Tiêu chí đánh giá User: Điểm review trong tuần
    // Điểm review = (Số bài review trong tuần × 20) + (Rating trung bình bài review × 10)
    private fun calculateScore(): Double {
        return (weeklyReviewCount * 20.0) + (averageReviewRating * 10.0)
    }

    override val id: String?
        get() = if (userId != null) userId else ""

    override val isRestaurant: Boolean
        get() = false

    override val itemType: Int
        get() = LeaderboardItem.Companion.TYPE_USER

    // Java-friendly aliases
    fun getUserName(): String? = title
    fun setUserName(userName: String?) { this.title = userName }
    fun getAvatarUrl(): String? = imageUrl
    fun setAvatarUrl(avatarUrl: String?) { this.imageUrl = avatarUrl }
}
