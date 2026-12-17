package com.example.studentfood.feature.admin.system

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.KeyOff
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import com.example.studentfood.core.common.AppSchedulers
import com.example.studentfood.core.ui.theme.StudentBottomSheet
import com.example.studentfood.core.ui.theme.StudentSwitch
import com.example.studentfood.core.ui.theme.StudentTextField
import com.example.studentfood.data.remote.datasource.AdminRemoteDataSource
import com.example.studentfood.feature.admin.common.AdminCard
import com.example.studentfood.feature.admin.common.AdminEmptyState
import com.example.studentfood.feature.admin.common.AdminErrorBanner
import com.example.studentfood.feature.admin.common.AdminFilterChipsRow
import com.example.studentfood.feature.admin.common.AdminFilterOption
import com.example.studentfood.feature.admin.common.AdminFormatters
import com.example.studentfood.feature.admin.common.AdminSkeletonCard
import com.example.studentfood.feature.admin.common.AdminStatusPill
import dagger.hilt.android.lifecycle.HiltViewModel
import io.reactivex.rxjava3.disposables.CompositeDisposable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale
import javax.inject.Inject

enum class AdminSystemTab(val index: Int, val label: String) {
    NOTIFICATIONS(0, "Thông báo"),
    PROFILES(1, "Hồ sơ & Quyền"),
    POINTS_LEADERBOARD(2, "Điểm & BXH"),
    SESSIONS_DEVICES(3, "Phiên & Thiết bị")
}

data class AdminSystemUiState(
    val selectedTab: AdminSystemTab = AdminSystemTab.NOTIFICATIONS,
    val profileRoleFilter: String = "STUDENT", // STUDENT, OWNER, ADMIN
    val leaderboardBoardType: String = "PLACE", // PLACE, USER, UNIVERSITY
    val showDevicesSubMode: Boolean = false,

    val notifications: List<Map<String, Any?>> = emptyList(),
    val profiles: List<Map<String, Any?>> = emptyList(),
    val pointTransactions: List<Map<String, Any?>> = emptyList(),
    val leaderboards: List<Map<String, Any?>> = emptyList(),
    val sessions: List<Map<String, Any?>> = emptyList(),
    val devices: List<Map<String, Any?>> = emptyList(),

    val loading: Boolean = true,
    val busy: Boolean = false,
    val errorMessage: String? = null,
    val toastMessage: String? = null
)

@HiltViewModel
class AdminSystemViewModel @Inject constructor(
    private val adminRemoteDataSource: AdminRemoteDataSource
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminSystemUiState())
    val uiState: StateFlow<AdminSystemUiState> = _uiState.asStateFlow()
    private val disposables = CompositeDisposable()

    init { loadCurrentTab() }

    fun selectTab(tab: AdminSystemTab) {
        if (_uiState.value.selectedTab == tab) return
        _uiState.update { it.copy(selectedTab = tab, errorMessage = null) }
        loadCurrentTab()
    }

    fun selectProfileRole(role: String) {
        if (_uiState.value.profileRoleFilter == role) return
        _uiState.update { it.copy(profileRoleFilter = role) }
        loadProfiles()
    }

    fun selectLeaderboardType(type: String) {
        if (_uiState.value.leaderboardBoardType == type) return
        _uiState.update { it.copy(leaderboardBoardType = type) }
        loadPointsAndLeaderboard()
    }

    fun toggleDevicesMode(showDevices: Boolean) {
        if (_uiState.value.showDevicesSubMode == showDevices) return
        _uiState.update { it.copy(showDevicesSubMode = showDevices) }
        loadSessionsAndDevices()
    }

    fun loadCurrentTab() {
        when (_uiState.value.selectedTab) {
            AdminSystemTab.NOTIFICATIONS -> loadNotifications()
            AdminSystemTab.PROFILES -> loadProfiles()
            AdminSystemTab.POINTS_LEADERBOARD -> loadPointsAndLeaderboard()
            AdminSystemTab.SESSIONS_DEVICES -> loadSessionsAndDevices()
        }
    }

    private fun loadNotifications() {
        _uiState.update { it.copy(loading = true, errorMessage = null) }
        disposables.add(
            adminRemoteDataSource.getAdminNotifications(0, 50)
                .subscribeOn(AppSchedulers.io())
                .observeOn(AppSchedulers.main())
                .subscribe(
                    { page -> _uiState.update { it.copy(notifications = page.content.orEmpty(), loading = false) } },
                    { err -> _uiState.update { it.copy(loading = false, errorMessage = "Lỗi tải thông báo: ${err.message}") } }
                )
        )
    }

    fun broadcastNotification(title: String, content: String, targetRole: String) {
        _uiState.update { it.copy(busy = true) }
        val body = hashMapOf<String, Any>("title" to title.trim(), "content" to content.trim(), "targetRole" to targetRole)
        disposables.add(
            adminRemoteDataSource.broadcastNotification(body)
                .subscribeOn(AppSchedulers.io())
                .observeOn(AppSchedulers.main())
                .subscribe(
                    { res ->
                        val count = (res["sentCount"] as? Number)?.toInt() ?: 0
                        _uiState.update { it.copy(busy = false, toastMessage = "Đã gửi thông báo tới $count tài khoản") }
                        loadNotifications()
                    },
                    { err -> _uiState.update { it.copy(busy = false, toastMessage = "Gửi thất bại: ${err.message}") } }
                )
        )
    }

    fun deleteNotification(id: String) {
        disposables.add(
            adminRemoteDataSource.deleteAdminNotification(id)
                .subscribeOn(AppSchedulers.io())
                .observeOn(AppSchedulers.main())
                .subscribe(
                    { _uiState.update { it.copy(toastMessage = "Đã xóa thông báo") }; loadNotifications() },
                    { err -> _uiState.update { it.copy(toastMessage = "Xóa thất bại: ${err.message}") } }
                )
        )
    }

    private fun loadProfiles() {
        _uiState.update { it.copy(loading = true, errorMessage = null) }
        disposables.add(
            adminRemoteDataSource.getAdminProfiles(_uiState.value.profileRoleFilter, null, 0, 50)
                .subscribeOn(AppSchedulers.io())
                .observeOn(AppSchedulers.main())
                .subscribe(
                    { page -> _uiState.update { it.copy(profiles = page.content.orEmpty(), loading = false) } },
                    { err -> _uiState.update { it.copy(loading = false, errorMessage = "Lỗi tải hồ sơ: ${err.message}") } }
                )
        )
    }

    fun verifyOwner(userId: String, verified: Boolean) {
        disposables.add(
            adminRemoteDataSource.verifyOwner(userId, verified)
                .subscribeOn(AppSchedulers.io())
                .observeOn(AppSchedulers.main())
                .subscribe(
                    { _uiState.update { it.copy(toastMessage = if (verified) "Đã xác minh chủ quán" else "Đã gỡ xác minh chủ quán") }; loadProfiles() },
                    { err -> _uiState.update { it.copy(toastMessage = "Lỗi cập nhật: ${err.message}") } }
                )
        )
    }

    fun adjustStudentPoints(userId: String, delta: Int, reason: String) {
        disposables.add(
            adminRemoteDataSource.adjustStudentPoints(userId, delta, reason)
                .subscribeOn(AppSchedulers.io())
                .observeOn(AppSchedulers.main())
                .subscribe(
                    { _uiState.update { it.copy(toastMessage = "Đã điều chỉnh ${if (delta >= 0) "+$delta" else "$delta"} điểm") }; loadProfiles() },
                    { err -> _uiState.update { it.copy(toastMessage = "Điều chỉnh thất bại: ${err.message}") } }
                )
        )
    }

    fun updateAdminProfile(userId: String, staffId: String, level: Int, permissions: String) {
        val body = hashMapOf<String, Any>("staffId" to staffId.trim(), "adminLevel" to level, "permissions" to permissions.trim())
        disposables.add(
            adminRemoteDataSource.updateAdminProfile(userId, body)
                .subscribeOn(AppSchedulers.io())
                .observeOn(AppSchedulers.main())
                .subscribe(
                    { _uiState.update { it.copy(toastMessage = "Đã cập nhật quyền quản trị viên") }; loadProfiles() },
                    { err -> _uiState.update { it.copy(toastMessage = "Cập nhật thất bại: ${err.message}") } }
                )
        )
    }

    private fun loadPointsAndLeaderboard() {
        _uiState.update { it.copy(loading = true, errorMessage = null) }
        disposables.add(
            adminRemoteDataSource.getAdminPointTransactions(null, 0, 40)
                .subscribeOn(AppSchedulers.io())
                .observeOn(AppSchedulers.main())
                .subscribe(
                    { page -> _uiState.update { it.copy(pointTransactions = page.content.orEmpty(), loading = false) } },
                    { err -> _uiState.update { it.copy(loading = false, errorMessage = "Lỗi tải điểm thưởng: ${err.message}") } }
                )
        )
        disposables.add(
            adminRemoteDataSource.getAdminLeaderboards(_uiState.value.leaderboardBoardType)
                .subscribeOn(AppSchedulers.io())
                .observeOn(AppSchedulers.main())
                .subscribe(
                    { list -> _uiState.update { it.copy(leaderboards = list) } },
                    { /* keep existing */ }
                )
        )
    }

    fun refreshLeaderboardSnapshot() {
        _uiState.update { it.copy(busy = true) }
        disposables.add(
            adminRemoteDataSource.refreshAdminLeaderboardSnapshot()
                .subscribeOn(AppSchedulers.io())
                .observeOn(AppSchedulers.main())
                .subscribe(
                    {
                        _uiState.update { it.copy(busy = false, toastMessage = "Đã chốt snapshot bảng xếp hạng tuần!") }
                        loadPointsAndLeaderboard()
                    },
                    { err -> _uiState.update { it.copy(busy = false, toastMessage = "Chốt BXH thất bại: ${err.message}") } }
                )
        )
    }

    private fun loadSessionsAndDevices() {
        _uiState.update { it.copy(loading = true, errorMessage = null) }
        if (_uiState.value.showDevicesSubMode) {
            disposables.add(
                adminRemoteDataSource.getAdminDevices(false, 0, 50)
                    .subscribeOn(AppSchedulers.io())
                    .observeOn(AppSchedulers.main())
                    .subscribe(
                        { page -> _uiState.update { it.copy(devices = page.content.orEmpty(), loading = false) } },
                        { err -> _uiState.update { it.copy(loading = false, errorMessage = "Lỗi tải thiết bị: ${err.message}") } }
                    )
            )
        } else {
            disposables.add(
                adminRemoteDataSource.getAdminSessions(true, null, 0, 50)
                    .subscribeOn(AppSchedulers.io())
                    .observeOn(AppSchedulers.main())
                    .subscribe(
                        { page -> _uiState.update { it.copy(sessions = page.content.orEmpty(), loading = false) } },
                        { err -> _uiState.update { it.copy(loading = false, errorMessage = "Lỗi tải phiên đăng nhập: ${err.message}") } }
                    )
            )
        }
    }

    fun revokeSession(tokenId: String) {
        disposables.add(
            adminRemoteDataSource.revokeAdminSession(tokenId)
                .subscribeOn(AppSchedulers.io())
                .observeOn(AppSchedulers.main())
                .subscribe(
                    { _uiState.update { it.copy(toastMessage = "Đã thu hồi phiên đăng nhập") }; loadSessionsAndDevices() },
                    { err -> _uiState.update { it.copy(toastMessage = "Thu hồi thất bại: ${err.message}") } }
                )
        )
    }

    fun toggleDevice(deviceId: String, active: Boolean) {
        disposables.add(
            adminRemoteDataSource.updateAdminDeviceStatus(deviceId, active)
                .subscribeOn(AppSchedulers.io())
                .observeOn(AppSchedulers.main())
                .subscribe(
                    { _uiState.update { it.copy(toastMessage = if (active) "Đã bật thiết bị FCM" else "Đã tắt thiết bị FCM") }; loadSessionsAndDevices() },
                    { err -> _uiState.update { it.copy(toastMessage = "Cập nhật thất bại: ${err.message}") } }
                )
        )
    }

    fun consumeToast() { _uiState.update { it.copy(toastMessage = null) } }

    override fun onCleared() {
        disposables.clear()
        super.onCleared()
    }
}

@Composable
fun AdminSystemScreen(
    viewModel: AdminSystemViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()
    var showBroadcastSheet by remember { mutableStateOf(false) }
    var adjustingStudent by remember { mutableStateOf<Pair<String, String>?>(null) }
    var editingAdmin by remember { mutableStateOf<Map<String, Any?>?>(null) }

    LaunchedEffect(state.toastMessage) {
        state.toastMessage?.takeIf { it.isNotBlank() }?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.consumeToast()
        }
    }

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Quay lại")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Hệ thống & Vận hành", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                Text("Thông báo, hồ sơ/quyền, điểm thưởng, BXH & phiên bảo mật", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = viewModel::loadCurrentTab) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Làm mới", tint = MaterialTheme.colorScheme.primary)
            }
        }

        ScrollableTabRow(
            selectedTabIndex = state.selectedTab.index,
            edgePadding = 12.dp,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            AdminSystemTab.entries.forEach { tab ->
                Tab(
                    selected = tab == state.selectedTab,
                    onClick = { viewModel.selectTab(tab) },
                    text = {
                        Text(
                            tab.label,
                            fontWeight = if (tab == state.selectedTab) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                )
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            when (state.selectedTab) {
                AdminSystemTab.NOTIFICATIONS -> NotificationsTab(
                    state = state,
                    onRefresh = viewModel::loadCurrentTab,
                    onDelete = viewModel::deleteNotification,
                    onOpenBroadcast = { showBroadcastSheet = true }
                )
                AdminSystemTab.PROFILES -> ProfilesTab(
                    state = state,
                    onSelectRole = viewModel::selectProfileRole,
                    onRefresh = viewModel::loadCurrentTab,
                    onVerifyOwner = viewModel::verifyOwner,
                    onAdjustPoints = { uid, name -> adjustingStudent = uid to name },
                    onEditAdmin = { editingAdmin = it }
                )
                AdminSystemTab.POINTS_LEADERBOARD -> PointsLeaderboardTab(
                    state = state,
                    onSelectBoardType = viewModel::selectLeaderboardType,
                    onRefreshSnapshot = viewModel::refreshLeaderboardSnapshot,
                    onRefresh = viewModel::loadCurrentTab
                )
                AdminSystemTab.SESSIONS_DEVICES -> SessionsDevicesTab(
                    state = state,
                    onToggleSubMode = viewModel::toggleDevicesMode,
                    onRevokeSession = viewModel::revokeSession,
                    onToggleDevice = viewModel::toggleDevice,
                    onRefresh = viewModel::loadCurrentTab
                )
            }
        }
    }

    if (showBroadcastSheet) {
        BroadcastNotificationSheet(
            busy = state.busy,
            onDismiss = { showBroadcastSheet = false },
            onSend = { title, content, role ->
                viewModel.broadcastNotification(title, content, role)
                showBroadcastSheet = false
            }
        )
    }

    adjustingStudent?.let { (uid, name) ->
        AdjustPointsDialog(
            studentName = name,
            onDismiss = { adjustingStudent = null },
            onConfirm = { delta, reason ->
                adjustingStudent = null
                viewModel.adjustStudentPoints(uid, delta, reason)
            }
        )
    }

    editingAdmin?.let { adminMap ->
        EditAdminProfileDialog(
            adminMap = adminMap,
            onDismiss = { editingAdmin = null },
            onSave = { staffId, level, perms ->
                val uid = adminMap["userId"]?.toString().orEmpty()
                editingAdmin = null
                if (uid.isNotBlank()) viewModel.updateAdminProfile(uid, staffId, level, perms)
            }
        )
    }
}

@Composable
private fun NotificationsTab(
    state: AdminSystemUiState,
    onRefresh: () -> Unit,
    onDelete: (String) -> Unit,
    onOpenBroadcast: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        when {
            state.loading -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) { items(4) { AdminSkeletonCard() } }
            state.notifications.isEmpty() -> AdminEmptyState(
                title = "Chưa có thông báo nào",
                subtitle = "Nhấn Gửi thông báo để phát thông báo hệ thống tới người dùng.",
                icon = Icons.Rounded.Notifications,
                actionLabel = "Tải lại",
                onAction = onRefresh
            )
            else -> LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                state.errorMessage?.let { item { AdminErrorBanner(it, onRefresh) } }
                items(state.notifications) { item ->
                    val id = item["notificationId"]?.toString().orEmpty()
                    AdminCard {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(item["title"]?.toString().orEmpty(), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                Text(item["content"]?.toString().orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 3)
                                Text(
                                    "Tới: ${item["recipientName"] ?: "N/A"} • ${AdminFormatters.formatDateTime(AdminFormatters.parseTimestamp(item["createdAt"]))}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (id.isNotBlank()) {
                                IconButton(onClick = { onDelete(id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Xóa", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = onOpenBroadcast,
            icon = { Icon(Icons.Rounded.Campaign, contentDescription = null) },
            text = { Text("Gửi thông báo") },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        )
    }
}

@Composable
private fun ProfilesTab(
    state: AdminSystemUiState,
    onSelectRole: (String) -> Unit,
    onRefresh: () -> Unit,
    onVerifyOwner: (String, Boolean) -> Unit,
    onAdjustPoints: (String, String) -> Unit,
    onEditAdmin: (Map<String, Any?>) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        AdminFilterChipsRow(
            options = listOf(
                AdminFilterOption("STUDENT", "Hồ sơ Sinh viên"),
                AdminFilterOption("OWNER", "Hồ sơ Chủ quán"),
                AdminFilterOption("ADMIN", "Hồ sơ Admin")
            ),
            selected = state.profileRoleFilter,
            onSelect = onSelectRole
        )

        when {
            state.loading -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) { items(4) { AdminSkeletonCard() } }
            state.profiles.isEmpty() -> AdminEmptyState(
                title = "Không có hồ sơ nào",
                subtitle = "Chưa có dữ liệu hồ sơ thuộc vai trò đã chọn.",
                icon = Icons.Rounded.AdminPanelSettings,
                actionLabel = "Tải lại",
                onAction = onRefresh
            )
            else -> LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.profiles) { p ->
                    val uid = p["userId"]?.toString().orEmpty()
                    val name = p["fullName"]?.toString()?.takeIf { it.isNotBlank() } ?: "Người dùng"
                    AdminCard {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                p["email"]?.toString()?.takeIf { it.isNotBlank() && it != "null" }?.let {
                                    Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                when (state.profileRoleFilter) {
                                    "STUDENT" -> {
                                        val pts = (p["rewardPoints"] as? Number)?.toInt() ?: 0
                                        val revs = (p["totalReviews"] as? Number)?.toInt() ?: 0
                                        val badge = p["reviewerBadge"]?.toString().orEmpty()
                                        Text("$pts điểm • $revs đánh giá • $badge", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                    "OWNER" -> {
                                        val placeName = p["placeName"]?.toString()?.takeIf { it.isNotBlank() && it != "null" } ?: "Chưa liên kết quán"
                                        Text("Quán: $placeName", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    "ADMIN" -> {
                                        val staffId = p["staffId"]?.toString() ?: "N/A"
                                        val lvl = (p["adminLevel"] as? Number)?.toInt() ?: 1
                                        val perms = p["permissions"]?.toString() ?: "ALL"
                                        Text("$staffId • Lv.$lvl • Quyền: $perms", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                            when (state.profileRoleFilter) {
                                "STUDENT" -> OutlinedButton(onClick = { onAdjustPoints(uid, name) }, shape = CircleShape) {
                                    Icon(Icons.Rounded.Stars, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Điểm", style = MaterialTheme.typography.labelSmall)
                                }
                                "OWNER" -> {
                                    val verified = (p["verified"] as? Boolean) ?: false
                                    Column(horizontalAlignment = Alignment.End) {
                                        Icon(
                                            Icons.Rounded.Verified,
                                            contentDescription = null,
                                            tint = if (verified) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        StudentSwitch(checked = verified, onCheckedChange = { onVerifyOwner(uid, it) })
                                    }
                                }
                                "ADMIN" -> OutlinedButton(onClick = { onEditAdmin(p) }, shape = CircleShape) {
                                    Text("Phân quyền", style = MaterialTheme.typography.labelSmall)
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
private fun PointsLeaderboardTab(
    state: AdminSystemUiState,
    onSelectBoardType: (String) -> Unit,
    onRefreshSnapshot: () -> Unit,
    onRefresh: () -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AdminCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("Bảng xếp hạng tuần", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        }
                        Button(onClick = onRefreshSnapshot, enabled = !state.busy, shape = CircleShape, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
                            Text(if (state.busy) "Đang chốt..." else "Chốt BXH tuần", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    AdminFilterChipsRow(
                        options = listOf(
                            AdminFilterOption("PLACE", "Quán ăn"),
                            AdminFilterOption("USER", "Sinh viên"),
                            AdminFilterOption("UNIVERSITY", "Trường ĐH")
                        ),
                        selected = state.leaderboardBoardType,
                        onSelect = onSelectBoardType
                    )
                    if (state.leaderboards.isEmpty()) {
                        Text("Chưa có snapshot BXH tuần này. Bấm \"Chốt BXH tuần\" để tạo snapshot.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        state.leaderboards.take(10).forEach { row ->
                            val rank = (row["rankPosition"] as? Number)?.toInt() ?: 0
                            val target = row["targetName"]?.toString() ?: row["targetId"]?.toString().orEmpty()
                            val score = (row["score"] as? Number)?.toDouble() ?: 0.0
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("#$rank  $target", style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                Text(String.format(Locale.US, "%.1f đ", score), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }

        item {
            Text("Nhật ký điểm thưởng (${state.pointTransactions.size})", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
        }

        if (state.loading) {
            items(3) { AdminSkeletonCard() }
        } else if (state.pointTransactions.isEmpty()) {
            item {
                AdminEmptyState(
                    title = "Chưa có giao dịch điểm",
                    subtitle = "Nhật ký cộng/trừ điểm thưởng của sinh viên sẽ hiển thị tại đây.",
                    icon = Icons.Rounded.Stars,
                    actionLabel = "Tải lại",
                    onAction = onRefresh
                )
            }
        } else {
            items(state.pointTransactions) { tx ->
                val delta = (tx["pointsDelta"] as? Number)?.toInt() ?: 0
                val balance = (tx["balanceAfter"] as? Number)?.toInt() ?: 0
                AdminCard {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tx["userName"]?.toString() ?: "Sinh viên", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text(tx["description"]?.toString() ?: tx["actionType"]?.toString().orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Số dư sau GD: $balance đ • ${AdminFormatters.formatDateTime(AdminFormatters.parseTimestamp(tx["createdAt"]))}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Surface(
                            shape = CircleShape,
                            color = if (delta >= 0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer
                        ) {
                            Text(
                                text = if (delta >= 0) "+$delta" else "$delta",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (delta >= 0) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SessionsDevicesTab(
    state: AdminSystemUiState,
    onToggleSubMode: (Boolean) -> Unit,
    onRevokeSession: (String) -> Unit,
    onToggleDevice: (String, Boolean) -> Unit,
    onRefresh: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        AdminFilterChipsRow(
            options = listOf(
                AdminFilterOption(false, "Phiên đăng nhập (Tokens)"),
                AdminFilterOption(true, "Thiết bị FCM")
            ),
            selected = state.showDevicesSubMode,
            onSelect = onToggleSubMode
        )

        when {
            state.loading -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) { items(4) { AdminSkeletonCard() } }
            !state.showDevicesSubMode -> {
                if (state.sessions.isEmpty()) {
                    AdminEmptyState("Không có phiên đang hoạt động", "Danh sách refresh token đang hoạt động hiện đang trống.", icon = Icons.Rounded.Security, actionLabel = "Tải lại", onAction = onRefresh)
                } else {
                    LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(state.sessions) { s ->
                            val tokenId = s["tokenId"]?.toString().orEmpty()
                            AdminCard {
                                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(s["userName"]?.toString() ?: "Người dùng", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                        Text(s["deviceInfo"]?.toString() ?: "Thiết bị", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("Tạo lúc: ${AdminFormatters.formatDateTime(AdminFormatters.parseTimestamp(s["createdAt"]))}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    OutlinedButton(
                                        onClick = { onRevokeSession(tokenId) },
                                        shape = CircleShape,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.7f)),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                                    ) {
                                        Icon(Icons.Rounded.KeyOff, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Thu hồi", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            else -> {
                if (state.devices.isEmpty()) {
                    AdminEmptyState("Chưa có thiết bị FCM", "Danh sách thiết bị nhận thông báo push đang trống.", icon = Icons.Rounded.Devices, actionLabel = "Tải lại", onAction = onRefresh)
                } else {
                    LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(state.devices) { d ->
                            val devId = d["deviceId"]?.toString().orEmpty()
                            val active = (d["active"] as? Boolean) ?: true
                            AdminCard {
                                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(d["userName"]?.toString() ?: "Người dùng", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                        Text("${d["platform"] ?: "ANDROID"} • ${d["deviceName"] ?: "Thiết bị"}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    AdminStatusPill(status = if (active) "ACTIVE" else "HIDDEN")
                                    Spacer(Modifier.width(8.dp))
                                    StudentSwitch(checked = active, onCheckedChange = { onToggleDevice(devId, it) })
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BroadcastNotificationSheet(
    busy: Boolean,
    onDismiss: () -> Unit,
    onSend: (String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var targetRole by remember { mutableStateOf("ALL") }
    var error by remember { mutableStateOf<String?>(null) }

    StudentBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Gửi thông báo hệ thống", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
            AdminFilterChipsRow(
                options = listOf(
                    AdminFilterOption("ALL", "Tất cả"),
                    AdminFilterOption("STUDENT", "Sinh viên"),
                    AdminFilterOption("OWNER", "Chủ quán")
                ),
                selected = targetRole,
                onSelect = { targetRole = it }
            )
            StudentTextField(value = title, onValueChange = { title = it; error = null }, label = "Tiêu đề thông báo", errorText = error)
            StudentTextField(value = content, onValueChange = { content = it; error = null }, label = "Nội dung thông báo")
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Hủy") }
                Button(
                    onClick = {
                        if (title.isBlank() || content.isBlank()) error = "Vui lòng nhập đầy đủ tiêu đề và nội dung"
                        else onSend(title, content, targetRole)
                    },
                    enabled = !busy,
                    modifier = Modifier.weight(1f)
                ) { Text(if (busy) "Đang gửi..." else "Phát thông báo") }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun AdjustPointsDialog(
    studentName: String,
    onDismiss: () -> Unit,
    onConfirm: (Int, String) -> Unit
) {
    var deltaText by remember { mutableStateOf("20") }
    var reason by remember { mutableStateOf("Thưởng đóng góp tích cực") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Điều chỉnh điểm — $studentName", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = deltaText,
                    onValueChange = { deltaText = it },
                    label = { Text("Số điểm (+/- , VD: 50 hoặc -20)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Lý do điều chỉnh") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val delta = deltaText.trim().toIntOrNull()
                if (delta != null && delta != 0) onConfirm(delta, reason)
            }) { Text("Xác nhận") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Hủy") } }
    )
}

@Composable
private fun EditAdminProfileDialog(
    adminMap: Map<String, Any?>,
    onDismiss: () -> Unit,
    onSave: (String, Int, String) -> Unit
) {
    var staffId by remember { mutableStateOf(adminMap["staffId"]?.toString().orEmpty()) }
    var levelText by remember { mutableStateOf(((adminMap["adminLevel"] as? Number)?.toInt() ?: 1).toString()) }
    var perms by remember { mutableStateOf(adminMap["permissions"]?.toString().orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Phân quyền Admin", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = staffId, onValueChange = { staffId = it }, label = { Text("Mã nhân viên (Staff ID)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = levelText, onValueChange = { levelText = it.filter(Char::isDigit) }, label = { Text("Cấp bậc (Level 1-5)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = perms, onValueChange = { perms = it }, label = { Text("Quyền hạn (VD: ALL, MODERATION)") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = { onSave(staffId, levelText.toIntOrNull()?.coerceIn(1, 5) ?: 1, perms) }) { Text("Lưu") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Hủy") } }
    )
}
