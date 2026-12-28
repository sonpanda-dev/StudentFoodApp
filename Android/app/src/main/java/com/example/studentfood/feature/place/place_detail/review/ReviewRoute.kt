package com.example.studentfood.feature.place.place_detail.review

import android.content.Intent
import android.net.Uri
import android.os.SystemClock
import android.widget.Toast
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.asFlow
import com.example.studentfood.core.common.InteractionSyncManager
import com.example.studentfood.data.remote.api.TagApiService
import com.example.studentfood.domain.model.common.Image
import com.example.studentfood.domain.model.common.Tag
import com.example.studentfood.domain.model.place.Review
import com.example.studentfood.domain.repository.common.FavoriteRepository
import com.example.studentfood.domain.repository.review.ReviewRepository
import com.example.studentfood.domain.repository.user.UserRepository
import com.example.studentfood.navigation.LocalAppRootActions
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers
import io.reactivex.rxjava3.disposables.CompositeDisposable
import io.reactivex.rxjava3.schedulers.Schedulers
import java.util.Locale

data class ReviewCommentEvent(
    val reviewId: String,
    val ownerReply: String?,
    val timestamp: Long = System.currentTimeMillis()
)

private val DEFAULT_REVIEW_TAGS = listOf(
    Tag("Ngon", "FOOD"),
    Tag("Giá sinh viên", "PRICE"),
    Tag("Khẩu phần đầy", "FOOD"),
    Tag("Sạch sẽ", "SPACE"),
    Tag("Phục vụ nhanh", "SERVICE"),
    Tag("Chỗ ngồi thoải mái", "SPACE"),
    Tag("Phù hợp ăn trưa", "GENERAL"),
    Tag("Đáng quay lại", "GENERAL")
)

@Composable
fun ReviewRoute(
    viewModel: ReviewViewModel,
    userRepository: UserRepository,
    reviewRepository: ReviewRepository,
    favoriteRepository: FavoriteRepository,
    interactionSyncManager: InteractionSyncManager,
    tagApiService: TagApiService?,
    placeId: String?,
    restaurantId: String?,
    knownTotalReviews: Int,
    forceMyReviews: Boolean,
    highlightReviewId: String?,
    latestCommentEvent: ReviewCommentEvent?,
    onCommentEventConsumed: () -> Unit,
    onNavigateBack: () -> Unit,
    onOpenCommentSheet: (Review) -> Unit,
    onOpenImageFull: (String) -> Unit,
    onOpenVideoPlayer: (String) -> Unit,
    onFinishForLogin: () -> Unit
) {
    val context = LocalContext.current
    val disposables = remember { CompositeDisposable() }
    val listState = rememberLazyListState()

    DisposableEffect(Unit) {
        onDispose { disposables.clear() }
    }

    val effectiveTargetId = placeId ?: restaurantId
    val showingMyReviews = forceMyReviews || effectiveTargetId.isNullOrBlank()

    // Trigger initial data load once
    LaunchedEffect(placeId, restaurantId, showingMyReviews, knownTotalReviews) {
        if (showingMyReviews) {
            val currentUser = userRepository.getCurrentUser()
            viewModel.loadMyReviews(currentUser?.userId)
        } else if (!placeId.isNullOrBlank()) {
            viewModel.loadPlaceData(placeId, knownTotalReviews)
        } else if (!restaurantId.isNullOrBlank()) {
            viewModel.loadData(restaurantId, knownTotalReviews)
        }
    }

    // Load remote tags with local fallback
    var availableTags by remember { mutableStateOf(DEFAULT_REVIEW_TAGS) }
    LaunchedEffect(tagApiService) {
        if (tagApiService != null) {
            disposables.add(
                tagApiService.getTags(null)
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe({ res ->
                        val data = res?.getData()
                        if (res != null && res.isSuccess() && !data.isNullOrEmpty()) {
                            val remote = data.mapNotNull { row ->
                                val name = row?.get("name")?.toString()?.trim()
                                if (name.isNullOrEmpty()) return@mapNotNull null
                                val type = row["type"]?.toString()?.trim()?.takeIf { it.isNotEmpty() }
                                    ?: "GENERAL"
                                Tag(name, type)
                            }
                            if (remote.isNotEmpty()) {
                                availableTags = remote
                            }
                        }
                    }, {})
            )
        }
    }

    // Observe LiveData
    val reviewsRaw by remember(viewModel) { viewModel.getReviews().asFlow() }
        .collectAsState(initial = viewModel.getReviews().value)
    val starCountsRaw by remember(viewModel) { viewModel.getStarCounts().asFlow() }
        .collectAsState(initial = viewModel.getStarCounts().value)
    val ratingStatsRaw by remember(viewModel) { viewModel.getRatingStats().asFlow() }
        .collectAsState(initial = viewModel.getRatingStats().value)
    val structuredSummary by remember(viewModel) { viewModel.getStructuredSummary().asFlow() }
        .collectAsState(initial = viewModel.getStructuredSummary().value ?: StructuredReviewSummaryUi())
    val isLoading by remember(viewModel) { viewModel.getIsLoading().asFlow() }
        .collectAsState(initial = viewModel.getIsLoading().value)
    val isSubmitting by remember(viewModel) { viewModel.getIsSubmitting().asFlow() }
        .collectAsState(initial = false)
    val isReporting by remember(viewModel) { viewModel.getIsReporting().asFlow() }
        .collectAsState(initial = false)
    val reviewSubmitted by remember(viewModel) { viewModel.getReviewSubmitted().asFlow() }
        .collectAsState(initial = false)
    val errorMsg by remember(viewModel) { viewModel.getErrorMessage().asFlow() }
        .collectAsState(initial = null)
    val reportSuccessMsg by remember(viewModel) { viewModel.getReportSuccessMessage().asFlow() }
        .collectAsState(initial = null)
    val reportedReviewIds by remember(viewModel) { viewModel.getReportedReviewIds().asFlow() }
        .collectAsState(initial = viewModel.getReportedReviewIds().value.orEmpty())
    val existingUserReview by remember(viewModel) { viewModel.getUserExistingReview().asFlow() }
        .collectAsState(initial = viewModel.getUserExistingReview().value)

    // Filter state & mutation tick for immediate reactive card updates
    var selectedTab by remember { mutableIntStateOf(viewModel.selectedTab) }
    var selectedStar by remember { mutableIntStateOf(viewModel.selectedStar) }
    var mutationTick by remember { mutableIntStateOf(0) }
    var lastSubmitClickTime by remember { mutableLongStateOf(0L) }

    // Modal states
    var showWriteSheet by remember { mutableStateOf(false) }
    var editingReview by remember { mutableStateOf<Review?>(null) }
    var reviewToDelete by remember { mutableStateOf<Review?>(null) }
    var reportingCard by remember { mutableStateOf<ReviewCardUi?>(null) }
    var showLoginDialog by remember { mutableStateOf(false) }

    // Observe InteractionSyncManager events
    LaunchedEffect(interactionSyncManager) {
        disposables.add(
            interactionSyncManager.observeInteractions()
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({ event ->
                    val targetId = event?.getTargetId() ?: return@subscribe
                    val list = reviewsRaw ?: return@subscribe
                    var updated = false
                    for (r in list) {
                        if (r != null && r.reviewId == targetId) {
                            when (event.getActionType()) {
                                InteractionSyncManager.ActionType.LIKE -> {
                                    r.isLiked = event.getState()
                                    r.likeCount = event.getNewCount()
                                }
                                InteractionSyncManager.ActionType.SAVE -> {
                                    r.isSaved = event.getState()
                                    r.saveCount = event.getNewCount()
                                }
                                InteractionSyncManager.ActionType.SHARE -> {
                                    r.isShared = event.getState()
                                    r.shareCount = event.getNewCount()
                                }
                                InteractionSyncManager.ActionType.COMMENT -> {
                                    r.commentCount = event.getNewCount()
                                }
                                else -> {}
                            }
                            updated = true
                            break
                        }
                    }
                    if (updated) mutationTick++
                }, {})
        )
    }

    // Handle comment added event from ReviewCommentBottomSheet
    LaunchedEffect(latestCommentEvent) {
        val evt = latestCommentEvent ?: return@LaunchedEffect
        val list = reviewsRaw
        if (list != null) {
            for (r in list) {
                if (r != null && r.getReviewId() == evt.reviewId) {
                    r.commentCount = r.commentCount + 1
                    if (!evt.ownerReply.isNullOrBlank()) {
                        r.ownerReply = evt.ownerReply.trim()
                        r.ownerReplyTime = evt.timestamp
                    }
                    mutationTick++
                    break
                }
            }
        }
        onCommentEventConsumed()
    }

    // Handle reviewSubmitted, reportSuccess & errorMessage events
    LaunchedEffect(reviewSubmitted) {
        if (reviewSubmitted == true) {
            val isUpdate = existingUserReview != null
            Toast.makeText(
                context,
                if (isUpdate) "Cập nhật đánh giá thực tế thành công!" else "Đăng đánh giá thực tế thành công!",
                Toast.LENGTH_SHORT
            ).show()
            showWriteSheet = false
            editingReview = null
            selectedStar = viewModel.selectedStar
            selectedTab = viewModel.selectedTab
            viewModel.consumeReviewSubmitted()
        }
    }

    LaunchedEffect(reportSuccessMsg) {
        if (!reportSuccessMsg.isNullOrBlank()) {
            Toast.makeText(context, reportSuccessMsg, Toast.LENGTH_LONG).show()
            reportingCard = null
            viewModel.consumeReportSuccessMessage()
        }
    }

    LaunchedEffect(errorMsg) {
        if (!errorMsg.isNullOrBlank()) {
            Toast.makeText(context, errorMsg, Toast.LENGTH_LONG).show()
            viewModel.clearErrorMessage()
        }
    }

    val currentUser = remember(mutationTick, existingUserReview) {
        userRepository.getCurrentUser()
    }

    val cardModels = remember(reviewsRaw, currentUser, reportedReviewIds, mutationTick) {
        reviewsRaw?.filterNotNull()?.mapIndexed { idx, r ->
            val revId = r.getReviewId() ?: "review_$idx"
            val isOwnerOfReview = currentUser?.userId != null && currentUser.userId == r.userId
            var name = r.authorName?.takeIf { it.isNotBlank() }
            var avatar = r.authorAvatar?.takeIf { it.isNotBlank() }
            if (isOwnerOfReview) {
                if (name == null) name = currentUser?.fullName?.takeIf { it.isNotBlank() }
                if (avatar == null) avatar = currentUser?.avatarUrl?.takeIf { it.isNotBlank() }
            }
            if (name == null) {
                val uid = r.userId
                name = if (uid != null && uid.length >= 4) {
                    "Sinh viên #${uid.substring(0, 4)}"
                } else {
                    "Sinh viên SFood"
                }
            }
            ReviewCardUi(
                review = r,
                reviewId = revId,
                authorName = name,
                authorAvatar = avatar,
                isOwnedByCurrentUser = isOwnerOfReview,
                isLiked = r.isLiked,
                likeCount = r.likeCount,
                isHelpful = r.isHelpful,
                helpfulCount = r.helpfulCount,
                commentCount = r.commentCount,
                isShared = r.isShared,
                shareCount = r.shareCount,
                isSaved = r.isSaved,
                saveCount = r.saveCount,
                isReported = r.isReportedByMe || reportedReviewIds.contains(revId),
                ownerReply = r.ownerReply,
                ownerReplyTime = r.ownerReplyTime
            )
        }.orEmpty()
    }

    // Auto-scroll to highlighted review_id when opened from Home feed
    var scrolledToHighlight by remember(highlightReviewId) { mutableStateOf(false) }
    LaunchedEffect(highlightReviewId, cardModels) {
        if (!highlightReviewId.isNullOrBlank() && !scrolledToHighlight && cardModels.isNotEmpty()) {
            val idx = cardModels.indexOfFirst { it.reviewId == highlightReviewId }
            if (idx >= 0) {
                scrolledToHighlight = true
                val headerOffset = if (showingMyReviews) 0 else 3
                listState.animateScrollToItem(idx + headerOffset)
            }
        }
    }

    val statsArray = ratingStatsRaw ?: floatArrayOf(0f, 0f)
    val avgRating = if (statsArray.isNotEmpty()) statsArray[0] else 0f
    val totalCount = if (statsArray.size >= 2) statsArray[1].toInt() else 0
    val countsList = (starCountsRaw ?: IntArray(6)).toList()

    val uiState = ReviewScreenUiState(
        title = if (showingMyReviews) "Đánh giá của tôi" else "Đánh giá thực tế",
        showingMyReviews = showingMyReviews,
        isLoading = isLoading == true,
        averageRating = avgRating,
        totalReviews = totalCount,
        starCounts = countsList,
        structuredSummary = structuredSummary,
        selectedTab = selectedTab,
        selectedStar = selectedStar,
        reviews = cardModels,
        highlightedReviewId = highlightReviewId,
        currentUserAvatar = currentUser?.avatarUrl,
        existingUserReviewRating = existingUserReview?.rating
    )

    ReviewScreen(
        uiState = uiState,
        listState = listState,
        onBackClick = onNavigateBack,
        onTabSelect = { tabIdx ->
            selectedTab = tabIdx
            viewModel.updateFilter(selectedStar, tabIdx)
        },
        onStarFilterSelect = { star ->
            val nextStar = if (selectedStar == star) 0 else star
            selectedStar = nextStar
            viewModel.updateFilter(nextStar, selectedTab)
        },
        onOpenWriteReview = {
            if (!userRepository.isLoggedIn()) {
                showLoginDialog = true
            } else if (effectiveTargetId.isNullOrBlank()) {
                Toast.makeText(context, "Không xác định được quán ăn cần đánh giá", Toast.LENGTH_SHORT).show()
            } else {
                editingReview = existingUserReview
                showWriteSheet = true
            }
        },
        onLikeClick = { card ->
            val r = card.review
            val revId = r.getReviewId() ?: return@ReviewScreen
            r.toggleLike()
            mutationTick++
            disposables.add(
                reviewRepository.toggleLike(revId, r.isLiked)
                    .subscribeOn(Schedulers.io())
                    .subscribe({}, {})
            )
            interactionSyncManager.emitReviewLike(revId, r.isLiked, r.likeCount)
        },
        onHelpfulClick = { card ->
            if (!userRepository.isLoggedIn()) {
                showLoginDialog = true
                return@ReviewScreen
            }
            val r = card.review
            val revId = r.getReviewId() ?: return@ReviewScreen
            r.toggleHelpful()
            mutationTick++
            viewModel.toggleHelpful(revId)
        },
        onCommentClick = { card ->
            if (!userRepository.isLoggedIn()) {
                showLoginDialog = true
            } else {
                onOpenCommentSheet(card.review)
            }
        },
        onShareClick = { card ->
            val r = card.review
            val revId = r.getReviewId() ?: return@ReviewScreen
            r.toggleShare()
            mutationTick++
            disposables.add(
                reviewRepository.increaseShare(revId)
                    .subscribeOn(Schedulers.io())
                    .subscribe({}, {})
            )
            interactionSyncManager.emitReviewShare(revId, true, r.shareCount)

            val shareText = buildString {
                append(card.authorName)
                append(" đánh giá ")
                append(ReviewStructuredMeta.formatScore(r.rating))
                append("/5")
                if (r.spentAmount != null && r.spentAmount!! > 0L) {
                    append(" · Chi ").append(ReviewStructuredMeta.formatVnd(r.spentAmount))
                }
                if (r.displayTitle.isNotEmpty()) {
                    append("\n").append(r.displayTitle)
                }
                if (!r.getReviewText().isNullOrBlank()) {
                    append("\n").append(r.getReviewText())
                }
            }
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            context.startActivity(Intent.createChooser(intent, "Chia sẻ đánh giá"))
        },
        onSaveClick = { card ->
            val r = card.review
            val revId = r.getReviewId() ?: return@ReviewScreen
            r.toggleSave()
            mutationTick++
            val uid = userRepository.getCurrentUserId()
            if (!uid.isNullOrEmpty()) {
                disposables.add(
                    favoriteRepository.toggleFavorite(uid, revId, "REVIEW")
                        .subscribeOn(Schedulers.io())
                        .subscribe({}, {})
                )
            }
            disposables.add(
                reviewRepository.toggleSave(revId, r.isSaved)
                    .subscribeOn(Schedulers.io())
                    .subscribe({}, {})
            )
            interactionSyncManager.emitReviewSave(revId, r.isSaved, r.saveCount)
            Toast.makeText(
                context,
                if (r.isSaved) "Đã lưu đánh giá" else "Đã bỏ lưu đánh giá",
                Toast.LENGTH_SHORT
            ).show()
        },
        onEditClick = { card ->
            editingReview = card.review
            showWriteSheet = true
        },
        onDeleteClick = { card ->
            reviewToDelete = card.review
        },
        onReportClick = { card ->
            if (!userRepository.isLoggedIn()) {
                showLoginDialog = true
            } else if (!card.isReported) {
                reportingCard = card
            }
        },
        onImageClick = onOpenImageFull,
        onVideoClick = onOpenVideoPlayer
    )

    // ==================== SHEETS & DIALOGS ====================

    if (showWriteSheet) {
        val targetExisting = editingReview ?: existingUserReview
        WriteReviewSheet(
            existingReview = targetExisting,
            availableTags = availableTags,
            isSubmitting = isSubmitting == true,
            onDismiss = {
                if (isSubmitting != true) {
                    showWriteSheet = false
                    editingReview = null
                }
            },
            onSubmit = { submission ->
                val now = SystemClock.elapsedRealtime()
                if (now - lastSubmitClickTime < 1500L) return@WriteReviewSheet
                lastSubmitClickTime = now

                val user = userRepository.getCurrentUser()
                if (user == null) {
                    Toast.makeText(context, "Vui lòng đăng nhập để đánh giá!", Toast.LENGTH_SHORT).show()
                    return@WriteReviewSheet
                }

                val reviewToSave = (targetExisting ?: Review().apply {
                    userId = user.userId
                    targetId = effectiveTargetId
                    targetType = Review.TargetType.PLACE
                }).apply {
                    rating = submission.rating
                    tasteRating = submission.tasteRating
                    portionRating = submission.portionRating
                    hygieneRating = submission.hygieneRating
                    priceRating = submission.priceRating
                    spaceRating = submission.spaceRating
                    serviceRating = submission.serviceRating
                    spentAmount = submission.spentAmount
                    orderedItems = submission.orderedItems.toMutableList()
                    diningMode = submission.diningMode
                    visitTimeSlot = submission.visitTimeSlot
                    visitedAt = submission.visitedAt
                    title = submission.title
                    setReviewText(submission.content)
                    authorName = user.fullName
                    authorAvatar = user.avatarUrl
                    tag = submission.tagString
                    if (targetExisting != null) {
                        isEdited = true
                        updatedAt = System.currentTimeMillis()
                    }
                }

                val images = submission.mediaPaths.mapIndexed { idx, path ->
                    val isVideo = isVideoPath(context, path)
                    Image().apply {
                        imageId = "${reviewToSave.getReviewId() ?: "new"}_img_$idx"
                        setImageValue(path)
                        type = if (isVideo) Image.ImageType.VIDEO else Image.ImageType.NORMAL
                        source = if (path.startsWith("http")) Image.ImageSource.URL else Image.ImageSource.LOCAL
                        sortOrder = idx
                        isPrimary = idx == 0
                        refId = reviewToSave.getReviewId()
                        refType = Image.RefType.REVIEW
                    }
                }.toMutableList<Image?>()
                reviewToSave.setImages(images)

                if (targetExisting != null) {
                    viewModel.updateExistingReview(reviewToSave)
                } else if (!placeId.isNullOrBlank()) {
                    viewModel.addPlaceReview(reviewToSave)
                } else {
                    viewModel.addNewReview(reviewToSave)
                }
            }
        )
    }

    reportingCard?.let { card ->
        ReportReviewSheet(
            authorName = card.authorName,
            reviewSnippet = card.review.getReviewText().orEmpty(),
            isSubmitting = isReporting,
            onSubmit = { reportType, reportTypeCustom, description ->
                viewModel.reportReview(
                    reviewId = card.reviewId,
                    reportType = reportType,
                    reportTypeCustom = reportTypeCustom,
                    description = description
                )
            },
            onDismiss = {
                if (!isReporting) reportingCard = null
            }
        )
    }

    reviewToDelete?.let { rev ->
        AlertDialog(
            onDismissRequest = { reviewToDelete = null },
            title = { Text("Xóa đánh giá") },
            text = {
                Text("Bạn có chắc chắn muốn xóa bài đánh giá này không? Điểm đánh giá của quán sẽ được cập nhật lại.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        reviewToDelete = null
                        viewModel.deleteReview(rev.getReviewId())
                        Toast.makeText(context, "Đã xóa đánh giá thành công!", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("Xóa")
                }
            },
            dismissButton = {
                TextButton(onClick = { reviewToDelete = null }) {
                    Text("Hủy")
                }
            }
        )
    }

    val rootActions = LocalAppRootActions.current
    if (showLoginDialog) {
        AlertDialog(
            onDismissRequest = { showLoginDialog = false },
            title = { Text("Yêu cầu đăng nhập") },
            text = { Text("Bạn cần đăng nhập tài khoản sinh viên để thực hiện thao tác này.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLoginDialog = false
                        rootActions.openLogin()
                    }
                ) {
                    Text("Đăng nhập ngay")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLoginDialog = false }) {
                    Text("Để sau")
                }
            }
        )
    }
}

private fun isVideoPath(context: android.content.Context, path: String): Boolean {
    val lower = path.lowercase(Locale.getDefault())
    if (lower.contains("video") || lower.endsWith(".mp4") || lower.endsWith(".mkv") || lower.endsWith(".mov")) {
        return true
    }
    return try {
        val mime = context.contentResolver.getType(Uri.parse(path))
        mime != null && mime.startsWith("video/")
    } catch (_: Exception) {
        false
    }
}
