package com.example.studentfood.feature.admin.community

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.data.remote.datasource.AdminRemoteDataSource
import com.example.studentfood.feature.admin.common.AdminFormatters
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class AdminCommunityViewModel @Inject constructor(
    private val adminRemoteDataSource: AdminRemoteDataSource
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminCommunityUiState())
    val uiState: StateFlow<AdminCommunityUiState> = _uiState.asStateFlow()

    init {
        refreshAll(isRefresh = false)
    }

    fun refreshAll(isRefresh: Boolean = true) {
        if (isRefresh) {
            _uiState.update { it.copy(isRefreshing = true, errorMessage = null) }
        }
        loadOverview()
        loadTab(_uiState.value.selectedTab, isRefresh = isRefresh)
    }

    fun selectTab(tab: AdminCommunityTab) {
        if (_uiState.value.selectedTab == tab) return
        _uiState.update { it.copy(selectedTab = tab, errorMessage = null) }
        loadTab(tab, isRefresh = false)
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        val tab = _uiState.value.selectedTab
        if (tab != AdminCommunityTab.REPORTS) {
            loadTab(tab, isRefresh = false)
        }
    }

    fun selectPostStatusFilter(status: String) {
        if (_uiState.value.postStatusFilter == status) return
        _uiState.update { it.copy(postStatusFilter = status) }
        loadPosts(isRefresh = false)
    }

    fun selectPostMediaFilter(media: String) {
        if (_uiState.value.postMediaFilter == media) return
        _uiState.update { it.copy(postMediaFilter = media) }
        loadPosts(isRefresh = false)
    }

    fun selectCommentStatusFilter(status: String) {
        if (_uiState.value.commentStatusFilter == status) return
        _uiState.update { it.copy(commentStatusFilter = status) }
        loadComments(isRefresh = false)
    }

    fun selectCommentTargetFilter(target: String) {
        if (_uiState.value.commentTargetFilter == target) return
        _uiState.update { it.copy(commentTargetFilter = target) }
        loadComments(isRefresh = false)
    }

    fun selectSquadStatusFilter(status: String) {
        if (_uiState.value.squadStatusFilter == status) return
        _uiState.update { it.copy(squadStatusFilter = status) }
        loadSquads(isRefresh = false)
    }

    fun selectBuddyStatusFilter(status: String) {
        if (_uiState.value.buddyStatusFilter == status) return
        _uiState.update { it.copy(buddyStatusFilter = status) }
        loadFoodBuddies(isRefresh = false)
    }

    fun selectReportStatusFilter(status: String) {
        if (_uiState.value.reportStatusFilter == status) return
        _uiState.update { it.copy(reportStatusFilter = status) }
        loadReports(isRefresh = false)
    }

    fun selectReportTargetFilter(target: String) {
        if (_uiState.value.reportTargetFilter == target) return
        _uiState.update { it.copy(reportTargetFilter = target) }
        loadReports(isRefresh = false)
    }

    fun loadTab(tab: AdminCommunityTab, isRefresh: Boolean = false) {
        when (tab) {
            AdminCommunityTab.POSTS -> loadPosts(isRefresh)
            AdminCommunityTab.COMMENTS -> loadComments(isRefresh)
            AdminCommunityTab.SQUADS -> loadSquads(isRefresh)
            AdminCommunityTab.FOOD_BUDDIES -> loadFoodBuddies(isRefresh)
            AdminCommunityTab.REPORTS -> loadReports(isRefresh)
        }
    }

    fun loadOverview() {
        viewModelScope.launch {
            try {
                val map = withContext(Dispatchers.IO) {
                    adminRemoteDataSource.getCommunityOverview().await()
                }
                _uiState.update {
                    it.copy(
                        overview = AdminCommunityOverview(
                            totalPosts = intVal(map["totalPosts"]),
                            activePosts = intVal(map["activePosts"]),
                            hiddenPosts = intVal(map["hiddenPosts"]),
                            videoPosts = intVal(map["videoPosts"]),
                            totalComments = intVal(map["totalComments"]),
                            activeComments = intVal(map["activeComments"]),
                            hiddenComments = intVal(map["hiddenComments"]),
                            totalSquads = intVal(map["totalSquads"]),
                            activeSquads = intVal(map["activeSquads"]),
                            hiddenSquads = intVal(map["hiddenSquads"]),
                            totalFoodBuddies = intVal(map["totalFoodBuddies"]),
                            activeFoodBuddies = intVal(map["activeFoodBuddies"]),
                            pendingCommunityReports = intVal(map["pendingCommunityReports"])
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // keep previous overview silently
            }
        }
    }

    fun loadPosts(isRefresh: Boolean = false) {
        val state = _uiState.value
        val query = state.searchQuery.trim().takeIf { it.isNotEmpty() }
        _uiState.update {
            it.copy(
                isLoadingPosts = !isRefresh && it.posts.isEmpty(),
                isRefreshing = isRefresh,
                errorMessage = null
            )
        }
        viewModelScope.launch {
            try {
                val items = withContext(Dispatchers.IO) {
                    val page = adminRemoteDataSource.getCommunityPosts(
                        query,
                        state.postStatusFilter,
                        state.postMediaFilter,
                        0,
                        60
                    ).await()
                    page.content.orEmpty().mapNotNull { mapPost(it) }
                }
                _uiState.update {
                    it.copy(
                        posts = items,
                        isLoadingPosts = false,
                        isRefreshing = false,
                        errorMessage = null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingPosts = false,
                        isRefreshing = false,
                        errorMessage = "Không thể tải danh sách bài viết: ${e.message}"
                    )
                }
            }
        }
    }

    fun loadComments(isRefresh: Boolean = false) {
        val state = _uiState.value
        val query = state.searchQuery.trim().takeIf { it.isNotEmpty() }
        _uiState.update {
            it.copy(
                isLoadingComments = !isRefresh && it.comments.isEmpty(),
                isRefreshing = isRefresh,
                errorMessage = null
            )
        }
        viewModelScope.launch {
            try {
                val items = withContext(Dispatchers.IO) {
                    val page = adminRemoteDataSource.getCommunityComments(
                        query,
                        state.commentStatusFilter,
                        state.commentTargetFilter,
                        0,
                        60
                    ).await()
                    page.content.orEmpty().mapNotNull { mapComment(it) }
                }
                _uiState.update {
                    it.copy(
                        comments = items,
                        isLoadingComments = false,
                        isRefreshing = false,
                        errorMessage = null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingComments = false,
                        isRefreshing = false,
                        errorMessage = "Không thể tải danh sách bình luận: ${e.message}"
                    )
                }
            }
        }
    }

    fun loadSquads(isRefresh: Boolean = false) {
        val state = _uiState.value
        val query = state.searchQuery.trim().takeIf { it.isNotEmpty() }
        _uiState.update {
            it.copy(
                isLoadingSquads = !isRefresh && it.squads.isEmpty(),
                isRefreshing = isRefresh,
                errorMessage = null
            )
        }
        viewModelScope.launch {
            try {
                val items = withContext(Dispatchers.IO) {
                    val page = adminRemoteDataSource.getCommunitySquads(query, state.squadStatusFilter, 0, 60).await()
                    page.content.orEmpty().mapNotNull { mapSquad(it) }
                }
                _uiState.update {
                    it.copy(
                        squads = items,
                        isLoadingSquads = false,
                        isRefreshing = false,
                        errorMessage = null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingSquads = false,
                        isRefreshing = false,
                        errorMessage = "Không thể tải danh sách hội nhóm: ${e.message}"
                    )
                }
            }
        }
    }

    fun loadFoodBuddies(isRefresh: Boolean = false) {
        val state = _uiState.value
        val query = state.searchQuery.trim().takeIf { it.isNotEmpty() }
        _uiState.update {
            it.copy(
                isLoadingBuddies = !isRefresh && it.foodBuddies.isEmpty(),
                isRefreshing = isRefresh,
                errorMessage = null
            )
        }
        viewModelScope.launch {
            try {
                val items = withContext(Dispatchers.IO) {
                    val page = adminRemoteDataSource.getCommunityFoodBuddies(query, state.buddyStatusFilter, 0, 60).await()
                    page.content.orEmpty().mapNotNull { mapFoodBuddy(it) }
                }
                _uiState.update {
                    it.copy(
                        foodBuddies = items,
                        isLoadingBuddies = false,
                        isRefreshing = false,
                        errorMessage = null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingBuddies = false,
                        isRefreshing = false,
                        errorMessage = "Không thể tải tin tìm bạn ăn: ${e.message}"
                    )
                }
            }
        }
    }

    fun loadReports(isRefresh: Boolean = false) {
        val state = _uiState.value
        _uiState.update {
            it.copy(
                isLoadingReports = !isRefresh && it.reports.isEmpty(),
                isRefreshing = isRefresh,
                errorMessage = null
            )
        }
        viewModelScope.launch {
            try {
                val items = withContext(Dispatchers.IO) {
                    val page = adminRemoteDataSource.getCommunityReports(
                        state.reportStatusFilter,
                        state.reportTargetFilter,
                        0,
                        60
                    ).await()
                    page.content.orEmpty().mapNotNull { mapReport(it) }
                }
                _uiState.update {
                    it.copy(
                        reports = items,
                        isLoadingReports = false,
                        isRefreshing = false,
                        errorMessage = null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingReports = false,
                        isRefreshing = false,
                        errorMessage = "Không thể tải báo cáo cộng đồng: ${e.message}"
                    )
                }
            }
        }
    }

    // =========================================================================
    // MODERATION ACTIONS
    // =========================================================================

    fun togglePostVisibility(post: AdminCommunityPostItem, active: Boolean, reason: String? = null) {
        val key = "post_${post.postId}"
        _uiState.update { it.copy(processingKey = key) }
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    adminRemoteDataSource.updateCommunityPostStatus(post.postId, active, reason).await()
                }
                _uiState.update {
                    it.copy(
                        processingKey = null,
                        toastMessage = if (active) "Đã khôi phục bài viết" else "Đã ẩn bài viết vi phạm"
                    )
                }
                loadOverview()
                loadPosts(isRefresh = true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        processingKey = null,
                        toastMessage = "Thao tác thất bại: ${e.message}"
                    )
                }
            }
        }
    }

    fun deletePostPermanently(post: AdminCommunityPostItem) {
        val key = "post_${post.postId}"
        _uiState.update { it.copy(processingKey = key) }
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    adminRemoteDataSource.deleteCommunityPost(post.postId).await()
                }
                _uiState.update {
                    it.copy(
                        processingKey = null,
                        toastMessage = "Đã xóa vĩnh viễn bài viết"
                    )
                }
                loadOverview()
                loadPosts(isRefresh = true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        processingKey = null,
                        toastMessage = "Xóa bài viết thất bại: ${e.message}"
                    )
                }
            }
        }
    }

    fun toggleCommentVisibility(comment: AdminCommunityCommentItem, deleted: Boolean, reason: String? = null) {
        val key = "comment_${comment.commentId}"
        _uiState.update { it.copy(processingKey = key) }
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    adminRemoteDataSource.updateCommunityCommentStatus(comment.commentId, deleted, reason).await()
                }
                _uiState.update {
                    it.copy(
                        processingKey = null,
                        toastMessage = if (deleted) "Đã ẩn bình luận" else "Đã khôi phục bình luận"
                    )
                }
                loadOverview()
                loadComments(isRefresh = true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        processingKey = null,
                        toastMessage = "Thao tác thất bại: ${e.message}"
                    )
                }
            }
        }
    }

    fun toggleSquadStatus(squad: AdminCommunitySquadItem, active: Boolean, reason: String? = null) {
        val key = "squad_${squad.squadId}"
        _uiState.update { it.copy(processingKey = key) }
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    adminRemoteDataSource.updateCommunitySquadStatus(squad.squadId, active, reason).await()
                }
                _uiState.update {
                    it.copy(
                        processingKey = null,
                        toastMessage = if (active) "Đã kích hoạt lại hội nhóm" else "Đã tạm khóa hội nhóm"
                    )
                }
                loadOverview()
                loadSquads(isRefresh = true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        processingKey = null,
                        toastMessage = "Cập nhật thất bại: ${e.message}"
                    )
                }
            }
        }
    }

    fun updateFoodBuddyStatus(buddy: AdminCommunityFoodBuddyItem, newStatus: String, reason: String? = null) {
        val key = "buddy_${buddy.requestId}"
        _uiState.update { it.copy(processingKey = key) }
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    adminRemoteDataSource.updateCommunityFoodBuddyStatus(buddy.requestId, newStatus, reason).await()
                }
                _uiState.update {
                    it.copy(
                        processingKey = null,
                        toastMessage = if (newStatus == "EXPIRED") "Đã đóng tin tìm bạn ăn" else "Đã mở lại tin tìm bạn ăn"
                    )
                }
                loadOverview()
                loadFoodBuddies(isRefresh = true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        processingKey = null,
                        toastMessage = "Cập nhật thất bại: ${e.message}"
                    )
                }
            }
        }
    }

    fun deleteFoodBuddy(buddy: AdminCommunityFoodBuddyItem) {
        val key = "buddy_${buddy.requestId}"
        _uiState.update { it.copy(processingKey = key) }
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    adminRemoteDataSource.deleteCommunityFoodBuddy(buddy.requestId).await()
                }
                _uiState.update {
                    it.copy(
                        processingKey = null,
                        toastMessage = "Đã xóa tin tìm bạn ăn"
                    )
                }
                loadOverview()
                loadFoodBuddies(isRefresh = true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        processingKey = null,
                        toastMessage = "Xóa thất bại: ${e.message}"
                    )
                }
            }
        }
    }

    fun resolveCommunityReport(
        report: AdminCommunityReportItem,
        action: String, // RESOLVED or REJECTED
        resolutionAction: String, // CONTENT_HIDDEN, USER_WARNED, INFO_IGNORED
        adminNote: String
    ) {
        val key = "report_${report.reportId}"
        _uiState.update { it.copy(processingKey = key) }
        val body = hashMapOf<String, Any>(
            "action" to action,
            "resolutionAction" to resolutionAction,
            "adminNote" to adminNote
        )
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    adminRemoteDataSource.resolveReport(report.reportId.toString(), body).await()
                }
                _uiState.update {
                    it.copy(
                        processingKey = null,
                        toastMessage = if (action == "RESOLVED") "Đã xử lý báo cáo vi phạm" else "Đã bác bỏ báo cáo"
                    )
                }
                loadOverview()
                loadReports(isRefresh = true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        processingKey = null,
                        toastMessage = "Xử lý báo cáo thất bại: ${e.message}"
                    )
                }
            }
        }
    }

    fun consumeToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    // =========================================================================
    // MAPPERS
    // =========================================================================

    private fun mapPost(m: Map<String, Any?>?): AdminCommunityPostItem? {
        if (m == null) return null
        val postId = str(m["postId"]) ?: return null
        val images = parseStringList(m["images"])
        val videoUrl = str(m["videoUrl"])
        val isVideo = (m["isVideo"] as? Boolean) ?: !videoUrl.isNullOrBlank()
        return AdminCommunityPostItem(
            postId = postId,
            userId = str(m["userId"]),
            authorName = str(m["authorName"]) ?: "Ẩn danh",
            authorUsername = str(m["authorUsername"]),
            authorAvatar = str(m["authorAvatar"]),
            authorRole = str(m["authorRole"])?.uppercase(Locale.ROOT) ?: "STUDENT",
            title = str(m["title"]),
            content = str(m["content"]).orEmpty(),
            images = images,
            videoUrl = videoUrl,
            isVideo = isVideo,
            placeId = str(m["placeId"]),
            placeName = str(m["placeName"]),
            universityName = str(m["universityName"]),
            likeCount = intVal(m["likeCount"]),
            commentCount = intVal(m["commentCount"]),
            shareCount = intVal(m["shareCount"]),
            isActive = (m["isActive"] as? Boolean) ?: !str(m["status"]).equals("HIDDEN", ignoreCase = true),
            reportCount = intVal(m["reportCount"]),
            createdAt = AdminFormatters.parseTimestamp(m["createdAt"])
        )
    }

    private fun mapComment(m: Map<String, Any?>?): AdminCommunityCommentItem? {
        if (m == null) return null
        val commentId = str(m["commentId"]) ?: return null
        return AdminCommunityCommentItem(
            commentId = commentId,
            targetId = str(m["targetId"]).orEmpty(),
            targetType = str(m["targetType"])?.uppercase(Locale.ROOT) ?: "POST",
            targetPreview = str(m["targetPreview"]),
            userId = str(m["userId"]),
            authorName = str(m["authorName"]) ?: "Ẩn danh",
            authorAvatar = str(m["authorAvatar"]),
            content = str(m["content"]).orEmpty(),
            depth = intVal(m["depth"]),
            likeCount = intVal(m["likeCount"]),
            isDeleted = (m["deleted"] as? Boolean) ?: str(m["status"]).equals("HIDDEN", ignoreCase = true),
            reportCount = intVal(m["reportCount"]),
            createdAt = AdminFormatters.parseTimestamp(m["createdAt"])
        )
    }

    private fun mapSquad(m: Map<String, Any?>?): AdminCommunitySquadItem? {
        if (m == null) return null
        val squadId = str(m["squadId"]) ?: return null
        return AdminCommunitySquadItem(
            squadId = squadId,
            name = str(m["name"]) ?: "Hội nhóm",
            description = str(m["description"]),
            avatarIcon = str(m["avatarIcon"]) ?: "🍲",
            creatorId = str(m["creatorId"]),
            creatorName = str(m["creatorName"]) ?: "Ẩn danh",
            universityName = str(m["universityName"]),
            memberCount = intVal(m["memberCount"]),
            isActive = (m["isActive"] as? Boolean) ?: !str(m["status"]).equals("HIDDEN", ignoreCase = true),
            createdAt = AdminFormatters.parseTimestamp(m["createdAt"])
        )
    }

    private fun mapFoodBuddy(m: Map<String, Any?>?): AdminCommunityFoodBuddyItem? {
        if (m == null) return null
        val requestId = str(m["requestId"]) ?: return null
        return AdminCommunityFoodBuddyItem(
            requestId = requestId,
            userId = str(m["userId"]),
            authorName = str(m["authorName"]) ?: "Ẩn danh",
            authorAvatar = str(m["authorAvatar"]),
            universityName = str(m["universityName"]),
            mealType = str(m["mealType"])?.uppercase(Locale.ROOT) ?: "LUNCH",
            message = str(m["message"]).orEmpty(),
            location = str(m["location"]),
            status = str(m["status"])?.uppercase(Locale.ROOT) ?: "FINDING",
            interestedCount = intVal(m["interestedCount"]),
            createdAt = AdminFormatters.parseTimestamp(m["createdAt"])
        )
    }

    private fun mapReport(m: Map<String, Any?>?): AdminCommunityReportItem? {
        if (m == null) return null
        val reportId = (m["reportId"] as? Number)?.toLong() ?: return null
        return AdminCommunityReportItem(
            reportId = reportId,
            targetType = str(m["targetType"])?.uppercase(Locale.ROOT) ?: "POST",
            targetId = str(m["targetId"]).orEmpty(),
            targetName = str(m["targetName"]),
            targetPreview = str(m["targetPreview"]),
            reportedByUserId = str(m["reportedByUserId"]),
            reporterName = str(m["reporterName"]),
            reportType = str(m["reportType"])?.uppercase(Locale.ROOT) ?: "OTHER",
            reportTypeCustom = str(m["reportTypeCustom"]),
            description = str(m["description"]),
            evidenceImages = parseStringList(m["evidenceImages"]),
            status = str(m["status"])?.uppercase(Locale.ROOT) ?: "PENDING",
            adminNote = str(m["adminNote"]),
            resolutionAction = str(m["resolutionAction"]),
            createdAt = AdminFormatters.parseTimestamp(m["createdAt"])
        )
    }

    private fun parseStringList(raw: Any?): List<String> = when (raw) {
        is List<*> -> raw.mapNotNull { str(it) }
        is String -> runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { arr.optString(it) }.filter { it.isNotBlank() }
        }.getOrDefault(emptyList())
        else -> emptyList()
    }

    private fun intVal(v: Any?): Int = (v as? Number)?.toInt() ?: 0

    private fun str(v: Any?): String? =
        v?.toString()?.takeIf { it.isNotBlank() && !it.equals("null", ignoreCase = true) }
}
