package com.example.studentfood.feature.home.compare

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.studentfood.R
import com.example.studentfood.core.ui.components.StudentEmptyState
import com.example.studentfood.core.ui.theme.StudentTheme
import com.example.studentfood.feature.place.place_detail.review.ReviewStructuredMeta

@Composable
fun DishComparisonScreen(
    uiState: DishComparisonUiState,
    onBackClick: () -> Unit,
    onInputChange: (String) -> Unit,
    onSubmitQuery: (String) -> Unit,
    onSelectRadius: (Double?) -> Unit,
    onSelectSort: (DishCompareSort) -> Unit,
    onTogglePin: (String) -> Unit,
    onPinTopThree: () -> Unit,
    onClearPins: () -> Unit,
    onOpenPlaceDetail: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    val summary = uiState.summary
    val items = summary?.items.orEmpty()
    val pinnedItems = uiState.pinnedPlaceIds.mapNotNull { pid ->
        items.firstOrNull { it.placeId == pid }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Quay lại",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "So sánh giá & khẩu phần",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = uiState.areaLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (items.size >= 2) {
                        TextButton(
                            onClick = { if (pinnedItems.size >= 2) onClearPins() else onPinTopThree() }
                        ) {
                            Text(
                                text = if (pinnedItems.size >= 2) "Đóng đối chiếu" else "Top 3",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(bottom = dimens.spacing2xl),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Search + Popular Dish Chips + Radius/Sort
            item(key = "compare_search_header") {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(dimens.spacingM),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = uiState.inputQuery,
                            onValueChange = onInputChange,
                            placeholder = { Text("Nhập tên món (VD: Cơm gà, Bánh mì, Xôi...)") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            },
                            trailingIcon = {
                                if (uiState.inputQuery.isNotBlank()) {
                                    TextButton(onClick = { onSubmitQuery(uiState.inputQuery) }) {
                                        Text("So sánh", fontWeight = FontWeight.Bold)
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(dimens.radiusM),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = { onSubmitQuery(uiState.inputQuery) }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(DishComparisonLogic.POPULAR_DISHES) { dish ->
                                val selected = uiState.query.equals(dish, ignoreCase = true)
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSubmitQuery(dish) },
                                    label = { Text(dish, style = MaterialTheme.typography.labelMedium) }
                                )
                            }
                        }

                        // Radius + Sort
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            DishComparisonLogic.RADIUS_OPTIONS.forEach { (rad, lbl) ->
                                FilterChip(
                                    selected = uiState.radiusKm == rad,
                                    onClick = { onSelectRadius(rad) },
                                    label = { Text(lbl, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            DishCompareSort.entries.forEach { opt ->
                                FilterChip(
                                    selected = uiState.sortOption == opt,
                                    onClick = { onSelectSort(opt) },
                                    label = { Text(opt.label, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }
                }
            }

            if (uiState.isLoading) {
                items(3, key = { "shimmer_$it" }) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = dimens.spacingM)
                            .height(170.dp)
                            .clip(RoundedCornerShape(dimens.radiusL))
                            .background(StudentTheme.colors.shimmerBase)
                    )
                }
            } else if (summary == null || summary.sampleCount == 0) {
                item(key = "compare_empty") {
                    StudentEmptyState(
                        title = "Chưa có dữ liệu so sánh \"${uiState.query}\"",
                        message = summary?.dataConfidenceNote
                            ?: "Thử tìm món phổ biến khác như Bánh mì, Xôi, Cơm gà hoặc mở rộng bán kính.",
                        icon = Icons.Rounded.Balance,
                        inCard = true,
                        modifier = Modifier.padding(horizontal = dimens.spacingM)
                    )
                }
            } else {
                // 2. 5-Metric Summary Bento Card + Honesty Banner
                item(key = "compare_metrics") {
                    CompareSummaryMetricsCard(
                        summary = summary,
                        modifier = Modifier.padding(horizontal = dimens.spacingM)
                    )
                }

                // 3. Head-to-Head Side-by-Side Matrix (when 2-3 places pinned)
                if (pinnedItems.size >= 2) {
                    item(key = "compare_matrix") {
                        HeadToHeadComparisonCard(
                            pinned = pinnedItems,
                            onRemovePin = onTogglePin,
                            onClearAll = onClearPins,
                            onOpenPlace = onOpenPlaceDetail,
                            modifier = Modifier.padding(horizontal = dimens.spacingM)
                        )
                    }
                } else if (pinnedItems.size == 1) {
                    item(key = "compare_pin_hint") {
                        Surface(
                            shape = RoundedCornerShape(dimens.radiusM),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = dimens.spacingM)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Đã chọn ${pinnedItems[0].placeName} — chọn thêm 1–2 quán để so sánh đối chiếu.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // 4. Ranked Comparison Cards
                items(
                    items = items,
                    key = { "${it.placeId}_${it.dishId ?: it.matchedDishName}" }
                ) { item ->
                    val isPinned = uiState.pinnedPlaceIds.contains(item.placeId)
                    val isBestValue = summary.bestValuePlaceId == item.placeId && summary.sampleCount >= 2
                    DishComparisonCard(
                        item = item,
                        sampleCount = summary.sampleCount,
                        hasSufficientData = summary.hasSufficientDataForLowestClaim,
                        isPinned = isPinned,
                        isBestValue = isBestValue,
                        onTogglePin = { onTogglePin(item.placeId) },
                        onOpenPlace = { onOpenPlaceDetail(item.placeId) },
                        modifier = Modifier.padding(horizontal = dimens.spacingM)
                    )
                }
            }
        }
    }
}

@Composable
private fun CompareSummaryMetricsCard(
    summary: DishComparisonSummaryUi,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    Card(
        shape = RoundedCornerShape(dimens.radiusL),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "So sánh \"${summary.query}\" (${summary.sampleCount} quán ghi nhận)",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onSurface
            )

            // Row 1: Avg Price + Lowest Recorded Price
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricMiniBox(
                    icon = Icons.Rounded.Payments,
                    title = "Giá trung bình",
                    value = summary.averagePrice?.let { ReviewStructuredMeta.formatVnd(it) } ?: "—",
                    sub = "Từ ${summary.sampleCount} quán",
                    valueColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                MetricMiniBox(
                    icon = Icons.Rounded.TrendingDown,
                    title = "Thấp nhất ghi nhận",
                    value = summary.lowestRecordedPrice?.let { ReviewStructuredMeta.formatVnd(it) } ?: "—",
                    sub = if (summary.hasSufficientDataForLowestClaim) {
                        summary.lowestRecordedPlaceName ?: "Trong nhóm ghi nhận"
                    } else {
                        "Chưa đủ mẫu (${summary.sampleCount}/3)"
                    },
                    valueColor = StudentTheme.colors.statusOpen,
                    modifier = Modifier.weight(1f)
                )
            }

            // Row 2: Latest Price Update + Community Portion + Best Value
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricMiniBox(
                    icon = Icons.Rounded.Schedule,
                    title = "Cập nhật gần nhất",
                    value = DishComparisonLogic.formatPriceUpdated(summary.latestPriceUpdatedAtMs),
                    sub = "${summary.placesWithPortionReviews}/${summary.sampleCount} quán có review khẩu phần",
                    valueColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                MetricMiniBox(
                    icon = Icons.Rounded.VerifiedUser,
                    title = "Đáng tiền nhất",
                    value = "${summary.bestValueScore ?: 0}/100",
                    sub = summary.bestValuePlaceName ?: summary.dominantPortionLabel,
                    valueColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
            }

            // Honest Data Disclaimer
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (summary.hasSufficientDataForLowestClaim) {
                    StudentTheme.colors.statusOpenContainer.copy(alpha = 0.7f)
                } else {
                    StudentTheme.colors.starGold.copy(alpha = 0.14f)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (summary.hasSufficientDataForLowestClaim) {
                            Icons.Rounded.VerifiedUser
                        } else {
                            Icons.Rounded.Info
                        },
                        contentDescription = null,
                        tint = if (summary.hasSufficientDataForLowestClaim) {
                            StudentTheme.colors.statusOpen
                        } else {
                            StudentTheme.colors.starGold
                        },
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = summary.dataConfidenceNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricMiniBox(
    icon: ImageVector,
    title: String,
    value: String,
    sub: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = sub,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HeadToHeadComparisonCard(
    pinned: List<DishComparisonItemUi>,
    onRemovePin: (String) -> Unit,
    onClearAll: () -> Unit,
    onOpenPlace: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    Card(
        shape = RoundedCornerShape(dimens.radiusL),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Balance,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Đối chiếu trực tiếp (${pinned.size} quán)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                TextButton(onClick = onClearAll) {
                    Text("Bỏ chọn", style = MaterialTheme.typography.labelMedium)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pinned.forEach { it ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.width(196.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.Top) {
                                Text(
                                    text = it.placeName,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { onRemovePin(it.placeId) },
                                    modifier = Modifier.size(20.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Bỏ chọn",
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Text(
                                text = ReviewStructuredMeta.formatVnd(it.recordedPrice),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${DishComparisonLogic.formatPriceUpdated(it.priceUpdatedAtMs)} · ${it.priceSourceLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Text(
                                text = "Khẩu phần: ${it.portionLabel}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Khoảng cách: ${DishComparisonLogic.formatDistance(it.distanceKm) ?: "Chưa rõ"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Đáng tiền: ${it.valueForMoneyScore}/100 (${it.valueLabel})",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = StudentTheme.colors.statusOpen
                            )
                            OutlinedButton(
                                onClick = { onOpenPlace(it.placeId) },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(vertical = 4.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Xem quán", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DishComparisonCard(
    item: DishComparisonItemUi,
    sampleCount: Int,
    hasSufficientData: Boolean,
    isPinned: Boolean,
    isBestValue: Boolean,
    onTogglePin: () -> Unit,
    onOpenPlace: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    val distText = DishComparisonLogic.formatDistance(item.distanceKm)
    val valueColor = when {
        item.valueForMoneyScore >= 80 -> StudentTheme.colors.statusOpen
        item.valueForMoneyScore >= 68 -> MaterialTheme.colorScheme.primary
        else -> StudentTheme.colors.starGold
    }

    Card(
        shape = RoundedCornerShape(dimens.radiusL),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (isPinned) 1.5.dp else 1.dp,
            color = if (isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Row: Thumbnail + Place & Dish Name + Badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    val img = item.dishImageUrl ?: item.placeCoverUrl
                    if (!img.isNullOrBlank()) {
                        AsyncImage(
                            model = img,
                            contentDescription = item.matchedDishName,
                            placeholder = painterResource(R.drawable.ic_placeholder),
                            error = painterResource(R.drawable.ic_placeholder),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Restaurant,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (isBestValue) {
                            Surface(
                                shape = CircleShape,
                                color = StudentTheme.colors.statusOpenContainer
                            ) {
                                Text(
                                    text = "Đáng tiền nhất",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = StudentTheme.colors.statusOpen,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        if (item.isLowestRecorded && hasSufficientData) {
                            Surface(
                                shape = CircleShape,
                                color = StudentTheme.colors.starGold.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = "Thấp nhất ($sampleCount quán)",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = StudentTheme.colors.starGold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = item.placeName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Món: ${item.matchedDishName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (distText != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = distText,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = StudentTheme.colors.starGold,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = item.placeRating?.takeIf { it > 0f }
                                    ?.let { ReviewStructuredMeta.formatScore(it) } ?: "Mới",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Price & Freshness Block
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = ReviewStructuredMeta.formatVnd(item.recordedPrice),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        val diffLabel = when {
                            item.priceDiffPercent == 0 -> "Bằng TB khu vực"
                            item.priceDiffPercent < 0 -> "${item.priceDiffPercent}% so với TB"
                            else -> "+${item.priceDiffPercent}% so với TB"
                        }
                        Text(
                            text = diffLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (item.priceDiffPercent <= -5) {
                                StudentTheme.colors.statusOpen
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${DishComparisonLogic.formatPriceUpdated(item.priceUpdatedAtMs)} · ${item.priceSourceLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = DishComparisonLogic.freshnessLabel(item.priceFreshness),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (item.priceFreshness == "FRESH") {
                                StudentTheme.colors.statusOpen
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }

            // Community Portion + Value-for-Money Meter
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (item.portionTier == "LARGE") {
                        StudentTheme.colors.statusOpenContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    }
                ) {
                    Text(
                        text = item.portionLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (item.portionTier == "LARGE") {
                            StudentTheme.colors.statusOpen
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                if (item.avgPortionRating != null) {
                    Text(
                        text = "${ReviewStructuredMeta.formatScore(item.avgPortionRating)}/5 (${item.portionReviewCount} review)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Giá trị / Số tiền bỏ ra",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${item.valueForMoneyScore}/100 · ${item.valueLabel}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = valueColor
                    )
                }
                LinearProgressIndicator(
                    progress = { (item.valueForMoneyScore / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape),
                    color = valueColor,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                if (item.valueBreakdownNote.isNotBlank()) {
                    Text(
                        text = item.valueBreakdownNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onTogglePin,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        1.dp,
                        if (isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (isPinned) Icons.Rounded.Check else Icons.Rounded.Balance,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isPinned) "Đang so sánh" else "So sánh",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
                Button(
                    onClick = onOpenPlace,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Xem quán",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}
