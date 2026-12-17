package com.example.studentfood.feature.community

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.studentfood.R
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentBrandLogo
import com.example.studentfood.core.ui.theme.StudentGuestLoginCard
import com.example.studentfood.core.ui.theme.StudentTheme
import kotlinx.coroutines.launch

internal val COMMUNITY_LOCATION_OPTIONS = listOf(
    "" to "Tất cả địa điểm",
    "Hà Nội" to "Hà Nội",
    "Hai Bà Trưng" to "Hai Bà Trưng",
    "Đống Đa" to "Đống Đa",
    "Cầu Giấy" to "Cầu Giấy",
    "TP. Hồ Chí Minh" to "TP. Hồ Chí Minh"
)

/**
 * Giao diện stateless chính cho màn hình Cộng đồng:
 * Navigation Drawer, Top Bar ("P.Community"), 5 Tab ngang và [HorizontalPager].
 */
@Composable
fun CommunityScreen(
    uiState: CommunityUiState,
    pagerState: PagerState,
    drawerState: DrawerState,
    visibleTabs: List<CommunityTab> = CommunityTab.STUDENT_TABS,
    isOwnerMode: Boolean = false,
    onLoginClick: () -> Unit,
    onSearchClick: () -> Unit,
    onChatListClick: () -> Unit,
    onTabClick: (CommunityTab) -> Unit,
    onDrawerAction: (CommunityDrawerAction) -> Unit,
    onLocationFilterSelected: (String) -> Unit,
    onDismissLocationDialog: () -> Unit,
    tabContent: @Composable (CommunityTab) -> Unit
) {
    val dimens = StudentTheme.dimens
    val scope = rememberCoroutineScope()
    val currentTab = visibleTabs.getOrElse(pagerState.currentPage) { visibleTabs.first() }

    if (!uiState.isLoggedIn) {
        StudentAmbientBackground {
            StudentGuestLoginCard(
                title = "Đăng nhập để tham gia cộng đồng",
                description = "Kết nối với sinh viên quanh trường, khám phá video review món ngon và rủ bạn đi ăn cùng.",
                actionText = "Đăng nhập ngay",
                onActionClick = onLoginClick
            )
        }
        return
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = currentTab != CommunityTab.NEARBY,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.surface
            ) {
                // Header người dùng
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(dimens.spacingL)
                ) {
                    AsyncImage(
                        model = uiState.userAvatarUrl?.takeIf { it.isNotBlank() } ?: R.drawable.ic_user_bg,
                        contentDescription = uiState.userName,
                        placeholder = painterResource(R.drawable.ic_user_bg),
                        error = painterResource(R.drawable.ic_user_bg),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    )
                    Spacer(modifier = Modifier.height(dimens.spacingS))
                    Text(
                        text = uiState.userName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (uiState.userEmail.isNotBlank()) {
                        Text(
                            text = uiState.userEmail,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                Spacer(modifier = Modifier.height(dimens.spacingS))

                val drawerItems = listOf(
                    Triple(CommunityDrawerAction.MY_POSTS, "Bài viết của tôi", Icons.Rounded.EditNote),
                    Triple(CommunityDrawerAction.SAVED_POSTS, "Bài viết đã lưu", Icons.Rounded.Bookmark),
                    Triple(CommunityDrawerAction.SAVED_VIDEOS, "Video đã lưu", Icons.Rounded.VideoLibrary),
                    Triple(
                        CommunityDrawerAction.FILTER_LOCATION,
                        if (uiState.selectedLocationFilter.isBlank()) {
                            "Lọc địa điểm"
                        } else {
                            "Lọc: ${uiState.selectedLocationFilter}"
                        },
                        Icons.Rounded.FilterList
                    ),
                    Triple(
                        CommunityDrawerAction.MY_REVIEWS,
                        if (isOwnerMode) "Đánh giá của khách" else "Đánh giá của tôi",
                        Icons.Rounded.RateReview
                    ),
                    Triple(CommunityDrawerAction.SETTINGS, "Cài đặt cộng đồng", Icons.Rounded.Settings)
                )

                drawerItems.forEach { (action, label, icon) ->
                    NavigationDrawerItem(
                        label = { Text(label, style = MaterialTheme.typography.bodyMedium) },
                        icon = { Icon(icon, contentDescription = null) },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            onDrawerAction(action)
                        },
                        modifier = Modifier.padding(horizontal = dimens.spacingM)
                    )
                }
            }
        }
    ) {
        val isVideoTab = currentTab == CommunityTab.VIDEO

        val body: @Composable () -> Unit = {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header top (SFood logo + Menu / Search / Comment) - ẩn trên tab Video để toàn màn hình
                if (!isVideoTab) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = dimens.spacingS)
                            .height(40.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { scope.launch { drawerState.open() } },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_menu),
                                contentDescription = "Menu",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        // Logo text SFood (@font/font_logo, 24sp)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(dimens.radiusS))
                                .clickable { onTabClick(CommunityTab.FEED) }
                                .padding(horizontal = dimens.spacing3xs)
                        ) {
                            StudentBrandLogo(fontSize = 24.sp)
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        IconButton(
                            onClick = onSearchClick,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_search),
                                contentDescription = "Tìm kiếm cộng đồng",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(2.dp))
                        IconButton(
                            onClick = onChatListClick,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_comment),
                                contentDescription = "Tin nhắn",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                }

                // Thanh tab (5 tab icon cho Student; 3 tab icon + nhãn rõ ràng cho Owner)
                val showTabLabels = visibleTabs.size <= 3
                TabRow(
                    selectedTabIndex = pagerState.currentPage.coerceIn(0, (visibleTabs.size - 1).coerceAtLeast(0)),
                    containerColor = if (isVideoTab) Color.Black else Color.Transparent,
                    contentColor = if (isVideoTab) Color.White else MaterialTheme.colorScheme.primary,
                    divider = {
                        HorizontalDivider(
                            thickness = 0.5.dp,
                            color = if (isVideoTab) {
                                Color.White.copy(alpha = 0.12f)
                            } else {
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                            }
                        )
                    },
                    modifier = if (isVideoTab) Modifier.statusBarsPadding() else Modifier
                ) {
                    visibleTabs.forEachIndexed { pageIndex, tab ->
                        val selected = pagerState.currentPage == pageIndex
                        val iconTint = when {
                            isVideoTab && selected -> Color.White
                            isVideoTab -> Color.White.copy(alpha = 0.55f)
                            selected -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        Tab(
                            selected = selected,
                            onClick = { onTabClick(tab) },
                            modifier = Modifier.height(if (showTabLabels) 42.dp else 38.dp),
                            content = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    val resId = tab.iconRes
                                    if (resId != null) {
                                        Icon(
                                            painter = painterResource(resId),
                                            contentDescription = tab.label,
                                            tint = iconTint,
                                            modifier = Modifier.size(if (showTabLabels) 19.dp else 21.dp)
                                        )
                                    } else if (tab.icon != null) {
                                        Icon(
                                            imageVector = tab.icon,
                                            contentDescription = tab.label,
                                            tint = iconTint,
                                            modifier = Modifier.size(if (showTabLabels) 19.dp else 21.dp)
                                        )
                                    }
                                    if (showTabLabels) {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            color = iconTint,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        )
                    }
                }

                // HorizontalPager (khóa vuốt ngang ở tab Bản đồ quanh trường)
                HorizontalPager(
                    state = pagerState,
                    userScrollEnabled = currentTab != CommunityTab.NEARBY,
                    beyondViewportPageCount = 1,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) { page ->
                    val tab = visibleTabs.getOrElse(page) { visibleTabs.first() }
                    tabContent(tab)
                }
            }
        }

        if (isVideoTab) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                body()
            }
        } else {
            StudentAmbientBackground { body() }
        }
    }

    if (uiState.showLocationDialog) {
        AlertDialog(
            onDismissRequest = onDismissLocationDialog,
            title = {
                Text(
                    text = "Lọc bài viết theo khu vực",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    COMMUNITY_LOCATION_OPTIONS.forEach { (value, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onLocationFilterSelected(value) }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = uiState.selectedLocationFilter == value,
                                onClick = { onLocationFilterSelected(value) }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = label, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onDismissLocationDialog) {
                    Text("Đóng")
                }
            }
        )
    }
}

// ==================== PREVIEWS ====================

@Preview(showBackground = true, showSystemUi = true, name = "Community Screen - Light")
@Composable
private fun CommunityScreenLightPreview() {
    StudentTheme(darkTheme = false) {
        CommunityScreen(
            uiState = CommunityUiState(
                isLoggedIn = true,
                userName = "Minh Anh",
                userEmail = "minhanh@utc.edu.vn"
            ),
            pagerState = rememberPagerState(initialPage = 0) { CommunityTab.STUDENT_TABS.size },
            drawerState = rememberDrawerState(DrawerValue.Closed),
            onLoginClick = {},
            onSearchClick = {},
            onChatListClick = {},
            onTabClick = {},
            onDrawerAction = {},
            onLocationFilterSelected = {},
            onDismissLocationDialog = {}
        ) { tab ->
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = tab.label)
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Community Screen Guest - Dark")
@Composable
private fun CommunityScreenGuestDarkPreview() {
    StudentTheme(darkTheme = true) {
        CommunityScreen(
            uiState = CommunityUiState(isLoggedIn = false),
            pagerState = rememberPagerState(initialPage = 0) { CommunityTab.STUDENT_TABS.size },
            drawerState = rememberDrawerState(DrawerValue.Closed),
            onLoginClick = {},
            onSearchClick = {},
            onChatListClick = {},
            onTabClick = {},
            onDrawerAction = {},
            onLocationFilterSelected = {},
            onDismissLocationDialog = {}
        ) {}
    }
}
