package com.example.studentfood.feature.community.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.studentfood.domain.model.community.Post
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.feature.community.CommunityRoute
import com.example.studentfood.feature.community.CommunityViewModel
import com.example.studentfood.feature.community.chat.detail.ChatDetailRoute
import com.example.studentfood.feature.community.chat.detail.ChatDetailViewModel
import com.example.studentfood.feature.community.chat.list.ChatListRoute
import com.example.studentfood.feature.community.chat.list.ChatListViewModel
import com.example.studentfood.feature.community.feed.PostFeedRoute
import com.example.studentfood.feature.community.feed.PostViewModel
import com.example.studentfood.feature.community.feed.create.CreatePostSheet
import com.example.studentfood.feature.community.feed.create.CreatePostViewModel
import com.example.studentfood.feature.community.findComponentActivity
import com.example.studentfood.feature.community.friends.chat.FoodBuddyChatRoute
import com.example.studentfood.feature.community.friends.chat.FoodBuddyChatViewModel
import com.example.studentfood.feature.community.friends.chat.SquadChatRoute
import com.example.studentfood.feature.community.friends.chat.SquadChatViewModel
import com.example.studentfood.feature.community.friends.detail.FoodieSquadDetailRoute
import com.example.studentfood.feature.community.friends.detail.FoodieSquadDetailViewModel
import com.example.studentfood.feature.community.search.CommunitySearchRoute
import com.example.studentfood.feature.community.search.CommunitySearchViewModel

/**
 * Navigation Graph Compose duy nhất cho toàn bộ luồng `feature/community`
 * (Main 5-tab, Search, ChatList, ChatDetail, MyPosts, SquadDetail, SquadChat).
 */
@Composable
fun CommunityNavGraph(
    startDestination: String = CommunityNavRoute.Main.route,
    currentUserId: String,
    currentUserName: String,
    currentUserEmail: String,
    initialTab: Int = 0,
    initialTargetPostId: String? = null,
    initialTargetVideoPostId: String? = null,
    fromSaved: Boolean = false,
    myPostsOnlyArg: Boolean = true,
    initialSquadId: String = "sq_1",
    initialSquadName: String = "Hội nhóm ẩm thực",
    initialSquadEmoji: String = "🍢",
    initialSquadMemberCount: Int = 48,
    onShowBottomNavChanged: (Boolean) -> Unit,
    onExitGraph: () -> Unit,
    onReturnToSaved: () -> Unit,
    onOpenLogin: () -> Unit,
    onOpenSelectUniversity: () -> Unit,
    onOpenSavedPosts: () -> Unit,
    onOpenSavedVideos: () -> Unit,
    onOpenMyReviews: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenComment: (Post) -> Unit,
    onSharePost: (Post) -> Unit,
    onOpenUserProfile: (userId: String, reviewCount: Int) -> Unit,
    onOpenPlaceDetail: (place: Place?, placeId: String, refLat: Double, refLng: Double) -> Unit,
    onOpenImageFull: (imageUrl: String) -> Unit,
    onOpenVideoPlayer: (videoUrl: String) -> Unit,
    onShareText: (String) -> Unit
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val hiltFactory = remember(context) {
        context.findComponentActivity().defaultViewModelProviderFactory
    }

    val currentEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentEntry?.destination?.route

    // Ẩn bottom nav khi đang ở màn hình con (Search, Chat, MyPosts, SquadDetail, SquadChat)
    LaunchedEffect(currentRoute) {
        if (currentRoute != null && currentRoute != CommunityNavRoute.Main.route) {
            onShowBottomNavChanged(false)
        }
    }

    fun popOrExit() {
        if (!navController.popBackStack()) {
            onExitGraph()
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // 1. COMMUNITY MAIN (5 Tabs + Drawer)
        composable(route = CommunityNavRoute.Main.route) { entry ->
            val communityVm: CommunityViewModel = viewModel(
                viewModelStoreOwner = entry,
                factory = hiltFactory
            )
            CommunityRoute(
                communityViewModel = communityVm,
                userName = currentUserName,
                userEmail = currentUserEmail,
                initialTab = initialTab,
                initialTargetPostId = initialTargetPostId,
                initialTargetVideoPostId = initialTargetVideoPostId,
                fromSaved = fromSaved,
                onShowBottomNavChanged = onShowBottomNavChanged,
                onReturnToSaved = onReturnToSaved,
                onOpenLogin = onOpenLogin,
                onOpenSelectUniversity = onOpenSelectUniversity,
                onOpenSearch = { navController.navigate(CommunityNavRoute.Search.route) },
                onOpenChatList = { navController.navigate(CommunityNavRoute.ChatList.route) },
                onOpenChatDetail = { uid, name ->
                    navController.navigate(CommunityNavRoute.ChatDetail.createRoute(uid, name))
                },
                onOpenMyPosts = { navController.navigate(CommunityNavRoute.MyPosts.route) },
                onOpenSavedPosts = onOpenSavedPosts,
                onOpenSavedVideos = onOpenSavedVideos,
                onOpenMyReviews = onOpenMyReviews,
                onOpenSettings = onOpenSettings,
                onOpenSquadDetail = { squad ->
                    val sid = squad.id ?: "sq_1"
                    navController.navigate(CommunityNavRoute.SquadDetail.createRoute(sid))
                },
                onOpenComment = onOpenComment,
                onSharePost = onSharePost,
                onOpenUserProfile = onOpenUserProfile,
                onOpenPlaceDetail = onOpenPlaceDetail,
                onOpenImageFull = onOpenImageFull,
                onOpenVideoPlayer = onOpenVideoPlayer,
                onShareText = onShareText,
                onOpenFoodBuddyChat = { requestId ->
                    navController.navigate(CommunityNavRoute.FoodBuddyChat.createRoute(requestId))
                }
            )
        }

        // 2. COMMUNITY SEARCH
        composable(route = CommunityNavRoute.Search.route) { entry ->
            val searchVm: CommunitySearchViewModel = viewModel(
                viewModelStoreOwner = entry,
                factory = hiltFactory
            )
            CommunitySearchRoute(
                viewModel = searchVm,
                onBack = ::popOrExit,
                onOpenSquadDetail = { squad ->
                    navController.navigate(CommunityNavRoute.SquadDetail.createRoute(squad.id ?: "sq_1"))
                },
                onOpenUserProfile = onOpenUserProfile,
                onOpenComment = onOpenComment,
                onSharePost = onSharePost,
                onOpenImageFull = onOpenImageFull,
                onOpenVideoPlayer = onOpenVideoPlayer
            )
        }

        // 3. CHAT LIST
        composable(route = CommunityNavRoute.ChatList.route) { entry ->
            val chatListVm: ChatListViewModel = viewModel(
                viewModelStoreOwner = entry,
                factory = hiltFactory
            )
            ChatListRoute(
                viewModel = chatListVm,
                currentUserId = currentUserId,
                onBack = ::popOrExit,
                onOpenChatDetail = { uid, name ->
                    navController.navigate(CommunityNavRoute.ChatDetail.createRoute(uid, name))
                }
            )
        }

        // 4. CHAT DETAIL (1-1)
        composable(
            route = CommunityNavRoute.ChatDetail.route,
            arguments = listOf(
                navArgument("userId") { type = NavType.StringType },
                navArgument("userName") {
                    type = NavType.StringType
                    defaultValue = "Trò chuyện"
                }
            )
        ) { entry ->
            val chatDetailVm: ChatDetailViewModel = viewModel(
                viewModelStoreOwner = entry,
                factory = hiltFactory
            )
            val receiverId = entry.arguments?.getString("userId").orEmpty()
            val receiverName = entry.arguments?.getString("userName").orEmpty()
            ChatDetailRoute(
                viewModel = chatDetailVm,
                currentUserId = currentUserId,
                receiverId = receiverId,
                receiverName = receiverName,
                onBack = ::popOrExit
            )
        }

        // 5. MY POSTS / STANDALONE POST FEED
        composable(route = CommunityNavRoute.MyPosts.route) { entry ->
            val postVm: PostViewModel = viewModel(
                viewModelStoreOwner = entry,
                factory = hiltFactory
            )
            var postSheetOpen by remember { mutableStateOf(false) }
            var postToEdit by remember { mutableStateOf<Post?>(null) }

            PostFeedRoute(
                viewModel = postVm,
                myPostsOnly = myPostsOnlyArg,
                showTopBar = true,
                reserveBottomNavSpace = false,
                onBack = ::popOrExit,
                onOpenCreatePost = { edit ->
                    postToEdit = edit
                    postSheetOpen = true
                },
                onOpenComment = onOpenComment,
                onSharePost = onSharePost,
                onOpenUserProfile = { uid -> onOpenUserProfile(uid, 0) },
                onOpenImageFull = onOpenImageFull,
                onOpenVideoPlayer = onOpenVideoPlayer
            )

            if (postSheetOpen) {
                val createVm: CreatePostViewModel = viewModel(
                    key = "my_posts_create_${postToEdit?.postId ?: "new"}",
                    viewModelStoreOwner = entry,
                    factory = hiltFactory
                )
                CreatePostSheet(
                    viewModel = createVm,
                    postToEdit = postToEdit,
                    onDismiss = {
                        postSheetOpen = false
                        postToEdit = null
                    },
                    onPostCreated = {
                        if (myPostsOnlyArg) postVm.loadCurrentUserPosts() else postVm.loadAllPosts()
                    }
                )
            }
        }

        // 6. FOODIE SQUAD DETAIL
        composable(
            route = CommunityNavRoute.SquadDetail.route,
            arguments = listOf(navArgument("squadId") { type = NavType.StringType })
        ) { entry ->
            val squadVm: FoodieSquadDetailViewModel = viewModel(
                viewModelStoreOwner = entry,
                factory = hiltFactory
            )
            val squadId = entry.arguments?.getString("squadId") ?: "sq_1"
            FoodieSquadDetailRoute(
                viewModel = squadVm,
                squadId = squadId,
                onBack = ::popOrExit,
                onOpenSquadChat = { id, name, emoji, memberCount ->
                    navController.navigate(
                        CommunityNavRoute.SquadChat.createRoute(id, name, emoji, memberCount)
                    )
                },
                onOpenPlaceDetail = { pid -> onOpenPlaceDetail(null, pid, 0.0, 0.0) },
                onOpenUserProfile = { uid -> onOpenUserProfile(uid, 0) }
            )
        }

        // 7. SQUAD CHAT
        composable(
            route = CommunityNavRoute.SquadChat.route,
            arguments = listOf(
                navArgument("squadId") {
                    type = NavType.StringType
                    defaultValue = initialSquadId
                },
                navArgument("squadName") {
                    type = NavType.StringType
                    defaultValue = initialSquadName
                },
                navArgument("squadEmoji") {
                    type = NavType.StringType
                    defaultValue = initialSquadEmoji
                },
                navArgument("memberCount") {
                    type = NavType.IntType
                    defaultValue = initialSquadMemberCount
                }
            )
        ) { entry ->
            val squadChatVm: SquadChatViewModel = viewModel(
                viewModelStoreOwner = entry,
                factory = hiltFactory
            )
            SquadChatRoute(
                viewModel = squadChatVm,
                squadId = entry.arguments?.getString("squadId") ?: initialSquadId,
                squadName = entry.arguments?.getString("squadName") ?: initialSquadName,
                squadEmoji = entry.arguments?.getString("squadEmoji") ?: initialSquadEmoji,
                memberCount = entry.arguments?.getInt("memberCount") ?: initialSquadMemberCount,
                onBack = ::popOrExit
            )
        }

        // 8. FOOD BUDDY TEMPORARY GROUP CHAT
        composable(
            route = CommunityNavRoute.FoodBuddyChat.route,
            arguments = listOf(navArgument("requestId") { type = NavType.StringType })
        ) { entry ->
            val buddyChatVm: FoodBuddyChatViewModel = viewModel(
                viewModelStoreOwner = entry,
                factory = hiltFactory
            )
            val requestId = entry.arguments?.getString("requestId").orEmpty()
            FoodBuddyChatRoute(
                viewModel = buddyChatVm,
                requestId = requestId,
                onBack = ::popOrExit
            )
        }
    }
}
