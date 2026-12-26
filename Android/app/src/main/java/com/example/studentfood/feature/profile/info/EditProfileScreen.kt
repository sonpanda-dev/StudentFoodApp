package com.example.studentfood.feature.profile.info

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.studentfood.R
import com.example.studentfood.core.media.image.AvatarUtils
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentBottomSheet
import com.example.studentfood.core.ui.theme.StudentPrimaryButton
import com.example.studentfood.core.ui.theme.StudentTextField
import com.example.studentfood.core.ui.theme.StudentTheme

val PRESET_AVATARS: List<Int> = listOf(
    R.drawable.ic_avt1, R.drawable.ic_avt2, R.drawable.ic_avt3, R.drawable.ic_avt4,
    R.drawable.ic_avt5, R.drawable.ic_avt6, R.drawable.ic_avt7, R.drawable.ic_avt8,
    R.drawable.ic_avt9, R.drawable.ic_avt10, R.drawable.ic_avt11, R.drawable.ic_avt12,
    R.drawable.ic_avt13, R.drawable.ic_avt14, R.drawable.ic_avt15, R.drawable.ic_avt16,
    R.drawable.ic_avt17, R.drawable.ic_avt18, R.drawable.ic_avt19, R.drawable.ic_avt20
)

private val GENDER_OPTIONS = listOf("Nam", "Nữ", "Khác")

@Immutable
data class EditProfileFormState(
    val avatarUrl: String? = null,
    val fullName: String = "",
    val fullNameError: String? = null,
    val username: String = "",
    val email: String = "",
    val gender: String = "",
    val birthDateMillis: Long = 0L,
    val birthDateDisplay: String = "",
    val bio: String = "",
    val showUniversityField: Boolean = false,
    val universityName: String = "",
    val showBusinessLicenseField: Boolean = false,
    val businessLicense: String = "",
    val isLoading: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    uiState: EditProfileFormState,
    onBackClick: () -> Unit,
    onAvatarClick: () -> Unit,
    onFullNameChange: (String) -> Unit,
    onUsernameChange: (String) -> Unit,
    onGenderChange: (String) -> Unit,
    onBirthDateClick: () -> Unit,
    onBioChange: (String) -> Unit,
    onBusinessLicenseChange: (String) -> Unit,
    onConfirmClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    var genderExpanded by remember { mutableStateOf(false) }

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
                            text = "Chỉnh sửa hồ sơ",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            },
            bottomBar = {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = dimens.spacingL, vertical = dimens.spacingM)
                        ) {
                            StudentPrimaryButton(
                                text = stringResource(R.string.btn_confirm),
                                isLoading = uiState.isLoading,
                                onClick = onConfirmClick
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = dimens.spacingM, vertical = dimens.spacingM),
                verticalArrangement = Arrangement.spacedBy(dimens.spacingM)
            ) {
                // Centered Avatar with camera button
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clickable(enabled = !uiState.isLoading, onClick = onAvatarClick)
                    ) {
                        val avatarModel = AvatarUtils.resolveAvatarSource(LocalContext.current, uiState.avatarUrl)
                        AsyncImage(
                            model = avatarModel,
                            contentDescription = "Ảnh đại diện",
                            placeholder = painterResource(R.drawable.ic_user_bg),
                            error = painterResource(R.drawable.ic_user_bg),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .border(2.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                        )
                        Surface(
                            onClick = onAvatarClick,
                            enabled = !uiState.isLoading,
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            shadowElevation = 0.dp,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_camera),
                                    contentDescription = "Đổi ảnh đại diện",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // Section 1: Basic Info
                EditProfileSectionCard(title = "Thông tin cơ bản") {
                    StudentTextField(
                        value = uiState.fullName,
                        onValueChange = { if (it.length <= 50) onFullNameChange(it) },
                        label = "Họ và tên *",
                        errorText = uiState.fullNameError,
                        enabled = !uiState.isLoading,
                        leadingIcon = {
                            Icon(
                                painter = painterResource(R.drawable.ic_user),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )

                    StudentTextField(
                        value = uiState.username,
                        onValueChange = { if (it.length <= 30) onUsernameChange(it) },
                        label = "Tên tài khoản (username)",
                        enabled = !uiState.isLoading,
                        leadingIcon = {
                            Icon(
                                painter = painterResource(R.drawable.ic_user),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )

                    StudentTextField(
                        value = uiState.email,
                        onValueChange = {},
                        label = "Email",
                        enabled = false,
                        readOnly = true,
                        leadingIcon = {
                            Icon(
                                painter = painterResource(R.drawable.ic_email),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )
                }

                // Section 2: Personal Info
                EditProfileSectionCard(title = "Thông tin cá nhân") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)
                    ) {
                        ExposedDropdownMenuBox(
                            expanded = genderExpanded,
                            onExpandedChange = { if (!uiState.isLoading) genderExpanded = it },
                            modifier = Modifier.weight(1f)
                        ) {
                            StudentTextField(
                                value = uiState.gender,
                                onValueChange = {},
                                label = "Giới tính",
                                enabled = !uiState.isLoading,
                                readOnly = true,
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = genderExpanded)
                                },
                                modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            )
                            ExposedDropdownMenu(
                                expanded = genderExpanded,
                                onDismissRequest = { genderExpanded = false }
                            ) {
                                GENDER_OPTIONS.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option) },
                                        onClick = {
                                            onGenderChange(option)
                                            genderExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clickable(enabled = !uiState.isLoading, onClick = onBirthDateClick)
                        ) {
                            StudentTextField(
                                value = uiState.birthDateDisplay,
                                onValueChange = {},
                                label = "Ngày sinh",
                                enabled = false,
                                readOnly = true,
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.CalendarMonth,
                                        contentDescription = "Chọn ngày sinh",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            )
                        }
                    }

                    StudentTextField(
                        value = uiState.bio,
                        onValueChange = onBioChange,
                        label = "Giới thiệu bản thân",
                        enabled = !uiState.isLoading,
                        singleLine = false,
                        maxLines = 5
                    )

                    if (uiState.showUniversityField) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            StudentTextField(
                                value = uiState.universityName,
                                onValueChange = {},
                                label = "Trường đại học",
                                enabled = false,
                                readOnly = true,
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_location),
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            )
                            Text(
                                text = "Trường đại học được gắn theo tài khoản sinh viên của bạn",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }

                    if (uiState.showBusinessLicenseField) {
                        StudentTextField(
                            value = uiState.businessLicense,
                            onValueChange = onBusinessLicenseChange,
                            label = "Giấy phép kinh doanh",
                            enabled = !uiState.isLoading,
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(R.drawable.ic_edit),
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(dimens.spacingM))
            }
        }
    }
}

@Composable
private fun EditProfileSectionCard(
    title: String,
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
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
            content()
        }
    }
}

// ==================== AVATAR PICKER BOTTOM SHEET ====================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AvatarPickerSheet(
    initialSelectedResId: Int?,
    onConfirmPreset: (Int) -> Unit,
    onPickFromPhoneClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val dimens = StudentTheme.dimens
    var selectedResId by remember(initialSelectedResId) { mutableStateOf(initialSelectedResId) }

    StudentBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp),
            verticalArrangement = Arrangement.spacedBy(dimens.spacingM)
        ) {
            Text(
                text = stringResource(R.string.choose_avatar_title),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(dimens.spacingM)
            ) {
                Text(
                    text = stringResource(R.string.choose_avatar_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = stringResource(R.string.available_avatars_title),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                // 4-column avatar grid
                Column(verticalArrangement = Arrangement.spacedBy(dimens.spacingS)) {
                    PRESET_AVATARS.chunked(4).forEach { rowResIds ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            rowResIds.forEach { resId ->
                                val isSelected = selectedResId == resId
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .border(
                                            width = if (isSelected) 2.5.dp else 1.dp,
                                            color = if (isSelected) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.outlineVariant
                                            },
                                            shape = CircleShape
                                        )
                                        .clickable { selectedResId = resId },
                                    contentAlignment = Alignment.Center
                                ) {
                                    AsyncImage(
                                        model = resId,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    if (isSelected) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(Color.Black.copy(alpha = 0.36f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                painter = painterResource(R.drawable.ic_check_circle),
                                                contentDescription = "Đã chọn",
                                                tint = StudentTheme.colors.statusOpen,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Text(
                    text = stringResource(R.string.other_images_title),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Card(
                    onClick = onPickFromPhoneClick,
                    shape = RoundedCornerShape(dimens.radiusM),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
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
                            shape = RoundedCornerShape(dimens.radiusM),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_camera),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(dimens.spacingM))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Chọn ảnh từ điện thoại",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Chụp ảnh mới hoặc chọn từ thư viện",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_right),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(dimens.radiusL),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Hủy")
                }
                Button(
                    onClick = {
                        val chosen = selectedResId
                        if (chosen != null) {
                            onConfirmPreset(chosen)
                        }
                        onDismiss()
                    },
                    enabled = selectedResId != null,
                    shape = RoundedCornerShape(dimens.radiusL),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Xác nhận")
                }
            }
        }
    }
}

// ==================== PREVIEWS ====================

@Preview(showBackground = true, name = "EditProfileScreen - Light")
@Composable
private fun EditProfileScreenLightPreview() {
    StudentTheme(darkTheme = false) {
        EditProfileScreen(
            uiState = EditProfileFormState(
                fullName = "Nguyễn Minh Anh",
                username = "minhanh_utc",
                email = "minhanh@utc.edu.vn",
                gender = "Nữ",
                birthDateDisplay = "15/08/2003",
                bio = "Sinh viên năm 3 thích review đồ ăn ngon bổ rẻ!",
                showUniversityField = true,
                universityName = "Đại học Giao thông Vận tải"
            ),
            onBackClick = {},
            onAvatarClick = {},
            onFullNameChange = {},
            onUsernameChange = {},
            onGenderChange = {},
            onBirthDateClick = {},
            onBioChange = {},
            onBusinessLicenseChange = {},
            onConfirmClick = {}
        )
    }
}

@Preview(showBackground = true, name = "EditProfileScreen - Dark")
@Composable
private fun EditProfileScreenDarkPreview() {
    StudentTheme(darkTheme = true) {
        EditProfileScreen(
            uiState = EditProfileFormState(
                fullName = "Nguyễn Minh Anh",
                username = "minhanh_utc",
                email = "minhanh@utc.edu.vn",
                gender = "Nữ",
                birthDateDisplay = "15/08/2003",
                showBusinessLicenseField = true,
                businessLicense = "GP-123456"
            ),
            onBackClick = {},
            onAvatarClick = {},
            onFullNameChange = {},
            onUsernameChange = {},
            onGenderChange = {},
            onBirthDateClick = {},
            onBioChange = {},
            onBusinessLicenseChange = {},
            onConfirmClick = {}
        )
    }
}
