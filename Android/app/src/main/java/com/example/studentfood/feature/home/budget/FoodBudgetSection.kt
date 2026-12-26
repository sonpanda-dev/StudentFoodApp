package com.example.studentfood.feature.home.budget

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentTheme
import com.example.studentfood.feature.home.common.components.HomePlaceCardModel
import com.example.studentfood.feature.home.common.components.HomePlaceHorizontalCard
import com.example.studentfood.feature.home.common.components.HomeSectionHeader

/**
 * Các mức ngân sách ăn uống nhanh dành cho sinh viên (VNĐ).
 * null = không giới hạn ngân sách.
 */
val STUDENT_BUDGET_OPTIONS: List<Pair<Int?, String>> = listOf(
    null to "Tất cả",
    20_000 to "Dưới 20K",
    30_000 to "Dưới 30K",
    50_000 to "Dưới 50K",
    100_000 to "Dưới 100K"
)

/**
 * Khu vực "Hôm nay bạn có bao nhiêu tiền để ăn?" trên Home Feed:
 * hàng chip chọn ngân sách + danh sách quán phù hợp (nếu đã chọn ngân sách).
 */
@Composable
fun FoodBudgetSection(
    selectedBudgetMaxPrice: Int?,
    budgetCards: List<HomePlaceCardModel>,
    isLoading: Boolean,
    onBudgetSelected: (Int?) -> Unit,
    onPlaceClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    onViewAllBudgetClick: ((Int) -> Unit)? = null
) {
    val dimens = StudentTheme.dimens

    Column(modifier = modifier.fillMaxWidth()) {
        // Header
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
                text = "Hôm nay bạn có bao nhiêu tiền để ăn?",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Budget chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = dimens.spacingL),
            horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)
        ) {
            items(STUDENT_BUDGET_OPTIONS, key = { it.first ?: -1 }) { (maxPrice, label) ->
                val selected = selectedBudgetMaxPrice == maxPrice
                FilterChip(
                    selected = selected,
                    onClick = { onBudgetSelected(if (selected && maxPrice != null) null else maxPrice) },
                    label = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        }

        // Danh sách quán phù hợp ngân sách (chỉ hiển thị khi đã chọn ngân sách)
        if (selectedBudgetMaxPrice != null) {
            Spacer(modifier = Modifier.height(12.dp))
            HomeSectionHeader(
                title = "Ăn ngon dưới ${formatBudgetLabel(selectedBudgetMaxPrice)}",
                actionText = if (onViewAllBudgetClick != null) "Xem tất cả" else null,
                onActionClick = onViewAllBudgetClick?.let { cb -> { cb(selectedBudgetMaxPrice) } },
                badgeText = if (onViewAllBudgetClick == null && budgetCards.isNotEmpty()) "${budgetCards.size} quán" else null
            )
            Spacer(modifier = Modifier.height(10.dp))
            if (budgetCards.isEmpty() && !isLoading) {
                Text(
                    text = "Chưa có quán nào trong tầm giá này quanh bạn. Thử mức ngân sách cao hơn nhé.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.padding(horizontal = dimens.spacingL)
                )
            } else {
                val rowState = rememberLazyListState()
                LazyRow(
                    state = rowState,
                    contentPadding = PaddingValues(horizontal = dimens.spacingL),
                    horizontalArrangement = Arrangement.spacedBy(dimens.spacingM)
                ) {
                    items(
                        items = budgetCards,
                        key = { "budget_${it.id}" },
                        contentType = { "home_place_horizontal_card" }
                    ) { card ->
                        HomePlaceHorizontalCard(
                            card = card,
                            onClick = { onPlaceClick(card.id) }
                        )
                    }
                }
            }
        }
    }
}

private fun formatBudgetLabel(maxPriceVnd: Int): String {
    return when (maxPriceVnd) {
        20_000 -> "20K"
        30_000 -> "30K"
        50_000 -> "50K"
        100_000 -> "100K"
        else -> "${maxPriceVnd / 1000}K"
    }
}

@Preview(showBackground = true, name = "Food Budget - đã chọn 30K")
@Composable
private fun FoodBudgetSectionPreview() {
    StudentTheme(darkTheme = false) {
        StudentAmbientBackground {
            FoodBudgetSection(
                selectedBudgetMaxPrice = 30_000,
                budgetCards = emptyList(),
                isLoading = false,
                onBudgetSelected = {},
                onPlaceClick = {}
            )
        }
    }
}
