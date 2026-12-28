package com.example.studentfood.feature.student.nearby

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddLocationAlt
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import com.example.studentfood.core.ui.components.StudentEmptyState
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studentfood.R
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.domain.model.user.University
import com.example.studentfood.feature.home.common.components.HomePlaceVerticalCard
import com.example.studentfood.core.ui.theme.StudentBottomSheetShape
import com.example.studentfood.core.ui.theme.StudentOutlinedSmallButton
import com.example.studentfood.core.ui.theme.StudentTheme
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Giao diện stateless cho màn hình Lân cận (Google Map + thanh tìm vị trí nổi + BottomSheet 3 nấc).
 */
@Composable
fun NearbyScreen(
    uiState: NearbyUiState,
    sheetSnap: NearbySheetSnap,
    onSheetSnapChange: (NearbySheetSnap) -> Unit,
    onSearchAddressClick: () -> Unit,
    onMyLocationClick: () -> Unit,
    onPinStreetFoodClick: () -> Unit = {},
    onCategorySelected: (String?) -> Unit,
    onSelectRadius: (Double) -> Unit = {},
    onSelectBudgetOption: (String) -> Unit = {},
    onSelectBudget: (Int?) -> Unit,
    onToggleDistanceUnder500m: () -> Unit,
    onToggleOpenNow: () -> Unit,
    onToggleOpenAfter22h: () -> Unit,
    onToggleHighRating: () -> Unit,
    onToggleStreetFoodOnly: () -> Unit,
    onToggleStudentDeal: () -> Unit,
    onToggleSortMode: () -> Unit,
    onSelectUniversity: (University?) -> Unit,
    onResetFilters: () -> Unit,
    onPlaceClick: (Place) -> Unit,
    onToggleGroupFriendly: () -> Unit = {},
    onToggleStudyFriendly: () -> Unit = {},
    onMapInsetsChanged: (topPaddingPx: Int, bottomPaddingPx: Int) -> Unit = { _, _ -> },
    mapContent: @Composable BoxScope.() -> Unit
) {
    val dimens = StudentTheme.dimens
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val parentHeightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)
        val navBarBottomPx = WindowInsets.navigationBars.getBottom(density).toFloat()
        val bottomNavReservePx = with(density) { 58.dp.toPx() } + navBarBottomPx
        val fabSizePx = with(density) { 46.dp.toPx() }
        val fabGapPx = with(density) { 12.dp.toPx() }

        var searchBarBottomPx by remember { mutableIntStateOf(with(density) { 84.dp.roundToPx() }) }

        // 3 mốc neo của BottomSheet (tọa độ Y từ đỉnh màn hình)
        val expandedTopPx = max(
            searchBarBottomPx.toFloat() + with(density) { 10.dp.toPx() },
            parentHeightPx * 0.13f
        )
        val collapsedPeekPx = with(density) { 156.dp.toPx() } + bottomNavReservePx
        val collapsedTopPx = (parentHeightPx - collapsedPeekPx)
            .coerceIn(expandedTopPx + with(density) { 120.dp.toPx() }, parentHeightPx - with(density) { 120.dp.toPx() })
        val halfTopPx = (parentHeightPx * 0.50f)
            .coerceIn(expandedTopPx + with(density) { 64.dp.toPx() }, collapsedTopPx)

        fun targetOffsetFor(snap: NearbySheetSnap): Float = when (snap) {
            NearbySheetSnap.EXPANDED -> expandedTopPx
            NearbySheetSnap.HALF -> halfTopPx
            NearbySheetSnap.COLLAPSED -> collapsedTopPx
        }

        val sheetOffsetY = remember { Animatable(targetOffsetFor(sheetSnap)) }
        var initializedHeight by remember { mutableFloatStateOf(0f) }

        // Đồng bộ lại vị trí khi kích thước màn hình ổn định hoặc khi sheetSnap đổi từ ngoài
        LaunchedEffect(parentHeightPx, searchBarBottomPx, sheetSnap) {
            val target = targetOffsetFor(sheetSnap)
            if (abs(initializedHeight - parentHeightPx) > 1f) {
                initializedHeight = parentHeightPx
                sheetOffsetY.snapTo(target)
            } else {
                sheetOffsetY.animateTo(
                    targetValue = target,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
        }

        // Báo ngược padding bản đồ để GoogleMap căn giữa khung nhìn
        val currentSheetTopPx = sheetOffsetY.value.coerceIn(expandedTopPx, collapsedTopPx)
        LaunchedEffect(currentSheetTopPx.roundToInt(), searchBarBottomPx, parentHeightPx) {
            val topPad = (searchBarBottomPx + with(density) { 8.dp.roundToPx() })
                .coerceIn(0, (parentHeightPx.toInt() - 16).coerceAtLeast(0))
            val bottomPad = (parentHeightPx - currentSheetTopPx).roundToInt()
                .coerceIn(0, (parentHeightPx.toInt() - topPad - 16).coerceAtLeast(0))
            onMapInsetsChanged(topPad, bottomPad)
        }

        // 1. Live Google Map Layer
        mapContent()

        // 2. Floating Compact Search Address Bar
        NearbySearchBar(
            address = uiState.currentAddress,
            onClick = onSearchAddressClick,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = dimens.spacingL, vertical = dimens.spacingS)
                .onGloballyPositioned { coords ->
                    val bottom = (coords.positionInParent().y + coords.size.height).roundToInt()
                    if (bottom > 0 && abs(bottom - searchBarBottomPx) >= 2) {
                        searchBarBottomPx = bottom
                    }
                }
        )

        // 3. Floating Action Row: nút "+ Ghim vỉa hè" + nút MyLocation (luôn bám phía trên góc phải BottomSheet)
        val freeSpaceAboveSheet = currentSheetTopPx - searchBarBottomPx
        val showMyLocationFab = freeSpaceAboveSheet >= (fabSizePx + fabGapPx * 2f)
        AnimatedVisibility(
            visible = showMyLocationFab,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset {
                    IntOffset(
                        x = -with(density) { dimens.spacingL.roundToPx() },
                        y = (currentSheetTopPx - fabSizePx - fabGapPx).roundToInt().coerceAtLeast(0)
                    )
                }
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onPinStreetFoodClick,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shadowElevation = dimens.elevationM,
                    modifier = Modifier.height(42.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddLocationAlt,
                            contentDescription = "Ghim quán vỉa hè",
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Ghim vỉa hè",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }

                FloatingActionButton(
                    onClick = onMyLocationClick,
                    shape = CircleShape,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary,
                    elevation = FloatingActionButtonDefaults.elevation(
                        defaultElevation = dimens.elevationM
                    ),
                    modifier = Modifier.size(46.dp)
                ) {
                    if (uiState.isLocating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.MyLocation,
                            contentDescription = "Vị trí hiện tại",
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }
        }

        // 4. Draggable 3-Snap Bottom Sheet
        val dragState = rememberDraggableState { delta ->
            scope.launch {
                val next = (sheetOffsetY.value + delta).coerceIn(expandedTopPx, collapsedTopPx)
                sheetOffsetY.snapTo(next)
            }
        }

        fun settleSheet(velocity: Float) {
            val current = sheetOffsetY.value
            val targetSnap = when {
                velocity < -750f -> when {
                    current > halfTopPx -> NearbySheetSnap.HALF
                    else -> NearbySheetSnap.EXPANDED
                }
                velocity > 750f -> when {
                    current < halfTopPx -> NearbySheetSnap.HALF
                    else -> NearbySheetSnap.COLLAPSED
                }
                else -> {
                    val distances = listOf(
                        NearbySheetSnap.EXPANDED to abs(current - expandedTopPx),
                        NearbySheetSnap.HALF to abs(current - halfTopPx),
                        NearbySheetSnap.COLLAPSED to abs(current - collapsedTopPx)
                    )
                    distances.minBy { it.second }.first
                }
            }
            onSheetSnapChange(targetSnap)
            scope.launch {
                sheetOffsetY.animateTo(
                    targetValue = targetOffsetFor(targetSnap),
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
        }

        val sheetHeightDp = with(density) { (parentHeightPx - currentSheetTopPx).coerceAtLeast(0f).toDp() }
        val bottomListPaddingDp = with(density) { bottomNavReservePx.toDp() } + dimens.spacingL

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(sheetHeightDp)
                .offset { IntOffset(0, currentSheetTopPx.roundToInt()) },
            shape = StudentBottomSheetShape(),
            color = StudentTheme.colors.bottomSheet,
            shadowElevation = dimens.elevationXl,
            border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header kéo thả + tiêu đề tóm tắt + nút chuyển nhanh mức sheet
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .draggable(
                            state = dragState,
                            orientation = Orientation.Vertical,
                            onDragStopped = { velocity -> settleSheet(velocity) }
                        )
                ) {
                    // Drag handle
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val nextSnap = when (sheetSnap) {
                                    NearbySheetSnap.COLLAPSED -> NearbySheetSnap.HALF
                                    NearbySheetSnap.HALF -> NearbySheetSnap.EXPANDED
                                    NearbySheetSnap.EXPANDED -> NearbySheetSnap.HALF
                                }
                                onSheetSnapChange(nextSnap)
                            }
                            .padding(top = 10.dp, bottom = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(38.dp)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.outlineVariant)
                        )
                    }

                    // Title row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = dimens.spacingL),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(16.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Khám phá xung quanh",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        if (uiState.hasActiveQuickFilters) {
                            TextButton(
                                onClick = onResetFilters,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                            ) {
                                Text(
                                    text = "Đặt lại",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                val nextSnap = when (sheetSnap) {
                                    NearbySheetSnap.EXPANDED -> NearbySheetSnap.COLLAPSED
                                    NearbySheetSnap.HALF -> NearbySheetSnap.EXPANDED
                                    NearbySheetSnap.COLLAPSED -> NearbySheetSnap.HALF
                                }
                                onSheetSnapChange(nextSnap)
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = if (sheetSnap == NearbySheetSnap.EXPANDED) {
                                    Icons.Rounded.KeyboardArrowDown
                                } else {
                                    Icons.Rounded.KeyboardArrowUp
                                },
                                contentDescription = "Đổi chiều cao bảng",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // TabLayout danh mục động từ API categories (Tất cả + danh mục backend)
                    val categoryTabs = remember(uiState.categories) {
                        listOf<Pair<String?, String>>(null to "Tất cả") +
                            uiState.categories.mapNotNull { cat ->
                                val id = cat.categoryId ?: return@mapNotNull null
                                val label = cat.categoryName?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                                id to label
                            }
                    }
                    val selectedTabIndex = categoryTabs.indexOfFirst { it.first == uiState.selectedCategoryId }
                        .coerceAtLeast(0)
                    ScrollableTabRow(
                        selectedTabIndex = selectedTabIndex,
                        containerColor = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.primary,
                        edgePadding = dimens.spacingL,
                        indicator = { tabPositions ->
                            if (selectedTabIndex < tabPositions.size) {
                                TabRowDefaults.SecondaryIndicator(
                                    modifier = Modifier
                                        .tabIndicatorOffset(tabPositions[selectedTabIndex])
                                        .clip(CircleShape),
                                    height = 2.5.dp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        },
                        divider = {
                            HorizontalDivider(
                                thickness = 0.5.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                            )
                        }
                    ) {
                        categoryTabs.forEach { (categoryId, label) ->
                            val selected = uiState.selectedCategoryId == categoryId
                            Tab(
                                selected = selected,
                                onClick = { onCategorySelected(categoryId) },
                                modifier = Modifier.height(40.dp),
                                text = {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        maxLines = 1
                                    )
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Hàng 1: Bán kính quanh trường / vị trí hiện tại (500m, 1km, 2km, 3km, 5km)
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = dimens.spacingL),
                        horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)
                    ) {
                        items(
                            items = NearbyMapHelpers.RADIUS_OPTIONS,
                            key = { "radius_${it.km}" }
                        ) { opt ->
                            val selected = kotlin.math.abs(uiState.radiusKm - opt.km) < 0.05
                            NearbyBudgetChip(
                                label = if (uiState.isCampusMode) "Quanh trường ${opt.label}" else opt.label,
                                selected = selected,
                                onClick = { onSelectRadius(opt.km) }
                            )
                        }
                        item(key = "open_now") {
                            NearbyQuickFilterChip(
                                label = "Đang mở (${uiState.verifiedOpenCountInRadius})",
                                selected = uiState.openNow,
                                onClick = onToggleOpenNow
                            )
                        }
                        item(key = "sort_mode") {
                            NearbyQuickFilterChip(
                                label = when (uiState.sortMode) {
                                    NearbySortMode.RATING -> "Đánh giá cao"
                                    NearbySortMode.PRICE_ASC -> "Giá rẻ nhất"
                                    NearbySortMode.DISTANCE -> "Gần nhất"
                                },
                                selected = uiState.sortMode != NearbySortMode.DISTANCE,
                                onClick = onToggleSortMode
                            )
                        }
                    }

                    // Hàng 2: Ngân sách sinh viên (đồng bộ 1.1) + bộ lọc nhanh
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = dimens.spacingL),
                        horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)
                    ) {
                        items(
                            items = NearbyMapHelpers.BUDGET_OPTIONS.filter { it.id != "ALL" },
                            key = { "budget_${it.id}" }
                        ) { opt ->
                            NearbyBudgetChip(
                                label = opt.label,
                                selected = uiState.budgetOptionId == opt.id,
                                onClick = { onSelectBudgetOption(opt.id) }
                            )
                        }
                        item(key = "high_rating") {
                            NearbyQuickFilterChip(
                                label = "4.0★+",
                                selected = uiState.highRating,
                                onClick = onToggleHighRating
                            )
                        }
                        item(key = "street_food") {
                            NearbyQuickFilterChip(
                                label = "Vỉa hè / Xe đẩy",
                                selected = uiState.streetFoodOnly,
                                onClick = onToggleStreetFoodOnly
                            )
                        }
                        item(key = "student_deal") {
                            NearbyQuickFilterChip(
                                label = "Ưu đãi SV",
                                selected = uiState.hasStudentDeal,
                                onClick = onToggleStudentDeal
                            )
                        }
                        item(key = "open_after_22h") {
                            NearbyQuickFilterChip(
                                label = "Mở sau 22h",
                                selected = uiState.openAfter22h,
                                onClick = onToggleOpenAfter22h
                            )
                        }
                        item(key = "group_friendly") {
                            NearbyQuickFilterChip(
                                label = "Đi nhóm",
                                selected = uiState.groupFriendlyOnly,
                                onClick = onToggleGroupFriendly
                            )
                        }
                        item(key = "study_friendly") {
                            NearbyQuickFilterChip(
                                label = "Chỗ học tập",
                                selected = uiState.studyFriendlyOnly,
                                onClick = onToggleStudyFriendly
                            )
                        }
                    }

                    if (uiState.openNow) {
                        Text(
                            text = "Chỉ hiển thị quán có giờ mở cửa tin cậy hoặc đang bán trực tiếp.",
                            style = MaterialTheme.typography.labelSmall,
                            color = StudentTheme.colors.statusOpen,
                            modifier = Modifier.padding(horizontal = dimens.spacingL, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Danh sách địa điểm / Shimmer / Trạng thái trống
                // Campus Mode: khoảng cách tính từ trường; ngược lại tính từ vị trí người dùng
                val uni = uiState.selectedUniversity
                val refLat = if (uni != null && uni.hasCoordinates()) uni.latitude!! else uiState.userLocation?.latitude ?: 0.0
                val refLng = if (uni != null && uni.hasCoordinates()) uni.longitude!! else uiState.userLocation?.longitude ?: 0.0

                when {
                    uiState.sourcePlaces.isEmpty() && uiState.isLoading -> {
                        NearbyPlacesShimmer(
                            count = 4,
                            modifier = Modifier.padding(top = dimens.spacingS)
                        )
                    }

                    uiState.filteredPlaces.isEmpty() -> {
                        NearbyEmptyState(
                            hasActiveFilters = uiState.hasActiveQuickFilters,
                            onResetFilters = onResetFilters,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = dimens.spacingL,
                                    end = dimens.spacingL,
                                    top = dimens.spacingXl,
                                    bottom = bottomListPaddingDp
                                )
                        )
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = dimens.spacingS,
                                end = dimens.spacingS,
                                top = dimens.spacingXs,
                                bottom = bottomListPaddingDp
                            ),
                            verticalArrangement = Arrangement.spacedBy(dimens.spacingM)
                        ) {
                            items(
                                items = uiState.filteredPlaces,
                                key = { it.placeId ?: System.identityHashCode(it) }
                            ) { place ->
                                HomePlaceVerticalCard(
                                    place = place,
                                    userLat = refLat,
                                    userLng = refLng,
                                    onClick = { onPlaceClick(place) }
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
private fun NearbySearchBar(
    address: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    val displayAddress = address.takeIf { it.isNotBlank() } ?: "Chọn khu vực hoặc tìm vị trí..."

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = dimens.elevationM
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_location),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(19.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = displayAddress,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (address.isNotBlank()) FontWeight.Medium else FontWeight.Normal
                ),
                color = if (address.isNotBlank()) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "Đổi vị trí",
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

@Composable
private fun NearbyQuickFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                )
            )
        },
        shape = CircleShape,
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer,
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = Color.Transparent,
            selectedBorderColor = MaterialTheme.colorScheme.tertiary
        )
    )
}

@Composable
private fun NearbyBudgetChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                )
            )
        },
        shape = CircleShape,
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = Color.Transparent,
            selectedBorderColor = MaterialTheme.colorScheme.primary
        )
    )
}

@Composable
private fun NearbyEmptyState(
    hasActiveFilters: Boolean,
    onResetFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    StudentEmptyState(
        title = if (hasActiveFilters) {
            "Không tìm thấy quán ăn phù hợp bộ lọc"
        } else {
            "Chưa có quán ăn nào ở khu vực này"
        },
        message = if (hasActiveFilters) {
            "Thử bỏ bớt điều kiện lọc hoặc di chuyển bản đồ sang khu vực khác."
        } else {
            "Hãy di chuyển bản đồ hoặc chọn một địa chỉ khác để khám phá."
        },
        modifier = modifier,
        icon = Icons.Rounded.Storefront,
        iconContainerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
        iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
        iconContainerSize = 56.dp,
        iconSize = 28.dp,
        actionLabel = if (hasActiveFilters) "Đặt lại bộ lọc" else null,
        actionOutlined = true,
        onAction = if (hasActiveFilters) onResetFilters else null,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp)
    )
}

// ==================== PREVIEWS ====================

private fun previewNearbyPlaces(): List<Place> = listOf(
    Place().apply {
        placeId = "1"
        name = "Cơm Tấm Sinh Viên Cầu Giấy"
        address = "144 Xuân Thủy, Dịch Vọng Hậu, Cầu Giấy"
        rating = 4.8f
        totalReviews = 152
        minPrice = 25000f
        maxPrice = 40000f
        type = Place.PlaceType.RESTAURANT
        verificationStatus = Place.VerificationStatus.APPROVED
    },
    Place().apply {
        placeId = "2"
        name = "Trà Chanh & Ăn Vặt Góc Phố"
        address = "28 Trần Quốc Vượng, Cầu Giấy"
        rating = 4.5f
        totalReviews = 64
        minPrice = 15000f
        maxPrice = 30000f
        type = Place.PlaceType.CAFE
    }
)

@Preview(showBackground = true, showSystemUi = true, name = "Nearby Screen - Light")
@Composable
private fun NearbyScreenLightPreview() {
    val places = previewNearbyPlaces()
    StudentTheme(darkTheme = false) {
        NearbyScreen(
            uiState = NearbyUiState(
                currentAddress = "144 Xuân Thủy, Cầu Giấy, Hà Nội",
                sourcePlaces = places,
                filteredPlaces = places,
                budgetMaxPrice = 30_000
            ),
            sheetSnap = NearbySheetSnap.HALF,
            onSheetSnapChange = {},
            onSearchAddressClick = {},
            onMyLocationClick = {},
            onCategorySelected = {},
            onSelectBudget = {},
            onToggleDistanceUnder500m = {},
            onToggleOpenNow = {},
            onToggleOpenAfter22h = {},
            onToggleHighRating = {},
            onToggleStreetFoodOnly = {},
            onToggleStudentDeal = {},
            onToggleSortMode = {},
            onSelectUniversity = {},
            onResetFilters = {},
            onPlaceClick = {}
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Nearby Screen - Dark")
@Composable
private fun NearbyScreenDarkPreview() {
    val places = previewNearbyPlaces()
    StudentTheme(darkTheme = true) {
        NearbyScreen(
            uiState = NearbyUiState(
                currentAddress = "Số 1 Đại Cồ Việt, Hai Bà Trưng, Hà Nội",
                sourcePlaces = places,
                filteredPlaces = places,
                openNow = true,
                highRating = true
            ),
            sheetSnap = NearbySheetSnap.HALF,
            onSheetSnapChange = {},
            onSearchAddressClick = {},
            onMyLocationClick = {},
            onCategorySelected = {},
            onSelectBudget = {},
            onToggleDistanceUnder500m = {},
            onToggleOpenNow = {},
            onToggleOpenAfter22h = {},
            onToggleHighRating = {},
            onToggleStreetFoodOnly = {},
            onToggleStudentDeal = {},
            onToggleSortMode = {},
            onSelectUniversity = {},
            onResetFilters = {},
            onPlaceClick = {}
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
        }
    }
}
