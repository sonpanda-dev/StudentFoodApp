package com.example.studentfood.feature.profile

import android.content.Intent
import android.widget.Toast
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.asFlow
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.studentfood.R
import com.example.studentfood.core.ui.theme.AppThemeManager
import com.example.studentfood.core.ui.theme.ThemeColorPickerSheet
import com.example.studentfood.domain.model.place.PlaceClaim
import com.example.studentfood.domain.model.user.User
import com.example.studentfood.navigation.LocalAppRootActions

@Composable
fun ProfileRoute(
    viewModel: ProfileViewModel,
    hostActivityProvider: () -> FragmentActivity?,
    onOpenEditProfile: (User) -> Unit,
    onSelectOwnerManageTab: () -> Unit,
    onNavigateMenuItem: (itemId: Int, currentUser: User?, latestClaim: PlaceClaim?) -> Unit,
    onRedirectToLogin: () -> Unit,
    onOpenPointsTitles: () -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val user by remember(viewModel) { viewModel.getUserProfile().asFlow() }
        .collectAsState(initial = viewModel.getUserProfile().value)
    val latestClaim by remember(viewModel) { viewModel.getLatestClaim().asFlow() }
        .collectAsState(initial = viewModel.getLatestClaim().value)
    val pointsSummary by remember(viewModel) { viewModel.getPointsSummary().asFlow() }
        .collectAsState(initial = viewModel.getPointsSummary().value)
    val logoutSuccess by remember(viewModel) { viewModel.getLogoutSuccess().asFlow() }
        .collectAsState(initial = false)
    val toastMsg by remember(viewModel) { viewModel.getToastMessage().asFlow() }
        .collectAsState(initial = null)
    val errorMsg by remember(viewModel) { viewModel.getError().asFlow() }
        .collectAsState(initial = null)

    var biometricRefreshTick by remember { mutableIntStateOf(0) }
    var resumeTrigger by remember { mutableIntStateOf(0) }
    var showDisableBiometricDialog by remember { mutableStateOf(false) }
    var showBiometricNoneEnrolledDialog by remember { mutableStateOf(false) }
    var showLogoutConfirmDialog by remember { mutableStateOf(false) }

    // Tải ngầm dữ liệu hồ sơ mới nhất khi quay lại màn Profile (không bật shimmer nếu đã có dữ liệu)
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                resumeTrigger++
                viewModel.loadUserProfile()
                biometricRefreshTick++
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(logoutSuccess) {
        if (logoutSuccess == true) {
            Toast.makeText(context, "Đã đăng xuất", Toast.LENGTH_SHORT).show()
            viewModel.consumeLogoutSuccess()
            onRedirectToLogin()
        }
    }

    LaunchedEffect(toastMsg) {
        if (!toastMsg.isNullOrBlank()) {
            Toast.makeText(context, toastMsg, Toast.LENGTH_SHORT).show()
            viewModel.clearMessages()
        }
    }

    LaunchedEffect(errorMsg) {
        if (!errorMsg.isNullOrBlank()) {
            Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
            viewModel.clearMessages()
        }
    }

    val activeThemePreset by AppThemeManager.currentPreset.collectAsState()
    var showThemeColorPicker by remember { mutableStateOf(false) }
    val isBiometricEnabled = remember(user, biometricRefreshTick) {
        viewModel.isBiometricEnabled
    }

    val menuGroups = remember(user, latestClaim, isBiometricEnabled, activeThemePreset) {
        if (user == null) emptyList() else buildProfileMenuGroups(user!!, latestClaim, isBiometricEnabled, activeThemePreset.displayName)
    }

    val roleLabel = when (user?.role) {
        User.Role.OWNER -> "Chủ quán"
        User.Role.ADMIN -> "Quản trị"
        else -> "Sinh viên"
    }

    val hasSession = remember(user, resumeTrigger) {
        user != null || viewModel.hasLoggedInSession()
    }
    val showPointsSection = user?.role == User.Role.STUDENT || user?.role == null
    // Chỉ hiện shimmer lần đầu khi chưa có dữ liệu user; khi đã có user thì cập nhật ngầm mượt mà
    val shouldShowShimmer = hasSession && user == null

    val uiState = ProfileUiState(
        isLoggedIn = hasSession,
        fullName = user?.fullName.orEmpty(),
        username = user?.username.orEmpty(),
        email = user?.email.orEmpty(),
        bio = user?.bio,
        avatarUrl = user?.avatarUrl,
        universityName = user?.universityName?.takeIf { it.isNotBlank() }
            ?: user?.universityShortName?.takeIf { it.isNotBlank() },
        roleLabel = roleLabel,
        showPointsSection = showPointsSection,
        pointsSummary = pointsSummary,
        menuGroups = menuGroups,
        isLoading = shouldShowShimmer
    )

    fun handleBiometricToggle() {
        if (viewModel.isBiometricEnabled) {
            showDisableBiometricDialog = true
            return
        }
        val biometricManager = BiometricManager.from(context)
        val authenticators =
            BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK
        when (biometricManager.canAuthenticate(authenticators)) {
            BiometricManager.BIOMETRIC_SUCCESS -> {
                val activity = hostActivityProvider() ?: return
                val executor = ContextCompat.getMainExecutor(context)
                val prompt = BiometricPrompt(
                    activity,
                    executor,
                    object : BiometricPrompt.AuthenticationCallback() {
                        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                            super.onAuthenticationSucceeded(result)
                            viewModel.isBiometricEnabled = true
                            biometricRefreshTick++
                            Toast.makeText(
                                context,
                                "Đã bật đăng nhập bằng vân tay!",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                        override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                            super.onAuthenticationError(errorCode, errString)
                            if (errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON &&
                                errorCode != BiometricPrompt.ERROR_USER_CANCELED
                            ) {
                                Toast.makeText(context, errString, Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                )
                val promptInfo = BiometricPrompt.PromptInfo.Builder()
                    .setTitle("Đăng ký vân tay")
                    .setSubtitle("Quét vân tay để liên kết đăng nhập nhanh")
                    .setNegativeButtonText("Hủy")
                    .setAllowedAuthenticators(authenticators)
                    .build()
                prompt.authenticate(promptInfo)
            }
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> {
                showBiometricNoneEnrolledDialog = true
            }
            else -> {
                Toast.makeText(
                    context,
                    "Thiết bị không hỗ trợ xác thực sinh trắc học",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    val rootActions = LocalAppRootActions.current

    ProfileScreen(
        uiState = uiState,
        onLoginClick = {
            rootActions.openLogin()
        },
        onHeaderClick = {
            user?.let { onOpenEditProfile(it) }
        },
        onOpenPointsTitles = onOpenPointsTitles,
        onMenuItemClick = { item ->
            when (item.id) {
                ProfileMenuIds.EDIT_PROFILE -> user?.let { onOpenEditProfile(it) }
                ProfileMenuIds.BIOMETRIC_AUTH -> handleBiometricToggle()
                ProfileMenuIds.THEME_COLOR -> showThemeColorPicker = true
                ProfileMenuIds.MANAGE_RESTAURANT -> onSelectOwnerManageTab()
                ProfileMenuIds.BECOME_OWNER -> {
                    if (latestClaim != null && "PENDING".equals(latestClaim!!.status, ignoreCase = true)) {
                        Toast.makeText(
                            context,
                            "Yêu cầu của bạn đang được xử lý",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        onNavigateMenuItem(item.id, user, latestClaim)
                    }
                }
                else -> onNavigateMenuItem(item.id, user, latestClaim)
            }
        },
        onLogoutClick = { showLogoutConfirmDialog = true }
    )

    if (showDisableBiometricDialog) {
        AlertDialog(
            onDismissRequest = { showDisableBiometricDialog = false },
            title = { Text("Tắt đăng nhập bằng vân tay") },
            text = { Text("Bạn có chắc chắn muốn tắt tính năng đăng nhập nhanh bằng vân tay không?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDisableBiometricDialog = false
                        viewModel.isBiometricEnabled = false
                        biometricRefreshTick++
                        Toast.makeText(context, "Đã tắt đăng nhập bằng vân tay", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("Tắt")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDisableBiometricDialog = false }) {
                    Text("Hủy")
                }
            }
        )
    }

    if (showBiometricNoneEnrolledDialog) {
        AlertDialog(
            onDismissRequest = { showBiometricNoneEnrolledDialog = false },
            title = { Text("Chưa cài đặt vân tay") },
            text = {
                Text("Thiết bị của bạn chưa thiết lập dấu vân tay hoặc sinh trắc học. Vui lòng vào Cài đặt của điện thoại để thêm vân tay trước.")
            },
            confirmButton = {
                TextButton(onClick = { showBiometricNoneEnrolledDialog = false }) {
                    Text("Đã hiểu")
                }
            }
        )
    }

    if (showLogoutConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirmDialog = false },
            title = { Text("Đăng xuất") },
            text = { Text("Bạn có chắc chắn muốn đăng xuất khỏi tài khoản này không?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutConfirmDialog = false
                        viewModel.logout()
                    }
                ) {
                    Text("Đăng xuất")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirmDialog = false }) {
                    Text("Hủy")
                }
            }
        )
    }

    if (showThemeColorPicker) {
        ThemeColorPickerSheet(
            onDismissRequest = { showThemeColorPicker = false }
        )
    }
}

private fun buildProfileMenuGroups(
    user: User,
    latestClaim: PlaceClaim?,
    isBiometricEnabled: Boolean,
    activeThemeName: String
): List<ProfileMenuGroupUi> {
    val groups = mutableListOf<ProfileMenuGroupUi>()

    when (user.role) {
        User.Role.OWNER -> {
            groups.add(
                ProfileMenuGroupUi(
                    title = "Chủ quán",
                    items = listOf(
                        ProfileMenuItemUi(
                            id = ProfileMenuIds.MANAGE_RESTAURANT,
                            iconRes = R.drawable.ic_place,
                            title = "Quản lý cửa hàng",
                            isHighlight = true
                        ),
                        ProfileMenuItemUi(
                            id = ProfileMenuIds.MY_CLAIMS,
                            iconRes = R.drawable.ic_time,
                            title = "Yêu cầu của tôi"
                        )
                    )
                )
            )
        }
        User.Role.STUDENT -> {
            val isPending = latestClaim != null && "PENDING".equals(latestClaim.status, ignoreCase = true)
            groups.add(
                ProfileMenuGroupUi(
                    title = "Nâng cấp tài khoản",
                    items = listOf(
                        ProfileMenuItemUi(
                            id = ProfileMenuIds.BECOME_OWNER,
                            iconRes = R.drawable.ic_place,
                            title = if (isPending) "Đang chờ duyệt nâng cấp..." else "Đăng ký làm Chủ quán",
                            isHighlight = !isPending
                        )
                    )
                )
            )
        }
        else -> {}
    }

    groups.add(
        ProfileMenuGroupUi(
            title = "Tài khoản",
            items = listOf(
                ProfileMenuItemUi(ProfileMenuIds.EDIT_PROFILE, R.drawable.ic_edit, "Chỉnh sửa hồ sơ"),
                ProfileMenuItemUi(ProfileMenuIds.NOTIFICATION, R.drawable.ic_notification, "Thông báo")
            )
        )
    )

    groups.add(
        ProfileMenuGroupUi(
            title = "Bảo mật & Đăng nhập",
            items = listOf(
                ProfileMenuItemUi(
                    id = ProfileMenuIds.BIOMETRIC_AUTH,
                    iconRes = R.drawable.ic_fingerprint,
                    title = "Đăng nhập bằng vân tay",
                    subtitle = if (isBiometricEnabled) {
                        "Đã bật • Chạm để tắt"
                    } else {
                        "Chưa kích hoạt • Chạm để quét vân tay liên kết"
                    }
                )
            )
        )
    )

    if (user.role == User.Role.OWNER) {
        groups.add(
            ProfileMenuGroupUi(
                title = "Nội dung của quán",
                items = listOf(
                    ProfileMenuItemUi(ProfileMenuIds.MY_POSTS, R.drawable.ic_community, "Bài viết quảng bá của quán")
                )
            )
        )
    } else {
        groups.add(
            ProfileMenuGroupUi(
                title = "Cộng đồng",
                items = listOf(
                    ProfileMenuItemUi(ProfileMenuIds.MY_POSTS, R.drawable.ic_community, "Bài viết của tôi"),
                    ProfileMenuItemUi(ProfileMenuIds.SAVED_POSTS, R.drawable.ic_favorite, "Bài viết đã lưu"),
                    ProfileMenuItemUi(ProfileMenuIds.SAVED_VIDEOS, R.drawable.ic_video_threads, "Video đã lưu"),
                    ProfileMenuItemUi(ProfileMenuIds.JOINED_GROUPS, R.drawable.ic_group, "Nhóm đã tham gia")
                )
            )
        )

        groups.add(
            ProfileMenuGroupUi(
                title = "Hoạt động",
                items = listOf(
                    ProfileMenuItemUi(ProfileMenuIds.MY_REVIEW, R.drawable.ic_my_review, "Bài đánh giá của tôi"),
                    ProfileMenuItemUi(ProfileMenuIds.FAVORITES, R.drawable.ic_favorite, "Quán yêu thích"),
                    ProfileMenuItemUi(ProfileMenuIds.ACTIVITY_HISTORY, R.drawable.ic_time, "Lịch sử hoạt động"),
                    ProfileMenuItemUi(ProfileMenuIds.PROMOTION, R.drawable.ic_offer, "Khuyến mãi")
                )
            )
        )
    }

    groups.add(
        ProfileMenuGroupUi(
            title = "Hỗ trợ & cài đặt",
            items = listOf(
                ProfileMenuItemUi(
                    id = ProfileMenuIds.THEME_COLOR,
                    iconRes = R.drawable.ic_setting,
                    title = "Chủ đề màu sắc",
                    subtitle = "$activeThemeName • Chạm để đổi màu toàn app"
                ),
                ProfileMenuItemUi(ProfileMenuIds.SUPPORT, R.drawable.ic_support, "Hỗ trợ"),
                ProfileMenuItemUi(ProfileMenuIds.POLICY, R.drawable.ic_policy, "Chính sách"),
                ProfileMenuItemUi(ProfileMenuIds.SETTINGS, R.drawable.ic_setting, "Cài đặt")
            )
        )
    )

    return groups
}
