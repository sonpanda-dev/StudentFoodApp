package com.example.studentfood.feature.home.category

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.studentfood.domain.model.place.CategoryFilter
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.feature.home.common.components.HomePlaceVerticalCard
import com.example.studentfood.feature.home.common.components.HomePlaceVerticalShimmer
import com.example.studentfood.feature.home.common.components.HomeTopBar
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentTheme

private data class QuickFilterChipModel(
    val id: String,
    val label: String,
    val selected: Boolean,
    val onToggle: () -> Unit
)

@Composable
fun CategoryDetailScreen(
    uiState: CategoryUiState,
    userLat: Double,
    userLng: Double,
    onBack: () -> Unit,
    onOpenAdvancedFilter: () -> Unit,
    onMutateFilter: (CategoryFilter.() -> Unit) -> Unit,
    onRetry: () -> Unit,
    onPlaceClick: (Place) -> Unit
) {
    val dimens = StudentTheme.dimens
    val filter = uiState.filter
    val title = uiState.categoryName?.takeIf { it.isNotBlank() }
        ?: uiState.searchQuery?.takeIf { it.isNotBlank() }?.let { "Tìm kiếm: $it" }
        ?: "Danh mục quán ăn"

    val activeCount = filter.activeFilterCount()

    val quickChips = listOf(
        QuickFilterChipModel("b_under20", "Dưới 20K", filter.minPrice == 0f && filter.maxPrice == 20000f) {
            onMutateFilter {
                studentScenario = null
                if (minPrice == 0f && maxPrice == 20000f) {
                    minPrice = 0f; maxPrice = Float.MAX_VALUE
                } else {
                    minPrice = 0f; maxPrice = 20000f
                }
            }
        },
        QuickFilterChipModel("b_20_35", "20–35K", filter.minPrice == 20000f && filter.maxPrice == 35000f) {
            onMutateFilter {
                studentScenario = null
                if (minPrice == 20000f && maxPrice == 35000f) {
                    minPrice = 0f; maxPrice = Float.MAX_VALUE
                } else {
                    minPrice = 20000f; maxPrice = 35000f
                }
            }
        },
        QuickFilterChipModel("b_35_50", "35–50K", filter.minPrice == 35000f && filter.maxPrice == 50000f) {
            onMutateFilter {
                studentScenario = null
                if (minPrice == 35000f && maxPrice == 50000f) {
                    minPrice = 0f; maxPrice = Float.MAX_VALUE
                } else {
                    minPrice = 35000f; maxPrice = 50000f
                }
            }
        },
        QuickFilterChipModel("dist_500m", "≤ 500m", filter.maxDistanceKm == 0.5f) {
            onMutateFilter {
                studentScenario = null
                maxDistanceKm = if (maxDistanceKm == 0.5f) 0f else 0.5f
                if (maxDistanceKm > 0f && sortMode == CategoryFilter.SORT_DEFAULT) sortMode = CategoryFilter.SORT_NEAREST
            }
        },
        QuickFilterChipModel("dist_1km", "≤ 1km", filter.maxDistanceKm == 1f) {
            onMutateFilter {
                studentScenario = null
                maxDistanceKm = if (maxDistanceKm == 1f) 0f else 1f
                if (maxDistanceKm > 0f && sortMode == CategoryFilter.SORT_DEFAULT) sortMode = CategoryFilter.SORT_NEAREST
            }
        },
        QuickFilterChipModel("time_night", "Đồ ăn đêm", filter.timeSlot == CategoryFilter.TIME_LATE_NIGHT || filter.isNightFoodOnly) {
            onMutateFilter {
                studentScenario = null
                val next = !(timeSlot == CategoryFilter.TIME_LATE_NIGHT || isNightFoodOnly)
                timeSlot = if (next) CategoryFilter.TIME_LATE_NIGHT else null
                isNightFoodOnly = next
            }
        },
        QuickFilterChipModel("need_filling", "Ăn no", filter.mealNeed == CategoryFilter.NEED_FILLING) {
            onMutateFilter {
                studentScenario = null
                mealNeed = if (mealNeed == CategoryFilter.NEED_FILLING) null else CategoryFilter.NEED_FILLING
            }
        },
        QuickFilterChipModel("need_snack", "Ăn vặt", filter.mealNeed == CategoryFilter.NEED_SNACK) {
            onMutateFilter {
                studentScenario = null
                mealNeed = if (mealNeed == CategoryFilter.NEED_SNACK) null else CategoryFilter.NEED_SNACK
            }
        },
        QuickFilterChipModel("need_drink", "Uống nước", filter.mealNeed == CategoryFilter.NEED_DRINK) {
            onMutateFilter {
                studentScenario = null
                mealNeed = if (mealNeed == CategoryFilter.NEED_DRINK) null else CategoryFilter.NEED_DRINK
            }
        },
        QuickFilterChipModel("group_friends", "Nhóm bạn", filter.groupSize == CategoryFilter.GROUP_FRIENDS || filter.isGroupFriendlyOnly) {
            onMutateFilter {
                studentScenario = null
                val next = !(groupSize == CategoryFilter.GROUP_FRIENDS || isGroupFriendlyOnly)
                groupSize = if (next) CategoryFilter.GROUP_FRIENDS else null
                isGroupFriendlyOnly = next
            }
        },
        QuickFilterChipModel("seating", "Có chỗ ngồi", filter.isSeatingOnly) {
            onMutateFilter { studentScenario = null; isSeatingOnly = !isSeatingOnly }
        },
        QuickFilterChipModel("ac", "Điều hòa", filter.isAirConditionerOnly) {
            onMutateFilter { studentScenario = null; isAirConditionerOnly = !isAirConditionerOnly }
        },
        QuickFilterChipModel("wifi", "Wi-Fi", filter.isWifiOnly) {
            onMutateFilter { studentScenario = null; isWifiOnly = !isWifiOnly }
        },
        QuickFilterChipModel("study", "Học bài", filter.isStudySpaceOnly) {
            onMutateFilter { studentScenario = null; isStudySpaceOnly = !isStudySpaceOnly }
        },
        QuickFilterChipModel("value", "Vừa ngon vừa rẻ", filter.sortMode == CategoryFilter.SORT_GOOD_AND_CHEAP) {
            onMutateFilter {
                sortMode = if (sortMode == CategoryFilter.SORT_GOOD_AND_CHEAP) CategoryFilter.SORT_DEFAULT else CategoryFilter.SORT_GOOD_AND_CHEAP
            }
        },
        QuickFilterChipModel("open", "Đang mở", filter.isOpenOnly) {
            onMutateFilter { isOpenOnly = !isOpenOnly }
        }
    )

    StudentAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            HomeTopBar(
                title = title,
                onBack = onBack,
                trailingContent = {
                    IconButton(onClick = onOpenAdvancedFilter) {
                        BadgedBox(
                            badge = {
                                if (activeCount > 0) {
                                    Badge(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ) {
                                        Text(text = activeCount.toString())
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "Bộ lọc 6 tiêu chí",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            )

            // Quick Filter Chips Row
            LazyRow(
                contentPadding = PaddingValues(horizontal = dimens.spacingL),
                horizontalArrangement = Arrangement.spacedBy(dimens.spacingS),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(quickChips, key = { it.id }) { chip ->
                    FilterChip(
                        selected = chip.selected,
                        onClick = chip.onToggle,
                        label = {
                            Text(
                                text = chip.label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (chip.selected) FontWeight.Bold else FontWeight.Medium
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
                            selected = chip.selected,
                            borderColor = MaterialTheme.colorScheme.outlineVariant,
                            selectedBorderColor = Color.Transparent
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(dimens.spacingS))

            when {
                uiState.isLoading -> {
                    HomePlaceVerticalShimmer(
                        count = 5,
                        modifier = Modifier.padding(top = dimens.spacingS)
                    )
                }

                uiState.error != null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = uiState.error,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            TextButton(onClick = onRetry) { Text("Thử lại") }
                        }
                    }
                }

                uiState.isEmpty -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Không tìm thấy quán phù hợp bộ lọc",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (uiState.hasActiveFilter) {
                                TextButton(onClick = { onMutateFilter { reset() } }) {
                                    Text("Xóa bộ lọc")
                                }
                            }
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = PaddingValues(
                            horizontal = dimens.spacingM,
                            vertical = dimens.spacingS
                        ),
                        verticalArrangement = Arrangement.spacedBy(dimens.spacingXs)
                    ) {
                        items(
                            items = uiState.places,
                            key = { it.placeId ?: "${it.name}_${it.address}" }
                        ) { place ->
                            HomePlaceVerticalCard(
                                place = place,
                                userLat = userLat,
                                userLng = userLng,
                                onClick = { onPlaceClick(place) }
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==================== PREVIEWS ====================

private fun previewCategoryDetailState() = CategoryUiState(
    isLoading = false,
    categoryName = "Bún & Phở",
    places = listOf(
        Place().apply {
            placeId = "1"
            name = "Phở Thìn Lò Đúc"
            address = "13 Lò Đúc, Hai Bà Trưng, Hà Nội"
            rating = 4.8f
            totalReviews = 210
            minPrice = 45000f
            maxPrice = 65000f
            checkInCount = 65
        },
        Place().apply {
            placeId = "2"
            name = "Bún Chả Hàng Mành"
            address = "24 Xuân Thủy, Cầu Giấy, Hà Nội"
            rating = 4.6f
            totalReviews = 98
            minPrice = 35000f
            maxPrice = 50000f
            checkInCount = 34
        }
    )
)

@Preview(showBackground = true, showSystemUi = true, name = "Category Detail - Light")
@Composable
private fun CategoryDetailLightPreview() {
    StudentTheme(darkTheme = false) {
        CategoryDetailScreen(
            uiState = previewCategoryDetailState(),
            userLat = 0.0,
            userLng = 0.0,
            onBack = {},
            onOpenAdvancedFilter = {},
            onMutateFilter = {},
            onRetry = {},
            onPlaceClick = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Category Detail - Dark")
@Composable
private fun CategoryDetailDarkPreview() {
    StudentTheme(darkTheme = true) {
        CategoryDetailScreen(
            uiState = previewCategoryDetailState(),
            userLat = 0.0,
            userLng = 0.0,
            onBack = {},
            onOpenAdvancedFilter = {},
            onMutateFilter = {},
            onRetry = {},
            onPlaceClick = {}
        )
    }
}
