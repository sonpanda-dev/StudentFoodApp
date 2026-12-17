package com.example.studentfood.feature.student.nearby

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AddLocationAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.studentfood.core.ui.components.StudentTopBar
import com.example.studentfood.core.ui.theme.StudentPrimaryButton
import com.example.studentfood.core.ui.theme.StudentSmallButton
import com.example.studentfood.core.ui.theme.StudentTextField
import com.example.studentfood.core.ui.theme.StudentTheme

data class StreetFoodPinPayload(
    val name: String,
    val spotType: String,
    val landmarkHint: String,
    val address: String,
    val timeSlots: List<String>,
    val openingHours: String,
    val minPrice: Int,
    val maxPrice: Int,
    val cuisine: String,
    val latitude: Double,
    val longitude: Double
)

private data class TimeSlotOption(
    val code: String,
    val label: String,
    val defaultStart: String,
    val defaultEnd: String
)

private data class BudgetOption(val label: String, val minPrice: Int, val maxPrice: Int)

private val TIME_SLOT_OPTIONS = listOf(
    TimeSlotOption("MORNING", "Sáng", "06:00", "10:00"),
    TimeSlotOption("LUNCH", "Trưa", "10:00", "14:00"),
    TimeSlotOption("AFTERNOON", "Chiều", "14:00", "18:00"),
    TimeSlotOption("EVENING", "Tối", "18:00", "22:00"),
    TimeSlotOption("LATE_NIGHT", "Đêm", "22:00", "02:00")
)

private val BUDGET_OPTIONS = listOf(
    BudgetOption("15k - 25k", 15_000, 25_000),
    BudgetOption("20k - 35k", 20_000, 35_000),
    BudgetOption("25k - 50k", 25_000, 50_000),
    BudgetOption("35k - 70k", 35_000, 70_000)
)

private val DEFAULT_FOOD_TAGS = listOf(
    "Ăn vặt vỉa hè",
    "Xôi / Bánh mì",
    "Bún / Phở",
    "Cơm bình dân",
    "Trà chanh / Trà đá",
    "Trà sữa",
    "Đồ chiên / Nướng",
    "Bánh tráng / Nem chua",
    "Chè / Kem",
    "Cà phê vỉa hè",
    "Ăn sáng",
    "Ăn đêm"
)

/**
 * Màn hình đầy đủ "Thêm quán ăn lên bản đồ" (ghim nhanh quán vỉa hè / xe đẩy theo khung giờ).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuickPinStreetFoodSheet(
    latitude: Double,
    longitude: Double,
    currentAddress: String,
    isSubmitting: Boolean,
    isLocatingAddress: Boolean = false,
    locationSyncVersion: Int = 0,
    onUseCurrentLocation: () -> Unit = {},
    onDismiss: () -> Unit,
    onSubmit: (StreetFoodPinPayload) -> Unit
) {
    val dimens = StudentTheme.dimens

    var spotType by remember { mutableStateOf("STREET_STALL") }
    var address by remember(currentAddress, locationSyncVersion) {
        mutableStateOf(currentAddress.ifBlank { "" })
    }
    var name by remember { mutableStateOf("") }
    var landmarkHint by remember { mutableStateOf("") }

    // Khung giờ bán (chip gợi ý + 2 EditText Giờ bắt đầu -> Giờ nghỉ bán)
    val selectedSlots = remember { mutableStateListOf("AFTERNOON", "EVENING") }
    var startTime by remember { mutableStateOf("14:00") }
    var endTime by remember { mutableStateOf("22:00") }
    var timeError by remember { mutableStateOf<String?>(null) }

    // Mức giá (chip gợi ý + 2 EditText Từ [X] Đồng -> Đến [X] Đồng)
    var minPriceText by remember { mutableStateOf("15000") }
    var maxPriceText by remember { mutableStateOf("30000") }
    var priceError by remember { mutableStateOf<String?>(null) }

    // Nhóm món ăn (đa chọn nhiều tag + tự thêm tag tùy chỉnh)
    val availableTags = remember { mutableStateListOf<String>().apply { addAll(DEFAULT_FOOD_TAGS) } }
    val selectedTags = remember { mutableStateListOf("Ăn vặt vỉa hè") }
    var customTagInput by remember { mutableStateOf("") }

    var nameError by remember { mutableStateOf<String?>(null) }

    fun syncTimeRangeFromSlots() {
        val ordered = TIME_SLOT_OPTIONS.filter { selectedSlots.contains(it.code) }
        if (ordered.isNotEmpty()) {
            startTime = ordered.first().defaultStart
            endTime = ordered.last().defaultEnd
            timeError = null
        }
    }

    fun addCustomTag() {
        val cleaned = customTagInput.trim()
        if (cleaned.isEmpty()) return
        val existing = availableTags.firstOrNull { it.equals(cleaned, ignoreCase = true) }
        if (existing != null) {
            if (!selectedTags.contains(existing)) {
                selectedTags.add(existing)
            }
        } else {
            availableTags.add(cleaned)
            selectedTags.add(cleaned)
        }
        customTagInput = ""
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            StudentTopBar(
                title = "Thêm quán ăn lên bản đồ",
                showBack = true,
                onBackClick = { if (!isSubmitting) onDismiss() }
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = dimens.elevationM
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = dimens.spacingL, vertical = dimens.spacingM)
                ) {
                    StudentPrimaryButton(
                        text = "Gửi duyệt lên bản đồ",
                        isLoading = isSubmitting,
                        enabled = !isSubmitting,
                        onClick = {
                            val trimmedName = name.trim()
                            if (trimmedName.length < 3) {
                                nameError = "Vui lòng nhập tên quán tối thiểu 3 ký tự"
                                return@StudentPrimaryButton
                            }
                            val startTrimmed = startTime.trim()
                            val endTrimmed = endTime.trim()
                            if (startTrimmed.isEmpty() || endTrimmed.isEmpty()) {
                                timeError = "Vui lòng nhập giờ bắt đầu và giờ nghỉ bán"
                                return@StudentPrimaryButton
                            }

                            val parsedMin = minPriceText.filter { it.isDigit() }.toIntOrNull()
                            val parsedMax = maxPriceText.filter { it.isDigit() }.toIntOrNull()
                            if (parsedMin == null || parsedMax == null || parsedMin <= 0 || parsedMax <= 0) {
                                priceError = "Vui lòng nhập mức giá hợp lệ (VNĐ)"
                                return@StudentPrimaryButton
                            }
                            if (parsedMax < parsedMin) {
                                priceError = "Giá đến phải lớn hơn hoặc bằng giá từ"
                                return@StudentPrimaryButton
                            }

                            val finalTags = if (selectedTags.isEmpty()) {
                                "Ăn vặt vỉa hè"
                            } else {
                                selectedTags.joinToString(", ")
                            }

                            val resolvedAddress = address.trim()
                                .ifBlank { landmarkHint.trim().ifBlank { "Khu vực sinh viên" } }

                            onSubmit(
                                StreetFoodPinPayload(
                                    name = trimmedName,
                                    spotType = spotType,
                                    landmarkHint = landmarkHint.trim(),
                                    address = resolvedAddress,
                                    timeSlots = selectedSlots.toList(),
                                    openingHours = "$startTrimmed - $endTrimmed",
                                    minPrice = parsedMin,
                                    maxPrice = parsedMax,
                                    cuisine = finalTags,
                                    latitude = latitude,
                                    longitude = longitude
                                )
                            )
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = dimens.spacingL, vertical = dimens.spacingM),
                verticalArrangement = Arrangement.spacedBy(dimens.spacingM)
            ) {
                // Card thông báo thưởng 15 giây +25 điểm ngay dưới thanh tiêu đề
                Surface(
                    shape = RoundedCornerShape(dimens.radiusL),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddLocationAlt,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier
                                    .padding(8.dp)
                                    .size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Gửi nhanh 15 giây • +25 điểm khi được duyệt",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Quán vỉa hè, xe đẩy bạn thêm sẽ hiển thị lên bản đồ sinh viên sau khi Admin kiểm duyệt.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                }

                // Địa chỉ quán (icon bên trái bấm để lấy vị trí GPS hiện tại làm địa chỉ quán, không hiện tọa độ)
                StudentTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = "Địa chỉ quán",
                    placeholder = "Bấm icon bên trái để lấy vị trí hiện tại",
                    singleLine = false,
                    maxLines = 2,
                    leadingIcon = {
                        IconButton(
                            onClick = onUseCurrentLocation,
                            enabled = !isLocatingAddress && !isSubmitting,
                            modifier = Modifier.size(36.dp)
                        ) {
                            if (isLocatingAddress) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.MyLocation,
                                    contentDescription = "Lấy vị trí hiện tại làm địa chỉ quán",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                )

                // Loại điểm bán: Quán vỉa hè vs Xe đẩy theo giờ
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Loại điểm bán",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)
                    ) {
                        SpotTypeChoiceCard(
                            title = "Quán vỉa hè",
                            subtitle = "Ghế nhựa, sạp nhỏ",
                            icon = Icons.Rounded.Storefront,
                            selected = spotType == "STREET_STALL",
                            onClick = { spotType = "STREET_STALL" },
                            modifier = Modifier.weight(1f)
                        )
                        SpotTypeChoiceCard(
                            title = "Xe đẩy theo giờ",
                            subtitle = "Bán theo khung giờ",
                            icon = Icons.Rounded.LocalShipping,
                            selected = spotType == "MOBILE_CART",
                            onClick = { spotType = "MOBILE_CART" },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Tên quán - đồng bộ StudentTextField
                StudentTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        if (nameError != null) nameError = null
                    },
                    label = "Tên quán / Cô chú bán *",
                    placeholder = "VD: Xôi mặn cô Hoa cổng phụ",
                    errorText = nameError,
                    singleLine = true
                )

                // Mốc dễ nhận biết - đồng bộ StudentTextField
                StudentTextField(
                    value = landmarkHint,
                    onValueChange = { landmarkHint = it },
                    label = "Mốc dễ nhận biết (không cần số nhà)",
                    placeholder = "VD: Trước cổng phụ UTC, cạnh cây ATM BIDV",
                    singleLine = false,
                    maxLines = 2
                )

                // Khung giờ bán: 2 EditText [Giờ bắt đầu] -> [Giờ nghỉ bán] + chip chọn nhanh
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Khung giờ bán",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StudentTextField(
                            value = startTime,
                            onValueChange = {
                                startTime = it
                                if (timeError != null) timeError = null
                            },
                            label = "Giờ bắt đầu",
                            placeholder = "06:00",
                            singleLine = true,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "đến",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        StudentTextField(
                            value = endTime,
                            onValueChange = {
                                endTime = it
                                if (timeError != null) timeError = null
                            },
                            label = "Giờ nghỉ bán",
                            placeholder = "22:00",
                            singleLine = true,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (timeError != null) {
                        Text(
                            text = timeError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        TIME_SLOT_OPTIONS.forEach { slot ->
                            val isSelected = selectedSlots.contains(slot.code)
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    if (isSelected && selectedSlots.size > 1) {
                                        selectedSlots.remove(slot.code)
                                    } else if (!isSelected) {
                                        selectedSlots.add(slot.code)
                                    }
                                    syncTimeRangeFromSlots()
                                },
                                label = { Text(slot.label, style = MaterialTheme.typography.labelMedium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                    }
                }

                // Mức giá sinh viên: 2 EditText Từ [X] Đồng -> Đến [X] Đồng + chip chọn nhanh
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Mức giá sinh viên",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StudentTextField(
                            value = minPriceText,
                            onValueChange = { input ->
                                minPriceText = input.filter { it.isDigit() }.take(7)
                                if (priceError != null) priceError = null
                            },
                            label = "Từ",
                            placeholder = "15000",
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            trailingIcon = {
                                Text(
                                    text = "Đồng",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(end = 10.dp)
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                        StudentTextField(
                            value = maxPriceText,
                            onValueChange = { input ->
                                maxPriceText = input.filter { it.isDigit() }.take(7)
                                if (priceError != null) priceError = null
                            },
                            label = "Đến",
                            placeholder = "30000",
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            trailingIcon = {
                                Text(
                                    text = "Đồng",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(end = 10.dp)
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (priceError != null) {
                        Text(
                            text = priceError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        BUDGET_OPTIONS.forEach { opt ->
                            val isSelected = minPriceText == opt.minPrice.toString() &&
                                maxPriceText == opt.maxPrice.toString()
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    minPriceText = opt.minPrice.toString()
                                    maxPriceText = opt.maxPrice.toString()
                                    priceError = null
                                },
                                label = { Text(opt.label, style = MaterialTheme.typography.labelMedium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            )
                        }
                    }
                }

                // Nhóm món ăn: chọn nhiều tag + tự thêm tag tùy chỉnh
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Nhóm món ăn (chọn nhiều tag)",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Đã chọn: ${selectedTags.size}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        availableTags.forEach { tag ->
                            val isSelected = selectedTags.contains(tag)
                            val isCustom = !DEFAULT_FOOD_TAGS.contains(tag)
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    if (isSelected) {
                                        selectedTags.remove(tag)
                                    } else {
                                        selectedTags.add(tag)
                                    }
                                },
                                label = { Text(tag, style = MaterialTheme.typography.labelMedium) },
                                trailingIcon = if (isCustom && isSelected) {
                                    {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Bỏ tag",
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                } else null,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                    }

                    // Thêm tag món ăn tùy chỉnh - đồng bộ StudentTextField
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StudentTextField(
                            value = customTagInput,
                            onValueChange = { customTagInput = it },
                            label = "Thêm tag món khác",
                            placeholder = "VD: Ốc luộc, Tào phớ, Bánh giò...",
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { addCustomTag() }),
                            modifier = Modifier.weight(1f)
                        )
                        StudentSmallButton(
                            text = "+ Thêm",
                            enabled = customTagInput.trim().isNotEmpty(),
                            onClick = { addCustomTag() }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

@Composable
private fun SpotTypeChoiceCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
