package com.example.studentfood.feature.admin.community

enum class AdminCommunityTab(
    val index: Int,
    val label: String,
    val shortLabel: String
) {
    POSTS(0, "Bài viết", "Bài viết"),
    COMMENTS(1, "Bình luận", "Bình luận"),
    SQUADS(2, "Hội nhóm", "Hội nhóm"),
    FOOD_BUDDIES(3, "Tìm bạn ăn", "Tìm bạn"),
    REPORTS(4, "Báo cáo CĐ", "Báo cáo");

    companion object {
        fun fromIndex(index: Int): AdminCommunityTab =
            entries.firstOrNull { it.index == index } ?: POSTS
    }
}

data class AdminCommunityOverview(
    val totalPosts: Int = 0,
    val activePosts: Int = 0,
    val hiddenPosts: Int = 0,
    val videoPosts: Int = 0,
    val totalComments: Int = 0,
    val activeComments: Int = 0,
    val hiddenComments: Int = 0,
    val totalSquads: Int = 0,
    val activeSquads: Int = 0,
    val hiddenSquads: Int = 0,
    val totalFoodBuddies: Int = 0,
    val activeFoodBuddies: Int = 0,
    val pendingCommunityReports: Int = 0
)

data class AdminCommunityPostItem(
    val postId: String,
    val userId: String?,
    val authorName: String,
    val authorUsername: String?,
    val authorAvatar: String?,
    val authorRole: String,
    val title: String?,
    val content: String,
    val images: List<String>,
    val videoUrl: String?,
    val isVideo: Boolean,
    val placeId: String?,
    val placeName: String?,
    val universityName: String?,
    val likeCount: Int,
    val commentCount: Int,
    val shareCount: Int,
    val isActive: Boolean,
    val reportCount: Int,
    val createdAt: Long
)

data class AdminCommunityCommentItem(
    val commentId: String,
    val targetId: String,
    val targetType: String, // POST, REVIEW
    val targetPreview: String?,
    val userId: String?,
    val authorName: String,
    val authorAvatar: String?,
    val content: String,
    val depth: Int,
    val likeCount: Int,
    val isDeleted: Boolean,
    val reportCount: Int,
    val createdAt: Long
)

data class AdminCommunitySquadItem(
    val squadId: String,
    val name: String,
    val description: String?,
    val avatarIcon: String,
    val creatorId: String?,
    val creatorName: String,
    val universityName: String?,
    val memberCount: Int,
    val isActive: Boolean,
    val createdAt: Long
)

data class AdminCommunityFoodBuddyItem(
    val requestId: String,
    val userId: String?,
    val authorName: String,
    val authorAvatar: String?,
    val universityName: String?,
    val mealType: String,
    val message: String,
    val location: String?,
    val status: String, // FINDING, MATCHED, EXPIRED
    val interestedCount: Int,
    val createdAt: Long
)

data class AdminCommunityReportItem(
    val reportId: Long,
    val targetType: String, // POST, COMMENT, REVIEW
    val targetId: String,
    val targetName: String?,
    val targetPreview: String?,
    val reportedByUserId: String?,
    val reporterName: String?,
    val reportType: String,
    val reportTypeCustom: String?,
    val description: String?,
    val evidenceImages: List<String>,
    val status: String, // PENDING, REVIEWING, RESOLVED, REJECTED
    val adminNote: String?,
    val resolutionAction: String?,
    val createdAt: Long
)

data class AdminCommunityUiState(
    val overview: AdminCommunityOverview = AdminCommunityOverview(),
    val selectedTab: AdminCommunityTab = AdminCommunityTab.POSTS,
    val searchQuery: String = "",

    // Filters
    val postStatusFilter: String = "ALL", // ALL, ACTIVE, HIDDEN
    val postMediaFilter: String = "ALL", // ALL, VIDEO, IMAGE, TEXT
    val commentStatusFilter: String = "ALL", // ALL, ACTIVE, HIDDEN
    val commentTargetFilter: String = "ALL", // ALL, POST, REVIEW
    val squadStatusFilter: String = "ALL", // ALL, ACTIVE, HIDDEN
    val buddyStatusFilter: String = "ALL", // ALL, FINDING, MATCHED, EXPIRED
    val reportStatusFilter: String = "PENDING", // PENDING, RESOLVED, REJECTED, ALL
    val reportTargetFilter: String = "ALL", // ALL, POST, COMMENT, REVIEW

    // Raw & filtered lists
    val posts: List<AdminCommunityPostItem> = emptyList(),
    val comments: List<AdminCommunityCommentItem> = emptyList(),
    val squads: List<AdminCommunitySquadItem> = emptyList(),
    val foodBuddies: List<AdminCommunityFoodBuddyItem> = emptyList(),
    val reports: List<AdminCommunityReportItem> = emptyList(),

    // Loading & feedback
    val isLoadingPosts: Boolean = true,
    val isLoadingComments: Boolean = false,
    val isLoadingSquads: Boolean = false,
    val isLoadingBuddies: Boolean = false,
    val isLoadingReports: Boolean = false,
    val isRefreshing: Boolean = false,
    val processingKey: String? = null,
    val errorMessage: String? = null,
    val toastMessage: String? = null
)
