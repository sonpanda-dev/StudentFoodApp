package com.example.studentfood.feature.community.group

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.studentfood.R
import com.example.studentfood.domain.model.community.Post
import com.example.studentfood.domain.model.user.University
import com.example.studentfood.feature.community.common.CommunityGuestPrompt
import com.example.studentfood.feature.community.common.CommunityPostCard
import com.example.studentfood.feature.community.common.PostCardModel
import com.example.studentfood.feature.community.common.formatCompactCount
import com.example.studentfood.feature.home.common.components.HomePlaceVerticalShimmer
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentTheme

/**
 * Giao diện stateless cho Tab Nhóm Trường Đại Học (`group/`).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupFeedScreen(
    hasUniversity: Boolean,
    university: University?,
    currentUserAvatar: String?,
    memberCount: Int,
    postCount: Int,
    posts: List<PostCardModel>,
    expandedPostIds: Set<String>,
    isLoading: Boolean,
    onSelectUniversityClick: () -> Unit,
    onRefresh: () -> Unit,
    onCreatePostClick: () -> Unit,
    onToggleExpand: (String) -> Unit,
    onLikeClick: (PostCardModel) -> Unit,
    onCommentClick: (Post) -> Unit,
    onShareClick: (PostCardModel) -> Unit,
    onSaveClick: (PostCardModel) -> Unit,
    onAvatarClick: (Post) -> Unit,
    onImageClick: (String) -> Unit,
    onVideoClick: (String) -> Unit
) {
    val dimens = StudentTheme.dimens
    val density = LocalDensity.current
    val navBarBottomDp = with(density) { WindowInsets.navigationBars.getBottom(density).toDp() }
    val bottomPadding = navBarBottomDp + 24.dp

    if (!hasUniversity && !isLoading) {
        CommunityGuestPrompt(
            icon = Icons.Rounded.School,
            title = "Bạn chưa chọn trường đại học",
            description = "Hãy chọn trường đại học của bạn để tham gia cộng đồng sinh viên và khám phá bài viết quanh trường.",
            actionText = "Chọn trường đại học",
            onActionClick = onSelectUniversityClick
        )
        return
    }

    PullToRefreshBox(
        isRefreshing = isLoading && posts.isNotEmpty(),
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = dimens.spacingM,
                end = dimens.spacingM,
                top = dimens.spacingS,
                bottom = bottomPadding
            ),
            verticalArrangement = Arrangement.spacedBy(dimens.spacingS)
        ) {
            // 1. Header trường đại học + thống kê + thanh đăng bài nhanh
            item(key = "university_header") {
                UniversityGroupHeaderCard(
                    university = university,
                    currentUserAvatar = currentUserAvatar,
                    memberCount = memberCount,
                    postCount = postCount,
                    onCreatePostClick = onCreatePostClick
                )
            }

            // 2. Tiêu đề danh sách bài viết
            item(key = "feed_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Bài viết từ sinh viên trường",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Mới nhất",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            }

            // 3. Nội dung bài viết / shimmer / rỗng
            when {
                isLoading && posts.isEmpty() -> {
                    item(key = "shimmer") {
                        HomePlaceVerticalShimmer(count = 3)
                    }
                }

                posts.isEmpty() -> {
                    item(key = "empty") {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = dimens.spacingXs),
                            shape = RoundedCornerShape(dimens.radiusL),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                dimens.borderWidthS,
                                MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = dimens.spacingXl, vertical = dimens.spacing2xl),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(56.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.EditNote,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(dimens.spacingM))
                                Text(
                                    text = "Chưa có bài viết nào trong nhóm trường",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(dimens.spacingXs))
                                Text(
                                    text = "Chia sẻ quán ăn ngon, góc học tập hay review đầu tiên cho sinh viên cùng trường!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(dimens.spacingL))
                                Button(
                                    onClick = onCreatePostClick,
                                    shape = CircleShape,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
                                ) {
                                    Text(
                                        text = "Đăng bài viết đầu tiên",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        }
                    }
                }

                else -> {
                    items(
                        items = posts,
                        key = { it.stableId }
                    ) { model ->
                        CommunityPostCard(
                            model = model,
                            isExpanded = expandedPostIds.contains(model.stableId),
                            onToggleExpand = { onToggleExpand(model.stableId) },
                            onLikeClick = { onLikeClick(model) },
                            onCommentClick = { onCommentClick(model.post) },
                            onShareClick = { onShareClick(model) },
                            onSaveClick = { onSaveClick(model) },
                            onAvatarClick = { onAvatarClick(model.post) },
                            onImageClick = onImageClick,
                            onVideoClick = onVideoClick
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UniversityGroupHeaderCard(
    university: University?,
    currentUserAvatar: String?,
    memberCount: Int,
    postCount: Int,
    onCreatePostClick: () -> Unit
) {
    val dimens = StudentTheme.dimens
    val uniName = university?.name?.takeIf { it.isNotBlank() } ?: "Cộng đồng trường đại học"
    val shortName = university?.shortName?.takeIf { it.isNotBlank() }
    val province = university?.province?.takeIf { it.isNotBlank() } ?: "Việt Nam"
    val address = university?.address?.takeIf { it.isNotBlank() }

    Column(verticalArrangement = Arrangement.spacedBy(dimens.spacingS)) {
        // Banner + thông tin trường + 3 cột thống kê
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(dimens.radiusL),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(104.dp)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                                    MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                                )
                            )
                        )
                ) {
                    // Nền mờ dịu tinh tế khi trường chưa có ảnh bìa riêng (không dùng ảnh mẫu)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        MaterialTheme.colorScheme.surface.copy(alpha = 0.35f)
                                    )
                                )
                            )
                    )

                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(dimens.spacingM),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(2.dp, MaterialTheme.colorScheme.surface),
                            modifier = Modifier.size(54.dp)
                        ) {
                            AsyncImage(
                                model = university?.logoUrl?.takeIf { it.isNotBlank() }
                                    ?: R.drawable.ic_school,
                                contentDescription = uniName,
                                placeholder = painterResource(R.drawable.ic_school),
                                error = painterResource(R.drawable.ic_school),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(4.dp)
                                    .clip(CircleShape)
                            )
                        }

                        Spacer(modifier = Modifier.width(dimens.spacingM))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = uniName,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (shortName != null) {
                                Spacer(modifier = Modifier.height(3.dp))
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary
                                ) {
                                    Text(
                                        text = shortName,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                if (address != null) {
                    Text(
                        text = address,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(
                            start = dimens.spacingM,
                            end = dimens.spacingM,
                            top = dimens.spacingS
                        )
                    )
                }

                // 3 cột thống kê
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(dimens.spacingM),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    UniversityStatCol(
                        value = formatCompactCount(memberCount),
                        label = "Thành viên",
                        modifier = Modifier.weight(1f)
                    )
                    UniversityStatCol(
                        value = postCount.toString(),
                        label = "Bài viết",
                        modifier = Modifier.weight(1f)
                    )
                    UniversityStatCol(
                        value = province,
                        label = "Khu vực",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Prompt đăng bài nhóm trường
        Surface(
            modifier = Modifier.fillMaxWidth(),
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
                        model = currentUserAvatar?.takeIf { it.isNotBlank() } ?: R.drawable.ic_user_bg,
                        contentDescription = null,
                        placeholder = painterResource(R.drawable.ic_user_bg),
                        error = painterResource(R.drawable.ic_user_bg),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    )
                    Spacer(modifier = Modifier.width(dimens.spacingS))
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp),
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
                                text = if (shortName != null) {
                                    "Chia sẻ với sinh viên $shortName hôm nay..."
                                } else {
                                    "Chia sẻ với sinh viên trường hôm nay..."
                                },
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

                Row(modifier = Modifier.fillMaxWidth()) {
                    QuickGroupAction(
                        icon = Icons.Rounded.PhotoLibrary,
                        label = "Ảnh / Video",
                        tint = MaterialTheme.colorScheme.primary,
                        onClick = onCreatePostClick,
                        modifier = Modifier.weight(1f)
                    )
                    QuickGroupAction(
                        icon = Icons.Rounded.RateReview,
                        label = "Review quán",
                        tint = MaterialTheme.colorScheme.primary,
                        onClick = onCreatePostClick,
                        modifier = Modifier.weight(1f)
                    )
                    QuickGroupAction(
                        icon = Icons.Rounded.Forum,
                        label = "Thảo luận",
                        tint = MaterialTheme.colorScheme.tertiary,
                        onClick = onCreatePostClick,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun UniversityStatCol(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun QuickGroupAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

// ==================== PREVIEWS ====================

@Preview(showBackground = true, showSystemUi = true, name = "Group Feed - Light")
@Composable
private fun GroupFeedLightPreview() {
    val uni = University("u1", "Đại học Giao thông Vận tải", "UTC", "Hà Nội").apply {
        address = "Số 3 Cầu Giấy, Láng Thượng, Đống Đa, Hà Nội"
    }
    StudentTheme(darkTheme = false) {
        StudentAmbientBackground {
            GroupFeedScreen(
                hasUniversity = true,
                university = uni,
                currentUserAvatar = null,
                memberCount = 1280,
                postCount = 46,
                posts = emptyList(),
                expandedPostIds = emptySet(),
                isLoading = false,
                onSelectUniversityClick = {},
                onRefresh = {},
                onCreatePostClick = {},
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

@Preview(showBackground = true, showSystemUi = true, name = "Group Feed - Dark")
@Composable
private fun GroupFeedDarkPreview() {
    StudentTheme(darkTheme = true) {
        StudentAmbientBackground {
            GroupFeedScreen(
                hasUniversity = false,
                university = null,
                currentUserAvatar = null,
                memberCount = 0,
                postCount = 0,
                posts = emptyList(),
                expandedPostIds = emptySet(),
                isLoading = false,
                onSelectUniversityClick = {},
                onRefresh = {},
                onCreatePostClick = {},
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
