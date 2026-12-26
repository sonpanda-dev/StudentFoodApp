package com.example.studentfood.feature.community

import android.content.Context
import android.content.ContextWrapper
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asFlow
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.studentfood.domain.model.community.Post
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.domain.model.user.University
import com.example.studentfood.feature.community.feed.PostFeedRoute
import com.example.studentfood.feature.community.feed.PostViewModel
import com.example.studentfood.feature.community.feed.create.CreatePostSheet
import com.example.studentfood.feature.community.feed.create.CreatePostViewModel
import com.example.studentfood.feature.community.friends.CommunityFriendsRoute
import com.example.studentfood.feature.community.friends.CommunityFriendsViewModel
import com.example.studentfood.feature.community.friends.FoodieSquad
import com.example.studentfood.feature.community.group.GroupFeedRoute
import com.example.studentfood.feature.community.group.UniversityGroupViewModel
import com.example.studentfood.feature.community.nearby.UniversityNearbyRoute
import com.example.studentfood.feature.community.nearby.UniversityNearbyViewModel
import com.example.studentfood.feature.community.video.VideoFeedRoute
import com.example.studentfood.feature.community.video.VideoViewModel
import com.example.studentfood.feature.community.video.create.CreateVideoSheet
import com.example.studentfood.feature.community.video.create.CreateVideoViewModel
import com.example.studentfood.feature.owner.community.OwnerCommunityReviewsRoute
import com.example.studentfood.feature.owner.community.OwnerCommunityReviewsViewModel
import kotlinx.coroutines.launch

private data class CreatePostRequest(
    val postToEdit: Post? = null,
    val university: University? = null
)

/**
 * Stateful Compose Route cho màn hình chính Cộng đồng (5 tab cho Student; 3 tab tinh gọn cho Owner).
 */
@Composable
fun CommunityRoute(
    communityViewModel: CommunityViewModel,
    userName: String,
    userEmail: String,
    visibleTabs: List<CommunityTab> = CommunityTab.STUDENT_TABS,
    isOwnerMode: Boolean = false,
    initialTab: Int = 0,
    initialTargetPostId: String? = null,
    initialTargetVideoPostId: String? = null,
    fromSaved: Boolean = false,
    onShowBottomNavChanged: (Boolean) -> Unit,
    onReturnToSaved: () -> Unit,
    onOpenLogin: () -> Unit,
    onOpenSelectUniversity: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenChatList: () -> Unit,
    onOpenChatDetail: (userId: String, userName: String) -> Unit,
    onOpenMyPosts: () -> Unit,
    onOpenSavedPosts: () -> Unit,
    onOpenSavedVideos: () -> Unit,
    onOpenMyReviews: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSquadDetail: (FoodieSquad) -> Unit,
    onOpenComment: (Post) -> Unit,
    onSharePost: (Post) -> Unit,
    onOpenUserProfile: (userId: String, reviewCount: Int) -> Unit,
    onOpenPlaceDetail: (place: Place?, placeId: String, refLat: Double, refLng: Double) -> Unit,
    onOpenImageFull: (imageUrl: String) -> Unit,
    onOpenVideoPlayer: (videoUrl: String) -> Unit,
    onShareText: (String) -> Unit,
    onGoToManagePlace: () -> Unit = {},
    onOpenFoodBuddyChat: (requestId: String) -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val storeOwner = checkNotNull(LocalViewModelStoreOwner.current)
    val hiltFactory: ViewModelProvider.Factory = remember(context) {
        context.findComponentActivity().defaultViewModelProviderFactory
    }
    val scope = rememberCoroutineScope()

    val postViewModel: PostViewModel = viewModel(viewModelStoreOwner = storeOwner, factory = hiltFactory)
    val videoViewModel: VideoViewModel = viewModel(viewModelStoreOwner = storeOwner, factory = hiltFactory)
    val groupViewModel: UniversityGroupViewModel? = if (CommunityTab.GROUP in visibleTabs) {
        viewModel(viewModelStoreOwner = storeOwner, factory = hiltFactory)
    } else null
    val nearbyViewModel: UniversityNearbyViewModel? = if (CommunityTab.NEARBY in visibleTabs) {
        viewModel(viewModelStoreOwner = storeOwner, factory = hiltFactory)
    } else null
    val friendsViewModel: CommunityFriendsViewModel? = if (CommunityTab.FRIENDS in visibleTabs) {
        viewModel(viewModelStoreOwner = storeOwner, factory = hiltFactory)
    } else null
    val ownerReviewsViewModel: OwnerCommunityReviewsViewModel? = if (CommunityTab.OWNER_REVIEWS in visibleTabs) {
        viewModel(viewModelStoreOwner = storeOwner, factory = hiltFactory)
    } else null

    val isLoggedIn by remember(communityViewModel) { communityViewModel.getIsLoggedIn().asFlow() }
        .collectAsState(initial = communityViewModel.getIsLoggedIn().value != false)
    val userAvatar by remember(communityViewModel) { communityViewModel.userAvatarLiveData.asFlow() }
        .collectAsState(initial = communityViewModel.userAvatarLiveData.value)
    val locationFilter by remember(communityViewModel) { communityViewModel.locationFilterLiveData.asFlow() }
        .collectAsState(initial = communityViewModel.currentLocation)
    val targetVideoFromVm by remember(communityViewModel) { communityViewModel.getTargetVideoPostId().asFlow() }
        .collectAsState(initial = null)

    val safeInitialTab = initialTab.coerceIn(0, (visibleTabs.size - 1).coerceAtLeast(0))
    val pagerState = rememberPagerState(initialPage = safeInitialTab) { visibleTabs.size }
    val drawerState = rememberDrawerState(DrawerValue.Closed)

    var showLocationDialog by remember { mutableStateOf(false) }
    var createPostRequest by remember { mutableStateOf<CreatePostRequest?>(null) }
    var showCreateVideoSheet by remember { mutableStateOf(false) }
    var pendingPostId by remember(initialTargetPostId) { mutableStateOf(initialTargetPostId) }
    var pendingVideoPostId by remember(initialTargetVideoPostId) { mutableStateOf(initialTargetVideoPostId) }
    var pendingReturnToSaved by remember(fromSaved) { mutableStateOf(fromSaved) }

    // Làm mới trạng thái đăng nhập mỗi lần quay lại
    DisposableEffect(lifecycleOwner, communityViewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                communityViewModel.refreshLoginStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Ẩn/hiện BottomNavigation của Activity host: luôn hiện ở chế độ khách, Tab Feed, hoặc Tab Khách hàng của Owner
    LaunchedEffect(pagerState.currentPage, isLoggedIn, visibleTabs) {
        val currentTab = visibleTabs.getOrElse(pagerState.currentPage) { visibleTabs.first() }
        communityViewModel.onTabSelected(pagerState.currentPage)
        onShowBottomNavChanged(
            isLoggedIn == false || currentTab == CommunityTab.FEED || currentTab == CommunityTab.OWNER_REVIEWS
        )
    }

    // Mở video được yêu cầu từ ViewModel
    LaunchedEffect(targetVideoFromVm) {
        val target = targetVideoFromVm?.takeIf { it.isNotBlank() } ?: return@LaunchedEffect
        val videoPageIndex = visibleTabs.indexOf(CommunityTab.VIDEO)
        if (videoPageIndex >= 0) {
            pendingVideoPostId = target
            pagerState.animateScrollToPage(videoPageIndex)
        }
        communityViewModel.clearTargetVideoPostId()
    }

    // Nút Back: đóng Drawer -> trả về Saved (nếu đi từ Saved) -> quay về Tab 0
    val interceptBack = drawerState.isOpen || pendingReturnToSaved || pagerState.currentPage != 0
    BackHandler(enabled = interceptBack) {
        when {
            drawerState.isOpen -> scope.launch { drawerState.close() }
            pendingReturnToSaved -> {
                pendingReturnToSaved = false
                onReturnToSaved()
            }
            pagerState.currentPage != 0 -> {
                scope.launch { pagerState.animateScrollToPage(0) }
            }
        }
    }

    CommunityScreen(
        uiState = CommunityUiState(
            isLoggedIn = isLoggedIn != false,
            userName = userName.takeIf { it.isNotBlank() } ?: if (isOwnerMode) "Chủ quán" else "Sinh viên",
            userEmail = userEmail,
            userAvatarUrl = userAvatar,
            selectedLocationFilter = locationFilter.orEmpty(),
            showLocationDialog = showLocationDialog
        ),
        pagerState = pagerState,
        drawerState = drawerState,
        visibleTabs = visibleTabs,
        isOwnerMode = isOwnerMode,
        onLoginClick = onOpenLogin,
        onSearchClick = onOpenSearch,
        onChatListClick = onOpenChatList,
        onTabClick = { tab ->
            val targetIdx = visibleTabs.indexOf(tab)
            if (targetIdx >= 0) {
                scope.launch { pagerState.animateScrollToPage(targetIdx) }
            }
        },
        onDrawerAction = { action ->
            when (action) {
                CommunityDrawerAction.MY_POSTS -> onOpenMyPosts()
                CommunityDrawerAction.SAVED_POSTS -> onOpenSavedPosts()
                CommunityDrawerAction.SAVED_VIDEOS -> onOpenSavedVideos()
                CommunityDrawerAction.FILTER_LOCATION -> showLocationDialog = true
                CommunityDrawerAction.MY_REVIEWS -> {
                    val ownerReviewsIdx = visibleTabs.indexOf(CommunityTab.OWNER_REVIEWS)
                    if (isOwnerMode && ownerReviewsIdx >= 0) {
                        scope.launch { pagerState.animateScrollToPage(ownerReviewsIdx) }
                    } else {
                        onOpenMyReviews()
                    }
                }
                CommunityDrawerAction.SETTINGS -> onOpenSettings()
            }
        },
        onLocationFilterSelected = { location ->
            showLocationDialog = false
            communityViewModel.filterByLocation(location)
        },
        onDismissLocationDialog = { showLocationDialog = false }
    ) { tab ->
        when (tab) {
            CommunityTab.FEED -> PostFeedRoute(
                viewModel = postViewModel,
                myPostsOnly = false,
                locationFilter = locationFilter.orEmpty(),
                targetPostId = pendingPostId,
                onConsumeTargetPostId = { pendingPostId = null },
                showTopBar = false,
                reserveBottomNavSpace = true,
                onOpenCreatePost = { editPost ->
                    createPostRequest = CreatePostRequest(postToEdit = editPost)
                },
                onOpenCreateVideo = { showCreateVideoSheet = true },
                onOpenComment = onOpenComment,
                onSharePost = onSharePost,
                onOpenUserProfile = { uid -> onOpenUserProfile(uid, 0) },
                onOpenImageFull = onOpenImageFull,
                onOpenVideoPlayer = onOpenVideoPlayer
            )

            CommunityTab.VIDEO -> {
                val videoPageIdx = visibleTabs.indexOf(CommunityTab.VIDEO)
                VideoFeedRoute(
                    viewModel = videoViewModel,
                    isActiveTab = pagerState.currentPage == videoPageIdx,
                    targetVideoPostId = pendingVideoPostId,
                    onConsumeTargetVideoPostId = { pendingVideoPostId = null },
                    onOpenCreateVideo = { showCreateVideoSheet = true },
                    onOpenComment = onOpenComment,
                    onShareExternal = onSharePost,
                    onOpenUserProfile = { uid -> onOpenUserProfile(uid, 0) }
                )
            }

            CommunityTab.GROUP -> groupViewModel?.let { vm ->
                GroupFeedRoute(
                    viewModel = vm,
                    onSelectUniversityClick = onOpenSelectUniversity,
                    onOpenCreatePostForUniversity = { uni ->
                        createPostRequest = CreatePostRequest(university = uni)
                    },
                    onOpenComment = onOpenComment,
                    onSharePost = onSharePost,
                    onOpenUserProfile = { uid -> onOpenUserProfile(uid, 0) },
                    onOpenImageFull = onOpenImageFull,
                    onOpenVideoPlayer = onOpenVideoPlayer
                )
            }

            CommunityTab.NEARBY -> nearbyViewModel?.let { vm ->
                UniversityNearbyRoute(
                    viewModel = vm,
                    onSelectUniversityClick = onOpenSelectUniversity,
                    onNavigateToPlaceDetail = { place, lat, lng ->
                        onOpenPlaceDetail(place, place.placeId.orEmpty(), lat, lng)
                    },
                    onSharePlace = onShareText
                )
            }

            CommunityTab.FRIENDS -> friendsViewModel?.let { vm ->
                CommunityFriendsRoute(
                    viewModel = vm,
                    onOpenSquadDetail = onOpenSquadDetail,
                    onOpenChatWithUser = onOpenChatDetail,
                    onOpenUserProfile = onOpenUserProfile,
                    onOpenPlaceDetail = { pid -> onOpenPlaceDetail(null, pid, 0.0, 0.0) },
                    onOpenFoodBuddyChat = onOpenFoodBuddyChat
                )
            }

            CommunityTab.OWNER_REVIEWS -> ownerReviewsViewModel?.let { vm ->
                OwnerCommunityReviewsRoute(
                    viewModel = vm,
                    onOpenCreatePost = { createPostRequest = CreatePostRequest() },
                    onOpenCreateVideo = { showCreateVideoSheet = true },
                    onOpenPlaceDetail = { pid -> onOpenPlaceDetail(null, pid, 0.0, 0.0) },
                    onOpenUserProfile = { uid -> onOpenUserProfile(uid, 0) },
                    onOpenChatWithUser = onOpenChatDetail,
                    onOpenImageFull = onOpenImageFull,
                    onGoToManagePlace = onGoToManagePlace
                )
            }
        }
    }

    // BottomSheet Tạo / Chỉnh sửa bài viết
    val currentPostReq = createPostRequest
    if (currentPostReq != null) {
        val createPostVm: CreatePostViewModel = viewModel(
            key = "create_post_${currentPostReq.postToEdit?.postId ?: currentPostReq.university?.id ?: "new"}",
            viewModelStoreOwner = storeOwner,
            factory = hiltFactory
        )
        CreatePostSheet(
            viewModel = createPostVm,
            targetUniversityId = currentPostReq.university?.id,
            targetUniversityName = currentPostReq.university?.name,
            targetUniversityShortName = currentPostReq.university?.shortName,
            postToEdit = currentPostReq.postToEdit,
            onDismiss = { createPostRequest = null },
            onPostCreated = {
                if (currentPostReq.university != null) {
                    groupViewModel?.loadUniversityPosts()
                } else {
                    postViewModel.loadAllPosts()
                }
            }
        )
    }

    // BottomSheet Đăng video ngắn
    if (showCreateVideoSheet) {
        val createVideoVm: CreateVideoViewModel = viewModel(
            key = "create_video_sheet",
            viewModelStoreOwner = storeOwner,
            factory = hiltFactory
        )
        CreateVideoSheet(
            viewModel = createVideoVm,
            onDismiss = { showCreateVideoSheet = false },
            onVideoCreated = { post ->
                videoViewModel.addVideo(post, 0)
                pendingVideoPostId = post.postId
                val videoIdx = visibleTabs.indexOf(CommunityTab.VIDEO)
                if (videoIdx >= 0) {
                    scope.launch { pagerState.animateScrollToPage(videoIdx) }
                }
            }
        )
    }
}

internal tailrec fun Context.findComponentActivity(): ComponentActivity = when (this) {
    is ComponentActivity -> this
    is ContextWrapper -> baseContext.findComponentActivity()
    else -> error("Không tìm thấy ComponentActivity từ Context: $this")
}
