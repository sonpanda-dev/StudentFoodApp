package com.example.studentfood.feature.student.saved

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.studentfood.core.ui.components.StudentEmptyState
import com.example.studentfood.core.ui.components.StudentErrorState
import com.example.studentfood.domain.model.common.Image
import com.example.studentfood.domain.model.community.Post
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.feature.home.common.components.HomePlaceVerticalShimmer
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentOutlinedSmallButton
import com.example.studentfood.core.ui.theme.StudentTheme

/**
 * Giao diện stateless cho màn hình Đã lưu (quán ăn, món ăn, bài viết, video, đánh giá).
 */
@Composable
fun SavedScreen(
    uiState: SavedUiState,
    onFilterSelected: (SavedFilter) -> Unit,
    onRetry: () -> Unit,
    onItemClick: (SavedItem) -> Unit,
    onRequestRemove: (SavedItem) -> Unit,
    onDismissRemoveDialog: () -> Unit,
    onConfirmRemove: () -> Unit,
    onToggleExpand: (String) -> Unit,
    onPostLike: (SavedItem.PostItem) -> Unit,
    onPostComment: (SavedItem.PostItem) -> Unit,
    onPostShare: (SavedItem.PostItem) -> Unit,
    onPostImageClick: (post: Post, imageUrl: String, position: Int) -> Unit,
    onReviewLike: (SavedItem.ReviewItem) -> Unit,
    onReviewComment: (SavedItem.ReviewItem) -> Unit,
    onReviewShare: (SavedItem.ReviewItem) -> Unit,
    onReviewMediaClick: (image: Image, position: Int) -> Unit,
    onDealShare: (SavedItem.DealItem) -> Unit = {},
    onDealVoteValid: (SavedItem.DealItem) -> Unit = {},
    onDealVoteExpired: (SavedItem.DealItem) -> Unit = {}
) {
    val dimens = StudentTheme.dimens
    val density = LocalDensity.current
    val isTablet = LocalConfiguration.current.screenWidthDp >= 600
    val totalSpan = if (isTablet) 4 else 2
    val navBarBottomDp = with(density) { WindowInsets.navigationBars.getBottom(density).toDp() }
    val bottomContentPadding = navBarBottomDp + 88.dp

    StudentAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Header gọn gàng đồng bộ toàn app
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = dimens.spacingL,
                        end = dimens.spacingL,
                        top = dimens.spacingM,
                        bottom = dimens.spacingXs
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Đã lưu",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (!uiState.isLoading && uiState.items.isNotEmpty()) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.tertiaryContainer
                    ) {
                        Text(
                            text = "${uiState.items.size} mục",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Hàng Chip lọc danh mục
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = dimens.spacingL),
                horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)
            ) {
                items(SavedFilter.entries, key = { it.key }) { filter ->
                    val selected = uiState.selectedFilter == filter
                    FilterChip(
                        selected = selected,
                        onClick = { onFilterSelected(filter) },
                        label = {
                            Text(
                                text = filter.label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            )
                        },
                        shape = CircleShape,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            containerColor = MaterialTheme.colorScheme.surface,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = MaterialTheme.colorScheme.outlineVariant,
                            selectedBorderColor = Color.Transparent
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(dimens.spacingXs))

            // Nội dung chính: Shimmer (chỉ khi chưa có dữ liệu) / Lỗi / Trống / Grid responsive
            when {
                uiState.isLoading && uiState.items.isEmpty() -> {
                    HomePlaceVerticalShimmer(
                        count = 5,
                        modifier = Modifier.padding(top = dimens.spacingS)
                    )
                }

                !uiState.errorMessage.isNullOrBlank() -> {
                    SavedEmptyOrErrorState(
                        title = uiState.errorMessage,
                        subtitle = "Vui lòng kiểm tra kết nối hoặc thử tải lại.",
                        showRetry = true,
                        onRetry = onRetry,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = bottomContentPadding)
                    )
                }

                uiState.items.isEmpty() -> {
                    SavedEmptyOrErrorState(
                        title = "Chưa có mục nào được lưu",
                        subtitle = "Nhấn biểu tượng lưu trên quán ăn, món ăn, bài viết hoặc video để xem lại nhanh tại đây.",
                        showRetry = false,
                        onRetry = {},
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = bottomContentPadding)
                    )
                }

                else -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(totalSpan),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = dimens.spacingM,
                            end = dimens.spacingM,
                            top = dimens.spacingXs,
                            bottom = bottomContentPadding
                        ),
                        horizontalArrangement = Arrangement.spacedBy(dimens.spacingS),
                        verticalArrangement = Arrangement.spacedBy(dimens.spacingS)
                    ) {
                        items(
                            items = uiState.items,
                            key = { it.stableKey },
                            span = { item ->
                                if (item is SavedItem.VideoItem) {
                                    GridItemSpan(1)
                                } else {
                                    GridItemSpan(2)
                                }
                            }
                        ) { item ->
                            when (item) {
                                is SavedItem.PlaceItem -> SavedPlaceCard(
                                    item = item,
                                    onClick = { onItemClick(item) },
                                    onRemoveClick = { onRequestRemove(item) }
                                )

                                is SavedItem.DealItem -> SavedDealCard(
                                    item = item,
                                    onClick = { onItemClick(item) },
                                    onRemoveClick = { onRequestRemove(item) },
                                    onShareClick = { onDealShare(item) },
                                    onVoteValidClick = { onDealVoteValid(item) },
                                    onVoteExpiredClick = { onDealVoteExpired(item) }
                                )

                                is SavedItem.FoodItem -> SavedFoodCard(
                                    item = item,
                                    onClick = { onItemClick(item) },
                                    onRemoveClick = { onRequestRemove(item) }
                                )

                                is SavedItem.PostItem -> SavedPostCard(
                                    item = item,
                                    isExpanded = uiState.expandedKeys.contains(item.stableKey),
                                    onToggleExpand = { onToggleExpand(item.stableKey) },
                                    onClick = { onItemClick(item) },
                                    onRemoveClick = { onRequestRemove(item) },
                                    onLikeClick = { onPostLike(item) },
                                    onCommentClick = { onPostComment(item) },
                                    onShareClick = { onPostShare(item) },
                                    onImageClick = { url, pos -> onPostImageClick(item.post, url, pos) }
                                )

                                is SavedItem.ReviewItem -> SavedReviewCard(
                                    item = item,
                                    isExpanded = uiState.expandedKeys.contains(item.stableKey),
                                    onToggleExpand = { onToggleExpand(item.stableKey) },
                                    onClick = { onItemClick(item) },
                                    onRemoveClick = { onRequestRemove(item) },
                                    onLikeClick = { onReviewLike(item) },
                                    onCommentClick = { onReviewComment(item) },
                                    onShareClick = { onReviewShare(item) },
                                    onMediaClick = onReviewMediaClick
                                )

                                is SavedItem.VideoItem -> SavedVideoCard(
                                    item = item,
                                    onClick = { onItemClick(item) },
                                    onRemoveClick = { onRequestRemove(item) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Hộp thoại xác nhận bỏ lưu
    if (uiState.itemPendingDelete != null) {
        AlertDialog(
            onDismissRequest = onDismissRemoveDialog,
            title = {
                Text(
                    text = "Xóa khỏi mục đã lưu",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Text(
                    text = "Bạn có chắc chắn muốn xóa mục này khỏi danh sách đã lưu?",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(onClick = onConfirmRemove) {
                    Text(
                        text = "Xóa",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissRemoveDialog) {
                    Text(text = "Hủy")
                }
            }
        )
    }
}

@Composable
private fun SavedEmptyOrErrorState(
    title: String,
    subtitle: String,
    showRetry: Boolean,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (showRetry) {
        StudentErrorState(
            title = title,
            message = subtitle,
            onRetry = onRetry,
            modifier = modifier
        )
    } else {
        StudentEmptyState(
            title = title,
            message = subtitle,
            modifier = modifier,
            icon = Icons.Rounded.BookmarkBorder,
            iconContainerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
            iconTint = MaterialTheme.colorScheme.onTertiaryContainer
        )
    }
}

// ==================== PREVIEWS ====================

private fun previewSavedItems(): List<SavedItem> = listOf(
    SavedItem.PlaceItem(
        Place().apply {
            placeId = "1"
            name = "Cơm Tấm Sườn Bì Chả Sinh Viên"
            address = "144 Xuân Thủy, Cầu Giấy, Hà Nội"
            rating = 4.8f
            totalReviews = 95
            type = Place.PlaceType.RESTAURANT
        }
    ),
    SavedItem.VideoItem(
        Post().apply {
            postId = "v1"
            userName = "Minh Anh"
            content = "Review quán bún đậu 30k siêu đầy đặn gần ĐH Quốc Gia"
            likeCount = 1240
        },
        likeCount = 1240
    ),
    SavedItem.VideoItem(
        Post().apply {
            postId = "v2"
            userName = "Tuấn Kiệt"
            content = "Top 3 quán trà sữa sinh viên giá rẻ khu Bách Khoa"
            likeCount = 540
        },
        likeCount = 540
    )
)

@Preview(showBackground = true, showSystemUi = true, name = "Saved Screen - Light")
@Composable
private fun SavedScreenLightPreview() {
    StudentTheme(darkTheme = false) {
        SavedScreen(
            uiState = SavedUiState(items = previewSavedItems()),
            onFilterSelected = {},
            onRetry = {},
            onItemClick = {},
            onRequestRemove = {},
            onDismissRemoveDialog = {},
            onConfirmRemove = {},
            onToggleExpand = {},
            onPostLike = {},
            onPostComment = {},
            onPostShare = {},
            onPostImageClick = { _, _, _ -> },
            onReviewLike = {},
            onReviewComment = {},
            onReviewShare = {},
            onReviewMediaClick = { _, _ -> }
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Saved Screen - Dark")
@Composable
private fun SavedScreenDarkPreview() {
    StudentTheme(darkTheme = true) {
        SavedScreen(
            uiState = SavedUiState(
                selectedFilter = SavedFilter.PLACES,
                items = emptyList()
            ),
            onFilterSelected = {},
            onRetry = {},
            onItemClick = {},
            onRequestRemove = {},
            onDismissRemoveDialog = {},
            onConfirmRemove = {},
            onToggleExpand = {},
            onPostLike = {},
            onPostComment = {},
            onPostShare = {},
            onPostImageClick = { _, _, _ -> },
            onReviewLike = {},
            onReviewComment = {},
            onReviewShare = {},
            onReviewMediaClick = { _, _ -> }
        )
    }
}
