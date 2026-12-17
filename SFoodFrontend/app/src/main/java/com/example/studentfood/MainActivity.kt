package com.example.studentfood

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.MotionEvent
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import com.example.studentfood.core.common.InteractionSyncManager
import com.example.studentfood.core.utils.DarkModeAnimationHelper
import com.example.studentfood.core.utils.KeyboardUtils
import com.example.studentfood.data.remote.api.TagApiService
import com.example.studentfood.data.remote.datasource.StorageDataSource
import com.example.studentfood.data.remote.fcm.FcmTokenManager
import com.example.studentfood.data.remote.fcm.NotificationHelper
import com.example.studentfood.domain.model.community.Post
import com.example.studentfood.domain.model.place.Review
import com.example.studentfood.domain.model.user.User
import com.example.studentfood.domain.repository.common.FavoriteRepository
import com.example.studentfood.domain.repository.common.NotificationRepository
import com.example.studentfood.domain.repository.menu.MenuItemRepository
import com.example.studentfood.domain.repository.place.PlaceContributionRepository
import com.example.studentfood.domain.repository.review.ReviewRepository
import com.example.studentfood.domain.repository.user.UserRepository
import com.example.studentfood.feature.auth.profilesetup.ProfileSetupViewModel
import com.example.studentfood.feature.community.comment.CommentBottomSheet
import com.example.studentfood.feature.home.chatbot.AIAssistantBottomSheet
import com.example.studentfood.feature.home.header.location.LocationViewModel
import com.example.studentfood.feature.place.PlaceViewModel
import com.example.studentfood.feature.place.place_detail.review.ReviewCommentBottomSheet
import com.example.studentfood.feature.place.place_detail.review.ReviewCommentEvent
import com.example.studentfood.feature.student.navigation.StudentDeepLink
import com.example.studentfood.feature.student.navigation.StudentNavDeps
import com.example.studentfood.feature.home.weather.WeatherViewModel
import com.example.studentfood.navigation.AppRootNavGraph
import com.example.studentfood.navigation.AppRootRoute
import com.example.studentfood.navigation.RootNavCommand
import com.example.studentfood.core.ui.components.FullScreenVideoDialog
import com.example.studentfood.core.ui.theme.StudentTheme
import com.google.android.gms.maps.model.LatLng
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.AndroidEntryPoint
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers
import io.reactivex.rxjava3.disposables.Disposable
import io.reactivex.rxjava3.schedulers.Schedulers
import javax.inject.Inject

/**
 * Single-Activity duy nhất của toàn bộ ứng dụng StudentFood (Jetpack Compose + Navigation Compose).
 * Quản lý chung cả 4 phân hệ (`Auth`, `Student`, `Owner`, `Admin`) qua [AppRootNavGraph].
 */
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @JvmField
    @Inject
    var firebaseAuth: FirebaseAuth? = null

    @Inject lateinit var userRepository: UserRepository
    @Inject lateinit var fcmTokenManager: FcmTokenManager
    @Inject lateinit var notificationRepository: NotificationRepository
    @Inject lateinit var contributionRepository: PlaceContributionRepository
    @Inject lateinit var menuItemRepository: MenuItemRepository
    @Inject lateinit var storageDataSource: StorageDataSource
    @Inject lateinit var reviewRepository: ReviewRepository
    @Inject lateinit var favoriteRepository: FavoriteRepository
    @Inject lateinit var interactionSyncManager: InteractionSyncManager
    @Inject lateinit var tagApiService: TagApiService

    private val profileSetupViewModel: ProfileSetupViewModel by viewModels()
    private val locationViewModel: LocationViewModel by viewModels()
    private val placeViewModel: PlaceViewModel by viewModels()
    private val weatherViewModel: WeatherViewModel by viewModels()

    private val unreadCountState = mutableIntStateOf(0)
    private val isOfflineState = mutableStateOf(false)
    private val pendingDeepLinkState = mutableStateOf<StudentDeepLink?>(null)
    private val pendingRootCommandState = mutableStateOf<RootNavCommand?>(null)
    private val latestReviewCommentEvent = mutableStateOf<ReviewCommentEvent?>(null)
    private val activeVideoUrl = mutableStateOf<String?>(null)

    private var unreadBadgeDisposable: Disposable? = null
    private var lastAccessDisposable: Disposable? = null
    private var connectivityManager: ConnectivityManager? = null
    private var networkCallback: ConnectivityManager.NetworkCallback? = null

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                fcmTokenManager.syncCurrentToken()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        @Suppress("DEPRECATION")
        window.statusBarColor = Color.TRANSPARENT

        supportFragmentManager.setFragmentResultListener(
            "KEY_REVIEW_COMMENT_ADDED",
            this
        ) { _, result ->
            val revId = result.getString("review_id")
            val ownerReply = result.getString("owner_reply")
            if (!revId.isNullOrBlank()) {
                latestReviewCommentEvent.value = ReviewCommentEvent(revId, ownerReply)
            }
        }

        supportFragmentManager.setFragmentResultListener(
            AIAssistantBottomSheet.RESULT_OPEN_PLACE,
            this
        ) { _, result ->
            val placeId = result.getString(AIAssistantBottomSheet.ARG_PLACE_ID)
            if (!placeId.isNullOrBlank()) {
                pendingDeepLinkState.value = StudentDeepLink.PlaceDetail(placeId = placeId)
            }
        }

        val initialAuthAction = resolveAuthAction(intent)
        val navDeps = StudentNavDeps(
            userRepository = userRepository,
            contributionRepository = contributionRepository,
            menuItemRepository = menuItemRepository,
            storageDataSource = storageDataSource,
            reviewRepository = reviewRepository,
            favoriteRepository = favoriteRepository,
            interactionSyncManager = interactionSyncManager,
            tagApiService = tagApiService
        )

        setContent {
            StudentTheme {
                AppRootNavGraph(
                    activity = this,
                    initialAuthAction = initialAuthAction,
                    pendingRootCommand = pendingRootCommandState.value,
                    onRootCommandConsumed = { pendingRootCommandState.value = null },
                    profileSetupViewModel = profileSetupViewModel,
                    locationViewModel = locationViewModel,
                    placeViewModel = placeViewModel,
                    weatherViewModel = weatherViewModel,
                    deps = navDeps,
                    unreadNotificationCount = unreadCountState.intValue,
                    isOffline = isOfflineState.value,
                    pendingDeepLink = pendingDeepLinkState.value,
                    onDeepLinkConsumed = { pendingDeepLinkState.value = null },
                    latestReviewCommentEvent = latestReviewCommentEvent.value,
                    onReviewCommentEventConsumed = { latestReviewCommentEvent.value = null },
                    onSessionActivated = ::onUserSessionActivated,
                    onOpenAiAssistant = ::openAIAssistant,
                    onOpenPostComment = ::openPostCommentSheet,
                    onOpenReviewComment = ::openReviewCommentSheet,
                    onOpenVideoPlayer = { url -> activeVideoUrl.value = url },
                    onFinishActivity = { finish() }
                )

                activeVideoUrl.value?.let { url ->
                    FullScreenVideoDialog(
                        videoUrl = url,
                        onDismiss = { activeVideoUrl.value = null }
                    )
                }
            }
        }

        DarkModeAnimationHelper.checkAndRunOpenCurtainAnimation(this)
        setupNetworkMonitoring()
        handleIncomingIntent(intent, isNewIntent = false)
    }

    override fun onStart() {
        super.onStart()
        startNotificationSync()
    }

    override fun onResume() {
        super.onResume()
        recordLastAccess()
        startNotificationSync()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent, isNewIntent = true)
    }

    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean {
        KeyboardUtils.handleDispatchTouchEvent(this, ev)
        return super.dispatchTouchEvent(ev)
    }

    override fun onDestroy() {
        super.onDestroy()
        connectivityManager?.let { cm ->
            networkCallback?.let { cb ->
                runCatching { cm.unregisterNetworkCallback(cb) }
            }
        }
        notificationRepository.stopRealtimeSync()
        unreadBadgeDisposable?.dispose()
        lastAccessDisposable?.dispose()
    }

    private fun onUserSessionActivated() {
        checkNotificationPermission()
        recordLastAccess()
        startNotificationSync()
    }

    private fun resolveAuthAction(intent: Intent?): String {
        return when (intent?.getStringExtra(EXTRA_ACTION)?.uppercase()) {
            ACTION_LOGIN -> AppRootRoute.Auth.ACTION_LOGIN
            ACTION_REGISTER -> AppRootRoute.Auth.ACTION_REGISTER
            ACTION_SELECT_UNIVERSITY -> AppRootRoute.Auth.ACTION_SELECT_UNIVERSITY
            else -> AppRootRoute.Auth.ACTION_SPLASH
        }
    }

    private fun handleIncomingIntent(intent: Intent?, isNewIntent: Boolean) {
        if (intent == null) return

        // 1. Hành động Auth từ Intent mới (nếu có)
        if (isNewIntent) {
            val action = intent.getStringExtra(EXTRA_ACTION)?.uppercase()
            if (!action.isNullOrBlank()) {
                intent.removeExtra(EXTRA_ACTION)
                pendingRootCommandState.value = RootNavCommand.OpenAuth(action)
            }
        }

        // 2. Link xác thực / đăng nhập Email Firebase
        handleEmailLinkIntent(intent)

        // 3. Click từ Push Notification FCM
        handleNotificationClick(intent)

        // 4. Vị trí truyền qua Intent (nếu có)
        val lat = intent.getDoubleExtra("latitude", intent.getDoubleExtra("lat", 0.0))
        val lng = intent.getDoubleExtra("longitude", intent.getDoubleExtra("lng", 0.0))
        val address = intent.getStringExtra("address")
        if (lat != 0.0 && lng != 0.0) {
            locationViewModel.setLocation(LatLng(lat, lng), address)
        }
    }

    private fun handleEmailLinkIntent(intent: Intent) {
        val data = intent.data ?: return
        val emailLink = data.toString()
        val auth = firebaseAuth ?: return

        val mode = data.getQueryParameter("mode")
        val oobCode = data.getQueryParameter("oobCode")

        if ("verifyEmail" == mode && !oobCode.isNullOrEmpty()) {
            Log.d(TAG, "Đang xử lý xác thực email qua ActionCode")
            auth.applyActionCode(oobCode)
                .addOnSuccessListener {
                    Toast.makeText(this, "Xác thực email thành công!", Toast.LENGTH_SHORT).show()
                    val fbUser = auth.currentUser
                    if (fbUser != null) {
                        fbUser.reload().addOnCompleteListener {
                            notifyEmailVerifiedToCurrentFlow()
                        }
                    } else {
                        notifyEmailVerifiedToCurrentFlow()
                    }
                }
                .addOnFailureListener { e ->
                    Log.e(TAG, "Lỗi xác thực email", e)
                    Toast.makeText(
                        this,
                        "Xác thực email thất bại hoặc liên kết đã hết hạn: ${e.localizedMessage}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            return
        }

        if (auth.isSignInWithEmailLink(emailLink)) {
            val prefs = getSharedPreferences("auth_prefs", MODE_PRIVATE)
            val email = prefs.getString("pending_email", "").orEmpty()
            if (email.isNotEmpty()) {
                auth.signInWithEmailLink(email, emailLink)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show()
                        pendingRootCommandState.value = RootNavCommand.OpenRole(User.Role.STUDENT)
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Lỗi: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                    }
            } else {
                Toast.makeText(this, "Vui lòng nhập lại email để xác nhận", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun notifyEmailVerifiedToCurrentFlow() {
        runCatching {
            if (profileSetupViewModel.user != null) {
                profileSetupViewModel.goTo(ProfileSetupViewModel.Step.PERSONAL_INFO)
            }
        }
    }

    private fun handleNotificationClick(intent: Intent) {
        val type = intent.getStringExtra(NotificationHelper.EXTRA_NOTIFICATION_TYPE)
        var refId = intent.getStringExtra(NotificationHelper.EXTRA_REF_ID)
        if (refId.isNullOrEmpty()) {
            refId = intent.getStringExtra(NotificationHelper.EXTRA_FROM_USER_ID)
        }
        if (refId.isNullOrEmpty()) return

        intent.removeExtra(NotificationHelper.EXTRA_NOTIFICATION_TYPE)
        intent.removeExtra(NotificationHelper.EXTRA_REF_ID)
        intent.removeExtra(NotificationHelper.EXTRA_FROM_USER_ID)
        intent.removeExtra(NotificationHelper.EXTRA_ACTION_TYPE)

        pendingDeepLinkState.value = when {
            type != null && (type.contains("CHAT") || type.contains("MESSAGE")) -> {
                StudentDeepLink.Chat(userId = refId, userName = "Trò chuyện")
            }
            type != null && (type.contains("GROUP") || type.contains("SQUAD")) -> {
                StudentDeepLink.Squad(squadId = refId)
            }
            else -> {
                StudentDeepLink.PublicUserProfile(userId = refId)
            }
        }
    }

    private fun checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                fcmTokenManager.syncCurrentToken()
            }
        } else {
            fcmTokenManager.syncCurrentToken()
        }
    }

    private fun startNotificationSync() {
        var uid = userRepository.getCurrentUserId()
        if (uid.isNullOrBlank()) {
            uid = userRepository.getCurrentUser()?.userId
        }
        if (uid.isNullOrBlank()) {
            uid = FirebaseAuth.getInstance().currentUser?.uid
        }
        if (!uid.isNullOrBlank()) {
            notificationRepository.startRealtimeSync(uid)
            observeUnreadBadge(uid)
        }
    }

    private fun observeUnreadBadge(userId: String) {
        unreadBadgeDisposable?.dispose()
        unreadBadgeDisposable = notificationRepository.observeUnreadCount(userId)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(
                { count -> unreadCountState.intValue = (count ?: 0).coerceAtLeast(0) },
                { error -> Log.w(TAG, "Error observing unread badge count", error) }
            )
    }

    private fun recordLastAccess() {
        val userId = userRepository.getCurrentUserId()
        if (userId.isNullOrBlank()) return
        lastAccessDisposable?.dispose()
        lastAccessDisposable = userRepository.recordLastAccess(userId)
            .subscribeOn(Schedulers.io())
            .subscribe(
                {},
                { error -> Log.w(TAG, "Could not update last user access", error) }
            )
    }

    private fun setupNetworkMonitoring() {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return
        connectivityManager = cm
        isOfflineState.value = !checkHasInternet(cm)

        val networkRequest = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                runOnUiThread { isOfflineState.value = false }
            }

            override fun onLost(network: Network) {
                runOnUiThread { isOfflineState.value = !checkHasInternet(cm) }
            }
        }
        networkCallback = callback

        runCatching { cm.registerNetworkCallback(networkRequest, callback) }
    }

    private fun checkHasInternet(cm: ConnectivityManager): Boolean {
        val activeNetwork = cm.activeNetwork ?: return false
        val capabilities = cm.getNetworkCapabilities(activeNetwork) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun openAIAssistant() {
        if (supportFragmentManager.isStateSaved) return
        AIAssistantBottomSheet().show(supportFragmentManager, "AIAssistantBottomSheet")
    }

    private fun openPostCommentSheet(post: Post) {
        if (supportFragmentManager.isStateSaved) return
        CommentBottomSheet.newInstance(post).show(supportFragmentManager, "comments")
    }

    private fun openReviewCommentSheet(review: Review) {
        if (supportFragmentManager.isStateSaved) return
        ReviewCommentBottomSheet.newInstance(review)
            .show(supportFragmentManager, "ReviewCommentBottomSheet")
    }

    companion object {
        private const val TAG = "MainActivity"
        const val EXTRA_ACTION = "ACTION"
        const val ACTION_LOGIN = "LOGIN"
        const val ACTION_REGISTER = "REGISTER"
        const val ACTION_SELECT_UNIVERSITY = "SELECT_UNIVERSITY"

        @JvmStatic
        fun createLoginIntent(context: Context): Intent =
            Intent(context, MainActivity::class.java).apply {
                putExtra(EXTRA_ACTION, ACTION_LOGIN)
            }

        @JvmStatic
        fun createRegisterIntent(context: Context): Intent =
            Intent(context, MainActivity::class.java).apply {
                putExtra(EXTRA_ACTION, ACTION_REGISTER)
            }

        @JvmStatic
        fun createSelectUniversityIntent(context: Context): Intent =
            Intent(context, MainActivity::class.java).apply {
                putExtra(EXTRA_ACTION, ACTION_SELECT_UNIVERSITY)
            }
    }
}
