package com.example.studentfood.feature.admin.approval.suggestion

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.AttachMoney
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.studentfood.domain.model.place.PlaceSuggestion
import com.example.studentfood.feature.admin.common.AdminCard
import com.example.studentfood.feature.admin.common.AdminConfirmDialog
import com.example.studentfood.feature.admin.common.AdminEmptyState
import com.example.studentfood.feature.admin.common.AdminErrorBanner
import com.example.studentfood.feature.admin.common.AdminFilterChipsRow
import com.example.studentfood.feature.admin.common.AdminFilterOption
import com.example.studentfood.feature.admin.common.AdminFormatters
import com.example.studentfood.feature.admin.common.AdminInfoRow
import com.example.studentfood.feature.admin.common.AdminReasonDialog
import com.example.studentfood.feature.admin.common.AdminSkeletonCard
import com.example.studentfood.feature.admin.common.AdminStatusPill

private val SUGGESTION_STATUS_OPTIONS = listOf(
    AdminFilterOption("PENDING", "Chờ duyệt"),
    AdminFilterOption("REQUEST_MORE_INFO", "Cần thêm TT"),
    AdminFilterOption("APPROVED", "Đã duyệt"),
    AdminFilterOption("REJECTED", "Từ chối"),
    AdminFilterOption("ALL", "Tất cả")
)

private val SUGGESTION_REJECT_REASONS = listOf(
    "Địa điểm đã tồn tại trên hệ thống",
    "Thiếu địa chỉ hoặc thông tin chưa chính xác",
    "Không thuộc lĩnh vực ăn uống",
    "Hình ảnh không rõ ràng"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminSuggestionsTabContent(
    viewModel: AdminSuggestionsViewModel,
    refreshSignal: Int,
    onDataChanged: () -> Unit,
    onOpenImageFull: (String) -> Unit,
    onOpenPlaceDetail: (String) -> Unit
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    var approvingItem by remember { mutableStateOf<PlaceSuggestion?>(null) }
    var rejectingItem by remember { mutableStateOf<PlaceSuggestion?>(null) }
    var requestingMoreItem by remember { mutableStateOf<PlaceSuggestion?>(null) }

    LaunchedEffect(refreshSignal) {
        if (refreshSignal > 0) {
            viewModel.loadSuggestions(isRefresh = true)
        }
    }

    LaunchedEffect(uiState.toastMessage) {
        val msg = uiState.toastMessage
        if (!msg.isNullOrBlank()) {
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.consumeToast()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        AdminFilterChipsRow(
            options = SUGGESTION_STATUS_OPTIONS,
            selected = uiState.selectedStatus,
            onSelect = viewModel::selectStatus
        )

        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = {
                viewModel.loadSuggestions(isRefresh = true)
                onDataChanged()
            },
            modifier = Modifier.fillMaxSize()
        ) {
            when {
                uiState.isLoading -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(4) { AdminSkeletonCard() }
                    }
                }
                uiState.items.isEmpty() -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        if (!uiState.errorMessage.isNullOrBlank()) {
                            item {
                                AdminErrorBanner(
                                    message = uiState.errorMessage!!,
                                    onRetry = { viewModel.loadSuggestions(isRefresh = true) }
                                )
                            }
                        }
                        item {
                            AdminEmptyState(
                                title = "Không có đề xuất địa điểm",
                                subtitle = "Chưa có đề xuất quán ăn mới nào ở trạng thái này.",
                                icon = Icons.Rounded.Storefront,
                                actionLabel = "Tải lại",
                                onAction = { viewModel.loadSuggestions(isRefresh = true) }
                            )
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (!uiState.errorMessage.isNullOrBlank()) {
                            item(key = "err") {
                                AdminErrorBanner(
                                    message = uiState.errorMessage!!,
                                    onRetry = { viewModel.loadSuggestions(isRefresh = true) }
                                )
                            }
                        }
                        items(
                            items = uiState.items,
                            key = { viewModel.suggestionKey(it) }
                        ) { suggestion ->
                            val isBusy = uiState.processingKey == viewModel.suggestionKey(suggestion)
                            AdminSuggestionCard(
                                suggestion = suggestion,
                                isBusy = isBusy,
                                onOpenImage = onOpenImageFull,
                                onOpenPlace = {
                                    suggestion.approvedPlaceId?.takeIf { it.isNotBlank() }?.let(onOpenPlaceDetail)
                                },
                                onApprove = { approvingItem = suggestion },
                                onRequestMore = { requestingMoreItem = suggestion },
                                onReject = { rejectingItem = suggestion }
                            )
                        }
                    }
                }
            }
        }
    }

    approvingItem?.let { item ->
        AdminConfirmDialog(
            title = "Phê duyệt đề xuất quán",
            message = "Quán \"${item.getPlaceName().orEmpty()}\" sẽ được kích hoạt hiển thị công khai và cộng điểm thưởng cho người đề xuất.",
            confirmText = "Phê duyệt",
            onConfirm = {
                approvingItem = null
                viewModel.approveSuggestion(item, onSuccess = onDataChanged)
            },
            onDismiss = { approvingItem = null }
        )
    }

    rejectingItem?.let { item ->
        AdminReasonDialog(
            title = "Từ chối đề xuất quán",
            message = "Nhập lý do từ chối quán \"${item.getPlaceName().orEmpty()}\":",
            placeholder = "Nhập lý do từ chối...",
            confirmText = "Từ chối",
            quickReasons = SUGGESTION_REJECT_REASONS,
            onConfirm = { reason ->
                rejectingItem = null
                viewModel.rejectSuggestion(item, reason, onSuccess = onDataChanged)
            },
            onDismiss = { rejectingItem = null }
        )
    }

    requestingMoreItem?.let { item ->
        AdminReasonDialog(
            title = "Yêu cầu bổ sung thông tin",
            message = "Gửi yêu cầu để người đề xuất cập nhật thêm thông tin cho quán \"${item.getPlaceName().orEmpty()}\":",
            placeholder = "Ví dụ: Vui lòng bổ sung ảnh mặt tiền hoặc giờ mở cửa...",
            confirmText = "Gửi yêu cầu",
            isDestructive = false,
            onConfirm = { note ->
                requestingMoreItem = null
                viewModel.requestMoreInfo(item, note, onSuccess = onDataChanged)
            },
            onDismiss = { requestingMoreItem = null }
        )
    }
}

@Composable
private fun AdminSuggestionCard(
    suggestion: PlaceSuggestion,
    isBusy: Boolean,
    onOpenImage: (String) -> Unit,
    onOpenPlace: () -> Unit,
    onApprove: () -> Unit,
    onRequestMore: () -> Unit,
    onReject: () -> Unit
) {
    val statusName = suggestion.status?.name ?: "PENDING"
    val canModerate = statusName == "PENDING" || statusName == "REQUEST_MORE_INFO"
    val images = suggestion.images?.filterNotNull()?.filter { it.isNotBlank() }.orEmpty()

    AdminCard(
        onClick = if (statusName == "APPROVED") onOpenPlace else null
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = suggestion.getPlaceName().orEmpty().ifBlank { "Đề xuất địa điểm mới" },
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                AdminStatusPill(status = statusName)
            }

            if (!suggestion.placeType.isNullOrBlank()) {
                AdminInfoRow(
                    icon = Icons.Rounded.Category,
                    label = "Loại địa điểm",
                    value = suggestion.placeType.orEmpty()
                )
            }
            if (!suggestion.address.isNullOrBlank()) {
                AdminInfoRow(
                    icon = Icons.Rounded.LocationOn,
                    label = "Địa chỉ",
                    value = suggestion.address.orEmpty()
                )
            }
            if (!suggestion.phone.isNullOrBlank()) {
                AdminInfoRow(
                    icon = Icons.Rounded.Phone,
                    label = "Số điện thoại",
                    value = suggestion.phone.orEmpty()
                )
            }
            if (!suggestion.openingHours.isNullOrBlank()) {
                AdminInfoRow(
                    icon = Icons.Rounded.AccessTime,
                    label = "Giờ mở cửa",
                    value = suggestion.openingHours.orEmpty()
                )
            }
            if (!suggestion.cuisine.isNullOrBlank()) {
                AdminInfoRow(
                    icon = Icons.Rounded.Restaurant,
                    label = "Ẩm thực",
                    value = suggestion.cuisine.orEmpty()
                )
            }
            if (!suggestion.priceRange.isNullOrBlank() && suggestion.priceRange != "0 - 0" && suggestion.priceRange != "null - null") {
                AdminInfoRow(
                    icon = Icons.Rounded.AttachMoney,
                    label = "Mức giá",
                    value = suggestion.priceRange.orEmpty()
                )
            }
            if (!suggestion.description.isNullOrBlank()) {
                AdminInfoRow(
                    icon = Icons.Rounded.Description,
                    label = "Mô tả",
                    value = suggestion.description.orEmpty()
                )
            }

            if (images.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    images.forEach { url ->
                        AsyncImage(
                            model = url,
                            contentDescription = "Ảnh đề xuất",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(76.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onOpenImage(url) }
                        )
                    }
                }
            }

            if (!suggestion.reviewNote.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Ghi chú kiểm duyệt: ${suggestion.reviewNote}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            Text(
                text = "Gửi lúc: ${AdminFormatters.formatDateTime(suggestion.createdAt)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (canModerate) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onApprove,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Duyệt", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onRequestMore,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.HelpOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Hỏi thêm", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onReject,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Từ chối", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                }
            }
        }
    }
}
