package com.example.studentfood.feature.admin.navigation

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.studentfood.domain.model.community.Post
import com.example.studentfood.domain.model.place.Review
import com.example.studentfood.feature.admin.approval.ApprovalTab
import com.example.studentfood.feature.home.header.location.LocationViewModel
import com.example.studentfood.feature.place.place_detail.review.ReviewCommentEvent
import com.example.studentfood.feature.student.navigation.StudentNavCallbacks
import com.example.studentfood.feature.student.navigation.StudentNavDeps
import com.example.studentfood.feature.student.navigation.StudentNavRoute
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentTheme

private const val ADMIN_BACK_PRESS_INTERVAL_MS = 2000L

/**
 * Shell Jetpack Compose chính cho vai trò Quản trị viên (Admin):
 * - 1 [AdminNavGraph] (`NavHost`) duy nhất chứa 5 nested graph (`Dashboard`, `Approval`, `Users`, `Community`, `Profile`).
 * - BottomNavigationBar (điện thoại) hoặc NavigationRail (tablet >= 600.dp) kèm badge số yêu cầu chờ duyệt.
 */
@Composable
fun AdminAppScaffold(
    activity: FragmentActivity,
    locationViewModel: LocationViewModel,
    deps: StudentNavDeps,
    unreadNotificationCount: Int,
    latestReviewCommentEvent: ReviewCommentEvent?,
    onReviewCommentEventConsumed: () -> Unit,
    onOpenPostComment: (Post) -> Unit,
    onOpenReviewComment: (Review) -> Unit,
    onOpenVideoPlayer: (String) -> Unit,
    onNavigateToLogin: () -> Unit = {},
    onNavigateToSelectUniversity: () -> Unit = {},
    onFinishActivity: () -> Unit
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val currentRoute = currentDestination?.route

    var pendingApprovalCount by remember { mutableIntStateOf(0) }
    var pendingCommunityReportCount by remember { mutableIntStateOf(0) }
    var targetApprovalTab by remember { mutableStateOf(ApprovalTab.SUGGESTIONS) }
    var communityShowBottomNav by remember { mutableStateOf(true) }
    var lastBackPressedAt by remember { mutableLongStateOf(0L) }

    val isTopLevel = AdminNavRoute.isTopLevelRoute(currentRoute)
    val isCommunityMain = StudentNavRoute.isCommunityMainRoute(currentRoute)
    val showNavChrome = isTopLevel && (!isCommunityMain || communityShowBottomNav)

    LaunchedEffect(isCommunityMain) {
        if (!isCommunityMain) {
            communityShowBottomNav = true
        }
    }

    val isAtRootDashboard = currentRoute == AdminNavRoute.Dashboard.route
    BackHandler(enabled = isAtRootDashboard) {
        val now = System.currentTimeMillis()
        if (now - lastBackPressedAt < ADMIN_BACK_PRESS_INTERVAL_MS) {
            onFinishActivity()
        } else {
            lastBackPressedAt = now
            Toast.makeText(context, "Ấn trở lại 2 lần để thoát", Toast.LENGTH_SHORT).show()
        }
    }

    val navCallbacks = remember(
        onOpenPostComment,
        onOpenReviewComment,
        onOpenVideoPlayer,
        onNavigateToLogin,
        onNavigateToSelectUniversity,
        onFinishActivity
    ) {
        StudentNavCallbacks(
            onOpenPostComment = onOpenPostComment,
            onOpenReviewComment = onOpenReviewComment,
            onOpenVideoPlayer = onOpenVideoPlayer,
            onCommunityShowBottomNavChanged = { visible -> communityShowBottomNav = visible },
            onNavigateToLogin = onNavigateToLogin,
            onNavigateToSelectUniversity = onNavigateToSelectUniversity,
            onFinishActivity = onFinishActivity
        )
    }

    val onSelectTab: (AdminTab) -> Unit = remember(navController) {
        { tab ->
            val currentDest = navController.currentDestination
            when {
                currentDest?.route == tab.startRoute -> Unit
                currentDest.isInAdminGraph(tab.graphRoute) -> {
                    navController.popBackStack(tab.startRoute, inclusive = false)
                }
                else -> navController.navigateToAdminTab(tab)
            }
        }
    }

    StudentAmbientBackground {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 600.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (useNavigationRail) {
                    AnimatedVisibility(
                        visible = showNavChrome,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        AdminNavigationRail(
                            currentDestination = currentDestination,
                            pendingApprovalCount = pendingApprovalCount,
                            pendingCommunityCount = pendingCommunityReportCount,
                            onSelectTab = onSelectTab
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    AdminNavGraph(
                        navController = navController,
                        activity = activity,
                        locationViewModel = locationViewModel,
                        deps = deps,
                        callbacks = navCallbacks,
                        unreadNotificationCount = unreadNotificationCount,
                        targetApprovalTab = targetApprovalTab,
                        onPendingCountChanged = { count -> pendingApprovalCount = count.coerceAtLeast(0) },
                        onCommunityPendingCountChanged = { count -> pendingCommunityReportCount = count.coerceAtLeast(0) },
                        onNavigateToApprovalTab = { approvalTab ->
                            targetApprovalTab = approvalTab
                            onSelectTab(AdminTab.Approval)
                        },
                        onNavigateToUsersTab = { onSelectTab(AdminTab.Users) },
                        latestReviewCommentEvent = latestReviewCommentEvent,
                        onReviewCommentEventConsumed = onReviewCommentEventConsumed,
                        modifier = Modifier.fillMaxSize()
                    )

                    if (!useNavigationRail) {
                        androidx.compose.animation.AnimatedVisibility(
                            visible = showNavChrome,
                            enter = slideInVertically { it } + fadeIn(),
                            exit = slideOutVertically { it } + fadeOut(),
                            modifier = Modifier.align(Alignment.BottomCenter)
                        ) {
                            AdminBottomNavigationBar(
                                currentDestination = currentDestination,
                                pendingApprovalCount = pendingApprovalCount,
                                pendingCommunityCount = pendingCommunityReportCount,
                                onSelectTab = onSelectTab
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminBottomNavigationBar(
    currentDestination: NavDestination?,
    pendingApprovalCount: Int,
    pendingCommunityCount: Int,
    onSelectTab: (AdminTab) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            HorizontalDivider(
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AdminTab.entries.forEach { tab ->
                    AdminBottomTabItem(
                        tab = tab,
                        selected = currentDestination.isInAdminGraph(tab.graphRoute),
                        badgeCount = when (tab) {
                            AdminTab.Approval -> pendingApprovalCount
                            AdminTab.Community -> pendingCommunityCount
                            else -> 0
                        },
                        onClick = { onSelectTab(tab) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminBottomTabItem(
    tab: AdminTab,
    selected: Boolean,
    badgeCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Column(
        modifier = modifier
            .fillMaxHeight()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .width(44.dp)
                .height(26.dp)
                .clip(CircleShape)
                .background(
                    if (selected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                    } else {
                        Color.Transparent
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            AdminTabIcon(
                tab = tab,
                badgeCount = badgeCount,
                tint = contentColor,
                iconSize = 20.dp
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = stringResource(tab.labelRes),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                lineHeight = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun AdminNavigationRail(
    currentDestination: NavDestination?,
    pendingApprovalCount: Int,
    pendingCommunityCount: Int,
    onSelectTab: (AdminTab) -> Unit
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxHeight()
            .statusBarsPadding()
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        AdminTab.entries.forEach { tab ->
            val selected = currentDestination.isInAdminGraph(tab.graphRoute)
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    AdminTabIcon(
                        tab = tab,
                        badgeCount = when (tab) {
                            AdminTab.Approval -> pendingApprovalCount
                            AdminTab.Community -> pendingCommunityCount
                            else -> 0
                        }
                    )
                },
                label = {
                    Text(
                        text = stringResource(tab.labelRes),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Composable
private fun AdminTabIcon(
    tab: AdminTab,
    badgeCount: Int,
    tint: Color = LocalContentColor.current,
    iconSize: Dp = StudentTheme.dimens.iconL
) {
    val icon: @Composable () -> Unit = {
        Icon(
            painter = painterResource(tab.iconRes),
            contentDescription = stringResource(tab.labelRes),
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }

    if (badgeCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ) {
                    Text(
                        text = if (badgeCount > 99) "99+" else badgeCount.toString(),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp)
                    )
                }
            }
        ) {
            icon()
        }
    } else {
        icon()
    }
}

private fun NavDestination?.isInAdminGraph(graphRoute: String): Boolean {
    return this?.hierarchy?.any { it.route == graphRoute } == true
}
