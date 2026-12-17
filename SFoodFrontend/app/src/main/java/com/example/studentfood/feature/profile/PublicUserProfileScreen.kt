package com.example.studentfood.feature.profile

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.People
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.studentfood.core.ui.components.StudentEmptyState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.studentfood.R
import com.example.studentfood.domain.model.user.FriendStatus
import com.example.studentfood.feature.admin.users.UserActivityStatus
import com.example.studentfood.feature.community.common.CommunityPostCard
import com.example.studentfood.feature.community.common.PostCardModel
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentStatusBadge
import com.example.studentfood.core.ui.theme.StudentTheme

@Immutable
data class PublicUserProfileUiState(
    val fullName: String = "",
    val username: String = "",
    val avatarUrl: String? = null,
    val roleLabel: String = "Sinh viên",
    val bio: String? = null,
    val email: String = "",
    val reviewCount: Int = 0,
    val joinedAtText: String = "",
    val lastAccessText: String = "",
    val activityType: UserActivityStatus.Type = UserActivityStatus.Type.UNKNOWN,
    val mode: PublicProfileSocialViewModel.Mode = PublicProfileSocialViewModel.Mode.UNKNOWN,
    val friendStatus: FriendStatus = FriendStatus.NONE,
    val posts: List<PostCardModel> = emptyList(),
    val isPostsLoading: Boolean = false
) {
    val showActionButtons: Boolean
        get() = mode == PublicProfileSocialViewModel.Mode.OTHER

    val canViewDetailsAndPosts: Boolean
        get() = mode == PublicProfileSocialViewModel.Mode.SELF ||
            mode == PublicProfileSocialViewModel.Mode.ADMIN ||
            (mode == PublicProfileSocialViewModel.Mode.OTHER && friendStatus == FriendStatus.FRIENDS)

    val showFriendsOnlyEmpty: Boolean
        get() = !canViewDetailsAndPosts
}

@Composable
fun PublicUserProfileScreen(
    uiState: PublicUserProfileUiState,
    onBackClick: () -> Unit,
    onSendMessageClick: () -> Unit,
    onFriendActionClick: () -> Unit,
    onPostCommentClick: (PostCardModel) -> Unit,
    onPostShareClick: (PostCardModel) -> Unit,
    onPostImageClick: (String) -> Unit,
    onPostVideoClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    var expandedPostIds by remember { mutableStateOf(setOf<String>()) }

    StudentAmbientBackground(modifier = modifier) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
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
                            text = "Hồ sơ người dùng",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(bottom = dimens.spacing2xl)
            ) {
                // Cover + Overlapping Avatar + Identity + Action Buttons
                item(key = "public_header") {
                    PublicProfileHeader(
                        uiState = uiState,
                        onSendMessageClick = onSendMessageClick,
                        onFriendActionClick = onFriendActionClick
                    )
                }

                if (uiState.canViewDetailsAndPosts) {
                    item(key = "info_card") {
                        PublicProfileInfoCard(
                            email = uiState.email,
                            reviewCount = uiState.reviewCount,
                            joinedAtText = uiState.joinedAtText,
                            lastAccessText = uiState.lastAccessText,
                            modifier = Modifier.padding(
                                horizontal = dimens.spacingM,
                                vertical = dimens.spacingS
                            )
                        )
                    }

                    item(key = "posts_header") {
                        Text(
                            text = "Bài viết đã đăng",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(
                                start = dimens.spacingL,
                                end = dimens.spacingL,
                                top = dimens.spacingM,
                                bottom = dimens.spacingS
                            )
                        )
                    }

                    if (uiState.isPostsLoading) {
                        items(3, key = { "shimmer_$it" }) {
                            PublicPostShimmerItem()
                        }
                    } else if (uiState.posts.isEmpty()) {
                        item(key = "no_posts") {
                            Text(
                                text = "Chưa có bài viết nào",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = dimens.spacing2xl)
                            )
                        }
                    } else {
                        items(
                            items = uiState.posts,
                            key = { it.stableId }
                        ) { model ->
                            val isExpanded = expandedPostIds.contains(model.stableId)
                            CommunityPostCard(
                                model = model,
                                isExpanded = isExpanded,
                                onToggleExpand = {
                                    expandedPostIds = if (isExpanded) {
                                        expandedPostIds - model.stableId
                                    } else {
                                        expandedPostIds + model.stableId
                                    }
                                },
                                onLikeClick = {},
                                onCommentClick = { onPostCommentClick(model) },
                                onShareClick = { onPostShareClick(model) },
                                onSaveClick = {},
                                onAvatarClick = {},
                                onImageClick = onPostImageClick,
                                onVideoClick = onPostVideoClick,
                                modifier = Modifier.padding(
                                    horizontal = dimens.spacingS,
                                    vertical = dimens.spacing2xs
                                )
                            )
                        }
                    }
                } else {
                    item(key = "friends_only_empty") {
                        FriendsOnlyEmptyState()
                    }
                }
            }
        }
    }
}

@Composable
private fun PublicProfileHeader(
    uiState: PublicUserProfileUiState,
    onSendMessageClick: () -> Unit,
    onFriendActionClick: () -> Unit
) {
    val dimens = StudentTheme.dimens
    val colors = StudentTheme.colors
    val dotColor = when (uiState.activityType) {
        UserActivityStatus.Type.ONLINE -> colors.statusOpen
        UserActivityStatus.Type.MINUTES,
        UserActivityStatus.Type.HOURS -> colors.statusClosing
        UserActivityStatus.Type.DAYS -> colors.statusClosed
        UserActivityStatus.Type.UNKNOWN -> colors.statusUnknown
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Cover banner (spacing_8xl = 96dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(dimens.spacing8xl)
                .background(MaterialTheme.colorScheme.primaryContainer)
        )

        // Overlapping circular avatar with online dot
        Box(
            modifier = Modifier
                .offset(y = (-52).dp)
                .size(104.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 0.dp,
                modifier = Modifier.fillMaxSize()
            ) {
                AsyncImage(
                    model = uiState.avatarUrl?.takeIf { it.isNotBlank() } ?: R.drawable.ic_user_bg,
                    contentDescription = uiState.fullName,
                    placeholder = painterResource(R.drawable.ic_user_bg),
                    error = painterResource(R.drawable.ic_user_bg),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp)
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(dotColor)
                    .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape)
            )
        }

        Column(
            modifier = Modifier
                .offset(y = (-40).dp)
                .fillMaxWidth()
                .padding(horizontal = dimens.spacingL),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = uiState.fullName.ifBlank { "Người dùng" },
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            if (uiState.username.isNotBlank()) {
                Text(
                    text = if (uiState.username.startsWith("@")) uiState.username else "@${uiState.username}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            Spacer(modifier = Modifier.height(dimens.spacingS))

            StudentStatusBadge(
                text = uiState.roleLabel,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )

            if (!uiState.bio.isNullOrBlank()) {
                Text(
                    text = uiState.bio.trim(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = dimens.spacingS)
                )
            }

            if (uiState.showActionButtons) {
                Spacer(modifier = Modifier.height(dimens.spacingM))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)
                ) {
                    Button(
                        onClick = onSendMessageClick,
                        shape = RoundedCornerShape(dimens.radiusM),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(dimens.buttonHeightM)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChatBubbleOutline,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Nhắn tin")
                    }

                    val (friendLabel, friendIcon) = when (uiState.friendStatus) {
                        FriendStatus.FRIENDS -> "Bạn bè" to Icons.Rounded.People
                        FriendStatus.REQUEST_SENT -> "Đã gửi lời mời" to Icons.Rounded.HourglassTop
                        FriendStatus.REQUEST_RECEIVED -> "Chấp nhận" to Icons.Rounded.Check
                        FriendStatus.NONE -> "Kết bạn" to Icons.Rounded.PersonAdd
                    }

                    OutlinedButton(
                        onClick = onFriendActionClick,
                        shape = RoundedCornerShape(dimens.radiusM),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .weight(1f)
                            .height(dimens.buttonHeightM)
                    ) {
                        Icon(
                            imageVector = friendIcon,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = friendLabel,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PublicProfileInfoCard(
    email: String,
    reviewCount: Int,
    joinedAtText: String,
    lastAccessText: String,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    Card(
        shape = RoundedCornerShape(dimens.radiusL),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimens.spacingM)
        ) {
            PublicInfoRow(
                iconRes = R.drawable.ic_user,
                label = "Email đăng ký",
                value = email.ifBlank { "Chưa cập nhật" }
            )
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                modifier = Modifier.padding(vertical = dimens.spacingS)
            )
            PublicInfoRow(
                iconRes = R.drawable.ic_star,
                label = "Đánh giá đã đăng",
                value = "$reviewCount bài đánh giá",
                trailingValue = reviewCount.toString()
            )
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                modifier = Modifier.padding(vertical = dimens.spacingS)
            )
            PublicInfoRow(
                iconRes = R.drawable.ic_time,
                label = "Ngày tham gia",
                value = joinedAtText.ifBlank { "Chưa cập nhật" }
            )
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                modifier = Modifier.padding(vertical = dimens.spacingS)
            )
            PublicInfoRow(
                iconRes = R.drawable.ic_time,
                label = "Hoạt động gần nhất",
                value = lastAccessText.ifBlank { "Chưa ghi nhận hoạt động" }
            )
        }
    }
}

@Composable
private fun PublicInfoRow(
    @DrawableRes iconRes: Int,
    label: String,
    value: String,
    trailingValue: String? = null
) {
    val dimens = StudentTheme.dimens
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(dimens.radiusM),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
            modifier = Modifier.size(dimens.avatarSizeL)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(dimens.iconM)
                )
            }
        }
        Spacer(modifier = Modifier.width(dimens.spacingM))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (trailingValue != null) {
            Text(
                text = trailingValue,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun FriendsOnlyEmptyState() {
    StudentEmptyState(
        title = "Hãy kết bạn với nhau",
        message = "Hãy kết bạn với nhau để biết thêm thông tin và xem các bài viết của người này",
        icon = null,
        painter = painterResource(R.drawable.ic_community),
        iconContainerSize = 72.dp,
        iconSize = 36.dp,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 32.dp, vertical = 32.dp)
    )
}

@Composable
private fun PublicPostShimmerItem() {
    val base = StudentTheme.colors.shimmerBase
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.55f)
                    .height(16.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(base)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(base)
            )
        }
    }
}

// ==================== PREVIEWS ====================

private fun samplePublicProfileState(): PublicUserProfileUiState = PublicUserProfileUiState(
    fullName = "Trần Hoàng Nam",
    username = "@hoangnam_utc",
    roleLabel = "Sinh viên",
    bio = "Thích khám phá quán ăn ngon rẻ quanh khu vực Cầu Giấy.",
    email = "hoangnam@utc.edu.vn",
    reviewCount = 14,
    joinedAtText = "12/09/2024",
    lastAccessText = "Đang hoạt động",
    activityType = UserActivityStatus.Type.ONLINE,
    mode = PublicProfileSocialViewModel.Mode.OTHER,
    friendStatus = FriendStatus.FRIENDS
)

@Preview(showBackground = true, name = "PublicUserProfileScreen - Light")
@Composable
private fun PublicUserProfileLightPreview() {
    StudentTheme(darkTheme = false) {
        PublicUserProfileScreen(
            uiState = samplePublicProfileState(),
            onBackClick = {},
            onSendMessageClick = {},
            onFriendActionClick = {},
            onPostCommentClick = {},
            onPostShareClick = {},
            onPostImageClick = {},
            onPostVideoClick = {}
        )
    }
}

@Preview(showBackground = true, name = "PublicUserProfileScreen - Dark")
@Composable
private fun PublicUserProfileDarkPreview() {
    StudentTheme(darkTheme = true) {
        PublicUserProfileScreen(
            uiState = samplePublicProfileState(),
            onBackClick = {},
            onSendMessageClick = {},
            onFriendActionClick = {},
            onPostCommentClick = {},
            onPostShareClick = {},
            onPostImageClick = {},
            onPostVideoClick = {}
        )
    }
}
