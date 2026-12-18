package com.example.studentfood.feature.student.saved

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.core.common.InteractionSyncManager
import com.example.studentfood.domain.model.common.Favorite
import com.example.studentfood.domain.model.common.Notification
import com.example.studentfood.domain.model.community.Post
import com.example.studentfood.domain.model.place.MenuItem
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.domain.model.place.Review
import com.example.studentfood.domain.repository.common.FavoriteRepository
import com.example.studentfood.domain.repository.common.NotificationRepository
import com.example.studentfood.domain.repository.common.PromotionRepository
import com.example.studentfood.domain.repository.community.PostRepository
import com.example.studentfood.domain.repository.menu.MenuItemRepository
import com.example.studentfood.domain.repository.place.PlaceRepository
import com.example.studentfood.domain.repository.review.ReviewRepository
import com.example.studentfood.domain.repository.user.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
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
import kotlin.math.max

/**
 * ViewModel cho màn hình Đã lưu: quản lý tải danh sách theo bộ lọc,
 * xóa mục đã lưu, tương tác thích/chia sẻ và đồng bộ thời gian thực qua [InteractionSyncManager].
 */
@HiltViewModel
class SavedViewModel @Inject constructor(
    private val favoriteRepository: FavoriteRepository,
    private val placeRepository: PlaceRepository,
    private val menuItemRepository: MenuItemRepository,
    private val postRepository: PostRepository,
    private val reviewRepository: ReviewRepository,
    private val userRepository: UserRepository,
    private val notificationRepository: NotificationRepository,
    private val promotionRepository: PromotionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SavedUiState())
    val uiState: StateFlow<SavedUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    private var initialFilterApplied = false
    private var hasLoadedOnce = false

    init {
        observeInteractionSync()
    }

    fun applyInitialFilterIfNeeded(filterKey: String?) {
        if (initialFilterApplied) return
        initialFilterApplied = true
        val initial = SavedFilter.fromKey(filterKey)
        if (_uiState.value.selectedFilter != initial) {
            _uiState.update { it.copy(selectedFilter = initial) }
            loadSavedItems(initial, showLoading = true)
        }
    }

    fun selectFilter(filter: SavedFilter) {
        if (_uiState.value.selectedFilter == filter && !_uiState.value.isLoading) {
            return
        }
        _uiState.update { it.copy(selectedFilter = filter) }
        loadSavedItems(filter, showLoading = _uiState.value.items.isEmpty())
    }

    fun refresh() {
        loadSavedItems(_uiState.value.selectedFilter, showLoading = !hasLoadedOnce)
    }

    fun loadSavedItems(
        filter: SavedFilter = _uiState.value.selectedFilter,
        showLoading: Boolean = !hasLoadedOnce
    ) {
        loadJob?.cancel()
        hasLoadedOnce = true

        _uiState.update {
            it.copy(
                selectedFilter = filter,
                isLoading = showLoading,
                errorMessage = null
            )
        }

        val user = userRepository.getCurrentUser()
        val userId = user?.userId ?: userRepository.getCurrentUserId()
        if (userId.isNullOrBlank()) {
            _uiState.update {
                it.copy(
                    items = emptyList(),
                    isLoading = false,
                    errorMessage = "Bạn cần đăng nhập để xem mục đã lưu"
                )
            }
            return
        }

        loadJob = viewModelScope.launch {
            try {
                val loadedItems = coroutineScope {
                    val favoritesDeferred = async(Dispatchers.IO) {
                        if (filter == SavedFilter.DEALS) {
                            emptyList()
                        } else {
                            val source = favoriteRepository.getFavoritesByUserId(userId).await()
                            source.filterNotNull()
                                .filter { fav -> matchesFilter(fav, filter) }
                                .mapNotNull { fav ->
                                    try {
                                        fetchDetail(fav)
                                    } catch (e: CancellationException) {
                                        throw e
                                    } catch (throwable: Exception) {
                                        Log.e(
                                            TAG,
                                            "Lỗi khi tải chi tiết favorite ID: ${fav.getTargetId()}",
                                            throwable
                                        )
                                        null
                                    }
                                }
                                .filter { item -> matchesLoadedItemFilter(item, filter) }
                        }
                    }

                    val dealsDeferred = async(Dispatchers.IO) {
                        if (filter == SavedFilter.ALL || filter == SavedFilter.DEALS) {
                            try {
                                val promos = promotionRepository.getMySavedPromotionsRemote().await()
                                promos.orEmpty().filterNotNull().map { SavedItem.DealItem(it) as SavedItem }
                            } catch (e: CancellationException) {
                                throw e
                            } catch (_: Exception) {
                                emptyList()
                            }
                        } else {
                            emptyList()
                        }
                    }

                    val favs = favoritesDeferred.await()
                    val deals = dealsDeferred.await()
                    if (filter == SavedFilter.DEALS) deals else deals + favs
                }

                _uiState.update {
                    it.copy(
                        items = loadedItems,
                        isLoading = false,
                        errorMessage = null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                Log.e(TAG, "Lỗi tải mục đã lưu", throwable)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Không thể tải danh sách đã lưu"
                    )
                }
            }
        }
    }

    fun toggleExpand(stableKey: String) {
        _uiState.update { state ->
            val next = state.expandedKeys.toMutableSet()
            if (!next.add(stableKey)) {
                next.remove(stableKey)
            }
            state.copy(expandedKeys = next)
        }
    }

    fun requestRemove(item: SavedItem) {
        _uiState.update { it.copy(itemPendingDelete = item) }
    }

    fun dismissRemoveDialog() {
        _uiState.update { it.copy(itemPendingDelete = null) }
    }

    fun confirmRemove() {
        val target = _uiState.value.itemPendingDelete ?: return
        _uiState.update { it.copy(itemPendingDelete = null) }

        val targetId = target.targetId ?: return
        if (target is SavedItem.DealItem) {
            viewModelScope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        promotionRepository.toggleSavePromotionRemote(targetId).await()
                    }
                    loadSavedItems(_uiState.value.selectedFilter)
                } catch (e: CancellationException) {
                    throw e
                } catch (throwable: Exception) {
                    Log.e(TAG, "Lỗi bỏ lưu ưu đãi", throwable)
                }
            }
            return
        }

        val user = userRepository.getCurrentUser()
        val userId = user?.userId ?: userRepository.getCurrentUserId()
        if (userId.isNullOrBlank()) return

        val favoriteId = "${userId}_${targetId}_${target.targetType}"
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    if (target is SavedItem.VideoItem) {
                        try {
                            favoriteRepository.removeFavorite("${userId}_${targetId}_VIDEO").await()
                        } catch (e: CancellationException) {
                            throw e
                        } catch (_: Exception) {
                        }
                        try {
                            favoriteRepository.removeFavorite("${userId}_${targetId}_POST").await()
                        } catch (e: CancellationException) {
                            throw e
                        } catch (_: Exception) {
                        }
                    } else {
                        favoriteRepository.removeFavorite(favoriteId).await()
                    }
                }
                Log.d(TAG, "Đã xóa mục đã lưu: $favoriteId")
                loadSavedItems(_uiState.value.selectedFilter)
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                Log.e(TAG, "Lỗi khi xóa mục đã lưu", throwable)
            }
        }
    }

    fun togglePostLike(item: SavedItem.PostItem) {
        val post = item.post
        val postId = post.id ?: return
        val newLiked = !item.isLiked
        val newCount = max(0, item.likeCount + if (newLiked) 1 else -1)

        post.isLiked = newLiked
        post.likeCount = newCount
        InteractionSyncManager.getInstance().emitPostLike(postId, newLiked, newCount)

        val user = userRepository.getCurrentUser()
        val userId = user?.userId ?: userRepository.getCurrentUserId()
        if (userId.isNullOrBlank()) return

        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    postRepository.toggleLike(postId, userId).await()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Lỗi toggle like post", e)
            }
        }

        if (newLiked && !post.userId.isNullOrBlank() && post.userId != userId) {
            val myName = user?.fullName?.takeIf { it.isNotBlank() } ?: "Một người dùng"
            val noti = Notification(
                UUID.randomUUID().toString(),
                post.userId,
                "Lượt thích mới ❤️",
                "$myName đã thích bài viết của bạn.",
                Notification.NotificationType.POST
            ).apply {
                setRefId(postId)
                setRefType("POST")
                setActionType("OPEN_POST")
            }
            viewModelScope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        notificationRepository.createNotification(noti).await()
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                }
            }
        }
    }

    fun markPostShared(item: SavedItem.PostItem) {
        val post = item.post
        val postId = post.id ?: return
        val newCount = item.shareCount + 1
        post.isShared = true
        post.shareCount = newCount
        InteractionSyncManager.getInstance().emitPostShare(postId, true, newCount)
    }

    fun toggleReviewLike(item: SavedItem.ReviewItem) {
        val review = item.review
        val reviewId = review.reviewId ?: return
        val newLiked = !item.isLiked
        val newCount = max(0, item.likeCount + if (newLiked) 1 else -1)

        review.isLiked = newLiked
        review.likeCount = newCount
        InteractionSyncManager.getInstance().emitReviewLike(reviewId, newLiked, newCount)

        val user = userRepository.getCurrentUser()
        val userId = user?.userId ?: userRepository.getCurrentUserId()

        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    reviewRepository.toggleLike(reviewId, newLiked).await()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Lỗi toggle like review", e)
            }
        }

        if (newLiked && !review.userId.isNullOrBlank() && !userId.isNullOrBlank() && review.userId != userId) {
            val myName = user?.fullName?.takeIf { it.isNotBlank() } ?: "Một người dùng"
            val noti = Notification(
                UUID.randomUUID().toString(),
                review.userId,
                "Lượt thích đánh giá ❤️",
                "$myName đã thích bài đánh giá của bạn.",
                Notification.NotificationType.REVIEW
            ).apply {
                setRefId(review.targetId)
                setRefType("PLACE")
                setActionType("OPEN_PLACE")
            }
            viewModelScope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        notificationRepository.createNotification(noti).await()
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                }
            }
        }
    }

    fun markReviewShared(item: SavedItem.ReviewItem) {
        val review = item.review
        val reviewId = review.reviewId ?: return
        val newCount = item.shareCount + 1
        review.isShared = true
        review.shareCount = newCount
        InteractionSyncManager.getInstance().emitReviewShare(reviewId, true, newCount)
    }

    private fun observeInteractionSync() {
        viewModelScope.launch {
            try {
                InteractionSyncManager.getInstance().observeInteractions()
                    .asFlow()
                    .collect { event -> applySyncEvent(event) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Lỗi đồng bộ tương tác", e)
            }
        }
    }

    private fun applySyncEvent(event: InteractionSyncManager.InteractionEvent?) {
        val targetId = event?.targetId ?: return
        _uiState.update { state ->
            var changed = false
            val updatedList = state.items.map { item ->
                when {
                    item is SavedItem.PostItem &&
                        event.targetType == InteractionSyncManager.TargetType.POST &&
                        item.post.id == targetId -> {
                        changed = true
                        when (event.actionType) {
                            InteractionSyncManager.ActionType.LIKE -> {
                                item.post.isLiked = event.state
                                item.post.likeCount = event.newCount
                                item.copy(isLiked = event.state, likeCount = event.newCount)
                            }
                            InteractionSyncManager.ActionType.SHARE -> {
                                item.post.isShared = event.state
                                item.post.shareCount = event.newCount
                                item.copy(isShared = event.state, shareCount = event.newCount)
                            }
                            InteractionSyncManager.ActionType.COMMENT -> {
                                item.post.commentCount = event.newCount
                                item.copy(commentCount = event.newCount)
                            }
                            else -> item
                        }
                    }

                    item is SavedItem.VideoItem &&
                        event.targetType == InteractionSyncManager.TargetType.POST &&
                        item.post.id == targetId &&
                        event.actionType == InteractionSyncManager.ActionType.LIKE -> {
                        changed = true
                        item.post.likeCount = event.newCount
                        item.copy(likeCount = event.newCount)
                    }

                    item is SavedItem.ReviewItem &&
                        event.targetType == InteractionSyncManager.TargetType.REVIEW &&
                        item.review.reviewId == targetId -> {
                        changed = true
                        when (event.actionType) {
                            InteractionSyncManager.ActionType.LIKE -> {
                                item.review.isLiked = event.state
                                item.review.likeCount = event.newCount
                                item.copy(isLiked = event.state, likeCount = event.newCount)
                            }
                            InteractionSyncManager.ActionType.SHARE -> {
                                item.review.isShared = event.state
                                item.review.shareCount = event.newCount
                                item.copy(isShared = event.state, shareCount = event.newCount)
                            }
                            InteractionSyncManager.ActionType.COMMENT -> {
                                item.review.commentCount = event.newCount
                                item.copy(commentCount = event.newCount)
                            }
                            else -> item
                        }
                    }

                    else -> item
                }
            }
            if (changed) state.copy(items = updatedList) else state
        }
    }

    fun voteDeal(item: SavedItem.DealItem, voteType: String) {
        val promoId = item.promotion.promoId ?: return
        viewModelScope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    promotionRepository.votePromotionRemote(promoId, voteType).await()
                }
                val myVote = result["myVote"]?.toString()?.takeIf { it.isNotBlank() }
                val confirmCount = (result["confirmCount"] as? Number)?.toInt()
                val expiredCount = (result["reportExpiredCount"] as? Number)?.toInt()
                _uiState.update { state ->
                    val updated = state.items.map { entry ->
                        if (entry is SavedItem.DealItem && entry.promotion.promoId == promoId) {
                            val copy = entry.promotion.copyForStateUpdate().apply {
                                this.myVote = myVote
                                if (confirmCount != null) this.confirmCount = confirmCount
                                if (expiredCount != null) this.reportExpiredCount = expiredCount
                            }
                            entry.copy(promotion = copy)
                        } else entry
                    }
                    state.copy(items = updated)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                Log.e(TAG, "Lỗi bình chọn ưu đãi", throwable)
            }
        }
    }

    private fun matchesFilter(fav: Favorite, filter: SavedFilter): Boolean {
        if (filter == SavedFilter.ALL) return true
        val targetType = fav.getTargetTypeString()
        return when (filter) {
            SavedFilter.PLACES -> targetType == "PLACE"
            SavedFilter.DEALS -> false
            SavedFilter.FOODS -> targetType == "ITEM_FOOD"
            SavedFilter.POSTS -> targetType == "POST"
            SavedFilter.VIDEOS -> targetType == "VIDEO" || targetType == "POST"
            SavedFilter.REVIEWS -> targetType == "REVIEW"
            SavedFilter.ALL -> true
        }
    }

    private fun matchesLoadedItemFilter(item: SavedItem, filter: SavedFilter): Boolean {
        return when (filter) {
            SavedFilter.ALL -> true
            SavedFilter.PLACES -> item is SavedItem.PlaceItem
            SavedFilter.DEALS -> item is SavedItem.DealItem
            SavedFilter.FOODS -> item is SavedItem.FoodItem
            SavedFilter.POSTS -> item is SavedItem.PostItem
            SavedFilter.VIDEOS -> item is SavedItem.VideoItem
            SavedFilter.REVIEWS -> item is SavedItem.ReviewItem
        }
    }

    private suspend fun fetchDetail(fav: Favorite): SavedItem {
        val targetType = fav.getTargetTypeString()
        val targetId = fav.getTargetId()

        return when (targetType) {
            "PLACE" -> SavedItem.PlaceItem(placeRepository.getById(targetId).await())
            "ITEM_FOOD" -> SavedItem.FoodItem(menuItemRepository.getById(targetId).await())
            "VIDEO" -> SavedItem.VideoItem(postRepository.getPostById(targetId).await())
            "POST" -> {
                val post = postRepository.getPostById(targetId).await()
                if (isVideoPost(post)) {
                    SavedItem.VideoItem(post)
                } else {
                    SavedItem.PostItem(post)
                }
            }
            "REVIEW" -> SavedItem.ReviewItem(reviewRepository.getById(targetId).await())
            else -> throw IllegalArgumentException("Không hỗ trợ loại targetType: $targetType")
        }
    }

    private fun isVideoPost(post: Post): Boolean {
        if (post.hasVideo() || !post.videoUrl.isNullOrBlank()) return true
        val urls = post.imageUrls.orEmpty().filterNotNull()
        return urls.any { raw ->
            val clean = raw.lowercase().substringBefore('?')
            clean.endsWith(".mp4") || clean.endsWith(".mov") || clean.endsWith(".mkv") ||
                clean.endsWith(".webm") || clean.endsWith(".3gp") ||
                clean.contains("/videos/") || clean.contains("/video/upload/")
        }
    }

    companion object {
        private const val TAG = "SavedViewModel"
    }
}
