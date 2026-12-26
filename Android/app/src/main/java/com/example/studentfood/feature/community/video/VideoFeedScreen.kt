package com.example.studentfood.feature.community.video

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.studentfood.R
import com.example.studentfood.domain.model.community.Post
import com.example.studentfood.feature.community.common.CommunityGuestPrompt
import com.example.studentfood.feature.community.common.PostCardModel
import com.example.studentfood.feature.community.common.formatCompactCount
import com.example.studentfood.core.ui.theme.StudentTheme
import kotlinx.coroutines.delay

/**
 * Giao diện stateless dạng Reels cuộn dọc ([VerticalPager]) cho tab Video Ngắn.
 */
@Composable
fun VideoFeedScreen(
    videos: List<PostCardModel>,
    isLoading: Boolean,
    pagerState: PagerState,
    onCreateVideoClick: () -> Unit,
    onLikeClick: (PostCardModel) -> Unit,
    onDoubleTapLike: (PostCardModel) -> Unit,
    onCommentClick: (Post) -> Unit,
    onSaveClick: (PostCardModel) -> Unit,
    onShareClick: (PostCardModel) -> Unit,
    onAvatarClick: (Post) -> Unit,
    onFollowClick: (Post) -> Unit,
    videoSurfaceContent: @Composable BoxScope.(
        post: Post,
        isCurrentPage: Boolean,
        isUserPaused: Boolean,
        onBufferingChange: (Boolean) -> Unit
    ) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        when {
            isLoading && videos.isEmpty() -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            videos.isEmpty() -> {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    CommunityGuestPrompt(
                        icon = Icons.Rounded.Videocam,
                        title = "Chưa có video ngắn nào",
                        description = "Hãy là người đầu tiên chia sẻ khoảnh khắc ẩm thực hấp dẫn cùng sinh viên!",
                        actionText = "Tạo video ngay",
                        onActionClick = onCreateVideoClick
                    )
                }
            }

            else -> {
                VerticalPager(
                    state = pagerState,
                    beyondViewportPageCount = 1,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    val model = videos[page]
                    val isCurrentPage = pagerState.currentPage == page
                    VideoReelPage(
                        model = model,
                        isCurrentPage = isCurrentPage,
                        onLikeClick = { onLikeClick(model) },
                        onDoubleTapLike = { onDoubleTapLike(model) },
                        onCommentClick = { onCommentClick(model.post) },
                        onSaveClick = { onSaveClick(model) },
                        onShareClick = { onShareClick(model) },
                        onAvatarClick = { onAvatarClick(model.post) },
                        onFollowClick = { onFollowClick(model.post) },
                        videoSurfaceContent = videoSurfaceContent
                    )
                }
            }
        }
    }
}

@Composable
private fun VideoReelPage(
    model: PostCardModel,
    isCurrentPage: Boolean,
    onLikeClick: () -> Unit,
    onDoubleTapLike: () -> Unit,
    onCommentClick: () -> Unit,
    onSaveClick: () -> Unit,
    onShareClick: () -> Unit,
    onAvatarClick: () -> Unit,
    onFollowClick: () -> Unit,
    videoSurfaceContent: @Composable BoxScope.(
        post: Post,
        isCurrentPage: Boolean,
        isUserPaused: Boolean,
        onBufferingChange: (Boolean) -> Unit
    ) -> Unit
) {
    val post = model.post
    var isUserPaused by remember(model.stableId, isCurrentPage) { mutableStateOf(false) }
    var isBuffering by remember(model.stableId) { mutableStateOf(true) }
    var showHeartBurst by remember { mutableStateOf(false) }

    LaunchedEffect(showHeartBurst) {
        if (showHeartBurst) {
            delay(650)
            showHeartBurst = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(model.stableId) {
                detectTapGestures(
                    onTap = { isUserPaused = !isUserPaused },
                    onDoubleTap = {
                        showHeartBurst = true
                        onDoubleTapLike()
                    },
                    onLongPress = { onShareClick() }
                )
            }
    ) {
        // 1. Video playback surface (TextureView + MediaPlayer)
        videoSurfaceContent(post, isCurrentPage, isUserPaused) { buffering ->
            isBuffering = buffering
        }

        // 2. Gradient scrim dưới chân để chữ luôn dễ đọc
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(220.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f))
                    )
                )
        )

        // 3. Loading indicator khi video đang đệm
        if (isBuffering && isCurrentPage && !isUserPaused) {
            CircularProgressIndicator(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(36.dp),
                color = Color.White,
                strokeWidth = 3.dp
            )
        }

        // 4. Icon Play ở giữa khi người dùng tạm dừng
        AnimatedVisibility(
            visible = isUserPaused,
            enter = fadeIn(tween(150)) + scaleIn(tween(150)),
            exit = fadeOut(tween(150)) + scaleOut(tween(150)),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Surface(
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.45f),
                modifier = Modifier.size(64.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Tiếp tục phát",
                        tint = Color.White,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
        }

        // 5. Hiệu ứng tim khi chạm đúp
        AnimatedVisibility(
            visible = showHeartBurst,
            enter = fadeIn(tween(120)) + scaleIn(tween(180)),
            exit = fadeOut(tween(240)) + scaleOut(tween(240)),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Icon(
                imageVector = Icons.Rounded.Favorite,
                contentDescription = null,
                tint = Color(0xFFFF3B5C),
                modifier = Modifier.size(92.dp)
            )
        }

        // 6. Cột nút tương tác bên phải
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 12.dp, bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Avatar + nút Follow
            Box(contentAlignment = Alignment.BottomCenter) {
                AsyncImage(
                    model = post.userAvatar?.takeIf { it.isNotBlank() } ?: R.drawable.ic_user_bg,
                    contentDescription = post.userName,
                    placeholder = painterResource(R.drawable.ic_user_bg),
                    error = painterResource(R.drawable.ic_user_bg),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .padding(bottom = 8.dp)
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(Color.DarkGray)
                        .clickable(onClick = onAvatarClick)
                )
                if (!post.isFollowing) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(20.dp)
                            .clickable(onClick = onFollowClick)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Theo dõi",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            ReelActionIcon(
                icon = if (model.isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                count = formatCompactCount(model.likeCount),
                tint = if (model.isLiked) Color(0xFFFF3B5C) else Color.White,
                onClick = onLikeClick
            )

            ReelActionIcon(
                icon = Icons.Rounded.ChatBubble,
                count = formatCompactCount(model.commentCount),
                tint = Color.White,
                onClick = onCommentClick
            )

            ReelActionIcon(
                icon = if (model.isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                count = formatCompactCount(model.saveCount),
                tint = if (model.isSaved) Color(0xFFFFCA28) else Color.White,
                onClick = onSaveClick
            )

            ReelActionIcon(
                icon = Icons.Rounded.Share,
                count = formatCompactCount(model.shareCount),
                tint = Color.White,
                onClick = onShareClick
            )
        }

        // 7. Thông tin tác giả, vị trí, caption và âm thanh góc dưới trái
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(0.78f)
                .navigationBarsPadding()
                .padding(start = 16.dp, bottom = 24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable(onClick = onAvatarClick)
            ) {
                Text(
                    text = "@${post.userName?.takeIf { it.isNotBlank() } ?: "sinh_vien"}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (post.userBadge == "Sinh viên chính hiệu") {
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        painter = painterResource(R.drawable.ic_badge_student),
                        contentDescription = "Sinh viên chính hiệu",
                        tint = Color.Unspecified,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            val location = post.location?.takeIf { it.isNotBlank() }
            if (location != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(R.drawable.ic_location),
                        contentDescription = null,
                        tint = Color(0xFF69F0AE),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = location,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.9f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            val caption = post.content?.trim().orEmpty()
            if (caption.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = caption,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ReelActionIcon(
    icon: ImageVector,
    count: String,
    tint: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(30.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = count,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = Color.White
        )
    }
}

// ==================== PREVIEWS ====================

@Preview(showBackground = true, showSystemUi = true, name = "Video Feed - Dark Reels")
@Composable
private fun VideoFeedDarkPreview() {
    val sample = listOf(
        PostCardModel(
            Post().apply {
                postId = "v1"
                userName = "Thanh Thảo"
                location = "Cầu Giấy, Hà Nội"
                content = "Review quán bún đậu 30k siêu ngon ngay cổng sau trường #monngon"
                likeCount = 1280
                commentCount = 45
                saveCount = 86
                shareCount = 19
                isLiked = true
            }
        )
    )
    StudentTheme(darkTheme = true) {
        VideoFeedScreen(
            videos = sample,
            isLoading = false,
            pagerState = rememberPagerState { sample.size },
            onCreateVideoClick = {},
            onLikeClick = {},
            onDoubleTapLike = {},
            onCommentClick = {},
            onSaveClick = {},
            onShareClick = {},
            onAvatarClick = {},
            onFollowClick = {}
        ) { _, _, _, _ ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF1F2421))
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Video Feed Empty - Light")
@Composable
private fun VideoFeedEmptyLightPreview() {
    StudentTheme(darkTheme = false) {
        VideoFeedScreen(
            videos = emptyList(),
            isLoading = false,
            pagerState = rememberPagerState { 0 },
            onCreateVideoClick = {},
            onLikeClick = {},
            onDoubleTapLike = {},
            onCommentClick = {},
            onSaveClick = {},
            onShareClick = {},
            onAvatarClick = {},
            onFollowClick = {}
        ) { _, _, _, _ -> }
    }
}
