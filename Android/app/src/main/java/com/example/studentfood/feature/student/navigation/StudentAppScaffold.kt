package com.example.studentfood.feature.student.navigation

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.studentfood.R
import com.example.studentfood.feature.community.navigation.CommunityNavRoute
import com.example.studentfood.feature.home.header.location.LocationViewModel
import com.example.studentfood.feature.home.navigation.HomeNavRoute
import com.example.studentfood.feature.place.PlaceViewModel
import com.example.studentfood.feature.place.place_detail.review.ReviewCommentEvent
import com.example.studentfood.feature.home.weather.WeatherViewModel
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentTheme

private const val BACK_PRESS_INTERVAL_MS = 2000L

/**
 * Shell Compose chính của vai trò Sinh viên:
 * - Chứa 1 [StudentNavGraph] (`NavHost`) duy nhất với 5 nested graph.
 * - Tự động thích ứng Bottom Navigation (điện thoại < 600.dp) hoặc NavigationRail (tablet >= 600.dp).
 * - Hiển thị badge số thông báo chưa đọc trên tab Trang chủ, nút FAB Trợ lý AI trên Home Feed,
 *   thanh trạng thái ngoại tuyến và cơ chế nhấn Back 2 lần để thoát tại màn hình gốc.
 */
@Composable
fun StudentAppScaffold(
    activity: FragmentActivity,
    locationViewModel: LocationViewModel,
    placeViewModel: PlaceViewModel,
    weatherViewModel: WeatherViewModel,
    deps: StudentNavDeps,
    unreadNotificationCount: Int,
    isOffline: Boolean,
    pendingDeepLink: StudentDeepLink?,
    onDeepLinkConsumed: () -> Unit,
    latestReviewCommentEvent: ReviewCommentEvent?,
    onReviewCommentEventConsumed: () -> Unit,
    onOpenAiAssistant: () -> Unit,
    onOpenPostComment: (com.example.studentfood.domain.model.community.Post) -> Unit,
    onOpenReviewComment: (com.example.studentfood.domain.model.place.Review) -> Unit,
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

    var communityShowBottomNav by remember { mutableStateOf(true) }
    var lastBackPressedAt by remember { mutableLongStateOf(0L) }

    val isTopLevelRoute = StudentNavRoute.isTopLevelRoute(currentRoute)
    val isCommunityMain = StudentNavRoute.isCommunityMainRoute(currentRoute)
    val showNavChrome = isTopLevelRoute && (!isCommunityMain || communityShowBottomNav)
    val showAiFab = currentRoute == HomeNavRoute.Feed.route

    // Reset cờ hiển thị BottomNav của Community mỗi khi rời màn hình CommunityMain
    LaunchedEffect(isCommunityMain) {
        if (!isCommunityMain) {
            communityShowBottomNav = true
        }
    }

    // Xử lý deep-link từ thông báo đẩy FCM trên cùng 1 NavController duy nhất
    LaunchedEffect(pendingDeepLink?.eventId) {
        val link = pendingDeepLink ?: return@LaunchedEffect
        when (link) {
            is StudentDeepLink.Chat -> {
                navController.navigate(
                    CommunityNavRoute.ChatDetail.createRoute(link.userId, link.userName)
                )
            }
            is StudentDeepLink.Squad -> {
                navController.navigate(CommunityNavRoute.SquadDetail.createRoute(link.squadId))
            }
            is StudentDeepLink.PublicUserProfile -> {
                navController.navigate(StudentNavRoute.PublicUserProfile.createRoute(link.userId))
            }
            is StudentDeepLink.PlaceDetail -> {
                navController.navigate(StudentNavRoute.PlaceDetail.createRoute(link.placeId))
            }
        }
        onDeepLinkConsumed()
    }

    // Nhấn Back 2 lần để thoát khi đã ở màn hình gốc Home Feed
    val isAtRootHome = currentRoute == HomeNavRoute.Feed.route
    BackHandler(enabled = isAtRootHome) {
        val now = System.currentTimeMillis()
        if (now - lastBackPressedAt < BACK_PRESS_INTERVAL_MS) {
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

    val onSelectTab: (StudentTab) -> Unit = remember(navController) {
        { tab ->
            val currentDest = navController.currentDestination
            when {
                currentDest?.route == tab.startRoute -> Unit
                currentDest.isInGraph(tab.graphRoute) -> {
                    navController.popBackStack(tab.startRoute, inclusive = false)
                }
                else -> navController.navigateToStudentTab(tab)
            }
        }
    }

    StudentAmbientBackground {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 600.dp

            Row(modifier = Modifier.fillMaxSize()) {
                // NavigationRail cho màn hình rộng (>= 600.dp / Tablet)
                if (useNavigationRail) {
                    AnimatedVisibility(
                        visible = showNavChrome,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        StudentNavigationRail(
                            currentDestination = currentDestination,
                            unreadNotificationCount = unreadNotificationCount,
                            onSelectTab = onSelectTab
                        )
                    }
                }

                // Khu vực chính chứa 1 NavHost duy nhất + FAB + BottomNav + Offline Banner
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    StudentNavGraph(
                        navController = navController,
                        activity = activity,
                        locationViewModel = locationViewModel,
                        placeViewModel = placeViewModel,
                        weatherViewModel = weatherViewModel,
                        deps = deps,
                        callbacks = navCallbacks,
                        latestReviewCommentEvent = latestReviewCommentEvent,
                        onReviewCommentEventConsumed = onReviewCommentEventConsumed,
                        modifier = Modifier.fillMaxSize()
                    )

                    // FAB Trợ lý AI — chỉ hiển thị trên Home Feed
                    androidx.compose.animation.AnimatedVisibility(
                        visible = showAiFab,
                        enter = scaleIn() + fadeIn(),
                        exit = scaleOut() + fadeOut(),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .navigationBarsPadding()
                            .padding(
                                end = StudentTheme.dimens.spacingL,
                                bottom = if (useNavigationRail) 24.dp else 70.dp
                            )
                    ) {
                        FloatingActionButton(
                            onClick = onOpenAiAssistant,
                            shape = CircleShape,
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            elevation = FloatingActionButtonDefaults.elevation(
                                defaultElevation = StudentTheme.dimens.elevationL
                            ),
                            modifier = Modifier.size(56.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_gemini),
                                contentDescription = "Trợ lý AI",
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }

                    // Bottom Navigation cho điện thoại (< 600.dp)
                    if (!useNavigationRail) {
                        androidx.compose.animation.AnimatedVisibility(
                            visible = showNavChrome,
                            enter = slideInVertically { it } + fadeIn(),
                            exit = slideOutVertically { it } + fadeOut(),
                            modifier = Modifier.align(Alignment.BottomCenter)
                        ) {
                            StudentBottomNavigationBar(
                                currentDestination = currentDestination,
                                unreadNotificationCount = unreadNotificationCount,
                                onSelectTab = onSelectTab
                            )
                        }
                    }

                    // Thanh báo trạng thái ngoại tuyến (Offline Indicator)
                    androidx.compose.animation.AnimatedVisibility(
                        visible = isOffline,
                        enter = slideInVertically { -it } + fadeIn(),
                        exit = slideOutVertically { -it } + fadeOut(),
                        modifier = Modifier.align(Alignment.TopCenter)
                    ) {
                        OfflineIndicatorBanner()
                    }
                }
            }
        }
    }
}

@Composable
private fun StudentBottomNavigationBar(
    currentDestination: NavDestination?,
    unreadNotificationCount: Int,
    onSelectTab: (StudentTab) -> Unit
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
                    .height(56.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StudentTab.entries.forEach { tab ->
                    val selected = currentDestination.isInGraph(tab.graphRoute)
                    val contentColor = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { onSelectTab(tab) }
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
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                                    } else {
                                        Color.Transparent
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            TabIconWithBadge(
                                tab = tab,
                                unreadCount = if (tab == StudentTab.Home) unreadNotificationCount else 0,
                                tint = contentColor,
                                iconSize = 20.dp
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(tab.labelRes),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.5.sp,
                                lineHeight = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = contentColor,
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
private fun StudentNavigationRail(
    currentDestination: NavDestination?,
    unreadNotificationCount: Int,
    onSelectTab: (StudentTab) -> Unit
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxHeight()
            .statusBarsPadding()
    ) {
        StudentTab.entries.forEach { tab ->
            val selected = currentDestination.isInGraph(tab.graphRoute)
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    TabIconWithBadge(
                        tab = tab,
                        unreadCount = if (tab == StudentTab.Home) unreadNotificationCount else 0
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
private fun TabIconWithBadge(
    tab: StudentTab,
    unreadCount: Int,
    tint: Color = androidx.compose.material3.LocalContentColor.current,
    iconSize: androidx.compose.ui.unit.Dp = StudentTheme.dimens.iconL
) {
    val icon: @Composable () -> Unit = {
        Icon(
            painter = painterResource(tab.iconRes),
            contentDescription = stringResource(tab.labelRes),
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }

    if (unreadCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ) {
                    Text(
                        text = if (unreadCount > 99) "99+" else unreadCount.toString(),
                        style = MaterialTheme.typography.labelSmall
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

@Composable
private fun OfflineIndicatorBanner() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.secondary)
            .statusBarsPadding()
            .padding(
                horizontal = StudentTheme.dimens.spacingL,
                vertical = StudentTheme.dimens.spacingS
            ),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_cloud_off),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSecondary,
            modifier = Modifier.size(StudentTheme.dimens.iconS)
        )
        Spacer(modifier = Modifier.width(StudentTheme.dimens.spacingS))
        Text(
            text = "Đang xem dữ liệu đã lưu ngoại tuyến",
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSecondary
        )
    }
}

private fun NavDestination?.isInGraph(graphRoute: String): Boolean {
    return this?.hierarchy?.any { it.route == graphRoute } == true
}
