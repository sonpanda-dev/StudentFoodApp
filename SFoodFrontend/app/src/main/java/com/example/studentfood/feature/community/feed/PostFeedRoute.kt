package com.example.studentfood.feature.community.feed

import android.widget.Toast
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.asFlow
import com.example.studentfood.core.common.AppSchedulers
import com.example.studentfood.core.common.InteractionSyncManager
import com.example.studentfood.domain.model.community.Post
import com.example.studentfood.feature.community.common.PostCardModel
import io.reactivex.rxjava3.disposables.CompositeDisposable
import kotlin.math.max

/**
 * Stateful Compose Route cho feed bài viết (dùng cho cả Tab 0 trong Community và màn "Bài viết của tôi").
 */
@Composable
fun PostFeedRoute(
    viewModel: PostViewModel,
    myPostsOnly: Boolean = false,
    locationFilter: String = "",
    targetPostId: String? = null,
    onConsumeTargetPostId: () -> Unit = {},
    showTopBar: Boolean = false,
    reserveBottomNavSpace: Boolean = true,
    onBack: () -> Unit = {},
    onOpenCreatePost: (postToEdit: Post?) -> Unit,
    onOpenCreateVideo: (() -> Unit)? = null,
    onOpenComment: (Post) -> Unit,
    onSharePost: (Post) -> Unit,
    onOpenUserProfile: (userId: String) -> Unit,
    onOpenImageFull: (imageUrl: String) -> Unit,
    onOpenVideoPlayer: (videoUrl: String) -> Unit
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()

    val postsRaw by remember(viewModel) { viewModel.getPostsLiveData().asFlow() }
        .collectAsState(initial = viewModel.getPostsLiveData().value)
    val isLoading by remember(viewModel) { viewModel.getIsLoadingLiveData().asFlow() }
        .collectAsState(initial = false)
    val currentUserAvatar by remember(viewModel) { viewModel.getCurrentUserAvatarLiveData().asFlow() }
        .collectAsState(initial = viewModel.getCurrentUserAvatarLiveData().value)
    val actionMessage by remember(viewModel) { viewModel.getActionMessageLiveData().asFlow() }
        .collectAsState(initial = null)
    val errorMessage by remember(viewModel) { viewModel.getErrorMessageLiveData().asFlow() }
        .collectAsState(initial = null)

    var cardModels by remember {
        mutableStateOf(postsRaw?.filterNotNull()?.map { PostCardModel(it) }.orEmpty())
    }
    var expandedPostIds by remember { mutableStateOf(setOf<String>()) }

    // Tải lại danh sách khi chế độ hoặc bộ lọc vị trí thay đổi (tải ngầm nếu đã có bài viết)
    LaunchedEffect(myPostsOnly, locationFilter) {
        val showLoading = cardModels.isEmpty()
        when {
            myPostsOnly -> viewModel.loadCurrentUserPosts()
            locationFilter.isNotBlank() -> viewModel.loadPostsByLocation(locationFilter)
            else -> viewModel.loadAllPosts(showLoading = showLoading)
        }
    }

    // Đồng bộ danh sách từ PostViewModel sang snapshot bất biến
    LaunchedEffect(postsRaw) {
        cardModels = postsRaw?.filterNotNull()?.map { PostCardModel(it) }.orEmpty()
    }

    // Cuộn tới bài viết được chỉ định (từ Saved -> Community)
    LaunchedEffect(targetPostId, cardModels) {
        val target = targetPostId?.takeIf { it.isNotBlank() } ?: return@LaunchedEffect
        val index = cardModels.indexOfFirst { it.post.postId == target || it.post.id == target }
        if (index >= 0) {
            expandedPostIds = expandedPostIds + cardModels[index].stableId
            listState.animateScrollToItem(index + 1) // +1 do header create_post_bar
            onConsumeTargetPostId()
        } else {
            viewModel.ensurePostInList(target)
        }
    }

    // Đồng bộ tương tác thời gian thực từ InteractionSyncManager
    DisposableEffect(Unit) {
        val disposables = CompositeDisposable()
        disposables.add(
            InteractionSyncManager.getInstance().observeInteractions()
                .observeOn(AppSchedulers.main())
                .subscribe({ event ->
                    if (event.targetType != InteractionSyncManager.TargetType.POST) return@subscribe
                    val id = event.targetId ?: return@subscribe
                    cardModels = cardModels.map { model ->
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

    LaunchedEffect(actionMessage) {
        if (!actionMessage.isNullOrBlank()) {
            Toast.makeText(context, actionMessage, Toast.LENGTH_SHORT).show()
            viewModel.clearActionMessage()
        }
    }

    LaunchedEffect(errorMessage) {
        if (!errorMessage.isNullOrBlank()) {
            Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
            viewModel.clearError()
        }
    }

    PostFeedScreen(
        posts = cardModels,
        isLoading = isLoading == true,
        currentUserAvatar = currentUserAvatar,
        currentUserId = viewModel.currentUserId,
        expandedPostIds = expandedPostIds,
        showTopBar = showTopBar,
        topBarTitle = if (myPostsOnly) "Bài viết của tôi" else "Bài viết cộng đồng",
        showCreateVideoAction = onOpenCreateVideo != null && !myPostsOnly,
        reserveBottomNavSpace = reserveBottomNavSpace,
        listState = listState,
        onBack = onBack,
        onRefresh = {
            when {
                myPostsOnly -> viewModel.loadCurrentUserPosts()
                locationFilter.isNotBlank() -> viewModel.loadPostsByLocation(locationFilter)
                else -> viewModel.loadAllPosts()
            }
        },
        onCreatePostClick = { onOpenCreatePost(null) },
        onCreateVideoClick = onOpenCreateVideo,
        onToggleExpand = { id ->
            expandedPostIds = if (expandedPostIds.contains(id)) {
                expandedPostIds - id
            } else {
                expandedPostIds + id
            }
        },
        onLikeClick = { model ->
            val post = model.post
            val newLiked = !model.isLiked
            val newCount = max(0, model.likeCount + if (newLiked) 1 else -1)
            post.isLiked = newLiked
            post.likeCount = newCount
            InteractionSyncManager.getInstance().emitPostLike(post.postId, newLiked, newCount)
            viewModel.toggleLikePost(post.postId)
        },
        onCommentClick = onOpenComment,
        onShareClick = { model ->
            val post = model.post
            val newCount = model.shareCount + 1
            post.isShared = true
            post.shareCount = newCount
            InteractionSyncManager.getInstance().emitPostShare(post.postId, true, newCount)
            viewModel.sharePost(post.postId, newCount)
            onSharePost(post)
        },
        onSaveClick = { model ->
            val post = model.post
            val newSaved = !model.isSaved
            val newCount = max(0, model.saveCount + if (newSaved) 1 else -1)
            post.isSaved = newSaved
            post.saveCount = newCount
            InteractionSyncManager.getInstance().emitPostSave(post.postId, newSaved, newCount)
            viewModel.toggleSavePost(post)
        },
        onAvatarClick = { post ->
            val uid = post.userId
            if (!uid.isNullOrBlank()) {
                onOpenUserProfile(uid)
            }
        },
        onImageClick = onOpenImageFull,
        onVideoClick = onOpenVideoPlayer,
        onEditPost = { post -> onOpenCreatePost(post) },
        onDeletePost = { post -> viewModel.deletePost(post.postId) },
        onReportPost = {
            Toast.makeText(context, "Đã gửi báo cáo", Toast.LENGTH_SHORT).show()
        }
    )
}
