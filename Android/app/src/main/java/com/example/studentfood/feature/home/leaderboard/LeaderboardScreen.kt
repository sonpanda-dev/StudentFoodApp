package com.example.studentfood.feature.home.leaderboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import com.example.studentfood.core.ui.components.StudentEmptyState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.studentfood.R
import com.example.studentfood.domain.model.community.PostLeaderboard
import com.example.studentfood.domain.model.place.PlaceLeaderboard
import com.example.studentfood.domain.model.place.ReviewLeaderboard
import com.example.studentfood.domain.model.user.UniversityLeaderboard
import com.example.studentfood.domain.model.user.UserLeaderboard
import com.example.studentfood.feature.home.common.components.HomePlaceVerticalShimmer
import com.example.studentfood.feature.home.common.components.HomeTopBar
import com.example.studentfood.feature.home.common.resolveImageModel
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentTheme
import kotlinx.coroutines.launch
import java.util.Locale

private val FULL_LEADERBOARD_TABS = listOf(
    "Review",
    "Bài viết",
    "Sinh viên",
    "Địa điểm",
    "Trường học"
)

private val UNIVERSITY_FILTERS = listOf("ALL" to "Tất cả", "UTC" to "UTC", "HUST" to "HUST", "FTU" to "FTU", "VNU" to "VNU", "NEU" to "NEU")

private data class PodiumEntry(
    val rank: Int,
    val title: String,
    val subtitle: String,
    val imageModel: Any,
    val fallbackRes: Int,
    val onClick: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaderboardScreen(
    uiState: LeaderboardUiState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onUniversityFilterSelected: (String) -> Unit,
    onReviewLike: (ReviewLeaderboard) -> Unit,
    onReviewSave: (ReviewLeaderboard) -> Unit,
    onReviewShare: (ReviewLeaderboard) -> Unit,
    onReviewComment: (ReviewLeaderboard) -> Unit,
    onPostLike: (PostLeaderboard) -> Unit,
    onPostSave: (PostLeaderboard) -> Unit,
    onPostShare: (PostLeaderboard) -> Unit,
    onPostComment: (PostLeaderboard) -> Unit,
    onUserClick: (String) -> Unit,
    onPlaceClick: (String) -> Unit
) {
    val dimens = StudentTheme.dimens
    val context = LocalContext.current
    val pagerState = rememberPagerState(pageCount = { FULL_LEADERBOARD_TABS.size })
    val scope = rememberCoroutineScope()
    var universityPerCapitaMode by remember { mutableStateOf(false) }
    val displayedUniversities = remember(uiState.universities, universityPerCapitaMode) {
        if (universityPerCapitaMode) {
            uiState.universities.sortedWith(
                compareByDescending<UniversityLeaderboard> {
                    if (it.perCapitaScore > 0.0) it.perCapitaScore else it.score
                }.thenByDescending { it.weeklyReviewCount }
            )
        } else {
            uiState.universities.sortedWith(
                compareByDescending<UniversityLeaderboard> {
                    if (it.weeklyScore > 0.0) it.weeklyScore else it.score
                }.thenByDescending { it.weeklyReviewCount }
            )
        }
    }

    StudentAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            HomeTopBar(title = "Bảng xếp hạng tuần", onBack = onBack)

            ScrollableTabRow(
                selectedTabIndex = pagerState.currentPage,
                containerColor = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.primary,
                edgePadding = dimens.spacingL,
                indicator = { positions ->
                    if (pagerState.currentPage < positions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(positions[pagerState.currentPage]),
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                },
                divider = {}
            ) {
                FULL_LEADERBOARD_TABS.forEachIndexed { idx, title ->
                    val selected = pagerState.currentPage == idx
                    Tab(
                        selected = selected,
                        onClick = { scope.launch { pagerState.animateScrollToPage(idx) } },
                        text = {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selected) MaterialTheme.colorScheme.onSurface
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    )
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { tab ->
                PullToRefreshBox(
                    isRefreshing = uiState.isLoading && uiState.syncVersion > 0,
                    onRefresh = onRefresh,
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (uiState.isLoading && uiState.syncVersion == 0) {
                        HomePlaceVerticalShimmer(
                            count = 5,
                            modifier = Modifier.padding(top = dimens.spacingL)
                        )
                    } else if (uiState.errorMessage != null && uiState.reviews.isEmpty() && uiState.allPlaces.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = uiState.errorMessage,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                TextButton(onClick = onRefresh) { Text("Thử lại") }
                            }
                        }
                    } else {
                        // Reference syncVersion so likes/saves trigger recomposition
                        val version = uiState.syncVersion
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                horizontal = dimens.spacingL,
                                vertical = dimens.spacingM
                            ),
                            verticalArrangement = Arrangement.spacedBy(dimens.spacingM)
                        ) {
                            // University Filter row on Place tab
                            if (tab == 3) {
                                item(key = "uni_filters") {
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)) {
                                        items(UNIVERSITY_FILTERS, key = { it.first }) { (code, label) ->
                                            val selected = uiState.selectedUniversityFilter == code
                                            FilterChip(
                                                selected = selected,
                                                onClick = { onUniversityFilterSelected(code) },
                                                label = { Text(label) },
                                                shape = CircleShape,
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                                )
                                            )
                                        }
                                    }
                                }
                            }

                            // University Rivalry mode toggle on University tab
                            if (tab == 4) {
                                item(key = "uni_rivalry_mode") {
                                    Row(horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)) {
                                        FilterChip(
                                            selected = !universityPerCapitaMode,
                                            onClick = { universityPerCapitaMode = false },
                                            label = { Text("Đua tổng lực") },
                                            shape = CircleShape,
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                            )
                                        )
                                        FilterChip(
                                            selected = universityPerCapitaMode,
                                            onClick = { universityPerCapitaMode = true },
                                            label = { Text("Nhiệt huyết / SV") },
                                            shape = CircleShape,
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                            )
                                        )
                                    }
                                }
                            }

                            // Top 3 Podium
                            val podiumEntries = when (tab) {
                                0 -> uiState.reviews.take(3).mapIndexed { i, it ->
                                    PodiumEntry(
                                        rank = i + 1,
                                        title = it.title.orEmpty(),
                                        subtitle = "★ ${String.format(Locale.getDefault(), "%.1f", it.rating)}",
                                        imageModel = resolveImageModel(context, it.imageUrl, R.drawable.ic_user_bg),
                                        fallbackRes = R.drawable.ic_user_bg,
                                        onClick = { it.reviewerId?.takeIf { id -> id.isNotBlank() }?.let(onUserClick) }
                                    )
                                }
                                1 -> uiState.posts.take(3).mapIndexed { i, it ->
                                    PodiumEntry(
                                        rank = i + 1,
                                        title = it.authorName.orEmpty(),
                                        subtitle = "${it.getLikeCount()} thích",
                                        imageModel = resolveImageModel(context, it.imageUrl, R.drawable.ic_user_bg),
                                        fallbackRes = R.drawable.ic_user_bg,
                                        onClick = { it.authorId?.takeIf { id -> id.isNotBlank() }?.let(onUserClick) }
                                    )
                                }
                                2 -> uiState.users.take(3).mapIndexed { i, it ->
                                    PodiumEntry(
                                        rank = i + 1,
                                        title = it.title.orEmpty(),
                                        subtitle = "${it.score.toInt()} điểm",
                                        imageModel = resolveImageModel(context, it.imageUrl, R.drawable.ic_user_bg),
                                        fallbackRes = R.drawable.ic_user_bg,
                                        onClick = { it.userId?.takeIf { id -> id.isNotBlank() }?.let(onUserClick) }
                                    )
                                }
                                3 -> uiState.filteredPlaces.take(3).mapIndexed { i, it ->
                                    PodiumEntry(
                                        rank = i + 1,
                                        title = it.title.orEmpty(),
                                        subtitle = "★ ${String.format(Locale.getDefault(), "%.1f", it.averageRating)}",
                                        imageModel = resolveImageModel(context, it.imageUrl, R.drawable.img_place_default),
                                        fallbackRes = R.drawable.img_place_default,
                                        onClick = { it.restaurantId?.takeIf { id -> id.isNotBlank() }?.let(onPlaceClick) }
                                    )
                                }
                                else -> displayedUniversities.take(3).mapIndexed { i, it ->
                                    val displayScore = if (universityPerCapitaMode) {
                                        val pc = if (it.perCapitaScore > 0.0) it.perCapitaScore else it.score
                                        "${String.format(Locale.getDefault(), "%.1f", pc)} đ/SV"
                                    } else {
                                        val tot = if (it.weeklyScore > 0.0) it.weeklyScore else it.score
                                        "${tot.toInt()} điểm"
                                    }
                                    PodiumEntry(
                                        rank = i + 1,
                                        title = it.shortName?.takeIf { s -> s.isNotBlank() } ?: it.universityName.orEmpty(),
                                        subtitle = displayScore,
                                        imageModel = resolveImageModel(context, it.imageUrl, R.drawable.ic_school),
                                        fallbackRes = R.drawable.ic_school,
                                        onClick = {}
                                    )
                                }
                            }

                            if (podiumEntries.isNotEmpty()) {
                                item(key = "podium_${tab}_$version") {
                                    TopThreePodiumCard(entries = podiumEntries)
                                }
                            }

                            when (tab) {
                                0 -> {
                                    if (uiState.reviews.isEmpty()) {
                                        item { EmptyLeaderboardBox() }
                                    } else {
                                        itemsIndexed(uiState.reviews, key = { i, it -> "rev_${it.id}_$i" }) { idx, item ->
                                            ReviewLeaderboardCard(
                                                rank = idx + 1,
                                                item = item,
                                                version = version,
                                                onLike = { onReviewLike(item) },
                                                onComment = { onReviewComment(item) },
                                                onSave = { onReviewSave(item) },
                                                onShare = { onReviewShare(item) }
                                            )
                                        }
                                    }
                                }

                                1 -> {
                                    if (uiState.posts.isEmpty()) {
                                        item { EmptyLeaderboardBox() }
                                    } else {
                                        itemsIndexed(uiState.posts, key = { i, it -> "post_${it.id}_$i" }) { idx, item ->
                                            PostLeaderboardCard(
                                                rank = idx + 1,
                                                item = item,
                                                version = version,
                                                onLike = { onPostLike(item) },
                                                onComment = { onPostComment(item) },
                                                onSave = { onPostSave(item) },
                                                onShare = { onPostShare(item) }
                                            )
                                        }
                                    }
                                }

                                2 -> {
                                    if (uiState.users.isEmpty()) {
                                        item { EmptyLeaderboardBox() }
                                    } else {
                                        itemsIndexed(uiState.users, key = { i, it -> "usr_${it.id}_$i" }) { idx, item ->
                                            UserLeaderboardCard(
                                                rank = idx + 1,
                                                item = item,
                                                onClick = { item.userId?.takeIf { id -> id.isNotBlank() }?.let(onUserClick) }
                                            )
                                        }
                                    }
                                }

                                3 -> {
                                    val places = uiState.filteredPlaces
                                    if (places.isEmpty()) {
                                        item { EmptyLeaderboardBox() }
                                    } else {
                                        itemsIndexed(places, key = { i, it -> "pl_${it.id}_$i" }) { idx, item ->
                                            PlaceLeaderboardCard(
                                                rank = idx + 1,
                                                item = item,
                                                onClick = { item.restaurantId?.takeIf { id -> id.isNotBlank() }?.let(onPlaceClick) }
                                            )
                                        }
                                    }
                                }

                                else -> {
                                    if (displayedUniversities.isEmpty()) {
                                        item { EmptyLeaderboardBox() }
                                    } else {
                                        itemsIndexed(displayedUniversities, key = { i, it -> "uni_${it.id}_$i" }) { idx, item ->
                                            val prevScore = if (idx > 0) {
                                                val prev = displayedUniversities[idx - 1]
                                                if (universityPerCapitaMode) {
                                                    if (prev.perCapitaScore > 0.0) prev.perCapitaScore else prev.score
                                                } else {
                                                    if (prev.weeklyScore > 0.0) prev.weeklyScore else prev.score
                                                }
                                            } else null
                                            UniversityLeaderboardCard(
                                                rank = idx + 1,
                                                item = item,
                                                perCapitaMode = universityPerCapitaMode,
                                                prevRankScore = prevScore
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
    }
}

@Composable
private fun TopThreePodiumCard(entries: List<PodiumEntry>) {
    val dimens = StudentTheme.dimens
    val first = entries.getOrNull(0)
    val second = entries.getOrNull(1)
    val third = entries.getOrNull(2)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimens.radiusXl),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimens.spacingM, vertical = dimens.spacingL),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            if (second != null) {
                PodiumSlot(
                    entry = second,
                    avatarSize = 54,
                    accentColor = StudentTheme.colors.medalSilver,
                    modifier = Modifier.weight(1f)
                )
            }
            if (first != null) {
                PodiumSlot(
                    entry = first,
                    avatarSize = 68,
                    accentColor = StudentTheme.colors.medalGold,
                    showCrown = true,
                    modifier = Modifier.weight(1.15f)
                )
            }
            if (third != null) {
                PodiumSlot(
                    entry = third,
                    avatarSize = 50,
                    accentColor = StudentTheme.colors.medalBronze,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun PodiumSlot(
    entry: PodiumEntry,
    avatarSize: Int,
    accentColor: Color,
    showCrown: Boolean = false,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = entry.onClick)
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (showCrown) {
            Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
        }
        Box(contentAlignment = Alignment.BottomCenter) {
            AsyncImage(
                model = entry.imageModel,
                contentDescription = entry.title,
                placeholder = painterResource(entry.fallbackRes),
                error = painterResource(entry.fallbackRes),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(avatarSize.dp)
                    .clip(CircleShape)
                    .border(2.5.dp, accentColor, CircleShape)
            )
            Surface(
                shape = CircleShape,
                color = accentColor
            ) {
                Text(
                    text = "#${entry.rank}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = entry.title,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Text(
            text = entry.subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.tertiary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ReviewLeaderboardCard(
    rank: Int,
    item: ReviewLeaderboard,
    @Suppress("UNUSED_PARAMETER") version: Int,
    onLike: () -> Unit,
    onComment: () -> Unit,
    onSave: () -> Unit,
    onShare: () -> Unit
) {
    val context = LocalContext.current
    val dimens = StudentTheme.dimens

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimens.radiusL),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(dimens.spacingL)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RankBadge(rank = rank)
                Spacer(modifier = Modifier.width(dimens.spacingS))
                AsyncImage(
                    model = resolveImageModel(context, item.imageUrl, R.drawable.ic_user_bg),
                    contentDescription = item.title,
                    placeholder = painterResource(R.drawable.ic_user_bg),
                    error = painterResource(R.drawable.ic_user_bg),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                )
                Spacer(modifier = Modifier.width(dimens.spacingS))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title.orEmpty().ifBlank { "Người dùng" },
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${item.targetPlaceName.orEmpty()} • ${item.reviewerUniversity.orEmpty()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = StudentTheme.colors.starGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = String.format(Locale.getDefault(), "%.1f", item.rating),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (item.displayTitle.isNotBlank()) {
                Spacer(modifier = Modifier.height(dimens.spacingS))
                Text(
                    text = item.displayTitle,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            if (!item.reviewContent.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.reviewContent.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = dimens.spacingM),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )

            InteractionActionBar(
                isLiked = item.isLiked,
                likeCount = item.getLikeCount(),
                commentCount = item.getCommentCount(),
                isSaved = item.isSaved,
                saveCount = item.getSaveCount(),
                shareCount = item.getShareCount(),
                onLike = onLike,
                onComment = onComment,
                onSave = onSave,
                onShare = onShare
            )
        }
    }
}

@Composable
private fun PostLeaderboardCard(
    rank: Int,
    item: PostLeaderboard,
    @Suppress("UNUSED_PARAMETER") version: Int,
    onLike: () -> Unit,
    onComment: () -> Unit,
    onSave: () -> Unit,
    onShare: () -> Unit
) {
    val context = LocalContext.current
    val dimens = StudentTheme.dimens

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimens.radiusL),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(dimens.spacingL)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RankBadge(rank = rank)
                Spacer(modifier = Modifier.width(dimens.spacingS))
                AsyncImage(
                    model = resolveImageModel(context, item.imageUrl, R.drawable.ic_user_bg),
                    contentDescription = item.authorName,
                    placeholder = painterResource(R.drawable.ic_user_bg),
                    error = painterResource(R.drawable.ic_user_bg),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                )
                Spacer(modifier = Modifier.width(dimens.spacingS))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.authorName.orEmpty().ifBlank { "Sinh viên" },
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = listOfNotNull(item.authorUniversity, item.locationTag)
                            .filter { it.isNotBlank() }
                            .joinToString(" • "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (item.displayTitle.isNotBlank()) {
                Spacer(modifier = Modifier.height(dimens.spacingS))
                Text(
                    text = item.displayTitle,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            if (!item.contentSnippet.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.contentSnippet.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = dimens.spacingM),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )

            InteractionActionBar(
                isLiked = item.isLiked,
                likeCount = item.getLikeCount(),
                commentCount = item.getCommentCount(),
                isSaved = item.isSaved,
                saveCount = item.getSaveCount(),
                shareCount = item.getShareCount(),
                onLike = onLike,
                onComment = onComment,
                onSave = onSave,
                onShare = onShare
            )
        }
    }
}

@Composable
private fun UserLeaderboardCard(
    rank: Int,
    item: UserLeaderboard,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val dimens = StudentTheme.dimens
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(dimens.radiusL),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(dimens.spacingM),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RankBadge(rank = rank)
            Spacer(modifier = Modifier.width(dimens.spacingS))
            AsyncImage(
                model = resolveImageModel(context, item.imageUrl, R.drawable.ic_user_bg),
                contentDescription = item.title,
                placeholder = painterResource(R.drawable.ic_user_bg),
                error = painterResource(R.drawable.ic_user_bg),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
            )
            Spacer(modifier = Modifier.width(dimens.spacingM))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title.orEmpty().ifBlank { "Sinh viên" },
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.university?.takeIf { it.isNotBlank() } ?: "Cộng đồng StudentFood",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${item.reviewCount} review • ${item.likeCount} thích",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.tertiaryContainer) {
                Text(
                    text = "${item.score.toInt()} đ",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun PlaceLeaderboardCard(
    rank: Int,
    item: PlaceLeaderboard,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val dimens = StudentTheme.dimens
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(dimens.radiusL),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(dimens.spacingM),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RankBadge(rank = rank)
            Spacer(modifier = Modifier.width(dimens.spacingS))
            AsyncImage(
                model = resolveImageModel(context, item.imageUrl, R.drawable.img_place_default),
                contentDescription = item.title,
                placeholder = painterResource(R.drawable.img_place_default),
                error = painterResource(R.drawable.img_place_default),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(dimens.radiusM))
            )
            Spacer(modifier = Modifier.width(dimens.spacingM))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title.orEmpty().ifBlank { "Quán ăn" },
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.universityNearbyWithDistance?.takeIf { it.isNotBlank() } ?: item.address.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = StudentTheme.colors.starGold,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "${String.format(Locale.getDefault(), "%.1f", item.averageRating)} (${item.reviewCount} review)",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun UniversityLeaderboardCard(
    rank: Int,
    item: UniversityLeaderboard,
    perCapitaMode: Boolean = false,
    prevRankScore: Double? = null
) {
    val context = LocalContext.current
    val dimens = StudentTheme.dimens
    val displayScore = if (perCapitaMode) {
        if (item.perCapitaScore > 0.0) item.perCapitaScore else item.score
    } else {
        if (item.weeklyScore > 0.0) item.weeklyScore else item.score
    }
    val scoreBadgeText = if (perCapitaMode) {
        "${String.format(Locale.getDefault(), "%.1f", displayScore)} đ/SV"
    } else {
        "${displayScore.toInt()} đ"
    }
    val gapText = when {
        rank == 1 -> "Đang dẫn đầu tuần"
        prevRankScore != null -> {
            val gap = (prevRankScore - displayScore).coerceAtLeast(0.0)
            val gapFormatted = if (perCapitaMode) String.format(Locale.getDefault(), "%.1f", gap) else "${gap.toInt()}"
            "Cách hạng #${rank - 1} đúng $gapFormatted đ"
        }
        else -> null
    }
    val mvpText = item.mvpUserName?.takeIf { it.isNotBlank() }?.let { "MVP: $it" }
    val statusLine = listOfNotNull(gapText, mvpText).joinToString(" • ")

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimens.radiusL),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(dimens.spacingM),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RankBadge(rank = rank)
            Spacer(modifier = Modifier.width(dimens.spacingS))
            AsyncImage(
                model = resolveImageModel(context, item.imageUrl, R.drawable.ic_school),
                contentDescription = item.title,
                placeholder = painterResource(R.drawable.ic_school),
                error = painterResource(R.drawable.ic_school),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
            )
            Spacer(modifier = Modifier.width(dimens.spacingM))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title.orEmpty().ifBlank { item.universityName.orEmpty() },
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${item.weeklyReviewCount} review • ${item.weeklyCheckInCount} check-in • ${item.activeStudentCount} SV",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (statusLine.isNotBlank()) {
                    Text(
                        text = statusLine,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.width(dimens.spacingS))
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.tertiaryContainer) {
                Text(
                    text = scoreBadgeText,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun RankBadge(rank: Int) {
    val color = when (rank) {
        1 -> StudentTheme.colors.medalGold
        2 -> StudentTheme.colors.medalSilver
        3 -> StudentTheme.colors.medalBronze
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        modifier = Modifier.size(28.dp),
        shape = CircleShape,
        color = color.copy(alpha = 0.16f)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = "$rank",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                color = color
            )
        }
    }
}

@Composable
private fun InteractionActionBar(
    isLiked: Boolean,
    likeCount: Int,
    commentCount: Int,
    isSaved: Boolean,
    saveCount: Int,
    shareCount: Int,
    onLike: () -> Unit,
    onComment: () -> Unit,
    onSave: () -> Unit,
    onShare: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        InteractionButton(
            icon = if (isLiked) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
            count = likeCount,
            tint = if (isLiked) StudentTheme.colors.favoriteRed else MaterialTheme.colorScheme.onSurfaceVariant,
            onClick = onLike
        )
        InteractionButton(
            icon = Icons.Outlined.ChatBubbleOutline,
            count = commentCount,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            onClick = onComment
        )
        InteractionButton(
            icon = if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
            count = saveCount,
            tint = if (isSaved) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
            onClick = onSave
        )
        InteractionButton(
            icon = Icons.Outlined.Share,
            count = shareCount,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            onClick = onShare
        )
    }
}

@Composable
private fun InteractionButton(
    icon: ImageVector,
    count: Int,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.labelMedium,
            color = tint
        )
    }
}

@Composable
private fun EmptyLeaderboardBox() {
    StudentEmptyState(
        title = "Chưa có bảng xếp hạng tuần này",
        message = "Hãy chia sẻ đánh giá hoặc bài viết để lên top cộng đồng sinh viên nhé!",
        icon = Icons.Rounded.EmojiEvents,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 32.dp, vertical = 48.dp)
    )
}

// ==================== PREVIEWS ====================

private fun previewLeaderboardScreenState() = LeaderboardUiState(
    isLoading = false,
    syncVersion = 1,
    reviews = listOf(
        ReviewLeaderboard("r1", 1, "Minh Anh", null, "VNU", "Bún Đậu Phố Cổ", 4.9f, "Ngon chuẩn vị Hà Nội, mắm tôm thơm!", 124),
        ReviewLeaderboard("r2", 2, "Hoàng Nam", null, "HUST", "Cơm Tấm Sài Gòn", 4.8f, "Sườn nướng siêu mềm, giá sinh viên.", 98),
        ReviewLeaderboard("r3", 3, "Thu Hà", null, "FTU", "Trà Sữa Ô Long", 4.7f, "Vị trà đậm, ít ngọt rất vừa miệng.", 74)
    )
)

@Preview(showBackground = true, showSystemUi = true, name = "Leaderboard - Light")
@Composable
private fun LeaderboardLightPreview() {
    StudentTheme(darkTheme = false) {
        LeaderboardScreen(
            uiState = previewLeaderboardScreenState(),
            onBack = {},
            onRefresh = {},
            onUniversityFilterSelected = {},
            onReviewLike = {},
            onReviewSave = {},
            onReviewShare = {},
            onReviewComment = {},
            onPostLike = {},
            onPostSave = {},
            onPostShare = {},
            onPostComment = {},
            onUserClick = {},
            onPlaceClick = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Leaderboard - Dark")
@Composable
private fun LeaderboardDarkPreview() {
    StudentTheme(darkTheme = true) {
        LeaderboardScreen(
            uiState = previewLeaderboardScreenState(),
            onBack = {},
            onRefresh = {},
            onUniversityFilterSelected = {},
            onReviewLike = {},
            onReviewSave = {},
            onReviewShare = {},
            onReviewComment = {},
            onPostLike = {},
            onPostSave = {},
            onPostShare = {},
            onPostComment = {},
            onUserClick = {},
            onPlaceClick = {}
        )
    }
}
