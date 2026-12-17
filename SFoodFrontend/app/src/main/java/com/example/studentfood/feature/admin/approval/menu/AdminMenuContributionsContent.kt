package com.example.studentfood.feature.admin.approval.menu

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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.studentfood.feature.admin.common.AdminCard
import com.example.studentfood.feature.admin.common.AdminEmptyState
import com.example.studentfood.feature.admin.common.AdminErrorBanner
import com.example.studentfood.feature.admin.common.AdminFilterChipsRow
import com.example.studentfood.feature.admin.common.AdminFilterOption
import com.example.studentfood.feature.admin.common.AdminFormatters
import com.example.studentfood.feature.admin.common.AdminReasonDialog
import com.example.studentfood.feature.admin.common.AdminSkeletonCard
import com.example.studentfood.feature.admin.common.AdminStatusPill
import java.text.NumberFormat
import java.util.Locale

private val MENU_CONTRIB_STATUS_OPTIONS = listOf(
    AdminFilterOption("PENDING", "Chờ duyệt"),
    AdminFilterOption("APPROVED", "Đã duyệt"),
    AdminFilterOption("REJECTED", "Từ chối"),
    AdminFilterOption("ALL", "Tất cả")
)

private val MENU_REJECT_REASONS = listOf(
    "Món ăn đã có trong thực đơn của quán",
    "Giá món hoặc thông tin không chính xác",
    "Ảnh minh họa không rõ ràng hoặc không liên quan"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminMenuContributionsTabContent(
    viewModel: AdminMenuContributionsViewModel,
    refreshSignal: Int,
    onDataChanged: () -> Unit,
    onOpenPlaceDetail: (String) -> Unit,
    onOpenUserProfile: (String) -> Unit,
    onOpenImageFull: (String) -> Unit
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    var rejectingItem by remember { mutableStateOf<AdminMenuContributionItem?>(null) }

    LaunchedEffect(refreshSignal) {
        if (refreshSignal > 0) viewModel.loadItems(isRefresh = true)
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
            options = MENU_CONTRIB_STATUS_OPTIONS,
            selected = uiState.selectedStatus,
            onSelect = viewModel::selectStatus
        )

        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = {
                viewModel.loadItems(isRefresh = true)
                onDataChanged()
            },
            modifier = Modifier.fillMaxSize()
        ) {
            when {
                uiState.isLoading -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) { items(4) { AdminSkeletonCard() } }

                uiState.items.isEmpty() -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    if (!uiState.errorMessage.isNullOrBlank()) {
                        item {
                            AdminErrorBanner(
                                message = uiState.errorMessage!!,
                                onRetry = { viewModel.loadItems(isRefresh = true) }
                            )
                        }
                    }
                    item {
                        AdminEmptyState(
                            title = "Không có đóng góp món nào",
                            subtitle = "Các món ăn mới do sinh viên đóng góp cho thực đơn quán sẽ hiển thị tại đây.",
                            icon = Icons.Rounded.RestaurantMenu,
                            actionLabel = "Tải lại",
                            onAction = { viewModel.loadItems(isRefresh = true) }
                        )
                    }
                }

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(items = uiState.items, key = { it.contributionId }) { item ->
                        AdminMenuContributionCard(
                            item = item,
                            isBusy = uiState.processingId == item.contributionId,
                            onOpenPlace = { item.placeId?.let(onOpenPlaceDetail) },
                            onOpenUser = { item.userId?.let(onOpenUserProfile) },
                            onOpenImage = { item.photoUrl?.let(onOpenImageFull) },
                            onApprove = { viewModel.review(item, "APPROVED", onSuccess = onDataChanged) },
                            onReject = { rejectingItem = item }
                        )
                    }
                }
            }
        }
    }

    rejectingItem?.let { item ->
        AdminReasonDialog(
            title = "Từ chối đóng góp món",
            message = "Nhập lý do từ chối món \"${item.dishName}\":",
            placeholder = "Nhập lý do...",
            confirmText = "Từ chối",
            quickReasons = MENU_REJECT_REASONS,
            onConfirm = { reason ->
                rejectingItem = null
                viewModel.review(item, "REJECTED", reason, onSuccess = onDataChanged)
            },
            onDismiss = { rejectingItem = null }
        )
    }
}

@Composable
private fun AdminMenuContributionCard(
    item: AdminMenuContributionItem,
    isBusy: Boolean,
    onOpenPlace: () -> Unit,
    onOpenUser: () -> Unit,
    onOpenImage: () -> Unit,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    val vnd = remember(item.price) {
        NumberFormat.getNumberInstance(Locale("vi", "VN")).format(item.price.toLong()) + "đ"
    }

    AdminCard {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                if (!item.photoUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = item.photoUrl,
                        contentDescription = item.dishName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(60.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onOpenImage)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.dishName,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        AdminStatusPill(status = item.status)
                    }
                    Text(
                        text = "$vnd • ${item.categoryName}",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(
                        modifier = Modifier.clickable(onClick = onOpenPlace),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Storefront, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = item.placeName,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (!item.description.isNullOrBlank()) {
                Text(text = item.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(modifier = Modifier.clickable(onClick = onOpenUser), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Person, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = item.contributorName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(text = AdminFormatters.formatDateTime(item.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            if (item.status == "PENDING") {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onApprove,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Duyệt món", style = MaterialTheme.typography.labelMedium)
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
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Từ chối", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}
