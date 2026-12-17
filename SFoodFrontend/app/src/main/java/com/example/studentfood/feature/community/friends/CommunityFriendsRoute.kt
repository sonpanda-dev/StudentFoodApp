package com.example.studentfood.feature.community.friends

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.asFlow

/**
 * Stateful Compose Route cho Tab Bạn bè & Hội nhóm.
 */
@Composable
fun CommunityFriendsRoute(
    viewModel: CommunityFriendsViewModel,
    onOpenSquadDetail: (squad: FoodieSquad) -> Unit,
    onOpenChatWithUser: (userId: String, userName: String) -> Unit,
    onOpenUserProfile: (userId: String, reviewCount: Int) -> Unit,
    onOpenPlaceDetail: (placeId: String) -> Unit,
    onOpenFoodBuddyChat: (requestId: String) -> Unit = {}
) {
    val context = LocalContext.current

    val squadsRaw by remember(viewModel) { viewModel.getSquadsLiveData().asFlow() }
        .collectAsState(initial = viewModel.getSquadsLiveData().value)
    val buddiesRaw by remember(viewModel) { viewModel.getFoodBuddyRequestsLiveData().asFlow() }
        .collectAsState(initial = viewModel.getFoodBuddyRequestsLiveData().value)
    val suggestionsRaw by remember(viewModel) { viewModel.getFriendSuggestionsLiveData().asFlow() }
        .collectAsState(initial = viewModel.getFriendSuggestionsLiveData().value)
    val contributorsRaw by remember(viewModel) { viewModel.getTopContributorsLiveData().asFlow() }
        .collectAsState(initial = viewModel.getTopContributorsLiveData().value)
    val activitiesRaw by remember(viewModel) { viewModel.getFriendActivitiesLiveData().asFlow() }
        .collectAsState(initial = viewModel.getFriendActivitiesLiveData().value)
    val isLoading by remember(viewModel) { viewModel.getIsLoadingLiveData().asFlow() }
        .collectAsState(initial = false)
    val interestsState by viewModel.buddyInterestsState.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var showCreateBuddySheet by remember { mutableStateOf(false) }
    var showCreateSquadSheet by remember { mutableStateOf(false) }
    var selectedBuddyId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(viewModel) {
        viewModel.loadFriendsData()
    }

    val foodBuddies = buddiesRaw?.filterNotNull().orEmpty()
    val selectedBuddy = selectedBuddyId?.let { id -> foodBuddies.firstOrNull { it.id == id } }

    LaunchedEffect(selectedBuddyId) {
        selectedBuddyId?.takeIf { it.isNotBlank() }?.let { viewModel.loadBuddyInterests(it) }
    }

    val uni = viewModel.currentUserUniversity?.takeIf { it.isNotBlank() } ?: "UTC"
    val defaultBuddyLoc = "Quanh trường " + if (uni.contains("UTC")) "ĐH GTVT (UTC)" else uni

    CommunityFriendsScreen(
        searchQuery = searchQuery,
        universityLabel = if (uni.contains("UTC")) "ĐH GTVT (UTC)" else uni,
        currentUserId = viewModel.currentUserId,
        foodBuddies = foodBuddies,
        squads = squadsRaw?.filterNotNull().orEmpty(),
        suggestions = suggestionsRaw?.filterNotNull().orEmpty(),
        topContributors = contributorsRaw?.filterNotNull().orEmpty(),
        activities = activitiesRaw?.filterNotNull().orEmpty(),
        isLoading = isLoading == true,
        onSearchQueryChange = { q ->
            searchQuery = q
            viewModel.searchFriends(q)
        },
        onRefresh = { viewModel.loadFriendsData() },
        onOpenCreateFoodBuddy = { showCreateBuddySheet = true },
        onOpenCreateSquad = { showCreateSquadSheet = true },
        onBuddyClick = { buddy ->
            selectedBuddyId = buddy.id
        },
        onBuddyInterestClick = { buddy ->
            if (viewModel.currentUserId.isNotBlank() && buddy.userId == viewModel.currentUserId) {
                selectedBuddyId = buddy.id
            } else {
                viewModel.toggleFoodBuddyInterest(buddy) { msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            }
        },
        onBuddyChatClick = { buddy ->
            val uid = buddy.userId
            if (!uid.isNullOrBlank()) {
                onOpenChatWithUser(uid, buddy.userName ?: "Bạn ăn uống")
            }
        },
        onBuddyGroupChatClick = { buddy ->
            val reqId = buddy.id
            if (!reqId.isNullOrBlank()) {
                onOpenFoodBuddyChat(reqId)
            }
        },
        onSquadClick = onOpenSquadDetail,
        onToggleJoinSquad = { squad ->
            viewModel.toggleJoinSquad(squad)
            val msg = if (!squad.isJoined) "Đã tham gia ${squad.name}" else "Đã rời ${squad.name}"
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        },
        onUserClick = onOpenUserProfile,
        onToggleFollowUser = { user ->
            viewModel.toggleFollowUser(user)
        },
        onActivityPlaceClick = onOpenPlaceDetail,
        onToggleLikeActivity = { activity ->
            viewModel.toggleLikeActivity(activity)
        }
    )

    if (selectedBuddy != null && !selectedBuddy.id.isNullOrBlank()) {
        val reqId = selectedBuddy.id!!
        val isHost = viewModel.currentUserId.isNotBlank() && selectedBuddy.userId == viewModel.currentUserId
        FoodBuddyApprovalSheet(
            buddy = selectedBuddy,
            isHost = isHost,
            interestsState = interestsState,
            onDismiss = { selectedBuddyId = null },
            onApprove = { targetUid ->
                viewModel.respondToBuddyInterest(reqId, targetUid, "ACCEPTED") { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onDecline = { targetUid ->
                viewModel.respondToBuddyInterest(reqId, targetUid, "DECLINED") { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onToggleInterest = {
                viewModel.toggleFoodBuddyInterest(selectedBuddy) { msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    viewModel.loadBuddyInterests(reqId)
                }
            },
            onOpenTempChat = { onOpenFoodBuddyChat(reqId) },
            onUpdateStatus = { nextStatus ->
                viewModel.updateBuddyStatus(reqId, nextStatus) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onOpenUserProfile = { uid ->
                selectedBuddyId = null
                onOpenUserProfile(uid, 0)
            }
        )
    }

    if (showCreateBuddySheet) {
        CreateFoodBuddySheet(
            defaultLocation = defaultBuddyLoc,
            onDismiss = { showCreateBuddySheet = false },
            onSubmit = { mealType, message, location ->
                viewModel.createFoodBuddyRequest(mealType, message, location)
                Toast.makeText(context, "Đã phát tín hiệu tìm bạn đi ăn!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    if (showCreateSquadSheet) {
        CreateSquadSheet(
            onDismiss = { showCreateSquadSheet = false },
            onSubmit = { name, emoji, description ->
                viewModel.createSquad(name, emoji, description)
                Toast.makeText(context, "Đã tạo hội $emoji $name!", Toast.LENGTH_SHORT).show()
            }
        )
    }
}
