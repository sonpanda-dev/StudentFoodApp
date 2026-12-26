package com.example.studentfood.feature.community.friends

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import com.example.studentfood.domain.model.community.FoodBuddyRequest
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentOutlinedSmallButton
import com.example.studentfood.core.ui.theme.StudentSearchField
import com.example.studentfood.core.ui.theme.StudentSmallButton
import com.example.studentfood.core.ui.theme.StudentTheme
import java.util.Locale

/**
 * Giao diện stateless cho Tab Bạn bè & Hội nhóm (`friends/`):
 * Search bar, Food Buddy Hero & Feed, Hội nhóm ẩm thực, Gợi ý kết bạn, Reviewer nổi bật, Hoạt động bạn bè.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityFriendsScreen(
    searchQuery: String,
    universityLabel: String,
    currentUserId: String = "",
    foodBuddies: List<FoodBuddyRequest>,
    squads: List<FoodieSquad>,
    suggestions: List<FriendSuggestion>,
    topContributors: List<FriendSuggestion>,
    activities: List<FriendActivity>,
    isLoading: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onOpenCreateFoodBuddy: () -> Unit,
    onOpenCreateSquad: () -> Unit,
    onBuddyClick: (FoodBuddyRequest) -> Unit = {},
    onBuddyInterestClick: (FoodBuddyRequest) -> Unit,
    onBuddyChatClick: (FoodBuddyRequest) -> Unit,
    onBuddyGroupChatClick: (FoodBuddyRequest) -> Unit = {},
    onSquadClick: (FoodieSquad) -> Unit,
    onToggleJoinSquad: (FoodieSquad) -> Unit,
    onUserClick: (userId: String, reviewCount: Int) -> Unit,
    onToggleFollowUser: (FriendSuggestion) -> Unit,
    onActivityPlaceClick: (placeId: String) -> Unit,
    onToggleLikeActivity: (FriendActivity) -> Unit
) {
    val dimens = StudentTheme.dimens
    val density = LocalDensity.current
    val navBarBottomDp = with(density) { WindowInsets.navigationBars.getBottom(density).toDp() }
    val bottomPadding = navBarBottomDp + 24.dp

    PullToRefreshBox(
        isRefreshing = isLoading,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = dimens.spacingS, bottom = bottomPadding),
            verticalArrangement = Arrangement.spacedBy(dimens.spacingM)
        ) {
            // 1. Ô tìm kiếm gọn 42dp
            item(key = "friends_search") {
                StudentSearchField(
                    query = searchQuery,
                    onQueryChange = onSearchQueryChange,
                    placeholder = "Tìm bạn bè, hội ăn uống, reviewer...",
                    modifier = Modifier.padding(horizontal = dimens.spacingM)
                )
            }

            // 2. Section 0: Food Buddy Hero & Feed
            item(key = "food_buddy_hero") {
                FoodBuddyHeroCard(
                    universityLabel = universityLabel,
                    onClick = onOpenCreateFoodBuddy,
                    modifier = Modifier.padding(horizontal = dimens.spacingM)
                )
            }

            if (foodBuddies.isNotEmpty()) {
                item(key = "food_buddy_list") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = dimens.spacingM),
                        horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)
                    ) {
                        items(foodBuddies, key = { it.id ?: it.hashCode() }) { buddy ->
                            val isHost = currentUserId.isNotBlank() && buddy.userId == currentUserId
                            FoodBuddyCard(
                                buddy = buddy,
                                isHost = isHost,
                                onCardClick = { onBuddyClick(buddy) },
                                onInterestClick = { onBuddyInterestClick(buddy) },
                                onChatClick = { onBuddyChatClick(buddy) },
                                onGroupChatClick = { onBuddyGroupChatClick(buddy) }
                            )
                        }
                    }
                }
            }

            // 3. Section 1: Hội nhóm ẩm thực (FoodieSquad)
            item(key = "squads_section") {
                Column {
                    FriendsSectionHeader(
                        title = "Hội nhóm ẩm thực",
                        actionText = "+ Tạo hội",
                        onActionClick = onOpenCreateSquad
                    )
                    Spacer(modifier = Modifier.height(dimens.spacingXs))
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

            // 4. Section 2: Gợi ý kết bạn
            if (suggestions.isNotEmpty()) {
                item(key = "suggestions_section") {
                    Column {
                        FriendsSectionHeader(title = "Gợi ý kết bạn")
                        Spacer(modifier = Modifier.height(dimens.spacingXs))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = dimens.spacingM),
                            horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)
                        ) {
                            items(suggestions, key = { it.userId ?: it.hashCode() }) { user ->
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

            // 5. Section 3: Reviewer nổi bật
            if (topContributors.isNotEmpty()) {
                item(key = "contributors_section") {
                    Column {
                        FriendsSectionHeader(title = "Reviewer nổi bật")
                        Spacer(modifier = Modifier.height(dimens.spacingXs))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = dimens.spacingM),
                            horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)
                        ) {
                            items(topContributors, key = { "top_${it.userId ?: it.hashCode()}" }) { user ->
                                FriendSuggestionHorizontalCard(
                                    user = user,
                                    isContributorHighlight = true,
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

            // 6. Section 4: Hoạt động bạn bè
            item(key = "activities_header") {
                FriendsSectionHeader(title = "Hoạt động bạn bè")
            }

            if (activities.isEmpty()) {
                item(key = "activities_empty") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = dimens.spacingM),
                        shape = RoundedCornerShape(dimens.radiusM),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Text(
                            text = "Chưa có hoạt động gần đây từ bạn bè.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(dimens.spacingXl)
                        )
                    }
                }
            } else {
                items(activities, key = { it.id ?: it.hashCode() }) { activity ->
                    FriendActivityCard(
                        activity = activity,
                        onUserClick = {
                            val uid = activity.userId
                            if (!uid.isNullOrBlank()) onUserClick(uid, 0)
                        },
                        onPlaceClick = {
                            val pid = activity.placeId
                            if (!pid.isNullOrBlank()) onActivityPlaceClick(pid)
                        },
                        onLikeClick = { onToggleLikeActivity(activity) },
                        modifier = Modifier.padding(horizontal = dimens.spacingM)
                    )
                }
            }
        }
    }
}

@Composable
private fun FriendsSectionHeader(
    title: String,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    val dimens = StudentTheme.dimens
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = dimens.spacingM),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
        if (!actionText.isNullOrBlank() && onActionClick != null) {
            TextButton(
                onClick = onActionClick,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
            ) {
                Text(
                    text = actionText,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun FoodBuddyHeroCard(
    universityLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(dimens.radiusL))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(dimens.radiusL),
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer,
                            MaterialTheme.colorScheme.tertiaryContainer
                        )
                    )
                )
                .padding(dimens.spacingM)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(dimens.spacingM))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Food Buddy • Tìm bạn đi ăn",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Đang tìm bạn đi ăn trưa quanh $universityLabel",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(dimens.spacingS))
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Text(
                        text = "+ Đăng",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FoodBuddyCard(
    buddy: FoodBuddyRequest,
    isHost: Boolean,
    onCardClick: () -> Unit,
    onInterestClick: () -> Unit,
    onChatClick: () -> Unit,
    onGroupChatClick: () -> Unit
) {
    val dimens = StudentTheme.dimens
    val mealLabel = when (buddy.mealType?.uppercase()) {
        "LUNCH" -> "Ăn trưa"
        "DINNER" -> "Ăn tối"
        "COFFEE", "TEA" -> "Trà sữa / Cafe"
        "SNACK", "COMBO" -> "Ăn vặt"
        else -> "Đi ăn cùng"
    }
    val myStatus = buddy.myInterestStatus?.uppercase()
    val isApprovedMember = myStatus == "ACCEPTED" || (!isHost && buddy.canAccessGroupChat)
    val hostHasGroupChat = isHost && (buddy.canAccessGroupChat || buddy.acceptedCount > 0)

    Surface(
        modifier = Modifier
            .width(264.dp)
            .clip(RoundedCornerShape(dimens.radiusL))
            .clickable(onClick = onCardClick),
        shape = RoundedCornerShape(dimens.radiusL),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            if (isHost && buddy.pendingCount > 0) 1.5.dp else dimens.borderWidthS,
            if (isHost && buddy.pendingCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(modifier = Modifier.padding(dimens.spacingM)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = buddy.userAvatar?.takeIf { it.isNotBlank() } ?: R.drawable.ic_user_bg,
                    contentDescription = buddy.userName,
                    placeholder = painterResource(R.drawable.ic_user_bg),
                    error = painterResource(R.drawable.ic_user_bg),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isHost) "Bạn (Chủ kèo)" else (buddy.userName?.takeIf { it.isNotBlank() } ?: "Sinh viên"),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (buddy.acceptedCount > 0) {
                            "${buddy.acceptedCount + 1} người đã ghép nhóm"
                        } else {
                            buddy.universityName?.takeIf { it.isNotBlank() } ?: "Cộng đồng SV"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (buddy.acceptedCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = if (isHost && buddy.pendingCount > 0) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.tertiaryContainer
                    }
                ) {
                    Text(
                        text = if (isHost && buddy.pendingCount > 0) "${buddy.pendingCount} chờ duyệt" else mealLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = if (isHost && buddy.pendingCount > 0) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onTertiaryContainer
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = buddy.message.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            val loc = buddy.location?.takeIf { it.isNotBlank() }
            if (loc != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(R.drawable.ic_location),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = loc,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                when {
                    isHost -> {
                        val btnText = if (buddy.pendingCount > 0) {
                            "Duyệt (${buddy.pendingCount})"
                        } else {
                            "Quản lý (${buddy.acceptedCount})"
                        }
                        StudentSmallButton(
                            text = btnText,
                            onClick = onCardClick,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(dimens.radiusM),
                            color = if (hostHasGroupChat) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(dimens.radiusM))
                                .clickable(onClick = {
                                    if (hostHasGroupChat) onGroupChatClick() else onCardClick()
                                })
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.ChatBubbleOutline,
                                    contentDescription = "Nhóm chat tạm thời",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    isApprovedMember -> {
                        StudentSmallButton(
                            text = "Vào nhóm chat",
                            onClick = onGroupChatClick,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    myStatus == "PENDING" || buddy.isInterested -> {
                        StudentOutlinedSmallButton(
                            text = "Chờ duyệt...",
                            onClick = onCardClick,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(dimens.radiusM),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(dimens.radiusM))
                                .clickable(onClick = onChatClick)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.ChatBubbleOutline,
                                    contentDescription = "Nhắn tin",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    myStatus == "DECLINED" -> {
                        StudentOutlinedSmallButton(
                            text = "Chưa được duyệt",
                            onClick = onCardClick,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    else -> {
                        StudentSmallButton(
                            text = "Xin đi cùng (${buddy.interestedCount})",
                            onClick = onInterestClick,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(dimens.radiusM),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(dimens.radiusM))
                                .clickable(onClick = onChatClick)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.ChatBubbleOutline,
                                    contentDescription = "Nhắn tin",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FoodieSquadHorizontalCard(
    squad: FoodieSquad,
    onClick: () -> Unit,
    onToggleJoin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    Surface(
        modifier = modifier
            .width(196.dp)
            .clip(RoundedCornerShape(dimens.radiusL))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(dimens.radiusL),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(dimens.spacingM)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = squad.emoji?.takeIf { it.isNotBlank() } ?: "🍢",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = squad.name?.takeIf { it.isNotBlank() } ?: "Hội ẩm thực",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${squad.memberCount} thành viên",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = squad.description?.takeIf { it.isNotBlank() } ?: "Cùng nhau khám phá quán ngon!",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.height(34.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (squad.isJoined) {
                StudentOutlinedSmallButton(
                    text = "Đã tham gia",
                    onClick = onToggleJoin,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                StudentSmallButton(
                    text = "Tham gia hội",
                    onClick = onToggleJoin,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun FriendSuggestionHorizontalCard(
    user: FriendSuggestion,
    onClick: () -> Unit,
    onToggleFollow: () -> Unit,
    modifier: Modifier = Modifier,
    isContributorHighlight: Boolean = false
) {
    val dimens = StudentTheme.dimens
    Surface(
        modifier = modifier
            .width(156.dp)
            .clip(RoundedCornerShape(dimens.radiusL))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(dimens.radiusL),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            dimens.borderWidthS,
            if (isContributorHighlight) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(dimens.spacingM),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AsyncImage(
                model = user.avatarUrl?.takeIf { it.isNotBlank() } ?: R.drawable.ic_user_bg,
                contentDescription = user.name,
                placeholder = painterResource(R.drawable.ic_user_bg),
                error = painterResource(R.drawable.ic_user_bg),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = user.name?.takeIf { it.isNotBlank() } ?: "Sinh viên",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = user.university?.takeIf { it.isNotBlank() } ?: "${user.reviewCount} đánh giá",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (user.reviewCount > 0) {
                Text(
                    text = "${user.reviewCount} review",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (user.isFollowing) {
                StudentOutlinedSmallButton(
                    text = "Đang theo dõi",
                    onClick = onToggleFollow,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                StudentSmallButton(
                    text = "Theo dõi",
                    onClick = onToggleFollow,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun FriendActivityCard(
    activity: FriendActivity,
    onUserClick: () -> Unit,
    onPlaceClick: () -> Unit,
    onLikeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(dimens.radiusM))
            .clickable(onClick = onPlaceClick),
        shape = RoundedCornerShape(dimens.radiusM),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(dimens.spacingM)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = activity.userAvatar?.takeIf { it.isNotBlank() } ?: R.drawable.ic_user_bg,
                    contentDescription = activity.userName,
                    placeholder = painterResource(R.drawable.ic_user_bg),
                    error = painterResource(R.drawable.ic_user_bg),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onUserClick)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${activity.userName.orEmpty()} ${activity.actionText.orEmpty()}".trim(),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = activity.timeAgo?.takeIf { it.isNotBlank() } ?: "Gần đây",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = StudentTheme.colors.starGold,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = String.format(Locale.getDefault(), "%.1f", activity.rating),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (!activity.placeName.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = activity.placeName.orEmpty(),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (!activity.comment.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = activity.comment.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onLikeClick)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (activity.isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = "Thích",
                    tint = if (activity.isLiked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (activity.likeCount > 0) "${activity.likeCount} lượt thích" else "Thích",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (activity.isLiked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// ==================== PREVIEWS ====================

@Preview(showBackground = true, showSystemUi = true, name = "Friends Hub - Light")
@Composable
private fun FriendsHubLightPreview() {
    StudentTheme(darkTheme = false) {
        StudentAmbientBackground {
            CommunityFriendsScreen(
                searchQuery = "",
                universityLabel = "ĐH GTVT (UTC)",
                foodBuddies = listOf(
                    FoodBuddyRequest(
                        "b1", "u1", "Minh Anh", null, "UTC", "LUNCH",
                        "Tìm bạn ăn bún đậu trưa nay quanh Cầu Giấy!", "Cầu Giấy"
                    )
                ),
                squads = listOf(
                    FoodieSquad("s1", "Team Buffet 139k", "🍢", "Săn buffet lẩu nướng giá SV", 48, true)
                ),
                suggestions = listOf(
                    FriendSuggestion("u2", "Tuấn Kiệt", null, "Bách Khoa", "Cơm tấm", 18, false, false)
                ),
                topContributors = listOf(
                    FriendSuggestion("u3", "Thanh Thảo", null, "UTC", "Trà sữa", 52, true, true)
                ),
                activities = emptyList(),
                isLoading = false,
                onSearchQueryChange = {},
                onRefresh = {},
                onOpenCreateFoodBuddy = {},
                onOpenCreateSquad = {},
                onBuddyInterestClick = {},
                onBuddyChatClick = {},
                onSquadClick = {},
                onToggleJoinSquad = {},
                onUserClick = { _, _ -> },
                onToggleFollowUser = {},
                onActivityPlaceClick = {},
                onToggleLikeActivity = {}
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Friends Hub - Dark")
@Composable
private fun FriendsHubDarkPreview() {
    StudentTheme(darkTheme = true) {
        StudentAmbientBackground {
            CommunityFriendsScreen(
                searchQuery = "",
                universityLabel = "UTC",
                foodBuddies = emptyList(),
                squads = emptyList(),
                suggestions = emptyList(),
                topContributors = emptyList(),
                activities = emptyList(),
                isLoading = false,
                onSearchQueryChange = {},
                onRefresh = {},
                onOpenCreateFoodBuddy = {},
                onOpenCreateSquad = {},
                onBuddyInterestClick = {},
                onBuddyChatClick = {},
                onSquadClick = {},
                onToggleJoinSquad = {},
                onUserClick = { _, _ -> },
                onToggleFollowUser = {},
                onActivityPlaceClick = {},
                onToggleLikeActivity = {}
            )
        }
    }
}
