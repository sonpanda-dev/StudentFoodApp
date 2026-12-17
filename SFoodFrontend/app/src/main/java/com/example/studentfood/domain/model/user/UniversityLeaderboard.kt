package com.example.studentfood.domain.model.user

import com.example.studentfood.domain.model.common.LeaderboardItem
import kotlin.math.max

class UniversityLeaderboard : LeaderboardItem {
    @JvmField
    var universityId: String? = null
    override var rank: Int = 0
    @JvmField
    var universityName: String? = null
    @JvmField
    var shortName: String? = null
    override var imageUrl: String? = null
    @JvmField
    var placeCount: Int = 0
    @JvmField
    var activeStudentCount: Int = 0 // Tổng số sinh viên tham gia
    @JvmField
    var weeklyActiveStudents: Int = 0 // Số sinh viên tham gia/hoạt động trong tuần
    var newStudentsThisWeek: Int = 0 // Số sinh viên mới tuần này
    var postCount: Int = 0 // Số bài đăng tuần này
        get() = if (field > 0) field else max(1, weeklyActiveStudents / 10)
    @JvmField
    var highlightSummary: String? = null
    @JvmField
    var weeklyScore: Double = 0.0
    @JvmField
    var perCapitaScore: Double = 0.0
    @JvmField
    var weeklyReviewCount: Int = 0
    @JvmField
    var weeklyCheckInCount: Int = 0
    @JvmField
    var mvpUserName: String? = null
    @JvmField
    var gapToNextRank: Double = 0.0
    override var score: Double = 0.0

    constructor()

    constructor(
        universityId: String?, rank: Int, universityName: String?,
        shortName: String?, logoUrl: String?, placeCount: Int,
        activeStudentCount: Int, highlightSummary: String?, score: Double
    ) : this(
        universityId, rank, universityName, shortName, logoUrl, placeCount,
        activeStudentCount, activeStudentCount, max(1, activeStudentCount / 10), highlightSummary
    )

    constructor(
        universityId: String?, rank: Int, universityName: String?,
        shortName: String?, logoUrl: String?, placeCount: Int,
        activeStudentCount: Int, weeklyActiveStudents: Int, newStudentsThisWeek: Int,
        highlightSummary: String?
    ) {
        this.universityId = universityId
        this.rank = rank
        this.universityName = universityName
        this.shortName = shortName
        this.imageUrl = logoUrl
        this.placeCount = placeCount
        this.activeStudentCount = activeStudentCount
        this.weeklyActiveStudents = weeklyActiveStudents
        this.newStudentsThisWeek = newStudentsThisWeek
        this.highlightSummary = highlightSummary
        this.score = calculateScore()
    }

    // Tiêu chí đánh giá Trường học: Số lượng sinh viên tham gia app trong tuần
    private fun calculateScore(): Double {
        return weeklyActiveStudents.toDouble()
    }

    override val id: String?
        get() = if (universityId != null) universityId else ""

    override val title: String?
        get() {
            if (shortName != null && !shortName!!.isEmpty()) {
                return universityName + " (" + shortName + ")"
            }
            return universityName
        }

    override val itemType: Int
        get() = LeaderboardItem.Companion.TYPE_UNIVERSITY

    override val isRestaurant: Boolean
        get() = false

    // Java-friendly aliases
    fun getLogoUrl(): String? = imageUrl
    fun setLogoUrl(logoUrl: String?) { this.imageUrl = logoUrl }
}
