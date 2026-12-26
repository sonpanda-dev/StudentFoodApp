package com.example.studentfood.feature.place.place_detail.review

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.studentfood.R
import com.example.studentfood.core.utils.TimeUtils
import com.example.studentfood.domain.model.common.Image
import com.example.studentfood.domain.model.place.Review
import com.example.studentfood.core.ui.theme.StudentTheme
import java.util.Locale
import kotlin.math.roundToInt


@Immutable
data class ReviewCardUi(
    val review: Review,
    val reviewId: String,
    val authorName: String,
    val authorAvatar: String?,
    val isOwnedByCurrentUser: Boolean,
    val isLiked: Boolean,
    val likeCount: Int,
    val commentCount: Int,
    val isShared: Boolean,
    val shareCount: Int,
    val isSaved: Boolean,
    val saveCount: Int,
    val ownerReply: String?,
    val ownerReplyTime: Long
)

@Immutable
data class ReviewScreenUiState(
    val title: String = "Đánh giá",
    val showingMyReviews: Boolean = false,
    val isLoading: Boolean = false,
    val averageRating: Float = 0f,
    val totalReviews: Int = 0,
    val starCounts: List<Int> = listOf(0, 0, 0, 0, 0, 0),
    val selectedTab: Int = 0,
    val selectedStar: Int = 0,
    val reviews: List<ReviewCardUi> = emptyList(),
    val highlightedReviewId: String? = null,
    val currentUserAvatar: String? = null,
    val existingUserReviewRating: Float? = null
)

@Composable
fun ReviewScreen(
    uiState: ReviewScreenUiState,
    listState: LazyListState = rememberLazyListState(),
    onBackClick: () -> Unit,
    onTabSelect: (Int) -> Unit,
    onStarFilterSelect: (Int) -> Unit,
    onOpenWriteReview: () -> Unit,
    onLikeClick: (ReviewCardUi) -> Unit,
    onCommentClick: (ReviewCardUi) -> Unit,
    onShareClick: (ReviewCardUi) -> Unit,
    onSaveClick: (ReviewCardUi) -> Unit,
    onEditClick: (ReviewCardUi) -> Unit,
    onDeleteClick: (ReviewCardUi) -> Unit,
    onReportClick: (ReviewCardUi) -> Unit,
    onImageClick: (String) -> Unit,
    onVideoClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    val expandedIds = remember { mutableStateOf(setOf<String>()) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Quay lại",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = uiState.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        bottomBar = {
            if (!uiState.showingMyReviews) {
                WriteReviewBottomBar(
                    userAvatarUrl = uiState.currentUserAvatar,
                    existingRating = uiState.existingUserReviewRating,
                    onClick = onOpenWriteReview
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = dimens.spacingL)
        ) {
            if (!uiState.showingMyReviews) {
                item(key = "rating_summary") {
                    RatingSummarySection(
                        averageRating = uiState.averageRating,
                        totalReviews = uiState.totalReviews,
                        starCounts = uiState.starCounts
                    )
                }

                item(key = "filter_tabs") {
                    val tabs = listOf("Tất cả", "Có hình ảnh", "Nhiều tương tác")
                    TabRow(
                        selectedTabIndex = uiState.selectedTab.coerceIn(0, tabs.lastIndex),
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        tabs.forEachIndexed { idx, label ->
                            val isSelected = uiState.selectedTab == idx
                            Tab(
                                selected = isSelected,
                                onClick = { onTabSelect(idx) },
                                text = {
                                    Text(
                                        text = label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        fontWeight = FontWeight.Normal,
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                            )
                        }
                    }
                }

                item(key = "star_filter_bar") {
                    StarFilterBar(
                        starCounts = uiState.starCounts,
                        selectedStar = uiState.selectedStar,
                        onStarSelect = onStarFilterSelect
                    )
                }
            }

            if (uiState.isLoading) {
                items(3, key = { "shimmer_$it" }) {
                    ReviewShimmerItem()
                }
            } else if (uiState.reviews.isEmpty()) {
                item(key = "empty_reviews") {
                    val hasActiveFilter = uiState.selectedStar > 0 || uiState.selectedTab > 0
                    val emptyMsg = if (uiState.totalReviews > 0 && hasActiveFilter) {
                        "Chưa có đánh giá nào khớp với bộ lọc"
                    } else if (uiState.showingMyReviews) {
                        "Bạn chưa viết bài đánh giá nào."
                    } else {
                        "Quán này chưa có đánh giá nào.\nBạn đã từng ăn ở đây chưa? Hãy là người đầu tiên chia sẻ cảm nhận nhé! ✨"
                    }
                    Text(
                        text = emptyMsg,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = dimens.spacing2xl, vertical = dimens.spacing3xl)
                    )
                }
            } else {
                items(
                    items = uiState.reviews,
                    key = { it.reviewId }
                ) { card ->
                    val isExpanded = expandedIds.value.contains(card.reviewId)
                    val isHighlighted = !uiState.highlightedReviewId.isNullOrBlank() &&
                        uiState.highlightedReviewId == card.reviewId
                    ReviewItemCard(
                        model = card,
                        isExpanded = isExpanded,
                        isHighlighted = isHighlighted,
                        onToggleExpand = {
                            expandedIds.value = if (isExpanded) {
                                expandedIds.value - card.reviewId
                            } else {
                                expandedIds.value + card.reviewId
                            }
                        },
                        onLikeClick = { onLikeClick(card) },
                        onCommentClick = { onCommentClick(card) },
                        onShareClick = { onShareClick(card) },
                        onSaveClick = { onSaveClick(card) },
                        onEditClick = { onEditClick(card) },
                        onDeleteClick = { onDeleteClick(card) },
                        onReportClick = { onReportClick(card) },
                        onImageClick = onImageClick,
                        onVideoClick = onVideoClick
                    )
                }
            }
        }
    }
}

// ==================== RATING SUMMARY ====================

@Composable
private fun RatingSummarySection(
    averageRating: Float,
    totalReviews: Int,
    starCounts: List<Int>
) {
    val dimens = StudentTheme.dimens
    val countsTotal = (1..5).sumOf { starCounts.getOrElse(it) { 0 } }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimens.spacingL),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left average score column
            Column(
                modifier = Modifier.padding(end = dimens.spacingXl),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (totalReviews > 0) {
                        String.format(Locale.getDefault(), "%.1f", averageRating)
                    } else {
                        "0.0"
                    },
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    val filledCount = if (totalReviews > 0) averageRating.roundToInt() else 0
                    for (i in 1..5) {
                        Icon(
                            imageVector = if (i <= filledCount) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                            contentDescription = null,
                            tint = StudentTheme.colors.starGold,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.review_count_format, totalReviews),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = dimens.spacing3xs)
                )
            }

            // Right breakdown bars (5 -> 1)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (star in 5 downTo 1) {
                    val count = starCounts.getOrElse(star) { 0 }
                    val progress = if (countsTotal > 0) count.toFloat() / countsTotal.toFloat() else 0f
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = star.toString(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.width(12.dp)
                        )
                        Icon(
                            painter = painterResource(R.drawable.ic_star),
                            contentDescription = null,
                            tint = StudentTheme.colors.starGold,
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .size(14.dp)
                        )
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(CircleShape),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                        Text(
                            text = count.toString(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.End,
                            modifier = Modifier.width(34.dp)
                        )
                    }
                }
            }
        }
    }
}

// ==================== STAR FILTER BAR ====================

@Composable
private fun StarFilterBar(
    starCounts: List<Int>,
    selectedStar: Int,
    onStarSelect: (Int) -> Unit
) {
    val dimens = StudentTheme.dimens
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = dimens.spacingS, vertical = dimens.spacingS),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        for (star in 5 downTo 1) {
            val isSelected = selectedStar == star
            val count = starCounts.getOrElse(star) { 0 }
            Card(
                onClick = { onStarSelect(star) },
                shape = RoundedCornerShape(dimens.radiusM),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    }
                ),
                border = if (isSelected) {
                    BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                } else {
                    null
                },
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = star.toString(),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Icon(
                        painter = painterResource(R.drawable.ic_star),
                        contentDescription = null,
                        tint = StudentTheme.colors.starGold,
                        modifier = Modifier
                            .padding(start = 2.dp)
                            .size(13.dp)
                    )
                    Text(
                        text = " ($count)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

// ==================== REVIEW CARD (item_review.xml) ====================

@Composable
private fun ReviewItemCard(
    model: ReviewCardUi,
    isExpanded: Boolean,
    isHighlighted: Boolean,
    onToggleExpand: () -> Unit,
    onLikeClick: () -> Unit,
    onCommentClick: () -> Unit,
    onShareClick: () -> Unit,
    onSaveClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onReportClick: () -> Unit,
    onImageClick: (String) -> Unit,
    onVideoClick: (String) -> Unit
) {
    val dimens = StudentTheme.dimens
    val r = model.review
    var menuExpanded by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(dimens.radiusM),
        colors = CardDefaults.cardColors(
            containerColor = if (isHighlighted) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = if (isHighlighted) {
            BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
        } else {
            BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant)
        },
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = dimens.spacingXs, vertical = dimens.spacing2xs)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = dimens.spacingS)
        ) {
            // Header: Avatar + Name + Time + More button + Stars/Rating/Tag
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimens.spacingM),
                verticalAlignment = Alignment.Top
            ) {
                AsyncImage(
                    model = model.authorAvatar?.takeIf { it.isNotBlank() } ?: R.drawable.ic_user_bg,
                    contentDescription = model.authorName,
                    placeholder = painterResource(R.drawable.ic_user_bg),
                    error = painterResource(R.drawable.ic_user_bg),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(dimens.avatarSizeL)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = dimens.spacingS)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = model.authorName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = TimeUtils.getTimeAgo(r.getTimestamp()),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                        Box {
                            IconButton(
                                onClick = { menuExpanded = true },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MoreHoriz,
                                    contentDescription = "Tùy chọn",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            DropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false }
                            ) {
                                if (model.isOwnedByCurrentUser) {
                                    DropdownMenuItem(
                                        text = { Text("Chỉnh sửa đánh giá") },
                                        onClick = {
                                            menuExpanded = false
                                            onEditClick()
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = "Xóa đánh giá",
                                                color = MaterialTheme.colorScheme.error
                                            )
                                        },
                                        onClick = {
                                            menuExpanded = false
                                            onDeleteClick()
                                        }
                                    )
                                } else {
                                    DropdownMenuItem(
                                        text = { Text("Báo cáo đánh giá") },
                                        onClick = {
                                            menuExpanded = false
                                            onReportClick()
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Rating stars + score + tag
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        val starCount = r.rating.roundToInt().coerceIn(0, 5)
                        for (i in 1..5) {
                            Icon(
                                imageVector = if (i <= starCount) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                contentDescription = null,
                                tint = StudentTheme.colors.starGold,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = String.format(Locale.getDefault(), "%.1f", r.rating),
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = StudentTheme.colors.starGold
                        )
                        if (!r.tag.isNullOrBlank() && isExpanded) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = r.tag!!,
                                style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        } else if (r.isEdited) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.label_edited),
                                style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Title (1 line bold)
            val displayTitle = r.displayTitle
            if (displayTitle.isNotEmpty()) {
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
                            top = dimens.spacingS
                        )
                )
            }

            // Review content (max 2 lines + Xem thêm / Thu gọn)
            val content = r.getReviewText()?.trim().orEmpty()
            if (content.isNotEmpty()) {
                var hasOverflow by remember(content) { mutableStateOf(false) }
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
                        .padding(
                            start = dimens.spacingM,
                            end = dimens.spacingM,
                            top = dimens.spacingXs
                        )
                )
                if (hasOverflow || isExpanded) {
                    Text(
                        text = if (isExpanded) "Thu gọn" else stringResource(R.string.see_more),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(top = dimens.spacing3xs)
                            .clickable(onClick = onToggleExpand)
                            .padding(horizontal = dimens.spacingM, vertical = dimens.spacing3xs)
                    )
                }
            }

            // Media collage grid (1..6+ smart grid matching ReviewImageGridAdapter)
            val mediaItems = r.images?.filterNotNull()?.filter { !it.getImageValue().isNullOrBlank() }.orEmpty()
            if (mediaItems.isNotEmpty()) {
                Spacer(modifier = Modifier.height(dimens.spacingS))
                ReviewMediaCollage(
                    media = mediaItems,
                    onImageClick = onImageClick,
                    onVideoClick = onVideoClick,
                    modifier = Modifier.padding(horizontal = dimens.spacingM)
                )
            }

            // Owner reply box
            if (!model.ownerReply.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(dimens.spacingS),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = dimens.spacingM,
                            end = dimens.spacingM,
                            top = dimens.spacingS
                        )
                ) {
                    Column(modifier = Modifier.padding(dimens.spacingS)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Phản hồi từ chủ quán",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                            if (model.ownerReplyTime > 0L) {
                                Text(
                                    text = TimeUtils.getTimeAgo(model.ownerReplyTime),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            text = model.ownerReply.trim(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(top = dimens.spacingXs)
                        )
                    }
                }
            }

            HorizontalDivider(
                thickness = dimens.dividerHeight,
                color = MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier.padding(top = dimens.spacingM)
            )

            // 4 equal-width action buttons: Like, Comment, Share, Save
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val activeColor = MaterialTheme.colorScheme.primary
                val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant

                ReviewActionButton(
                    iconRes = if (model.isLiked) R.drawable.ic_like_filled else R.drawable.ic_like,
                    label = if (model.likeCount > 0) model.likeCount.toString() else "Thích",
                    tint = if (model.isLiked) activeColor else inactiveColor,
                    onClick = onLikeClick,
                    modifier = Modifier.weight(1f)
                )
                ReviewActionButton(
                    iconRes = R.drawable.ic_comment,
                    label = if (model.commentCount > 0) model.commentCount.toString() else "Bình luận",
                    tint = inactiveColor,
                    onClick = onCommentClick,
                    modifier = Modifier.weight(1f)
                )
                ReviewActionButton(
                    iconRes = if (model.isShared) R.drawable.ic_share_filled else R.drawable.ic_share,
                    label = if (model.shareCount > 0) model.shareCount.toString() else "Chia sẻ",
                    tint = if (model.isShared) activeColor else inactiveColor,
                    onClick = onShareClick,
                    modifier = Modifier.weight(1f)
                )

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
private fun ReviewActionButton(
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

// ==================== SMART 6-ITEM COLLAGE GRID ====================

@Composable
private fun ReviewMediaCollage(
    media: List<Image>,
    onImageClick: (String) -> Unit,
    onVideoClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val total = media.size
    val display = media.take(6)
    val overflowCount = if (total > 6) total - 5 else 0

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        when (display.size) {
            1 -> {
                ReviewMediaTile(
                    image = display[0],
                    heightDp = 210,
                    overflowBadge = 0,
                    onImageClick = onImageClick,
                    onVideoClick = onVideoClick,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            2 -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    display.forEach { img ->
                        ReviewMediaTile(
                            image = img,
                            heightDp = 150,
                            overflowBadge = 0,
                            onImageClick = onImageClick,
                            onVideoClick = onVideoClick,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            3 -> {
                ReviewMediaTile(
                    image = display[0],
                    heightDp = 160,
                    overflowBadge = 0,
                    onImageClick = onImageClick,
                    onVideoClick = onVideoClick,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (i in 1..2) {
                        ReviewMediaTile(
                            image = display[i],
                            heightDp = 115,
                            overflowBadge = 0,
                            onImageClick = onImageClick,
                            onVideoClick = onVideoClick,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            4 -> {
                display.chunked(2).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        row.forEach { img ->
                            ReviewMediaTile(
                                image = img,
                                heightDp = 120,
                                overflowBadge = 0,
                                onImageClick = onImageClick,
                                onVideoClick = onVideoClick,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
            5 -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (i in 0..1) {
                        ReviewMediaTile(
                            image = display[i],
                            heightDp = 125,
                            overflowBadge = 0,
                            onImageClick = onImageClick,
                            onVideoClick = onVideoClick,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (i in 2..4) {
                        ReviewMediaTile(
                            image = display[i],
                            heightDp = 95,
                            overflowBadge = 0,
                            onImageClick = onImageClick,
                            onVideoClick = onVideoClick,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            else -> {
                display.chunked(3).forEachIndexed { rIdx, row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        row.forEachIndexed { cIdx, img ->
                            val isLastTile = rIdx == 1 && cIdx == row.lastIndex
                            ReviewMediaTile(
                                image = img,
                                heightDp = 95,
                                overflowBadge = if (isLastTile) overflowCount else 0,
                                onImageClick = onImageClick,
                                onVideoClick = onVideoClick,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReviewMediaTile(
    image: Image,
    heightDp: Int,
    overflowBadge: Int,
    onImageClick: (String) -> Unit,
    onVideoClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val value = image.getImageValue().orEmpty()
    val isVideo = image.type == Image.ImageType.VIDEO || isVideoUrl(value)

    Box(
        modifier = modifier
            .height(heightDp.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (isVideo) StudentTheme.colors.mediaDarkBg else MaterialTheme.colorScheme.surfaceVariant)
            .clickable {
                if (isVideo) onVideoClick(value) else onImageClick(value)
            }
    ) {
        AsyncImage(
            model = value,
            contentDescription = null,
            placeholder = painterResource(if (isVideo) R.drawable.img_banner1 else R.drawable.ic_placeholder),
            error = painterResource(if (isVideo) R.drawable.img_banner1 else R.drawable.ic_placeholder),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        if (isVideo) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.56f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "Phát video",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        if (overflowBadge > 0) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "+$overflowBadge",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }
        }
    }
}

private fun isVideoUrl(url: String): Boolean {
    val lower = url.lowercase(Locale.getDefault())
    return lower.endsWith(".mp4") || lower.endsWith(".mkv") || lower.endsWith(".mov") || lower.contains("video")
}

// ==================== BOTTOM WRITE REVIEW BAR ====================

@Composable
private fun WriteReviewBottomBar(
    userAvatarUrl: String?,
    existingRating: Float?,
    onClick: () -> Unit
) {
    val dimens = StudentTheme.dimens
    val promptText = if (existingRating != null) {
        "Đã đánh giá (${String.format(Locale.getDefault(), "%.1f★", existingRating)}) • Chạm để chỉnh sửa"
    } else {
        stringResource(R.string.review_input_hint)
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = dimens.spacingM, vertical = dimens.spacingS),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = userAvatarUrl?.takeIf { it.isNotBlank() } ?: R.drawable.ic_user_bg,
                contentDescription = "Ảnh đại diện",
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
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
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
            Spacer(modifier = Modifier.width(dimens.spacingXs))
            IconButton(onClick = onClick) {
                Icon(
                    painter = painterResource(R.drawable.ic_send),
                    contentDescription = "Viết đánh giá",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun ReviewShimmerItem() {
    val base = StudentTheme.colors.shimmerBase
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(base)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .width(130.dp)
                            .height(14.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(base)
                    )
                    Box(
                        modifier = Modifier
                            .width(80.dp)
                            .height(12.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(base)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(base)
            )
        }
    }
}

// ==================== PREVIEWS ====================

private fun sampleReviewScreenState(): ReviewScreenUiState {
    val sampleReview = Review().apply {
        reviewId = "r1"
        authorName = "Nguyễn Văn Sơn"
        rating = 5.0f
        title = "Cơm niêu sốt bò tiêu đen thơm giòn"
        reviewText = "Đồ ăn ở đây rất ngon, đặc biệt là món bún chả và cơm niêu. Giá cả phù hợp với sinh viên, quán sạch sẽ thoáng mát."
        tag = "#ngon #rẻ #sạch sẽ"
        likeCount = 12
        commentCount = 4
        ownerReply = "Cảm ơn bạn đã ủng hộ quán ạ! Hẹn gặp bạn lần sau nhé!"
        ownerReplyTime = System.currentTimeMillis() - 3600_000L
    }
    return ReviewScreenUiState(
        title = "Đánh giá",
        averageRating = 4.8f,
        totalReviews = 36,
        starCounts = listOf(0, 1, 1, 2, 6, 26),
        reviews = listOf(
            ReviewCardUi(
                review = sampleReview,
                reviewId = "r1",
                authorName = "Nguyễn Văn Sơn",
                authorAvatar = null,
                isOwnedByCurrentUser = true,
                isLiked = true,
                likeCount = 12,
                commentCount = 4,
                isShared = false,
                shareCount = 1,
                isSaved = false,
                saveCount = 2,
                ownerReply = sampleReview.ownerReply,
                ownerReplyTime = sampleReview.ownerReplyTime
            )
        )
    )
}

@Preview(showBackground = true, name = "ReviewScreen - Light")
@Composable
private fun ReviewScreenLightPreview() {
    StudentTheme(darkTheme = false) {
        ReviewScreen(
            uiState = sampleReviewScreenState(),
            onBackClick = {},
            onTabSelect = {},
            onStarFilterSelect = {},
            onOpenWriteReview = {},
            onLikeClick = {},
            onCommentClick = {},
            onShareClick = {},
            onSaveClick = {},
            onEditClick = {},
            onDeleteClick = {},
            onReportClick = {},
            onImageClick = {},
            onVideoClick = {}
        )
    }
}

@Preview(showBackground = true, name = "ReviewScreen - Dark")
@Composable
private fun ReviewScreenDarkPreview() {
    StudentTheme(darkTheme = true) {
        ReviewScreen(
            uiState = sampleReviewScreenState(),
            onBackClick = {},
            onTabSelect = {},
            onStarFilterSelect = {},
            onOpenWriteReview = {},
            onLikeClick = {},
            onCommentClick = {},
            onShareClick = {},
            onSaveClick = {},
            onEditClick = {},
            onDeleteClick = {},
            onReportClick = {},
            onImageClick = {},
            onVideoClick = {}
        )
    }
}
