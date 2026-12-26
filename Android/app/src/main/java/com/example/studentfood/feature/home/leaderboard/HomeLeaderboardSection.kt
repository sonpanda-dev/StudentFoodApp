package com.example.studentfood.feature.home.leaderboard

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import com.example.studentfood.R
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentTheme
import com.example.studentfood.domain.model.community.PostLeaderboard
import com.example.studentfood.domain.model.place.PlaceLeaderboard
import com.example.studentfood.domain.model.place.ReviewLeaderboard
import com.example.studentfood.domain.model.user.UniversityLeaderboard
import com.example.studentfood.domain.model.user.UserLeaderboard
import com.example.studentfood.feature.home.common.components.HomeShimmerBox
import com.example.studentfood.feature.home.common.resolveImageModel
import kotlinx.coroutines.delay
import java.util.Locale

private val LEADERBOARD_TAB_TITLES = listOf(
    "Review nổi bật",
    "Bài viết nổi bật",
    "Người dùng nổi bật",
    "Địa điểm nổi bật",
    "Trường nổi bật"
)

private val LeaderboardCardShape = RoundedCornerShape(20.dp)
private val LeaderboardRowShape = RoundedCornerShape(12.dp)
private val LEADERBOARD_PAGER_HEIGHT = 236.dp

@Immutable
private data class HomeLeaderboardRowData(
    val id: String,
    val rank: Int,
    val title: String,
    val subtitle: String,
    val metricLabel: String,
    val avatarModel: Any,
    val fallbackRes: Int,
    val targetUserId: String? = null,
    val targetPlaceId: String? = null
)

@Immutable
private data class HomeLeaderboardTabData(
    val tabIndex: Int,
    val title: String,
    val rows: List<HomeLeaderboardRowData>
)

/**
 * Header tách riêng để có thể đặt vào một `item` độc lập trong `LazyColumn` của Home,
 * giảm chi phí compose trên 1 khung hình khi lướt tới khu vực Bảng xếp hạng.
 */
@Composable
fun HomeLeaderboardHeader(
    onViewAllClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    val studentColors = StudentTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = dimens.spacingL),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(16.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "Bảng xếp hạng tuần",
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onViewAllClick)
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Xem tất cả",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = studentColors.brandText
            )
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = studentColors.brandText,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

/**
 * Nội dung Pager + chấm indicator của Bảng xếp hạng tuần (đã làm phẳng, bỏ Surface lồng nhau,
 * cố định chiều cao để không gây relayout LazyColumn khi lướt hoặc đổi tab).
 */
@Composable
fun HomeLeaderboardPagerContent(
    leaderboard: LeaderboardUiModel?,
    isLoading: Boolean,
    onViewAllClick: () -> Unit,
    onUserClick: (String) -> Unit,
    onPlaceClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    pagerState: PagerState = rememberPagerState(pageCount = { LEADERBOARD_TAB_TITLES.size }),
    isParentScrolling: () -> Boolean = { false }
) {
    val dimens = StudentTheme.dimens
    val horizontalMargin = dimens.spacingL
    val context = LocalContext.current

    if (isLoading && leaderboard == null) {
        HomeShimmerBox(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = horizontalMargin)
                .height(LEADERBOARD_PAGER_HEIGHT),
            shape = LeaderboardCardShape
        )
        return
    }

    // Pre-compute toàn bộ 5 tab đúng 1 lần khi dữ liệu leaderboard thay đổi
    val tabsData = remember(leaderboard) {
        LEADERBOARD_TAB_TITLES.mapIndexed { idx, title ->
            HomeLeaderboardTabData(
                tabIndex = idx,
                title = title,
                rows = buildRowsForTab(context, leaderboard, idx)
            )
        }
    }

    // Tự động chuyển tab mỗi 5 giây khi người dùng không đang cuộn
    LaunchedEffect(pagerState) {
        while (true) {
            delay(5000L)
            if (!isParentScrolling() && !pagerState.isScrollInProgress) {
                pagerState.animateScrollToPage((pagerState.currentPage + 1) % LEADERBOARD_TAB_TITLES.size)
            }
        }
    }

    val surfaceColor = MaterialTheme.colorScheme.surface
    val outlineVariant = MaterialTheme.colorScheme.outlineVariant
    val tertiaryContainer = MaterialTheme.colorScheme.tertiaryContainer
    val onTertiaryContainer = MaterialTheme.colorScheme.onTertiaryContainer

    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = horizontalMargin),
            pageSpacing = dimens.spacingM,
            beyondViewportPageCount = 0,
            key = { idx -> "lb_tab_$idx" },
            modifier = Modifier
                .fillMaxWidth()
                .height(LEADERBOARD_PAGER_HEIGHT)
        ) { tabIndex ->
            val tabData = tabsData[tabIndex]

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(LeaderboardCardShape)
                    .background(surfaceColor)
                    .border(dimens.borderWidthS, outlineVariant, LeaderboardCardShape)
                    .padding(dimens.spacingL)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(tertiaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = onTertiaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(dimens.spacingS))
                    Text(
                        text = tabData.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "Top 3",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }

                Spacer(modifier = Modifier.height(dimens.spacingM))

                if (tabData.rows.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Chưa có bảng xếp hạng tuần này",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    tabData.rows.forEachIndexed { idx, row ->
                        HomeLeaderboardRowItem(
                            row = row,
                            onClick = {
                                when {
                                    !row.targetUserId.isNullOrBlank() -> onUserClick(row.targetUserId)
                                    !row.targetPlaceId.isNullOrBlank() -> onPlaceClick(row.targetPlaceId)
                                    else -> onViewAllClick()
                                }
                            }
                        )
                        if (idx < tabData.rows.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 6.dp),
                                color = outlineVariant.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(dimens.spacingS))

        LeaderboardPageIndicator(
            pagerState = pagerState,
            count = LEADERBOARD_TAB_TITLES.size,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

/** Giữ tương thích ngược nếu màn khác hoặc Preview gọi trọn bộ Section. */
@Composable
fun HomeLeaderboardSection(
    leaderboard: LeaderboardUiModel?,
    isLoading: Boolean,
    onViewAllClick: () -> Unit,
    onUserClick: (String) -> Unit,
    onPlaceClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    pagerState: PagerState = rememberPagerState(pageCount = { LEADERBOARD_TAB_TITLES.size }),
    isParentScrolling: () -> Boolean = { false }
) {
    Column(modifier = modifier.fillMaxWidth()) {
        HomeLeaderboardHeader(onViewAllClick = onViewAllClick)
        Spacer(modifier = Modifier.height(10.dp))
        HomeLeaderboardPagerContent(
            leaderboard = leaderboard,
            isLoading = isLoading,
            onViewAllClick = onViewAllClick,
            onUserClick = onUserClick,
            onPlaceClick = onPlaceClick,
            pagerState = pagerState,
            isParentScrolling = isParentScrolling
        )
    }
}

/** Indicator siêu nhẹ không dùng animateDpAsState để tránh cấp phát 5 animation state. */
@Composable
private fun LeaderboardPageIndicator(
    pagerState: PagerState,
    count: Int,
    modifier: Modifier = Modifier
) {
    val activeColor = MaterialTheme.colorScheme.tertiary
    val inactiveColor = MaterialTheme.colorScheme.outlineVariant
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val currentPage = pagerState.currentPage
        repeat(count) { idx ->
            val selected = currentPage == idx
            Box(
                modifier = Modifier
                    .height(6.dp)
                    .width(if (selected) 18.dp else 6.dp)
                    .clip(CircleShape)
                    .background(if (selected) activeColor else inactiveColor)
            )
        }
    }
}

@Composable
private fun HomeLeaderboardRowItem(
    row: HomeLeaderboardRowData,
    onClick: () -> Unit
) {
    val dimens = StudentTheme.dimens
    val medalColor = when (row.rank) {
        1 -> StudentTheme.colors.medalGold
        2 -> StudentTheme.colors.medalSilver
        3 -> StudentTheme.colors.medalBronze
        else -> MaterialTheme.colorScheme.outlineVariant
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(LeaderboardRowShape)
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(medalColor.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "${row.rank}",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                color = medalColor
            )
        }

        Spacer(modifier = Modifier.width(dimens.spacingS))

        val avatarModel = row.avatarModel
        val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
        val isTinyVectorDrawable = avatarModel is Int &&
            (avatarModel == R.drawable.ic_user_bg || avatarModel == R.drawable.ic_school)
        if (isTinyVectorDrawable) {
            Image(
                painter = painterResource(avatarModel as Int),
                contentDescription = row.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(surfaceVariant)
            )
        } else {
            val ctx = LocalContext.current
            val placeholderPainter = remember(surfaceVariant) { ColorPainter(surfaceVariant) }
            val imageRequest = remember(ctx, avatarModel, row.fallbackRes) {
                ImageRequest.Builder(ctx)
                    .data(avatarModel)
                    .size(120, 120)
                    .precision(Precision.INEXACT)
                    .apply {
                        if (avatarModel is Int) {
                            memoryCacheKey("res_${avatarModel}_120")
                        }
                    }
                    .error(row.fallbackRes)
                    .crossfade(false)
                    .build()
            }
            AsyncImage(
                model = imageRequest,
                contentDescription = row.title,
                placeholder = placeholderPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(surfaceVariant)
            )
        }

        Spacer(modifier = Modifier.width(dimens.spacingM))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = row.title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = row.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(dimens.spacingS))

        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondaryContainer)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (row.metricLabel.startsWith("★")) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = StudentTheme.colors.starGold,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(2.dp))
            }
            Text(
                text = row.metricLabel.removePrefix("★"),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

private fun buildRowsForTab(
    context: android.content.Context,
    model: LeaderboardUiModel?,
    tabIndex: Int
): List<HomeLeaderboardRowData> {
    if (model == null) return emptyList()
    return when (tabIndex) {
        0 -> model.reviewList.filterNotNull().take(3).mapIndexed { index, item ->
            HomeLeaderboardRowData(
                id = item.id.orEmpty().ifBlank { "r_$index" },
                rank = if (item.rank > 0) item.rank else index + 1,
                title = item.displayTitle.ifBlank { item.targetPlaceName ?: item.title.orEmpty() },
                subtitle = "${item.title.orEmpty()} • ${item.targetPlaceName.orEmpty()}",
                metricLabel = "★${String.format(Locale.getDefault(), "%.1f", item.rating)}",
                avatarModel = resolveImageModel(context, item.imageUrl, R.drawable.ic_user_bg),
                fallbackRes = R.drawable.ic_user_bg
            )
        }

        1 -> model.postList.filterNotNull().take(3).mapIndexed { index, item ->
            HomeLeaderboardRowData(
                id = item.id.orEmpty().ifBlank { "p_$index" },
                rank = if (item.rank > 0) item.rank else index + 1,
                title = item.displayTitle.ifBlank { item.contentSnippet ?: item.authorName.orEmpty() },
                subtitle = item.authorName.orEmpty() +
                    (item.authorUniversity?.takeIf { it.isNotBlank() }?.let { " • $it" }.orEmpty()),
                metricLabel = "${item.getLikeCount()} thích",
                avatarModel = resolveImageModel(context, item.imageUrl, R.drawable.ic_user_bg),
                fallbackRes = R.drawable.ic_user_bg
            )
        }

        2 -> model.userList.filterNotNull().take(3).mapIndexed { index, item ->
            HomeLeaderboardRowData(
                id = item.id.orEmpty().ifBlank { "u_$index" },
                rank = if (item.rank > 0) item.rank else index + 1,
                title = item.title.orEmpty().ifBlank { "Sinh viên" },
                subtitle = item.university?.takeIf { it.isNotBlank() } ?: "${item.reviewCount} đánh giá",
                metricLabel = "${item.score.toInt()} đ",
                avatarModel = resolveImageModel(context, item.imageUrl, R.drawable.ic_user_bg),
                fallbackRes = R.drawable.ic_user_bg,
                targetUserId = item.userId
            )
        }

        3 -> model.restaurantList.filterNotNull().take(3).mapIndexed { index, item ->
            HomeLeaderboardRowData(
                id = item.id.orEmpty().ifBlank { "pl_$index" },
                rank = if (item.rank > 0) item.rank else index + 1,
                title = item.title.orEmpty().ifBlank { "Quán ăn" },
                subtitle = item.universityNearbyWithDistance?.takeIf { it.isNotBlank() }
                    ?: item.address.orEmpty(),
                metricLabel = "★${String.format(Locale.getDefault(), "%.1f", item.averageRating)}",
                avatarModel = resolveImageModel(context, item.imageUrl, R.drawable.img_place_default),
                fallbackRes = R.drawable.img_place_default,
                targetPlaceId = item.restaurantId
            )
        }

        else -> model.universityList.filterNotNull().take(3).mapIndexed { index, item ->
            HomeLeaderboardRowData(
                id = item.id.orEmpty().ifBlank { "uni_$index" },
                rank = if (item.rank > 0) item.rank else index + 1,
                title = item.title.orEmpty().ifBlank { item.universityName.orEmpty() },
                subtitle = "${item.weeklyActiveStudents} sinh viên tuần này",
                metricLabel = "${item.placeCount} quán",
                avatarModel = resolveImageModel(context, item.imageUrl, R.drawable.ic_school),
                fallbackRes = R.drawable.ic_school
            )
        }
    }
}

// ==================== PREVIEWS ====================

private fun previewLeaderboardModel(): LeaderboardUiModel = LeaderboardUiModel(
    mutableListOf(
        ReviewLeaderboard("r1", 1, "Minh Anh", null, "ĐH Quốc Gia", "Bún Đậu Phố Cổ", 4.9f, "Ngon xuất sắc!", 124),
        ReviewLeaderboard("r2", 2, "Hoàng Nam", null, "ĐH Bách Khoa", "Cơm Tấm Sài Gòn", 4.7f, "Sườn nướng siêu mềm", 98),
        ReviewLeaderboard("r3", 3, "Thu Hà", null, "ĐH Ngoại Thương", "Trà Sữa Ô Long", 4.8f, "Đậm vị trà", 85)
    ),
    mutableListOf(
        PostLeaderboard("p1", 1, "Đức Anh", null, "FPT", "Top 5 quán cơm sinh viên", "Giá chỉ từ 25k...", "Cầu Giấy", 210, 34)
    ),
    mutableListOf(
        UserLeaderboard("u1", "Minh Anh", "ĐH Quốc Gia", null, 1, 24, 150, 30, 12, 7)
    ),
    mutableListOf(
        PlaceLeaderboard("pl1", "Bún Đậu Mắm Tôm Phố Cổ", null, 1, 4.9, 150, 42, 320, "Gần ĐH Quốc Gia", "12 Xuân Thủy")
    ),
    mutableListOf(
        UniversityLeaderboard("uni1", 1, "Đại học Quốc Gia Hà Nội", "VNU", null, 86, 1200, 420, 65, "Top cộng đồng")
    )
)

@Preview(showBackground = true, name = "Home Leaderboard - Light")
@Composable
private fun HomeLeaderboardLightPreview() {
    StudentTheme(darkTheme = false) {
        StudentAmbientBackground {
            HomeLeaderboardSection(
                leaderboard = previewLeaderboardModel(),
                isLoading = false,
                onViewAllClick = {},
                onUserClick = {},
                onPlaceClick = {},
                modifier = Modifier.padding(vertical = 12.dp)
            )
        }
    }
}

@Preview(showBackground = true, name = "Home Leaderboard - Dark")
@Composable
private fun HomeLeaderboardDarkPreview() {
    StudentTheme(darkTheme = true) {
        StudentAmbientBackground {
            HomeLeaderboardSection(
                leaderboard = previewLeaderboardModel(),
                isLoading = false,
                onViewAllClick = {},
                onUserClick = {},
                onPlaceClick = {},
                modifier = Modifier.padding(vertical = 12.dp)
            )
        }
    }
}
