package com.example.studentfood.feature.owner.manage

import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.asFlow
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.example.studentfood.R
import com.example.studentfood.core.common.Resource
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.domain.model.place.PlaceClaim
import com.example.studentfood.feature.owner.manage.ManagePlaceViewModel.ManagePlaceState
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentPrimaryButton
import com.example.studentfood.core.ui.theme.StudentStatusBadge
import com.example.studentfood.core.ui.theme.StudentTheme
import java.util.Calendar
import java.util.Locale

@Composable
fun ManagePlaceRoute(
    viewModel: ManagePlaceViewModel,
    onNavigateToPlaceDetail: (place: Place?, placeId: String) -> Unit,
    onNavigateToEditPlace: (placeId: String?, createMode: Boolean) -> Unit,
    onNavigateToManageMenu: (placeId: String) -> Unit,
    onNavigateToCreateVoucher: (placeId: String) -> Unit,
    onNavigateToReviews: (placeId: String, totalReviews: Int) -> Unit,
    onNavigateToOwnerClaims: () -> Unit,
    onNavigateToLinkPlace: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val stateResource by remember(viewModel) { viewModel.uiState.asFlow() }
        .collectAsState(initial = viewModel.uiState.value ?: Resource.loading())
    val toastMsg by remember(viewModel) { viewModel.toastMessage.asFlow() }
        .collectAsState(initial = null)

    var showSetupSheet by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showCancelClaimDialog by remember { mutableStateOf(false) }

    // Tải lại trạng thái quán ăn mỗi khi quay lại màn hình (onResume)
    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadData()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(toastMsg) {
        if (!toastMsg.isNullOrBlank()) {
            Toast.makeText(context, toastMsg, Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(stateResource) {
        if (stateResource?.status == Resource.Status.ERROR && !stateResource?.message.isNullOrBlank()) {
            Toast.makeText(context, stateResource?.message, Toast.LENGTH_SHORT).show()
        }
    }

    val isLoading = stateResource == null || stateResource?.status == Resource.Status.LOADING
    val dataState = stateResource?.data
    val currentPlace = dataState?.place

    ManagePlaceScreen(
        isLoading = isLoading,
        state = dataState,
        onPlaceIdentityClick = {
            val pid = currentPlace?.placeId
            if (!pid.isNullOrBlank()) {
                onNavigateToPlaceDetail(currentPlace, pid)
            } else {
                Toast.makeText(context, "Không tìm thấy thông tin nhà hàng", Toast.LENGTH_SHORT).show()
            }
        },
        onToggleOpenClose = { isActive ->
            val pid = currentPlace?.placeId
            if (!pid.isNullOrBlank()) {
                viewModel.updatePlaceActive(pid, isActive)
            }
        },
        onUpdateLiveStatus = { status ->
            val pid = currentPlace?.placeId
            if (!pid.isNullOrBlank()) {
                viewModel.updateLiveStatus(pid, status)
            }
        },
        onEditPlaceClick = {
            val pid = currentPlace?.placeId
            if (!pid.isNullOrBlank()) {
                onNavigateToEditPlace(pid, false)
            } else {
                Toast.makeText(context, "Không tìm thấy thông tin nhà hàng", Toast.LENGTH_SHORT).show()
            }
        },
        onManageMenuClick = {
            val pid = currentPlace?.placeId
            if (!pid.isNullOrBlank()) {
                onNavigateToManageMenu(pid)
            } else {
                Toast.makeText(context, "Không tìm thấy thông tin nhà hàng", Toast.LENGTH_SHORT).show()
            }
        },
        onManagePromotionsClick = {
            val pid = currentPlace?.placeId
            if (!pid.isNullOrBlank()) {
                onNavigateToCreateVoucher(pid)
            } else {
                Toast.makeText(context, "Không tìm thấy thông tin nhà hàng", Toast.LENGTH_SHORT).show()
            }
        },
        onViewReviewsClick = {
            val pid = currentPlace?.placeId
            if (!pid.isNullOrBlank()) {
                val total = (dataState?.reviewCount ?: -1).takeIf { it >= 0 }
                    ?: currentPlace.totalReviews
                onNavigateToReviews(pid, total)
            } else {
                Toast.makeText(context, "Không tìm thấy thông tin nhà hàng", Toast.LENGTH_SHORT).show()
            }
        },
        onDeletePlaceClick = {
            if (currentPlace != null && !currentPlace.placeId.isNullOrBlank()) {
                showDeleteDialog = true
            } else {
                Toast.makeText(context, "Không tìm thấy thông tin nhà hàng", Toast.LENGTH_SHORT).show()
            }
        },
        onSeeAllClaimsClick = onNavigateToOwnerClaims,
        onSetupPlaceClick = { showSetupSheet = true },
        onResubmitClaimClick = onNavigateToLinkPlace,
        onCancelClaimClick = { showCancelClaimDialog = true },
        onCancelDeleteRequestClick = { viewModel.cancelDeleteRequest() }
    )

    if (showSetupSheet) {
        OwnerPlaceSetupOptionsSheet(
            onDismiss = { showSetupSheet = false },
            onCreateNewClick = {
                showSetupSheet = false
                onNavigateToEditPlace(null, true)
            },
            onLinkExistingClick = {
                showSetupSheet = false
                onNavigateToLinkPlace()
            }
        )
    }

    if (showDeleteDialog && currentPlace != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Xóa nhà hàng") },
            text = {
                Text(
                    "Bạn có chắc chắn muốn xóa nhà hàng này không?\n\n" +
                        "⚠️ Lưu ý:\n" +
                        "• Hành động này không thể hoàn tác\n" +
                        "• Toàn bộ dữ liệu nhà hàng sẽ bị xóa\n" +
                        "• Yêu cầu xóa cần được Admin xác nhận\n" +
                        "• Nhà hàng sẽ tạm thời ẩn cho đến khi được duyệt"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.submitDeleteRequest(currentPlace)
                    }
                ) {
                    Text("Xác nhận xóa", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Hủy")
                }
            }
        )
    }

    if (showCancelClaimDialog) {
        AlertDialog(
            onDismissRequest = { showCancelClaimDialog = false },
            title = { Text("Hủy yêu cầu") },
            text = {
                Text(
                    "Bạn có chắc chắn muốn hủy yêu cầu xác thực này không?\n\n" +
                        "Toàn bộ minh chứng đã gửi sẽ bị xóa."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showCancelClaimDialog = false
                        viewModel.cancelClaim()
                    }
                ) {
                    Text("Xác nhận hủy", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelClaimDialog = false }) {
                    Text("Quay lại")
                }
            }
        )
    }
}

@Composable
fun ManagePlaceScreen(
    isLoading: Boolean,
    state: ManagePlaceState?,
    onPlaceIdentityClick: () -> Unit,
    onToggleOpenClose: (Boolean) -> Unit,
    onUpdateLiveStatus: (String) -> Unit = {},
    onEditPlaceClick: () -> Unit,
    onManageMenuClick: () -> Unit,
    onManagePromotionsClick: () -> Unit,
    onViewReviewsClick: () -> Unit,
    onDeletePlaceClick: () -> Unit,
    onSeeAllClaimsClick: () -> Unit,
    onSetupPlaceClick: () -> Unit,
    onResubmitClaimClick: () -> Unit,
    onCancelClaimClick: () -> Unit,
    onCancelDeleteRequestClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    StudentAmbientBackground(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            when {
                isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
                state == null || state.type == ManagePlaceState.Type.NO_PLACE -> {
                    OwnerNoPlaceContent(onSetupPlaceClick = onSetupPlaceClick)
                }
                state.type == ManagePlaceState.Type.CLAIM -> {
                    OwnerClaimStatusContent(
                        claim = state.claim,
                        isDeletePending = false,
                        onResubmitClick = onResubmitClaimClick,
                        onCancelClick = onCancelClaimClick
                    )
                }
                state.type == ManagePlaceState.Type.DELETE_PENDING -> {
                    OwnerClaimStatusContent(
                        claim = null,
                        isDeletePending = true,
                        onResubmitClick = {},
                        onCancelClick = onCancelDeleteRequestClick
                    )
                }
                state.type == ManagePlaceState.Type.PLACE -> {
                    OwnerDashboardContent(
                        state = state,
                        onPlaceIdentityClick = onPlaceIdentityClick,
                        onToggleOpenClose = onToggleOpenClose,
                        onUpdateLiveStatus = onUpdateLiveStatus,
                        onEditPlaceClick = onEditPlaceClick,
                        onManageMenuClick = onManageMenuClick,
                        onManagePromotionsClick = onManagePromotionsClick,
                        onViewReviewsClick = onViewReviewsClick,
                        onDeletePlaceClick = onDeletePlaceClick,
                        onSeeAllClaimsClick = onSeeAllClaimsClick
                    )
                }
            }
        }
    }
}

@Composable
private fun OwnerDashboardContent(
    state: ManagePlaceState,
    onPlaceIdentityClick: () -> Unit,
    onToggleOpenClose: (Boolean) -> Unit,
    onUpdateLiveStatus: (String) -> Unit = {},
    onEditPlaceClick: () -> Unit,
    onManageMenuClick: () -> Unit,
    onManagePromotionsClick: () -> Unit,
    onViewReviewsClick: () -> Unit,
    onDeletePlaceClick: () -> Unit,
    onSeeAllClaimsClick: () -> Unit
) {
    val dimens = StudentTheme.dimens
    val colors = StudentTheme.colors
    val place = state.place
    val isOpenNow = remember(place?.openingHours, place?.isActive) {
        isPlaceOpenNow(place?.openingHours, place?.isActive == true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(top = dimens.spacingM, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(dimens.spacingM)
    ) {
        // 1. PLACE IDENTITY CARD
        Card(
            onClick = onPlaceIdentityClick,
            shape = RoundedCornerShape(dimens.radiusL),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimens.spacingL)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimens.spacingM),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val isDefaultIcon = state.avatarSource is Int || state.avatarSource == null
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(dimens.radiusM))
                        .background(MaterialTheme.colorScheme.surface),
                    contentAlignment = Alignment.Center
                ) {
                    if (isDefaultIcon) {
                        Icon(
                            painter = painterResource(R.drawable.ic_place),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp)
                        )
                    } else {
                        AsyncImage(
                            model = state.avatarSource,
                            contentDescription = place?.name,
                            placeholder = painterResource(R.drawable.ic_place),
                            error = painterResource(R.drawable.ic_place),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                Spacer(modifier = Modifier.width(dimens.spacingM))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = place?.name?.takeIf { it.isNotBlank() } ?: "Quán ăn",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = place?.address?.takeIf { it.isNotBlank() } ?: "Chưa cập nhật địa chỉ",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(dimens.spacingXs))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StudentStatusBadge(
                            text = if (isOpenNow) "Đang mở cửa" else "Đã đóng cửa",
                            containerColor = if (isOpenNow) colors.statusOpenContainer else colors.statusClosedContainer,
                            contentColor = if (isOpenNow) colors.statusOpen else colors.statusClosed
                        )
                        Switch(
                            checked = place?.isActive == true,
                            onCheckedChange = onToggleOpenClose
                        )
                    }
                }
            }
        }

        // 1B. QUICK LIVE STATUS CHIPS (Đồng bộ Web Owner & Backend liveStatus)
        val currentLiveStatus = place?.liveStatus?.takeIf { it.isNotBlank() }
            ?: if (place?.isActive == true) "SELLING_NOW" else "CLOSED_TODAY"
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimens.spacingL),
            horizontalArrangement = Arrangement.spacedBy(dimens.spacingXs)
        ) {
            listOf(
                "SELLING_NOW" to "Đang mở bán",
                "SOLD_OUT" to "Hết hàng",
                "CLOSED_TODAY" to "Hôm nay nghỉ"
            ).forEach { (statusKey, label) ->
                val selected = currentLiveStatus.equals(statusKey, ignoreCase = true)
                Surface(
                    onClick = { if (!selected) onUpdateLiveStatus(statusKey) },
                    shape = RoundedCornerShape(dimens.radiusM),
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    border = if (selected) null else BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 9.dp)
                    )
                }
            }
        }

        // 2. OVERVIEW SECTION ("Tổng quan hôm nay")
        Text(
            text = "Tổng quan hôm nay",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = dimens.spacingL)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimens.spacingL),
            horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)
        ) {
            // Menu / Revenue Card
            Card(
                onClick = onManageMenuClick,
                shape = RoundedCornerShape(dimens.radiusL),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(dimens.spacingM)) {
                    Text(
                        text = "Thực đơn",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(dimens.spacingXs))
                    Text(
                        text = state.menuSummary?.takeIf { it.isNotBlank() } ?: "0 món",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(dimens.spacingXs))
                    Text(
                        text = "Quản lý món ăn",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Rating / Review Card
            Card(
                onClick = onViewReviewsClick,
                shape = RoundedCornerShape(dimens.radiusL),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(dimens.spacingM)) {
                    Text(
                        text = "Đánh giá",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(dimens.spacingXs))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = String.format(Locale.getDefault(), "%.1f", state.avgRating),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            painter = painterResource(R.drawable.ic_star),
                            contentDescription = null,
                            tint = StudentTheme.colors.starGold,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(dimens.spacingXs))
                    Text(
                        text = String.format(Locale.getDefault(), "%d lượt đánh giá", state.reviewCount),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 3. MANAGEMENT TOOLS ("Công cụ quản lý")
        Text(
            text = "Công cụ quản lý",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = dimens.spacingL)
        )

        Card(
            shape = RoundedCornerShape(dimens.radiusL),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimens.spacingL)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                OwnerToolRow(
                    iconRes = R.drawable.ic_edit,
                    iconBg = MaterialTheme.colorScheme.secondaryContainer,
                    iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                    title = "Thông tin nhà hàng",
                    onClick = onEditPlaceClick
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                OwnerToolRow(
                    iconRes = R.drawable.ic_menu,
                    iconBg = MaterialTheme.colorScheme.secondaryContainer,
                    iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                    title = "Quản lý thực đơn",
                    onClick = onManageMenuClick
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                OwnerToolRow(
                    iconRes = R.drawable.ic_camera,
                    iconBg = MaterialTheme.colorScheme.primaryContainer,
                    iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                    title = "Tin nổi bật & Video quán",
                    onClick = onPlaceIdentityClick
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                OwnerToolRow(
                    iconRes = R.drawable.ic_offer,
                    iconBg = MaterialTheme.colorScheme.tertiaryContainer,
                    iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
                    title = "Khuyến mãi & Marketing",
                    onClick = onManagePromotionsClick
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                OwnerToolRow(
                    iconRes = R.drawable.ic_comment,
                    iconBg = MaterialTheme.colorScheme.primaryContainer,
                    iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                    title = stringResource(R.string.view_reviews),
                    onClick = onViewReviewsClick
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                OwnerToolRow(
                    iconRes = R.drawable.ic_delete,
                    iconBg = MaterialTheme.colorScheme.errorContainer,
                    iconTint = MaterialTheme.colorScheme.onErrorContainer,
                    title = stringResource(R.string.delete_restaurant),
                    titleColor = MaterialTheme.colorScheme.error,
                    arrowTint = MaterialTheme.colorScheme.error,
                    onClick = onDeletePlaceClick
                )
            }
        }

        // 4. VERIFICATION CLAIMS
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimens.spacingL),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Yêu cầu xác thực",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Xem tất cả",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable(onClick = onSeeAllClaimsClick)
            )
        }

        Card(
            onClick = onSeeAllClaimsClick,
            shape = RoundedCornerShape(dimens.radiusL),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimens.spacingL)
        ) {
            Text(
                text = "Xem lịch sử và trạng thái các yêu cầu xác thực của bạn.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimens.spacingXl)
            )
        }
    }
}

@Composable
private fun OwnerToolRow(
    @DrawableRes iconRes: Int,
    iconBg: Color,
    iconTint: Color,
    title: String,
    onClick: () -> Unit,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    arrowTint: Color = MaterialTheme.colorScheme.outline
) {
    val dimens = StudentTheme.dimens
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(dimens.spacingM),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(dimens.radiusM),
            color = iconBg,
            modifier = Modifier.size(40.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(dimens.spacingM))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = titleColor,
            modifier = Modifier.weight(1f)
        )
        Icon(
            painter = painterResource(R.drawable.ic_arrow_right),
            contentDescription = null,
            tint = arrowTint,
            modifier = Modifier.size(dimens.iconM)
        )
    }
}

@Composable
private fun OwnerNoPlaceContent(
    onSetupPlaceClick: () -> Unit
) {
    val dimens = StudentTheme.dimens
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(dimens.spacing2xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_place),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(110.dp)
        )
        Spacer(modifier = Modifier.height(dimens.spacingXl))
        Text(
            text = "Chào mừng chủ quán mới!",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(dimens.spacingS))
        Text(
            text = "Bạn chưa có địa điểm nào được liên kết với tài khoản này. Hãy bắt đầu thiết lập ngay!",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(dimens.spacing2xl))
        StudentPrimaryButton(
            text = "Thiết lập địa điểm ngay",
            onClick = onSetupPlaceClick
        )
    }
}

@Composable
private fun OwnerClaimStatusContent(
    claim: PlaceClaim?,
    isDeletePending: Boolean,
    onResubmitClick: () -> Unit,
    onCancelClick: () -> Unit
) {
    val dimens = StudentTheme.dimens
    val isRejected = !isDeletePending && "REJECTED".equals(claim?.status, ignoreCase = true)

    val title = when {
        isDeletePending -> "Yêu cầu xóa đang chờ duyệt"
        isRejected -> "Yêu cầu bị từ chối"
        else -> "Yêu cầu đang chờ duyệt"
    }
    val desc = when {
        isDeletePending -> "Yêu cầu xóa nhà hàng của bạn đang được xem xét. Nhà hàng sẽ tạm thời ẩn cho đến khi Admin xác nhận."
        isRejected -> "Rất tiếc, minh chứng của bạn không được chấp nhận."
        else -> "Hệ thống đang kiểm tra minh chứng của bạn. Kết quả sẽ được thông báo sớm nhất!"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(dimens.spacingL),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(dimens.radiusL),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimens.spacingL),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_time),
                    contentDescription = null,
                    tint = if (isRejected) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(dimens.spacingS))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(dimens.spacingXs))
                Text(
                    text = desc,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                if (isRejected) {
                    Spacer(modifier = Modifier.height(dimens.spacingM))
                    Surface(
                        shape = RoundedCornerShape(dimens.radiusM),
                        color = MaterialTheme.colorScheme.errorContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(dimens.spacingS)) {
                            Text(
                                text = "Lý do từ chối:",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = claim?.rejectReason?.takeIf { it.isNotBlank() }
                                    ?: "Không có lý do cụ thể.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(dimens.spacingL))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)
                ) {
                    OutlinedButton(
                        onClick = onCancelClick,
                        shape = RoundedCornerShape(dimens.radiusM),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    ) {
                        Text(if (isDeletePending) "Hủy yêu cầu xóa" else "Hủy yêu cầu")
                    }
                    if (isRejected) {
                        Button(
                            onClick = onResubmitClick,
                            shape = RoundedCornerShape(dimens.radiusM),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                        ) {
                            Text("Gửi lại minh chứng")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OwnerPlaceSetupOptionsSheet(
    onDismiss: () -> Unit,
    onCreateNewClick: () -> Unit,
    onLinkExistingClick: () -> Unit
) {
    val dimens = StudentTheme.dimens
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = dimens.spacingL, vertical = dimens.spacingS),
            verticalArrangement = Arrangement.spacedBy(dimens.spacingM)
        ) {
            Text(
                text = "Thiết lập nhà hàng của bạn",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text(
                text = "Chọn phương thức để bắt đầu quản lý kinh doanh",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            SetupOptionCard(
                iconRes = R.drawable.ic_edit,
                title = "Tạo nhà hàng mới",
                subtitle = "Bắt đầu từ đầu với thông tin của riêng bạn",
                onClick = onCreateNewClick
            )
            SetupOptionCard(
                iconRes = R.drawable.ic_location,
                title = "Nhà hàng đã có trên bản đồ",
                subtitle = "Tìm kiếm và xác nhận quyền sở hữu",
                onClick = onLinkExistingClick
            )
            Spacer(modifier = Modifier.height(dimens.spacingM))
        }
    }
}

@Composable
private fun SetupOptionCard(
    @DrawableRes iconRes: Int,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val dimens = StudentTheme.dimens
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(dimens.radiusL),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimens.spacingM),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(iconRes),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(dimens.spacingM))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                painter = painterResource(R.drawable.ic_arrow_right),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(dimens.iconM)
            )
        }
    }
}

private fun isPlaceOpenNow(openingHours: String?, isActive: Boolean): Boolean {
    if (!isActive) return false
    if (openingHours == null || !openingHours.contains("-")) return true
    return try {
        val parts = openingHours.split("-").map { it.trim() }
        val openParts = parts[0].split(":")
        val closeParts = parts[1].split(":")
        val openMinute = openParts[0].trim().toInt() * 60 + openParts[1].trim().toInt()
        val closeMinute = closeParts[0].trim().toInt() * 60 + closeParts[1].trim().toInt()
        val now = Calendar.getInstance()
        val currentMinute = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        if (closeMinute >= openMinute) {
            currentMinute in openMinute..closeMinute
        } else {
            currentMinute >= openMinute || currentMinute <= closeMinute
        }
    } catch (_: Exception) {
        isActive
    }
}

@Preview(showBackground = true, name = "ManagePlaceScreen - Light")
@Composable
private fun ManagePlaceLightPreview() {
    StudentTheme(darkTheme = false) {
        ManagePlaceScreen(
            isLoading = false,
            state = ManagePlaceState.place(
                place = Place().apply {
                    placeId = "p1"
                    name = "Cơm Tấm Sườn Bì Chả"
                    address = "102 Xuân Thủy, Cầu Giấy, Hà Nội"
                    isActive = true
                    openingHours = "07:00 - 22:00"
                },
                menuSummary = "14/16 món · 25.000-55.000đ",
                reviewCount = 128,
                avgRating = 4.8f,
                avatarSource = R.drawable.ic_place
            ),
            onPlaceIdentityClick = {},
            onToggleOpenClose = {},
            onEditPlaceClick = {},
            onManageMenuClick = {},
            onManagePromotionsClick = {},
            onViewReviewsClick = {},
            onDeletePlaceClick = {},
            onSeeAllClaimsClick = {},
            onSetupPlaceClick = {},
            onResubmitClaimClick = {},
            onCancelClaimClick = {},
            onCancelDeleteRequestClick = {}
        )
    }
}

@Preview(showBackground = true, name = "ManagePlaceScreen - Dark (No Place)")
@Composable
private fun ManagePlaceDarkNoPlacePreview() {
    StudentTheme(darkTheme = true) {
        ManagePlaceScreen(
            isLoading = false,
            state = ManagePlaceState.noPlace(),
            onPlaceIdentityClick = {},
            onToggleOpenClose = {},
            onEditPlaceClick = {},
            onManageMenuClick = {},
            onManagePromotionsClick = {},
            onViewReviewsClick = {},
            onDeletePlaceClick = {},
            onSeeAllClaimsClick = {},
            onSetupPlaceClick = {},
            onResubmitClaimClick = {},
            onCancelClaimClick = {},
            onCancelDeleteRequestClick = {}
        )
    }
}
