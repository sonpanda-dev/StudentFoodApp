package com.example.studentfood.feature.place.place_detail

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.asFlow
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.studentfood.R
import com.example.studentfood.data.remote.datasource.StorageDataSource
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.domain.model.place.PlaceContribution
import com.example.studentfood.domain.model.place.PlaceHighlight
import com.example.studentfood.domain.model.place.Promotion
import com.example.studentfood.domain.repository.menu.MenuItemRepository
import com.example.studentfood.domain.repository.place.PlaceContributionRepository
import com.example.studentfood.domain.repository.user.UserRepository
import com.example.studentfood.feature.place.PlaceUiMapper
import com.example.studentfood.feature.place.place_detail.highlight.PlaceHighlightViewModel
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers
import io.reactivex.rxjava3.disposables.CompositeDisposable
import io.reactivex.rxjava3.schedulers.Schedulers
import java.util.Locale
import java.util.UUID

@Composable
fun PlaceDetailRoute(
    viewModel: PlaceDetailViewModel,
    highlightViewModel: PlaceHighlightViewModel,
    userRepository: UserRepository,
    contributionRepository: PlaceContributionRepository,
    menuItemRepository: MenuItemRepository,
    storageDataSource: StorageDataSource,
    onNavigateBack: () -> Unit,
    onNavigateToReview: (placeId: String, placeName: String, totalReviews: Int) -> Unit,
    onNavigateToReport: (placeId: String, placeName: String, placeAddress: String?) -> Unit,
    onNavigateToSuggest: () -> Unit,
    onOpenImageFull: (imageUrl: String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val disposables = remember { CompositeDisposable() }

    DisposableEffect(Unit) {
        onDispose { disposables.clear() }
    }

    // Observe LiveDatas via asFlow()
    val place by remember(viewModel) { viewModel.getPlaceState().asFlow() }
        .collectAsState(initial = viewModel.getPlaceState().value)
    val distanceDisplay by remember(viewModel) { viewModel.getDistanceDisplay().asFlow() }
        .collectAsState(initial = viewModel.getDistanceDisplay().value)
    val menuGroupedRaw by remember(viewModel) { viewModel.getMenuGrouped().asFlow() }
        .collectAsState(initial = viewModel.getMenuGrouped().value)
    val ratingStats by remember(viewModel) { viewModel.getRatingStats().asFlow() }
        .collectAsState(initial = viewModel.getRatingStats().value)
    val isFavorite by remember(viewModel) { viewModel.getFavorite().asFlow() }
        .collectAsState(initial = viewModel.getFavorite().value)
    val isLoading by remember(viewModel) { viewModel.getIsLoading().asFlow() }
        .collectAsState(initial = viewModel.getIsLoading().value)
    val checkInCount by remember(viewModel) { viewModel.getCheckInCount().asFlow() }
        .collectAsState(initial = viewModel.getCheckInCount().value)
    val campusTerritory by remember(viewModel) { viewModel.getCampusTerritory().asFlow() }
        .collectAsState(initial = viewModel.getCampusTerritory().value)
    val deals by remember(viewModel) { viewModel.getDeals().asFlow() }
        .collectAsState(initial = viewModel.getDeals().value.orEmpty())
    val checkInToast by remember(viewModel) { viewModel.getCheckInToastEvent().asFlow() }
        .collectAsState(initial = null)
    val errorMsg by remember(viewModel) { viewModel.getError().asFlow() }
        .collectAsState(initial = null)

    val highlightsRaw by remember(highlightViewModel) { highlightViewModel.getHighlights().asFlow() }
        .collectAsState(initial = highlightViewModel.getHighlights().value)
    val isSavingHighlight by remember(highlightViewModel) { highlightViewModel.getIsSaving().asFlow() }
        .collectAsState(initial = false)
    val highlightError by remember(highlightViewModel) { highlightViewModel.getErrorMessage().asFlow() }
        .collectAsState(initial = null)
    val highlightSuccess by remember(highlightViewModel) { highlightViewModel.getSuccessMessage().asFlow() }
        .collectAsState(initial = null)

    // Local UI state
    var contributions by remember { mutableStateOf<List<PlaceContribution>>(emptyList()) }
    var selectedPhotoFilter by remember { mutableStateOf(CommunityPhotoFilter.ALL) }
    var selectedMenuCategoryIndex by remember { mutableIntStateOf(0) }
    var likedMenuCounts by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var statusRefreshTick by remember { mutableIntStateOf(0) }

    // Modal / Dialog states
    var previewBannerIndex by remember { mutableStateOf<Int?>(null) }
    var bannerSyncPage by remember { mutableStateOf<Int?>(null) }
    var showDescriptionSheet by remember { mutableStateOf(false) }
    var selectedHighlightForDetail by remember { mutableStateOf<PlaceHighlight?>(null) }
    var highlightForEdit by remember { mutableStateOf<Pair<Boolean, PlaceHighlight?>>(false to null) }
    var showContributeImageSheet by remember { mutableStateOf(false) }
    var isSubmittingImage by remember { mutableStateOf(false) }
    var showContributeMenuSheet by remember { mutableStateOf(false) }
    var isSubmittingMenu by remember { mutableStateOf(false) }
    var showContributeDealDialog by remember { mutableStateOf(false) }
    var showReportConfirmDialog by remember { mutableStateOf(false) }

    // Toast side-effects
    LaunchedEffect(checkInToast) {
        if (!checkInToast.isNullOrBlank()) {
            Toast.makeText(context, checkInToast, Toast.LENGTH_SHORT).show()
            viewModel.clearCheckInToastEvent()
        }
    }
    LaunchedEffect(errorMsg) {
        if (!errorMsg.isNullOrBlank()) {
            Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
            viewModel.clearError()
        }
    }
    LaunchedEffect(highlightError) {
        if (!highlightError.isNullOrBlank()) {
            Toast.makeText(context, highlightError, Toast.LENGTH_SHORT).show()
            highlightViewModel.clearMessages()
        }
    }
    LaunchedEffect(highlightSuccess) {
        if (!highlightSuccess.isNullOrBlank()) {
            Toast.makeText(context, highlightSuccess, Toast.LENGTH_SHORT).show()
            highlightForEdit = false to null
            highlightViewModel.clearMessages()
        }
    }

    // Load highlights & approved contributions when place changes
    LaunchedEffect(place?.placeId) {
        val pid = place?.placeId ?: return@LaunchedEffect
        highlightViewModel.load(pid)
        disposables.add(
            contributionRepository.getApprovedByPlaceId(pid)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { list -> contributions = list?.filterNotNull().orEmpty() },
                    { contributions = emptyList() }
                )
        )
    }

    // Refresh rating stats & open status on resume (e.g. returning from ReviewFragment)
    DisposableEffect(lifecycleOwner, place?.placeId) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                statusRefreshTick++
                place?.placeId?.let { viewModel.loadRatingStats(it) }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Reset menu tab index if categories shrink
    val cleanMenuGrouped = remember(menuGroupedRaw) {
        val result = LinkedHashMap<String, List<com.example.studentfood.domain.model.place.MenuItem>>()
        menuGroupedRaw?.forEach { (k, v) ->
            if (!k.isNullOrBlank()) {
                result[k] = v?.filterNotNull().orEmpty()
            }
        }
        result
    }
    LaunchedEffect(cleanMenuGrouped.size) {
        if (selectedMenuCategoryIndex >= cleanMenuGrouped.size) {
            selectedMenuCategoryIndex = 0
        }
    }

    // Build immutable UI state
    val uiState = remember(
        place,
        isLoading,
        distanceDisplay,
        cleanMenuGrouped,
        selectedMenuCategoryIndex,
        likedMenuCounts,
        ratingStats,
        isFavorite,
        checkInCount,
        campusTerritory,
        deals,
        highlightsRaw,
        contributions,
        selectedPhotoFilter,
        statusRefreshTick
    ) {
        buildPlaceDetailUiState(
            place = place,
            isLoading = isLoading == true,
            distanceDisplay = distanceDisplay.orEmpty(),
            ratingStats = ratingStats,
            isFavorite = isFavorite == true,
            checkInCount = checkInCount ?: 0,
            campusTerritory = campusTerritory,
            highlights = highlightsRaw?.filterNotNull().orEmpty(),
            deals = deals,
            isOwner = isCurrentUserOwner(place, userRepository),
            contributions = contributions,
            selectedPhotoFilter = selectedPhotoFilter,
            menuGrouped = cleanMenuGrouped,
            selectedMenuCategoryIndex = selectedMenuCategoryIndex,
            likedMenuItemCounts = likedMenuCounts
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
    PlaceDetailScreen(
        uiState = uiState,
        autoScrollEnabled = previewBannerIndex == null && selectedHighlightForDetail == null,
        bannerSyncPage = bannerSyncPage,
        onBannerSyncConsumed = { bannerSyncPage = null },
        onBackClick = onNavigateBack,
        onDirectionClick = {
            val uri = viewModel.directionsUri
            if (uri != null) {
                try {
                    context.startActivity(
                        Intent(Intent.ACTION_VIEW, uri).setPackage("com.google.android.apps.maps")
                    )
                } catch (_: Exception) {
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                    } catch (_: Exception) {
                        Toast.makeText(context, "Không tìm thấy ứng dụng bản đồ", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                Toast.makeText(context, "Địa điểm chưa có tọa độ bản đồ", Toast.LENGTH_SHORT).show()
            }
        },
        onFavoriteClick = {
            val current = place ?: return@PlaceDetailScreen
            val userId = userRepository.getCurrentUser()?.userId ?: "guest"
            viewModel.toggleFavorite(userId, current.placeId)
        },
        onShareClick = {
            val current = place ?: return@PlaceDetailScreen
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(
                    Intent.EXTRA_TEXT,
                    "${PlaceUiMapper.getName(current).orEmpty()}\n${current.address.orEmpty()}"
                )
            }
            context.startActivity(Intent.createChooser(shareIntent, "Chia sẻ"))
        },
        onReportClick = {
            if (place != null) showReportConfirmDialog = true
        },
        onSuggestClick = onNavigateToSuggest,
        onBannerClick = { index ->
            if (uiState.bannerUrls.isNotEmpty()) {
                previewBannerIndex = index
            }
        },
        onReviewClick = {
            val current = place ?: return@PlaceDetailScreen
            val pid = current.placeId ?: return@PlaceDetailScreen
            val total = ratingStats?.count ?: current.totalReviews
            onNavigateToReview(pid, PlaceUiMapper.getName(current).orEmpty(), total)
        },
        onCheckInClick = {
            place?.let { viewModel.performCheckIn(it) }
        },
        onPhoneClick = { phone ->
            try {
                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
            } catch (_: Exception) {
            }
        },
        onWebsiteClick = { website ->
            try {
                val url = if (website.startsWith("http://") || website.startsWith("https://")) {
                    website
                } else {
                    "https://$website"
                }
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            } catch (_: Exception) {
            }
        },
        onDescriptionClick = { showDescriptionSheet = true },
        onHighlightClick = { highlight -> selectedHighlightForDetail = highlight },
        onAddHighlightClick = { highlightForEdit = true to null },
        onPhotoFilterSelect = { filter -> selectedPhotoFilter = filter },
        onCommunityPhotoClick = { contribution ->
            val url = contribution.imageUrl
            if (!url.isNullOrBlank()) {
                val idx = uiState.bannerUrls.indexOfFirst { it == url }
                previewBannerIndex = if (idx >= 0) idx else 0
            }
        },
        onContributeImageClick = {
            if (place != null) showContributeImageSheet = true
        },
        onMenuCategorySelect = { index -> selectedMenuCategoryIndex = index },
        onMenuItemLikeClick = { item ->
            val key = item.itemId ?: item.itemName ?: item.hashCode().toString()
            if (likedMenuCounts.containsKey(key)) {
                val updated = ((likedMenuCounts[key] ?: item.likes) - 1).coerceAtLeast(0)
                item.likes = updated
                likedMenuCounts = likedMenuCounts - key
            } else {
                val updated = item.likes + 1
                item.likes = updated
                likedMenuCounts = likedMenuCounts + (key to updated)
            }
        },
        onContributeMenuClick = {
            if (place != null) showContributeMenuSheet = true
        },
        onToggleSaveDeal = { deal ->
            viewModel.toggleSaveDeal(deal.promoId)
        },
        onVoteDealValid = { deal ->
            viewModel.voteDeal(deal.promoId, "STILL_VALID")
        },
        onVoteDealExpired = { deal ->
            viewModel.voteDeal(deal.promoId, "EXPIRED")
        },
        onShareDeal = { deal ->
            val current = place
            val placeName = PlaceUiMapper.getName(current).ifBlank { deal.placeName.orEmpty() }
            val address = current?.address?.takeIf { it.isNotBlank() }?.let { "\nĐịa chỉ: $it" }.orEmpty()
            val cond = deal.conditionText?.takeIf { it.isNotBlank() }?.let { "\nĐiều kiện: $it" }.orEmpty()
            val shareText = "Ưu đãi tại $placeName: ${deal.title.orEmpty()}$cond$address\n\nĐi ăn cùng nhau nhé! — Từ app SFood"
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Chia sẻ ưu đãi"))
        },
        onContributeDealClick = {
            if (place != null) showContributeDealDialog = true
        }
    )

    // ==================== DIALOGS & BOTTOM SHEETS ====================

    if (showContributeDealDialog && place != null) {
        ContributeDealDialog(
            placeName = PlaceUiMapper.getName(place),
            onDismiss = { showContributeDealDialog = false },
            onSubmit = { title, dealTag, conditionText ->
                viewModel.contributeDeal(
                    placeId = place?.placeId,
                    title = title,
                    dealTag = dealTag,
                    conditionText = conditionText,
                    onDone = { showContributeDealDialog = false }
                )
            }
        )
    }

    if (previewBannerIndex != null && uiState.bannerUrls.isNotEmpty()) {
        BannerPreviewDialog(
            imageUrls = uiState.bannerUrls,
            initialIndex = previewBannerIndex!!,
            onDismiss = { finalPage ->
                previewBannerIndex = null
                bannerSyncPage = finalPage
            },
            onReportImage = { _ ->
                Toast.makeText(context, "Đã gửi báo cáo ảnh", Toast.LENGTH_SHORT).show()
            }
        )
    }

    if (showDescriptionSheet) {
        PlaceDescriptionSheet(
            description = uiState.description,
            imageUrls = uiState.descriptionImageUrls,
            onImageClick = { url ->
                showDescriptionSheet = false
                onOpenImageFull(url)
            },
            onDismiss = { showDescriptionSheet = false }
        )
    }

    selectedHighlightForDetail?.let { highlight ->
        val idx = uiState.highlights.indexOfFirst { it.id == highlight.id }.coerceAtLeast(0)
        HighlightReelViewerDialog(
            highlights = uiState.highlights,
            initialIndex = idx,
            placeName = uiState.placeName,
            placeAvatarUrl = PlaceUiMapper.getAvatarUrl(place),
            isOwner = uiState.isOwner,
            onEdit = { target -> highlightForEdit = true to target },
            onDelete = { target -> highlightViewModel.delete(target.id) },
            onDismiss = { selectedHighlightForDetail = null }
        )
    }

    if (highlightForEdit.first) {
        HighlightEditSheet(
            initialHighlight = highlightForEdit.second,
            isSaving = isSavingHighlight == true,
            onSave = { h, coverUri ->
                highlightViewModel.save(h, coverUri)
            },
            onDismiss = { highlightForEdit = false to null }
        )
    }

    if (showContributeImageSheet && place != null) {
        val currentPlace = place!!
        ContributeImageSheet(
            place = currentPlace,
            isSubmitting = isSubmittingImage,
            onDismiss = { if (!isSubmittingImage) showContributeImageSheet = false },
            onSubmit = { imageUri, category, desc, gps ->
                val user = userRepository.getCurrentUser()
                if (user?.userId == null) {
                    Toast.makeText(context, "Vui lòng đăng nhập", Toast.LENGTH_SHORT).show()
                    return@ContributeImageSheet
                }
                val pid = currentPlace.placeId
                if (pid.isNullOrBlank()) {
                    Toast.makeText(context, "Lỗi: Không tìm thấy địa điểm", Toast.LENGTH_SHORT).show()
                    return@ContributeImageSheet
                }
                isSubmittingImage = true
                val storagePath = "place_contributions/$pid/place_contrib_${pid}_${UUID.randomUUID()}.jpg"
                disposables.add(
                    storageDataSource.uploadImage(storagePath, imageUri)
                        .flatMapCompletable { uploadedUrl ->
                            val contribution = PlaceContribution().apply {
                                contributionId = UUID.randomUUID().toString()
                                placeId = pid
                                placeName = currentPlace.name
                                userId = user.userId
                                imageUrl = uploadedUrl
                                description = desc.ifEmpty { null }
                                this.category = category
                                status = PlaceContribution.Status.PENDING
                                photoLat = gps?.photoLat
                                photoLon = gps?.photoLon
                                distanceToPlace = gps?.distanceMeters ?: 0.0
                                isGpsVerified = gps?.isVerified == true
                                userName = user.fullName ?: user.username
                                userAvatar = user.avatarUrl
                            }
                            contributionRepository.insert(contribution)
                        }
                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(
                            {
                                isSubmittingImage = false
                                showContributeImageSheet = false
                                Toast.makeText(
                                    context,
                                    "Đã gửi ảnh đóng góp! Admin sẽ kiểm tra.",
                                    Toast.LENGTH_LONG
                                ).show()
                            },
                            { err ->
                                isSubmittingImage = false
                                Toast.makeText(
                                    context,
                                    "Lỗi: ${err?.message.orEmpty()}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        )
                )
            }
        )
    }

    if (showContributeMenuSheet && place != null) {
        val currentPlace = place!!
        ContributeMenuItemSheet(
            isSubmitting = isSubmittingMenu,
            onDismiss = { if (!isSubmittingMenu) showContributeMenuSheet = false },
            onSubmit = { categoryName, dishName, price, desc, imageUri ->
                val user = userRepository.getCurrentUser()
                if (user?.userId == null) {
                    Toast.makeText(context, "Vui lòng đăng nhập để đóng góp", Toast.LENGTH_SHORT).show()
                    return@ContributeMenuItemSheet
                }
                val pid = currentPlace.placeId
                if (pid.isNullOrBlank()) {
                    Toast.makeText(context, "Lỗi: Không tìm thấy quán ăn", Toast.LENGTH_SHORT).show()
                    return@ContributeMenuItemSheet
                }
                isSubmittingMenu = true
                val completable = if (imageUri != null) {
                    val storagePath = "menu_contributions/$pid/dish_${pid}_${UUID.randomUUID()}.jpg"
                    storageDataSource.uploadImage(storagePath, imageUri)
                        .flatMapCompletable { photoUrl ->
                            menuItemRepository.contributeMenuItem(
                                pid,
                                categoryName,
                                dishName,
                                price,
                                desc,
                                photoUrl
                            )
                        }
                } else {
                    menuItemRepository.contributeMenuItem(
                        pid,
                        categoryName,
                        dishName,
                        price,
                        desc,
                        null
                    )
                }

                disposables.add(
                    completable
                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(
                            {
                                isSubmittingMenu = false
                                showContributeMenuSheet = false
                                Toast.makeText(
                                    context,
                                    "Đã gửi đóng góp món ăn! Vui lòng chờ duyệt.",
                                    Toast.LENGTH_LONG
                                ).show()
                                viewModel.loadMenu(pid, currentPlace.type)
                            },
                            { err ->
                                isSubmittingMenu = false
                                Toast.makeText(
                                    context,
                                    "Lỗi: ${err?.message.orEmpty()}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        )
                )
            }
        )
    }

    if (showReportConfirmDialog && place != null) {
        val currentPlace = place!!
        AlertDialog(
            onDismissRequest = { showReportConfirmDialog = false },
            title = { Text("Báo cáo nhà hàng") },
            text = { Text("Bạn có muốn báo cáo địa điểm này cho admin không?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showReportConfirmDialog = false
                        val pid = currentPlace.placeId ?: return@TextButton
                        onNavigateToReport(
                            pid,
                            PlaceUiMapper.getName(currentPlace).orEmpty(),
                            currentPlace.address
                        )
                    }
                ) {
                    Text("Gửi báo cáo")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReportConfirmDialog = false }) {
                    Text("Hủy")
                }
            }
        )
    }
    }
}

// ==================== MAPPER HELPERS ====================

private fun isCurrentUserOwner(place: Place?, userRepository: UserRepository): Boolean {
    val ownerId = place?.ownerId ?: return false
    val currentUserId = userRepository.getCurrentUser()?.userId ?: return false
    return ownerId == currentUserId
}

private fun cleanNullableText(value: String?): String? {
    val trimmed = value?.trim() ?: return null
    if (trimmed.isEmpty() || trimmed.equals("null", ignoreCase = true)) return null
    return trimmed
}

private fun buildPlaceDetailUiState(
    place: Place?,
    isLoading: Boolean,
    distanceDisplay: String,
    ratingStats: PlaceDetailViewModel.RatingStats?,
    isFavorite: Boolean,
    checkInCount: Int,
    campusTerritory: CampusTerritoryUi?,
    highlights: List<PlaceHighlight>,
    deals: List<Promotion>,
    isOwner: Boolean,
    contributions: List<PlaceContribution>,
    selectedPhotoFilter: CommunityPhotoFilter,
    menuGrouped: Map<String, List<com.example.studentfood.domain.model.place.MenuItem>>,
    selectedMenuCategoryIndex: Int,
    likedMenuItemCounts: Map<String, Int>
): PlaceDetailUiState {
    if (place == null) {
        return PlaceDetailUiState(isLoading = isLoading)
    }

    val baseUrls = PlaceUiMapper.getImageUrls(place)
        .mapNotNull { cleanNullableText(it) }
        .distinct()

    val contribUrls = contributions.mapNotNull { cleanNullableText(it.imageUrl) }
    val bannerUrls = (baseUrls + contribUrls).distinct()

    val priceRange = PlaceUiMapper.formatPriceRange(place)
        .takeIf { it != "Chưa cập nhật giá" }

    val effectiveRating = ratingStats?.average ?: place.rating
    val effectiveReviewCount = ratingStats?.count ?: place.totalReviews

    val rawHours = cleanNullableText(place.openingHours) ?: cleanNullableText(place.statusNote)
    val openStatus = PlaceOpenStatus.from(rawHours, place.isActive)

    val rawDesc = cleanNullableText(place.description)
    val isDefaultDesc = rawDesc != null && (
        rawDesc.startsWith("Khám phá") || rawDesc.contains("chưa có mô tả chi tiết")
        )
    val cleanDescription = if (isDefaultDesc) null else rawDesc

    val amenities = buildAmenities(place)

    return PlaceDetailUiState(
        place = place,
        isLoading = isLoading,
        bannerUrls = bannerUrls,
        descriptionImageUrls = baseUrls,
        placeName = PlaceUiMapper.getName(place),
        typeBadge = PlaceUiMapper.getDisplayType(place).displayName ?: "Địa điểm",
        priceRange = priceRange,
        rating = effectiveRating,
        totalReviews = effectiveReviewCount,
        distanceDisplay = distanceDisplay.trim(),
        openStatus = openStatus,
        isFavorite = isFavorite,
        checkInCount = checkInCount,
        campusTerritory = campusTerritory,
        address = cleanNullableText(place.address),
        phone = cleanNullableText(place.phone),
        website = cleanNullableText(place.website),
        openingHours = cleanNullableText(place.openingHours),
        cuisine = cleanNullableText(place.cuisine),
        amenities = amenities,
        description = cleanDescription,
        highlights = highlights,
        deals = deals,
        isOwner = isOwner,
        allContributions = contributions,
        selectedPhotoFilter = selectedPhotoFilter,
        menuGrouped = menuGrouped,
        selectedMenuCategoryIndex = selectedMenuCategoryIndex,
        likedMenuItemCounts = likedMenuItemCounts
    )
}

private fun buildAmenities(place: Place): List<PlaceAmenityUi> {
    var hasWifi = false
    var hasParking = false
    var hasDelivery = false
    var capacityText: String? = null
    val payments = mutableListOf<String>()

    place.amenities?.forEach { a ->
        if (a != null) {
            val lower = a.lowercase(Locale.getDefault())
            if (lower.contains("wi-fi") || lower.contains("wifi")) hasWifi = true
            if (lower.contains("đỗ xe") || lower.contains("parking")) hasParking = true
            if (lower.contains("giao hàng") || lower.contains("delivery")) hasDelivery = true
            if (lower.contains("sức chứa")) capacityText = a
            if (lower.contains("tiền mặt") && !payments.contains("Tiền mặt")) payments.add("Tiền mặt")
            if ((lower.contains("chuyển khoản") || lower.contains("qr")) && !payments.contains("Chuyển khoản / QR")) {
                payments.add("Chuyển khoản / QR")
            }
            if ((lower.contains("quẹt thẻ") || lower.contains("thẻ")) && !payments.contains("Quẹt thẻ")) {
                payments.add("Quẹt thẻ")
            }
        }
    }

    val list = mutableListOf<PlaceAmenityUi>()
    if (hasWifi) {
        list.add(PlaceAmenityUi(R.drawable.ic_place_wifi, "Wi-Fi miễn phí"))
    }
    if (hasDelivery) {
        list.add(PlaceAmenityUi(R.drawable.ic_delivery, "Giao hàng tận nơi"))
    }
    val capDisplay = capacityText ?: if (hasParking) "Có bãi đỗ xe" else null
    if (capDisplay != null) {
        list.add(PlaceAmenityUi(R.drawable.ic_user, capDisplay))
    }
    val paymentDisplay = when {
        payments.isNotEmpty() -> payments.joinToString(", ")
        place.minPrice > 0 || place.maxPrice > 0 -> "Tiền mặt / Chuyển khoản"
        else -> null
    }
    if (paymentDisplay != null) {
        list.add(PlaceAmenityUi(R.drawable.ic_money, paymentDisplay))
    }
    return list
}
