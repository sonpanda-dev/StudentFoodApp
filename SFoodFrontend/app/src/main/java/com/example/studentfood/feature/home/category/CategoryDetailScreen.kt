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

    val quickChips = listOf(
        QuickFilterChipModel("p_endmonth", "Cuối tháng < 25k", filter.minPrice == 0f && filter.maxPrice == 25000f) {
            onMutateFilter {
                if (minPrice == 0f && maxPrice == 25000f) {
                    minPrice = 0f; maxPrice = Float.MAX_VALUE
                } else {
                    minPrice = 0f; maxPrice = 25000f; sortMode = 1
                }
            }
        },
        QuickFilterChipModel("p_lunch", "Cơm trưa 25k–40k", filter.minPrice == 25000f && filter.maxPrice == 40000f) {
            onMutateFilter {
                if (minPrice == 25000f && maxPrice == 40000f) {
                    minPrice = 0f; maxPrice = Float.MAX_VALUE
                } else {
                    minPrice = 25000f; maxPrice = 40000f
                }
            }
        },
        QuickFilterChipModel("study", "Chạy deadline", filter.isStudySpaceOnly) {
            onMutateFilter { isStudySpaceOnly = !isStudySpaceOnly }
        },
        QuickFilterChipModel("quick_meal", "Ăn nhanh vào ca", filter.isQuickMealOnly) {
            onMutateFilter { isQuickMealOnly = !isQuickMealOnly }
        },
        QuickFilterChipModel("group", "Đi nhóm chia bill", filter.isGroupFriendlyOnly) {
            onMutateFilter { isGroupFriendlyOnly = !isGroupFriendlyOnly }
        },
        QuickFilterChipModel("night", "Cứu đói sau 22h", filter.isNightFoodOnly) {
            onMutateFilter { isNightFoodOnly = !isNightFoodOnly }
        },
        QuickFilterChipModel("open", "Đang mở", filter.isOpenOnly) {
            onMutateFilter { isOpenOnly = !isOpenOnly }
        },
        QuickFilterChipModel("nearest", "Gần nhất", filter.sortMode == 3) {
            onMutateFilter { sortMode = if (sortMode == 3) 0 else 3 }
        },
        QuickFilterChipModel("rating4", "4.0★ trở lên", filter.minRating >= 4.0f) {
            onMutateFilter { minRating = if (minRating >= 4.0f) 0f else 4.0f }
        },
        QuickFilterChipModel("student", "SV yêu thích", filter.isStudentFavOnly) {
            onMutateFilter { isStudentFavOnly = !isStudentFavOnly }
        },
        QuickFilterChipModel("partner", "Đối tác", filter.isPartner) {
            onMutateFilter { isPartner = !isPartner }
        },
        QuickFilterChipModel("ac", "Điều hòa", filter.isAirConditionerOnly) {
            onMutateFilter { isAirConditionerOnly = !isAirConditionerOnly }
        },
        QuickFilterChipModel("wifi", "Wi-Fi", filter.isWifiOnly) {
            onMutateFilter { isWifiOnly = !isWifiOnly }
        },
        QuickFilterChipModel("parking", "Gửi xe", filter.isParkingOnly || filter.isFreeParkingOnly) {
            onMutateFilter {
                val next = !(isParkingOnly || isFreeParkingOnly)
                isParkingOnly = next
                isFreeParkingOnly = next
            }
        },
        QuickFilterChipModel("qr", "QR / Thẻ", filter.isQrPaymentOnly) {
            onMutateFilter { isQrPaymentOnly = !isQrPaymentOnly }
        },
        QuickFilterChipModel("delivery", "Giao hàng", filter.isDeliveryOnly) {
            onMutateFilter { isDeliveryOnly = !isDeliveryOnly }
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
                                if (uiState.hasActiveFilter) {
                                    Badge(
                                        containerColor = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(8.dp)
                                    )
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "Bộ lọc nâng cao",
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
