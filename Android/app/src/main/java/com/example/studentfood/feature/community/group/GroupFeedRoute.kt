package com.example.studentfood.feature.community.group

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.asFlow
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.studentfood.core.common.AppSchedulers
import com.example.studentfood.core.common.InteractionSyncManager
import com.example.studentfood.domain.model.community.Post
import com.example.studentfood.domain.model.user.University
import com.example.studentfood.feature.community.common.PostCardModel
import io.reactivex.rxjava3.disposables.CompositeDisposable
import kotlin.math.max

/**
 * Stateful Compose Route cho Tab Nhóm Trường Đại Học.
 */
@Composable
fun GroupFeedRoute(
    viewModel: UniversityGroupViewModel,
    onSelectUniversityClick: () -> Unit,
    onOpenCreatePostForUniversity: (University?) -> Unit,
    onOpenComment: (Post) -> Unit,
    onSharePost: (Post) -> Unit,
    onOpenUserProfile: (userId: String) -> Unit,
    onOpenImageFull: (imageUrl: String) -> Unit,
    onOpenVideoPlayer: (videoUrl: String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val hasUniversity by remember(viewModel) { viewModel.getHasUniversityLiveData().asFlow() }
        .collectAsState(initial = viewModel.getHasUniversityLiveData().value == true)
    val currentUser by remember(viewModel) { viewModel.getCurrentUserLiveData().asFlow() }
        .collectAsState(initial = viewModel.getCurrentUserLiveData().value)
    val university by remember(viewModel) { viewModel.getUniversityLiveData().asFlow() }
        .collectAsState(initial = viewModel.getUniversityLiveData().value)
    val postsRaw by remember(viewModel) { viewModel.getPostsLiveData().asFlow() }
        .collectAsState(initial = viewModel.getPostsLiveData().value)
    val memberCount by remember(viewModel) { viewModel.getMemberCountLiveData().asFlow() }
        .collectAsState(initial = 1)
    val postCount by remember(viewModel) { viewModel.getPostCountLiveData().asFlow() }
        .collectAsState(initial = 0)
    val isLoading by remember(viewModel) { viewModel.getIsLoadingLiveData().asFlow() }
        .collectAsState(initial = false)
    val errorMsg by remember(viewModel) { viewModel.getErrorMessageLiveData().asFlow() }
        .collectAsState(initial = null)
    val actionMsg by remember(viewModel) { viewModel.getActionMessageLiveData().asFlow() }
        .collectAsState(initial = null)

    var cardModels by remember {
        mutableStateOf(postsRaw?.map { PostCardModel(it) }.orEmpty())
    }
    var expandedPostIds by remember { mutableStateOf(setOf<String>()) }

    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadUniversityGroup()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(postsRaw) {
        cardModels = postsRaw?.map { PostCardModel(it) }.orEmpty()
    }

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

    LaunchedEffect(errorMsg) {
        if (!errorMsg.isNullOrBlank()) {
            Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
            viewModel.clearMessages()
        }
    }

    LaunchedEffect(actionMsg) {
        if (!actionMsg.isNullOrBlank()) {
            Toast.makeText(context, actionMsg, Toast.LENGTH_SHORT).show()
            viewModel.clearMessages()
        }
    }

    GroupFeedScreen(
        hasUniversity = hasUniversity == true,
        university = university,
        currentUserAvatar = currentUser?.avatarUrl,
        memberCount = memberCount ?: 1,
        postCount = postCount ?: cardModels.size,
        posts = cardModels,
        expandedPostIds = expandedPostIds,
        isLoading = isLoading == true,
        onSelectUniversityClick = onSelectUniversityClick,
        onRefresh = { viewModel.loadUniversityGroup() },
        onCreatePostClick = { onOpenCreatePostForUniversity(university) },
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
            if (!uid.isNullOrBlank()) onOpenUserProfile(uid)
        },
        onImageClick = onOpenImageFull,
        onVideoClick = onOpenVideoPlayer
    )
}
