package com.example.studentfood.feature.community.friends.detail

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.example.studentfood.core.ui.components.StudentEmptyState
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.studentfood.R
import com.example.studentfood.domain.model.community.FoodieMeetup
import com.example.studentfood.domain.model.community.FoodieSquadMember
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.feature.community.common.CommunityTopBar
import com.example.studentfood.feature.community.friends.FoodieSquad
import com.example.studentfood.feature.home.common.components.HomePlaceVerticalCard
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentOutlinedSmallButton
import com.example.studentfood.core.ui.theme.StudentSmallButton
import com.example.studentfood.core.ui.theme.StudentTheme

/**
 * Giao diện stateless cho màn hình Chi tiết Hội nhóm Ẩm thực (3 tab: Kèo đi ăn, Quán ruột, Thành viên).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodieSquadDetailScreen(
    squad: FoodieSquad?,
    selectedTab: Int,
    meetups: List<FoodieMeetup>,
    topPlaces: List<Place>,
    members: List<FoodieSquadMember>,
    currentUserId: String,
    isLoading: Boolean,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onSelectTab: (Int) -> Unit,
    onToggleJoinSquad: () -> Unit,
    onOpenSquadChat: () -> Unit,
    onOpenCreateMeetup: () -> Unit,
    onToggleJoinMeetup: (FoodieMeetup) -> Unit,
    onPlaceClick: (Place) -> Unit,
    onMemberClick: (FoodieSquadMember) -> Unit,
    onToggleFollowMember: (FoodieSquadMember) -> Unit
) {
    val dimens = StudentTheme.dimens
    val tabs = listOf("Kèo đi ăn", "Quán ruột", "Thành viên")
    val squadName = squad?.name?.takeIf { it.isNotBlank() } ?: "Hội nhóm ẩm thực"
    val squadEmoji = squad?.emoji?.takeIf { it.isNotBlank() } ?: "🍢"

    StudentAmbientBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                CommunityTopBar(title = squadName, onBack = onBack)
            },
            floatingActionButton = {
                if (selectedTab == 0) {
                    ExtendedFloatingActionButton(
                        onClick = onOpenCreateMeetup,
                        icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                        text = { Text("Đăng kèo đi ăn", fontWeight = FontWeight.Bold) },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.navigationBarsPadding()
                    )
                }
            }
        ) { innerPadding ->
            PullToRefreshBox(
                isRefreshing = isLoading,
                onRefresh = onRefresh,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Header thông tin hội nhóm
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = dimens.spacingM, vertical = dimens.spacingXs),
                        shape = RoundedCornerShape(dimens.radiusL),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(dimens.spacingM)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.tertiaryContainer,
                                    modifier = Modifier.size(52.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = squadEmoji,
                                            style = MaterialTheme.typography.headlineSmall
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(dimens.spacingM))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = squadName,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val categoryLoc = listOfNotNull(
                                        squad?.category?.takeIf { it.isNotBlank() },
                                        squad?.location?.takeIf { it.isNotBlank() }
                                    ).joinToString(" • ")
                                    if (categoryLoc.isNotBlank()) {
                                        Text(
                                            text = categoryLoc,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.tertiary
                                        )
                                    }
                                }
                            }

                            val desc = squad?.description?.takeIf { it.isNotBlank() }
                            if (desc != null) {
                                Spacer(modifier = Modifier.height(dimens.spacingS))
                                Text(
                                    text = desc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.height(dimens.spacingM))

                            val memberCount = squad?.memberCount ?: members.size
                            Row(horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)) {
                                if (squad?.isJoined == true) {
                                    StudentOutlinedSmallButton(
                                        text = "Đã tham gia ($memberCount)",
                                        onClick = onToggleJoinSquad,
                                        modifier = Modifier.weight(1f)
                                    )
                                } else {
                                    StudentSmallButton(
                                        text = "Tham gia hội ($memberCount)",
                                        onClick = onToggleJoinSquad,
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(36.dp)
                                        .clip(RoundedCornerShape(dimens.radiusM))
                                        .clickable(onClick = onOpenSquadChat),
                                    shape = RoundedCornerShape(dimens.radiusM),
                                    color = MaterialTheme.colorScheme.tertiaryContainer
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize(),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ChatBubbleOutline,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Chat Hội Nhóm",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onTertiaryContainer
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 3 Tab cố định
                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.primary
                    ) {
                        tabs.forEachIndexed { idx, title ->
                            Tab(
                                selected = selectedTab == idx,
                                onClick = { onSelectTab(idx) },
                                text = {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium
                                        )
                                    )
                                }
                            )
                        }
                    }

                    // Danh sách theo tab
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = dimens.spacingM,
                            end = dimens.spacingM,
                            top = dimens.spacingS,
                            bottom = 96.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(dimens.spacingS)
                    ) {
                        when (selectedTab) {
                            0 -> {
                                if (meetups.isEmpty()) {
                                    item(key = "empty_meetups") {
                                        SquadEmptyCard("Chưa có kèo đi ăn nào", "Nhấn \"Đăng kèo đi ăn\" để rủ hội cùng đi ăn nhé!")
                                    }
                                } else {
                                    items(meetups, key = { it.meetupId ?: it.hashCode() }) { meetup ->
                                        SquadMeetupCard(
                                            meetup = meetup,
                                            isJoined = meetup.isJoinedByUser(currentUserId),
                                            onToggleJoin = { onToggleJoinMeetup(meetup) }
                                        )
                                    }
                                }
                            }

                            1 -> {
                                if (topPlaces.isEmpty()) {
                                    item(key = "empty_places") {
                                        SquadEmptyCard("Chưa có quán ruột nào", "Các quán ăn nổi bật của hội sẽ xuất hiện tại đây.")
                                    }
                                } else {
                                    items(topPlaces, key = { it.placeId ?: it.hashCode() }) { place ->
                                        HomePlaceVerticalCard(
                                            place = place,
                                            userLat = 0.0,
                                            userLng = 0.0,
                                            onClick = { onPlaceClick(place) }
                                        )
                                    }
                                }
                            }

                            else -> {
                                if (members.isEmpty()) {
                                    item(key = "empty_members") {
                                        SquadEmptyCard("Chưa có thành viên", "Hãy tham gia hội để kết nối với mọi người.")
                                    }
                                } else {
                                    items(members, key = { it.userId ?: it.hashCode() }) { member ->
                                        SquadMemberCard(
                                            member = member,
                                            isMe = member.userId == currentUserId,
                                            onClick = { onMemberClick(member) },
                                            onToggleFollow = { onToggleFollowMember(member) }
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

@Composable
private fun SquadMeetupCard(
    meetup: FoodieMeetup,
    isJoined: Boolean,
    onToggleJoin: () -> Unit
) {
    val dimens = StudentTheme.dimens
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimens.radiusL),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(dimens.spacingM)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = meetup.title?.takeIf { it.isNotBlank() } ?: "Kèo đi ăn",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = CircleShape,
                    color = if (meetup.isFull) {
                        StudentTheme.colors.statusClosedContainer
                    } else {
                        StudentTheme.colors.statusOpenContainer
                    }
                ) {
                    Text(
                        text = "${meetup.currentMemberCount}/${meetup.maxParticipants} người",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (meetup.isFull) {
                            StudentTheme.colors.statusClosed
                        } else {
                            StudentTheme.colors.statusOpen
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            val placeName = meetup.restaurantName?.takeIf { it.isNotBlank() }
            if (placeName != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(R.drawable.ic_location),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = placeName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            val time = meetup.meetupTime?.takeIf { it.isNotBlank() }
            if (time != null) {
                Spacer(modifier = Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = time,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Chủ kèo: ${meetup.creatorName?.takeIf { it.isNotBlank() } ?: "Thành viên"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (isJoined) {
                    StudentOutlinedSmallButton(text = "Đã tham gia", onClick = onToggleJoin)
                } else {
                    StudentSmallButton(
                        text = if (meetup.isFull) "Đã đủ người" else "Tham gia kèo",
                        onClick = onToggleJoin,
                        enabled = !meetup.isFull
                    )
                }
            }
        }
    }
}

@Composable
private fun SquadMemberCard(
    member: FoodieSquadMember,
    isMe: Boolean,
    onClick: () -> Unit,
    onToggleFollow: () -> Unit
) {
    val dimens = StudentTheme.dimens
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(dimens.radiusM))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(dimens.radiusM),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(dimens.spacingM),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = member.avatarUrl?.takeIf { it.isNotBlank() } ?: R.drawable.ic_user_bg,
                contentDescription = member.name,
                placeholder = painterResource(R.drawable.ic_user_bg),
                error = painterResource(R.drawable.ic_user_bg),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
            )
            Spacer(modifier = Modifier.width(dimens.spacingM))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = member.name?.takeIf { it.isNotBlank() } ?: "Thành viên",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val sub = listOfNotNull(
                    member.role?.takeIf { it.isNotBlank() },
                    member.university?.takeIf { it.isNotBlank() }
                ).joinToString(" • ")
                if (sub.isNotBlank()) {
                    Text(
                        text = sub,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (!isMe) {
                if (member.isFollowing) {
                    StudentOutlinedSmallButton(text = "Đang theo dõi", onClick = onToggleFollow)
                } else {
                    StudentSmallButton(text = "Theo dõi", onClick = onToggleFollow)
                }
            }
        }
    }
}

@Composable
private fun SquadEmptyCard(title: String, subtitle: String) {
    StudentEmptyState(
        title = title,
        message = subtitle,
        icon = Icons.Rounded.Group,
        inCard = true,
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 28.dp)
    )
}

// ==================== PREVIEWS ====================

@Preview(showBackground = true, showSystemUi = true, name = "Squad Detail - Light")
@Composable
private fun SquadDetailLightPreview() {
    StudentTheme(darkTheme = false) {
        FoodieSquadDetailScreen(
            squad = FoodieSquad("s1", "Team Buffet Lẩu 139k", "🍢", "Săn kèo lẩu nướng sinh viên Hà Nội", 48, true),
            selectedTab = 0,
            meetups = listOf(
                FoodieMeetup("m1", "s1", "Team Buffet", "Lẩu nướng cuối tuần", "u1", "Minh Anh", null, "UTC", null, "Lẩu Wang Cầu Giấy", null, "19:00 - Tối nay", 4)
            ),
            topPlaces = emptyList(),
            members = emptyList(),
            currentUserId = "u1",
            isLoading = false,
            onBack = {},
            onRefresh = {},
            onSelectTab = {},
            onToggleJoinSquad = {},
            onOpenSquadChat = {},
            onOpenCreateMeetup = {},
            onToggleJoinMeetup = {},
            onPlaceClick = {},
            onMemberClick = {},
            onToggleFollowMember = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Squad Detail - Dark")
@Composable
private fun SquadDetailDarkPreview() {
    StudentTheme(darkTheme = true) {
        FoodieSquadDetailScreen(
            squad = FoodieSquad("s1", "Team Trà Sữa UTC", "🧋", "Cùng nhau review mọi quán trà sữa", 32, false),
            selectedTab = 0,
            meetups = emptyList(),
            topPlaces = emptyList(),
            members = emptyList(),
            currentUserId = "u1",
            isLoading = false,
            onBack = {},
            onRefresh = {},
            onSelectTab = {},
            onToggleJoinSquad = {},
            onOpenSquadChat = {},
            onOpenCreateMeetup = {},
            onToggleJoinMeetup = {},
            onPlaceClick = {},
            onMemberClick = {},
            onToggleFollowMember = {}
        )
    }
}
