package com.example.studentfood.feature.community.video

import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.view.Surface
import android.view.TextureView
import android.widget.Toast
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.asFlow
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.studentfood.core.common.AppSchedulers
import com.example.studentfood.core.common.InteractionSyncManager
import com.example.studentfood.core.cache.VideoCacheManager
import com.example.studentfood.domain.model.community.Post
import com.example.studentfood.feature.community.common.PostCardModel
import com.example.studentfood.feature.community.video.share.VideoShareSheet
import io.reactivex.rxjava3.disposables.CompositeDisposable
import kotlin.math.max

/**
 * Stateful Compose Route cho tab Video Ngắn:
 * phát video qua [TextureView] + [MediaPlayer] + [VideoCacheManager],
 * tự động tạm dừng khi rời tab hoặc app vào background.
 */
@Composable
fun VideoFeedRoute(
    viewModel: VideoViewModel,
    isActiveTab: Boolean,
    targetVideoPostId: String? = null,
    onConsumeTargetVideoPostId: () -> Unit = {},
    onOpenCreateVideo: () -> Unit,
    onOpenComment: (Post) -> Unit,
    onShareExternal: (Post) -> Unit,
    onOpenUserProfile: (userId: String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val videosRaw by remember(viewModel) { viewModel.getVideosLiveData().asFlow() }
        .collectAsState(initial = viewModel.getVideosLiveData().value)
    val isLoading by remember(viewModel) { viewModel.getIsLoading().asFlow() }
        .collectAsState(initial = false)
    val errorMsg by remember(viewModel) { viewModel.getErrorMessage().asFlow() }
        .collectAsState(initial = null)
    val successMsg by remember(viewModel) { viewModel.getSuccessMessage().asFlow() }
        .collectAsState(initial = null)

    var videoModels by remember { mutableStateOf<List<PostCardModel>>(emptyList()) }
    var shareSheetPost by remember { mutableStateOf<Post?>(null) }
    var isLifecycleResumed by remember { mutableStateOf(true) }

    val pagerState = rememberPagerState(pageCount = { videoModels.size })

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> isLifecycleResumed = true
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> isLifecycleResumed = false
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(videosRaw) {
        videoModels = videosRaw?.filterNotNull()?.map { PostCardModel(it) }.orEmpty()
    }

    // Nhảy tới video được chỉ định (từ Saved -> Community Video)
    LaunchedEffect(targetVideoPostId, videoModels) {
        val target = targetVideoPostId?.takeIf { it.isNotBlank() } ?: return@LaunchedEffect
        val index = videoModels.indexOfFirst { it.post.postId == target || it.post.id == target }
        if (index >= 0) {
            pagerState.scrollToPage(index)
            onConsumeTargetVideoPostId()
        } else {
            viewModel.ensureVideoInList(target)
        }
    }

    // Đồng bộ tương tác thời gian thực
    DisposableEffect(Unit) {
        val disposables = CompositeDisposable()
        disposables.add(
            InteractionSyncManager.getInstance().observeInteractions()
                .observeOn(AppSchedulers.main())
                .subscribe({ event ->
                    if (event.targetType != InteractionSyncManager.TargetType.POST) return@subscribe
                    val id = event.targetId ?: return@subscribe
                    videoModels = videoModels.map { model ->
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

    LaunchedEffect(successMsg) {
        if (!successMsg.isNullOrBlank()) {
            Toast.makeText(context, successMsg, Toast.LENGTH_SHORT).show()
            viewModel.clearMessages()
        }
    }

    fun performLike(model: PostCardModel, onlyIfNotLiked: Boolean = false) {
        if (onlyIfNotLiked && model.isLiked) return
        val post = model.post
        val newLiked = !model.isLiked
        val newCount = max(0, model.likeCount + if (newLiked) 1 else -1)
        post.isLiked = newLiked
        post.likeCount = newCount
        InteractionSyncManager.getInstance().emitPostLike(post.postId, newLiked, newCount)
        viewModel.toggleLike(post.postId)
    }

    VideoFeedScreen(
        videos = videoModels,
        isLoading = isLoading == true,
        pagerState = pagerState,
        onCreateVideoClick = onOpenCreateVideo,
        onLikeClick = { performLike(it, onlyIfNotLiked = false) },
        onDoubleTapLike = { performLike(it, onlyIfNotLiked = true) },
        onCommentClick = onOpenComment,
        onSaveClick = { model ->
            val post = model.post
            val newSaved = !model.isSaved
            val newCount = max(0, model.saveCount + if (newSaved) 1 else -1)
            post.isSaved = newSaved
            post.saveCount = newCount
            InteractionSyncManager.getInstance().emitPostSave(post.postId, newSaved, newCount)
            viewModel.toggleSave(post)
        },
        onShareClick = { model ->
            shareSheetPost = model.post
        },
        onAvatarClick = { post ->
            val uid = post.userId
            if (!uid.isNullOrBlank()) onOpenUserProfile(uid)
        },
        onFollowClick = { post ->
            viewModel.toggleFollow(post)
        }
    ) { post, isCurrentPage, isUserPaused, onBufferingChange ->
        val shouldPlay = isActiveTab && isLifecycleResumed && isCurrentPage && !isUserPaused
        ReelMediaPlayerSurface(
            videoUrl = post.videoUrl.orEmpty(),
            shouldPlay = shouldPlay,
            onBufferingChange = onBufferingChange
        )
    }

    val targetShare = shareSheetPost
    if (targetShare != null) {
        VideoShareSheet(
            post = targetShare,
            onDismiss = { shareSheetPost = null },
            onVideoSaved = { post ->
                if (!post.isSaved) {
                    post.isSaved = true
                    post.saveCount = post.saveCount + 1
                    InteractionSyncManager.getInstance()
                        .emitPostSave(post.postId, true, post.saveCount)
                    viewModel.toggleSave(post)
                }
            },
            onShareExternal = { post ->
                val newCount = post.shareCount + 1
                post.isShared = true
                post.shareCount = newCount
                InteractionSyncManager.getInstance().emitPostShare(post.postId, true, newCount)
                viewModel.share(post.postId, newCount)
                onShareExternal(post)
            }
        )
    }
}

@Composable
internal fun ReelMediaPlayerSurface(
    videoUrl: String,
    shouldPlay: Boolean,
    onBufferingChange: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val playerHolder = remember(videoUrl) { ReelPlayerHolder() }

    LaunchedEffect(shouldPlay) {
        playerHolder.setTargetPlay(shouldPlay)
    }

    DisposableEffect(videoUrl) {
        onDispose {
            playerHolder.release()
        }
    }

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            TextureView(ctx).apply {
                surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                    override fun onSurfaceTextureAvailable(
                        surfaceTexture: SurfaceTexture,
                        width: Int,
                        height: Int
                    ) {
                        playerHolder.attachAndPrepare(
                            context = context,
                            textureView = this@apply,
                            surfaceTexture = surfaceTexture,
                            videoUrl = videoUrl,
                            onBufferingChange = onBufferingChange
                        )
                    }

                    override fun onSurfaceTextureSizeChanged(
                        surfaceTexture: SurfaceTexture,
                        width: Int,
                        height: Int
                    ) {
                        playerHolder.adjustAspectRatio(this@apply)
                    }

                    override fun onSurfaceTextureDestroyed(surfaceTexture: SurfaceTexture): Boolean {
                        playerHolder.release()
                        return true
                    }

                    override fun onSurfaceTextureUpdated(surfaceTexture: SurfaceTexture) = Unit
                }
            }
        }
    )
}

private class ReelPlayerHolder {
    private var mediaPlayer: MediaPlayer? = null
    private var surface: Surface? = null
    private var isPrepared: Boolean = false
    private var targetPlay: Boolean = false
    private var mediaVideoWidth: Int = 0
    private var mediaVideoHeight: Int = 0

    fun setTargetPlay(play: Boolean) {
        targetPlay = play
        val mp = mediaPlayer ?: return
        if (!isPrepared) return
        runCatching {
            if (play && !mp.isPlaying) {
                mp.start()
            } else if (!play && mp.isPlaying) {
                mp.pause()
            }
        }
    }

    fun attachAndPrepare(
        context: android.content.Context,
        textureView: TextureView,
        surfaceTexture: SurfaceTexture,
        videoUrl: String,
        onBufferingChange: (Boolean) -> Unit
    ) {
        release()
        if (videoUrl.isBlank()) {
            onBufferingChange(false)
            return
        }
        onBufferingChange(true)
        val newSurface = Surface(surfaceTexture)
        surface = newSurface

        val cache = VideoCacheManager.getInstance(context)
        val cachedPath = cache.getCachePath(videoUrl)

        val mp = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            setSurface(newSurface)
            isLooping = true
            setOnVideoSizeChangedListener { _, w, h ->
                mediaVideoWidth = w
                mediaVideoHeight = h
                adjustAspectRatio(textureView)
            }
            setOnPreparedListener { player ->
                isPrepared = true
                onBufferingChange(false)
                mediaVideoWidth = player.videoWidth
                mediaVideoHeight = player.videoHeight
                adjustAspectRatio(textureView)
                if (targetPlay) {
                    runCatching { player.start() }
                }
            }
            setOnErrorListener { _, _, _ ->
                onBufferingChange(false)
                true
            }
        }
        mediaPlayer = mp

        runCatching {
            if (!cachedPath.isNullOrBlank()) {
                mp.setDataSource(cachedPath)
            } else {
                mp.setDataSource(context, Uri.parse(videoUrl))
                cache.prefetchOrCache(videoUrl)
            }
            mp.prepareAsync()
        }.onFailure {
            runCatching {
                mp.reset()
                mp.setSurface(newSurface)
                mp.isLooping = true
                mp.setDataSource(context, Uri.parse(videoUrl))
                mp.prepareAsync()
            }.onFailure {
                onBufferingChange(false)
            }
        }
    }

    fun adjustAspectRatio(textureView: TextureView) {
        val viewWidth = textureView.width
        val viewHeight = textureView.height
        if (viewWidth <= 0 || viewHeight <= 0 || mediaVideoWidth <= 0 || mediaVideoHeight <= 0) return

        val viewRatio = viewWidth.toFloat() / viewHeight.toFloat()
        val videoRatio = mediaVideoWidth.toFloat() / mediaVideoHeight.toFloat()

        var scaleX = 1f
        var scaleY = 1f
        if (videoRatio > viewRatio) {
            scaleY = viewRatio / videoRatio
        } else {
            scaleX = videoRatio / viewRatio
        }

        val matrix = Matrix().apply {
            setScale(scaleX, scaleY, viewWidth / 2f, viewHeight / 2f)
        }
        textureView.setTransform(matrix)
    }

    fun release() {
        isPrepared = false
        runCatching {
            mediaPlayer?.stop()
        }
        runCatching {
            mediaPlayer?.release()
        }
        mediaPlayer = null
        runCatching {
            surface?.release()
        }
        surface = null
    }
}
