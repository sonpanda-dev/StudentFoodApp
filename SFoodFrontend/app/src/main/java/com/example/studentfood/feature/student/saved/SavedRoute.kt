package com.example.studentfood.feature.student.saved

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.studentfood.domain.model.common.Image
import com.example.studentfood.domain.model.community.Post
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.domain.model.place.Review

/**
 * Stateful Compose Route cho màn hình Đã lưu.
 */
@Composable
fun SavedRoute(
    viewModel: SavedViewModel,
    initialFilterKey: String?,
    onNavigateToPlaceDetail: (placeId: String, place: Place?) -> Unit,
    onNavigateToCommunityPost: (post: Post) -> Unit,
    onOpenImageFull: (imageUrl: String) -> Unit,
    onOpenVideoPlayer: (videoUrl: String) -> Unit,
    onOpenPostComment: (post: Post) -> Unit,
    onOpenReviewComment: (review: Review) -> Unit,
    onShareText: (subject: String, text: String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(initialFilterKey) {
        viewModel.applyInitialFilterIfNeeded(initialFilterKey)
    }

    // Tự động tải lại danh sách mỗi khi quay lại màn hình (tương đương onResume)
    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refresh()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    SavedScreen(
        uiState = uiState,
        onFilterSelected = viewModel::selectFilter,
        onRetry = viewModel::refresh,
        onItemClick = { item ->
            when (item) {
                is SavedItem.PlaceItem -> {
                    val id = item.place.placeId
                    if (!id.isNullOrBlank()) {
                        onNavigateToPlaceDetail(id, item.place)
                    }
                }
                is SavedItem.DealItem -> {
                    val placeId = item.promotion.refId
                    if (!placeId.isNullOrBlank()) {
                        onNavigateToPlaceDetail(placeId, null)
                    }
                }
                is SavedItem.FoodItem -> {
                    val placeId = item.food.placeId
                    if (!placeId.isNullOrBlank()) {
                        onNavigateToPlaceDetail(placeId, null)
                    }
                }
                is SavedItem.ReviewItem -> {
                    val placeId = item.review.targetId
                    if (!placeId.isNullOrBlank()) {
                        onNavigateToPlaceDetail(placeId, null)
                    }
                }
                is SavedItem.PostItem -> onNavigateToCommunityPost(item.post)
                is SavedItem.VideoItem -> onNavigateToCommunityPost(item.post)
            }
        },
        onRequestRemove = viewModel::requestRemove,
        onDismissRemoveDialog = viewModel::dismissRemoveDialog,
        onConfirmRemove = viewModel::confirmRemove,
        onToggleExpand = viewModel::toggleExpand,
        onPostLike = viewModel::togglePostLike,
        onPostComment = { item -> onOpenPostComment(item.post) },
        onPostShare = { item ->
            viewModel.markPostShared(item)
            val post = item.post
            onShareText(
                "Chia sẻ bài viết từ StudentFood",
                "${post.userName} chia sẻ:\n${post.content}\n\n— Từ app StudentFood"
            )
        },
        onPostImageClick = { _, imageUrl, _ ->
            if (imageUrl.isNotBlank()) {
                onOpenImageFull(imageUrl)
            }
        },
        onReviewLike = viewModel::toggleReviewLike,
        onReviewComment = { item -> onOpenReviewComment(item.review) },
        onReviewShare = { item ->
            viewModel.markReviewShared(item)
            val review = item.review
            onShareText(
                "Chia sẻ đánh giá từ StudentFood",
                "${review.authorName} đánh giá:\n${review.reviewText}\n\n— Từ app StudentFood"
            )
        },
        onReviewMediaClick = { image: Image, _ ->
            val mediaUrl = image.getImageValue()?.trim().orEmpty()
            if (mediaUrl.isNotEmpty()) {
                if (image.isVideo) {
                    onOpenVideoPlayer(mediaUrl)
                } else {
                    onOpenImageFull(mediaUrl)
                }
            }
        },
        onDealShare = { item ->
            val deal = item.promotion
            val placeName = deal.placeName?.takeIf { it.isNotBlank() } ?: "quán ăn trên SFood"
            val cond = deal.conditionText?.takeIf { it.isNotBlank() }?.let { "\nĐiều kiện: $it" }.orEmpty()
            onShareText(
                "Chia sẻ ưu đãi từ SFood",
                "Ưu đãi tại $placeName: ${deal.title.orEmpty()}$cond\n\nĐi ăn cùng nhau nhé! — Từ app SFood"
            )
        },
        onDealVoteValid = { item -> viewModel.voteDeal(item, "STILL_VALID") },
        onDealVoteExpired = { item -> viewModel.voteDeal(item, "EXPIRED") }
    )
}
