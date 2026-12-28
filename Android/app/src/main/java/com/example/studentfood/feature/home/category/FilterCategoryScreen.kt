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
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AttachMoney
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Chair
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Cookie
import androidx.compose.material.icons.rounded.DeliveryDining
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalParking
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WorkspacePremium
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentGradientButton
import com.example.studentfood.core.ui.theme.StudentOutlinedPillButton
import com.example.studentfood.core.ui.theme.StudentTextField
import com.example.studentfood.core.ui.theme.StudentTheme
import com.example.studentfood.domain.model.place.CategoryFilter
import com.example.studentfood.feature.home.common.components.HomeTopBar

private data class SortOptionItem(
    val mode: Int,
    val label: String,
    val icon: ImageVector
)

private data class FilterOptionChip(
    val id: String,
    val label: String,
    val icon: ImageVector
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

    // 1. Ngân sách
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

    // 2. Khoảng cách (0.5f / 1f / 3f km)
    var maxDistanceKm by remember(initialFilter) { mutableFloatStateOf(initialFilter.maxDistanceKm) }

    // 3. Thời điểm (MORNING / NOON / EVENING / LATE_NIGHT)
    var timeSlot by remember(initialFilter) {
        mutableStateOf(
            initialFilter.timeSlot?.takeIf { it.isNotBlank() }
                ?: if (initialFilter.isNightFoodOnly) CategoryFilter.TIME_LATE_NIGHT else null
        )
    }

    // 4. Nhu cầu ăn uống (FILLING / SNACK / DRINK)
    var mealNeed by remember(initialFilter) { mutableStateOf(initialFilter.mealNeed) }

    // 5. Đi cùng ai (SOLO / COUPLE / GROUP)
    var groupSize by remember(initialFilter) {
        mutableStateOf(
            initialFilter.groupSize?.takeIf { it.isNotBlank() }
                ?: if (initialFilter.isGroupFriendlyOnly) CategoryFilter.GROUP_FRIENDS else null
        )
    }

    // Kịch bản nhanh
    var activeScenario by remember(initialFilter) { mutableStateOf(initialFilter.studentScenario) }

    // 6. Tiện ích quán
    var isSeatingOnly by remember(initialFilter) { mutableStateOf(initialFilter.isSeatingOnly) }
    var isAirConditionerOnly by remember(initialFilter) { mutableStateOf(initialFilter.isAirConditionerOnly) }
    var isWifiOnly by remember(initialFilter) { mutableStateOf(initialFilter.isWifiOnly) }
    var isStudySpaceOnly by remember(initialFilter) { mutableStateOf(initialFilter.isStudySpaceOnly) }
    var isParkingOnly by remember(initialFilter) {
        mutableStateOf(initialFilter.isParkingOnly || initialFilter.isFreeParkingOnly)
    }
    var isQrPaymentOnly by remember(initialFilter) { mutableStateOf(initialFilter.isQrPaymentOnly) }
    var isDeliveryOnly by remember(initialFilter) { mutableStateOf(initialFilter.isDeliveryOnly) }

    // Trạng thái, đánh giá, sắp xếp
    var isOpenOnly by remember(initialFilter) { mutableStateOf(initialFilter.isOpenOnly) }
    var minRating by remember(initialFilter) { mutableFloatStateOf(initialFilter.minRating) }
    var sortMode by remember(initialFilter) { mutableIntStateOf(initialFilter.sortMode) }

    fun resetAllFilters() {
        minPriceText = ""
        maxPriceText = ""
        maxDistanceKm = 0f
        timeSlot = null
        mealNeed = null
        groupSize = null
        activeScenario = null
        isSeatingOnly = false
        isAirConditionerOnly = false
        isWifiOnly = false
        isStudySpaceOnly = false
        isParkingOnly = false
        isQrPaymentOnly = false
        isDeliveryOnly = false
        isOpenOnly = false
        minRating = 0f
        sortMode = CategoryFilter.SORT_DEFAULT
    }

    fun toggleScenario(scenarioId: String) {
        if (activeScenario == scenarioId) {
            resetAllFilters()
            return
        }
        val f = CategoryFilter().apply { applyScenario(scenarioId) }
        minPriceText = if (f.minPrice > 0f) f.minPrice.toInt().toString() else ""
        maxPriceText = if (f.maxPrice < Float.MAX_VALUE) f.maxPrice.toInt().toString() else ""
        maxDistanceKm = f.maxDistanceKm
        timeSlot = f.timeSlot
        mealNeed = f.mealNeed
        groupSize = f.groupSize
        activeScenario = f.studentScenario
        isSeatingOnly = f.isSeatingOnly
        isAirConditionerOnly = f.isAirConditionerOnly
        isWifiOnly = f.isWifiOnly
        isStudySpaceOnly = f.isStudySpaceOnly
        isParkingOnly = f.isParkingOnly
        isQrPaymentOnly = f.isQrPaymentOnly
        isDeliveryOnly = f.isDeliveryOnly
        isOpenOnly = f.isOpenOnly
        minRating = f.minRating
        sortMode = f.sortMode
    }

    val scenarioOptions = remember {
        listOf(
            FilterOptionChip(CategoryFilter.SCENARIO_BUDGET_25K, "Có 25K ăn gì?", Icons.Rounded.AccountBalanceWallet),
            FilterOptionChip(CategoryFilter.SCENARIO_NEAR_CAMPUS, "Ngon gần trường", Icons.Rounded.LocationOn),
            FilterOptionChip(CategoryFilter.SCENARIO_GROUP_BILL, "Nhóm 4 người", Icons.Rounded.Groups),
            FilterOptionChip(CategoryFilter.SCENARIO_LATE_NIGHT, "Đồ ăn đêm", Icons.Rounded.NightsStay),
            FilterOptionChip(CategoryFilter.SCENARIO_GOOD_AND_CHEAP, "Vừa ngon vừa rẻ", Icons.Rounded.WorkspacePremium),
            FilterOptionChip(CategoryFilter.SCENARIO_STUDY_DEADLINE, "Ngồi học bài", Icons.Rounded.LaptopMac)
        )
    }

    val pricePresets = remember {
        listOf(
            Triple("Dưới 20K", 0, 20000),
            Triple("20K – 35K", 20000, 35000),
            Triple("35K – 50K", 35000, 50000),
            Triple("Trên 50K", 50000, -1)
        )
    }

    val distanceOptions = remember {
        listOf(
            0.5f to "≤ 500m",
            1f to "≤ 1km",
            3f to "≤ 3km"
        )
    }

    val timeSlotOptions = remember {
        listOf(
            FilterOptionChip(CategoryFilter.TIME_MORNING, "Sáng", Icons.Rounded.WbTwilight),
            FilterOptionChip(CategoryFilter.TIME_NOON, "Trưa", Icons.Rounded.WbSunny),
            FilterOptionChip(CategoryFilter.TIME_EVENING, "Tối", Icons.Rounded.AccessTime),
            FilterOptionChip(CategoryFilter.TIME_LATE_NIGHT, "Đêm", Icons.Rounded.NightsStay)
        )
    }

    val mealNeedOptions = remember {
        listOf(
            FilterOptionChip(CategoryFilter.NEED_FILLING, "Ăn no", Icons.Rounded.Restaurant),
            FilterOptionChip(CategoryFilter.NEED_SNACK, "Ăn vặt", Icons.Rounded.Cookie),
            FilterOptionChip(CategoryFilter.NEED_DRINK, "Uống nước", Icons.Rounded.LocalCafe)
        )
    }

    val groupOptions = remember {
        listOf(
            FilterOptionChip(CategoryFilter.GROUP_SOLO, "Đi một mình", Icons.Rounded.Person),
            FilterOptionChip(CategoryFilter.GROUP_COUPLE, "Đi đôi", Icons.Rounded.Groups),
            FilterOptionChip(CategoryFilter.GROUP_FRIENDS, "Nhóm bạn", Icons.Rounded.Groups)
        )
    }

    val sortOptions = remember {
        listOf(
            SortOptionItem(CategoryFilter.SORT_DEFAULT, "Phù hợp nhất", Icons.Rounded.AutoAwesome),
            SortOptionItem(CategoryFilter.SORT_GOOD_AND_CHEAP, "Vừa ngon vừa rẻ", Icons.Rounded.WorkspacePremium),
            SortOptionItem(CategoryFilter.SORT_NEAREST, "Gần tôi nhất", Icons.Rounded.NearMe),
            SortOptionItem(CategoryFilter.SORT_TOP_RATED, "Đánh giá cao nhất", Icons.Rounded.Star),
            SortOptionItem(CategoryFilter.SORT_CHEAPEST, "Giá rẻ nhất", Icons.Rounded.AttachMoney),
            SortOptionItem(CategoryFilter.SORT_POPULAR, "Phổ biến nhất", Icons.Rounded.TrendingUp)
        )
    }

    val ratingOptions = remember { listOf(3.5f, 4.0f, 4.5f) }

    val activeFilterCount = listOf(
        minPriceText.isNotBlank() || maxPriceText.isNotBlank(),
        maxDistanceKm > 0f,
        !timeSlot.isNullOrBlank(),
        !mealNeed.isNullOrBlank(),
        !groupSize.isNullOrBlank(),
        isSeatingOnly,
        isAirConditionerOnly,
        isWifiOnly,
        isStudySpaceOnly,
        isParkingOnly,
        isQrPaymentOnly,
        isDeliveryOnly,
        isOpenOnly,
        minRating > 0f,
        sortMode != CategoryFilter.SORT_DEFAULT
    ).count { it }

    StudentAmbientBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                HomeTopBar(
                    title = "Bộ lọc 6 tiêu chí",
                    onBack = onBack,
                    trailingContent = {
                        if (activeFilterCount > 0) {
                            Surface(
                                shape = CircleShape,
                                color = studentColors.brandSoftContainer
                            ) {
                                Text(
                                    text = "$activeFilterCount tiêu chí",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp
                                    ),
                                    color = studentColors.brandText,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = dimens.spacingL, vertical = dimens.spacingS),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Kịch bản nhu cầu sinh viên nhanh
                    FilterSectionCard(
                        title = "Chọn nhanh theo tình huống",
                        badgeText = "1 chạm"
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            scenarioOptions.forEach { sc ->
                                FilterPillChip(
                                    label = sc.label,
                                    selected = activeScenario == sc.id,
                                    leadingIcon = sc.icon,
                                    onClick = { toggleScenario(sc.id) }
                                )
                            }
                        }
                    }

                    // 1. Theo ngân sách
                    FilterSectionCard(
                        title = "1. Theo ngân sách",
                        badgeText = formatPriceBadge(minPriceText, maxPriceText)
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pricePresets.forEach { (label, minVal, maxVal) ->
                                val expMin = if (minVal > 0) minVal.toString() else ""
                                val expMax = if (maxVal > 0) maxVal.toString() else ""
                                val isSelected = minPriceText == expMin && maxPriceText == expMax
                                FilterPillChip(
                                    label = label,
                                    selected = isSelected,
                                    leadingIcon = Icons.Rounded.AccountBalanceWallet,
                                    onClick = {
                                        activeScenario = null
                                        if (isSelected) {
                                            minPriceText = ""
                                            maxPriceText = ""
                                        } else {
                                            minPriceText = expMin
                                            maxPriceText = expMax
                                        }
                                    }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StudentTextField(
                                value = minPriceText,
                                onValueChange = { input ->
                                    activeScenario = null
                                    minPriceText = input.filter { it.isDigit() }
                                },
                                label = "Từ (đ)",
                                placeholder = "0",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "–",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            StudentTextField(
                                value = maxPriceText,
                                onValueChange = { input ->
                                    activeScenario = null
                                    maxPriceText = input.filter { it.isDigit() }
                                },
                                label = "Đến (đ)",
                                placeholder = "50000",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // 2. Theo khoảng cách
                    FilterSectionCard(
                        title = "2. Theo khoảng cách",
                        badgeText = when (maxDistanceKm) {
                            0.5f -> "≤ 500m"
                            1f -> "≤ 1km"
                            3f -> "≤ 3km"
                            else -> null
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            distanceOptions.forEach { (km, label) ->
                                val selected = maxDistanceKm == km
                                FilterEqualTile(
                                    label = label,
                                    icon = Icons.Rounded.LocationOn,
                                    selected = selected,
                                    onClick = {
                                        activeScenario = null
                                        maxDistanceKm = if (selected) 0f else km
                                        if (!selected && sortMode == CategoryFilter.SORT_DEFAULT) {
                                            sortMode = CategoryFilter.SORT_NEAREST
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // 3. Theo thời điểm
                    FilterSectionCard(
                        title = "3. Theo thời điểm",
                        badgeText = timeSlotOptions.firstOrNull { it.id == timeSlot }?.label
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            timeSlotOptions.forEach { slot ->
                                val selected = timeSlot == slot.id
                                FilterPillChip(
                                    label = slot.label,
                                    selected = selected,
                                    leadingIcon = slot.icon,
                                    onClick = {
                                        activeScenario = null
                                        timeSlot = if (selected) null else slot.id
                                    }
                                )
                            }
                            FilterPillChip(
                                label = "Đang mở cửa",
                                selected = isOpenOnly,
                                leadingIcon = Icons.Rounded.AccessTime,
                                onClick = { isOpenOnly = !isOpenOnly }
                            )
                        }
                    }

                    // 4. Theo nhu cầu
                    FilterSectionCard(
                        title = "4. Theo nhu cầu ăn uống",
                        badgeText = mealNeedOptions.firstOrNull { it.id == mealNeed }?.label
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            mealNeedOptions.forEach { item ->
                                val selected = mealNeed == item.id
                                FilterEqualTile(
                                    label = item.label,
                                    icon = item.icon,
                                    selected = selected,
                                    onClick = {
                                        activeScenario = null
                                        mealNeed = if (selected) null else item.id
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // 5. Theo nhóm
                    FilterSectionCard(
                        title = "5. Đi cùng ai (Nhóm)",
                        badgeText = groupOptions.firstOrNull { it.id == groupSize }?.label
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            groupOptions.forEach { item ->
                                val selected = groupSize == item.id
                                FilterEqualTile(
                                    label = item.label,
                                    icon = item.icon,
                                    selected = selected,
                                    onClick = {
                                        activeScenario = null
                                        groupSize = if (selected) null else item.id
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // 6. Theo tiện ích (Chọn nhiều)
                    FilterSectionCard(
                        title = "6. Theo tiện ích quán",
                        badgeText = "Chọn nhiều"
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterPillChip(
                                label = "Có chỗ ngồi",
                                selected = isSeatingOnly,
                                leadingIcon = Icons.Rounded.Chair,
                                onClick = { activeScenario = null; isSeatingOnly = !isSeatingOnly }
                            )
                            FilterPillChip(
                                label = "Điều hòa",
                                selected = isAirConditionerOnly,
                                leadingIcon = Icons.Rounded.AcUnit,
                                onClick = { activeScenario = null; isAirConditionerOnly = !isAirConditionerOnly }
                            )
                            FilterPillChip(
                                label = "Wi-Fi",
                                selected = isWifiOnly,
                                leadingIcon = Icons.Rounded.Wifi,
                                onClick = { activeScenario = null; isWifiOnly = !isWifiOnly }
                            )
                            FilterPillChip(
                                label = "Chỗ học bài",
                                selected = isStudySpaceOnly,
                                leadingIcon = Icons.Rounded.LaptopMac,
                                onClick = { activeScenario = null; isStudySpaceOnly = !isStudySpaceOnly }
                            )
                            FilterPillChip(
                                label = "Gửi xe",
                                selected = isParkingOnly,
                                leadingIcon = Icons.Rounded.LocalParking,
                                onClick = { activeScenario = null; isParkingOnly = !isParkingOnly }
                            )
                            FilterPillChip(
                                label = "Thanh toán QR",
                                selected = isQrPaymentOnly,
                                leadingIcon = Icons.Rounded.QrCode2,
                                onClick = { activeScenario = null; isQrPaymentOnly = !isQrPaymentOnly }
                            )
                            FilterPillChip(
                                label = "Giao hàng",
                                selected = isDeliveryOnly,
                                leadingIcon = Icons.Rounded.DeliveryDining,
                                onClick = { activeScenario = null; isDeliveryOnly = !isDeliveryOnly }
                            )
                        }
                    }

                    // Đánh giá tối thiểu
                    FilterSectionCard(
                        title = "Đánh giá tối thiểu",
                        badgeText = if (minRating > 0f) "≥ ${minRating}★" else null
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterPillChip(
                                label = "Mọi mức",
                                selected = minRating == 0f,
                                onClick = { activeScenario = null; minRating = 0f }
                            )
                            ratingOptions.forEach { rating ->
                                FilterPillChip(
                                    label = "Từ ${rating}★",
                                    selected = minRating == rating,
                                    leadingIcon = Icons.Rounded.Star,
                                    leadingIconTint = if (minRating == rating) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        Color(0xFFF59E0B)
                                    },
                                    onClick = {
                                        activeScenario = null
                                        minRating = if (minRating == rating) 0f else rating
                                    }
                                )
                            }
                        }
                    }

                    // Sắp xếp kết quả
                    FilterSectionCard(title = "Sắp xếp theo") {
                        Column {
                            sortOptions.forEachIndexed { idx, opt ->
                                val selected = sortMode == opt.mode
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable(role = Role.RadioButton) {
                                            sortMode = opt.mode
                                        }
                                        .padding(horizontal = 6.dp, vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = opt.icon,
                                        contentDescription = null,
                                        tint = if (selected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        modifier = Modifier.size(19.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = opt.label,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontSize = 13.5.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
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
                                if (idx < sortOptions.lastIndex) {
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Bottom sticky CTA bar (touch target >= 48dp)
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = dimens.spacingL, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StudentOutlinedPillButton(
                            text = "Đặt lại",
                            onClick = { resetAllFilters() },
                            modifier = Modifier.weight(0.36f)
                        )
                        StudentGradientButton(
                            text = if (activeFilterCount > 0) "Áp dụng ($activeFilterCount)" else "Áp dụng bộ lọc",
                            showTrailingChevron = false,
                            onClick = {
                                val rawMin = minPriceText.toFloatOrNull() ?: 0f
                                val rawMax = maxPriceText.toFloatOrNull() ?: Float.MAX_VALUE
                                val finalMin = if (rawMax < Float.MAX_VALUE && rawMin > rawMax) rawMax else rawMin
                                val finalMax = if (rawMax < Float.MAX_VALUE && rawMin > rawMax) rawMin else rawMax

                                val result = copyFilter(initialFilter).apply {
                                    minPrice = finalMin
                                    maxPrice = finalMax
                                    this.maxDistanceKm = maxDistanceKm
                                    this.timeSlot = timeSlot
                                    this.mealNeed = mealNeed
                                    this.groupSize = groupSize
                                    this.studentScenario = activeScenario
                                    this.minRating = minRating
                                    this.sortMode = sortMode
                                    this.isOpenOnly = isOpenOnly
                                    this.isSeatingOnly = isSeatingOnly
                                    this.isNightFoodOnly = timeSlot == CategoryFilter.TIME_LATE_NIGHT
                                    this.isGroupFriendlyOnly = groupSize == CategoryFilter.GROUP_FRIENDS
                                    this.isWifiOnly = isWifiOnly
                                    this.isAirConditionerOnly = isAirConditionerOnly
                                    this.isParkingOnly = isParkingOnly
                                    this.isFreeParkingOnly = isParkingOnly
                                    this.isQrPaymentOnly = isQrPaymentOnly
                                    this.isDeliveryOnly = isDeliveryOnly
                                    this.isStudySpaceOnly = isStudySpaceOnly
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
private fun FilterEqualTile(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(56.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(role = Role.Button, onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        },
        border = if (selected) {
            null
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 11.5.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                ),
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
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
                        fontSize = 14.5.sp,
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
            .height(38.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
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
                Spacer(modifier = Modifier.width(6.dp))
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
    fun fmt(v: Int): String = if (v >= 1000 && v % 1000 == 0) "${v / 1000}K" else "${v}đ"
    return when {
        min != null && max != null -> "${fmt(min)} – ${fmt(max)}"
        min != null -> "Từ ${fmt(min)}"
        max != null -> "≤ ${fmt(max)}"
        else -> null
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Filter 6 Dimensions - Light")
@Composable
private fun FilterCategoryLightPreview() {
    StudentTheme(darkTheme = false) {
        FilterCategoryScreen(
            initialFilter = CategoryFilter().apply { applyScenario(CategoryFilter.SCENARIO_STUDY_DEADLINE) },
            onBack = {},
            onApplyFilter = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Filter 6 Dimensions - Dark")
@Composable
private fun FilterCategoryDarkPreview() {
    StudentTheme(darkTheme = true) {
        FilterCategoryScreen(
            initialFilter = CategoryFilter().apply { applyScenario(CategoryFilter.SCENARIO_GROUP_BILL) },
            onBack = {},
            onApplyFilter = {}
        )
    }
}
