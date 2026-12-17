package com.example.studentfood.feature.admin.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Comment
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Article
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SettingsApplications
import androidx.compose.material.icons.rounded.Store
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studentfood.domain.model.user.AdminClaimsStats
import com.example.studentfood.domain.model.user.AdminRecentActivity
import com.example.studentfood.feature.admin.approval.ApprovalTab
import com.example.studentfood.feature.admin.common.AdminCard
import com.example.studentfood.feature.admin.common.AdminEmptyState
import com.example.studentfood.feature.admin.common.AdminErrorBanner
import com.example.studentfood.feature.admin.common.AdminFormatters
import com.example.studentfood.core.ui.theme.StudentTheme
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    uiState: AdminDashboardUiState,
    unreadNotificationCount: Int,
    onRefresh: () -> Unit,
    onSelectPeriod: (ChartPeriod) -> Unit,
    onOpenApproval: (ApprovalTab) -> Unit,
    onOpenUsers: () -> Unit,
    onOpenBanners: () -> Unit,
    onOpenCategories: () -> Unit,
    onOpenUniversities: () -> Unit = {},
    onOpenTags: () -> Unit = {},
    onOpenPlaces: () -> Unit = {},
    onOpenReviews: () -> Unit = {},
    onOpenSystem: () -> Unit = {},
    onOpenNotifications: () -> Unit,
    modifier: Modifier = Modifier
) {
    PullToRefreshBox(
        isRefreshing = uiState.isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. HEADER GREETING
            item(key = "header") {
                DashboardHeaderSection(
                    adminName = uiState.adminName,
                    staffId = uiState.adminStaffId,
                    adminLevel = uiState.adminLevel,
                    unreadNotificationCount = unreadNotificationCount,
                    onOpenNotifications = onOpenNotifications
                )
            }

            // ERROR BANNER
            if (!uiState.errorMessage.isNullOrBlank()) {
                item(key = "error") {
                    AdminErrorBanner(
                        message = uiState.errorMessage,
                        onRetry = onRefresh
                    )
                }
            }

            // 2. PENDING APPROVAL QUICK ACTION BANNER
            item(key = "pending_banner") {
                PendingApprovalBanner(
                    pendingStats = uiState.pendingStats,
                    onOpenApproval = onOpenApproval
                )
            }

            item(key = "management_hub") {
                AdminManagementHubGrid(
                    onOpenBanners = onOpenBanners,
                    onOpenCategories = onOpenCategories,
                    onOpenUniversities = onOpenUniversities,
                    onOpenTags = onOpenTags,
                    onOpenPlaces = onOpenPlaces,
                    onOpenReviews = onOpenReviews,
                    onOpenPromotionsApproval = { onOpenApproval(ApprovalTab.PROMOTIONS) },
                    onOpenSystem = onOpenSystem
                )
            }

            // 3. OVERVIEW METRICS (USERS, OWNERS, PLACES)
            item(key = "overview") {
                OverviewMetricsSection(
                    totalUsers = uiState.overviewStats.totalUsers,
                    usersGrowth = uiState.overviewStats.usersGrowth.orEmpty().ifBlank { "+0.0%" },
                    totalOwners = uiState.overviewStats.totalOwners,
                    ownersGrowth = uiState.overviewStats.ownersGrowth.orEmpty().ifBlank { "+0.0%" },
                    totalPlaces = uiState.overviewStats.totalPlaces,
                    placesGrowth = uiState.overviewStats.placesGrowth.orEmpty().ifBlank { "+0.0%" },
                    onUsersClick = onOpenUsers
                )
            }

            // 4. INTERACTIVE ACTIVITY CHART
            item(key = "chart") {
                ActivityTrendChartCard(
                    chartData = uiState.chartData,
                    selectedPeriod = uiState.selectedPeriod,
                    onSelectPeriod = onSelectPeriod
                )
            }

            // 5. CONTENT & ACTIVITY STATS (2x2 GRID)
            item(key = "content_stats") {
                ContentStatsGridSection(
                    totalReviews = uiState.contentStats.totalReviews,
                    totalPosts = uiState.contentStats.totalPosts,
                    totalComments = uiState.contentStats.totalComments,
                    activeUsers = uiState.contentStats.activeUsers,
                    onActiveUsersClick = onOpenUsers
                )
            }

            // 6. RECENT ACTIVITIES
            item(key = "recent_activities") {
                RecentActivitiesCard(
                    activities = uiState.recentActivities,
                    onActivityClick = { activity ->
                        onOpenApproval(resolveApprovalTabForActivity(activity.type))
                    },
                    onViewAllClick = { onOpenApproval(ApprovalTab.CLAIMS) }
                )
            }
        }
    }
}

@Composable
private fun AdminManagementHubGrid(
    onOpenBanners: () -> Unit,
    onOpenCategories: () -> Unit,
    onOpenUniversities: () -> Unit,
    onOpenTags: () -> Unit,
    onOpenPlaces: () -> Unit,
    onOpenReviews: () -> Unit,
    onOpenPromotionsApproval: () -> Unit,
    onOpenSystem: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Trung tâm quản trị",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ManagementHubCard(
                title = "Quán ăn & Menu",
                subtitle = "Sửa quán, món & nổi bật",
                icon = Icons.Rounded.Storefront,
                accentColor = MaterialTheme.colorScheme.primary,
                onClick = onOpenPlaces,
                modifier = Modifier.weight(1f)
            )
            ManagementHubCard(
                title = "Duyệt ưu đãi",
                subtitle = "Duyệt deal chủ quán tạo",
                icon = Icons.Rounded.LocalOffer,
                accentColor = StudentTheme.colors.warning,
                onClick = onOpenPromotionsApproval,
                modifier = Modifier.weight(1f)
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ManagementHubCard(
                title = "Kiểm duyệt ĐG",
                subtitle = "Ẩn, khôi phục đánh giá",
                icon = Icons.Rounded.RateReview,
                accentColor = MaterialTheme.colorScheme.tertiary,
                onClick = onOpenReviews,
                modifier = Modifier.weight(1f)
            )
            ManagementHubCard(
                title = "Hệ thống",
                subtitle = "TB, quyền, BXH & phiên",
                icon = Icons.Rounded.SettingsApplications,
                accentColor = MaterialTheme.colorScheme.secondary,
                onClick = onOpenSystem,
                modifier = Modifier.weight(1f)
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ManagementHubCard(
                title = "Banner",
                subtitle = "Quản lý banner trang chủ",
                icon = Icons.Rounded.Campaign,
                accentColor = MaterialTheme.colorScheme.primary,
                onClick = onOpenBanners,
                modifier = Modifier.weight(1f)
            )
            ManagementHubCard(
                title = "Danh mục món",
                subtitle = "Phân loại món ăn SFood",
                icon = Icons.Rounded.Category,
                accentColor = MaterialTheme.colorScheme.tertiary,
                onClick = onOpenCategories,
                modifier = Modifier.weight(1f)
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ManagementHubCard(
                title = "Trường ĐH",
                subtitle = "Thêm, sửa trường đại học",
                icon = Icons.Rounded.School,
                accentColor = MaterialTheme.colorScheme.secondary,
                onClick = onOpenUniversities,
                modifier = Modifier.weight(1f)
            )
            ManagementHubCard(
                title = "Nhãn (Tags)",
                subtitle = "Tiện ích & không gian",
                icon = Icons.Rounded.Label,
                accentColor = StudentTheme.colors.warning,
                onClick = onOpenTags,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ManagementHubCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AdminCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = accentColor.copy(alpha = 0.14f),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun DashboardHeaderSection(
    adminName: String,
    staffId: String?,
    adminLevel: Int,
    unreadNotificationCount: Int,
    onOpenNotifications: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(46.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.AdminPanelSettings,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Xin chào, $adminName",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = if (!staffId.isNullOrBlank()) "$staffId • Lv.$adminLevel" else "Admin • Lv.$adminLevel",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
                Text(
                    text = "Bảng điều khiển hệ thống",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        IconButton(onClick = onOpenNotifications) {
            if (unreadNotificationCount > 0) {
                BadgedBox(
                    badge = {
                        Badge(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        ) {
                            Text(
                                text = if (unreadNotificationCount > 99) "99+" else unreadNotificationCount.toString(),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp)
                            )
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Notifications,
                        contentDescription = "Thông báo",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            } else {
                Icon(
                    imageVector = Icons.Rounded.Notifications,
                    contentDescription = "Thông báo",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun PendingApprovalBanner(
    pendingStats: AdminClaimsStats,
    onOpenApproval: (ApprovalTab) -> Unit
) {
    val colors = StudentTheme.colors
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable { onOpenApproval(firstNonEmptyTab(pendingStats)) },
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        shadowElevation = 0.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            colors.brandAccentDark,
                            colors.brandAccent,
                            colors.brandAccentLight
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.2f),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.PendingActions,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Hàng đợi kiểm duyệt",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = if (pendingStats.totalPending > 0) {
                                "${pendingStats.totalPending} yêu cầu đang chờ bạn xử lý"
                            } else {
                                "Tuyệt vời! Hiện không có yêu cầu tồn đọng"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.22f)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Mở trung tâm duyệt",
                            tint = Color.White,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(18.dp)
                        )
                    }
                }

                // 5 mini counters
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PendingMiniPill(
                        label = "Đề xuất",
                        count = pendingStats.pendingSuggestions,
                        onClick = { onOpenApproval(ApprovalTab.SUGGESTIONS) },
                        modifier = Modifier.weight(1f)
                    )
                    PendingMiniPill(
                        label = "Sửa TT",
                        count = pendingStats.pendingEdits,
                        onClick = { onOpenApproval(ApprovalTab.EDITS) },
                        modifier = Modifier.weight(1f)
                    )
                    PendingMiniPill(
                        label = "Báo cáo",
                        count = pendingStats.pendingReports,
                        onClick = { onOpenApproval(ApprovalTab.REPORTS) },
                        modifier = Modifier.weight(1f)
                    )
                    PendingMiniPill(
                        label = "Chủ quán",
                        count = pendingStats.pendingClaims,
                        onClick = { onOpenApproval(ApprovalTab.CLAIMS) },
                        modifier = Modifier.weight(1f)
                    )
                    PendingMiniPill(
                        label = "Ảnh mới",
                        count = pendingStats.pendingContributions,
                        onClick = { onOpenApproval(ApprovalTab.CONTRIBUTIONS) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun PendingMiniPill(
    label: String,
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.16f)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = Color.White
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = Color.White.copy(alpha = 0.9f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun OverviewMetricsSection(
    totalUsers: Int,
    usersGrowth: String,
    totalOwners: Int,
    ownersGrowth: String,
    totalPlaces: Int,
    placesGrowth: String,
    onUsersClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Tổng quan hệ thống",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OverviewKpiCard(
                title = "Người dùng",
                value = AdminFormatters.formatCompactNumber(totalUsers.toLong()),
                growth = usersGrowth,
                icon = Icons.Rounded.Group,
                accentColor = MaterialTheme.colorScheme.primary,
                onClick = onUsersClick,
                modifier = Modifier.weight(1f)
            )
            OverviewKpiCard(
                title = "Chủ quán",
                value = AdminFormatters.formatCompactNumber(totalOwners.toLong()),
                growth = ownersGrowth,
                icon = Icons.Rounded.VerifiedUser,
                accentColor = StudentTheme.colors.warning,
                onClick = onUsersClick,
                modifier = Modifier.weight(1f)
            )
            OverviewKpiCard(
                title = "Quán ăn",
                value = AdminFormatters.formatCompactNumber(totalPlaces.toLong()),
                growth = placesGrowth,
                icon = Icons.Rounded.Storefront,
                accentColor = MaterialTheme.colorScheme.tertiary,
                onClick = null,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun OverviewKpiCard(
    title: String,
    value: String,
    growth: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    AdminCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = PaddingValues(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = accentColor.copy(alpha = 0.14f),
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = StudentTheme.colors.statusOpenContainer
                ) {
                    Text(
                        text = growth,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = StudentTheme.colors.statusOpen,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ActivityTrendChartCard(
    chartData: List<Float>,
    selectedPeriod: ChartPeriod,
    onSelectPeriod: (ChartPeriod) -> Unit
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    val surfaceColor = MaterialTheme.colorScheme.surface
    var selectedIndex by remember(chartData) {
        mutableIntStateOf((chartData.size - 1).coerceAtLeast(0))
    }

    AdminCard(contentPadding = PaddingValues(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.TrendingUp,
                        contentDescription = null,
                        tint = primaryColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Lượt tương tác",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    ChartPeriod.entries.forEach { period ->
                        val active = period == selectedPeriod
                        Surface(
                            shape = CircleShape,
                            color = if (active) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                            border = if (active) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { onSelectPeriod(period) }
                        ) {
                            Text(
                                text = period.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (active) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            if (chartData.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Chưa có dữ liệu biểu đồ",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                val safeIndex = selectedIndex.coerceIn(0, chartData.lastIndex)
                val selectedValue = chartData[safeIndex]
                val totalValue = chartData.sum()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = "${selectedValue.roundToInt()} lượt",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = primaryColor
                        )
                        Text(
                            text = "Ngày ${safeIndex + 1} • Tổng ${totalValue.roundToInt()} lượt",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "Chạm vào điểm để xem chi tiết",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(165.dp)
                        .pointerInput(chartData) {
                            detectTapGestures { offset ->
                                if (chartData.size > 1) {
                                    val stepX = size.width.toFloat() / (chartData.size - 1)
                                    val idx = (offset.x / stepX).roundToInt().coerceIn(0, chartData.lastIndex)
                                    selectedIndex = idx
                                }
                            }
                        }
                ) {
                    val topPad = 14.dp.toPx()
                    val bottomPad = 14.dp.toPx()
                    val horizontalPad = 10.dp.toPx()
                    val chartHeight = (size.height - topPad - bottomPad).coerceAtLeast(1f)
                    val chartWidth = (size.width - horizontalPad * 2).coerceAtLeast(1f)

                    val maxVal = (chartData.maxOrNull() ?: 1f).coerceAtLeast(1f) * 1.12f
                    val minVal = 0f

                    // Horizontal dashed grid lines (4 levels)
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                    for (i in 0..3) {
                        val y = topPad + chartHeight * (i / 3f)
                        drawLine(
                            color = gridColor,
                            start = Offset(horizontalPad, y),
                            end = Offset(size.width - horizontalPad, y),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = dashEffect
                        )
                    }

                    val points = chartData.mapIndexed { idx, value ->
                        val x = if (chartData.size == 1) {
                            size.width / 2f
                        } else {
                            horizontalPad + (chartWidth * idx / (chartData.size - 1))
                        }
                        val normalized = ((value - minVal) / (maxVal - minVal)).coerceIn(0f, 1f)
                        val y = topPad + chartHeight * (1f - normalized)
                        Offset(x, y)
                    }

                    // Smooth cubic Bezier path
                    val strokePath = Path().apply {
                        moveTo(points.first().x, points.first().y)
                        for (i in 0 until points.lastIndex) {
                            val p0 = points[i]
                            val p1 = points[i + 1]
                            val ctrlX = (p0.x + p1.x) / 2f
                            cubicTo(ctrlX, p0.y, ctrlX, p1.y, p1.x, p1.y)
                        }
                    }

                    val fillPath = Path().apply {
                        addPath(strokePath)
                        lineTo(points.last().x, topPad + chartHeight)
                        lineTo(points.first().x, topPad + chartHeight)
                        close()
                    }

                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                primaryColor.copy(alpha = 0.28f),
                                primaryColor.copy(alpha = 0.02f)
                            ),
                            startY = topPad,
                            endY = topPad + chartHeight
                        )
                    )

                    drawPath(
                        path = strokePath,
                        color = primaryColor,
                        style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // Vertical guide line for selected point
                    val activePoint = points[safeIndex]
                    drawLine(
                        color = primaryColor.copy(alpha = 0.35f),
                        start = Offset(activePoint.x, topPad),
                        end = Offset(activePoint.x, topPad + chartHeight),
                        strokeWidth = 1.2.dp.toPx(),
                        pathEffect = dashEffect
                    )

                    // Draw points
                    points.forEachIndexed { idx, pt ->
                        val isSelected = idx == safeIndex
                        if (isSelected) {
                            drawCircle(
                                color = primaryColor.copy(alpha = 0.22f),
                                radius = 9.dp.toPx(),
                                center = pt
                            )
                        }
                        drawCircle(
                            color = primaryColor,
                            radius = if (isSelected) 5.dp.toPx() else 3.5.dp.toPx(),
                            center = pt
                        )
                        drawCircle(
                            color = surfaceColor,
                            radius = if (isSelected) 2.5.dp.toPx() else 1.8.dp.toPx(),
                            center = pt
                        )
                    }
                }

                // X-axis day labels
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    chartData.indices.forEach { idx ->
                        val active = idx == safeIndex
                        Text(
                            text = "N${idx + 1}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                            ),
                            color = if (active) primaryColor else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ContentStatsGridSection(
    totalReviews: Int,
    totalPosts: Int,
    totalComments: Int,
    activeUsers: Int,
    onActiveUsersClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Nội dung & tương tác",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ContentStatTile(
                label = "Đánh giá",
                value = AdminFormatters.formatCompactNumber(totalReviews.toLong()),
                icon = Icons.Rounded.RateReview,
                iconTint = StudentTheme.colors.starGold,
                modifier = Modifier.weight(1f)
            )
            ContentStatTile(
                label = "Bài viết",
                value = AdminFormatters.formatCompactNumber(totalPosts.toLong()),
                icon = Icons.Rounded.Article,
                iconTint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ContentStatTile(
                label = "Bình luận",
                value = AdminFormatters.formatCompactNumber(totalComments.toLong()),
                icon = Icons.AutoMirrored.Rounded.Comment,
                iconTint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.weight(1f)
            )
            ContentStatTile(
                label = "Đang hoạt động",
                value = AdminFormatters.formatCompactNumber(activeUsers.toLong()),
                icon = Icons.Rounded.Group,
                iconTint = StudentTheme.colors.statusOpen,
                trailingHint = "Xem →",
                onClick = onActiveUsersClick,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ContentStatTile(
    label: String,
    value: String,
    icon: ImageVector,
    iconTint: Color,
    modifier: Modifier = Modifier,
    trailingHint: String? = null,
    onClick: (() -> Unit)? = null
) {
    AdminCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = iconTint.copy(alpha = 0.14f),
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!trailingHint.isNullOrBlank()) {
                        Text(
                            text = trailingHint,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentActivitiesCard(
    activities: List<AdminRecentActivity>,
    onActivityClick: (AdminRecentActivity) -> Unit,
    onViewAllClick: () -> Unit
) {
    AdminCard(contentPadding = PaddingValues(14.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Hoạt động quản trị gần đây",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    onClick = onViewAllClick,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "Xem tất cả",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                }
            }

            if (activities.isEmpty()) {
                AdminEmptyState(
                    title = "Chưa có hoạt động gần đây",
                    subtitle = "Các yêu cầu làm chủ quán, báo cáo vi phạm hoặc đề xuất mới sẽ xuất hiện tại đây.",
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                activities.forEachIndexed { index, activity ->
                    RecentActivityRow(
                        activity = activity,
                        onClick = { onActivityClick(activity) }
                    )
                    if (index < activities.lastIndex) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentActivityRow(
    activity: AdminRecentActivity,
    onClick: () -> Unit
) {
    val typeUpper = activity.type?.uppercase(Locale.ROOT).orEmpty()
    val (icon, tint) = when {
        typeUpper.startsWith("REPORT") -> Icons.Rounded.Flag to StudentTheme.colors.error
        typeUpper.startsWith("EDIT") -> Icons.Rounded.EditNote to StudentTheme.colors.warning
        typeUpper.startsWith("SUGGESTION") -> Icons.Rounded.Campaign to MaterialTheme.colorScheme.primary
        typeUpper.startsWith("CONTRIBUTION") -> Icons.Rounded.PhotoLibrary to MaterialTheme.colorScheme.tertiary
        else -> Icons.Rounded.Store to MaterialTheme.colorScheme.primary
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            shape = CircleShape,
            color = tint.copy(alpha = 0.12f),
            modifier = Modifier.size(36.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = activity.title.orEmpty().ifBlank { "Hoạt động hệ thống" },
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!activity.description.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = activity.description.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = AdminFormatters.formatRelativeTime(activity.timestamp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
            )
        }
    }
}

private fun firstNonEmptyTab(stats: AdminClaimsStats): ApprovalTab {
    return when {
        stats.pendingClaims > 0 -> ApprovalTab.CLAIMS
        stats.pendingReports > 0 -> ApprovalTab.REPORTS
        stats.pendingSuggestions > 0 -> ApprovalTab.SUGGESTIONS
        stats.pendingEdits > 0 -> ApprovalTab.EDITS
        stats.pendingContributions > 0 -> ApprovalTab.CONTRIBUTIONS
        else -> ApprovalTab.SUGGESTIONS
    }
}

private fun resolveApprovalTabForActivity(rawType: String?): ApprovalTab {
    val upper = rawType?.trim()?.uppercase(Locale.ROOT).orEmpty()
    return when {
        upper.startsWith("REPORT") -> ApprovalTab.REPORTS
        upper.startsWith("EDIT") -> ApprovalTab.EDITS
        upper.startsWith("SUGGESTION") -> ApprovalTab.SUGGESTIONS
        upper.startsWith("CONTRIBUTION") -> ApprovalTab.CONTRIBUTIONS
        else -> ApprovalTab.CLAIMS
    }
}

@Preview(showBackground = true, name = "Admin dashboard · Light")
@Composable
private fun AdminDashboardManagementActionsPreview() {
    StudentTheme(darkTheme = false) {
        AdminDashboardScreen(
            uiState = AdminDashboardUiState(isLoading = false),
            unreadNotificationCount = 0,
            onRefresh = {}, onSelectPeriod = {}, onOpenApproval = {}, onOpenUsers = {},
            onOpenBanners = {}, onOpenCategories = {}, onOpenNotifications = {}
        )
    }
}
