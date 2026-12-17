package com.example.studentfood.feature.place.place_detail.suggest

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.studentfood.R
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentPrimaryButton
import com.example.studentfood.core.ui.theme.StudentTextField
import com.example.studentfood.core.ui.theme.StudentTheme

val SUGGEST_PLACE_TYPES = listOf(
    "Nhà hàng", "Quán ăn", "Cafe", "Trà sữa", "Bánh mì",
    "Chợ", "Siêu thị", "Cửa hàng tiện lợi", "Quán bar", "Khác"
)

const val MAX_SUGGEST_IMAGES = 6

@Immutable
data class SuggestPlaceUiState(
    val placeName: String = "",
    val placeNameError: String? = null,
    val placeType: String = SUGGEST_PLACE_TYPES.first(),
    val address: String = "",
    val addressError: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val phone: String = "",
    val phoneError: String? = null,
    val website: String = "",
    val websiteError: String? = null,
    val openingHours: String = "08:00 - 22:00",
    val cuisine: String = "",
    val description: String = "",
    val selectedImages: List<Uri> = emptyList(),
    val selectedFeatures: Set<String> = emptySet(),
    val isSubmitting: Boolean = false
) {
    val hasPickedCoordinates: Boolean
        get() = latitude != null && longitude != null
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SuggestPlaceScreen(
    uiState: SuggestPlaceUiState,
    onBackClick: () -> Unit,
    onPlaceNameChange: (String) -> Unit,
    onPlaceTypeChange: (String) -> Unit,
    onAddressChange: (String) -> Unit,
    onOpenLocationPicker: () -> Unit,
    onPhoneChange: (String) -> Unit,
    onWebsiteChange: (String) -> Unit,
    onOpeningHoursChange: (String) -> Unit,
    onCuisineChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onAddImagesClick: () -> Unit,
    onRemoveImage: (Int) -> Unit,
    onToggleFeature: (String) -> Unit,
    onSubmitClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    var typeExpanded by remember { mutableStateOf(false) }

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
                            text = "Đề xuất địa điểm mới",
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
                    .padding(horizontal = dimens.spacingM, vertical = dimens.spacingS),
                verticalArrangement = Arrangement.spacedBy(dimens.spacingS)
            ) {
                // Hero title
                Column(modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)) {
                    Text(
                        text = "Thêm địa điểm",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Chia sẻ quán ăn ngon quanh khu vực của bạn cho cộng đồng sinh viên",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                // Card 1: Basic Info
                FormSectionCard(title = "Thông tin cơ bản") {
                    StudentTextField(
                        value = uiState.placeName,
                        onValueChange = onPlaceNameChange,
                        label = "Tên địa điểm *",
                        errorText = uiState.placeNameError,
                        singleLine = true
                    )

                    ExposedDropdownMenuBox(
                        expanded = typeExpanded,
                        onExpandedChange = { typeExpanded = it }
                    ) {
                        StudentTextField(
                            value = uiState.placeType,
                            onValueChange = {},
                            label = "Loại địa điểm",
                            readOnly = true,
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded)
                            },
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        )
                        ExposedDropdownMenu(
                            expanded = typeExpanded,
                            onDismissRequest = { typeExpanded = false }
                        ) {
                            SUGGEST_PLACE_TYPES.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option) },
                                    onClick = {
                                        onPlaceTypeChange(option)
                                        typeExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Card 2: Location
                FormSectionCard(title = "Vị trí địa điểm") {
                    StudentTextField(
                        value = uiState.address,
                        onValueChange = onAddressChange,
                        label = "Địa chỉ *",
                        errorText = uiState.addressError,
                        singleLine = false,
                        maxLines = 2
                    )

                    Surface(
                        onClick = onOpenLocationPicker,
                        shape = RoundedCornerShape(dimens.radiusM),
                        color = if (uiState.hasPickedCoordinates) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        border = BorderStroke(
                            1.dp,
                            if (uiState.hasPickedCoordinates) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = dimens.spacingM, vertical = dimens.spacingM),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (uiState.hasPickedCoordinates) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            } else {
                                Icon(
                                    painter = painterResource(R.drawable.ic_location),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(dimens.spacingS))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (uiState.hasPickedCoordinates) {
                                        "Đã chọn vị trí trên bản đồ"
                                    } else {
                                        "Chọn vị trí trên bản đồ *"
                                    },
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (uiState.hasPickedCoordinates) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                                if (uiState.hasPickedCoordinates) {
                                    Text(
                                        text = String.format(
                                            "Tọa độ: %.5f, %.5f",
                                            uiState.latitude,
                                            uiState.longitude
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Card 3: Contact & Hours
                FormSectionCard(title = "Thông tin liên hệ") {
                    StudentTextField(
                        value = uiState.phone,
                        onValueChange = onPhoneChange,
                        label = "Số điện thoại",
                        errorText = uiState.phoneError,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true
                    )
                    StudentTextField(
                        value = uiState.website,
                        onValueChange = onWebsiteChange,
                        label = "Website / Fanpage",
                        errorText = uiState.websiteError,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                        singleLine = true
                    )
                    StudentTextField(
                        value = uiState.openingHours,
                        onValueChange = onOpeningHoursChange,
                        label = "Giờ mở cửa (VD: 08:00 - 22:00)",
                        singleLine = true
                    )
                    StudentTextField(
                        value = uiState.cuisine,
                        onValueChange = onCuisineChange,
                        label = "Ẩm thực (VD: Phở, Đồ ăn nhanh...)",
                        singleLine = true
                    )
                }

                // Card 4: Description
                FormSectionCard(title = "Mô tả thêm") {
                    StudentTextField(
                        value = uiState.description,
                        onValueChange = onDescriptionChange,
                        label = "Giới thiệu ngắn về địa điểm (không bắt buộc)",
                        singleLine = false,
                        maxLines = 5
                    )
                }

                // Card 5: Images
                FormSectionCard(
                    title = "Hình ảnh địa điểm",
                    trailingText = "${uiState.selectedImages.size}/$MAX_SUGGEST_IMAGES"
                ) {
                    if (uiState.selectedImages.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)) {
                            itemsIndexed(uiState.selectedImages) { idx, uri ->
                                Box(
                                    modifier = Modifier
                                        .size(86.dp)
                                        .clip(RoundedCornerShape(dimens.radiusM))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                ) {
                                    AsyncImage(
                                        model = uri,
                                        contentDescription = "Ảnh ${idx + 1}",
                                        placeholder = painterResource(R.drawable.ic_placeholder),
                                        error = painterResource(R.drawable.ic_placeholder),
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(4.dp)
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(Color.Black.copy(alpha = 0.65f))
                                            .clickable { onRemoveImage(idx) },
                                        contentAlignment = Alignment.Center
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
                        }
                    }

                    OutlinedButton(
                        onClick = onAddImagesClick,
                        enabled = uiState.selectedImages.size < MAX_SUGGEST_IMAGES,
                        shape = RoundedCornerShape(dimens.radiusM),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(dimens.inputFieldHeight)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddPhotoAlternate,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Thêm hình ảnh")
                    }
                }

                // Card 6: Features / Amenities
                FormSectionCard(title = "Tiện ích & dịch vụ") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(
                            "wifi" to "Wi-Fi",
                            "delivery" to "Giao hàng",
                            "payment" to "Thanh toán điện tử",
                            "parking" to "Chỗ để xe"
                        ).forEach { (key, label) ->
                            FilterChip(
                                selected = uiState.selectedFeatures.contains(key),
                                onClick = { onToggleFeature(key) },
                                label = { Text(label) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(dimens.spacingXs))

                StudentPrimaryButton(
                    text = if (uiState.isSubmitting) "Đang gửi..." else "Gửi đề xuất",
                    isLoading = uiState.isSubmitting,
                    onClick = onSubmitClick
                )

                Spacer(modifier = Modifier.height(dimens.spacingL))
            }
        }
    }
}

@Composable
private fun FormSectionCard(
    title: String,
    trailingText: String? = null,
    content: @Composable () -> Unit
) {
    val dimens = StudentTheme.dimens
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
            verticalArrangement = Arrangement.spacedBy(dimens.spacingM)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                if (trailingText != null) {
                    Text(
                        text = trailingText,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            content()
        }
    }
}

// ==================== PREVIEWS ====================

@Preview(showBackground = true, name = "SuggestPlaceScreen - Light")
@Composable
private fun SuggestPlaceScreenLightPreview() {
    StudentTheme(darkTheme = false) {
        SuggestPlaceScreen(
            uiState = SuggestPlaceUiState(
                placeName = "Bún Đậu Mắm Tôm Sinh Viên",
                address = "Số 15 Ngõ 102 Cầu Giấy, Hà Nội",
                latitude = 21.0285,
                longitude = 105.8542,
                selectedFeatures = setOf("wifi", "payment")
            ),
            onBackClick = {},
            onPlaceNameChange = {},
            onPlaceTypeChange = {},
            onAddressChange = {},
            onOpenLocationPicker = {},
            onPhoneChange = {},
            onWebsiteChange = {},
            onOpeningHoursChange = {},
            onCuisineChange = {},
            onDescriptionChange = {},
            onAddImagesClick = {},
            onRemoveImage = {},
            onToggleFeature = {},
            onSubmitClick = {}
        )
    }
}

@Preview(showBackground = true, name = "SuggestPlaceScreen - Dark")
@Composable
private fun SuggestPlaceScreenDarkPreview() {
    StudentTheme(darkTheme = true) {
        SuggestPlaceScreen(
            uiState = SuggestPlaceUiState(
                placeName = "Bún Đậu Mắm Tôm Sinh Viên",
                selectedFeatures = setOf("wifi", "delivery")
            ),
            onBackClick = {},
            onPlaceNameChange = {},
            onPlaceTypeChange = {},
            onAddressChange = {},
            onOpenLocationPicker = {},
            onPhoneChange = {},
            onWebsiteChange = {},
            onOpeningHoursChange = {},
            onCuisineChange = {},
            onDescriptionChange = {},
            onAddImagesClick = {},
            onRemoveImage = {},
            onToggleFeature = {},
            onSubmitClick = {}
        )
    }
}
