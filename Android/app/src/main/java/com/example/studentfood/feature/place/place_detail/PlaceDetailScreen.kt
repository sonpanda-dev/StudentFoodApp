package com.example.studentfood.feature.place.place_detail

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.studentfood.R
import com.example.studentfood.domain.model.place.MenuItem
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.domain.model.place.PlaceContribution
import com.example.studentfood.domain.model.place.PlaceHighlight
import com.example.studentfood.domain.model.place.Promotion
import com.example.studentfood.core.ui.theme.StudentBottomSheetShape
import com.example.studentfood.core.ui.theme.StudentTheme
import kotlinx.coroutines.delay
import java.util.Locale


@Composable
fun PlaceDetailScreen(
    uiState: PlaceDetailUiState,
    autoScrollEnabled: Boolean,
    bannerSyncPage: Int?,
    onBannerSyncConsumed: () -> Unit,
    onBackClick: () -> Unit,
    onDirectionClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onShareClick: () -> Unit,
    onReportClick: () -> Unit,
    onSuggestClick: () -> Unit,
    onBannerClick: (Int) -> Unit,
    onReviewClick: () -> Unit,
    onCheckInClick: () -> Unit,
    onPhoneClick: (String) -> Unit,
    onWebsiteClick: (String) -> Unit,
    onDescriptionClick: () -> Unit,
    onHighlightClick: (PlaceHighlight) -> Unit,
    onAddHighlightClick: () -> Unit,
    onPhotoFilterSelect: (CommunityPhotoFilter) -> Unit,
    onCommunityPhotoClick: (PlaceContribution) -> Unit,
    onContributeImageClick: () -> Unit,
    onMenuCategorySelect: (Int) -> Unit,
    onMenuItemLikeClick: (MenuItem) -> Unit,
    onContributeMenuClick: () -> Unit,
    onToggleSaveDeal: (Promotion) -> Unit = {},
    onVoteDealValid: (Promotion) -> Unit = {},
    onVoteDealExpired: (Promotion) -> Unit = {},
    onShareDeal: (Promotion) -> Unit = {},
    onContributeDealClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val bannerList = uiState.bannerUrls.ifEmpty { listOf("android.resource://placeholder") }
    val pagerState = rememberPagerState(pageCount = { bannerList.size })

    LaunchedEffect(bannerSyncPage, bannerList.size) {
        if (bannerSyncPage != null && bannerList.isNotEmpty()) {
            val target = bannerSyncPage.coerceIn(0, bannerList.lastIndex)
            pagerState.scrollToPage(target)
            onBannerSyncConsumed()
        }
    }

    // Auto-scroll banner every 3s
    LaunchedEffect(autoScrollEnabled, bannerList.size, pagerState.isScrollInProgress) {
        if (!autoScrollEnabled || bannerList.size <= 1 || pagerState.isScrollInProgress) return@LaunchedEffect
        while (true) {
            delay(3000L)
            if (!pagerState.isScrollInProgress && bannerList.size > 1) {
                val next = (pagerState.currentPage + 1) % bannerList.size
                pagerState.animateScrollToPage(next)
            }
        }
    }

    val isTablet = LocalConfiguration.current.screenWidthDp >= 600

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (uiState.isLoading && uiState.place == null) {
            PlaceDetailShimmerLoading(onBackClick = onBackClick)
        } else if (isTablet) {
            Row(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .weight(0.46f)
                        .fillMaxHeight()
                ) {
                    PlaceHeroBanner(
                        bannerUrls = uiState.bannerUrls,
                        typeBadge = uiState.typeBadge,
                        pagerState = pagerState,
                        onBannerClick = onBannerClick,
                        modifier = Modifier.fillMaxSize()
                    )
                    PlaceDetailTopBar(
                        placeName = uiState.placeName,
                        isFavorite = uiState.isFavorite,
                        scrolledPastBanner = false,
                        onBackClick = onBackClick,
                        onDirectionClick = onDirectionClick,
                        onFavoriteClick = onFavoriteClick,
                        onShareClick = onShareClick,
                        onReportClick = onReportClick,
                        onSuggestClick = onSuggestClick,
                        modifier = Modifier.align(Alignment.TopCenter)
                    )
                }

                PlaceDetailBodyList(
                    uiState = uiState,
                    includeTopBanner = false,
                    pagerState = pagerState,
                    onBannerClick = onBannerClick,
                    onReviewClick = onReviewClick,
                    onCheckInClick = onCheckInClick,
                    onPhoneClick = onPhoneClick,
                    onWebsiteClick = onWebsiteClick,
                    onDescriptionClick = onDescriptionClick,
                    onHighlightClick = onHighlightClick,
                    onAddHighlightClick = onAddHighlightClick,
                    onPhotoFilterSelect = onPhotoFilterSelect,
                    onCommunityPhotoClick = onCommunityPhotoClick,
                    onContributeImageClick = onContributeImageClick,
                    onMenuCategorySelect = onMenuCategorySelect,
                    onMenuItemLikeClick = onMenuItemLikeClick,
                    onContributeMenuClick = onContributeMenuClick,
                    onToggleSaveDeal = onToggleSaveDeal,
                    onVoteDealValid = onVoteDealValid,
                    onVoteDealExpired = onVoteDealExpired,
                    onShareDeal = onShareDeal,
                    onContributeDealClick = onContributeDealClick,
                    modifier = Modifier
                        .weight(0.54f)
                        .fillMaxHeight()
                        .statusBarsPadding()
                )
            }
        } else {
            val listState = rememberLazyListState()
            val scrolledPastBanner by remember {
                derivedStateOf {
                    listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 380
                }
            }

            Box(modifier = Modifier.fillMaxSize()) {
                PlaceDetailBodyList(
                    uiState = uiState,
                    includeTopBanner = true,
                    pagerState = pagerState,
                    listState = listState,
                    onBannerClick = onBannerClick,
                    onReviewClick = onReviewClick,
                    onCheckInClick = onCheckInClick,
                    onPhoneClick = onPhoneClick,
                    onWebsiteClick = onWebsiteClick,
                    onDescriptionClick = onDescriptionClick,
                    onHighlightClick = onHighlightClick,
                    onAddHighlightClick = onAddHighlightClick,
                    onPhotoFilterSelect = onPhotoFilterSelect,
                    onCommunityPhotoClick = onCommunityPhotoClick,
                    onContributeImageClick = onContributeImageClick,
                    onMenuCategorySelect = onMenuCategorySelect,
                    onMenuItemLikeClick = onMenuItemLikeClick,
                    onContributeMenuClick = onContributeMenuClick,
                    onToggleSaveDeal = onToggleSaveDeal,
                    onVoteDealValid = onVoteDealValid,
                    onVoteDealExpired = onVoteDealExpired,
                    onShareDeal = onShareDeal,
                    onContributeDealClick = onContributeDealClick,
                    modifier = Modifier.fillMaxSize()
                )

                PlaceDetailTopBar(
                    placeName = uiState.placeName,
                    isFavorite = uiState.isFavorite,
                    scrolledPastBanner = scrolledPastBanner,
                    onBackClick = onBackClick,
                    onDirectionClick = onDirectionClick,
                    onFavoriteClick = onFavoriteClick,
                    onShareClick = onShareClick,
                    onReportClick = onReportClick,
                    onSuggestClick = onSuggestClick,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }
        }
    }
}

// ==================== TOP BAR ====================

@Composable
private fun PlaceDetailTopBar(
    placeName: String,
    isFavorite: Boolean,
    scrolledPastBanner: Boolean,
    onBackClick: () -> Unit,
    onDirectionClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onShareClick: () -> Unit,
    onReportClick: () -> Unit,
    onSuggestClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }
    var favPulse by remember { mutableStateOf(false) }
    val favScale by animateFloatAsState(
        targetValue = if (favPulse) 1.22f else 1f,
        animationSpec = tween(120),
        finishedListener = { favPulse = false },
        label = "favScale"
    )

    val containerBg = if (scrolledPastBanner) {
        MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
    } else {
        Color.Transparent
    }

    Surface(
        color = containerBg,
        shadowElevation = if (scrolledPastBanner) 2.dp else 0.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ToolbarCircleButton(
                scrolledPastBanner = scrolledPastBanner,
                onClick = onBackClick
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Quay lại",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }

            if (scrolledPastBanner) {
                Text(
                    text = placeName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 10.dp)
                )
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ToolbarCircleButton(
                    scrolledPastBanner = scrolledPastBanner,
                    onClick = onDirectionClick
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_direction),
                        contentDescription = "Chỉ đường",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }

                ToolbarCircleButton(
                    scrolledPastBanner = scrolledPastBanner,
                    onClick = {
                        favPulse = true
                        onFavoriteClick()
                    }
                ) {
                    Icon(
                        painter = painterResource(
                            if (isFavorite) R.drawable.ic_favorite_done else R.drawable.ic_favorite
                        ),
                        contentDescription = "Yêu thích",
                        tint = if (isFavorite) StudentTheme.colors.favoriteRed else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .size(20.dp)
                            .scale(favScale)
                    )
                }

                Box {
                    ToolbarCircleButton(
                        scrolledPastBanner = scrolledPastBanner,
                        onClick = { menuExpanded = true }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "Tùy chọn",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Chia sẻ địa điểm") },
                            onClick = {
                                menuExpanded = false
                                onShareClick()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Báo cáo địa điểm") },
                            onClick = {
                                menuExpanded = false
                                onReportClick()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Gợi ý địa điểm mới") },
                            onClick = {
                                menuExpanded = false
                                onSuggestClick()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolbarCircleButton(
    scrolledPastBanner: Boolean,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (scrolledPastBanner) {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
        } else {
            MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)
        },
        shadowElevation = if (scrolledPastBanner) 0.dp else 2.dp,
        modifier = Modifier.size(38.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}

// ==================== HERO BANNER ====================

@Composable
private fun PlaceHeroBanner(
    bannerUrls: List<String>,
    typeBadge: String,
    pagerState: PagerState,
    onBannerClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        if (bannerUrls.isEmpty()) {
            AsyncImage(
                model = R.drawable.img_place_default,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                AsyncImage(
                    model = bannerUrls[page],
                    contentDescription = "Ảnh quán ${page + 1}",
                    placeholder = painterResource(R.drawable.img_place_default),
                    error = painterResource(R.drawable.img_place_default),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { onBannerClick(page) }
                )
            }
        }

        // Subtle bottom gradient for badge & dots legibility
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.45f))
                    )
                )
        )

        // Type badge (bottom-start)
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.94f),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 14.dp, bottom = 30.dp)
        ) {
            Text(
                text = typeBadge,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }

        // Indicator dots (bottom-center)
        if (bannerUrls.size > 1) {
            val dotCount = bannerUrls.size.coerceAtMost(8)
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 32.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(dotCount) { idx ->
                    val active = pagerState.currentPage % dotCount == idx
                    Box(
                        modifier = Modifier
                            .size(if (active) 7.dp else 5.dp)
                            .clip(CircleShape)
                            .background(
                                if (active) Color.White else Color.White.copy(alpha = 0.45f)
                            )
                    )
                }
            }
        }
    }
}

// ==================== BODY SECTIONS ====================

@Composable
private fun PlaceDetailBodyList(
    uiState: PlaceDetailUiState,
    includeTopBanner: Boolean,
    pagerState: PagerState,
    onBannerClick: (Int) -> Unit,
    onReviewClick: () -> Unit,
    onCheckInClick: () -> Unit,
    onPhoneClick: (String) -> Unit,
    onWebsiteClick: (String) -> Unit,
    onDescriptionClick: () -> Unit,
    onHighlightClick: (PlaceHighlight) -> Unit,
    onAddHighlightClick: () -> Unit,
    onPhotoFilterSelect: (CommunityPhotoFilter) -> Unit,
    onCommunityPhotoClick: (PlaceContribution) -> Unit,
    onContributeImageClick: () -> Unit,
    onMenuCategorySelect: (Int) -> Unit,
    onMenuItemLikeClick: (MenuItem) -> Unit,
    onContributeMenuClick: () -> Unit,
    onToggleSaveDeal: (Promotion) -> Unit = {},
    onVoteDealValid: (Promotion) -> Unit = {},
    onVoteDealExpired: (Promotion) -> Unit = {},
    onShareDeal: (Promotion) -> Unit = {},
    onContributeDealClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    listState: androidx.compose.foundation.lazy.LazyListState = rememberLazyListState()
) {
    val dimens = StudentTheme.dimens

    LazyColumn(
        state = listState,
        modifier = modifier
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding(),
        contentPadding = PaddingValues(bottom = dimens.spacing2xl)
    ) {
        if (includeTopBanner) {
            item(key = "hero_banner") {
                PlaceHeroBanner(
                    bannerUrls = uiState.bannerUrls,
                    typeBadge = uiState.typeBadge,
                    pagerState = pagerState,
                    onBannerClick = onBannerClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(265.dp)
                )
            }
        }

        // Main sheet header (Place name, price, rating/distance/status, check-in)
        item(key = "sheet_header") {
            Surface(
                shape = if (includeTopBanner) StudentBottomSheetShape() else RoundedCornerShape(0.dp),
                color = MaterialTheme.colorScheme.background,
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (includeTopBanner) Modifier.offset(y = (-20).dp) else Modifier)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = dimens.spacingS, bottom = dimens.spacingXs)
                ) {
                    if (includeTopBanner) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .padding(vertical = 6.dp)
                                .width(dimens.handleWidth)
                                .height(dimens.handleHeight)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.outlineVariant)
                        )
                    }

                    Text(
                        text = uiState.placeName,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = dimens.spacingM)
                    )

                    if (!uiState.priceRange.isNullOrBlank()) {
                        Text(
                            text = uiState.priceRange,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(
                                start = dimens.spacingM,
                                end = dimens.spacingM,
                                top = dimens.spacing2xs
                            )
                        )
                    }

                    // Rating card + Distance + Open Status Chip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = dimens.spacingM,
                                end = dimens.spacingM,
                                top = dimens.spacingM
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RatingSummaryPill(
                            rating = uiState.rating,
                            totalReviews = uiState.totalReviews,
                            onClick = onReviewClick
                        )

                        if (uiState.distanceDisplay.isNotBlank()) {
                            Spacer(modifier = Modifier.width(dimens.spacingM))
                            Icon(
                                painter = painterResource(R.drawable.ic_location),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(dimens.iconS)
                            )
                            Spacer(modifier = Modifier.width(dimens.spacing3xs))
                            Text(
                                text = uiState.distanceDisplay,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1
                            )
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        OpenStatusChip(status = uiState.openStatus)
                    }

                    // Full-width Check-in button
                    val checkInBase = stringResource(R.string.btn_check_in)
                    val checkInLabel = if (uiState.checkInCount > 0) {
                        "$checkInBase (Đã ghé ${uiState.checkInCount} lần)"
                    } else {
                        checkInBase
                    }

                    Button(
                        onClick = onCheckInClick,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = dimens.spacingM,
                                end = dimens.spacingM,
                                top = dimens.spacingM
                            )
                            .height(dimens.buttonHeightDefault)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_location),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(dimens.spacingS))
                        Text(
                            text = checkInLabel,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        // Campus Territory ("Quán ruột của trường") Card
        item(key = "campus_territory_card") {
            CampusTerritoryCard(
                territory = uiState.campusTerritory,
                onCheckInClick = onCheckInClick,
                modifier = Modifier.padding(
                    start = dimens.spacingXs,
                    end = dimens.spacingXs,
                    bottom = dimens.spacingS
                )
            )
        }

        // Quick Info Card
        item(key = "quick_info_card") {
            QuickInfoCard(
                uiState = uiState,
                onPhoneClick = onPhoneClick,
                onWebsiteClick = onWebsiteClick,
                modifier = Modifier.padding(horizontal = dimens.spacingXs)
            )
        }

        // Bảng tin Ưu đãi / Deal tại quán (lưu để nhớ đi ăn + cộng đồng xác nhận còn áp dụng/đã hết)
        item(key = "deals_bulletin_card") {
            Spacer(modifier = Modifier.height(dimens.spacingS))
            PlaceDealsBulletinCard(
                deals = uiState.deals,
                onToggleSave = onToggleSaveDeal,
                onVoteStillValid = onVoteDealValid,
                onVoteExpired = onVoteDealExpired,
                onShareDeal = onShareDeal,
                onContributeDealClick = onContributeDealClick,
                modifier = Modifier.padding(horizontal = dimens.spacingXs)
            )
        }

        // Description + Gallery Card
        item(key = "description_card") {
            Spacer(modifier = Modifier.height(dimens.spacingS))
            DescriptionGalleryCard(
                description = uiState.description,
                imageUrls = uiState.descriptionImageUrls,
                onClick = onDescriptionClick,
                modifier = Modifier.padding(horizontal = dimens.spacingXs)
            )
        }

        // Highlights Card (only shown if hasHighlights || isOwner)
        if (uiState.highlights.isNotEmpty() || uiState.isOwner) {
            item(key = "highlights_card") {
                Spacer(modifier = Modifier.height(dimens.spacingS))
                HighlightsCard(
                    highlights = uiState.highlights,
                    isOwner = uiState.isOwner,
                    onHighlightClick = onHighlightClick,
                    onAddClick = onAddHighlightClick,
                    modifier = Modifier.padding(horizontal = dimens.spacingXs)
                )
            }
        }

        // Empty Review CTA Card
        if (uiState.totalReviews == 0 || uiState.rating <= 0f) {
            item(key = "empty_review_cta") {
                Spacer(modifier = Modifier.height(dimens.spacingS))
                EmptyReviewCtaCard(
                    onWriteReviewClick = onReviewClick,
                    modifier = Modifier.padding(horizontal = dimens.spacingXs)
                )
            }
        }

        // Community Photos Card
        item(key = "community_photos_card") {
            Spacer(modifier = Modifier.height(dimens.spacingS))
            CommunityPhotosCard(
                totalCount = uiState.allContributions.size,
                filteredPhotos = uiState.filteredContributions,
                selectedFilter = uiState.selectedPhotoFilter,
                onFilterSelect = onPhotoFilterSelect,
                onPhotoClick = onCommunityPhotoClick,
                onContributeClick = onContributeImageClick,
                modifier = Modifier.padding(horizontal = dimens.spacingXs)
            )
        }

        // Menu Card
        item(key = "menu_card") {
            Spacer(modifier = Modifier.height(dimens.spacingS))
            MenuSectionCard(
                categories = uiState.menuCategories,
                selectedCategoryIndex = uiState.selectedMenuCategoryIndex,
                items = uiState.currentMenuItems,
                likedCounts = uiState.likedMenuItemCounts,
                onCategorySelect = onMenuCategorySelect,
                onLikeClick = onMenuItemLikeClick,
                onContributeMenuClick = onContributeMenuClick,
                modifier = Modifier.padding(horizontal = dimens.spacingXs)
            )
        }
    }
}

// ==================== SUB-COMPONENTS ====================

@Composable
private fun RatingSummaryPill(
    rating: Float,
    totalReviews: Int,
    onClick: () -> Unit
) {
    val dimens = StudentTheme.dimens
    val ratingText = if (totalReviews > 0 && rating > 0f) {
        String.format(Locale.getDefault(), "%.1f", rating)
    } else {
        "Mới"
    }

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(dimens.radiusM),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = dimens.spacingM, vertical = dimens.spacingXs),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_star),
                contentDescription = null,
                tint = StudentTheme.colors.starGold,
                modifier = Modifier.size(dimens.iconS)
            )
            Spacer(modifier = Modifier.width(dimens.spacingXs))
            Text(
                text = ratingText,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Box(
                modifier = Modifier
                    .padding(horizontal = dimens.spacingS)
                    .width(1.dp)
                    .height(dimens.iconS)
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )
            Text(
                text = "$totalReviews ${stringResource(R.string.label_reviews_count_suffix)}",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun OpenStatusChip(status: PlaceOpenStatus) {
    val colors = StudentTheme.colors
    val (fg, bg) = when (status.type) {
        PlaceOpenStatus.Type.OPEN -> colors.statusOpen to colors.statusOpenContainer
        PlaceOpenStatus.Type.CLOSING_SOON,
        PlaceOpenStatus.Type.CLOSING_IN_MINUTES -> colors.statusClosing to colors.statusClosingContainer
        PlaceOpenStatus.Type.CLOSED,
        PlaceOpenStatus.Type.UNAVAILABLE -> colors.statusClosed to colors.statusClosedContainer
        PlaceOpenStatus.Type.UNKNOWN -> colors.statusUnknown to MaterialTheme.colorScheme.surfaceVariant
    }

    Surface(
        shape = CircleShape,
        color = bg,
        border = BorderStroke(1.dp, fg)
    ) {
        Text(
            text = status.label ?: "Chưa rõ",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = fg,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun CampusTerritoryCard(
    territory: CampusTerritoryUi?,
    onCheckInClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    val studentColors = StudentTheme.colors

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimens.radiusL),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimens.spacingM)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = studentColors.brandSoftContainer
                ) {
                    Text(
                        text = if (territory != null) "🚩 QUÁN RUỘT ${territory.dominantShortName}" else "🚩 CHƯA CÓ TRƯỜNG CẮM CỜ",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = studentColors.brandText,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                if (territory != null) {
                    Text(
                        text = "${territory.dominantScore} điểm (30 ngày)",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            }

            Spacer(modifier = Modifier.height(dimens.spacingS))

            if (territory != null) {
                Text(
                    text = "Sinh viên ${territory.dominantName} đang giữ cờ tại quán này!",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                val challengeLine = if (!territory.runnerUpShortName.isNullOrBlank()) {
                    "Trường ${territory.runnerUpShortName} cần thêm ${territory.pointsToFlip} điểm để cướp cờ • Check-in (+5đ) hoặc Review (+15đ)"
                } else {
                    "Check-in (+5đ) hoặc viết Review (+15đ) để giữ cờ hoặc cướp cờ cho trường bạn!"
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = challengeLine,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (territory.breakdown.size > 1) {
                    Spacer(modifier = Modifier.height(dimens.spacingS))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        territory.breakdown.take(3).forEachIndexed { idx, item ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (idx == 0) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                }
                            ) {
                                Text(
                                    text = "#${idx + 1} ${item.shortName} • ${item.activityScore}đ",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (idx == 0) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (idx == 0) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            } else {
                Text(
                    text = "Hãy là người đầu tiên Check-in (+5đ) hoặc Review (+15đ) để cắm cờ cho trường của bạn tại quán này!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(dimens.spacingS))
                Surface(
                    shape = CircleShape,
                    color = studentColors.brandSoftContainer,
                    modifier = Modifier.clickable(onClick = onCheckInClick)
                ) {
                    Text(
                        text = "Cắm cờ ngay (+5 điểm)",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = studentColors.brandText,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickInfoCard(
    uiState: PlaceDetailUiState,
    onPhoneClick: (String) -> Unit,
    onWebsiteClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    Card(
        shape = RoundedCornerShape(dimens.radiusL),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimens.spacingM)
        ) {
            Text(
                text = "Thông tin địa điểm",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Thông tin được cung cấp từ địa điểm",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = dimens.spacing3xs)
            )

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier.padding(vertical = dimens.spacingM)
            )

            Column(verticalArrangement = Arrangement.spacedBy(dimens.spacingM)) {
                uiState.address?.let { addr ->
                    PlaceInfoRow(
                        iconRes = R.drawable.ic_location,
                        label = "Địa chỉ",
                        value = addr,
                        maxLines = 2
                    )
                }
                uiState.phone?.let { phone ->
                    PlaceInfoRow(
                        iconRes = R.drawable.ic_phone,
                        label = "Điện thoại",
                        value = phone,
                        valueColor = MaterialTheme.colorScheme.primary,
                        onClick = { onPhoneClick(phone) }
                    )
                }
                uiState.website?.let { web ->
                    PlaceInfoRow(
                        iconRes = R.drawable.ic_global,
                        label = "Website",
                        value = web,
                        valueColor = MaterialTheme.colorScheme.tertiary,
                        onClick = { onWebsiteClick(web) }
                    )
                }
                uiState.openingHours?.let { hours ->
                    PlaceInfoRow(
                        iconRes = R.drawable.ic_time,
                        label = "Giờ giấc",
                        value = hours
                    )
                }
                uiState.cuisine?.let { cuisine ->
                    PlaceInfoRow(
                        iconRes = R.drawable.ic_place,
                        label = "Ẩm thực",
                        value = cuisine
                    )
                }
            }

            if (uiState.amenities.isNotEmpty()) {
                Spacer(modifier = Modifier.height(dimens.spacingXl))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Tiện ích & dịch vụ",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Thông tin",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(dimens.spacingS))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)
                ) {
                    uiState.amenities.forEach { amenity ->
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    painter = painterResource(amenity.iconRes),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = amenity.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaceInfoRow(
    @DrawableRes iconRes: Int,
    label: String,
    value: String,
    maxLines: Int = 1,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    onClick: (() -> Unit)? = null
) {
    val dimens = StudentTheme.dimens
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(dimens.radiusM),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
            modifier = Modifier.size(dimens.avatarSizeL)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(dimens.iconM)
                )
            }
        }
        Spacer(modifier = Modifier.width(dimens.spacingM))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = valueColor,
                maxLines = maxLines,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = dimens.spacing3xs)
            )
        }
    }
}

@Composable
private fun DescriptionGalleryCard(
    description: String?,
    imageUrls: List<String>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    val hasContent = !description.isNullOrBlank() || imageUrls.isNotEmpty()

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(dimens.radiusL),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimens.spacingM)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Giới thiệu",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Thông tin về địa điểm",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = dimens.spacing3xs)
                    )
                }
                if (hasContent) {
                    Text(
                        text = "Xem thêm",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onClick)
                            .padding(horizontal = dimens.spacingXs, vertical = dimens.spacingS)
                    )
                }
            }

            if (!hasContent) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = dimens.spacingL),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_place),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Chưa có thông tin giới thiệu",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                if (!description.isNullOrBlank()) {
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = dimens.spacingS)
                    )
                }
                if (imageUrls.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(dimens.spacingM))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)
                    ) {
                        items(imageUrls) { url ->
                            AsyncImage(
                                model = url,
                                contentDescription = null,
                                placeholder = painterResource(R.drawable.ic_placeholder),
                                error = painterResource(R.drawable.ic_placeholder),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(width = 112.dp, height = 88.dp)
                                    .clip(RoundedCornerShape(dimens.radiusM))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable(onClick = onClick)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HighlightsCard(
    highlights: List<PlaceHighlight>,
    isOwner: Boolean,
    onHighlightClick: (PlaceHighlight) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    Card(
        shape = RoundedCornerShape(dimens.radiusL),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = dimens.spacingM)
        ) {
            Text(
                text = "Tin nổi bật",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = dimens.spacingL)
            )
            Spacer(modifier = Modifier.height(dimens.spacingS))
            LazyRow(
                contentPadding = PaddingValues(horizontal = dimens.spacingL),
                horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)
            ) {
                items(
                    items = highlights,
                    key = { it.id ?: it.hashCode().toString() }
                ) { item ->
                    Card(
                        onClick = { onHighlightClick(item) },
                        shape = RoundedCornerShape(dimens.radiusM),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        modifier = Modifier
                            .width(dimens.cardHighlightWidth)
                            .height(190.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            AsyncImage(
                                model = item.coverImageUrl?.takeIf { it.isNotBlank() }
                                    ?: R.drawable.ic_placeholder,
                                contentDescription = item.title,
                                placeholder = painterResource(R.drawable.ic_placeholder),
                                error = painterResource(R.drawable.ic_placeholder),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(72.dp)
                                    .align(Alignment.BottomCenter)
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f))
                                        )
                                    )
                            )
                            Text(
                                text = item.title.orEmpty(),
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(dimens.spacingS)
                            )
                        }
                    }
                }

                if (isOwner) {
                    item(key = "add_highlight") {
                        Card(
                            onClick = onAddClick,
                            shape = RoundedCornerShape(dimens.radiusM),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .width(124.dp)
                                .height(190.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = "Thêm tin nổi bật",
                                            tint = MaterialTheme.colorScheme.onPrimary
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Thêm tin",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyReviewCtaCard(
    onWriteReviewClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    Card(
        onClick = onWriteReviewClick,
        shape = RoundedCornerShape(dimens.radiusL),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primaryContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimens.spacingXl),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                modifier = Modifier.size(68.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(R.drawable.ic_star),
                        contentDescription = null,
                        tint = StudentTheme.colors.starGold,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(dimens.spacingM))
            Text(
                text = "Chưa có đánh giá nào",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(dimens.spacingXs))
            Text(
                text = "Hãy là người đầu tiên chia sẻ cảm nhận về quán ăn này để giúp cộng đồng sinh viên cùng biết nhé!",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(dimens.spacingL))
            Button(
                onClick = onWriteReviewClick,
                shape = RoundedCornerShape(dimens.radiusM),
                contentPadding = PaddingValues(horizontal = dimens.spacingL, vertical = dimens.spacingS)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_edit),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Viết đánh giá ngay")
            }
        }
    }
}

@Composable
private fun CommunityPhotosCard(
    totalCount: Int,
    filteredPhotos: List<PlaceContribution>,
    selectedFilter: CommunityPhotoFilter,
    onFilterSelect: (CommunityPhotoFilter) -> Unit,
    onPhotoClick: (PlaceContribution) -> Unit,
    onContributeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    Card(
        shape = RoundedCornerShape(dimens.radiusL),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimens.spacingM)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (totalCount > 0) "Ảnh từ cộng đồng ($totalCount)" else "Ảnh từ cộng đồng",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = onContributeClick,
                    shape = RoundedCornerShape(dimens.radiusM),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_camera),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Đóng góp",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Category Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = dimens.spacingS)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CommunityPhotoFilter.entries.forEach { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { onFilterSelect(filter) },
                        label = { Text(filter.label) }
                    )
                }
            }

            if (filteredPhotos.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = dimens.spacingM),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_camera),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(dimens.iconXl)
                    )
                    Spacer(modifier = Modifier.height(dimens.spacingXs))
                    Text(
                        text = "Chưa có ảnh nào. Hãy là người đầu tiên đóng góp ảnh nhé!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(dimens.spacingS))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)
                ) {
                    items(
                        items = filteredPhotos,
                        key = { it.contributionId ?: it.hashCode().toString() }
                    ) { contribution ->
                        CommunityPhotoTile(
                            contribution = contribution,
                            onClick = { onPhotoClick(contribution) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CommunityPhotoTile(
    contribution: PlaceContribution,
    onClick: () -> Unit
) {
    val dimens = StudentTheme.dimens
    val tagText = when (contribution.category) {
        PlaceContribution.ImageCategory.FOOD -> "Món ăn"
        PlaceContribution.ImageCategory.MENU -> "Menu"
        PlaceContribution.ImageCategory.EXTERIOR -> "Mặt tiền"
        PlaceContribution.ImageCategory.INTERIOR -> "Không gian"
        else -> "Ảnh"
    }
    val authorText = contribution.userName?.takeIf { it.isNotBlank() }?.let { "Bởi $it" } ?: "Cộng đồng"

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(dimens.radiusM),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .width(120.dp)
            .height(130.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = contribution.imageUrl,
                contentDescription = tagText,
                placeholder = painterResource(R.drawable.ic_placeholder),
                error = painterResource(R.drawable.ic_placeholder),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = Color.Black.copy(alpha = 0.58f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(dimens.spacingXs)
            ) {
                Text(
                    text = tagText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.68f))
                        )
                    )
            )
            Text(
                text = authorText,
                fontSize = 11.sp,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = dimens.spacingXs, vertical = dimens.spacingXs)
            )
        }
    }
}

@Composable
private fun MenuSectionCard(
    categories: List<String>,
    selectedCategoryIndex: Int,
    items: List<MenuItem>,
    likedCounts: Map<String, Int>,
    onCategorySelect: (Int) -> Unit,
    onLikeClick: (MenuItem) -> Unit,
    onContributeMenuClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    Card(
        shape = RoundedCornerShape(dimens.radiusL),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = dimens.spacingM, bottom = dimens.spacingM)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimens.spacingL),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.title_menu),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "+ Đóng góp món",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onContributeMenuClick)
                        .padding(horizontal = dimens.spacingS, vertical = dimens.spacingXs)
                )
            }

            if (categories.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = dimens.spacingL, vertical = dimens.spacingL),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_menu),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(dimens.spacingS))
                    Text(
                        text = "Quán chưa có thực đơn",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(dimens.spacing2xs))
                    Text(
                        text = "Hãy là người đầu tiên đóng góp món ăn để chia sẻ thông tin cho các bạn sinh viên và nhận ngay 10 điểm thưởng!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(dimens.spacingM))
                    Button(
                        onClick = onContributeMenuClick,
                        shape = RoundedCornerShape(dimens.radiusM)
                    ) {
                        Text("🍲 Đóng góp món ăn")
                    }
                }
            } else {
                val safeSelected = selectedCategoryIndex.coerceIn(0, categories.lastIndex)
                ScrollableTabRow(
                    selectedTabIndex = safeSelected,
                    containerColor = Color.Transparent,
                    edgePadding = dimens.spacingL,
                    modifier = Modifier.padding(top = dimens.spacingXs)
                ) {
                    categories.forEachIndexed { idx, title ->
                        Tab(
                            selected = idx == safeSelected,
                            onClick = { onCategorySelect(idx) },
                            text = {
                                Text(
                                    text = title,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(dimens.spacingS))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = dimens.spacingS),
                    verticalArrangement = Arrangement.spacedBy(dimens.spacingXs)
                ) {
                    items.forEach { item ->
                        val itemKey = item.itemId ?: item.itemName ?: item.hashCode().toString()
                        val displayLikes = likedCounts[itemKey] ?: item.likes
                        PlaceMenuItemRow(
                            item = item,
                            likesCount = displayLikes,
                            onLikeClick = { onLikeClick(item) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaceMenuItemRow(
    item: MenuItem,
    likesCount: Int,
    onLikeClick: () -> Unit
) {
    val dimens = StudentTheme.dimens
    val rawPrice = item.getFormattedPrice().trim()
    val priceDisplay = if (rawPrice.isEmpty() || rawPrice.equals("Miễn phí", ignoreCase = true)) {
        "Chưa cập nhật giá"
    } else {
        rawPrice
    }

    Card(
        shape = RoundedCornerShape(dimens.radiusM),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimens.spacingS),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = item.imageUrl?.takeIf { it.isNotBlank() } ?: R.drawable.ic_placeholder,
                contentDescription = item.itemName,
                placeholder = painterResource(R.drawable.ic_placeholder),
                error = painterResource(R.drawable.ic_placeholder),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(68.dp)
                    .clip(RoundedCornerShape(dimens.radiusM))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = dimens.spacingM, end = dimens.spacing2xs)
            ) {
                Text(
                    text = item.itemName.orEmpty(),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!item.description.isNullOrBlank()) {
                    Text(
                        text = item.description!!.trim(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = dimens.spacing3xs)
                    )
                }
                Text(
                    text = priceDisplay,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = dimens.spacing2xs)
                )
            }

            Column(
                modifier = Modifier
                    .width(dimens.avatarSizeL)
                    .clip(RoundedCornerShape(dimens.radiusS))
                    .clickable(onClick = onLikeClick)
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_favorite),
                    contentDescription = "Yêu thích món ăn",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(dimens.iconM)
                )
                Text(
                    text = likesCount.toString(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun PlaceDetailShimmerLoading(onBackClick: () -> Unit) {
    val base = StudentTheme.colors.shimmerBase
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .background(base)
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(12.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f))
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Quay lại"
                )
            }
        }
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .height(24.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(base)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.45f)
                    .height(16.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(base)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(CircleShape)
                    .background(base)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(base)
            )
        }
    }
}

// ==================== PREVIEWS ====================

private fun samplePlaceDetailState(): PlaceDetailUiState {
    val sampleMenu = listOf(
        MenuItem().apply {
            itemId = "m1"
            itemName = "Phở bò tái chín"
            description = "Nước dùng ninh xương 12 tiếng, thịt bò tươi mềm"
            price = 45000.0
            likes = 18
        },
        MenuItem().apply {
            itemId = "m2"
            itemName = "Phở gà ta xé phay"
            description = "Gà ta thả vườn, lá chanh thơm"
            price = 40000.0
            likes = 9
        }
    )
    return PlaceDetailUiState(
        place = Place().apply {
            placeId = "p1"
            name = "Phở Gia Truyền Bát Đàn"
        },
        placeName = "Phở Gia Truyền Bát Đàn",
        typeBadge = "Nhà hàng",
        priceRange = "35,000đ - 65,000đ",
        rating = 4.8f,
        totalReviews = 128,
        distanceDisplay = "650 m",
        openStatus = PlaceOpenStatus.from("07:00 - 22:00", true),
        isFavorite = true,
        checkInCount = 2,
        address = "49 Bát Đàn, Hoàn Kiếm, Hà Nội",
        phone = "0987 654 321",
        website = "phobatdan.vn",
        openingHours = "07:00 - 22:00",
        cuisine = "Phở Việt Nam",
        amenities = listOf(
            PlaceAmenityUi(R.drawable.ic_place_wifi, "Wi-Fi miễn phí"),
            PlaceAmenityUi(R.drawable.ic_delivery, "Giao hàng tận nơi"),
            PlaceAmenityUi(R.drawable.ic_money, "Tiền mặt / Chuyển khoản")
        ),
        description = "Quán phở truyền thống lâu đời với không gian sạch sẽ, giá sinh viên cực hợp lý.",
        highlights = listOf(
            PlaceHighlight().apply {
                id = "h1"
                title = "Giảm 15% cho sinh viên có thẻ"
            }
        ),
        menuGrouped = mapOf("Món chính" to sampleMenu, "Đồ uống" to emptyList())
    )
}

@Preview(showBackground = true, name = "PlaceDetailScreen - Light")
@Composable
private fun PlaceDetailScreenLightPreview() {
    StudentTheme(darkTheme = false) {
        PlaceDetailScreen(
            uiState = samplePlaceDetailState(),
            autoScrollEnabled = false,
            bannerSyncPage = null,
            onBannerSyncConsumed = {},
            onBackClick = {},
            onDirectionClick = {},
            onFavoriteClick = {},
            onShareClick = {},
            onReportClick = {},
            onSuggestClick = {},
            onBannerClick = {},
            onReviewClick = {},
            onCheckInClick = {},
            onPhoneClick = {},
            onWebsiteClick = {},
            onDescriptionClick = {},
            onHighlightClick = {},
            onAddHighlightClick = {},
            onPhotoFilterSelect = {},
            onCommunityPhotoClick = {},
            onContributeImageClick = {},
            onMenuCategorySelect = {},
            onMenuItemLikeClick = {},
            onContributeMenuClick = {}
        )
    }
}

@Preview(showBackground = true, name = "PlaceDetailScreen - Dark")
@Composable
private fun PlaceDetailScreenDarkPreview() {
    StudentTheme(darkTheme = true) {
        PlaceDetailScreen(
            uiState = samplePlaceDetailState(),
            autoScrollEnabled = false,
            bannerSyncPage = null,
            onBannerSyncConsumed = {},
            onBackClick = {},
            onDirectionClick = {},
            onFavoriteClick = {},
            onShareClick = {},
            onReportClick = {},
            onSuggestClick = {},
            onBannerClick = {},
            onReviewClick = {},
            onCheckInClick = {},
            onPhoneClick = {},
            onWebsiteClick = {},
            onDescriptionClick = {},
            onHighlightClick = {},
            onAddHighlightClick = {},
            onPhotoFilterSelect = {},
            onCommunityPhotoClick = {},
            onContributeImageClick = {},
            onMenuCategorySelect = {},
            onMenuItemLikeClick = {},
            onContributeMenuClick = {}
        )
    }
}
