package com.example.studentfood.feature.owner.manage.link_place.claim

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.asFlow
import coil.compose.AsyncImage
import com.example.studentfood.R
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.domain.model.place.PlaceClaim
import com.example.studentfood.domain.repository.user.UserRepository
import com.example.studentfood.feature.place.PlaceUiMapper
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentPrimaryButton
import com.example.studentfood.core.ui.theme.StudentTextField
import com.example.studentfood.core.ui.theme.StudentTheme

private const val MAX_PROOF_IMAGES = 5

/**
 * Bộ đệm tạm trong RAM để truyền [Place] hoặc [PlaceClaim] sang màn hình [PlaceClaimRoute]
 * trong Compose Navigation mà không bị giới hạn độ dài route string.
 */
object OwnerClaimTransferHolder {
    @Volatile var pendingPlace: Place? = null
    @Volatile var pendingClaim: PlaceClaim? = null

    fun setForPlace(place: Place) {
        pendingPlace = place
        pendingClaim = null
    }

    fun setForClaim(claim: PlaceClaim) {
        pendingPlace = null
        pendingClaim = claim
    }

    fun clear() {
        pendingPlace = null
        pendingClaim = null
    }
}

@Composable
fun PlaceClaimRoute(
    viewModel: PlaceClaimViewModel,
    userRepository: UserRepository,
    initialPlace: Place?,
    initialClaim: PlaceClaim?,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current

    val fetchedPlace by remember(viewModel) { viewModel.getPlaceDetails().asFlow() }
        .collectAsState(initial = null)
    val isLoading by remember(viewModel) { viewModel.getIsLoading().asFlow() }
        .collectAsState(initial = false)
    val errorMsg by remember(viewModel) { viewModel.getErrorMessage().asFlow() }
        .collectAsState(initial = null)
    val success by remember(viewModel) { viewModel.getSuccess().asFlow() }
        .collectAsState(initial = false)

    var targetPlace by remember(initialPlace) { mutableStateOf(initialPlace) }
    var note by remember(initialClaim) { mutableStateOf(initialClaim?.note.orEmpty()) }
    var proofImageUris by remember(initialClaim) {
        mutableStateOf(
            initialClaim?.proofImages
                ?.takeIf { it.isNotEmpty() }
                ?.toMutableList()
                ?: listOfNotNull(initialClaim?.proofImage?.takeIf { it.isNotBlank() }).toMutableList()
        )
    }

    LaunchedEffect(initialPlace, initialClaim) {
        if (initialClaim != null && initialPlace == null) {
            viewModel.fetchPlaceDetails(initialClaim.placeId)
        } else if (initialPlace == null && initialClaim == null) {
            Toast.makeText(context, "Không tìm thấy thông tin nhà hàng", Toast.LENGTH_SHORT).show()
            onNavigateBack()
        }
    }

    LaunchedEffect(fetchedPlace) {
        if (fetchedPlace != null) {
            targetPlace = fetchedPlace
        }
    }

    LaunchedEffect(errorMsg) {
        if (!errorMsg.isNullOrBlank()) {
            Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
            viewModel.clearError()
        }
    }

    LaunchedEffect(success) {
        if (success == true) {
            Toast.makeText(
                context,
                "Yêu cầu đã được gửi, vui lòng chờ Admin xác nhận",
                Toast.LENGTH_LONG
            ).show()
            viewModel.consumeSuccess()
            OwnerClaimTransferHolder.clear()
            onNavigateBack()
        }
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = MAX_PROOF_IMAGES)
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            val existing = proofImageUris.toSet()
            val additions = uris.map { it.toString() }.filter { it !in existing }
            proofImageUris = (proofImageUris + additions)
                .take(MAX_PROOF_IMAGES)
                .toMutableList()
        }
    }

    val resolvedName = targetPlace?.let { PlaceUiMapper.getName(it) }
        ?.takeIf { it.isNotBlank() }
        ?: initialClaim?.placeName
        ?: "Tên nhà hàng"
    val resolvedAddress = targetPlace?.address?.takeIf { it.isNotBlank() }
        ?: initialClaim?.address
        ?: "Chưa cập nhật địa chỉ"
    val resolvedAvatar = targetPlace?.let { PlaceUiMapper.getAvatarUrl(it) }

    PlaceClaimScreen(
        restaurantName = resolvedName,
        restaurantAddress = resolvedAddress,
        restaurantAvatar = resolvedAvatar,
        proofImageUris = proofImageUris,
        note = note,
        isEditingExisting = initialClaim != null,
        isLoading = isLoading == true,
        onBackClick = onNavigateBack,
        onPickProofImages = {
            imagePicker.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        },
        onRemoveProofImage = { index ->
            proofImageUris = proofImageUris.toMutableList().also { it.removeAt(index) }
        },
        onNoteChange = { note = it },
        onSubmitClick = {
            if (proofImageUris.isEmpty()) {
                Toast.makeText(context, "Vui lòng tải lên minh chứng", Toast.LENGTH_SHORT).show()
                return@PlaceClaimScreen
            }
            val currentUser = userRepository.getCurrentUser()
            val uid = currentUser?.userId
            if (uid.isNullOrBlank()) {
                Toast.makeText(context, "Vui lòng đăng nhập để thực hiện", Toast.LENGTH_SHORT).show()
                return@PlaceClaimScreen
            }
            val place = targetPlace
            val placeId = place?.placeId ?: initialClaim?.placeId
            if (placeId.isNullOrBlank()) {
                Toast.makeText(context, "Không thể xác định thông tin quán ăn", Toast.LENGTH_SHORT).show()
                return@PlaceClaimScreen
            }

            val claim = (initialClaim ?: PlaceClaim()).apply {
                ownerId = uid
                this.placeId = placeId
                proofImage = proofImageUris.first()
                proofImages = proofImageUris.toMutableList()
                this.note = note.trim()
                if (initialClaim == null) {
                    status = "PENDING"
                    createdAt = System.currentTimeMillis()
                }
                updatedAt = System.currentTimeMillis()
            }
            viewModel.submitClaim(claim, place, currentUser)
        }
    )
}

@Composable
fun PlaceClaimScreen(
    restaurantName: String,
    restaurantAddress: String,
    restaurantAvatar: String?,
    proofImageUris: List<String>,
    note: String,
    isEditingExisting: Boolean,
    isLoading: Boolean,
    onBackClick: () -> Unit,
    onPickProofImages: () -> Unit,
    onRemoveProofImage: (Int) -> Unit,
    onNoteChange: (String) -> Unit,
    onSubmitClick: () -> Unit,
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
                            text = "Xác thực chủ sở hữu",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(dimens.spacingL),
                verticalArrangement = Arrangement.spacedBy(dimens.spacingL)
            ) {
                // Thông tin nhà hàng cần xác thực
                Card(
                    shape = RoundedCornerShape(dimens.radiusL),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(dimens.spacingM),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = restaurantAvatar?.takeIf { it.isNotBlank() } ?: R.drawable.ic_place,
                            contentDescription = restaurantName,
                            placeholder = painterResource(R.drawable.ic_place),
                            error = painterResource(R.drawable.ic_place),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(60.dp)
                                .clip(RoundedCornerShape(dimens.radiusM))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                        )
                        Spacer(modifier = Modifier.width(dimens.spacingM))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = restaurantName,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = restaurantAddress,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Tải lên giấy phép / minh chứng sở hữu (nhiều ảnh)
                Column(verticalArrangement = Arrangement.spacedBy(dimens.spacingXs)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Ảnh minh chứng sở hữu (Giấy phép kinh doanh / Biển hiệu)",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${proofImageUris.size}/$MAX_PROOF_IMAGES",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(dimens.spacingS),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        itemsIndexed(proofImageUris) { index, imageUri ->
                            ProofImageThumbnail(
                                imageUri = imageUri,
                                enabled = !isLoading,
                                onRemove = { onRemoveProofImage(index) }
                            )
                        }
                        if (proofImageUris.size < MAX_PROOF_IMAGES) {
                            item {
                                AddProofImageTile(
                                    enabled = !isLoading,
                                    onClick = onPickProofImages
                                )
                            }
                        }
                    }
                }

                // Ghi chú
                StudentTextField(
                    value = note,
                    onValueChange = onNoteChange,
                    label = "Ghi chú cho quản trị viên (không bắt buộc)",
                    singleLine = false,
                    maxLines = 5,
                    enabled = !isLoading
                )

                // Nút xác nhận
                StudentPrimaryButton(
                    text = when {
                        isLoading -> "Đang gửi..."
                        isEditingExisting -> "Cập nhật yêu cầu"
                        else -> "Gửi yêu cầu xác thực"
                    },
                    isLoading = isLoading,
                    onClick = onSubmitClick
                )

                Text(
                    text = "Dự kiến xác thực trong 24h - 48h",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun ProofImageThumbnail(
    imageUri: String,
    enabled: Boolean,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    Box(modifier = modifier.size(110.dp)) {
        AsyncImage(
            model = imageUri,
            contentDescription = "Ảnh minh chứng",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(dimens.radiusM))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        )
        IconButton(
            onClick = onRemove,
            enabled = enabled,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(4.dp)
                .size(24.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.6f))
        ) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Xóa ảnh",
                tint = Color.White,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun AddProofImageTile(
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    Card(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(dimens.radiusM),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.size(110.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_camera),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Thêm ảnh",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(showBackground = true, name = "PlaceClaimScreen - Light")
@Composable
private fun PlaceClaimLightPreview() {
    StudentTheme(darkTheme = false) {
        PlaceClaimScreen(
            restaurantName = "Cơm Tấm Sườn Bì Chả",
            restaurantAddress = "102 Xuân Thủy, Cầu Giấy, Hà Nội",
            restaurantAvatar = null,
            proofImageUris = emptyList(),
            note = "Tôi là chủ quán mới tiếp nhận mặt bằng.",
            isEditingExisting = false,
            isLoading = false,
            onBackClick = {},
            onPickProofImages = {},
            onRemoveProofImage = {},
            onNoteChange = {},
            onSubmitClick = {}
        )
    }
}

@Preview(showBackground = true, name = "PlaceClaimScreen - Dark")
@Composable
private fun PlaceClaimDarkPreview() {
    StudentTheme(darkTheme = true) {
        PlaceClaimScreen(
            restaurantName = "Bún Chả Sinh Viên",
            restaurantAddress = "45 Hồ Tùng Mậu, Cầu Giấy",
            restaurantAvatar = null,
            proofImageUris = emptyList(),
            note = "",
            isEditingExisting = true,
            isLoading = false,
            onBackClick = {},
            onPickProofImages = {},
            onRemoveProofImage = {},
            onNoteChange = {},
            onSubmitClick = {}
        )
    }
}
