package com.example.studentfood.feature.admin.approval.contribution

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoLibrary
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
import com.example.studentfood.domain.model.place.PlaceContribution
import com.example.studentfood.feature.admin.common.AdminCard
import com.example.studentfood.feature.admin.common.AdminConfirmDialog
import com.example.studentfood.feature.admin.common.AdminEmptyState
import com.example.studentfood.feature.admin.common.AdminErrorBanner
import com.example.studentfood.feature.admin.common.AdminFormatters
import com.example.studentfood.feature.admin.common.AdminReasonDialog
import com.example.studentfood.feature.admin.common.AdminSkeletonCard
import com.example.studentfood.core.ui.theme.StudentTheme
import java.util.Locale

private val CONTRIBUTION_REJECT_REASONS = listOf(
    "Ảnh mờ, thiếu sáng hoặc chất lượng thấp",
    "Nội dung ảnh không liên quan tới quán ăn",
    "Ảnh trùng lặp hoặc vi phạm quy định cộng đồng"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPlaceContributionsTabContent(
    viewModel: AdminPlaceContributionsViewModel,
    refreshSignal: Int,
    onDataChanged: () -> Unit,
    onOpenPlaceDetail: (String) -> Unit,
    onOpenUserProfile: (String) -> Unit,
    onOpenImageFull: (String) -> Unit
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    var approvingItem by remember { mutableStateOf<PlaceContribution?>(null) }
    var rejectingItem by remember { mutableStateOf<PlaceContribution?>(null) }

    LaunchedEffect(refreshSignal) {
        if (refreshSignal > 0) {
            viewModel.loadContributions(isRefresh = true)
        }
    }

    LaunchedEffect(uiState.toastMessage) {
        val msg = uiState.toastMessage
        if (!msg.isNullOrBlank()) {
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.consumeToast()
        }
    }

    PullToRefreshBox(
        isRefreshing = uiState.isRefreshing,
        onRefresh = {
            viewModel.loadContributions(isRefresh = true)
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
                    items(3) { AdminSkeletonCard() }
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
                                onRetry = { viewModel.loadContributions(isRefresh = true) }
                            )
                        }
                    }
                    item {
                        AdminEmptyState(
                            title = "Không có ảnh đóng góp chờ duyệt",
                            subtitle = "Tất cả ảnh đóng góp từ sinh viên đều đã được xử lý.",
                            icon = Icons.Rounded.PhotoLibrary,
                            actionLabel = "Tải lại",
                            onAction = { viewModel.loadContributions(isRefresh = true) }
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
                        key = { it.contributionId ?: it.hashCode().toString() }
                    ) { contribution ->
                        AdminContributionCard(
                            contribution = contribution,
                            isBusy = uiState.processingId == contribution.contributionId,
                            onOpenPlace = {
                                contribution.placeId?.takeIf { it.isNotBlank() }?.let(onOpenPlaceDetail)
                            },
                            onOpenUser = {
                                contribution.userId?.takeIf { it.isNotBlank() }?.let(onOpenUserProfile)
                            },
                            onOpenImage = {
                                contribution.imageUrl?.takeIf { it.isNotBlank() }?.let(onOpenImageFull)
                            },
                            onApprove = { approvingItem = contribution },
                            onReject = { rejectingItem = contribution }
                        )
                    }
                }
            }
        }
    }

    approvingItem?.let { item ->
        AdminConfirmDialog(
            title = "Duyệt ảnh đóng góp",
            message = "Ảnh sẽ được hiển thị công khai trong bộ sưu tập của quán ăn và gửi thông báo tới người đóng góp.",
            confirmText = "Duyệt ảnh",
            onConfirm = {
                approvingItem = null
                viewModel.approveContribution(item, onSuccess = onDataChanged)
            },
            onDismiss = { approvingItem = null }
        )
    }

    rejectingItem?.let { item ->
        AdminReasonDialog(
            title = "Từ chối ảnh đóng góp",
            message = "Nhập lý do từ chối để thông báo tới người gửi:",
            placeholder = "Nhập lý do từ chối...",
            confirmText = "Từ chối",
            quickReasons = CONTRIBUTION_REJECT_REASONS,
            onConfirm = { reason ->
                rejectingItem = null
                viewModel.rejectContribution(item, reason, onSuccess = onDataChanged)
            },
            onDismiss = { rejectingItem = null }
        )
    }
}

@Composable
private fun AdminContributionCard(
    contribution: PlaceContribution,
    isBusy: Boolean,
    onOpenPlace: () -> Unit,
    onOpenUser: () -> Unit,
    onOpenImage: () -> Unit,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    val placeDisplay = contribution.placeName?.takeIf { it.isNotBlank() }
        ?: "Quán #${contribution.placeId.orEmpty()}"

    AdminCard(contentPadding = PaddingValues(12.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (!contribution.imageUrl.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenImage)
                ) {
                    AsyncImage(
                        model = contribution.imageUrl,
                        contentDescription = "Ảnh đóng góp",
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
                                text = "Phóng to",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                    }
                }
            }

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
                        text = placeDisplay,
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
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = formatCategoryLabel(contribution.category),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.clickable(onClick = onOpenUser),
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
                        text = contribution.userName?.takeIf { it.isNotBlank() } ?: "Sinh viên",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (contribution.hasValidGps()) {
                    val km = contribution.distanceToPlace / 1000.0
                    val gpsColor = if (contribution.isGpsVerified) StudentTheme.colors.success else StudentTheme.colors.warning
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.GpsFixed,
                            contentDescription = null,
                            tint = gpsColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = String.format(Locale.getDefault(), "%.2f km", km),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = gpsColor
                        )
                    }
                }
            }

            if (!contribution.description.isNullOrBlank()) {
                Text(
                    text = contribution.description.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Text(
                text = "Gửi lúc: ${AdminFormatters.formatDateTime(contribution.createdAt)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onApprove,
                    enabled = !isBusy,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Duyệt ảnh", style = MaterialTheme.typography.labelMedium)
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

private fun formatCategoryLabel(category: PlaceContribution.ImageCategory?): String = when (category) {
    PlaceContribution.ImageCategory.FOOD -> "Món ăn"
    PlaceContribution.ImageCategory.MENU -> "Thực đơn"
    PlaceContribution.ImageCategory.EXTERIOR -> "Mặt tiền"
    PlaceContribution.ImageCategory.INTERIOR -> "Không gian"
    else -> "Ảnh quán"
}
