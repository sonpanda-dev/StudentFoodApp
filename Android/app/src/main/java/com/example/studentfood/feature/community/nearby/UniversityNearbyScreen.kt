package com.example.studentfood.feature.community.nearby

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.studentfood.R
import com.example.studentfood.domain.model.place.Category
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.domain.model.user.University
import com.example.studentfood.feature.community.common.CommunityGuestPrompt
import com.example.studentfood.feature.home.common.components.HomePlaceVerticalCard
import com.example.studentfood.feature.home.common.components.HomePlaceVerticalShimmer
import com.example.studentfood.feature.student.nearby.NearbySheetSnap
import com.example.studentfood.core.ui.theme.StudentBottomSheetShape
import com.example.studentfood.core.ui.theme.StudentTheme
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Giao diện stateless cho Tab Quán ăn quanh trường đại học (`nearby/`).
 */
@Composable
fun UniversityNearbyScreen(
    hasUniversity: Boolean,
    university: University?,
    radiusSummary: String,
    selectedCategoryId: String?,
    categories: List<Category>,
    places: List<Place>,
    isLoading: Boolean,
    sheetSnap: NearbySheetSnap,
    onSheetSnapChange: (NearbySheetSnap) -> Unit,
    onSelectUniversityClick: () -> Unit,
    onCenterUniversityClick: () -> Unit,
    onCategorySelected: (String?) -> Unit,
    onPlaceClick: (Place) -> Unit,
    mapContent: @Composable BoxScope.() -> Unit
) {
    val dimens = StudentTheme.dimens
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    if (!hasUniversity && !isLoading) {
        CommunityGuestPrompt(
            icon = Icons.Rounded.School,
            title = "Bạn chưa chọn trường đại học",
            description = "Chọn trường của bạn để xem bản đồ các quán ăn sinh viên ngon bổ rẻ trong bán kính 1km quanh trường.",
            actionText = "Chọn trường đại học",
            onActionClick = onSelectUniversityClick
        )
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val parentHeightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)
        val navBarBottomPx = WindowInsets.navigationBars.getBottom(density).toFloat()

        val expandedTopPx = with(density) { 88.dp.toPx() }.coerceAtMost(parentHeightPx * 0.25f)
        val collapsedPeekPx = with(density) { 140.dp.toPx() } + navBarBottomPx
        val collapsedTopPx = (parentHeightPx - collapsedPeekPx)
            .coerceIn(expandedTopPx + with(density) { 100.dp.toPx() }, parentHeightPx - with(density) { 100.dp.toPx() })
        val halfTopPx = (parentHeightPx * 0.50f)
            .coerceIn(expandedTopPx + with(density) { 64.dp.toPx() }, collapsedTopPx)

        fun targetOffsetFor(snap: NearbySheetSnap): Float = when (snap) {
            NearbySheetSnap.EXPANDED -> expandedTopPx
            NearbySheetSnap.HALF -> halfTopPx
            NearbySheetSnap.COLLAPSED -> collapsedTopPx
        }

        val sheetOffsetY = remember { Animatable(targetOffsetFor(sheetSnap)) }
        var initializedHeight by remember { mutableFloatStateOf(0f) }

        LaunchedEffect(parentHeightPx, sheetSnap) {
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

        val currentSheetTopPx = sheetOffsetY.value.coerceIn(expandedTopPx, collapsedTopPx)

        // 1. Live Google Map Layer
        mapContent()

        // 2. Floating University Info Card
        Surface(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = dimens.spacingM, vertical = dimens.spacingS),
            shape = RoundedCornerShape(dimens.radiusL),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
            border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = dimens.elevationM
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimens.spacingM, vertical = dimens.spacingS),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = university?.logoUrl?.takeIf { it.isNotBlank() } ?: R.drawable.ic_school,
                    contentDescription = university?.name,
                    placeholder = painterResource(R.drawable.ic_school),
                    error = painterResource(R.drawable.ic_school),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
                Spacer(modifier = Modifier.width(dimens.spacingS))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = university?.name?.takeIf { it.isNotBlank() } ?: "Trường đại học",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = radiusSummary,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onCenterUniversityClick,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MyLocation,
                        contentDescription = "Về vị trí trường",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // 3. Draggable 3-snap Bottom Sheet
        val dragState = rememberDraggableState { delta ->
            scope.launch {
                sheetOffsetY.snapTo((sheetOffsetY.value + delta).coerceIn(expandedTopPx, collapsedTopPx))
            }
        }

        val sheetHeightDp = with(density) { (parentHeightPx - currentSheetTopPx).coerceAtLeast(0f).toDp() }
        val bottomPadding = with(density) { navBarBottomPx.toDp() } + dimens.spacingL
        val uniLat = university?.latitude ?: 0.0
        val uniLng = university?.longitude ?: 0.0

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
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .draggable(
                            state = dragState,
                            orientation = Orientation.Vertical,
                            onDragStopped = { velocity ->
                                val current = sheetOffsetY.value
                                val nextSnap = when {
                                    velocity < -750f -> if (current > halfTopPx) NearbySheetSnap.HALF else NearbySheetSnap.EXPANDED
                                    velocity > 750f -> if (current < halfTopPx) NearbySheetSnap.HALF else NearbySheetSnap.COLLAPSED
                                    else -> listOf(
                                        NearbySheetSnap.EXPANDED to abs(current - expandedTopPx),
                                        NearbySheetSnap.HALF to abs(current - halfTopPx),
                                        NearbySheetSnap.COLLAPSED to abs(current - collapsedTopPx)
                                    ).minBy { it.second }.first
                                }
                                onSheetSnapChange(nextSnap)
                                scope.launch {
                                    sheetOffsetY.animateTo(
                                        targetOffsetFor(nextSnap),
                                        spring(Spring.DampingRatioNoBouncy, Spring.StiffnessMediumLow)
                                    )
                                }
                            }
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val next = when (sheetSnap) {
                                    NearbySheetSnap.COLLAPSED -> NearbySheetSnap.HALF
                                    NearbySheetSnap.HALF -> NearbySheetSnap.EXPANDED
                                    NearbySheetSnap.EXPANDED -> NearbySheetSnap.HALF
                                }
                                onSheetSnapChange(next)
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

                    Text(
                        text = "Quán ăn quanh trường học",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = dimens.spacingL)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    val categoryChips = remember(categories) {
                        listOf<Pair<String?, String>>(null to "Tất cả") +
                            categories.mapNotNull { cat ->
                                val id = cat.categoryId ?: return@mapNotNull null
                                val label = cat.categoryName?.takeIf { it.isNotBlank() }
                                    ?: return@mapNotNull null
                                id to label
                            }
                    }
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = dimens.spacingL),
                        horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)
                    ) {
                        items(categoryChips, key = { it.first ?: "ALL" }) { (categoryId, label) ->
                            val selected = selectedCategoryId == categoryId
                            FilterChip(
                                selected = selected,
                                onClick = { onCategorySelected(categoryId) },
                                label = {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    )
                                },
                                shape = CircleShape,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = MaterialTheme.colorScheme.outlineVariant,
                                    selectedBorderColor = Color.Transparent
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                when {
                    isLoading && places.isEmpty() -> {
                        HomePlaceVerticalShimmer(count = 3)
                    }

                    places.isEmpty() -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(dimens.spacingXl),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Storefront,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(34.dp)
                            )
                            Spacer(modifier = Modifier.height(dimens.spacingS))
                            Text(
                                text = "Chưa tìm thấy quán nào trong bán kính 1km quanh trường",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = dimens.spacingL,
                                end = dimens.spacingL,
                                top = dimens.spacingXs,
                                bottom = bottomPadding
                            ),
                            verticalArrangement = Arrangement.spacedBy(dimens.spacingM)
                        ) {
                            items(
                                items = places,
                                key = { it.placeId ?: it.hashCode() }
                            ) { place ->
                                HomePlaceVerticalCard(
                                    place = place,
                                    userLat = uniLat,
                                    userLng = uniLng,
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

// ==================== PREVIEWS ====================

@Preview(showBackground = true, showSystemUi = true, name = "University Nearby - Light")
@Composable
private fun UniversityNearbyLightPreview() {
    StudentTheme(darkTheme = false) {
        UniversityNearbyScreen(
            hasUniversity = true,
            university = University("u1", "Đại học Giao thông Vận tải (UTC)", "UTC", "Hà Nội"),
            radiusSummary = "Bán kính ≤ 1km quanh trường • 12 địa điểm",
            selectedCategoryId = null,
            categories = emptyList(),
            places = emptyList(),
            isLoading = false,
            sheetSnap = NearbySheetSnap.HALF,
            onSheetSnapChange = {},
            onSelectUniversityClick = {},
            onCenterUniversityClick = {},
            onCategorySelected = {},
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

@Preview(showBackground = true, showSystemUi = true, name = "University Nearby - Dark")
@Composable
private fun UniversityNearbyDarkPreview() {
    StudentTheme(darkTheme = true) {
        UniversityNearbyScreen(
            hasUniversity = false,
            university = null,
            radiusSummary = "",
            selectedCategoryId = null,
            categories = emptyList(),
            places = emptyList(),
            isLoading = false,
            sheetSnap = NearbySheetSnap.HALF,
            onSheetSnapChange = {},
            onSelectUniversityClick = {},
            onCenterUniversityClick = {},
            onCategorySelected = {},
            onPlaceClick = {}
        ) {}
    }
}
