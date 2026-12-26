package com.example.studentfood.feature.home.category

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.AttachMoney
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeliveryDining
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.LocalParking
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studentfood.domain.model.place.CategoryFilter
import com.example.studentfood.feature.home.common.components.HomeTopBar
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentGradientButton
import com.example.studentfood.core.ui.theme.StudentOutlinedPillButton
import com.example.studentfood.core.ui.theme.StudentTextField
import com.example.studentfood.core.ui.theme.StudentTheme

private data class SortOptionItem(
    val mode: Int,
    val label: String,
    val icon: ImageVector
)

private data class FilterToggleOption(
    val label: String,
    val icon: ImageVector,
    val selected: Boolean,
    val onToggle: () -> Unit
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FilterCategoryScreen(
    initialFilter: CategoryFilter,
    onBack: () -> Unit,
    onApplyFilter: (CategoryFilter) -> Unit
) {
    val dimens = StudentTheme.dimens
    val studentColors = StudentTheme.colors

    var minPriceText by remember(initialFilter) {
        mutableStateOf(if (initialFilter.minPrice > 0f) initialFilter.minPrice.toInt().toString() else "")
    }
    var maxPriceText by remember(initialFilter) {
        mutableStateOf(
            if (initialFilter.maxPrice > 0f && initialFilter.maxPrice < Float.MAX_VALUE) {
                initialFilter.maxPrice.toInt().toString()
            } else ""
        )
    }
    var minRating by remember(initialFilter) { mutableFloatStateOf(initialFilter.minRating) }
    var sortMode by remember(initialFilter) { mutableIntStateOf(initialFilter.sortMode) }

    var isOpenOnly by remember(initialFilter) { mutableStateOf(initialFilter.isOpenOnly) }
    var isStudentFavOnly by remember(initialFilter) { mutableStateOf(initialFilter.isStudentFavOnly) }
    var isNightFoodOnly by remember(initialFilter) { mutableStateOf(initialFilter.isNightFoodOnly) }
    var isPartner by remember(initialFilter) { mutableStateOf(initialFilter.isPartner) }

    var isWifiOnly by remember(initialFilter) { mutableStateOf(initialFilter.isWifiOnly) }
    var isAirConditionerOnly by remember(initialFilter) { mutableStateOf(initialFilter.isAirConditionerOnly) }
    var isParkingOnly by remember(initialFilter) {
        mutableStateOf(initialFilter.isParkingOnly || initialFilter.isFreeParkingOnly)
    }
    var isQrPaymentOnly by remember(initialFilter) { mutableStateOf(initialFilter.isQrPaymentOnly) }
    var isDeliveryOnly by remember(initialFilter) { mutableStateOf(initialFilter.isDeliveryOnly) }
    var isStudySpaceOnly by remember(initialFilter) { mutableStateOf(initialFilter.isStudySpaceOnly) }
    var isQuickMealOnly by remember(initialFilter) { mutableStateOf(initialFilter.isQuickMealOnly) }
    var isGroupFriendlyOnly by remember(initialFilter) { mutableStateOf(initialFilter.isGroupFriendlyOnly) }

    val sortOptions = remember {
        listOf(
            SortOptionItem(0, "Mặc định (Phù hợp nhất)", Icons.Rounded.AutoAwesome),
            SortOptionItem(3, "Gần tôi nhất", Icons.Rounded.NearMe),
            SortOptionItem(4, "Đánh giá cao nhất", Icons.Rounded.Star),
            SortOptionItem(1, "Giá rẻ nhất", Icons.Rounded.AttachMoney),
            SortOptionItem(2, "Phổ biến / Nhiều đánh giá", Icons.Rounded.TrendingUp)
        )
    }
    val pricePresets = remember {
        listOf(
            Triple("Dưới 25k", 0, 25000),
            Triple("25k - 40k", 25000, 40000),
            Triple("40k - 70k", 40000, 70000),
            Triple("Trên 70k", 70000, -1)
        )
    }
    val ratingOptions = remember { listOf(3.5f, 4.0f, 4.5f, 4.8f, 5.0f) }

    val activeFilterCount = listOf(
        minPriceText.isNotBlank() || maxPriceText.isNotBlank(),
        minRating > 0f,
        sortMode != 0,
        isOpenOnly,
        isStudentFavOnly,
        isNightFoodOnly,
        isPartner,
        isWifiOnly,
        isAirConditionerOnly,
        isParkingOnly,
        isQrPaymentOnly,
        isDeliveryOnly,
        isStudySpaceOnly,
        isQuickMealOnly,
        isGroupFriendlyOnly
    ).count { it }

    fun resetAllFilters() {
        minPriceText = ""
        maxPriceText = ""
        minRating = 0f
        sortMode = 0
        isOpenOnly = false
        isStudentFavOnly = false
        isNightFoodOnly = false
        isPartner = false
        isWifiOnly = false
        isAirConditionerOnly = false
        isParkingOnly = false
        isQrPaymentOnly = false
        isDeliveryOnly = false
        isStudySpaceOnly = false
        isQuickMealOnly = false
        isGroupFriendlyOnly = false
    }

    val studentPresets = listOf(
        FilterToggleOption(
            label = "Cuối tháng < 25k",
            icon = Icons.Rounded.AttachMoney,
            selected = minPriceText == "0" && maxPriceText == "25000" && sortMode == 1
        ) {
            if (minPriceText == "0" && maxPriceText == "25000" && sortMode == 1) {
                minPriceText = ""; maxPriceText = ""; sortMode = 0
            } else {
                resetAllFilters()
                minPriceText = "0"; maxPriceText = "25000"; sortMode = 1
            }
        },
        FilterToggleOption(
            label = "Cơm trưa 25k–40k",
            icon = Icons.Rounded.AccessTime,
            selected = minPriceText == "25000" && maxPriceText == "40000" && isOpenOnly
        ) {
            if (minPriceText == "25000" && maxPriceText == "40000" && isOpenOnly) {
                minPriceText = ""; maxPriceText = ""; isOpenOnly = false
            } else {
                resetAllFilters()
                minPriceText = "25000"; maxPriceText = "40000"; isOpenOnly = true; sortMode = 3
            }
        },
        FilterToggleOption(
            label = "Chạy deadline",
            icon = Icons.Rounded.LaptopMac,
            selected = isStudySpaceOnly && isWifiOnly
        ) {
            if (isStudySpaceOnly && isWifiOnly) {
                isStudySpaceOnly = false; isWifiOnly = false; isAirConditionerOnly = false
            } else {
                resetAllFilters()
                isStudySpaceOnly = true; isWifiOnly = true; isAirConditionerOnly = true
            }
        },
        FilterToggleOption(
            label = "Ăn nhanh vào ca",
            icon = Icons.Rounded.Fastfood,
            selected = isQuickMealOnly && sortMode == 3
        ) {
            if (isQuickMealOnly && sortMode == 3) {
                isQuickMealOnly = false; sortMode = 0; isOpenOnly = false
            } else {
                resetAllFilters()
                isQuickMealOnly = true; isOpenOnly = true; sortMode = 3
            }
        },
        FilterToggleOption(
            label = "Đi nhóm chia bill",
            icon = Icons.Rounded.Groups,
            selected = isGroupFriendlyOnly
        ) {
            if (isGroupFriendlyOnly) {
                isGroupFriendlyOnly = false; minRating = 0f
            } else {
                resetAllFilters()
                isGroupFriendlyOnly = true; minRating = 4.0f
            }
        },
        FilterToggleOption(
            label = "Cứu đói sau 22h",
            icon = Icons.Rounded.NightsStay,
            selected = isNightFoodOnly
        ) {
            if (isNightFoodOnly) {
                isNightFoodOnly = false
            } else {
                resetAllFilters()
                isNightFoodOnly = true
            }
        }
    )

    val statusOptions = listOf(
        FilterToggleOption("Đang mở cửa", Icons.Rounded.AccessTime, isOpenOnly) { isOpenOnly = !isOpenOnly },
        FilterToggleOption("SV yêu thích", Icons.Rounded.Favorite, isStudentFavOnly) { isStudentFavOnly = !isStudentFavOnly },
        FilterToggleOption("Cứu đói sau 22h", Icons.Rounded.NightsStay, isNightFoodOnly) { isNightFoodOnly = !isNightFoodOnly },
        FilterToggleOption("Quán học bài / Ổ cắm", Icons.Rounded.LaptopMac, isStudySpaceOnly) { isStudySpaceOnly = !isStudySpaceOnly },
        FilterToggleOption("Ăn nhanh vào ca", Icons.Rounded.Fastfood, isQuickMealOnly) { isQuickMealOnly = !isQuickMealOnly },
        FilterToggleOption("Đi nhóm chia bill", Icons.Rounded.Groups, isGroupFriendlyOnly) { isGroupFriendlyOnly = !isGroupFriendlyOnly },
        FilterToggleOption("Đối tác xác thực", Icons.Rounded.Verified, isPartner) { isPartner = !isPartner }
    )

    val amenityOptions = listOf(
        FilterToggleOption("Wi-Fi", Icons.Rounded.Wifi, isWifiOnly) { isWifiOnly = !isWifiOnly },
        FilterToggleOption("Điều hòa", Icons.Rounded.AcUnit, isAirConditionerOnly) { isAirConditionerOnly = !isAirConditionerOnly },
        FilterToggleOption("Gửi xe", Icons.Rounded.LocalParking, isParkingOnly) { isParkingOnly = !isParkingOnly },
        FilterToggleOption("Thanh toán QR", Icons.Rounded.QrCode2, isQrPaymentOnly) { isQrPaymentOnly = !isQrPaymentOnly },
        FilterToggleOption("Giao hàng", Icons.Rounded.DeliveryDining, isDeliveryOnly) { isDeliveryOnly = !isDeliveryOnly }
    )

    val parsedMinPrice = minPriceText.toFloatOrNull() ?: 0f
    val parsedMaxPrice = maxPriceText.toFloatOrNull() ?: Float.MAX_VALUE
    val hasPriceOrderWarning = maxPriceText.isNotBlank() && parsedMinPrice > parsedMaxPrice

    StudentAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            HomeTopBar(
                title = "Bộ lọc nâng cao",
                onBack = onBack,
                trailingContent = {
                    if (activeFilterCount > 0) {
                        Surface(
                            modifier = Modifier
                                .padding(end = dimens.spacingS)
                                .clip(CircleShape)
                                .clickable(onClick = ::resetAllFilters),
                            shape = CircleShape,
                            color = studentColors.brandSoftContainer
                        ) {
                            Text(
                                text = "Đặt lại ($activeFilterCount)",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = studentColors.brandText,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = dimens.spacingL, vertical = dimens.spacingS),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 0. Combo lọc nhanh chuẩn HSSV (1 chạm)
                FilterSectionCard(
                    title = "Combo chuẩn HSSV",
                    badgeText = "1 chạm"
                ) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        studentPresets.forEach { preset ->
                            FilterPillChip(
                                label = preset.label,
                                selected = preset.selected,
                                onClick = preset.onToggle,
                                leadingIcon = preset.icon
                            )
                        }
                    }
                }

                // 1. Sắp xếp theo
                FilterSectionCard(title = "Sắp xếp theo") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        sortOptions.forEach { option ->
                            val selected = sortMode == option.mode
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { sortMode = option.mode },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) {
                                    studentColors.brandSoftContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                },
                                border = BorderStroke(
                                    width = if (selected) 1.2.dp else 1.dp,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                                    }
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (selected) {
                                                    MaterialTheme.colorScheme.primary
                                                } else {
                                                    MaterialTheme.colorScheme.surface
                                                }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = option.icon,
                                            contentDescription = null,
                                            tint = if (selected) {
                                                MaterialTheme.colorScheme.onPrimary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = option.label,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (selected) {
                                            studentColors.brandText
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = if (selected) {
                                            Icons.Rounded.CheckCircle
                                        } else {
                                            Icons.Rounded.RadioButtonUnchecked
                                        },
                                        contentDescription = null,
                                        tint = if (selected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.outline
                                        },
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. Khoảng giá
                FilterSectionCard(
                    title = "Khoảng giá (VNĐ)",
                    badgeText = formatPriceBadge(minPriceText, maxPriceText)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StudentTextField(
                            value = minPriceText,
                            onValueChange = { s -> minPriceText = s.filter(Char::isDigit).take(7) },
                            label = "Tối thiểu",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "–",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        StudentTextField(
                            value = maxPriceText,
                            onValueChange = { s -> maxPriceText = s.filter(Char::isDigit).take(7) },
                            label = "Tối đa",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (hasPriceOrderWarning) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Giá tối thiểu đang lớn hơn tối đa — hệ thống sẽ tự đảo lại khi áp dụng.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pricePresets.forEach { (label, min, max) ->
                            val curMin = minPriceText.toIntOrNull() ?: 0
                            val curMax = maxPriceText.toIntOrNull() ?: -1
                            val selected = (minPriceText.isNotEmpty() || maxPriceText.isNotEmpty()) &&
                                curMin == min && curMax == max
                            FilterPillChip(
                                label = label,
                                selected = selected,
                                onClick = {
                                    if (selected) {
                                        minPriceText = ""
                                        maxPriceText = ""
                                    } else {
                                        minPriceText = if (min > 0) min.toString() else ""
                                        maxPriceText = if (max > 0) max.toString() else ""
                                    }
                                }
                            )
                        }
                    }
                }

                // 3. Đánh giá tối thiểu
                FilterSectionCard(
                    title = "Đánh giá tối thiểu",
                    badgeText = if (minRating > 0f) "★ $minRating+" else null
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ratingOptions.forEach { rating ->
                            val selected = minRating == rating
                            FilterPillChip(
                                label = if (rating >= 5.0f) "5.0" else "$rating+",
                                selected = selected,
                                leadingIcon = Icons.Rounded.Star,
                                leadingIconTint = if (selected) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    studentColors.starGold
                                },
                                onClick = { minRating = if (selected) 0f else rating }
                            )
                        }
                    }
                }

                // 4. Trạng thái & Ưu tiên
                FilterSectionCard(title = "Trạng thái & Nổi bật") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        statusOptions.forEach { opt ->
                            FilterPillChip(
                                label = opt.label,
                                selected = opt.selected,
                                leadingIcon = opt.icon,
                                onClick = opt.onToggle
                            )
                        }
                    }
                }

                // 5. Tiện ích quán ăn
                FilterSectionCard(title = "Tiện ích quán ăn") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        amenityOptions.forEach { opt ->
                            FilterPillChip(
                                label = opt.label,
                                selected = opt.selected,
                                leadingIcon = opt.icon,
                                onClick = opt.onToggle
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
            }

            // Sticky Bottom CTA Bar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 0.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = dimens.spacingL, vertical = dimens.spacingM),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StudentOutlinedPillButton(
                            text = "Đặt lại",
                            onClick = ::resetAllFilters,
                            height = 48.dp,
                            modifier = Modifier.weight(0.36f)
                        )
                        StudentGradientButton(
                            text = if (activeFilterCount > 0) {
                                "Áp dụng ($activeFilterCount)"
                            } else {
                                "Áp dụng bộ lọc"
                            },
                            height = 48.dp,
                            showTrailingChevron = false,
                            onClick = {
                                val rawMin = minPriceText.toFloatOrNull() ?: 0f
                                val rawMax = maxPriceText.toFloatOrNull() ?: Float.MAX_VALUE
                                val finalMin = if (rawMax < Float.MAX_VALUE && rawMin > rawMax) rawMax else rawMin
                                val finalMax = if (rawMax < Float.MAX_VALUE && rawMin > rawMax) rawMin else rawMax

                                val result = copyFilter(initialFilter).apply {
                                    minPrice = finalMin
                                    maxPrice = finalMax
                                    this.minRating = minRating
                                    this.sortMode = sortMode
                                    this.isOpenOnly = isOpenOnly
                                    this.isStudentFavOnly = isStudentFavOnly
                                    this.isNightFoodOnly = isNightFoodOnly
                                    this.isPartner = isPartner
                                    this.isWifiOnly = isWifiOnly
                                    this.isAirConditionerOnly = isAirConditionerOnly
                                    this.isParkingOnly = isParkingOnly
                                    this.isFreeParkingOnly = isParkingOnly
                                    this.isQrPaymentOnly = isQrPaymentOnly
                                    this.isDeliveryOnly = isDeliveryOnly
                                    this.isStudySpaceOnly = isStudySpaceOnly
                                    this.isQuickMealOnly = isQuickMealOnly
                                    this.isGroupFriendlyOnly = isGroupFriendlyOnly
                                }
                                onApplyFilter(result)
                            },
                            modifier = Modifier.weight(0.64f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterSectionCard(
    title: String,
    badgeText: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val dimens = StudentTheme.dimens
    val studentColors = StudentTheme.colors

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 0.dp
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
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
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (!badgeText.isNullOrBlank()) {
                    Surface(
                        shape = CircleShape,
                        color = studentColors.brandSoftContainer
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = studentColors.brandText,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun FilterPillChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    leadingIcon: ImageVector? = null,
    leadingIconTint: Color? = null
) {
    val dimens = StudentTheme.dimens
    Surface(
        modifier = Modifier
            .height(35.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        },
        border = if (selected) {
            null
        } else {
            BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant)
        },
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = leadingIconTint ?: if (selected) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 12.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                ),
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                maxLines = 1
            )
        }
    }
}

private fun formatPriceBadge(minText: String, maxText: String): String? {
    val min = minText.toIntOrNull()
    val max = maxText.toIntOrNull()
    if (min == null && max == null) return null
    fun fmt(v: Int): String = if (v >= 1000 && v % 1000 == 0) "${v / 1000}k" else "${v}đ"
    return when {
        min != null && max != null -> "${fmt(min)} - ${fmt(max)}"
        min != null -> "Từ ${fmt(min)}"
        max != null -> "Đến ${fmt(max)}"
        else -> null
    }
}

// ==================== PREVIEWS ====================

@Preview(showBackground = true, showSystemUi = true, name = "Filter Category - Light")
@Composable
private fun FilterCategoryLightPreview() {
    StudentTheme(darkTheme = false) {
        FilterCategoryScreen(
            initialFilter = CategoryFilter().apply {
                minPrice = 30000f
                maxPrice = 50000f
                minRating = 4.0f
                sortMode = 3
                isOpenOnly = true
                isWifiOnly = true
            },
            onBack = {},
            onApplyFilter = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Filter Category - Dark")
@Composable
private fun FilterCategoryDarkPreview() {
    StudentTheme(darkTheme = true) {
        FilterCategoryScreen(
            initialFilter = CategoryFilter().apply {
                isStudentFavOnly = true
                isDeliveryOnly = true
            },
            onBack = {},
            onApplyFilter = {}
        )
    }
}
