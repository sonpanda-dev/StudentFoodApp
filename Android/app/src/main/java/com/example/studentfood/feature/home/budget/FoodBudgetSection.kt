package com.example.studentfood.feature.home.budget

import androidx.compose.foundation.background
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
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.feature.home.common.components.HomePlaceCardModel
import com.example.studentfood.feature.home.common.components.HomePlaceHorizontalCard
import com.example.studentfood.feature.home.common.components.HomeSectionHeader
import com.example.studentfood.feature.place.PlaceUiMapper

/**
 * Các mức ngân sách ăn uống chuẩn sinh viên (VNĐ) — đồng bộ 100% giữa Web & Android:
 * - null: Tất cả
 * - 20_000: Dưới 20K (0 – 20K)
 * - 35_000: 20K – 35K
 * - 50_000: 35K – 50K
 * - 50_001: Trên 50K
 */
const val BUDGET_CODE_UNDER_20K = 20_000
const val BUDGET_CODE_20_35K = 35_000
const val BUDGET_CODE_35_50K = 50_000
const val BUDGET_CODE_OVER_50K = 50_001

data class StudentBudgetOption(
    val code: Int?,
    val label: String,
    val minPrice: Int?,
    val maxPrice: Int?
)

val STUDENT_BUDGET_OPTIONS: List<StudentBudgetOption> = listOf(
    StudentBudgetOption(null, "Tất cả", null, null),
    StudentBudgetOption(BUDGET_CODE_UNDER_20K, "Dưới 20K", 0, 20_000),
    StudentBudgetOption(BUDGET_CODE_20_35K, "20–35K", 20_000, 35_000),
    StudentBudgetOption(BUDGET_CODE_35_50K, "35–50K", 35_000, 50_000),
    StudentBudgetOption(BUDGET_CODE_OVER_50K, "Trên 50K", 50_000, null)
)

fun resolveBudgetOption(code: Int?): StudentBudgetOption? =
    STUDENT_BUDGET_OPTIONS.firstOrNull { it.code == code }

fun matchesBudgetOption(place: Place?, code: Int?): Boolean {
    if (place == null || code == null) return true
    val opt = resolveBudgetOption(code)
    if (opt == null) {
        return PlaceUiMapper.matchesBudget(place, code)
    }
    val minP = opt.minPrice
    val maxP = opt.maxPrice
    if (maxP != null && !PlaceUiMapper.matchesBudget(place, maxP)) {
        return false
    }
    if (minP != null && minP > 0) {
        val upper = if (place.maxPrice > 0f) place.maxPrice else place.minPrice
        if (upper <= 0f || upper < minP) return false
    }
    return true
}

/**
 * Khu vực "Hôm nay bạn có bao nhiêu tiền để ăn?" trên Home Feed:
 * hàng chip chọn khoảng ngân sách chuẩn + danh sách quán phù hợp.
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
            items(STUDENT_BUDGET_OPTIONS, key = { it.code ?: -1 }) { opt ->
                val selected = selectedBudgetMaxPrice == opt.code
                FilterChip(
                    selected = selected,
                    onClick = { onBudgetSelected(if (selected && opt.code != null) null else opt.code) },
                    leadingIcon = if (opt.code != null) {
                        {
                            Icon(
                                imageVector = Icons.Rounded.AccountBalanceWallet,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    } else null,
                    label = {
                        Text(
                            text = opt.label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        )
                    },
                    shape = CircleShape,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        }

        // Danh sách quán phù hợp ngân sách (chỉ hiển thị khi đã chọn ngân sách)
        if (selectedBudgetMaxPrice != null) {
            val activeLabel = resolveBudgetOption(selectedBudgetMaxPrice)?.label
                ?: "dưới ${selectedBudgetMaxPrice / 1000}K"
            Spacer(modifier = Modifier.height(12.dp))
            HomeSectionHeader(
                title = "Quán ngon tầm giá $activeLabel",
                actionText = if (onViewAllBudgetClick != null) "Lọc thêm" else null,
                onActionClick = onViewAllBudgetClick?.let { cb -> { cb(selectedBudgetMaxPrice) } },
                badgeText = if (onViewAllBudgetClick == null && budgetCards.isNotEmpty()) "${budgetCards.size} quán" else null
            )
            Spacer(modifier = Modifier.height(10.dp))
            if (budgetCards.isEmpty() && !isLoading) {
                Text(
                    text = "Chưa có quán nào trong tầm giá $activeLabel quanh bạn. Thử mức ngân sách khác nhé.",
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

@Preview(showBackground = true, name = "Food Budget - đã chọn 20–35K")
@Composable
private fun FoodBudgetSectionPreview() {
    StudentTheme(darkTheme = false) {
        StudentAmbientBackground {
            FoodBudgetSection(
                selectedBudgetMaxPrice = BUDGET_CODE_20_35K,
                budgetCards = emptyList(),
                isLoading = false,
                onBudgetSelected = {},
                onPlaceClick = {}
            )
        }
    }
}
