package com.example.studentfood.feature.admin.approval.report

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.studentfood.feature.admin.common.AdminCard
import com.example.studentfood.feature.admin.common.AdminEmptyState
import com.example.studentfood.feature.admin.common.AdminErrorBanner
import com.example.studentfood.feature.admin.common.AdminFilterChipsRow
import com.example.studentfood.feature.admin.common.AdminFilterOption
import com.example.studentfood.feature.admin.common.AdminFormatters
import com.example.studentfood.feature.admin.common.AdminReasonDialog
import com.example.studentfood.feature.admin.common.AdminSkeletonCard
import com.example.studentfood.feature.admin.common.AdminStatusPill
import com.example.studentfood.core.ui.theme.StudentTheme
import java.util.Locale

private val REPORT_STATUS_OPTIONS = listOf(
    AdminFilterOption("PENDING", "Chờ xử lý"),
    AdminFilterOption("REVIEWING", "Đang xem"),
    AdminFilterOption("RESOLVED", "Đã xử lý"),
    AdminFilterOption("REJECTED", "Từ chối"),
    AdminFilterOption("ALL", "Tất cả")
)

private val REPORT_TARGET_OPTIONS = listOf(
    AdminFilterOption("ALL", "Mọi đối tượng"),
    AdminFilterOption("PLACE", "Quán ăn"),
    AdminFilterOption("USER", "Người dùng"),
    AdminFilterOption("POST", "Bài viết"),
    AdminFilterOption("REVIEW", "Đánh giá"),
    AdminFilterOption("COMMENT", "Bình luận")
)

private val REPORT_REJECT_REASONS = listOf(
    "Không đủ bằng chứng xác thực vi phạm",
    "Nội dung không vi phạm quy định cộng đồng",
    "Báo cáo trùng lặp với báo cáo đã xử lý"
)

private data class ResolutionOption(
    val code: String,
    val label: String,
    val hint: String
)

private val RESOLUTION_OPTIONS = listOf(
    ResolutionOption("PLACE_HIDDEN", "Ẩn quán ăn khỏi hệ thống", "Tạm ẩn địa điểm vi phạm hoặc đã đóng cửa"),
    ResolutionOption("INFO_UPDATED", "Đã cập nhật / khắc phục", "Ghi nhận đã chỉnh sửa thông tin sai lệch"),
    ResolutionOption("USER_WARNED", "Cảnh cáo đối tượng", "Ghi nhận cảnh cáo vi phạm"),
    ResolutionOption("INFO_IGNORED", "Ghi nhận xử lý", "Đóng báo cáo với ghi chú kiểm duyệt")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminReportsTabContent(
    viewModel: AdminReportsViewModel,
    refreshSignal: Int,
    onDataChanged: () -> Unit,
    onOpenPlaceDetail: (String) -> Unit,
    onOpenUserProfile: (String) -> Unit,
    onOpenImageFull: (String) -> Unit
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    var resolvingItem by remember { mutableStateOf<AdminReportItem?>(null) }
    var rejectingItem by remember { mutableStateOf<AdminReportItem?>(null) }

    LaunchedEffect(refreshSignal) {
        if (refreshSignal > 0) {
            viewModel.loadReports(isRefresh = true)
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
            options = REPORT_STATUS_OPTIONS,
            selected = uiState.selectedStatus,
            onSelect = viewModel::selectStatus
        )
        AdminFilterChipsRow(
            options = REPORT_TARGET_OPTIONS,
            selected = uiState.selectedTargetType,
            onSelect = viewModel::selectTargetType
        )

        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = {
                viewModel.loadReports(isRefresh = true)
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
                                    onRetry = { viewModel.loadReports(isRefresh = true) }
                                )
                            }
                        }
                        item {
                            AdminEmptyState(
                                title = "Không có báo cáo vi phạm",
                                subtitle = "Không tìm thấy báo cáo nào khớp bộ lọc hiện tại.",
                                icon = Icons.Rounded.Flag,
                                actionLabel = "Tải lại",
                                onAction = { viewModel.loadReports(isRefresh = true) }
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
                            key = { it.reportId }
                        ) { report ->
                            AdminReportCard(
                                report = report,
                                isBusy = uiState.processingId == report.reportId,
                                onOpenTarget = {
                                    when (report.targetType.uppercase(Locale.ROOT)) {
                                        "PLACE" -> if (report.targetId.isNotBlank()) onOpenPlaceDetail(report.targetId)
                                        "USER" -> if (report.targetId.isNotBlank()) onOpenUserProfile(report.targetId)
                                    }
                                },
                                onOpenReporter = {
                                    report.reportedByUserId?.takeIf { it.isNotBlank() }?.let(onOpenUserProfile)
                                },
                                onOpenImage = onOpenImageFull,
                                onResolve = { resolvingItem = report },
                                onReject = { rejectingItem = report }
                            )
                        }
                    }
                }
            }
        }
    }

    resolvingItem?.let { report ->
        ResolveReportDialog(
            report = report,
            onConfirm = { actionCode, note ->
                resolvingItem = null
                viewModel.resolveReport(report, note, actionCode, onSuccess = onDataChanged)
            },
            onDismiss = { resolvingItem = null }
        )
    }

    rejectingItem?.let { report ->
        AdminReasonDialog(
            title = "Từ chối báo cáo #${report.reportId}",
            message = "Nhập lý do bác bỏ báo cáo vi phạm này:",
            placeholder = "Nhập lý do từ chối...",
            confirmText = "Từ chối",
            quickReasons = REPORT_REJECT_REASONS,
            onConfirm = { reason ->
                rejectingItem = null
                viewModel.rejectReport(report, reason, onSuccess = onDataChanged)
            },
            onDismiss = { rejectingItem = null }
        )
    }
}

@Composable
private fun AdminReportCard(
    report: AdminReportItem,
    isBusy: Boolean,
    onOpenTarget: () -> Unit,
    onOpenReporter: () -> Unit,
    onOpenImage: (String) -> Unit,
    onResolve: () -> Unit,
    onReject: () -> Unit
) {
    val canModerate = report.status.equals("PENDING", ignoreCase = true) ||
        report.status.equals("REVIEWING", ignoreCase = true)
    val isClickableTarget = report.targetType.equals("PLACE", ignoreCase = true) ||
        report.targetType.equals("USER", ignoreCase = true)

    AdminCard {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = StudentTheme.colors.statusClosedContainer
                    ) {
                        Text(
                            text = formatTargetTypeLabel(report.targetType),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = StudentTheme.colors.statusClosed,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = formatReportTypeLabel(report.reportType, report.reportTypeCustom),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                AdminStatusPill(status = report.status)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (isClickableTarget) Modifier.clickable(onClick = onOpenTarget) else Modifier),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = report.targetName?.takeIf { it.isNotBlank() }
                        ?: "${formatTargetTypeLabel(report.targetType)} #${report.targetId}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (isClickableTarget) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (isClickableTarget) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.OpenInNew,
                        contentDescription = "Xem đối tượng",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            if (!report.description.isNullOrBlank()) {
                Text(
                    text = report.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            if (report.evidenceImages.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    report.evidenceImages.forEach { url ->
                        AsyncImage(
                            model = url,
                            contentDescription = "Ảnh bằng chứng",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(76.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onOpenImage(url) }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.clickable(onClick = onOpenReporter),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = report.reporterName?.takeIf { it.isNotBlank() } ?: "Người dùng",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = AdminFormatters.formatDateTime(report.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (!report.adminNote.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Kết quả xử lý: ${report.adminNote}" +
                            (report.resolutionAction?.let { " (${formatResolutionAction(it)})" }.orEmpty()),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            if (canModerate) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onResolve,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Xử lý vi phạm", style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = onReject,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Bác bỏ", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun ResolveReportDialog(
    report: AdminReportItem,
    onConfirm: (actionCode: String, adminNote: String) -> Unit,
    onDismiss: () -> Unit
) {
    val options = remember(report.targetType) {
        if (report.targetType.equals("PLACE", ignoreCase = true)) {
            RESOLUTION_OPTIONS
        } else {
            RESOLUTION_OPTIONS.filter { it.code != "PLACE_HIDDEN" }
        }
    }
    var selectedAction by remember { mutableStateOf(options.first().code) }
    var note by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Xử lý báo cáo #${report.reportId}",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Chọn biện pháp xử lý:",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                )
                options.forEach { opt ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { selectedAction = opt.code }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedAction == opt.code,
                            onClick = { selectedAction = opt.code }
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Column {
                            Text(
                                text = opt.label,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold)
                            )
                            Text(
                                text = opt.hint,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = note,
                    onValueChange = {
                        note = it
                        if (it.isNotBlank()) showError = false
                    },
                    placeholder = { Text("Nhập ghi chú xử lý...", style = MaterialTheme.typography.bodySmall) },
                    isError = showError,
                    supportingText = if (showError) {
                        { Text("Vui lòng nhập ghi chú xử lý") }
                    } else null,
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = note.trim()
                    if (trimmed.isEmpty()) {
                        showError = true
                    } else {
                        onConfirm(selectedAction, trimmed)
                    }
                },
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Xác nhận xử lý")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}

private fun formatTargetTypeLabel(type: String): String = when (type.uppercase(Locale.ROOT)) {
    "PLACE" -> "Quán ăn"
    "USER" -> "Người dùng"
    "POST" -> "Bài viết"
    "REVIEW" -> "Đánh giá"
    "COMMENT" -> "Bình luận"
    else -> type
}

private fun formatReportTypeLabel(type: String, custom: String?): String = when (type.uppercase(Locale.ROOT)) {
    "CLOSED" -> "Đã đóng cửa"
    "WRONG_LOCATION" -> "Sai vị trí"
    "WRONG_NAME" -> "Sai tên"
    "INCORRECT_INFO" -> "Thông tin sai"
    "DUPLICATE" -> "Trùng lặp"
    "SPAM" -> "Spam / Quảng cáo"
    "INAPPROPRIATE", "HARASSMENT" -> "Nội dung không phù hợp"
    "OTHER" -> custom?.takeIf { it.isNotBlank() } ?: "Khác"
    else -> custom?.takeIf { it.isNotBlank() } ?: type
}

private fun formatResolutionAction(code: String): String = when (code.uppercase(Locale.ROOT)) {
    "PLACE_HIDDEN" -> "Đã ẩn quán"
    "PLACE_DELETED" -> "Đã xóa quán"
    "INFO_UPDATED" -> "Đã cập nhật"
    "USER_WARNED" -> "Đã cảnh cáo"
    else -> "Đã ghi nhận"
}
