package com.example.studentfood.feature.owner.navigation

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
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
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.asFlow
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.studentfood.R
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentBottomSheet
import com.example.studentfood.core.ui.theme.StudentTheme
import com.example.studentfood.domain.model.community.Post
import com.example.studentfood.domain.model.place.Review
import com.example.studentfood.feature.community.feed.create.CreatePostSheet
import com.example.studentfood.feature.community.feed.create.CreatePostViewModel
import com.example.studentfood.feature.community.video.create.CreateVideoSheet
import com.example.studentfood.feature.community.video.create.CreateVideoViewModel
import com.example.studentfood.feature.home.header.location.LocationViewModel
import com.example.studentfood.feature.home.weather.WeatherViewModel
import com.example.studentfood.feature.owner.manage.ManagePlaceViewModel
import com.example.studentfood.feature.owner.manage.ManagePlaceViewModel.ManagePlaceState
import com.example.studentfood.feature.place.PlaceViewModel
import com.example.studentfood.feature.place.place_detail.HighlightEditSheet
import com.example.studentfood.feature.place.place_detail.highlight.PlaceHighlightViewModel
import com.example.studentfood.feature.place.place_detail.review.ReviewCommentEvent
import com.example.studentfood.feature.student.navigation.StudentNavCallbacks
import com.example.studentfood.feature.student.navigation.StudentNavDeps
import com.example.studentfood.feature.student.navigation.StudentNavRoute

private const val OWNER_BACK_PRESS_INTERVAL_MS = 2000L

/**
 * Shell Compose thuần quản trị cho vai trò Chủ quán (Owner):
 * - 1 [OwnerNavGraph] (`NavHost`) duy nhất với 4 nested graph (`Manage`, `Menu`, `Reviews`, `Profile`).
 * - Thanh điều hướng dưới cùng (điện thoại) hoặc NavigationRail (tablet >= 600.dp) kèm nút Đăng nhanh ở giữa.
 */
@Composable
fun OwnerAppScaffold(
    activity: FragmentActivity,
    locationViewModel: LocationViewModel,
    placeViewModel: PlaceViewModel,
    weatherViewModel: WeatherViewModel,
    deps: StudentNavDeps,
    unreadNotificationCount: Int,
    latestReviewCommentEvent: ReviewCommentEvent?,
    onReviewCommentEventConsumed: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onOpenAiAssistant: () -> Unit,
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
    val hiltFactory = remember(activity) { activity.defaultViewModelProviderFactory }

    // ViewModel dùng chung giữa Tab Quán tôi, Tab Thực đơn và nút Đăng nhanh
    val sharedManageVm: ManagePlaceViewModel = viewModel(
        viewModelStoreOwner = activity,
        factory = hiltFactory
    )
    val manageStateRes by remember(sharedManageVm) { sharedManageVm.uiState.asFlow() }
        .collectAsState(initial = sharedManageVm.uiState.value)
    val ownedPlaceId = remember(manageStateRes) {
        val data = manageStateRes?.data
        if (data?.type == ManagePlaceState.Type.PLACE) data.place?.placeId?.takeIf { it.isNotBlank() } else null
    }

    // Highlight ViewModel cho thao tác Đăng nhanh Tin nổi bật / Video 9:16
    val quickHighlightVm: PlaceHighlightViewModel = viewModel(
        key = "owner_quick_highlight",
        viewModelStoreOwner = activity,
        factory = hiltFactory
    )
    val isSavingHighlight by remember(quickHighlightVm) { quickHighlightVm.getIsSaving().asFlow() }
        .collectAsState(initial = false)
    val highlightSuccess by remember(quickHighlightVm) { quickHighlightVm.getSuccessMessage().asFlow() }
        .collectAsState(initial = null)
    val highlightError by remember(quickHighlightVm) { quickHighlightVm.getErrorMessage().asFlow() }
        .collectAsState(initial = null)

    var showQuickActionSheet by remember { mutableStateOf(false) }
    var showQuickHighlightSheet by remember { mutableStateOf(false) }
    var showQuickPostSheet by remember { mutableStateOf(false) }
    var showQuickVideoSheet by remember { mutableStateOf(false) }
    var pendingAddMenuDish by remember { mutableStateOf(false) }

    var communityShowBottomNav by remember { mutableStateOf(true) }
    var lastBackPressedAt by remember { mutableLongStateOf(0L) }

    LaunchedEffect(highlightSuccess) {
        if (!highlightSuccess.isNullOrBlank()) {
            Toast.makeText(context, highlightSuccess, Toast.LENGTH_SHORT).show()
            showQuickHighlightSheet = false
            quickHighlightVm.clearMessages()
        }
    }

    LaunchedEffect(highlightError) {
        if (!highlightError.isNullOrBlank()) {
            Toast.makeText(context, highlightError, Toast.LENGTH_SHORT).show()
            quickHighlightVm.clearMessages()
        }
    }

    val isTopLevel = OwnerNavRoute.isTopLevelRoute(currentRoute)
    val isCommunityMain = StudentNavRoute.isCommunityMainRoute(currentRoute)
    val showNavChrome = isTopLevel && (!isCommunityMain || communityShowBottomNav)

    LaunchedEffect(isCommunityMain) {
        if (!isCommunityMain) {
            communityShowBottomNav = true
        }
    }

    // Nhấn Back 2 lần để thoát tại màn hình gốc Quán tôi (ManagePlace)
    val isAtRootManage = currentRoute == OwnerNavRoute.ManagePlace.route
    BackHandler(enabled = isAtRootManage) {
        val now = System.currentTimeMillis()
        if (now - lastBackPressedAt < OWNER_BACK_PRESS_INTERVAL_MS) {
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

    val onSelectTab: (OwnerTab) -> Unit = remember(navController) {
        { tab ->
            val currentDest = navController.currentDestination
            when {
                currentDest?.route == tab.startRoute -> Unit
                currentDest.isInOwnerGraph(tab.graphRoute) -> {
                    navController.popBackStack(tab.startRoute, inclusive = false)
                }
                else -> navController.navigateToOwnerTab(tab)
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
                        OwnerNavigationRail(
                            currentDestination = currentDestination,
                            unreadNotificationCount = unreadNotificationCount,
                            onSelectTab = onSelectTab,
                            onOpenQuickPost = { showQuickActionSheet = true }
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    OwnerNavGraph(
                        navController = navController,
                        activity = activity,
                        sharedManageVm = sharedManageVm,
                        locationViewModel = locationViewModel,
                        placeViewModel = placeViewModel,
                        weatherViewModel = weatherViewModel,
                        deps = deps,
                        callbacks = navCallbacks,
                        latestReviewCommentEvent = latestReviewCommentEvent,
                        onReviewCommentEventConsumed = onReviewCommentEventConsumed,
                        pendingAddMenuDish = pendingAddMenuDish,
                        onPendingAddMenuDishConsumed = { pendingAddMenuDish = false },
                        onOpenQuickPost = { showQuickPostSheet = true },
                        onOpenQuickVideo = { showQuickVideoSheet = true },
                        modifier = Modifier.fillMaxSize()
                    )

                    if (!useNavigationRail) {
                        androidx.compose.animation.AnimatedVisibility(
                            visible = showNavChrome,
                            enter = slideInVertically { it } + fadeIn(),
                            exit = slideOutVertically { it } + fadeOut(),
                            modifier = Modifier.align(Alignment.BottomCenter)
                        ) {
                            OwnerBottomNavigationBar(
                                currentDestination = currentDestination,
                                unreadNotificationCount = unreadNotificationCount,
                                onSelectTab = onSelectTab,
                                onOpenQuickPost = { showQuickActionSheet = true }
                            )
                        }
                    }
                }
            }
        }
    }

    // BottomSheet Đăng nhanh khi bấm nút tròn (+) ở giữa thanh điều hướng
    if (showQuickActionSheet) {
        OwnerQuickActionSheet(
            onDismiss = { showQuickActionSheet = false },
            onAddHighlightClick = {
                showQuickActionSheet = false
                val pid = ownedPlaceId
                if (pid.isNullOrBlank()) {
                    Toast.makeText(context, "Vui lòng liên kết quán ăn trước khi đăng tin nổi bật", Toast.LENGTH_SHORT).show()
                    onSelectTab(OwnerTab.Manage)
                } else {
                    quickHighlightVm.load(pid)
                    showQuickHighlightSheet = true
                }
            },
            onAddMenuDishClick = {
                showQuickActionSheet = false
                if (ownedPlaceId.isNullOrBlank()) {
                    Toast.makeText(context, "Vui lòng liên kết quán ăn trước khi thêm món", Toast.LENGTH_SHORT).show()
                    onSelectTab(OwnerTab.Manage)
                } else {
                    pendingAddMenuDish = true
                    onSelectTab(OwnerTab.Menu)
                }
            },
            onCreatePostClick = {
                showQuickActionSheet = false
                showQuickPostSheet = true
            },
            onCreateVideoClick = {
                showQuickActionSheet = false
                showQuickVideoSheet = true
            }
        )
    }

    // Sheet đăng nhanh Tin nổi bật (Ảnh / Video 9:16)
    if (showQuickHighlightSheet) {
        HighlightEditSheet(
            initialHighlight = null,
            isSaving = isSavingHighlight == true,
            onSave = { highlight, mediaUri ->
                quickHighlightVm.save(highlight, mediaUri)
            },
            onDismiss = {
                if (isSavingHighlight != true) showQuickHighlightSheet = false
            }
        )
    }

    // Sheet đăng nhanh bài viết quảng bá
    if (showQuickPostSheet) {
        val createPostVm: CreatePostViewModel = viewModel(
            key = "owner_quick_create_post",
            viewModelStoreOwner = activity,
            factory = hiltFactory
        )
        CreatePostSheet(
            viewModel = createPostVm,
            targetUniversityId = null,
            targetUniversityName = null,
            targetUniversityShortName = null,
            postToEdit = null,
            onDismiss = { showQuickPostSheet = false },
            onPostCreated = {
                Toast.makeText(context, "Đã đăng bài viết quảng bá quán!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // Sheet đăng nhanh video ngắn quảng bá
    if (showQuickVideoSheet) {
        val createVideoVm: CreateVideoViewModel = viewModel(
            key = "owner_quick_create_video",
            viewModelStoreOwner = activity,
            factory = hiltFactory
        )
        CreateVideoSheet(
            viewModel = createVideoVm,
            onDismiss = { showQuickVideoSheet = false },
            onVideoCreated = {
                Toast.makeText(context, "Đã đăng video quảng bá quán!", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OwnerQuickActionSheet(
    onDismiss: () -> Unit,
    onAddHighlightClick: () -> Unit,
    onAddMenuDishClick: () -> Unit,
    onCreatePostClick: () -> Unit,
    onCreateVideoClick: () -> Unit
) {
    val dimens = StudentTheme.dimens
    StudentBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = dimens.spacingM),
            verticalArrangement = Arrangement.spacedBy(dimens.spacingS)
        ) {
            Text(
                text = "Đăng nhanh cho quán",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Cập nhật nhanh nội dung thu hút sinh viên quanh quán của bạn",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(dimens.spacing2xs))

            OwnerQuickActionRow(
                iconRes = R.drawable.ic_camera,
                iconBg = MaterialTheme.colorScheme.primaryContainer,
                iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                title = "Đăng Tin nổi bật (Ảnh / Video 9:16)",
                subtitle = "Hiển thị trực tiếp trên trang chi tiết quán ăn",
                onClick = onAddHighlightClick
            )
            OwnerQuickActionRow(
                iconRes = R.drawable.ic_menu,
                iconBg = MaterialTheme.colorScheme.secondaryContainer,
                iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                title = "Thêm món ăn mới vào thực đơn",
                subtitle = "Cập nhật giá món, danh mục & trạng thái bán",
                onClick = onAddMenuDishClick
            )
            OwnerQuickActionRow(
                iconRes = R.drawable.ic_edit,
                iconBg = MaterialTheme.colorScheme.tertiaryContainer,
                iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
                title = "Đăng bài quảng bá lên Cộng đồng",
                subtitle = "Giới thiệu món mới, không gian quán tới sinh viên",
                onClick = onCreatePostClick
            )
            OwnerQuickActionRow(
                iconRes = R.drawable.ic_video_threads,
                iconBg = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                iconTint = MaterialTheme.colorScheme.primary,
                title = "Đăng video ngắn lên Cộng đồng",
                subtitle = "Quay video món ngon hấp dẫn thu hút lượt ghé quán",
                onClick = onCreateVideoClick
            )
        }
    }
}

@Composable
private fun OwnerQuickActionRow(
    iconRes: Int,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val dimens = StudentTheme.dimens
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(dimens.radiusM),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimens.spacingM, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimens.spacingM)
        ) {
            Surface(
                shape = CircleShape,
                color = iconBg,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(iconRes),
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun OwnerBottomNavigationBar(
    currentDestination: NavDestination?,
    unreadNotificationCount: Int,
    onSelectTab: (OwnerTab) -> Unit,
    onOpenQuickPost: () -> Unit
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
                // 2 tab bên trái: Quán tôi & Thực đơn
                listOf(OwnerTab.Manage, OwnerTab.Menu).forEach { tab ->
                    OwnerBottomTabItem(
                        tab = tab,
                        selected = currentDestination.isInOwnerGraph(tab.graphRoute),
                        unreadCount = 0,
                        onClick = { onSelectTab(tab) },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Nút giữa: Đăng nhanh (giữ nguyên kích thước & style tròn chuẩn app)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onOpenQuickPost
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        shadowElevation = 2.dp,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(R.drawable.ic_add),
                                contentDescription = stringResource(R.string.action_owner_quick_post),
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.action_owner_quick_post),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            lineHeight = 11.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // 2 tab bên phải: Đánh giá & Hồ sơ
                listOf(OwnerTab.Reviews, OwnerTab.Profile).forEach { tab ->
                    OwnerBottomTabItem(
                        tab = tab,
                        selected = currentDestination.isInOwnerGraph(tab.graphRoute),
                        unreadCount = if (tab == OwnerTab.Profile) unreadNotificationCount else 0,
                        onClick = { onSelectTab(tab) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun OwnerBottomTabItem(
    tab: OwnerTab,
    selected: Boolean,
    unreadCount: Int,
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
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                    } else {
                        Color.Transparent
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            OwnerTabIcon(
                tab = tab,
                unreadCount = unreadCount,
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

@Composable
private fun OwnerNavigationRail(
    currentDestination: NavDestination?,
    unreadNotificationCount: Int,
    onSelectTab: (OwnerTab) -> Unit,
    onOpenQuickPost: () -> Unit
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface,
        header = {
            FloatingActionButton(
                onClick = onOpenQuickPost,
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 3.dp),
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .size(48.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_add),
                    contentDescription = stringResource(R.string.action_owner_quick_post),
                    modifier = Modifier.size(22.dp)
                )
            }
        },
        modifier = Modifier
            .fillMaxHeight()
            .statusBarsPadding()
    ) {
        OwnerTab.entries.forEach { tab ->
            val selected = currentDestination.isInOwnerGraph(tab.graphRoute)
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    OwnerTabIcon(
                        tab = tab,
                        unreadCount = if (tab == OwnerTab.Profile) unreadNotificationCount else 0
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
private fun OwnerTabIcon(
    tab: OwnerTab,
    unreadCount: Int,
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

private fun NavDestination?.isInOwnerGraph(graphRoute: String): Boolean {
    return this?.hierarchy?.any { it.route == graphRoute } == true
}
