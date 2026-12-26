package com.example.studentfood.feature.admin.users

import android.widget.Toast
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.example.studentfood.R
import com.example.studentfood.domain.model.user.User
import com.example.studentfood.feature.admin.common.AdminCard
import com.example.studentfood.feature.admin.common.AdminConfirmDialog
import com.example.studentfood.feature.admin.common.AdminEmptyState
import com.example.studentfood.feature.admin.common.AdminErrorBanner
import com.example.studentfood.feature.admin.common.AdminFilterChipsRow
import com.example.studentfood.feature.admin.common.AdminFilterOption
import com.example.studentfood.feature.admin.common.AdminReasonDialog
import com.example.studentfood.feature.admin.common.AdminSkeletonCard
import com.example.studentfood.feature.admin.common.AdminStatusPill
import com.example.studentfood.core.ui.theme.StudentSearchField
import com.example.studentfood.core.ui.theme.StudentTheme

private val BAN_REASONS = listOf(
    "Spam hoặc đăng nội dung quảng cáo sai quy định",
    "Ngôn từ xúc phạm, vi phạm tiêu chuẩn cộng đồng",
    "Giả mạo thông tin chủ quán hoặc đánh giá ảo",
    "Bị nhiều người dùng báo cáo vi phạm"
)

@Composable
fun AdminActiveUsersRoute(
    viewModel: AdminActiveUsersViewModel,
    onOpenUserProfile: (userId: String, reviewCount: Int) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val uiState by viewModel.uiState.collectAsState()

    var banningUser by remember { mutableStateOf<AdminManagedUser?>(null) }
    var unbanningUser by remember { mutableStateOf<AdminManagedUser?>(null) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadUsers(isRefresh = false)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(uiState.toastMessage) {
        val msg = uiState.toastMessage
        if (!msg.isNullOrBlank()) {
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.consumeToast()
        }
    }

    AdminActiveUsersScreen(
        uiState = uiState,
        onRefresh = { viewModel.loadUsers(isRefresh = true) },
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onSelectRoleTab = viewModel::selectRoleTab,
        onSelectQuickFilter = viewModel::selectQuickFilter,
        onUserClick = { user -> onOpenUserProfile(user.userId, user.reviewCount) },
        onBanClick = { user -> banningUser = user },
        onUnbanClick = { user -> unbanningUser = user }
    )

    banningUser?.let { user ->
        AdminReasonDialog(
            title = "Khóa tài khoản người dùng",
            message = "Bạn có chắc muốn khóa tài khoản \"${user.fullName ?: user.email ?: user.userId}\"? Người dùng sẽ không thể đăng nhập hay tương tác.",
            placeholder = "Nhập lý do khóa tài khoản...",
            confirmText = "Khóa tài khoản",
            quickReasons = BAN_REASONS,
            onConfirm = { reason ->
                banningUser = null
                viewModel.banUser(user, reason)
            },
            onDismiss = { banningUser = null }
        )
    }

    unbanningUser?.let { user ->
        AdminConfirmDialog(
            title = "Mở khóa tài khoản",
            message = "Kích hoạt lại tài khoản \"${user.fullName ?: user.email ?: user.userId}\" về trạng thái hoạt động bình thường?",
            confirmText = "Mở khóa",
            onConfirm = {
                unbanningUser = null
                viewModel.unbanUser(user)
            },
            onDismiss = { unbanningUser = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminActiveUsersScreen(
    uiState: AdminUsersUiState,
    onRefresh: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectRoleTab: (AdminUserRoleTab) -> Unit,
    onSelectQuickFilter: (AdminUserQuickFilter) -> Unit,
    onUserClick: (AdminManagedUser) -> Unit,
    onBanClick: (AdminManagedUser) -> Unit,
    onUnbanClick: (AdminManagedUser) -> Unit,
    modifier: Modifier = Modifier
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val quickOptions = remember(uiState.onlineCount, uiState.bannedCount) {
        listOf(
            AdminFilterOption(AdminUserQuickFilter.ALL, "Tất cả"),
            AdminFilterOption(AdminUserQuickFilter.ONLINE, "Online", uiState.onlineCount),
            AdminFilterOption(AdminUserQuickFilter.MINUTES, "Vài phút"),
            AdminFilterOption(AdminUserQuickFilter.HOURS, "Vài giờ"),
            AdminFilterOption(AdminUserQuickFilter.DAYS, "Vài ngày"),
            AdminFilterOption(AdminUserQuickFilter.BANNED, "Đã khóa", uiState.bannedCount)
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        // Header + Stats
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Quản lý thành viên",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${uiState.totalCount} tài khoản • ${uiState.onlineCount} online • ${uiState.bannedCount} đã khóa",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onRefresh) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Làm mới",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Search box
        StudentSearchField(
            query = uiState.searchQuery,
            onQueryChange = onSearchQueryChange,
            placeholder = "Tìm tên, @username, email, trường...",
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { keyboardController?.hide() }),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
        )

        // Role tabs
        val roleTabs = AdminUserRoleTab.entries
        val selectedIndex = roleTabs.indexOf(uiState.selectedRoleTab).coerceAtLeast(0)
        TabRow(
            selectedTabIndex = selectedIndex,
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.primary,
            indicator = { tabPositions ->
                if (selectedIndex in tabPositions.indices) {
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedIndex]),
                        height = 2.5.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            },
            divider = { HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)) }
        ) {
            roleTabs.forEach { tab ->
                val selected = tab == uiState.selectedRoleTab
                Tab(
                    selected = selected,
                    onClick = { onSelectRoleTab(tab) },
                    text = {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                )
            }
        }

        // Quick activity / status filter chips
        AdminFilterChipsRow(
            options = quickOptions,
            selected = uiState.selectedQuickFilter,
            onSelect = onSelectQuickFilter,
            modifier = Modifier.padding(top = 4.dp)
        )

        // List
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            when {
                uiState.isLoading -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(5) { AdminSkeletonCard() }
                    }
                }
                uiState.filteredUsers.isEmpty() -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        if (!uiState.errorMessage.isNullOrBlank()) {
                            item {
                                AdminErrorBanner(
                                    message = uiState.errorMessage,
                                    onRetry = onRefresh
                                )
                            }
                        }
                        item {
                            AdminEmptyState(
                                title = if (uiState.allUsers.isEmpty()) {
                                    "Chưa có dữ liệu thành viên"
                                } else {
                                    "Không tìm thấy thành viên phù hợp"
                                },
                                subtitle = if (uiState.allUsers.isEmpty()) {
                                    "Kéo xuống để tải lại danh sách tài khoản từ hệ thống."
                                } else {
                                    "Thử thay đổi từ khóa tìm kiếm hoặc bộ lọc vai trò/trạng thái."
                                },
                                icon = Icons.Rounded.Group,
                                actionLabel = "Tải lại",
                                onAction = onRefresh
                            )
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (!uiState.errorMessage.isNullOrBlank()) {
                            item(key = "err") {
                                AdminErrorBanner(
                                    message = uiState.errorMessage,
                                    onRetry = onRefresh
                                )
                            }
                        }
                        items(
                            items = uiState.filteredUsers,
                            key = { it.userId }
                        ) { user ->
                            AdminUserCard(
                                user = user,
                                isBusy = uiState.processingUserId == user.userId,
                                onClick = { onUserClick(user) },
                                onBanClick = { onBanClick(user) },
                                onUnbanClick = { onUnbanClick(user) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminUserCard(
    user: AdminManagedUser,
    isBusy: Boolean,
    onClick: () -> Unit,
    onBanClick: () -> Unit,
    onUnbanClick: () -> Unit
) {
    val activityStatus = remember(user.lastAccessAt) { UserActivityStatus.from(user.lastAccessAt) }
    val activityColor = activityStatus.composeColor()
    val displayName = user.fullName?.takeIf { it.isNotBlank() }
        ?: user.email?.takeIf { it.isNotBlank() }
        ?: "Người dùng"
    val usernameText = user.username?.takeIf { it.isNotBlank() }?.let {
        if (it.startsWith("@")) it else "@$it"
    }

    val (roleLabel, roleBg, roleFg) = when (user.role) {
        User.Role.ADMIN -> Triple("Admin", MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer)
        User.Role.OWNER -> Triple("Chủ quán", StudentTheme.colors.statusClosingContainer, StudentTheme.colors.statusClosing)
        else -> Triple("Sinh viên", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
    }

    AdminCard(onClick = onClick, contentPadding = PaddingValues(12.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Avatar + live activity dot
                Box(modifier = Modifier.size(48.dp)) {
                    AsyncImage(
                        model = user.avatarUrl,
                        contentDescription = displayName,
                        placeholder = painterResource(R.drawable.ic_user_bg),
                        error = painterResource(R.drawable.ic_user_bg),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .size(13.dp)
                            .align(Alignment.BottomEnd)
                            .clip(CircleShape)
                            .background(activityColor)
                            .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Surface(shape = CircleShape, color = roleBg) {
                            Text(
                                text = roleLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = roleFg,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }

                    if (!usernameText.isNullOrBlank()) {
                        Text(
                            text = usernameText,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (!user.email.isNullOrBlank()) {
                        Text(
                            text = user.email,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (user.isBanned) {
                    AdminStatusPill(status = "BANNED")
                }
            }

            if (!user.universityName.isNullOrBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.School,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = user.universityName,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(activityColor)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = activityStatus.label.orEmpty(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (!user.isAdmin) {
                    if (user.isBanned) {
                        OutlinedButton(
                            onClick = onUnbanClick,
                            enabled = !isBusy,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Icon(Icons.Rounded.LockOpen, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Mở khóa", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                        }
                    } else {
                        OutlinedButton(
                            onClick = onBanClick,
                            enabled = !isBusy,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.7f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Icon(Icons.Rounded.Block, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Khóa", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }
        }
    }
}
