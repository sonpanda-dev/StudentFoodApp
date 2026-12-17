package com.example.studentfood.feature.profile.claim

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.asFlow
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.studentfood.R
import com.example.studentfood.domain.model.place.PlaceClaim
import com.example.studentfood.domain.repository.user.UserRepository
import com.example.studentfood.feature.owner.manage.link_place.claim.PlaceClaimViewModel
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentStatusBadge
import com.example.studentfood.core.ui.theme.StudentTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OwnerClaimsRoute(
    viewModel: PlaceClaimViewModel,
    userRepository: UserRepository,
    onNavigateBack: () -> Unit,
    onOpenClaimDetail: (PlaceClaim) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val currentUser = remember { userRepository.getCurrentUser() }
    LaunchedEffect(currentUser) {
        if (currentUser?.userId.isNullOrBlank()) {
            onNavigateBack()
        }
    }

    val claimsRaw by remember(viewModel) { viewModel.getOwnerClaims().asFlow() }
        .collectAsState(initial = emptyList())
    val isLoading by remember(viewModel) { viewModel.getIsLoading().asFlow() }
        .collectAsState(initial = false)
    val errorMsg by remember(viewModel) { viewModel.getErrorMessage().asFlow() }
        .collectAsState(initial = null)

    var isRefreshing by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner, currentUser?.userId) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                currentUser?.userId?.let { viewModel.fetchOwnerClaims(it) }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(isLoading, claimsRaw, errorMsg) {
        if (isLoading != true) isRefreshing = false
    }

    LaunchedEffect(errorMsg) {
        if (!errorMsg.isNullOrBlank()) {
            isRefreshing = false
            Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
        }
    }

    val claims = remember(claimsRaw) { claimsRaw?.filterNotNull().orEmpty() }

    OwnerClaimsScreen(
        claims = claims,
        isLoading = isLoading == true,
        isRefreshing = isRefreshing,
        onBackClick = onNavigateBack,
        onRefresh = {
            currentUser?.userId?.let { uid ->
                isRefreshing = true
                viewModel.fetchOwnerClaims(uid)
            }
        },
        onDetailClick = onOpenClaimDetail,
        onEditClick = onOpenClaimDetail,
        onCancelClick = {
            Toast.makeText(
                context,
                "Vui lòng liên hệ quản trị viên nếu muốn hủy yêu cầu đang duyệt",
                Toast.LENGTH_SHORT
            ).show()
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnerClaimsScreen(
    claims: List<PlaceClaim>,
    isLoading: Boolean,
    isRefreshing: Boolean,
    onBackClick: () -> Unit,
    onRefresh: () -> Unit,
    onDetailClick: (PlaceClaim) -> Unit,
    onEditClick: (PlaceClaim) -> Unit,
    onCancelClick: (PlaceClaim) -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens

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
                        Text(
                            text = "Yêu cầu của tôi",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        ) { innerPadding ->
            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding()
            ) {
                when {
                    isLoading && claims.isEmpty() -> {
                        LazyColumn(
                            contentPadding = PaddingValues(dimens.spacingM),
                            verticalArrangement = Arrangement.spacedBy(dimens.spacingS),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(4) { OwnerClaimShimmerCard() }
                        }
                    }
                    claims.isEmpty() -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(dimens.spacing2xl),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_empty),
                                contentDescription = null,
                                tint = Color.Unspecified,
                                modifier = Modifier.size(110.dp)
                            )
                            Spacer(modifier = Modifier.height(dimens.spacingM))
                            Text(
                                text = "Không có dữ liệu",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(dimens.spacingXs))
                            Text(
                                text = "Bạn chưa gửi yêu cầu sở hữu hoặc nâng cấp chủ quán nào.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    else -> {
                        LazyColumn(
                            contentPadding = PaddingValues(dimens.spacingM),
                            verticalArrangement = Arrangement.spacedBy(dimens.spacingS),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(
                                items = claims,
                                key = { it.claimId ?: it.hashCode().toString() }
                            ) { claim ->
                                OwnerClaimItemCard(
                                    claim = claim,
                                    onDetailClick = { onDetailClick(claim) },
                                    onEditClick = { onEditClick(claim) },
                                    onCancelClick = { onCancelClick(claim) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OwnerClaimItemCard(
    claim: PlaceClaim,
    onDetailClick: () -> Unit,
    onEditClick: () -> Unit,
    onCancelClick: () -> Unit
) {
    val dimens = StudentTheme.dimens
    val colors = StudentTheme.colors
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy • HH:mm", Locale.getDefault()) }

    val statusUpper = claim.status?.uppercase(Locale.getDefault()) ?: "PENDING"
    val (statusLabel, statusBg, statusFg) = when (statusUpper) {
        "PENDING" -> Triple("Đang chờ", colors.statusClosingContainer, colors.statusClosing)
        "APPROVED" -> Triple("Đã duyệt", colors.statusOpenContainer, colors.statusOpen)
        "REJECTED" -> Triple("Từ chối", colors.statusClosedContainer, colors.statusClosed)
        else -> Triple(statusUpper, MaterialTheme.colorScheme.surfaceVariant, colors.statusUnknown)
    }

    val title = claim.placeName?.takeIf { it.isNotBlank() }
        ?: "Mã quán: ${claim.placeId.orEmpty()}"
    val dateText = if (claim.createdAt > 0L) dateFormat.format(Date(claim.createdAt)) else "--"

    Card(
        shape = RoundedCornerShape(dimens.radiusM),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimens.spacingM),
            verticalArrangement = Arrangement.spacedBy(dimens.spacingS)
        ) {
            // Header row: Name + Status chip
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(dimens.spacingS))
                StudentStatusBadge(
                    text = statusLabel,
                    containerColor = statusBg,
                    contentColor = statusFg
                )
            }

            // Meta row: Request ID + Date
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Mã YC: #${claim.claimId}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Address & Phone rows
            if (!claim.address.isNullOrBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(R.drawable.ic_location),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = claim.address.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (!claim.phone.isNullOrBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(R.drawable.ic_phone),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = claim.phone.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Rejection reason banner
            if (statusUpper == "REJECTED") {
                Surface(
                    shape = RoundedCornerShape(dimens.radiusS),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(dimens.spacingS)) {
                        Text(
                            text = "Lý do từ chối:",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Text(
                            text = claim.rejectReason?.takeIf { it.isNotBlank() }
                                ?: "Không có lý do cụ thể.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }

            // Action buttons row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(dimens.spacingS, Alignment.End),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (statusUpper == "PENDING") {
                    OutlinedButton(
                        onClick = onCancelClick,
                        shape = RoundedCornerShape(dimens.radiusM),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Hủy yêu cầu",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                Button(
                    onClick = onDetailClick,
                    shape = RoundedCornerShape(dimens.radiusM),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.tertiary,
                        contentColor = MaterialTheme.colorScheme.onTertiary
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Chi tiết",
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                if (statusUpper != "APPROVED") {
                    Button(
                        onClick = onEditClick,
                        shape = RoundedCornerShape(dimens.radiusM),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_edit),
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (statusUpper == "REJECTED") "Gửi lại" else "Chỉnh sửa",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OwnerClaimShimmerCard() {
    val base = StudentTheme.colors.shimmerBase
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .height(16.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(base)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .height(14.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(base)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(base)
            )
        }
    }
}

@Preview(showBackground = true, name = "OwnerClaimsScreen - Light")
@Composable
private fun OwnerClaimsLightPreview() {
    StudentTheme(darkTheme = false) {
        OwnerClaimsScreen(
            claims = listOf(
                PlaceClaim().apply {
                    claimId = 101
                    placeName = "Bún Chả Sinh Viên"
                    address = "102 Cầu Giấy, Hà Nội"
                    phone = "0988123456"
                    status = "PENDING"
                    createdAt = System.currentTimeMillis()
                },
                PlaceClaim().apply {
                    claimId = 102
                    placeName = "Cà Phê Góc Trường"
                    status = "REJECTED"
                    rejectReason = "Ảnh giấy phép bị mờ, vui lòng chụp rõ nét hơn."
                    createdAt = System.currentTimeMillis() - 86400_000L
                }
            ),
            isLoading = false,
            isRefreshing = false,
            onBackClick = {},
            onRefresh = {},
            onDetailClick = {},
            onEditClick = {},
            onCancelClick = {}
        )
    }
}

@Preview(showBackground = true, name = "OwnerClaimsScreen - Dark")
@Composable
private fun OwnerClaimsDarkPreview() {
    StudentTheme(darkTheme = true) {
        OwnerClaimsScreen(
            claims = listOf(
                PlaceClaim().apply {
                    claimId = 101
                    placeName = "Bún Chả Sinh Viên"
                    status = "APPROVED"
                    createdAt = System.currentTimeMillis()
                }
            ),
            isLoading = false,
            isRefreshing = false,
            onBackClick = {},
            onRefresh = {},
            onDetailClick = {},
            onEditClick = {},
            onCancelClick = {}
        )
    }
}
