package com.example.studentfood.domain.model.place

import com.example.studentfood.domain.model.common.LeaderboardItem
import kotlin.math.max

class PlaceLeaderboard : LeaderboardItem {
    @JvmField
    var restaurantId: String? = null
    override var title: String? = null
    override var imageUrl: String? = null
    override var rank: Int = 0
    override var score: Double = 0.0
    @JvmField
    var averageRating: Double = 0.0 // Điểm rate (thang 5 sao)
    @JvmField
    var reviewCount: Int = 0 // Tổng review
    @JvmField
    var weeklyReviewCount: Int = 0 // Số lượng review trong tuần
    @JvmField
    var favoriteCount: Int = 0
    @JvmField
    var viewCount: Int = 0
    @JvmField
    var universityNearby: String? = null
    @JvmField
    var distanceDisplay: String? = null // Khoảng cách cụ thể (VD: "Cách 350m", "Cách 1.2km")
    @JvmField
    var universityId: String? = null // Mã trường (VD: "UTC", "HUST", "VNU", "NEU", "FTU") để lọc
    @JvmField
    var address: String? = null

    constructor()

    constructor(
        restaurantId: String?, restaurantName: String?, imageUrl: String?, rank: Int,
        averageRating: Double, reviewCount: Int, favoriteCount: Int, viewCount: Int
    ) : this(
        restaurantId,
        restaurantName,
        imageUrl,
        rank,
        averageRating,
        reviewCount,
        max(1, reviewCount / 5),
        favoriteCount,
        viewCount,
        "Gần trường đại học",
        ""
    )

    constructor(
        restaurantId: String?, restaurantName: String?, imageUrl: String?, rank: Int,
        averageRating: Double, reviewCount: Int, favoriteCount: Int, viewCount: Int,
        universityNearby: String?, address: String?
    ) : this(
        restaurantId,
        restaurantName,
        imageUrl,
        rank,
        averageRating,
        reviewCount,
        max(1, reviewCount / 5),
        favoriteCount,
        viewCount,
        universityNearby,
        address
    )

    constructor(
        restaurantId: String?, restaurantName: String?, imageUrl: String?, rank: Int,
        averageRating: Double, reviewCount: Int, weeklyReviewCount: Int,
        favoriteCount: Int, viewCount: Int,
        universityNearby: String?, address: String?
    ) : this(
        restaurantId, restaurantName, imageUrl, rank, averageRating, reviewCount, weeklyReviewCount,
        favoriteCount, viewCount, universityNearby, "", "", address
    )

    constructor(
        restaurantId: String?, restaurantName: String?, imageUrl: String?, rank: Int,
        averageRating: Double, reviewCount: Int, weeklyReviewCount: Int,
        favoriteCount: Int, viewCount: Int,
        universityNearby: String?, distanceDisplay: String?, universityId: String?, address: String?
    ) {
        this.restaurantId = restaurantId
        this.title = restaurantName
        this.imageUrl = imageUrl
        this.rank = rank
        this.averageRating = averageRating
        this.reviewCount = reviewCount
        this.weeklyReviewCount = weeklyReviewCount
        this.favoriteCount = favoriteCount
        this.viewCount = viewCount
        this.universityNearby = universityNearby
        this.distanceDisplay = distanceDisplay
        this.universityId = universityId
        this.address = address
        this.score = calculateScore()
    }

    // Tiêu chí đánh giá Quán ăn (Place) theo tuần: Lượng review và Điểm Rate
    // Điểm = (Rate trung bình × 20.0) + (Lượng review tuần × 5.0)
    private fun calculateScore(): Double {
        return (averageRating * 20.0) + (weeklyReviewCount * 5.0)
    }

    val universityNearbyWithDistance: String?
        /**
         * Trả về định dạng: "Gần ĐH GTVT (UTC) • Cách 350m"
         */
        get() {
            if (universityNearby == null || universityNearby!!.isEmpty()) {
                return if (distanceDisplay != null) distanceDisplay else ""
            }
            if (distanceDisplay != null && !distanceDisplay!!.trim { it <= ' ' }.isEmpty()) {
                return universityNearby + " • " + distanceDisplay!!.trim { it <= ' ' }
            }
            return universityNearby
        }

    override val id: String?
        get() = if (restaurantId != null) restaurantId else ""

    override val isRestaurant: Boolean
        get() = true

    override val itemType: Int
        get() = LeaderboardItem.Companion.TYPE_PLACE

    // Java-friendly aliases
    fun getRestaurantName(): String? = title
    fun setRestaurantName(restaurantName: String?) { this.title = restaurantName }
}
