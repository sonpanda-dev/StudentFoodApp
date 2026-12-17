package com.example.studentfood.feature.auth.profilesetup

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.studentfood.R
import com.example.studentfood.core.ui.components.ImageSourcePickerDialog
import com.example.studentfood.core.ui.theme.StudentAuthBackground
import com.example.studentfood.core.ui.theme.StudentBrandLogo
import com.example.studentfood.core.ui.theme.StudentBrandSwoosh
import com.example.studentfood.core.ui.theme.StudentFloatingCard
import com.example.studentfood.core.ui.theme.StudentGradientButton
import com.example.studentfood.core.ui.theme.StudentTextField
import com.example.studentfood.core.ui.theme.StudentTheme
import com.example.studentfood.feature.auth.common.resolveAvatarModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun AuthPersonalInfoScreen(
    viewModel: ProfileSetupViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val uiState by viewModel.personalInfoState.collectAsState()

    if (viewModel.user == null) {
        LaunchedEffect(Unit) { onDismiss() }
        return
    }

    // Không cho phép bấm Back đóng ngang khi đang bắt buộc hoàn thiện hồ sơ
    BackHandler(enabled = true) {}

    var showAvatarDialog by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showImageSourceDialog by remember { mutableStateOf(false) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.onAvatarSelected(it.toString()) }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        if (success) {
            pendingCameraUri?.let { viewModel.onAvatarSelected(it.toString()) }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            createTempImageUri(context)?.let { uri ->
                pendingCameraUri = uri
                cameraLauncher.launch(uri)
            }
        } else {
            Toast.makeText(context, "Vui lòng cấp quyền Camera để chụp ảnh", Toast.LENGTH_SHORT).show()
        }
    }

    if (showDatePicker) {
        CustomDatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            onDateSelected = { millis ->
                viewModel.onBirthDateSelected(millis)
                showDatePicker = false
            },
            initialDate = if (uiState.birthDate > 0) uiState.birthDate else System.currentTimeMillis()
        )
    }

    if (showAvatarDialog) {
        AvatarSelectionDialog(
            selectedAvatarUri = uiState.selectedAvatarUri,
            onAvatarSelected = { uri ->
                viewModel.onAvatarSelected(uri)
                showAvatarDialog = false
            },
            onPickFromPhone = {
                showAvatarDialog = false
                showImageSourceDialog = true
            },
            onDismiss = { showAvatarDialog = false }
        )
    }

    if (showImageSourceDialog) {
        ImageSourceDialog(
            onCameraSelected = {
                showImageSourceDialog = false
                val hasPermission = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED

                if (hasPermission) {
                    createTempImageUri(context)?.let { uri ->
                        pendingCameraUri = uri
                        cameraLauncher.launch(uri)
                    }
                } else {
                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                }
            },
            onGallerySelected = {
                showImageSourceDialog = false
                galleryLauncher.launch("image/*")
            },
            onDismiss = { showImageSourceDialog = false }
        )
    }

    AuthPersonalInfoContent(
        uiState = uiState,
        onAvatarClick = { showAvatarDialog = true },
        onFullNameChange = viewModel::onFullNameChange,
        onUsernameChange = viewModel::onUsernameChange,
        onDatePickerClick = { showDatePicker = true },
        onGenderSelected = viewModel::onGenderSelected,
        onBioChange = viewModel::onBioChange,
        onBackClick = { viewModel.goTo(ProfileSetupViewModel.Step.LOGOUT) },
        onSubmitClick = viewModel::submitPersonalInfo
    )
}

@Composable
private fun AuthPersonalInfoContent(
    uiState: PersonalInfoUiState,
    onAvatarClick: () -> Unit,
    onFullNameChange: (String) -> Unit,
    onUsernameChange: (String) -> Unit,
    onDatePickerClick: () -> Unit,
    onGenderSelected: (String) -> Unit,
    onBioChange: (String) -> Unit,
    onBackClick: () -> Unit,
    onSubmitClick: () -> Unit
) {
    val dimens = StudentTheme.dimens
    val studentColors = StudentTheme.colors

    val dobInteractionSource = remember { MutableInteractionSource() }
    LaunchedEffect(dobInteractionSource) {
        dobInteractionSource.interactions.collect { interaction ->
            if (interaction is PressInteraction.Release) {
                onDatePickerClick()
            }
        }
    }

    StudentAuthBackground(blockUnderlyingTouches = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(bottom = dimens.spacing2xl),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. NÚT QUAY LẠI DẠNG PILL TRẮNG NỔI Ở GÓC TRÊN TRÁI (đồng bộ AuthEmailScreen)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = dimens.contentMaxWidthChat)
                    .padding(horizontal = dimens.spacingXl)
                    .padding(top = dimens.spacingS, bottom = dimens.spacingM),
                contentAlignment = Alignment.CenterStart
            ) {
                Surface(
                    onClick = onBackClick,
                    enabled = !uiState.isLoading,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 0.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_left),
                            contentDescription = "Quay lại",
                            tint = studentColors.brandText,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Quay lại",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = studentColors.brandText
                        )
                    }
                }
            }

            // 2. FLOATING WHITE CARD (Logo + Tiêu đề + Avatar + Form nằm gọn trong card)
            StudentFloatingCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = dimens.contentMaxWidthChat)
                    .padding(horizontal = dimens.spacingXl)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = dimens.spacingXl)
                        .padding(top = 28.dp, bottom = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Brand logo đồng bộ toàn bộ luồng Auth
                    StudentBrandLogo(fontSize = 42.sp)

                    StudentBrandSwoosh(width = 110.dp)

                    Spacer(modifier = Modifier.height(18.dp))

                    // Editable Avatar nằm trong card
                    AvatarSection(
                        selectedAvatarUri = uiState.selectedAvatarUri,
                        enabled = !uiState.isLoading,
                        onAvatarClick = onAvatarClick
                    )

                    Spacer(modifier = Modifier.height(dimens.spacingS))

                    Text(
                        text = "Chạm ảnh để thay đổi ảnh đại diện",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = studentColors.brandText
                    )

                    Spacer(modifier = Modifier.height(dimens.spacingL))

                    StudentTextField(
                        value = uiState.fullName,
                        onValueChange = onFullNameChange,
                        label = "Họ và tên",
                        errorText = uiState.fullNameError,
                        enabled = !uiState.isLoading,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                modifier = Modifier.size(dimens.iconM)
                            )
                        }
                    )

                    Spacer(modifier = Modifier.height(dimens.spacingM))

                    StudentTextField(
                        value = uiState.username,
                        onValueChange = onUsernameChange,
                        label = "Tên tài khoản",
                        errorText = uiState.usernameError,
                        enabled = !uiState.isLoading,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.AlternateEmail,
                                contentDescription = null,
                                modifier = Modifier.size(dimens.iconM)
                            )
                        }
                    )

                    Spacer(modifier = Modifier.height(dimens.spacingM))

                    StudentTextField(
                        value = if (uiState.birthDate > 0) formatDate(uiState.birthDate) else "",
                        onValueChange = {},
                        label = "Ngày sinh",
                        errorText = uiState.dobError,
                        enabled = !uiState.isLoading,
                        readOnly = true,
                        interactionSource = dobInteractionSource,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.DateRange,
                                contentDescription = null,
                                modifier = Modifier.size(dimens.iconM)
                            )
                        },
                        trailingIcon = {
                            IconButton(
                                onClick = onDatePickerClick,
                                enabled = !uiState.isLoading
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DateRange,
                                    contentDescription = "Chọn ngày sinh",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(dimens.iconM)
                                )
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Giới tính",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(dimens.spacingS))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)
                    ) {
                        listOf("Nam", "Nữ", "Khác").forEach { option ->
                            val selected = uiState.gender == option
                            FilterChip(
                                selected = selected,
                                enabled = !uiState.isLoading,
                                onClick = { onGenderSelected(option) },
                                label = {
                                    Text(
                                        text = option,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                },
                                leadingIcon = if (selected) {
                                    {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(dimens.iconS)
                                        )
                                    }
                                } else {
                                    null
                                },
                                shape = CircleShape,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = studentColors.brandSoftContainer,
                                    selectedLabelColor = studentColors.brandText,
                                    selectedLeadingIconColor = studentColors.brandAccent
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = !uiState.isLoading,
                                    selected = selected,
                                    selectedBorderColor = studentColors.brandAccent,
                                    selectedBorderWidth = 1.2.dp
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    uiState.genderError?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier
                                .align(Alignment.Start)
                                .padding(start = dimens.spacing2xs, top = dimens.spacing2xs)
                        )
                    }

                    Spacer(modifier = Modifier.height(dimens.spacingM))

                    StudentTextField(
                        value = uiState.bio,
                        onValueChange = onBioChange,
                        label = "Tiểu sử (tùy chọn)",
                        enabled = !uiState.isLoading,
                        singleLine = false,
                        maxLines = 2,
                        modifier = Modifier.heightIn(min = 68.dp)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    StudentGradientButton(
                        text = "Hoàn tất",
                        enabled = !uiState.isLoading,
                        isLoading = uiState.isLoading,
                        showTrailingChevron = false,
                        onClick = onSubmitClick
                    )
                }
            }
        }
    }
}

@Composable
private fun AvatarSection(
    selectedAvatarUri: String,
    enabled: Boolean,
    onAvatarClick: () -> Unit
) {
    val dimens = StudentTheme.dimens
    val studentColors = StudentTheme.colors

    Box(
        modifier = Modifier
            .size(92.dp)
            .clickable(enabled = enabled, onClick = onAvatarClick),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .shadow(
                    elevation = dimens.elevationM,
                    shape = CircleShape,
                    ambientColor = studentColors.brandShadow,
                    spotColor = studentColors.brandShadow
                )
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .border(2.5.dp, studentColors.brandAccent, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (selectedAvatarUri.isNotEmpty()) {
                val context = LocalContext.current
                val avatarModel = remember(selectedAvatarUri) {
                    resolveAvatarModel(context, selectedAvatarUri)
                }
                AsyncImage(
                    model = avatarModel,
                    contentDescription = "Avatar",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Image(
                    painter = painterResource(R.drawable.ic_user_bg),
                    contentDescription = "Avatar",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(28.dp)
                .clip(CircleShape)
                .background(studentColors.brandAccent)
                .border(dimens.borderWidthM, MaterialTheme.colorScheme.surface, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.PhotoCamera,
                contentDescription = "Change photo",
                modifier = Modifier.size(15.dp),
                tint = Color.White
            )
        }
    }
}

@Composable
private fun AvatarSelectionDialog(
    selectedAvatarUri: String,
    onAvatarSelected: (String) -> Unit,
    onPickFromPhone: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val dimens = StudentTheme.dimens
    val avatarList = remember {
        listOf(
            R.drawable.ic_avt1, R.drawable.ic_avt2, R.drawable.ic_avt3, R.drawable.ic_avt4,
            R.drawable.ic_avt5, R.drawable.ic_avt6, R.drawable.ic_avt7, R.drawable.ic_avt8,
            R.drawable.ic_avt9, R.drawable.ic_avt10, R.drawable.ic_avt11, R.drawable.ic_avt12,
            R.drawable.ic_avt13, R.drawable.ic_avt14, R.drawable.ic_avt15, R.drawable.ic_avt16,
            R.drawable.ic_avt17, R.drawable.ic_avt18, R.drawable.ic_avt19, R.drawable.ic_avt20
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Chọn ảnh đại diện", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier.height(220.dp),
                    horizontalArrangement = Arrangement.spacedBy(dimens.spacingS),
                    verticalArrangement = Arrangement.spacedBy(dimens.spacingS)
                ) {
                    items(avatarList.size) { index ->
                        val avatarRes = avatarList[index]
                        val entryName = context.resources.getResourceEntryName(avatarRes)
                        val isSelected = selectedAvatarUri.endsWith("/$entryName")

                        Box(
                            modifier = Modifier
                                .size(dimens.avatarSizeXl)
                                .clip(CircleShape)
                                .clickable {
                                    val uri = "android.resource://${context.packageName}/drawable/$entryName"
                                    onAvatarSelected(uri)
                                }
                                .border(
                                    width = if (isSelected) 2.5.dp else dimens.borderWidthS,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outline
                                    },
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = avatarRes),
                                contentDescription = "Avatar ${index + 1}",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(dimens.spacingL))

                OutlinedButton(
                    onClick = onPickFromPhone,
                    modifier = Modifier.fillMaxWidth(),
                    shape = CircleShape,
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null)
                    Spacer(modifier = Modifier.width(dimens.spacingS))
                    Text("Chọn từ thiết bị", style = MaterialTheme.typography.labelLarge)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Đóng", fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun ImageSourceDialog(
    onCameraSelected: () -> Unit,
    onGallerySelected: () -> Unit,
    onDismiss: () -> Unit
) {
    ImageSourcePickerDialog(
        title = "Thay đổi ảnh đại diện",
        subtitle = "Chụp ảnh trực tiếp hoặc chọn ảnh có sẵn từ thiết bị",
        onCameraSelected = onCameraSelected,
        onGallerySelected = onGallerySelected,
        onDismiss = onDismiss
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomDatePickerDialog(
    onDismissRequest: () -> Unit,
    onDateSelected: (Long) -> Unit,
    initialDate: Long
) {
    val dimens = StudentTheme.dimens
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialDate)

    DatePickerDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            TextButton(
                onClick = {
                    datePickerState.selectedDateMillis?.let(onDateSelected)
                    onDismissRequest()
                }
            ) {
                Text("OK", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text("Hủy")
            }
        }
    ) {
        DatePicker(
            state = datePickerState,
            title = {
                Text(
                    text = "Chọn ngày sinh",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(start = dimens.spacing2xl, top = dimens.spacingL)
                )
            }
        )
    }
}

private fun createTempImageUri(context: Context): Uri? {
    return try {
        val imageDir = File(context.cacheDir, "images").apply { mkdirs() }
        val file = File.createTempFile("avatar_", ".jpg", imageDir)
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    } catch (e: Exception) {
        Log.e("AuthPersonalInfo", "Không thể tạo URI ảnh tạm", e)
        null
    }
}

private fun formatDate(millis: Long): String {
    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return sdf.format(Date(millis))
}

// ==================== PREVIEWS ====================

@Preview(showBackground = true, showSystemUi = true, name = "Personal Info - Light")
@Composable
private fun AuthPersonalInfoLightPreview() {
    StudentTheme(darkTheme = false) {
        AuthPersonalInfoContent(
            uiState = PersonalInfoUiState(
                fullName = "Nguyễn Minh Anh",
                username = "minhanh_k66",
                birthDate = 1041379200000L,
                gender = "Nữ",
                bio = "Tín đồ bún đậu & trà sữa quanh khu đại học"
            ),
            onAvatarClick = {},
            onFullNameChange = {},
            onUsernameChange = {},
            onDatePickerClick = {},
            onGenderSelected = {},
            onBioChange = {},
            onBackClick = {},
            onSubmitClick = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Personal Info - Validation Error (Dark)")
@Composable
private fun AuthPersonalInfoDarkErrorPreview() {
    StudentTheme(darkTheme = true) {
        AuthPersonalInfoContent(
            uiState = PersonalInfoUiState(
                fullName = "",
                username = "a",
                fullNameError = "Vui lòng nhập họ tên",
                usernameError = "Tên tài khoản phải từ 3 đến 30 ký tự",
                dobError = "Vui lòng chọn ngày sinh",
                genderError = "Vui lòng chọn giới tính"
            ),
            onAvatarClick = {},
            onFullNameChange = {},
            onUsernameChange = {},
            onDatePickerClick = {},
            onGenderSelected = {},
            onBioChange = {},
            onBackClick = {},
            onSubmitClick = {}
        )
    }
}