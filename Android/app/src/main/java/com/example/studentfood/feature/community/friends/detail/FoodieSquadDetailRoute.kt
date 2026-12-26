package com.example.studentfood.feature.community.friends.detail

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.asFlow
import com.example.studentfood.feature.community.friends.FoodieSquad

/**
 * Stateful Compose Route cho màn hình Chi tiết Hội nhóm Ẩm thực.
 */
@Composable
fun FoodieSquadDetailRoute(
    viewModel: FoodieSquadDetailViewModel,
    squadId: String,
    onBack: () -> Unit,
    onOpenSquadChat: (squadId: String, squadName: String, squadEmoji: String, memberCount: Int) -> Unit,
    onOpenPlaceDetail: (placeId: String) -> Unit,
    onOpenUserProfile: (userId: String) -> Unit
) {
    val context = LocalContext.current

    val squad by remember(viewModel) { viewModel.getSquadLiveData().asFlow() }
        .collectAsState(initial = viewModel.getSquadLiveData().value)
    val meetupsRaw by remember(viewModel) { viewModel.getMeetupsLiveData().asFlow() }
        .collectAsState(initial = viewModel.getMeetupsLiveData().value)
    val topPlacesRaw by remember(viewModel) { viewModel.getTopPlacesLiveData().asFlow() }
        .collectAsState(initial = viewModel.getTopPlacesLiveData().value)
    val membersRaw by remember(viewModel) { viewModel.getMembersLiveData().asFlow() }
        .collectAsState(initial = viewModel.getMembersLiveData().value)
    val isLoading by remember(viewModel) { viewModel.getIsLoadingLiveData().asFlow() }
        .collectAsState(initial = false)

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showCreateMeetup by remember { mutableStateOf(false) }

    LaunchedEffect(squadId) {
        viewModel.loadSquad(squadId)
    }

    FoodieSquadDetailScreen(
        squad = squad,
        selectedTab = selectedTab,
        meetups = meetupsRaw.orEmpty(),
        topPlaces = topPlacesRaw?.filterNotNull().orEmpty(),
        members = membersRaw?.filterNotNull().orEmpty(),
        currentUserId = viewModel.currentUserId,
        isLoading = isLoading == true,
        onBack = onBack,
        onRefresh = { viewModel.refresh() },
        onSelectTab = { selectedTab = it },
        onToggleJoinSquad = { viewModel.toggleJoinSquad() },
        onOpenSquadChat = {
            val s: FoodieSquad? = squad
            onOpenSquadChat(
                squadId,
                s?.name?.takeIf { it.isNotBlank() } ?: "Hội nhóm ẩm thực",
                s?.emoji?.takeIf { it.isNotBlank() } ?: "🍢",
                s?.memberCount ?: 1
            )
        },
        onOpenCreateMeetup = { showCreateMeetup = true },
        onToggleJoinMeetup = { viewModel.toggleJoinMeetup(it) },
        onPlaceClick = { place ->
            val pid = place.placeId
            if (!pid.isNullOrBlank()) onOpenPlaceDetail(pid)
        },
        onMemberClick = { member ->
            val uid = member.userId
            if (!uid.isNullOrBlank()) onOpenUserProfile(uid)
        },
        onToggleFollowMember = { viewModel.toggleFollowMember(it) }
    )

    if (showCreateMeetup) {
        CreateMeetupSheet(
            onDismiss = { showCreateMeetup = false },
            onSubmit = { title, place, time, targetMembers ->
                viewModel.createMeetup(title, place, time, targetMembers)
                Toast.makeText(context, "Đã đăng kèo đi ăn mới!", Toast.LENGTH_SHORT).show()
            }
        )
    }
}
