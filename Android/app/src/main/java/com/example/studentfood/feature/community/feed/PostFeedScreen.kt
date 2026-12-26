package com.example.studentfood.feature.community.feed

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.studentfood.domain.model.community.Post
import com.example.studentfood.feature.community.common.CommunityCreatePostBar
import com.example.studentfood.feature.community.common.CommunityGuestPrompt
import com.example.studentfood.feature.community.common.CommunityPostCard
import com.example.studentfood.feature.community.common.CommunityTopBar
import com.example.studentfood.feature.community.common.PostCardModel
import com.example.studentfood.feature.home.common.components.HomePlaceVerticalShimmer
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentTheme

/**
 * Giao diện stateless cho danh sách bài viết cộng đồng (dùng chung cho Tab 0 và màn "Bài viết của tôi").
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostFeedScreen(
    posts: List<PostCardModel>,
    isLoading: Boolean,
    currentUserAvatar: String?,
    currentUserId: String?,
    expandedPostIds: Set<String>,
    showTopBar: Boolean,
    topBarTitle: String,
    showCreateVideoAction: Boolean,
    reserveBottomNavSpace: Boolean,
    listState: LazyListState = rememberLazyListState(),
    onBack: () -> Unit = {},
    onRefresh: () -> Unit,
    onCreatePostClick: () -> Unit,
    onCreateVideoClick: (() -> Unit)? = null,
    onToggleExpand: (String) -> Unit,
    onLikeClick: (PostCardModel) -> Unit,
    onCommentClick: (Post) -> Unit,
    onShareClick: (PostCardModel) -> Unit,
    onSaveClick: (PostCardModel) -> Unit,
    onAvatarClick: (Post) -> Unit,
    onImageClick: (String) -> Unit,
    onVideoClick: (String) -> Unit,
    onEditPost: (Post) -> Unit = {},
    onDeletePost: (Post) -> Unit = {},
    onReportPost: (Post) -> Unit = {}
) {
    val dimens = StudentTheme.dimens
    val density = LocalDensity.current
    val navBarBottomDp = with(density) { WindowInsets.navigationBars.getBottom(density).toDp() }
    val bottomPadding = navBarBottomDp + if (reserveBottomNavSpace) 88.dp else 20.dp

    var pendingDeletePost by remember { mutableStateOf<Post?>(null) }

    val content: @Composable () -> Unit = {
        Column(modifier = Modifier.fillMaxSize()) {
            if (showTopBar) {
                CommunityTopBar(title = topBarTitle, onBack = onBack)
            }

            PullToRefreshBox(
                isRefreshing = isLoading && posts.isNotEmpty(),
                onRefresh = onRefresh,
                modifier = Modifier.fillMaxSize()
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = dimens.spacingM,
                        end = dimens.spacingM,
                        top = dimens.spacingS,
                        bottom = bottomPadding
                    ),
                    verticalArrangement = Arrangement.spacedBy(dimens.spacingS)
                ) {
                    item(key = "create_post_bar") {
                        CommunityCreatePostBar(
                            userAvatarUrl = currentUserAvatar,
                            onCreatePostClick = onCreatePostClick,
                            onCreateVideoClick = if (showCreateVideoAction) onCreateVideoClick else null
                        )
                    }

                    when {
                        isLoading && posts.isEmpty() -> {
                            item(key = "shimmer") {
                                HomePlaceVerticalShimmer(
                                    count = 4,
                                    modifier = Modifier.padding(top = dimens.spacingS)
                                )
                            }
                        }

                        posts.isEmpty() -> {
                            item(key = "empty") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(320.dp)
                                ) {
                                    CommunityGuestPrompt(
                                        icon = Icons.Rounded.EditNote,
                                        title = "Chưa có bài viết nào",
                                        description = "Hãy chia sẻ quán ăn ngon, mẹo ăn uống sinh viên hoặc trải nghiệm của bạn!",
                                        actionText = "Tạo bài viết ngay",
                                        onActionClick = onCreatePostClick
                                    )
                                }
                            }
                        }

                        else -> {
                            items(
                                items = posts,
                                key = { it.stableId }
                            ) { model ->
                                var menuExpanded by remember(model.stableId) { mutableStateOf(false) }
                                val isOwner = !currentUserId.isNullOrBlank() &&
                                    currentUserId == model.post.userId

                                Box(modifier = Modifier.fillMaxWidth()) {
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
                                        onVideoClick = onVideoClick,
                                        showMoreButton = showTopBar || isOwner,
                                        onMoreClick = { menuExpanded = true }
                                    )

                                    DropdownMenu(
                                        expanded = menuExpanded,
                                        onDismissRequest = { menuExpanded = false }
                                    ) {
                                        if (isOwner) {
                                            DropdownMenuItem(
                                                text = { Text("Chỉnh sửa") },
                                                onClick = {
                                                    menuExpanded = false
                                                    onEditPost(model.post)
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        "Xóa bài viết",
                                                        color = MaterialTheme.colorScheme.error
                                                    )
                                                },
                                                onClick = {
                                                    menuExpanded = false
                                                    pendingDeletePost = model.post
                                                }
                                            )
                                        } else {
                                            DropdownMenuItem(
                                                text = { Text("Báo cáo bài viết") },
                                                onClick = {
                                                    menuExpanded = false
                                                    onReportPost(model.post)
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item(key = "bottom_spacer") {
                        Spacer(modifier = Modifier.height(dimens.spacingS))
                    }
                }
            }
        }
    }

    if (showTopBar) {
        StudentAmbientBackground { content() }
    } else {
        content()
    }

    val targetDelete = pendingDeletePost
    if (targetDelete != null) {
        AlertDialog(
            onDismissRequest = { pendingDeletePost = null },
            title = {
                Text(
                    "Xóa bài viết",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = { Text("Bạn có chắc chắn muốn xóa bài viết này không?") },
            confirmButton = {
                TextButton(onClick = {
                    pendingDeletePost = null
                    onDeletePost(targetDelete)
                }) {
                    Text(
                        "Xóa",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeletePost = null }) {
                    Text("Hủy")
                }
            }
        )
    }
}

// ==================== PREVIEWS ====================

@Preview(showBackground = true, showSystemUi = true, name = "Post Feed - Light")
@Composable
private fun PostFeedLightPreview() {
    StudentTheme(darkTheme = false) {
        PostFeedScreen(
            posts = listOf(
                PostCardModel(
                    Post().apply {
                        postId = "1"
                        userName = "Minh Anh"
                        universityShortName = "ĐH GTVT"
                        location = "Cầu Giấy"
                        title = "Bún chả 30k siêu đầy đặn"
                        content = "Quán nằm trong ngõ 102, nước chấm vừa miệng, thịt nướng thơm lừng."
                        likeCount = 24
                        commentCount = 6
                    }
                )
            ),
            isLoading = false,
            currentUserAvatar = null,
            currentUserId = "u1",
            expandedPostIds = emptySet(),
            showTopBar = true,
            topBarTitle = "Bài viết của tôi",
            showCreateVideoAction = true,
            reserveBottomNavSpace = false,
            onRefresh = {},
            onCreatePostClick = {},
            onCreateVideoClick = {},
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

@Preview(showBackground = true, showSystemUi = true, name = "Post Feed - Dark")
@Composable
private fun PostFeedDarkPreview() {
    StudentTheme(darkTheme = true) {
        PostFeedScreen(
            posts = emptyList(),
            isLoading = false,
            currentUserAvatar = null,
            currentUserId = null,
            expandedPostIds = emptySet(),
            showTopBar = true,
            topBarTitle = "Bài viết của tôi",
            showCreateVideoAction = false,
            reserveBottomNavSpace = false,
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
