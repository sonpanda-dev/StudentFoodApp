package com.example.studentfood.feature.admin.community

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Comment
import androidx.compose.material.icons.rounded.Article
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Diversity3
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.studentfood.R
import com.example.studentfood.core.ui.theme.StudentSearchField
import com.example.studentfood.core.ui.theme.StudentTheme
import com.example.studentfood.feature.admin.common.AdminCard
import com.example.studentfood.feature.admin.common.AdminEmptyState
import com.example.studentfood.feature.admin.common.AdminErrorBanner
import com.example.studentfood.feature.admin.common.AdminFilterChipsRow
import com.example.studentfood.feature.admin.common.AdminFilterOption
import com.example.studentfood.feature.admin.common.AdminFormatters
import com.example.studentfood.feature.admin.common.AdminSkeletonCard
import com.example.studentfood.feature.admin.common.AdminStatusPill
import kotlinx.coroutines.launch
import java.util.Locale

private val POST_STATUS_OPTIONS = listOf(
    AdminFilterOption("ALL", "Tất cả"),
    AdminFilterOption("ACTIVE", "Đang hiển thị"),
    AdminFilterOption("HIDDEN", "Đã ẩn")
)

private val POST_MEDIA_OPTIONS = listOf(
    AdminFilterOption("ALL", "Mọi loại"),
    AdminFilterOption("VIDEO", "Video Reels"),
    AdminFilterOption("IMAGE", "Có ảnh"),
    AdminFilterOption("TEXT", "Chỉ chữ")
)

private val COMMENT_STATUS_OPTIONS = listOf(
    AdminFilterOption("ALL", "Tất cả"),
    AdminFilterOption("ACTIVE", "Đang hiển thị"),
    AdminFilterOption("HIDDEN", "Đã ẩn")
)

private val COMMENT_TARGET_OPTIONS = listOf(
    AdminFilterOption("ALL", "Tất cả nguồn"),
    AdminFilterOption("POST", "Bài viết"),
    AdminFilterOption("REVIEW", "Đánh giá")
)

private val SQUAD_STATUS_OPTIONS = listOf(
    AdminFilterOption("ALL", "Tất cả"),
    AdminFilterOption("ACTIVE", "Hoạt động"),
    AdminFilterOption("HIDDEN", "Đã tạm khóa")
)

private val BUDDY_STATUS_OPTIONS = listOf(
    AdminFilterOption("ALL", "Tất cả"),
    AdminFilterOption("FINDING", "Đang tìm"),
    AdminFilterOption("MATCHED", "Đã ghép"),
    AdminFilterOption("EXPIRED", "Hết hạn")
)

private val COMMUNITY_REPORT_STATUS_OPTIONS = listOf(
    AdminFilterOption("PENDING", "Chờ xử lý"),
    AdminFilterOption("RESOLVED", "Đã xử lý"),
    AdminFilterOption("REJECTED", "Bác bỏ"),
    AdminFilterOption("ALL", "Tất cả")
)

private val COMMUNITY_REPORT_TARGET_OPTIONS = listOf(
    AdminFilterOption("ALL", "Tất cả"),
    AdminFilterOption("POST", "Bài viết"),
    AdminFilterOption("COMMENT", "Bình luận"),
    AdminFilterOption("REVIEW", "Đánh giá")
)

@Composable
fun AdminCommunityScreen(
    uiState: AdminCommunityUiState,
    onRefreshAll: () -> Unit,
    onSelectTab: (AdminCommunityTab) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectPostStatus: (String) -> Unit,
    onSelectPostMedia: (String) -> Unit,
    onSelectCommentStatus: (String) -> Unit,
    onSelectCommentTarget: (String) -> Unit,
    onSelectSquadStatus: (String) -> Unit,
    onSelectBuddyStatus: (String) -> Unit,
    onSelectReportStatus: (String) -> Unit,
    onSelectReportTarget: (String) -> Unit,
    onOpenUserProfile: (String) -> Unit,
    onOpenPlaceDetail: (String) -> Unit,
    onOpenImageFull: (String) -> Unit,
    onOpenVideoPlayer: (String) -> Unit,
    onOpenPostComments: (AdminCommunityPostItem) -> Unit,
    onHidePost: (AdminCommunityPostItem) -> Unit,
    onRestorePost: (AdminCommunityPostItem) -> Unit,
    onDeletePost: (AdminCommunityPostItem) -> Unit,
    onHideComment: (AdminCommunityCommentItem) -> Unit,
    onRestoreComment: (AdminCommunityCommentItem) -> Unit,
    onOpenSquadDetail: (AdminCommunitySquadItem) -> Unit,
    onSuspendSquad: (AdminCommunitySquadItem) -> Unit,
    onActivateSquad: (AdminCommunitySquadItem) -> Unit,
    onCloseBuddy: (AdminCommunityFoodBuddyItem) -> Unit,
    onReopenBuddy: (AdminCommunityFoodBuddyItem) -> Unit,
    onDeleteBuddy: (AdminCommunityFoodBuddyItem) -> Unit,
    onResolveReport: (AdminCommunityReportItem) -> Unit,
    onRejectReport: (AdminCommunityReportItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = AdminCommunityTab.entries
    val pagerState = rememberPagerState(
        initialPage = uiState.selectedTab.index.coerceIn(0, tabs.lastIndex),
        pageCount = { tabs.size }
    )
    val coroutineScope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(pagerState.currentPage) {
        val currentTab = AdminCommunityTab.fromIndex(pagerState.currentPage)
        if (currentTab != uiState.selectedTab) {
            onSelectTab(currentTab)
        }
    }

    LaunchedEffect(uiState.selectedTab) {
        if (pagerState.currentPage != uiState.selectedTab.index) {
            pagerState.animateScrollToPage(uiState.selectedTab.index)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        // 1. HEADER
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Quản trị cộng đồng",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (uiState.overview.pendingCommunityReports > 0) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.error
                        ) {
                            Text(
                                text = "${uiState.overview.pendingCommunityReports} báo cáo",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onError,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                Text(
                    text = "Kiểm duyệt bài viết, bình luận, hội nhóm & tin tìm bạn ăn",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onRefreshAll) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Làm mới",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        // 2. KPI SUMMARY STRIP (tap to jump)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CommunityKpiTile(
                value = uiState.overview.totalPosts.toString(),
                subValue = "${uiState.overview.hiddenPosts} ẩn",
                label = "Bài viết",
                selected = uiState.selectedTab == AdminCommunityTab.POSTS,
                highlightAlert = false,
                onClick = {
                    onSelectTab(AdminCommunityTab.POSTS)
                    coroutineScope.launch { pagerState.animateScrollToPage(AdminCommunityTab.POSTS.index) }
                },
                modifier = Modifier.weight(1f)
            )
            CommunityKpiTile(
                value = uiState.overview.totalComments.toString(),
                subValue = "${uiState.overview.hiddenComments} ẩn",
                label = "Bình luận",
                selected = uiState.selectedTab == AdminCommunityTab.COMMENTS,
                highlightAlert = false,
                onClick = {
                    onSelectTab(AdminCommunityTab.COMMENTS)
                    coroutineScope.launch { pagerState.animateScrollToPage(AdminCommunityTab.COMMENTS.index) }
                },
                modifier = Modifier.weight(1f)
            )
            CommunityKpiTile(
                value = uiState.overview.totalSquads.toString(),
                subValue = "${uiState.overview.activeSquads} mở",
                label = "Hội nhóm",
                selected = uiState.selectedTab == AdminCommunityTab.SQUADS,
                highlightAlert = false,
                onClick = {
                    onSelectTab(AdminCommunityTab.SQUADS)
                    coroutineScope.launch { pagerState.animateScrollToPage(AdminCommunityTab.SQUADS.index) }
                },
                modifier = Modifier.weight(1f)
            )
            CommunityKpiTile(
                value = uiState.overview.pendingCommunityReports.toString(),
                subValue = "chờ duyệt",
                label = "Báo cáo",
                selected = uiState.selectedTab == AdminCommunityTab.REPORTS,
                highlightAlert = uiState.overview.pendingCommunityReports > 0,
                onClick = {
                    onSelectTab(AdminCommunityTab.REPORTS)
                    coroutineScope.launch { pagerState.animateScrollToPage(AdminCommunityTab.REPORTS.index) }
                },
                modifier = Modifier.weight(1f)
            )
        }

        // 3. SEARCH BAR (for searchable tabs)
        if (uiState.selectedTab != AdminCommunityTab.REPORTS) {
            val searchPlaceholder = when (uiState.selectedTab) {
                AdminCommunityTab.POSTS -> "Tìm nội dung bài viết, tác giả, trường, quán..."
                AdminCommunityTab.COMMENTS -> "Tìm nội dung bình luận, tác giả..."
                AdminCommunityTab.SQUADS -> "Tìm tên hội nhóm, mô tả, trưởng nhóm..."
                AdminCommunityTab.FOOD_BUDDIES -> "Tìm lời mời đi ăn, địa điểm, người đăng..."
                AdminCommunityTab.REPORTS -> ""
            }
            StudentSearchField(
                query = uiState.searchQuery,
                onQueryChange = onSearchQueryChange,
                placeholder = searchPlaceholder,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { keyboardController?.hide() }),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }

        // 4. SCROLLABLE TAB ROW
        ScrollableTabRow(
            selectedTabIndex = pagerState.currentPage,
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
            contentColor = MaterialTheme.colorScheme.primary,
            edgePadding = 12.dp,
            indicator = { tabPositions ->
                if (pagerState.currentPage in tabPositions.indices) {
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[pagerState.currentPage]),
                        height = 3.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            },
            divider = {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            }
        ) {
            tabs.forEach { tab ->
                val selected = pagerState.currentPage == tab.index
                val badgeCount = when (tab) {
                    AdminCommunityTab.POSTS -> uiState.overview.totalPosts
                    AdminCommunityTab.COMMENTS -> uiState.overview.totalComments
                    AdminCommunityTab.SQUADS -> uiState.overview.totalSquads
                    AdminCommunityTab.FOOD_BUDDIES -> uiState.overview.totalFoodBuddies
                    AdminCommunityTab.REPORTS -> uiState.overview.pendingCommunityReports
                }
                val isAlertBadge = tab == AdminCommunityTab.REPORTS && badgeCount > 0
                Tab(
                    selected = selected,
                    onClick = {
                        onSelectTab(tab)
                        coroutineScope.launch { pagerState.animateScrollToPage(tab.index) }
                    },
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                            if (badgeCount > 0) {
                                Surface(
                                    shape = CircleShape,
                                    color = when {
                                        isAlertBadge -> MaterialTheme.colorScheme.error
                                        selected -> MaterialTheme.colorScheme.primary
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    }
                                ) {
                                    Text(
                                        text = if (badgeCount > 99) "99+" else badgeCount.toString(),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = when {
                                            isAlertBadge -> MaterialTheme.colorScheme.onError
                                            selected -> MaterialTheme.colorScheme.onPrimary
                                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                    }
                )
            }
        }

        // 5. HORIZONTAL PAGER
        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 1,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { page ->
            when (AdminCommunityTab.fromIndex(page)) {
                AdminCommunityTab.POSTS -> AdminPostsTabContent(
                    uiState = uiState,
                    onRefresh = onRefreshAll,
                    onSelectStatus = onSelectPostStatus,
                    onSelectMedia = onSelectPostMedia,
                    onOpenUserProfile = onOpenUserProfile,
                    onOpenPlaceDetail = onOpenPlaceDetail,
                    onOpenImageFull = onOpenImageFull,
                    onOpenVideoPlayer = onOpenVideoPlayer,
                    onOpenComments = onOpenPostComments,
                    onHidePost = onHidePost,
                    onRestorePost = onRestorePost,
                    onDeletePost = onDeletePost
                )
                AdminCommunityTab.COMMENTS -> AdminCommentsTabContent(
                    uiState = uiState,
                    onRefresh = onRefreshAll,
                    onSelectStatus = onSelectCommentStatus,
                    onSelectTarget = onSelectCommentTarget,
                    onOpenUserProfile = onOpenUserProfile,
                    onHideComment = onHideComment,
                    onRestoreComment = onRestoreComment
                )
                AdminCommunityTab.SQUADS -> AdminSquadsTabContent(
                    uiState = uiState,
                    onRefresh = onRefreshAll,
                    onSelectStatus = onSelectSquadStatus,
                    onOpenUserProfile = onOpenUserProfile,
                    onOpenSquadDetail = onOpenSquadDetail,
                    onSuspendSquad = onSuspendSquad,
                    onActivateSquad = onActivateSquad
                )
                AdminCommunityTab.FOOD_BUDDIES -> AdminFoodBuddiesTabContent(
                    uiState = uiState,
                    onRefresh = onRefreshAll,
                    onSelectStatus = onSelectBuddyStatus,
                    onOpenUserProfile = onOpenUserProfile,
                    onCloseBuddy = onCloseBuddy,
                    onReopenBuddy = onReopenBuddy,
                    onDeleteBuddy = onDeleteBuddy
                )
                AdminCommunityTab.REPORTS -> AdminCommunityReportsTabContent(
                    uiState = uiState,
                    onRefresh = onRefreshAll,
                    onSelectStatus = onSelectReportStatus,
                    onSelectTarget = onSelectReportTarget,
                    onOpenUserProfile = onOpenUserProfile,
                    onOpenImageFull = onOpenImageFull,
                    onResolveReport = onResolveReport,
                    onRejectReport = onRejectReport
                )
            }
        }
    }
}

@Composable
private fun CommunityKpiTile(
    value: String,
    subValue: String,
    label: String,
    selected: Boolean,
    highlightAlert: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = when {
            selected -> MaterialTheme.colorScheme.primaryContainer
            highlightAlert -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f)
            else -> MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = when {
                selected -> MaterialTheme.colorScheme.primary
                highlightAlert -> MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
                else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = when {
                    highlightAlert -> MaterialTheme.colorScheme.error
                    selected -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.onSurface
                },
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                ),
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subValue,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = if (highlightAlert) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// =================================================================================================
// TAB 1: POSTS MODERATION
// =================================================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminPostsTabContent(
    uiState: AdminCommunityUiState,
    onRefresh: () -> Unit,
    onSelectStatus: (String) -> Unit,
    onSelectMedia: (String) -> Unit,
    onOpenUserProfile: (String) -> Unit,
    onOpenPlaceDetail: (String) -> Unit,
    onOpenImageFull: (String) -> Unit,
    onOpenVideoPlayer: (String) -> Unit,
    onOpenComments: (AdminCommunityPostItem) -> Unit,
    onHidePost: (AdminCommunityPostItem) -> Unit,
    onRestorePost: (AdminCommunityPostItem) -> Unit,
    onDeletePost: (AdminCommunityPostItem) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        AdminFilterChipsRow(
            options = POST_STATUS_OPTIONS,
            selected = uiState.postStatusFilter,
            onSelect = onSelectStatus
        )
        AdminFilterChipsRow(
            options = POST_MEDIA_OPTIONS,
            selected = uiState.postMediaFilter,
            onSelect = onSelectMedia
        )

        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize()
        ) {
            when {
                uiState.isLoadingPosts -> AdminLoadingSkeletonList()
                uiState.posts.isEmpty() -> AdminEmptyContainer(
                    errorMessage = uiState.errorMessage,
                    title = "Không có bài viết nào",
                    subtitle = "Không tìm thấy bài viết cộng đồng phù hợp bộ lọc hiện tại.",
                    icon = Icons.Rounded.Article,
                    onRetry = onRefresh
                )
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (!uiState.errorMessage.isNullOrBlank()) {
                        item(key = "err_posts") {
                            AdminErrorBanner(message = uiState.errorMessage, onRetry = onRefresh)
                        }
                    }
                    items(items = uiState.posts, key = { it.postId }) { post ->
                        AdminPostModerationCard(
                            post = post,
                            isBusy = uiState.processingKey == "post_${post.postId}",
                            onOpenAuthor = { post.userId?.let(onOpenUserProfile) },
                            onOpenPlace = { post.placeId?.let(onOpenPlaceDetail) },
                            onOpenImage = onOpenImageFull,
                            onOpenVideo = { post.videoUrl?.let(onOpenVideoPlayer) },
                            onOpenComments = { onOpenComments(post) },
                            onHide = { onHidePost(post) },
                            onRestore = { onRestorePost(post) },
                            onDelete = { onDeletePost(post) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminPostModerationCard(
    post: AdminCommunityPostItem,
    isBusy: Boolean,
    onOpenAuthor: () -> Unit,
    onOpenPlace: () -> Unit,
    onOpenImage: (String) -> Unit,
    onOpenVideo: () -> Unit,
    onOpenComments: () -> Unit,
    onHide: () -> Unit,
    onRestore: () -> Unit,
    onDelete: () -> Unit
) {
    AdminCard {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // Author row + status
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = post.authorAvatar,
                    contentDescription = post.authorName,
                    placeholder = painterResource(R.drawable.ic_user_bg),
                    error = painterResource(R.drawable.ic_user_bg),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onOpenAuthor)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onOpenAuthor)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = post.authorName,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (post.isVideo) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.tertiaryContainer
                            ) {
                                Text(
                                    text = "Video",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = AdminFormatters.formatDateTime(post.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    AdminStatusPill(status = if (post.isActive) "ACTIVE" else "HIDDEN")
                    if (post.reportCount > 0) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.errorContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Flag,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = "${post.reportCount} BC",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }

            // University / Place tags
            if (!post.universityName.isNullOrBlank() || !post.placeName.isNullOrBlank()) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (!post.universityName.isNullOrBlank()) {
                        MetaTagPill(
                            icon = Icons.Rounded.School,
                            text = post.universityName,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                    if (!post.placeName.isNullOrBlank()) {
                        MetaTagPill(
                            icon = Icons.Rounded.Storefront,
                            text = post.placeName,
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            onClick = if (!post.placeId.isNullOrBlank()) onOpenPlace else null
                        )
                    }
                }
            }

            // Title & Content
            if (!post.title.isNullOrBlank()) {
                Text(
                    text = post.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (post.content.isNotBlank()) {
                Text(
                    text = post.content,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (post.isActive) 1f else 0.65f),
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Media preview (Video button + images)
            if (post.isVideo || post.images.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (post.isVideo && !post.videoUrl.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.inverseSurface,
                            modifier = Modifier
                                .size(width = 112.dp, height = 74.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onOpenVideo)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayCircle,
                                        contentDescription = "Xem video",
                                        tint = Color.White,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Text(
                                        text = "Xem video",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                    post.images.take(5).forEach { url ->
                        AsyncImage(
                            model = url,
                            contentDescription = "Ảnh bài viết",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(74.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onOpenImage(url) }
                        )
                    }
                }
            }

            // Engagement stats row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CompactStat(icon = Icons.Rounded.Favorite, count = post.likeCount)
                CompactStat(
                    icon = Icons.AutoMirrored.Rounded.Comment,
                    count = post.commentCount,
                    onClick = onOpenComments
                )
                CompactStat(icon = Icons.Rounded.Share, count = post.shareCount)
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            // Moderation actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (post.isActive) {
                    OutlinedButton(
                        onClick = onHide,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, StudentTheme.colors.warning.copy(alpha = 0.8f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = StudentTheme.colors.warning),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.VisibilityOff, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Ẩn bài", style = MaterialTheme.typography.labelMedium)
                    }
                } else {
                    Button(
                        onClick = onRestore,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Khôi phục", style = MaterialTheme.typography.labelMedium)
                    }
                }

                OutlinedButton(
                    onClick = onDelete,
                    enabled = !isBusy,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Xóa vĩnh viễn", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

// =================================================================================================
// TAB 2: COMMENTS MODERATION
// =================================================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminCommentsTabContent(
    uiState: AdminCommunityUiState,
    onRefresh: () -> Unit,
    onSelectStatus: (String) -> Unit,
    onSelectTarget: (String) -> Unit,
    onOpenUserProfile: (String) -> Unit,
    onHideComment: (AdminCommunityCommentItem) -> Unit,
    onRestoreComment: (AdminCommunityCommentItem) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        AdminFilterChipsRow(
            options = COMMENT_STATUS_OPTIONS,
            selected = uiState.commentStatusFilter,
            onSelect = onSelectStatus
        )
        AdminFilterChipsRow(
            options = COMMENT_TARGET_OPTIONS,
            selected = uiState.commentTargetFilter,
            onSelect = onSelectTarget
        )

        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize()
        ) {
            when {
                uiState.isLoadingComments -> AdminLoadingSkeletonList()
                uiState.comments.isEmpty() -> AdminEmptyContainer(
                    errorMessage = uiState.errorMessage,
                    title = "Không có bình luận nào",
                    subtitle = "Không tìm thấy bình luận phù hợp bộ lọc hiện tại.",
                    icon = Icons.AutoMirrored.Rounded.Comment,
                    onRetry = onRefresh
                )
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(items = uiState.comments, key = { it.commentId }) { comment ->
                        AdminCommentModerationCard(
                            comment = comment,
                            isBusy = uiState.processingKey == "comment_${comment.commentId}",
                            onOpenAuthor = { comment.userId?.let(onOpenUserProfile) },
                            onHide = { onHideComment(comment) },
                            onRestore = { onRestoreComment(comment) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminCommentModerationCard(
    comment: AdminCommunityCommentItem,
    isBusy: Boolean,
    onOpenAuthor: () -> Unit,
    onHide: () -> Unit,
    onRestore: () -> Unit
) {
    AdminCard {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = comment.authorAvatar,
                    contentDescription = comment.authorName,
                    placeholder = painterResource(R.drawable.ic_user_bg),
                    error = painterResource(R.drawable.ic_user_bg),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onOpenAuthor)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onOpenAuthor)
                ) {
                    Text(
                        text = comment.authorName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = AdminFormatters.formatDateTime(comment.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                AdminStatusPill(status = if (comment.isDeleted) "HIDDEN" else "ACTIVE")
            }

            // Target context pill
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = if (comment.targetType == "REVIEW") "Đánh giá" else "Bài viết",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = comment.targetPreview?.takeIf { it.isNotBlank() } ?: "#${comment.targetId.take(8)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (comment.reportCount > 0) {
                        Text(
                            text = "${comment.reportCount} BC",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Text(
                text = comment.content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (comment.isDeleted) 0.6f else 1f)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CompactStat(icon = Icons.Rounded.Favorite, count = comment.likeCount)
                if (!comment.isDeleted) {
                    OutlinedButton(
                        onClick = onHide,
                        enabled = !isBusy,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Icon(Icons.Rounded.VisibilityOff, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Ẩn bình luận", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                    }
                } else {
                    Button(
                        onClick = onRestore,
                        enabled = !isBusy,
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Khôi phục", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }
        }
    }
}

// =================================================================================================
// TAB 3: FOODIE SQUADS MANAGEMENT
// =================================================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminSquadsTabContent(
    uiState: AdminCommunityUiState,
    onRefresh: () -> Unit,
    onSelectStatus: (String) -> Unit,
    onOpenUserProfile: (String) -> Unit,
    onOpenSquadDetail: (AdminCommunitySquadItem) -> Unit,
    onSuspendSquad: (AdminCommunitySquadItem) -> Unit,
    onActivateSquad: (AdminCommunitySquadItem) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        AdminFilterChipsRow(
            options = SQUAD_STATUS_OPTIONS,
            selected = uiState.squadStatusFilter,
            onSelect = onSelectStatus
        )

        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize()
        ) {
            when {
                uiState.isLoadingSquads -> AdminLoadingSkeletonList()
                uiState.squads.isEmpty() -> AdminEmptyContainer(
                    errorMessage = uiState.errorMessage,
                    title = "Không có hội nhóm nào",
                    subtitle = "Không tìm thấy hội nhóm ẩm thực phù hợp bộ lọc hiện tại.",
                    icon = Icons.Rounded.Diversity3,
                    onRetry = onRefresh
                )
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(items = uiState.squads, key = { it.squadId }) { squad ->
                        AdminSquadModerationCard(
                            squad = squad,
                            isBusy = uiState.processingKey == "squad_${squad.squadId}",
                            onOpenCreator = { squad.creatorId?.let(onOpenUserProfile) },
                            onOpenDetail = { onOpenSquadDetail(squad) },
                            onSuspend = { onSuspendSquad(squad) },
                            onActivate = { onActivateSquad(squad) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminSquadModerationCard(
    squad: AdminCommunitySquadItem,
    isBusy: Boolean,
    onOpenCreator: () -> Unit,
    onOpenDetail: () -> Unit,
    onSuspend: () -> Unit,
    onActivate: () -> Unit
) {
    AdminCard(onClick = onOpenDetail) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = squad.avatarIcon, fontSize = 22.sp)
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = squad.name,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Group,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${squad.memberCount} thành viên",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                AdminStatusPill(status = if (squad.isActive) "ACTIVE" else "HIDDEN")
            }

            if (!squad.description.isNullOrBlank()) {
                Text(
                    text = squad.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MetaTagPill(
                    icon = Icons.Rounded.Person,
                    text = "Trưởng nhóm: ${squad.creatorName}",
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    onClick = if (!squad.creatorId.isNullOrBlank()) onOpenCreator else null
                )
                if (!squad.universityName.isNullOrBlank()) {
                    MetaTagPill(
                        icon = Icons.Rounded.School,
                        text = squad.universityName,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenDetail,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Xem nhóm", style = MaterialTheme.typography.labelMedium)
                }
                if (squad.isActive) {
                    OutlinedButton(
                        onClick = onSuspend,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Block, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Tạm khóa", style = MaterialTheme.typography.labelMedium)
                    }
                } else {
                    Button(
                        onClick = onActivate,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.LockOpen, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Kích hoạt", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

// =================================================================================================
// TAB 4: FOOD BUDDIES MANAGEMENT
// =================================================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminFoodBuddiesTabContent(
    uiState: AdminCommunityUiState,
    onRefresh: () -> Unit,
    onSelectStatus: (String) -> Unit,
    onOpenUserProfile: (String) -> Unit,
    onCloseBuddy: (AdminCommunityFoodBuddyItem) -> Unit,
    onReopenBuddy: (AdminCommunityFoodBuddyItem) -> Unit,
    onDeleteBuddy: (AdminCommunityFoodBuddyItem) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        AdminFilterChipsRow(
            options = BUDDY_STATUS_OPTIONS,
            selected = uiState.buddyStatusFilter,
            onSelect = onSelectStatus
        )

        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize()
        ) {
            when {
                uiState.isLoadingBuddies -> AdminLoadingSkeletonList()
                uiState.foodBuddies.isEmpty() -> AdminEmptyContainer(
                    errorMessage = uiState.errorMessage,
                    title = "Không có tin tìm bạn ăn nào",
                    subtitle = "Không tìm thấy lời mời ăn chung khớp bộ lọc hiện tại.",
                    icon = Icons.Rounded.Restaurant,
                    onRetry = onRefresh
                )
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(items = uiState.foodBuddies, key = { it.requestId }) { buddy ->
                        AdminFoodBuddyModerationCard(
                            buddy = buddy,
                            isBusy = uiState.processingKey == "buddy_${buddy.requestId}",
                            onOpenAuthor = { buddy.userId?.let(onOpenUserProfile) },
                            onClose = { onCloseBuddy(buddy) },
                            onReopen = { onReopenBuddy(buddy) },
                            onDelete = { onDeleteBuddy(buddy) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminFoodBuddyModerationCard(
    buddy: AdminCommunityFoodBuddyItem,
    isBusy: Boolean,
    onOpenAuthor: () -> Unit,
    onClose: () -> Unit,
    onReopen: () -> Unit,
    onDelete: () -> Unit
) {
    val isFinding = buddy.status.equals("FINDING", ignoreCase = true)
    AdminCard {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = buddy.authorAvatar,
                    contentDescription = buddy.authorName,
                    placeholder = painterResource(R.drawable.ic_user_bg),
                    error = painterResource(R.drawable.ic_user_bg),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onOpenAuthor)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onOpenAuthor)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = buddy.authorName,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = formatMealTypeLabel(buddy.mealType),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = "${AdminFormatters.formatDateTime(buddy.createdAt)} • ${buddy.interestedCount} quan tâm",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                AdminStatusPill(status = buddy.status)
            }

            Text(
                text = buddy.message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (!buddy.location.isNullOrBlank() || !buddy.universityName.isNullOrBlank()) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (!buddy.location.isNullOrBlank()) {
                        MetaTagPill(
                            icon = Icons.Rounded.LocationOn,
                            text = buddy.location,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (!buddy.universityName.isNullOrBlank()) {
                        MetaTagPill(
                            icon = Icons.Rounded.School,
                            text = buddy.universityName,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isFinding) {
                    OutlinedButton(
                        onClick = onClose,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.VisibilityOff, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Đóng tin", style = MaterialTheme.typography.labelMedium)
                    }
                } else {
                    Button(
                        onClick = onReopen,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Mở lại", style = MaterialTheme.typography.labelMedium)
                    }
                }
                OutlinedButton(
                    onClick = onDelete,
                    enabled = !isBusy,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Xóa tin", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

// =================================================================================================
// TAB 5: COMMUNITY REPORTS MODERATION
// =================================================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminCommunityReportsTabContent(
    uiState: AdminCommunityUiState,
    onRefresh: () -> Unit,
    onSelectStatus: (String) -> Unit,
    onSelectTarget: (String) -> Unit,
    onOpenUserProfile: (String) -> Unit,
    onOpenImageFull: (String) -> Unit,
    onResolveReport: (AdminCommunityReportItem) -> Unit,
    onRejectReport: (AdminCommunityReportItem) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        AdminFilterChipsRow(
            options = COMMUNITY_REPORT_STATUS_OPTIONS,
            selected = uiState.reportStatusFilter,
            onSelect = onSelectStatus
        )
        AdminFilterChipsRow(
            options = COMMUNITY_REPORT_TARGET_OPTIONS,
            selected = uiState.reportTargetFilter,
            onSelect = onSelectTarget
        )

        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize()
        ) {
            when {
                uiState.isLoadingReports -> AdminLoadingSkeletonList()
                uiState.reports.isEmpty() -> AdminEmptyContainer(
                    errorMessage = uiState.errorMessage,
                    title = "Không có báo cáo cộng đồng",
                    subtitle = "Hiện không có báo cáo bài viết, bình luận hoặc đánh giá nào khớp bộ lọc.",
                    icon = Icons.Rounded.Flag,
                    onRetry = onRefresh
                )
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(items = uiState.reports, key = { it.reportId }) { report ->
                        AdminCommunityReportCard(
                            report = report,
                            isBusy = uiState.processingKey == "report_${report.reportId}",
                            onOpenReporter = { report.reportedByUserId?.let(onOpenUserProfile) },
                            onOpenImage = onOpenImageFull,
                            onResolve = { onResolveReport(report) },
                            onReject = { onRejectReport(report) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminCommunityReportCard(
    report: AdminCommunityReportItem,
    isBusy: Boolean,
    onOpenReporter: () -> Unit,
    onOpenImage: (String) -> Unit,
    onResolve: () -> Unit,
    onReject: () -> Unit
) {
    val canModerate = report.status.equals("PENDING", ignoreCase = true) ||
        report.status.equals("REVIEWING", ignoreCase = true)

    AdminCard {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = CircleShape,
                        color = StudentTheme.colors.statusClosedContainer
                    ) {
                        Text(
                            text = formatCommunityTargetLabel(report.targetType),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = StudentTheme.colors.statusClosed,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = formatReportReasonLabel(report.reportType, report.reportTypeCustom),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                AdminStatusPill(status = report.status)
            }

            Text(
                text = report.targetName?.takeIf { it.isNotBlank() }
                    ?: "${formatCommunityTargetLabel(report.targetType)} #${report.targetId.take(8)}",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            if (!report.targetPreview.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "\"${report.targetPreview}\"",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            if (!report.description.isNullOrBlank()) {
                Text(
                    text = "Mô tả báo cáo: ${report.description}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            if (report.evidenceImages.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    report.evidenceImages.forEach { url ->
                        AsyncImage(
                            model = url,
                            contentDescription = "Ảnh bằng chứng",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onOpenImage(url) }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.clickable(onClick = onOpenReporter),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = report.reporterName?.takeIf { it.isNotBlank() } ?: "Người dùng",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = AdminFormatters.formatDateTime(report.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (!report.adminNote.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Kết quả xử lý: ${report.adminNote}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            if (canModerate) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onResolve,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Xử lý vi phạm", style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = onReject,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Bác bỏ", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

// =================================================================================================
// SHARED MINI COMPONENTS & FORMATTERS
// =================================================================================================

@Composable
private fun AdminLoadingSkeletonList() {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(4) { AdminSkeletonCard() }
    }
}

@Composable
private fun AdminEmptyContainer(
    errorMessage: String?,
    title: String,
    subtitle: String,
    icon: ImageVector,
    onRetry: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp)
    ) {
        if (!errorMessage.isNullOrBlank()) {
            item { AdminErrorBanner(message = errorMessage, onRetry = onRetry) }
        }
        item {
            AdminEmptyState(
                title = title,
                subtitle = subtitle,
                icon = icon,
                actionLabel = "Tải lại",
                onAction = onRetry
            )
        }
    }
}

@Composable
private fun MetaTagPill(
    icon: ImageVector,
    text: String,
    containerColor: Color,
    contentColor: Color,
    onClick: (() -> Unit)? = null
) {
    Surface(
        shape = CircleShape,
        color = containerColor,
        modifier = if (onClick != null) Modifier.clip(CircleShape).clickable(onClick = onClick) else Modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(12.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CompactStat(
    icon: ImageVector,
    count: Int,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = if (onClick != null) Modifier.clip(CircleShape).clickable(onClick = onClick).padding(horizontal = 4.dp, vertical = 2.dp) else Modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun formatMealTypeLabel(mealType: String): String = when (mealType.uppercase(Locale.ROOT)) {
    "LUNCH" -> "Ăn trưa"
    "DINNER" -> "Ăn tối"
    "SNACK" -> "Ăn vặt"
    "COFFEE" -> "Cà phê"
    else -> mealType
}

private fun formatCommunityTargetLabel(type: String): String = when (type.uppercase(Locale.ROOT)) {
    "POST" -> "Bài viết"
    "COMMENT" -> "Bình luận"
    "REVIEW" -> "Đánh giá"
    else -> type
}

private fun formatReportReasonLabel(type: String, custom: String?): String = when (type.uppercase(Locale.ROOT)) {
    "SPAM" -> "Spam / Quảng cáo"
    "INAPPROPRIATE", "HARASSMENT" -> "Nội dung không phù hợp"
    "INCORRECT_INFO" -> "Thông tin sai lệch"
    "DUPLICATE" -> "Trùng lặp"
    "OTHER" -> custom?.takeIf { it.isNotBlank() } ?: "Khác"
    else -> custom?.takeIf { it.isNotBlank() } ?: type
}
