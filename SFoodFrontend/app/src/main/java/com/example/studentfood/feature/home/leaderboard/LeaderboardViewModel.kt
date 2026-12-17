package com.example.studentfood.feature.home.leaderboard

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.core.common.InteractionSyncManager
import com.example.studentfood.domain.model.common.Notification
import com.example.studentfood.domain.model.community.PostLeaderboard
import com.example.studentfood.domain.model.place.ReviewLeaderboard
import com.example.studentfood.domain.repository.common.FavoriteRepository
import com.example.studentfood.domain.repository.common.NotificationRepository
import com.example.studentfood.domain.repository.community.PostRepository
import com.example.studentfood.domain.repository.review.ReviewRepository
import com.example.studentfood.domain.repository.user.UserRepository
import com.example.studentfood.domain.usecase.common.GetLeaderboardUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.asFlow
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class LeaderboardViewModel @Inject constructor(
    private val getLeaderboardUseCase: GetLeaderboardUseCase,
    private val interactionSyncManager: InteractionSyncManager,
    private val reviewRepository: ReviewRepository,
    private val postRepository: PostRepository,
    private val favoriteRepository: FavoriteRepository,
    private val userRepository: UserRepository,
    private val notificationRepository: NotificationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LeaderboardUiState())
    val uiState: StateFlow<LeaderboardUiState> = _uiState.asStateFlow()

    init {
        loadLeaderboard()
        observeInteractionSync()
    }

    fun loadLeaderboard() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                val model = withContext(Dispatchers.IO) {
                    getLeaderboardUseCase.getLeaderboard().await()
                }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        reviews = model?.reviewList.orEmpty().filterNotNull(),
                        posts = model?.postList.orEmpty().filterNotNull(),
                        users = model?.userList.orEmpty().filterNotNull(),
                        allPlaces = model?.restaurantList.orEmpty().filterNotNull(),
                        universities = model?.universityList.orEmpty().filterNotNull(),
                        errorMessage = null,
                        syncVersion = it.syncVersion + 1
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Error loading leaderboard", e)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Không thể tải bảng xếp hạng"
                    )
                }
            }
        }
    }

    fun selectUniversityFilter(code: String) {
        _uiState.update { it.copy(selectedUniversityFilter = code) }
    }

    fun toggleReviewLike(item: ReviewLeaderboard) {
        val nextLiked = !item.isLiked
        val nextCount = (item.getLikeCount() + if (nextLiked) 1 else -1).coerceAtLeast(0)
        item.isLiked = nextLiked
        item.setLikeCount(nextCount)
        bumpSyncVersion()

        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    reviewRepository.toggleLike(item.id, nextLiked).await()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Error toggling review like", e)
            }
        }
        interactionSyncManager.emitReviewLike(item.id, nextLiked, nextCount)

        if (nextLiked) {
            val uid = userRepository.getCurrentUserId()
            if (!uid.isNullOrBlank() && !item.reviewerId.isNullOrBlank() && item.reviewerId != uid) {
                sendNotification(
                    recipientId = item.reviewerId!!,
                    title = "Đánh giá được yêu thích",
                    body = "Có người vừa thích đánh giá của bạn: ${item.displayTitle}",
                    type = Notification.NotificationType.REVIEW,
                    refId = item.id,
                    refType = "REVIEW",
                    actionType = "OPEN_REVIEW"
                )
            }
        }
    }

    fun toggleReviewSave(item: ReviewLeaderboard) {
        val nextSaved = !item.isSaved
        val nextCount = (item.getSaveCount() + if (nextSaved) 1 else -1).coerceAtLeast(0)
        item.isSaved = nextSaved
        item.setSaveCount(nextCount)
        bumpSyncVersion()

        val uid = userRepository.getCurrentUserId()
        if (!uid.isNullOrBlank()) {
            viewModelScope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        favoriteRepository.toggleFavorite(uid, item.id, "REVIEW").await()
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e(TAG, "Error toggling favorite review", e)
                }
            }
        }
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    reviewRepository.toggleSave(item.id, nextSaved).await()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Error saving review", e)
            }
        }
        interactionSyncManager.emitReviewSave(item.id, nextSaved, nextCount)

        if (nextSaved && !uid.isNullOrBlank() && !item.reviewerId.isNullOrBlank() && item.reviewerId != uid) {
            sendNotification(
                recipientId = item.reviewerId!!,
                title = "Đánh giá được lưu",
                body = "Có người vừa lưu đánh giá của bạn: ${item.displayTitle}",
                type = Notification.NotificationType.REVIEW,
                refId = item.id,
                refType = "REVIEW",
                actionType = "OPEN_REVIEW"
            )
        }
    }

    fun onReviewShare(item: ReviewLeaderboard) {
        val nextCount = item.getShareCount() + 1
        item.isShared = true
        item.setShareCount(nextCount)
        bumpSyncVersion()

        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    reviewRepository.increaseShare(item.id).await()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Error sharing review", e)
            }
        }
        interactionSyncManager.emitReviewShare(item.id, true, nextCount)
    }

    fun togglePostLike(item: PostLeaderboard) {
        val nextLiked = !item.isLiked
        val nextCount = (item.getLikeCount() + if (nextLiked) 1 else -1).coerceAtLeast(0)
        item.isLiked = nextLiked
        item.setLikeCount(nextCount)
        bumpSyncVersion()

        val uid = userRepository.getCurrentUserId()
        if (!uid.isNullOrBlank()) {
            viewModelScope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        postRepository.toggleLike(item.id, uid).await()
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e(TAG, "Error liking post", e)
                }
            }
        }
        interactionSyncManager.emitPostLike(item.id, nextLiked, nextCount)

        if (nextLiked && !uid.isNullOrBlank() && !item.authorId.isNullOrBlank() && item.authorId != uid) {
            sendNotification(
                recipientId = item.authorId!!,
                title = "Bài viết được yêu thích",
                body = "Có người vừa thích bài viết của bạn: ${item.displayTitle}",
                type = Notification.NotificationType.POST,
                refId = item.id,
                refType = "POST",
                actionType = "OPEN_POST"
            )
        }
    }

    fun togglePostSave(item: PostLeaderboard) {
        val nextSaved = !item.isSaved
        val nextCount = (item.getSaveCount() + if (nextSaved) 1 else -1).coerceAtLeast(0)
        item.isSaved = nextSaved
        item.setSaveCount(nextCount)
        bumpSyncVersion()

        val uid = userRepository.getCurrentUserId()
        if (!uid.isNullOrBlank()) {
            viewModelScope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        favoriteRepository.toggleFavorite(uid, item.id, "POST").await()
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e(TAG, "Error saving post", e)
                }
            }
        }
        interactionSyncManager.emitPostSave(item.id, nextSaved, nextCount)

        if (nextSaved && !uid.isNullOrBlank() && !item.authorId.isNullOrBlank() && item.authorId != uid) {
            sendNotification(
                recipientId = item.authorId!!,
                title = "Bài viết được lưu",
                body = "Có người vừa lưu bài viết của bạn: ${item.displayTitle}",
                type = Notification.NotificationType.POST,
                refId = item.id,
                refType = "POST",
                actionType = "OPEN_POST"
            )
        }
    }

    fun onPostShare(item: PostLeaderboard) {
        val nextCount = item.getShareCount() + 1
        item.isShared = true
        item.setShareCount(nextCount)
        bumpSyncVersion()

        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    postRepository.updateShareCount(item.id, nextCount).await()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Error updating share count", e)
            }
        }
        interactionSyncManager.emitPostShare(item.id, true, nextCount)
    }

    private fun sendNotification(
        recipientId: String,
        title: String,
        body: String,
        type: Notification.NotificationType,
        refId: String?,
        refType: String,
        actionType: String
    ) {
        val notif = Notification(UUID.randomUUID().toString(), recipientId, title, body, type).apply {
            setRefId(refId)
            setRefType(refType)
            setActionType(actionType)
        }
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    notificationRepository.createNotification(notif).await()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Error creating notif", e)
            }
        }
    }

    private fun observeInteractionSync() {
        viewModelScope.launch {
            try {
                interactionSyncManager.observeInteractions()
                    .asFlow()
                    .collect { event ->
                        if (event == null) return@collect
                        var changed = false
                        when (event.targetType) {
                            InteractionSyncManager.TargetType.REVIEW -> {
                                _uiState.value.reviews.firstOrNull { it.id == event.targetId }?.let { r ->
                                    when (event.actionType) {
                                        InteractionSyncManager.ActionType.LIKE -> {
                                            r.isLiked = event.state; r.setLikeCount(event.newCount)
                                        }
                                        InteractionSyncManager.ActionType.SAVE -> {
                                            r.isSaved = event.state; r.setSaveCount(event.newCount)
                                        }
                                        InteractionSyncManager.ActionType.SHARE -> {
                                            r.isShared = event.state; r.setShareCount(event.newCount)
                                        }
                                        InteractionSyncManager.ActionType.COMMENT -> {
                                            r.setCommentCount(event.newCount)
                                        }
                                        else -> Unit
                                    }
                                    changed = true
                                }
                            }

                            InteractionSyncManager.TargetType.POST -> {
                                _uiState.value.posts.firstOrNull { it.id == event.targetId }?.let { p ->
                                    when (event.actionType) {
                                        InteractionSyncManager.ActionType.LIKE -> {
                                            p.isLiked = event.state; p.setLikeCount(event.newCount)
                                        }
                                        InteractionSyncManager.ActionType.SAVE -> {
                                            p.isSaved = event.state; p.setSaveCount(event.newCount)
                                        }
                                        InteractionSyncManager.ActionType.SHARE -> {
                                            p.isShared = event.state; p.setShareCount(event.newCount)
                                        }
                                        InteractionSyncManager.ActionType.COMMENT -> {
                                            p.setCommentCount(event.newCount)
                                        }
                                        else -> Unit
                                    }
                                    changed = true
                                }
                            }

                            else -> Unit
                        }
                        if (changed) bumpSyncVersion()
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Ignore interaction stream errors
            }
        }
    }

    private fun bumpSyncVersion() {
        _uiState.update { it.copy(syncVersion = it.syncVersion + 1) }
    }

    companion object {
        private const val TAG = "LeaderboardViewModel"
    }
}
