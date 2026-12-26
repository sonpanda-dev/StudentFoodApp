package com.example.studentfood.feature.owner.manage.voucher

import android.app.DatePickerDialog
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.asFlow
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentPrimaryButton
import com.example.studentfood.core.ui.theme.StudentTextField
import com.example.studentfood.core.ui.theme.StudentTheme
import com.example.studentfood.domain.model.place.Promotion
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class DealTemplate(
    val chipLabel: String,
    val title: String,
    val dealTag: String,
    val conditionText: String
)

private val QUICK_DEAL_TEMPLATES = listOf(
    DealTemplate(
        chipLabel = "Thẻ SV giảm 10%",
        title = "Xuất trình thẻ sinh viên giảm 10%",
        dealTag = "Giảm 10% SV",
        conditionText = "Xuất trình thẻ sinh viên khi thanh toán tại quán"
    ),
    DealTemplate(
        chipLabel = "Đi nhóm tặng món",
        title = "Đi nhóm 4 người tặng 1 đĩa đồ ăn hoặc 1 bình trà",
        dealTag = "Đi nhóm tặng món",
        conditionText = "Áp dụng cho nhóm từ 4 sinh viên trở lên"
    ),
    DealTemplate(
        chipLabel = "Happy Hour 19K",
        title = "Khung giờ 14h–17h đồng giá 19K",
        dealTag = "Đồng giá 19K",
        conditionText = "Áp dụng khung giờ 14h–17h các ngày trong tuần"
    ),
    DealTemplate(
        chipLabel = "Check-in tặng đồ uống",
        title = "Check-in / Review quán trên SFood tặng thêm trà đá hoặc trứng ốp la",
        dealTag = "Tặng kèm",
        conditionText = "Check-in hoặc viết đánh giá quán trên ứng dụng SFood"
    )
)

@Composable
fun OwnerCreateVoucherRoute(
    viewModel: OwnerCreateVoucherViewModel,
    placeId: String?,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }

    val isLoading by remember(viewModel) { viewModel.getIsLoading().asFlow() }
        .collectAsState(initial = false)
    val errorMsg by remember(viewModel) { viewModel.getErrorMessage().asFlow() }
        .collectAsState(initial = null)
    val successMsg by remember(viewModel) { viewModel.getSuccessMessage().asFlow() }
        .collectAsState(initial = null)
    val promotionsRaw by remember(viewModel) { viewModel.getPromotions().asFlow() }
        .collectAsState(initial = emptyList())

    var title by remember { mutableStateOf("") }
    var dealTag by remember { mutableStateOf("") }
    var conditionText by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var expiryTimestamp by remember { mutableLongStateOf(0L) }
    var expiryDisplay by remember { mutableStateOf("") }
    var titleError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(placeId) {
        if (!placeId.isNullOrBlank()) {
            viewModel.loadPromotions(placeId)
        }
    }

    LaunchedEffect(errorMsg) {
        if (!errorMsg.isNullOrBlank()) {
            Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
            viewModel.clearMessages()
        }
    }

    LaunchedEffect(successMsg) {
        if (!successMsg.isNullOrBlank()) {
            Toast.makeText(context, successMsg, Toast.LENGTH_SHORT).show()
            title = ""
            dealTag = ""
            conditionText = ""
            description = ""
            expiryTimestamp = 0L
            expiryDisplay = ""
            viewModel.clearMessages()
        }
    }

    val existingPromotions = remember(promotionsRaw) { promotionsRaw?.filterNotNull().orEmpty() }

    OwnerCreateVoucherScreen(
        title = title,
        dealTag = dealTag,
        conditionText = conditionText,
        description = description,
        expiryDisplay = expiryDisplay,
        titleError = titleError,
        isLoading = isLoading == true,
        existingPromotions = existingPromotions,
        onBackClick = onNavigateBack,
        onTitleChange = {
            title = it
            titleError = null
        },
        onDealTagChange = { dealTag = it },
        onConditionChange = { conditionText = it },
        onDescriptionChange = { description = it },
        onTemplateClick = { tpl ->
            title = tpl.title
            dealTag = tpl.dealTag
            conditionText = tpl.conditionText
            titleError = null
        },
        onPickExpiryDate = {
            val calendar = Calendar.getInstance().apply {
                if (expiryTimestamp > 0L) {
                    timeInMillis = expiryTimestamp
                } else {
                    add(Calendar.DAY_OF_YEAR, 30)
                }
            }
            val dialog = DatePickerDialog(
                context,
                { _, year, month, dayOfMonth ->
                    val picked = Calendar.getInstance().apply {
                        set(year, month, dayOfMonth, 23, 59, 59)
                    }
                    expiryTimestamp = picked.timeInMillis
                    expiryDisplay = dateFormat.format(picked.time)
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            dialog.datePicker.minDate = System.currentTimeMillis() + 86400000L
            dialog.show()
        },
        onClearExpiryDate = {
            expiryTimestamp = 0L
            expiryDisplay = ""
        },
        onSubmitClick = {
            val cleanTitle = title.trim()
            if (cleanTitle.isEmpty()) {
                titleError = "Vui lòng nhập tiêu đề ưu đãi"
                return@OwnerCreateVoucherScreen
            }
            viewModel.createDeal(
                placeId = placeId,
                title = cleanTitle,
                dealTag = dealTag,
                conditionText = conditionText,
                description = description,
                expiryDate = expiryTimestamp
            )
        },
        onToggleStatus = { promoId, nextActive ->
            viewModel.toggleDealStatus(placeId, promoId, nextActive)
        },
        onDeleteDeal = { promoId ->
            viewModel.deleteDeal(placeId, promoId)
        }
    )
}

@Composable
fun OwnerCreateVoucherScreen(
    title: String,
    dealTag: String,
    conditionText: String,
    description: String,
    expiryDisplay: String,
    titleError: String?,
    isLoading: Boolean,
    existingPromotions: List<Promotion>,
    onBackClick: () -> Unit,
    onTitleChange: (String) -> Unit,
    onDealTagChange: (String) -> Unit,
    onConditionChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onTemplateClick: (DealTemplate) -> Unit,
    onPickExpiryDate: () -> Unit,
    onClearExpiryDate: () -> Unit,
    onSubmitClick: () -> Unit,
    onToggleStatus: (String, Boolean) -> Unit,
    onDeleteDeal: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    val studentColors = StudentTheme.colors
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }

    StudentAmbientBackground(modifier = modifier) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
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
                        Column {
                            Text(
                                text = "Bảng tin ưu đãi tại quán",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Thông báo ưu đãi thực tế cho sinh viên khi đến quán",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = dimens.spacingL, vertical = dimens.spacingM),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Mẫu ưu đãi nhanh (chạm để điền sẵn)",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items(QUICK_DEAL_TEMPLATES, key = { it.chipLabel }) { tpl ->
                        FilterChip(
                            selected = title == tpl.title,
                            onClick = { onTemplateClick(tpl) },
                            label = {
                                Text(
                                    text = tpl.chipLabel,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        )
                    }
                }

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Đăng thông báo ưu đãi mới",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        StudentTextField(
                            value = title,
                            onValueChange = onTitleChange,
                            label = "Tiêu đề ưu đãi * (VD: Thẻ SV giảm 10%)",
                            errorText = titleError
                        )

                        StudentTextField(
                            value = dealTag,
                            onValueChange = onDealTagChange,
                            label = "Nhãn nổi bật (VD: Giảm 10% SV, Tặng trà đá)"
                        )

                        StudentTextField(
                            value = conditionText,
                            onValueChange = onConditionChange,
                            label = "Điều kiện / Khung giờ (VD: 14h–17h, nhóm 4 người)"
                        )

                        StudentTextField(
                            value = description,
                            onValueChange = onDescriptionChange,
                            label = "Ghi chú thêm (tùy chọn)",
                            singleLine = false,
                            maxLines = 3
                        )

                        // Ngày kết thúc (tùy chọn)
                        Box(modifier = Modifier.fillMaxWidth()) {
                            StudentTextField(
                                value = expiryDisplay,
                                onValueChange = {},
                                label = "Ngày kết thúc (bỏ trống = Áp dụng dài hạn)",
                                readOnly = true,
                                trailingIcon = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (expiryDisplay.isNotBlank()) {
                                            IconButton(
                                                onClick = onClearExpiryDate,
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Close,
                                                    contentDescription = "Xóa ngày",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                        Icon(
                                            imageVector = Icons.Rounded.CalendarMonth,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .padding(end = if (expiryDisplay.isNotBlank()) 44.dp else 0.dp)
                                    .clickable(onClick = onPickExpiryDate)
                            )
                        }

                        StudentPrimaryButton(
                            text = "Đăng lên bảng tin ưu đãi",
                            onClick = onSubmitClick,
                            isLoading = isLoading
                        )
                    }
                }

                if (existingPromotions.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Ưu đãi đang có trên quán (${existingPromotions.size})",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    existingPromotions.forEach { promo ->
                        val pid = promo.promoId ?: return@forEach
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.primary
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.LocalOffer,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = promo.resolvedBadge(),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp
                                                ),
                                                color = MaterialTheme.colorScheme.onPrimary
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.weight(1f))
                                    Switch(
                                        checked = promo.isActive,
                                        onCheckedChange = { checked -> onToggleStatus(pid, checked) }
                                    )
                                    IconButton(
                                        onClick = { onDeleteDeal(pid) },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Xóa ưu đãi",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = promo.title.orEmpty(),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                val cond = promo.conditionText?.takeIf { it.isNotBlank() }
                                    ?: promo.description?.takeIf { it.isNotBlank() }
                                if (!cond.isNullOrBlank()) {
                                    Text(
                                        text = cond,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                val endStr = if (promo.endDate > 0L) {
                                    "HSD: ${dateFormat.format(Date(promo.endDate))}"
                                } else {
                                    "Áp dụng dài hạn"
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = endStr,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = studentColors.brandText
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.ThumbUp,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = "${promo.confirmCount} còn áp dụng",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (promo.reportExpiredCount > 0) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Rounded.ThumbDown,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text(
                                                text = "${promo.reportExpiredCount} báo hết",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun OwnerCreateVoucherScreenPreview() {
    StudentTheme(darkTheme = false) {
        OwnerCreateVoucherScreen(
            title = "Xuất trình thẻ sinh viên giảm 10%",
            dealTag = "Giảm 10% SV",
            conditionText = "Áp dụng tất cả các ngày trong tuần",
            description = "",
            expiryDisplay = "",
            titleError = null,
            isLoading = false,
            existingPromotions = emptyList(),
            onBackClick = {},
            onTitleChange = {},
            onDealTagChange = {},
            onConditionChange = {},
            onDescriptionChange = {},
            onTemplateClick = {},
            onPickExpiryDate = {},
            onClearExpiryDate = {},
            onSubmitClick = {},
            onToggleStatus = { _, _ -> },
            onDeleteDeal = {}
        )
    }
}
