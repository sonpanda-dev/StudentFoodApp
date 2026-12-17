package com.example.studentfood.feature.community.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.studentfood.R
import com.example.studentfood.domain.model.community.Post
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentGuestLoginCard
import com.example.studentfood.core.ui.theme.StudentTheme
import java.util.Locale


/**
 * Snapshot bất biến của [Post] để Compose recompose tức thời khi thích/lưu/chia sẻ/bình luận.
 */
data class PostCardModel(
    val post: Post,
    val isLiked: Boolean = post.isLiked,
    val likeCount: Int = post.likeCount,
    val isSaved: Boolean = post.isSaved,
    val saveCount: Int = post.saveCount,
    val isShared: Boolean = post.isShared,
    val shareCount: Int = post.shareCount,
    val commentCount: Int = post.commentCount
) {
    val stableId: String = post.postId ?: post.id ?: post.hashCode().toString()
}

fun formatCompactCount(count: Int): String = when {
    count >= 1_000_000 -> String.format(Locale.getDefault(), "%.1fM", count / 1_000_000f)
    count >= 1_000 -> String.format(Locale.getDefault(), "%.1fk", count / 1_000f)
    else -> count.toString()
}

fun formatRelativeTime(timestampMs: Long): String {
    if (timestampMs <= 0L) return "Vừa xong"
    val diff = (System.currentTimeMillis() - timestampMs).coerceAtLeast(0L)
    val minutes = diff / 60_000L
    val hours = minutes / 60L
    val days = hours / 24L
    return when {
        minutes < 1 -> "Vừa xong"
        minutes < 60 -> "$minutes phút trước"
        hours < 24 -> "$hours giờ trước"
        days < 7 -> "$days ngày trước"
        else -> "${days / 7} tuần trước"
    }
}

// ==================== TOP BAR ====================

@Composable
fun CommunityTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    avatarUrl: String? = null,
    trailingContent: @Composable RowScope.() -> Unit = {}
) {
    val dimens = StudentTheme.dimens
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = dimens.spacingS, vertical = dimens.spacingXs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Quay lại",
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
        if (avatarUrl != null) {
            AsyncImage(
                model = avatarUrl.takeIf { it.isNotBlank() } ?: R.drawable.ic_user_bg,
                contentDescription = title,
                placeholder = painterResource(R.drawable.ic_user_bg),
                error = painterResource(R.drawable.ic_user_bg),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
            Spacer(modifier = Modifier.width(dimens.spacingS))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = StudentTheme.colors.statusOpen,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        trailingContent()
    }
}

// ==================== CREATE POST PROMPT BAR ====================

@Composable
fun CommunityCreatePostBar(
    userAvatarUrl: String?,
    onCreatePostClick: () -> Unit,
    modifier: Modifier = Modifier,
    promptText: String = "Bạn đang nghĩ gì? Viết cảm nhận...",
    onCreateVideoClick: (() -> Unit)? = null
) {
    val dimens = StudentTheme.dimens
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimens.radiusM),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(dimens.spacingM)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onCreatePostClick),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = userAvatarUrl?.takeIf { it.isNotBlank() } ?: R.drawable.ic_user_bg,
                    contentDescription = "Ảnh đại diện",
                    placeholder = painterResource(R.drawable.ic_user_bg),
                    error = painterResource(R.drawable.ic_user_bg),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
                Spacer(modifier = Modifier.width(dimens.spacingS))
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = promptText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(dimens.spacingS))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .clickable(onClick = onCreatePostClick)
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PhotoLibrary,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Ảnh / Cảm nhận",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (onCreateVideoClick != null) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .clickable(onClick = onCreateVideoClick)
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Videocam,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Video ngắn",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

// ==================== COMMUNITY POST CARD ====================

@Composable
fun CommunityPostCard(
    model: PostCardModel,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onLikeClick: () -> Unit,
    onCommentClick: () -> Unit,
    onShareClick: () -> Unit,
    onSaveClick: () -> Unit,
    onAvatarClick: () -> Unit,
    onImageClick: (imageUrl: String) -> Unit,
    onVideoClick: (videoUrl: String) -> Unit,
    modifier: Modifier = Modifier,
    showMoreButton: Boolean = false,
    onMoreClick: (() -> Unit)? = null
) {
    val post = model.post
    val dimens = StudentTheme.dimens
    val badge = post.universityShortName?.takeIf { it.isNotBlank() }
        ?: post.universityName?.takeIf { it.isNotBlank() }
        ?: post.userBadge?.takeIf { it.isNotBlank() }
    val location = post.location?.takeIf { it.isNotBlank() }
    val displayTitle = post.displayTitle?.takeIf { it.isNotBlank() }
    val content = post.content?.trim().orEmpty()
    val images = post.imageUrls?.filterNotNull()?.filter { it.isNotBlank() }.orEmpty()
    val videoUrl = post.videoUrl?.takeIf { it.isNotBlank() }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimens.radiusM),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = dimens.elevationNone
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = dimens.spacingS)
        ) {
            // Header: Avatar + tên + thời gian + trường + nút More
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimens.spacingM),
                verticalAlignment = Alignment.Top
            ) {
                AsyncImage(
                    model = post.userAvatar?.takeIf { it.isNotBlank() } ?: R.drawable.ic_user_bg,
                    contentDescription = post.userName,
                    placeholder = painterResource(R.drawable.ic_user_bg),
                    error = painterResource(R.drawable.ic_user_bg),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(dimens.avatarSizeL)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable(onClick = onAvatarClick)
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = dimens.spacingS)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = post.userName?.takeIf { it.isNotBlank() } ?: "Người dùng",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .clickable(onClick = onAvatarClick)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "• ${formatRelativeTime(post.createdAt)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }

                    if (badge != null) {
                        Row(
                            modifier = Modifier.padding(top = dimens.spacing3xs),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_school),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(dimens.iconXs)
                            )
                            Spacer(modifier = Modifier.width(dimens.spacingXs))
                            Text(
                                text = badge,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                if (showMoreButton && onMoreClick != null) {
                    IconButton(
                        onClick = onMoreClick,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreHoriz,
                            contentDescription = "Tùy chọn",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (location != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = dimens.spacingM,
                            end = dimens.spacingM,
                            top = dimens.spacing3xs
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_location),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(dimens.iconXs)
                    )
                    Spacer(modifier = Modifier.width(dimens.spacingXs))
                    Text(
                        text = location,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (displayTitle != null) {
                Text(
                    text = displayTitle,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = dimens.spacingM,
                            end = dimens.spacingM,
                            top = dimens.spacingXs
                        )
                )
            }

            if (content.isNotEmpty()) {
                var hasOverflow by remember(content) { mutableStateOf(false) }
                Column(modifier = Modifier.padding(top = dimens.spacingXs)) {
                    Text(
                        text = content,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = if (isExpanded) Int.MAX_VALUE else 2,
                        overflow = TextOverflow.Ellipsis,
                        onTextLayout = { res ->
                            if (!isExpanded && res.hasVisualOverflow) hasOverflow = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = dimens.spacingM)
                    )
                    if (hasOverflow || isExpanded) {
                        Text(
                            text = if (isExpanded) "Thu gọn" else "Xem thêm",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(top = dimens.spacing3xs)
                                .clickable(onClick = onToggleExpand)
                                .padding(horizontal = dimens.spacingM, vertical = dimens.spacing3xs)
                        )
                    }
                }
            }

            // Media: Video hoặc lưới ảnh
            if (videoUrl != null) {
                Spacer(modifier = Modifier.height(dimens.spacingS))
                val cover = images.firstOrNull() ?: videoUrl
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = dimens.spacingM)
                        .height(210.dp)
                        .clip(RoundedCornerShape(dimens.radiusM))
                        .background(StudentTheme.colors.mediaDarkBg)
                        .clickable { onVideoClick(videoUrl) }
                ) {
                    AsyncImage(
                        model = cover,
                        contentDescription = "Video bài viết",
                        placeholder = painterResource(R.drawable.img_banner1),
                        error = painterResource(R.drawable.img_banner1),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.56f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Phát video",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            } else if (images.isNotEmpty()) {
                Spacer(modifier = Modifier.height(dimens.spacingS))
                PostMediaCollage(
                    images = images,
                    onImageClick = onImageClick,
                    modifier = Modifier.padding(horizontal = dimens.spacingM)
                )
            }

            HorizontalDivider(
                thickness = dimens.dividerHeight,
                color = MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier.padding(top = dimens.spacingM)
            )

            // 4 nút chia đều: Thích -> Bình luận -> Chia sẻ -> Lưu
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val activeColor = MaterialTheme.colorScheme.primary
                val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant

                PostActionItem(
                    iconRes = if (model.isLiked) R.drawable.ic_like_filled else R.drawable.ic_like,
                    label = if (model.likeCount > 0) formatCompactCount(model.likeCount) else "Thích",
                    tint = if (model.isLiked) activeColor else inactiveColor,
                    onClick = onLikeClick,
                    modifier = Modifier.weight(1f)
                )
                PostActionItem(
                    iconRes = R.drawable.ic_comment,
                    label = if (model.commentCount > 0) formatCompactCount(model.commentCount) else "Bình luận",
                    tint = inactiveColor,
                    onClick = onCommentClick,
                    modifier = Modifier.weight(1f)
                )
                PostActionItem(
                    iconRes = if (model.isShared) R.drawable.ic_share_filled else R.drawable.ic_share,
                    label = if (model.shareCount > 0) formatCompactCount(model.shareCount) else "Chia sẻ",
                    tint = if (model.isShared) activeColor else inactiveColor,
                    onClick = onShareClick,
                    modifier = Modifier.weight(1f)
                )
                // Nút lưu: dùng ic_saved_filled khi đã lưu, BookmarkBorder khi chưa lưu
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(dimens.buttonHeightS)
                        .clickable(onClick = onSaveClick)
                        .padding(horizontal = dimens.spacingXs),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (model.isSaved) {
                        Icon(
                            painter = painterResource(R.drawable.ic_saved_filled),
                            contentDescription = "Đã lưu",
                            tint = activeColor,
                            modifier = Modifier.size(dimens.iconS)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.BookmarkBorder,
                            contentDescription = "Lưu",
                            tint = inactiveColor,
                            modifier = Modifier.size(dimens.iconS)
                        )
                    }
                    Spacer(modifier = Modifier.width(dimens.spacingXs))
                    Text(
                        text = if (model.isSaved) "Đã lưu" else "Lưu",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (model.isSaved) activeColor else inactiveColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun PostActionItem(
    iconRes: Int,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    Row(
        modifier = modifier
            .height(dimens.buttonHeightS)
            .clickable(onClick = onClick)
            .padding(horizontal = dimens.spacingXs),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(dimens.iconS)
        )
        Spacer(modifier = Modifier.width(dimens.spacingXs))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun PostMediaCollage(
    images: List<String>,
    onImageClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    val shown = images.take(4)
    val remaining = (images.size - shown.size).coerceAtLeast(0)

    if (shown.size == 1) {
        AsyncImage(
            model = shown[0],
            contentDescription = null,
            placeholder = painterResource(R.drawable.img_banner1),
            error = painterResource(R.drawable.img_banner1),
            contentScale = ContentScale.Crop,
            modifier = modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(RoundedCornerShape(dimens.radiusM))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clickable { onImageClick(shown[0]) }
        )
    } else {
        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(dimens.spacing2xs)
        ) {
            val rows = shown.chunked(2)
            rows.forEachIndexed { rIdx, rowUrls ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(dimens.spacing2xs)
                ) {
                    rowUrls.forEachIndexed { cIdx, url ->
                        val flatIdx = rIdx * 2 + cIdx
                        val isLast = flatIdx == shown.lastIndex
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(132.dp)
                                .clip(RoundedCornerShape(dimens.radiusS))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { onImageClick(url) }
                        ) {
                            AsyncImage(
                                model = url,
                                contentDescription = null,
                                placeholder = painterResource(R.drawable.img_banner1),
                                error = painterResource(R.drawable.img_banner1),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            if (isLast && remaining > 0) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black.copy(alpha = 0.48f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "+$remaining",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==================== GUEST / EMPTY PROMPT CARD ====================

@Composable
fun CommunityGuestPrompt(
    icon: ImageVector,
    title: String,
    description: String,
    actionText: String,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    StudentGuestLoginCard(
        title = title,
        description = description,
        actionText = actionText,
        onActionClick = onActionClick,
        showBrandLogo = false,
        icon = icon,
        modifier = modifier
    )
}

// ==================== PREVIEWS ====================

@Preview(showBackground = true, name = "Community Post Card - Light")
@Composable
private fun CommunityComponentsLightPreview() {
    StudentTheme(darkTheme = false) {
        StudentAmbientBackground {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CommunityCreatePostBar(
                    userAvatarUrl = null,
                    onCreatePostClick = {},
                    onCreateVideoClick = {}
                )
                CommunityPostCard(
                    model = PostCardModel(
                        Post().apply {
                            postId = "1"
                            userName = "Minh Anh"
                            universityShortName = "ĐH GTVT (UTC)"
                            location = "Cầu Giấy, Hà Nội"
                            title = "Cơm niêu 35k siêu ngon cổng sau trường"
                            content = "Quán mới mở ngay ngõ 102, cơm giòn rụm, thịt xá xíu đậm đà và trà đá miễn phí cho sinh viên."
                            likeCount = 42
                            commentCount = 9
                            shareCount = 3
                            isLiked = true
                        }
                    ),
                    isExpanded = false,
                    onToggleExpand = {},
                    onLikeClick = {},
                    onCommentClick = {},
                    onShareClick = {},
                    onSaveClick = {},
                    onAvatarClick = {},
                    onImageClick = {},
                    onVideoClick = {}
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Community Post Card - Dark")
@Composable
private fun CommunityComponentsDarkPreview() {
    StudentTheme(darkTheme = true) {
        StudentAmbientBackground {
            Column(modifier = Modifier.padding(12.dp)) {
                CommunityPostCard(
                    model = PostCardModel(
                        Post().apply {
                            postId = "1"
                            userName = "Tuấn Kiệt"
                            universityShortName = "ĐH Bách Khoa"
                            content = "Gợi ý mấy quán bún chả mở khuya khu Tạ Quang Bửu ạ!"
                            likeCount = 15
                            commentCount = 4
                        }
                    ),
                    isExpanded = false,
                    onToggleExpand = {},
                    onLikeClick = {},
                    onCommentClick = {},
                    onShareClick = {},
                    onSaveClick = {},
                    onAvatarClick = {},
                    onImageClick = {},
                    onVideoClick = {}
                )
            }
        }
    }
}
