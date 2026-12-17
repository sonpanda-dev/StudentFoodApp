package com.example.studentfood.feature.community.search

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.asFlow
import com.example.studentfood.core.common.AppSchedulers
import com.example.studentfood.core.common.InteractionSyncManager
import com.example.studentfood.domain.model.community.Post
import com.example.studentfood.feature.community.common.PostCardModel
import com.example.studentfood.feature.community.friends.FoodieSquad
import io.reactivex.rxjava3.disposables.CompositeDisposable
import kotlinx.coroutines.delay
import kotlin.math.max

/**
 * Stateful Compose Route cho màn hình Tìm kiếm cộng đồng.
 */
@Composable
fun CommunitySearchRoute(
    viewModel: CommunitySearchViewModel,
    onBack: () -> Unit,
    onOpenSquadDetail: (FoodieSquad) -> Unit,
    onOpenUserProfile: (userId: String, reviewCount: Int) -> Unit,
    onOpenComment: (Post) -> Unit,
    onSharePost: (Post) -> Unit,
    onOpenImageFull: (String) -> Unit,
    onOpenVideoPlayer: (String) -> Unit
) {
    val context = LocalContext.current

    val historyRaw by remember(viewModel) { viewModel.getHistoryLiveData().asFlow() }
        .collectAsState(initial = viewModel.getHistoryLiveData().value)
    val postsRaw by remember(viewModel) { viewModel.getPostsLiveData().asFlow() }
        .collectAsState(initial = emptyList())
    val squadsRaw by remember(viewModel) { viewModel.getSquadsLiveData().asFlow() }
        .collectAsState(initial = emptyList())
    val usersRaw by remember(viewModel) { viewModel.getUsersLiveData().asFlow() }
        .collectAsState(initial = emptyList())
    val currentFilter by remember(viewModel) { viewModel.getCurrentFilterLiveData().asFlow() }
        .collectAsState(initial = CommunitySearchViewModel.SearchFilter.ALL)
    val isLoading by remember(viewModel) { viewModel.getIsLoadingLiveData().asFlow() }
        .collectAsState(initial = false)
    val isEmpty by remember(viewModel) { viewModel.getIsEmptyLiveData().asFlow() }
        .collectAsState(initial = false)
    val errorMsg by remember(viewModel) { viewModel.getErrorMessageLiveData().asFlow() }
        .collectAsState(initial = null)

    var query by rememberSaveable { mutableStateOf("") }
    var postModels by remember { mutableStateOf<List<PostCardModel>>(emptyList()) }
    var expandedPostIds by remember { mutableStateOf(setOf<String>()) }

    LaunchedEffect(viewModel) {
        viewModel.loadSearchHistory()
    }

    LaunchedEffect(postsRaw) {
        postModels = postsRaw?.map { PostCardModel(it) }.orEmpty()
    }

    // Debounce 300ms khi gõ từ khóa
    LaunchedEffect(query) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return@LaunchedEffect
        delay(300)
        viewModel.search(trimmed)
    }

    DisposableEffect(Unit) {
        val disposables = CompositeDisposable()
        disposables.add(
            InteractionSyncManager.getInstance().observeInteractions()
                .observeOn(AppSchedulers.main())
                .subscribe({ event ->
                    if (event.targetType != InteractionSyncManager.TargetType.POST) return@subscribe
                    val id = event.targetId ?: return@subscribe
                    postModels = postModels.map { model ->
                        if (model.post.postId != id && model.post.id != id) {
                            model
                        } else {
                            when (event.actionType) {
                                InteractionSyncManager.ActionType.LIKE -> {
                                    model.post.isLiked = event.state
                                    model.post.likeCount = event.newCount
                                    model.copy(isLiked = event.state, likeCount = event.newCount)
                                }
                                InteractionSyncManager.ActionType.SAVE -> {
                                    model.post.isSaved = event.state
                                    model.post.saveCount = event.newCount
                                    model.copy(isSaved = event.state, saveCount = event.newCount)
                                }
                                InteractionSyncManager.ActionType.SHARE -> {
                                    model.post.isShared = event.state
                                    model.post.shareCount = event.newCount
                                    model.copy(isShared = event.state, shareCount = event.newCount)
                                }
                                InteractionSyncManager.ActionType.COMMENT -> {
                                    model.post.commentCount = event.newCount
                                    model.copy(commentCount = event.newCount)
                                }
                                else -> model
                            }
                        }
                    }
                }, {})
        )
        onDispose { disposables.clear() }
    }

    LaunchedEffect(errorMsg) {
        if (!errorMsg.isNullOrBlank()) {
            Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
            viewModel.clearError()
        }
    }

    fun triggerSearchNow(raw: String) {
        val cleaned = raw.trim()
        query = cleaned
        if (cleaned.isNotEmpty()) {
            viewModel.saveSearchQuery(cleaned)
            viewModel.search(cleaned)
        }
    }

    CommunitySearchScreen(
        query = query,
        currentFilter = currentFilter ?: CommunitySearchViewModel.SearchFilter.ALL,
        history = historyRaw.orEmpty(),
        posts = postModels,
        squads = squadsRaw.orEmpty(),
        users = usersRaw.orEmpty(),
        expandedPostIds = expandedPostIds,
        isLoading = isLoading == true,
        isEmpty = isEmpty == true,
        onBack = onBack,
        onQueryChange = { query = it },
        onSubmitSearch = ::triggerSearchNow,
        onFilterSelected = { viewModel.setFilter(it) },
        onHistoryClick = ::triggerSearchNow,
        onDeleteHistoryItem = { viewModel.deleteSearchHistoryItem(it) },
        onClearAllHistory = { viewModel.clearAllHistory() },
        onHotTopicClick = { rawTopic ->
            // Loại bỏ emoji đầu chuỗi giống CommunitySearchFragment cũ
            val cleaned = rawTopic.replace(Regex("^[^\\p{L}\\p{N}]+"), "").trim()
            triggerSearchNow(cleaned)
        },
        onSquadClick = onOpenSquadDetail,
        onToggleJoinSquad = { squad ->
            viewModel.toggleJoinSquad(squad)
            val msg = if (!squad.isJoined) "Đã tham gia ${squad.name}" else "Đã rời ${squad.name}"
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        },
        onUserClick = onOpenUserProfile,
        onToggleFollowUser = { user ->
            viewModel.toggleFollowUser(user)
            val msg = if (!user.isFollowing) "Đã theo dõi ${user.name}" else "Đã bỏ theo dõi ${user.name}"
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        },
        onToggleExpandPost = { id ->
            expandedPostIds = if (expandedPostIds.contains(id)) {
                expandedPostIds - id
            } else {
                expandedPostIds + id
            }
        },
        onPostLike = { model ->
            val post = model.post
            val newLiked = !model.isLiked
            val newCount = max(0, model.likeCount + if (newLiked) 1 else -1)
            post.isLiked = newLiked
            post.likeCount = newCount
            InteractionSyncManager.getInstance().emitPostLike(post.postId, newLiked, newCount)
            viewModel.toggleLikePost(post.postId)
        },
        onPostComment = onOpenComment,
        onPostShare = { model ->
            val post = model.post
            val newCount = model.shareCount + 1
            post.isShared = true
            post.shareCount = newCount
            InteractionSyncManager.getInstance().emitPostShare(post.postId, true, newCount)
            onSharePost(post)
        },
        onPostSave = { model ->
            val post = model.post
            val newSaved = !model.isSaved
            val newCount = max(0, model.saveCount + if (newSaved) 1 else -1)
            post.isSaved = newSaved
            post.saveCount = newCount
            InteractionSyncManager.getInstance().emitPostSave(post.postId, newSaved, newCount)
            viewModel.toggleSavePost(post)
        },
        onPostAvatarClick = { post ->
            val uid = post.userId
            if (!uid.isNullOrBlank()) onOpenUserProfile(uid, 0)
        },
        onPostImageClick = onOpenImageFull,
        onPostVideoClick = onOpenVideoPlayer
    )
}
