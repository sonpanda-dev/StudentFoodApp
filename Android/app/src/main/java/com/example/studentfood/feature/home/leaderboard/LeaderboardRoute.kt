package com.example.studentfood.feature.home.leaderboard

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.studentfood.domain.model.community.PostLeaderboard
import com.example.studentfood.domain.model.place.ReviewLeaderboard

@Composable
fun LeaderboardRoute(
    viewModel: LeaderboardViewModel,
    onBack: () -> Unit,
    onReviewComment: (ReviewLeaderboard) -> Unit,
    onPostComment: (PostLeaderboard) -> Unit,
    onShareText: (String) -> Unit,
    onUserClick: (String) -> Unit,
    onPlaceClick: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadLeaderboard()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LeaderboardScreen(
        uiState = uiState,
        onBack = onBack,
        onRefresh = viewModel::loadLeaderboard,
        onUniversityFilterSelected = viewModel::selectUniversityFilter,
        onReviewLike = viewModel::toggleReviewLike,
        onReviewSave = viewModel::toggleReviewSave,
        onReviewShare = { item ->
            viewModel.onReviewShare(item)
            onShareText("${item.getReviewerName()} chia sẻ review: ${item.displayTitle}\n${item.reviewContent.orEmpty()}")
        },
        onReviewComment = onReviewComment,
        onPostLike = viewModel::togglePostLike,
        onPostSave = viewModel::togglePostSave,
        onPostShare = { item ->
            viewModel.onPostShare(item)
            onShareText("${item.authorName} chia sẻ bài viết: ${item.displayTitle}\n${item.contentSnippet.orEmpty()}")
        },
        onPostComment = onPostComment,
        onUserClick = onUserClick,
        onPlaceClick = onPlaceClick
    )
}
