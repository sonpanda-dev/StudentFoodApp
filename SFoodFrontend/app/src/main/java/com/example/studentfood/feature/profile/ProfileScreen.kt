package com.example.studentfood.feature.profile

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.studentfood.R
import com.example.studentfood.core.media.image.AvatarUtils
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentBrandLogo
import com.example.studentfood.core.ui.theme.StudentGuestLoginCard
import com.example.studentfood.core.ui.theme.StudentTheme
import com.example.studentfood.feature.profile.points.StudentPointsSummaryUi
import com.example.studentfood.feature.profile.points.parseBadgeHexColor
import com.example.studentfood.feature.profile.points.resolvePointTitleIcon

object ProfileMenuIds {
    const val EDIT_PROFILE = 1
    const val NOTIFICATION = 2
    const val MY_REVIEW = 3
    const val FAVORITES = 4
    const val ACTIVITY_HISTORY = 5
    const val PROMOTION = 6
    const val SUPPORT = 7
    const val POLICY = 8
    const val SETTINGS = 9
    const val MANAGE_RESTAURANT = 10
    const val BECOME_OWNER = 11
    const val MY_CLAIMS = 12
    const val BIOMETRIC_AUTH = 13
    const val MY_POSTS = 14
    const val SAVED_POSTS = 15
    const val SAVED_VIDEOS = 16
    const val JOINED_GROUPS = 17
    const val THEME_COLOR = 18
}

@Immutable
data class ProfileMenuItemUi(
    val id: Int,
    @param:DrawableRes val iconRes: Int,
    val title: String,
    val subtitle: String? = null,
    val isHighlight: Boolean = false
)

@Immutable
data class ProfileMenuGroupUi(
    val title: String,
    val items: List<ProfileMenuItemUi>
)

@Immutable
data class ProfileUiState(
    val isLoggedIn: Boolean = false,
    val fullName: String = "",
    val username: String = "",
    val email: String = "",
    val bio: String? = null,
    val avatarUrl: String? = null,
    val universityName: String? = null,
    val roleLabel: String = "Sinh viên",
    val showPointsSection: Boolean = false,
    val pointsSummary: StudentPointsSummaryUi? = null,
    val menuGroups: List<ProfileMenuGroupUi> = emptyList(),
    val isLoading: Boolean = false
)

@Composable
fun ProfileScreen(
    uiState: ProfileUiState,
    onLoginClick: () -> Unit,
    onHeaderClick: () -> Unit,
    onMenuItemClick: (ProfileMenuItemUi) -> Unit,
    onLogoutClick: () -> Unit,
    onOpenPointsTitles: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens

    StudentAmbientBackground(modifier = modifier) {
        if (uiState.isLoading) {
            ProfileScreenShimmer()
        } else if (!uiState.isLoggedIn) {
            ProfileGuestView(onLoginClick = onLoginClick)
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Thanh thương hiệu trên cùng + Nút thông báo & cài đặt nhanh
                item(key = "profile_top_bar") {
                    ProfileTopBar(
                        onNotificationClick = {
                            onMenuItemClick(
                                ProfileMenuItemUi(
                                    ProfileMenuIds.NOTIFICATION,
                                    R.drawable.ic_notification,
                                    "Thông báo"
                                )
                            )
                        },
                        onSettingsClick = {
                            onMenuItemClick(
                                ProfileMenuItemUi(
                                    ProfileMenuIds.SETTINGS,
                                    R.drawable.ic_setting,
                                    "Cài đặt"
                                )
                            )
                        }
                    )
                }

                // 2. Hero Profile Card (Avatar viền xanh, tên, vai trò, trường, bio + 3 phím tắt nhanh)
                item(key = "profile_header") {
                    ProfileHeroCard(
                        fullName = uiState.fullName,
                        username = uiState.username,
                        email = uiState.email,
                        bio = uiState.bio,
                        avatarUrl = uiState.avatarUrl,
                        universityName = uiState.universityName,
                        roleLabel = uiState.roleLabel,
                        onHeaderClick = onHeaderClick,
                        onQuickActionClick = onMenuItemClick
                    )
                }

                // 2.5 Card Điểm tích lũy & Danh hiệu điểm (cho Sinh viên)
                if (uiState.showPointsSection) {
                    item(key = "profile_points_titles") {
                        ProfilePointsTitleCard(
                            summary = uiState.pointsSummary,
                            onClick = onOpenPointsTitles
                        )
                    }
                }

                // 3. Các nhóm menu đồng bộ style Home
                items(
                    items = uiState.menuGroups,
                    key = { it.title }
                ) { group ->
                    ProfileMenuGroupCard(
                        group = group,
                        onItemClick = onMenuItemClick
                    )
                }

                // 4. Nút đăng xuất + Phiên bản ứng dụng
                item(key = "profile_logout") {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        ProfileLogoutCard(onClick = onLogoutClick)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "${stringResource(R.string.app_name)} • ${stringResource(R.string.version)}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileTopBar(
    onNotificationClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val dimens = StudentTheme.dimens
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = dimens.spacingL, end = dimens.spacingL, top = dimens.spacingS),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StudentBrandLogo(fontSize = 23.sp)
        Spacer(modifier = Modifier.weight(1f))
        Surface(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .clickable(onClick = onNotificationClick),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = 0.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(R.drawable.ic_notification),
                    contentDescription = "Thông báo",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Surface(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .clickable(onClick = onSettingsClick),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = 0.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(R.drawable.ic_setting),
                    contentDescription = "Cài đặt",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun ProfileHeroCard(
    fullName: String,
    username: String,
    email: String,
    bio: String?,
    avatarUrl: String?,
    universityName: String?,
    roleLabel: String,
    onHeaderClick: () -> Unit,
    onQuickActionClick: (ProfileMenuItemUi) -> Unit
) {
    val dimens = StudentTheme.dimens
    val studentColors = StudentTheme.colors
    val avatarBorderBrush = Brush.linearGradient(
        colors = listOf(
            studentColors.brandAccentLight,
            studentColors.brandAccent,
            studentColors.brandAccentDark
        )
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = dimens.spacingL),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 0.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Dải nhấn xanh mảnh phía trên card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(avatarBorderBrush)
            )

            // Thông tin người dùng (chạm để chỉnh sửa hồ sơ)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onHeaderClick)
                    .padding(horizontal = 14.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Avatar có viền xanh gradient + nút bút nhỏ góc dưới
                    Box(modifier = Modifier.size(68.dp)) {
                        AsyncImage(
                            model = AvatarUtils.resolveAvatarSource(androidx.compose.ui.platform.LocalContext.current, avatarUrl),
                            contentDescription = fullName,
                            placeholder = painterResource(R.drawable.ic_user_bg),
                            error = painterResource(R.drawable.ic_user_bg),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .border(width = 2.dp, brush = avatarBorderBrush, shape = CircleShape)
                                .padding(2.dp)
                                .clip(CircleShape)
                        )
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(22.dp),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.surface)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_edit),
                                    contentDescription = "Chỉnh sửa hồ sơ",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(11.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = fullName.ifBlank { "Người dùng" },
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 16.5.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Surface(
                                shape = CircleShape,
                                color = studentColors.brandSoftContainer
                            ) {
                                Text(
                                    text = roleLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = studentColors.brandText,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }

                        val subIdentity = when {
                            email.isNotBlank() -> email
                            username.isNotBlank() -> "@$username"
                            else -> ""
                        }
                        if (subIdentity.isNotBlank()) {
                            Text(
                                text = subIdentity,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }

                        if (!universityName.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(5.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.School,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = universityName,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = studentColors.brandText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(20.dp)
                    )
                }

                if (!bio.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = bio.trim(),
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            HorizontalDivider(
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                modifier = Modifier.padding(horizontal = 14.dp)
            )

            // 3 Phím tắt nhanh đồng bộ ô squircle xanh dịu của Home Category
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ProfileQuickShortcut(
                    iconRes = R.drawable.ic_favorite,
                    label = "Yêu thích",
                    onClick = {
                        onQuickActionClick(
                            ProfileMenuItemUi(ProfileMenuIds.FAVORITES, R.drawable.ic_favorite, "Quán yêu thích")
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
                ProfileQuickShortcut(
                    iconRes = R.drawable.ic_my_review,
                    label = "Đánh giá",
                    onClick = {
                        onQuickActionClick(
                            ProfileMenuItemUi(ProfileMenuIds.MY_REVIEW, R.drawable.ic_my_review, "Bài đánh giá của tôi")
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
                ProfileQuickShortcut(
                    iconRes = R.drawable.ic_offer,
                    label = "Khuyến mãi",
                    onClick = {
                        onQuickActionClick(
                            ProfileMenuItemUi(ProfileMenuIds.PROMOTION, R.drawable.ic_offer, "Khuyến mãi")
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ProfileQuickShortcut(
    @DrawableRes iconRes: Int,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val studentColors = StudentTheme.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.size(38.dp),
            shape = RoundedCornerShape(12.dp),
            color = studentColors.brandSoftContainer,
            border = BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.primary.copy(
                    alpha = if (studentColors.isDark) 0.28f else 0.16f
                )
            )
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = label,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ProfilePointsTitleCard(
    summary: StudentPointsSummaryUi?,
    onClick: () -> Unit
) {
    val dimens = StudentTheme.dimens
    val points = summary?.rewardPoints ?: 0
    val title = summary?.currentTitle
    val titleName = title?.name ?: summary?.reviewerBadge ?: "Tân binh sành ăn"
    val badgeColor = parseBadgeHexColor(title?.badgeColorHex, MaterialTheme.colorScheme.primary)
    val nextTitle = summary?.nextTitle
    val progress = summary?.progressPercent ?: 0f

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = dimens.spacingL)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(dimens.borderWidthS, badgeColor.copy(alpha = 0.35f)),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = badgeColor.copy(alpha = 0.15f),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = resolvePointTitleIcon(title?.badgeIcon),
                            contentDescription = null,
                            tint = badgeColor,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Điểm & Danh hiệu",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = titleName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = badgeColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = badgeColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "$points điểm",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = badgeColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = "Xem danh hiệu",
                    tint = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(CircleShape),
                    color = badgeColor,
                    trackColor = badgeColor.copy(alpha = 0.16f),
                    strokeCap = StrokeCap.Round
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (nextTitle != null) {
                            "Còn ${summary.pointsToNextTitle} điểm để lên \"${nextTitle.name}\""
                        } else {
                            "Bạn đang ở danh hiệu cao nhất!"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Đổi danh hiệu",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileGuestView(onLoginClick: () -> Unit) {
    StudentGuestLoginCard(
        title = stringResource(R.string.profile_guest_title),
        description = stringResource(R.string.profile_guest_desc),
        actionText = stringResource(R.string.btn_login_now),
        onActionClick = onLoginClick
    )
}

@Composable
private fun ProfileMenuGroupCard(
    group: ProfileMenuGroupUi,
    onItemClick: (ProfileMenuItemUi) -> Unit
) {
    val dimens = StudentTheme.dimens
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = dimens.spacingL)
    ) {
        // Section header thanh dọc xanh lá đồng bộ Home
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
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
                text = group.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                group.items.forEachIndexed { index, item ->
                    ProfileMenuRow(
                        item = item,
                        onClick = { onItemClick(item) }
                    )
                    if (index < group.items.lastIndex) {
                        HorizontalDivider(
                            thickness = 0.5.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                            modifier = Modifier.padding(start = 62.dp, end = 14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileMenuRow(
    item: ProfileMenuItemUi,
    onClick: () -> Unit
) {
    val studentColors = StudentTheme.colors
    val rowBg = if (item.isHighlight) {
        studentColors.brandSoftContainer.copy(alpha = if (studentColors.isDark) 0.45f else 0.55f)
    } else {
        Color.Transparent
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(rowBg)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Ô icon squircle bo góc 12dp đồng bộ Category
        Surface(
            modifier = Modifier.size(36.dp),
            shape = RoundedCornerShape(12.dp),
            color = if (item.isHighlight) {
                MaterialTheme.colorScheme.primary
            } else {
                studentColors.brandSoftContainer
            }
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(item.iconRes),
                    contentDescription = item.title,
                    tint = if (item.isHighlight) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    modifier = Modifier.size(19.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 14.sp,
                    fontWeight = if (item.isHighlight) FontWeight.Bold else FontWeight.SemiBold
                ),
                color = if (item.isHighlight) {
                    studentColors.brandText
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!item.subtitle.isNullOrBlank()) {
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = if (item.isHighlight) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outline
            },
            modifier = Modifier.size(19.dp)
        )
    }
}

@Composable
private fun ProfileLogoutCard(onClick: () -> Unit) {
    val dimens = StudentTheme.dimens
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = dimens.spacingL)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = dimens.borderWidthS,
            color = MaterialTheme.colorScheme.error.copy(alpha = 0.35f)
        ),
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_logout),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(19.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.logout),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

// ==================== PREVIEWS ====================

private fun sampleProfileUiState(): ProfileUiState = ProfileUiState(
    isLoggedIn = true,
    fullName = "Nguyễn Minh Anh",
    username = "minhanh_sv",
    email = "minhanh.sv@utc.edu.vn",
    universityName = "ĐH Giao thông Vận tải",
    roleLabel = "Sinh viên",
    bio = "Tín đồ ẩm thực quanh khu Cầu Giấy & Bách Khoa 🍜",
    menuGroups = listOf(
        ProfileMenuGroupUi(
            title = "Nâng cấp tài khoản",
            items = listOf(
                ProfileMenuItemUi(
                    id = ProfileMenuIds.BECOME_OWNER,
                    iconRes = R.drawable.ic_place,
                    title = "Đăng ký làm Chủ quán",
                    isHighlight = true
                )
            )
        ),
        ProfileMenuGroupUi(
            title = "Tài khoản",
            items = listOf(
                ProfileMenuItemUi(ProfileMenuIds.EDIT_PROFILE, R.drawable.ic_edit, "Chỉnh sửa hồ sơ"),
                ProfileMenuItemUi(ProfileMenuIds.NOTIFICATION, R.drawable.ic_notification, "Thông báo")
            )
        ),
        ProfileMenuGroupUi(
            title = "Bảo mật & Đăng nhập",
            items = listOf(
                ProfileMenuItemUi(
                    id = ProfileMenuIds.BIOMETRIC_AUTH,
                    iconRes = R.drawable.ic_fingerprint,
                    title = "Đăng nhập bằng vân tay",
                    subtitle = "Đã bật • Chạm để tắt"
                )
            )
        )
    )
)

@Preview(showBackground = true, name = "ProfileScreen - Light")
@Composable
private fun ProfileScreenLightPreview() {
    StudentTheme(darkTheme = false) {
        ProfileScreen(
            uiState = sampleProfileUiState(),
            onLoginClick = {},
            onHeaderClick = {},
            onMenuItemClick = {},
            onLogoutClick = {}
        )
    }
}

@Preview(showBackground = true, name = "ProfileScreen - Dark")
@Composable
private fun ProfileScreenDarkPreview() {
    StudentTheme(darkTheme = true) {
        ProfileScreen(
            uiState = sampleProfileUiState(),
            onLoginClick = {},
            onHeaderClick = {},
            onMenuItemClick = {},
            onLogoutClick = {}
        )
    }
}
