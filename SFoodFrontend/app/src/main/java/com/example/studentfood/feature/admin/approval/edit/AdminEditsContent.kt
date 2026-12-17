package com.example.studentfood.feature.admin.approval.edit

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Person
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.studentfood.feature.admin.common.AdminCard
import com.example.studentfood.feature.admin.common.AdminConfirmDialog
import com.example.studentfood.feature.admin.common.AdminEmptyState
import com.example.studentfood.feature.admin.common.AdminErrorBanner
import com.example.studentfood.feature.admin.common.AdminFilterChipsRow
import com.example.studentfood.feature.admin.common.AdminFilterOption
import com.example.studentfood.feature.admin.common.AdminFormatters
import com.example.studentfood.feature.admin.common.AdminReasonDialog
import com.example.studentfood.feature.admin.common.AdminSkeletonCard
import com.example.studentfood.feature.admin.common.AdminStatusPill

private val EDIT_STATUS_OPTIONS = listOf(
    AdminFilterOption("PENDING", "Chờ duyệt"),
    AdminFilterOption("REQUEST_MORE_INFO", "Cần thêm TT"),
    AdminFilterOption("APPROVED", "Đã duyệt"),
    AdminFilterOption("REJECTED", "Từ chối"),
    AdminFilterOption("ALL", "Tất cả")
)

private val EDIT_REJECT_REASONS = listOf(
    "Thông tin hiện tại đã chính xác",
    "Không thể xác minh thông tin đề xuất",
    "Nội dung chỉnh sửa không hợp lệ"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminEditsTabContent(
    viewModel: AdminEditsViewModel,
    refreshSignal: Int,
    onDataChanged: () -> Unit,
    onOpenPlaceDetail: (String) -> Unit,
    onOpenUserProfile: (String) -> Unit
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    var approvingItem by remember { mutableStateOf<AdminEditItem?>(null) }
    var rejectingItem by remember { mutableStateOf<AdminEditItem?>(null) }
    var requestingMoreItem by remember { mutableStateOf<AdminEditItem?>(null) }

    LaunchedEffect(refreshSignal) {
        if (refreshSignal > 0) {
            viewModel.loadEdits(isRefresh = true)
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
            options = EDIT_STATUS_OPTIONS,
            selected = uiState.selectedStatus,
            onSelect = viewModel::selectStatus
        )

        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = {
                viewModel.loadEdits(isRefresh = true)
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
                                    onRetry = { viewModel.loadEdits(isRefresh = true) }
                                )
                            }
                        }
                        item {
                            AdminEmptyState(
                                title = "Không có yêu cầu chỉnh sửa",
                                subtitle = "Chưa có đề xuất chỉnh sửa thông tin địa điểm nào ở trạng thái này.",
                                icon = Icons.Rounded.EditNote,
                                actionLabel = "Tải lại",
                                onAction = { viewModel.loadEdits(isRefresh = true) }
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
                        items(
                            items = uiState.items,
                            key = { it.editSuggestionId }
                        ) { edit ->
                            AdminEditCard(
                                edit = edit,
                                isBusy = uiState.processingId == edit.editSuggestionId,
                                onOpenPlace = {
                                    if (edit.placeId.isNotBlank()) onOpenPlaceDetail(edit.placeId)
                                },
                                onOpenSuggester = {
                                    edit.suggestedBy?.takeIf { it.isNotBlank() }?.let(onOpenUserProfile)
                                },
                                onApprove = { approvingItem = edit },
                                onRequestMore = { requestingMoreItem = edit },
                                onReject = { rejectingItem = edit }
                            )
                        }
                    }
                }
            }
        }
    }

    approvingItem?.let { item ->
        AdminConfirmDialog(
            title = "Phê duyệt chỉnh sửa",
            message = "Các thay đổi đề xuất sẽ được áp dụng trực tiếp lên thông tin quán \"${item.placeName ?: item.placeId}\" và cộng điểm cho người đóng góp.",
            confirmText = "Duyệt & Áp dụng",
            onConfirm = {
                approvingItem = null
                viewModel.approveEdit(item, onSuccess = onDataChanged)
            },
            onDismiss = { approvingItem = null }
        )
    }

    rejectingItem?.let { item ->
        AdminReasonDialog(
            title = "Từ chối yêu cầu chỉnh sửa",
            message = "Nhập lý do từ chối chỉnh sửa cho \"${item.placeName ?: item.placeId}\":",
            placeholder = "Nhập lý do từ chối...",
            confirmText = "Từ chối",
            quickReasons = EDIT_REJECT_REASONS,
            onConfirm = { reason ->
                rejectingItem = null
                viewModel.rejectEdit(item, reason, onSuccess = onDataChanged)
            },
            onDismiss = { rejectingItem = null }
        )
    }

    requestingMoreItem?.let { item ->
        AdminReasonDialog(
            title = "Yêu cầu thêm thông tin",
            message = "Nhập thông tin cần người dùng bổ sung hoặc làm rõ:",
            placeholder = "Ví dụ: Vui lòng cung cấp nguồn xác nhận giờ mở cửa mới...",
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
private fun AdminEditCard(
    edit: AdminEditItem,
    isBusy: Boolean,
    onOpenPlace: () -> Unit,
    onOpenSuggester: () -> Unit,
    onApprove: () -> Unit,
    onRequestMore: () -> Unit,
    onReject: () -> Unit
) {
    val canModerate = edit.status.equals("PENDING", ignoreCase = true) ||
        edit.status.equals("REQUEST_MORE_INFO", ignoreCase = true)

    val proposedChanges = remember(edit) {
        buildList {
            edit.newPlaceName?.let { add("Tên quán mới" to it) }
            edit.newAddress?.let { add("Địa chỉ mới" to it) }
            if (edit.newLatitude != null && edit.newLongitude != null) {
                add("Tọa độ mới" to String.format("%.5f, %.5f", edit.newLatitude, edit.newLongitude))
            }
            edit.newPhone?.let { add("Số điện thoại" to it) }
            edit.newWebsite?.let { add("Website" to it) }
            edit.newOpeningHours?.let { add("Giờ mở cửa" to it) }
            edit.newPriceRange?.let { add("Khoảng giá" to it) }
            edit.newCuisine?.let { add("Ẩm thực" to it) }
            edit.newPlaceType?.let { add("Loại địa điểm" to it) }
            edit.newDescription?.let { add("Mô tả mới" to it) }
        }
    }

    AdminCard {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onOpenPlace),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = edit.placeName?.takeIf { it.isNotBlank() } ?: "Quán #${edit.placeId}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.OpenInNew,
                        contentDescription = "Xem quán",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                AdminStatusPill(status = edit.status)
            }

            if (!edit.suggesterName.isNullOrBlank() || !edit.suggestedBy.isNullOrBlank()) {
                Row(
                    modifier = Modifier.clickable(onClick = onOpenSuggester),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Người đề xuất: ${edit.suggesterName ?: edit.suggestedBy}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (proposedChanges.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Nội dung đề xuất thay đổi (${proposedChanges.size} mục)",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        proposedChanges.forEach { (field, newVal) ->
                            Column {
                                Text(
                                    text = field,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = newVal,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            if (!edit.editReason.isNullOrBlank()) {
                Text(
                    text = "Lý do chỉnh sửa: ${edit.editReason}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (!edit.reviewNote.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Ghi chú admin: ${edit.reviewNote}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            Text(
                text = "Gửi lúc: ${AdminFormatters.formatDateTime(edit.createdAt)}",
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
