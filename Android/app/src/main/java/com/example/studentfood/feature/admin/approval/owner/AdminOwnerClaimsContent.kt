package com.example.studentfood.feature.admin.approval.owner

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.ZoomIn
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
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
import com.example.studentfood.core.ui.theme.StudentTheme

private val CLAIM_STATUS_OPTIONS = listOf(
    AdminFilterOption("PENDING", "Chờ duyệt"),
    AdminFilterOption("DELETE_PENDING", "Yêu cầu xóa"),
    AdminFilterOption("APPROVED", "Đã duyệt"),
    AdminFilterOption("REJECTED", "Từ chối"),
    AdminFilterOption("ALL", "Tất cả")
)

private val CLAIM_REJECT_REASONS = listOf(
    "Ảnh giấy phép kinh doanh mờ hoặc không rõ ràng",
    "Thông tin không khớp với địa điểm đăng ký",
    "Thiếu số điện thoại hoặc giấy tờ xác minh",
    "Quán đã có chủ sở hữu xác thực"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminOwnerClaimsTabContent(
    viewModel: AdminOwnerClaimsViewModel,
    refreshSignal: Int,
    onDataChanged: () -> Unit,
    onOpenPlaceDetail: (String) -> Unit,
    onOpenUserProfile: (String) -> Unit,
    onOpenImageFull: (String) -> Unit
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    var approvingItem by remember { mutableStateOf<AdminClaimItem?>(null) }
    var rejectingItem by remember { mutableStateOf<AdminClaimItem?>(null) }

    LaunchedEffect(refreshSignal) {
        if (refreshSignal > 0) {
            viewModel.loadClaims(isRefresh = true)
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
            options = CLAIM_STATUS_OPTIONS,
            selected = uiState.selectedStatus,
            onSelect = viewModel::selectStatus
        )

        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = {
                viewModel.loadClaims(isRefresh = true)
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
                                    onRetry = { viewModel.loadClaims(isRefresh = true) }
                                )
                            }
                        }
                        item {
                            AdminEmptyState(
                                title = "Không có hồ sơ làm chủ quán",
                                subtitle = "Hiện chưa có yêu cầu xác thực quyền sở hữu nào ở trạng thái này.",
                                icon = Icons.Rounded.VerifiedUser,
                                actionLabel = "Tải lại",
                                onAction = { viewModel.loadClaims(isRefresh = true) }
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
                            key = { it.claimId }
                        ) { claim ->
                            AdminOwnerClaimCard(
                                claim = claim,
                                isBusy = uiState.processingId == claim.claimId,
                                onOpenPlace = {
                                    if (claim.placeId.isNotBlank()) onOpenPlaceDetail(claim.placeId)
                                },
                                onOpenOwner = {
                                    if (claim.ownerId.isNotBlank()) onOpenUserProfile(claim.ownerId)
                                },
                                onOpenProof = { url -> onOpenImageFull(url) },
                                onApprove = { approvingItem = claim },
                                onReject = { rejectingItem = claim }
                            )
                        }
                    }
                }
            }
        }
    }

    approvingItem?.let { claim ->
        AdminConfirmDialog(
            title = if (claim.isDeleteRequest) "Duyệt yêu cầu xóa quán" else "Phê duyệt làm chủ quán",
            message = if (claim.isDeleteRequest) {
                "Quán \"${claim.placeName ?: claim.placeId}\" sẽ bị ẩn khỏi hệ thống và gỡ liên kết khỏi tài khoản Chủ quán."
            } else {
                "Tài khoản \"${claim.ownerName ?: claim.ownerId}\" sẽ được nâng cấp lên vai trò Chủ quán (Owner) và gắn quyền quản lý quán \"${claim.placeName ?: claim.placeId}\"."
            },
            confirmText = if (claim.isDeleteRequest) "Xác nhận ẩn quán" else "Phê duyệt",
            isDestructive = claim.isDeleteRequest,
            onConfirm = {
                approvingItem = null
                viewModel.approveClaim(claim, onSuccess = onDataChanged)
            },
            onDismiss = { approvingItem = null }
        )
    }

    rejectingItem?.let { claim ->
        AdminReasonDialog(
            title = "Từ chối hồ sơ #${claim.claimId}",
            message = "Nhập lý do từ chối để thông báo tới người đăng ký:",
            placeholder = "Nhập lý do từ chối cụ thể...",
            confirmText = "Từ chối",
            quickReasons = CLAIM_REJECT_REASONS,
            onConfirm = { reason ->
                rejectingItem = null
                viewModel.rejectClaim(claim, reason, onSuccess = onDataChanged)
            },
            onDismiss = { rejectingItem = null }
        )
    }
}

@Composable
private fun AdminOwnerClaimCard(
    claim: AdminClaimItem,
    isBusy: Boolean,
    onOpenPlace: () -> Unit,
    onOpenOwner: () -> Unit,
    onOpenProof: (String) -> Unit,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    val canModerate = claim.status.equals("PENDING", ignoreCase = true) || claim.isDeleteRequest

    AdminCard {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onOpenPlace),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = claim.placeName?.takeIf { it.isNotBlank() } ?: "Quán #${claim.placeId}",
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
                AdminStatusPill(status = claim.status)
            }

            if (claim.isDeleteRequest) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = StudentTheme.colors.statusClosedContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Warning,
                            contentDescription = null,
                            tint = StudentTheme.colors.statusClosed,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Chủ quán yêu cầu ẩn/xóa quán ăn này khỏi hệ thống.",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = StudentTheme.colors.statusClosed
                        )
                    }
                }
            }

            AdminInfoRow(
                icon = Icons.Rounded.Person,
                label = "Người nộp hồ sơ",
                value = claim.ownerName?.takeIf { it.isNotBlank() } ?: claim.ownerId,
                valueColor = MaterialTheme.colorScheme.primary,
                onClick = onOpenOwner
            )

            if (!claim.address.isNullOrBlank()) {
                AdminInfoRow(
                    icon = Icons.Rounded.LocationOn,
                    label = "Địa chỉ",
                    value = claim.address
                )
            }

            if (!claim.phone.isNullOrBlank()) {
                AdminInfoRow(
                    icon = Icons.Rounded.Phone,
                    label = "Số điện thoại liên hệ",
                    value = claim.phone
                )
            }

            if (!claim.note.isNullOrBlank()) {
                AdminInfoRow(
                    icon = Icons.Rounded.Description,
                    label = "Ghi chú / Giấy phép",
                    value = claim.note
                )
            }

            run {
                val proofImages = claim.proofImages.ifEmpty {
                    listOfNotNull(claim.proofImage?.takeIf { it.isNotBlank() })
                }
                if (proofImages.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Chứng từ minh chứng (${proofImages.size})",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            itemsIndexed(proofImages) { _, imageUrl ->
                                Box(
                                    modifier = Modifier
                                        .width(180.dp)
                                        .height(130.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onOpenProof(imageUrl) }
                                ) {
                                    AsyncImage(
                                        model = imageUrl,
                                        contentDescription = "Ảnh chứng từ xác minh",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color.Black.copy(alpha = 0.55f),
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.ZoomIn,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "Xem",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (!claim.rejectReason.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Lý do từ chối: ${claim.rejectReason}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            Text(
                text = "Hồ sơ #${claim.claimId} • ${AdminFormatters.formatDateTime(claim.createdAt)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (canModerate) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onApprove,
                        enabled = !isBusy,
                        colors = if (claim.isDeleteRequest) {
                            ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                        } else {
                            ButtonDefaults.buttonColors()
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (claim.isDeleteRequest) "Duyệt xóa" else "Phê duyệt",
                            style = MaterialTheme.typography.labelMedium
                        )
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
                        Text("Từ chối", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}
