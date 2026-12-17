package com.example.studentfood.feature.community.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.studentfood.domain.model.community.Post
import com.example.studentfood.domain.model.common.SearchHistory
import com.example.studentfood.feature.community.common.CommunityPostCard
import com.example.studentfood.feature.community.common.CommunityTopBar
import com.example.studentfood.feature.community.common.PostCardModel
import com.example.studentfood.feature.community.friends.FoodieSquad
import com.example.studentfood.feature.community.friends.FoodieSquadHorizontalCard
import com.example.studentfood.feature.community.friends.FriendSuggestion
import com.example.studentfood.feature.community.friends.FriendSuggestionHorizontalCard
import com.example.studentfood.feature.home.common.components.HomePlaceVerticalShimmer
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentSearchField
import com.example.studentfood.core.ui.theme.StudentTheme

private val HOT_TOPICS = listOf(
    "🍢 Buffet lẩu 139k",
    "🧋 Team trà sữa UTC",
    "🍜 Ăn đêm Bách Khoa",
    "🍗 Ghép combo gà rán",
    "☕ Cafe chạy deadline",
    "🥘 Cơm tấm Chùa Láng",
    "🥗 Eat Clean sinh viên",
    "Bún đậu mắm tôm Cầu Giấy"
)

/**
 * Giao diện stateless cho màn hình Tìm kiếm cộng đồng (`search/`).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CommunitySearchScreen(
    query: String,
    currentFilter: CommunitySearchViewModel.SearchFilter,
    history: List<SearchHistory>,
    posts: List<PostCardModel>,
    squads: List<FoodieSquad>,
    users: List<FriendSuggestion>,
    expandedPostIds: Set<String>,
    isLoading: Boolean,
    isEmpty: Boolean,
    onBack: () -> Unit,
    onQueryChange: (String) -> Unit,
    onSubmitSearch: (String) -> Unit,
    onFilterSelected: (CommunitySearchViewModel.SearchFilter) -> Unit,
    onHistoryClick: (String) -> Unit,
    onDeleteHistoryItem: (String) -> Unit,
    onClearAllHistory: () -> Unit,
    onHotTopicClick: (String) -> Unit,
    onSquadClick: (FoodieSquad) -> Unit,
    onToggleJoinSquad: (FoodieSquad) -> Unit,
    onUserClick: (userId: String, reviewCount: Int) -> Unit,
    onToggleFollowUser: (FriendSuggestion) -> Unit,
    onToggleExpandPost: (String) -> Unit,
    onPostLike: (PostCardModel) -> Unit,
    onPostComment: (Post) -> Unit,
    onPostShare: (PostCardModel) -> Unit,
    onPostSave: (PostCardModel) -> Unit,
    onPostAvatarClick: (Post) -> Unit,
    onPostImageClick: (String) -> Unit,
    onPostVideoClick: (String) -> Unit
) {
    val dimens = StudentTheme.dimens
    val filterItems = listOf(
        CommunitySearchViewModel.SearchFilter.ALL to "Tất cả",
        CommunitySearchViewModel.SearchFilter.POSTS to "Bài viết",
        CommunitySearchViewModel.SearchFilter.SQUADS to "Hội nhóm",
        CommunitySearchViewModel.SearchFilter.USERS to "Bạn bè"
    )

    StudentAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            CommunityTopBar(title = "Tìm kiếm cộng đồng", onBack = onBack)

            StudentSearchField(
                query = query,
                onQueryChange = onQueryChange,
                placeholder = "Tìm bài viết, hội nhóm, bạn bè...",
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSubmitSearch(query) }),
                modifier = Modifier.padding(horizontal = dimens.spacingM)
            )

            Spacer(modifier = Modifier.height(dimens.spacingXs))

            LazyRow(
                contentPadding = PaddingValues(horizontal = dimens.spacingM),
                horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)
            ) {
                items(filterItems, key = { it.first.name }) { (filter, label) ->
                    val selected = currentFilter == filter
                    FilterChip(
                        selected = selected,
                        onClick = { onFilterSelected(filter) },
                        label = {
                            Text(
                                text = label,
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

            when {
                query.isBlank() -> {
                    // Trạng thái chưa nhập từ khóa: Lịch sử + Chủ đề hot
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(dimens.spacingM),
                        verticalArrangement = Arrangement.spacedBy(dimens.spacingL)
                    ) {
                        if (history.isNotEmpty()) {
                            item(key = "history") {
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Tìm kiếm gần đây",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        TextButton(
                                            onClick = onClearAllHistory,
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                        ) {
                                            Text(
                                                text = "Xóa tất cả",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(dimens.spacingS),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        history.forEach { item ->
                                            val keyword = item.queryText?.takeIf { it.isNotBlank() } ?: return@forEach
                                            InputChip(
                                                selected = false,
                                                onClick = { onHistoryClick(keyword) },
                                                label = { Text(keyword, style = MaterialTheme.typography.labelMedium) },
                                                leadingIcon = {
                                                    Icon(
                                                        imageVector = Icons.Rounded.History,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                },
                                                trailingIcon = {
                                                    val sid = item.searchId
                                                    if (!sid.isNullOrBlank()) {
                                                        IconButton(
                                                            onClick = { onDeleteHistoryItem(sid) },
                                                            modifier = Modifier.size(18.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Rounded.Close,
                                                                contentDescription = "Xóa",
                                                                modifier = Modifier.size(14.dp)
                                                            )
                                                        }
                                                    }
                                                },
                                                shape = CircleShape
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item(key = "hot_topics") {
                            Column {
                                Text(
                                    text = "🔥 Chủ đề ẩm thực hot",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(dimens.spacingS))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(dimens.spacingS),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    HOT_TOPICS.forEach { topic ->
                                        AssistChip(
                                            onClick = { onHotTopicClick(topic) },
                                            label = { Text(topic, style = MaterialTheme.typography.labelMedium) },
                                            shape = CircleShape
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                isLoading -> {
                    HomePlaceVerticalShimmer(
                        count = 4,
                        modifier = Modifier.padding(top = dimens.spacingS)
                    )
                }

                isEmpty -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(dimens.spacing2xl),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SearchOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(dimens.spacingM))
                        Text(
                            text = "Không tìm thấy kết quả",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Không có bài viết, hội nhóm hay bạn bè nào phù hợp với từ khóa \"$query\". Hãy thử lại!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                else -> {
                    val showSquads = squads.isNotEmpty() &&
                        (currentFilter == CommunitySearchViewModel.SearchFilter.ALL ||
                            currentFilter == CommunitySearchViewModel.SearchFilter.SQUADS)
                    val showUsers = users.isNotEmpty() &&
                        (currentFilter == CommunitySearchViewModel.SearchFilter.ALL ||
                            currentFilter == CommunitySearchViewModel.SearchFilter.USERS)
                    val showPosts = posts.isNotEmpty() &&
                        (currentFilter == CommunitySearchViewModel.SearchFilter.ALL ||
                            currentFilter == CommunitySearchViewModel.SearchFilter.POSTS)

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = dimens.spacingS),
                        verticalArrangement = Arrangement.spacedBy(dimens.spacingM)
                    ) {
                        if (showSquads) {
                            item(key = "res_squads") {
                                Column {
                                    Text(
                                        text = "🍢 Hội nhóm liên quan",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = dimens.spacingM)
                                    )
                                    Spacer(modifier = Modifier.height(dimens.spacingS))
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = dimens.spacingM),
                                        horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)
                                    ) {
                                        items(squads, key = { it.id ?: it.hashCode() }) { squad ->
                                            FoodieSquadHorizontalCard(
                                                squad = squad,
                                                onClick = { onSquadClick(squad) },
                                                onToggleJoin = { onToggleJoinSquad(squad) }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (showUsers) {
                            item(key = "res_users") {
                                Column {
                                    Text(
                                        text = "👥 Sinh viên & Bạn bè",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = dimens.spacingM)
                                    )
                                    Spacer(modifier = Modifier.height(dimens.spacingS))
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = dimens.spacingM),
                                        horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)
                                    ) {
                                        items(users, key = { it.userId ?: it.hashCode() }) { user ->
                                            FriendSuggestionHorizontalCard(
                                                user = user,
                                                onClick = {
                                                    val uid = user.userId
                                                    if (!uid.isNullOrBlank()) onUserClick(uid, user.reviewCount)
                                                },
                                                onToggleFollow = { onToggleFollowUser(user) }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (showPosts) {
                            item(key = "res_posts_header") {
                                Text(
                                    text = "📝 Bài viết & Review ẩm thực",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = dimens.spacingM)
                                )
                            }
                            items(posts, key = { it.stableId }) { model ->
                                CommunityPostCard(
                                    model = model,
                                    isExpanded = expandedPostIds.contains(model.stableId),
                                    onToggleExpand = { onToggleExpandPost(model.stableId) },
                                    onLikeClick = { onPostLike(model) },
                                    onCommentClick = { onPostComment(model.post) },
                                    onShareClick = { onPostShare(model) },
                                    onSaveClick = { onPostSave(model) },
                                    onAvatarClick = { onPostAvatarClick(model.post) },
                                    onImageClick = onPostImageClick,
                                    onVideoClick = onPostVideoClick,
                                    modifier = Modifier.padding(horizontal = dimens.spacingM)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==================== PREVIEWS ====================

@Preview(showBackground = true, showSystemUi = true, name = "Community Search - Light")
@Composable
private fun CommunitySearchLightPreview() {
    StudentTheme(darkTheme = false) {
        CommunitySearchScreen(
            query = "",
            currentFilter = CommunitySearchViewModel.SearchFilter.ALL,
            history = emptyList(),
            posts = emptyList(),
            squads = emptyList(),
            users = emptyList(),
            expandedPostIds = emptySet(),
            isLoading = false,
            isEmpty = false,
            onBack = {},
            onQueryChange = {},
            onSubmitSearch = {},
            onFilterSelected = {},
            onHistoryClick = {},
            onDeleteHistoryItem = {},
            onClearAllHistory = {},
            onHotTopicClick = {},
            onSquadClick = {},
            onToggleJoinSquad = {},
            onUserClick = { _, _ -> },
            onToggleFollowUser = {},
            onToggleExpandPost = {},
            onPostLike = {},
            onPostComment = {},
            onPostShare = {},
            onPostSave = {},
            onPostAvatarClick = {},
            onPostImageClick = {},
            onPostVideoClick = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Community Search - Dark")
@Composable
private fun CommunitySearchDarkPreview() {
    StudentTheme(darkTheme = true) {
        CommunitySearchScreen(
            query = "bún đậu",
            currentFilter = CommunitySearchViewModel.SearchFilter.ALL,
            history = emptyList(),
            posts = emptyList(),
            squads = emptyList(),
            users = emptyList(),
            expandedPostIds = emptySet(),
            isLoading = false,
            isEmpty = true,
            onBack = {},
            onQueryChange = {},
            onSubmitSearch = {},
            onFilterSelected = {},
            onHistoryClick = {},
            onDeleteHistoryItem = {},
            onClearAllHistory = {},
            onHotTopicClick = {},
            onSquadClick = {},
            onToggleJoinSquad = {},
            onUserClick = { _, _ -> },
            onToggleFollowUser = {},
            onToggleExpandPost = {},
            onPostLike = {},
            onPostComment = {},
            onPostShare = {},
            onPostSave = {},
            onPostAvatarClick = {},
            onPostImageClick = {},
            onPostVideoClick = {}
        )
    }
}
