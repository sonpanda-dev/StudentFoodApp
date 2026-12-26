package com.example.studentfood.feature.profile.info

import android.Manifest
import android.app.DatePickerDialog
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Environment
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.asFlow
import com.example.studentfood.domain.model.user.User
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun EditProfileRoute(
    viewModel: EditProfileViewModel,
    initialUser: User?,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }

    val currentUser by remember(viewModel) { viewModel.getCurrentUser().asFlow() }
        .collectAsState(initial = viewModel.getCurrentUser().value)
    val isLoading by remember(viewModel) { viewModel.getLoading().asFlow() }
        .collectAsState(initial = false)
    val updateResult by remember(viewModel) { viewModel.getUpdateResult().asFlow() }
        .collectAsState(initial = null)

    var formState by remember { mutableStateOf(EditProfileFormState()) }
    var initializedForUserId by remember { mutableStateOf<String?>(null) }

    var showAvatarSheet by remember { mutableStateOf(false) }
    var showPhotoSourceDialog by remember { mutableStateOf(false) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    LaunchedEffect(initialUser) {
        viewModel.loadUser(initialUser)
        if (viewModel.getCurrentUser().value == null && initialUser == null) {
            Toast.makeText(
                context,
                "Bạn cần đăng nhập để cập nhật hồ sơ",
                Toast.LENGTH_SHORT
            ).show()
            onNavigateBack()
        }
    }

    // Populate form once user is loaded
    LaunchedEffect(currentUser) {
        val u = currentUser ?: return@LaunchedEffect
        if (initializedForUserId == u.userId) return@LaunchedEffect
        initializedForUserId = u.userId

        val resolvedUniversity = u.universityName?.takeIf { it.isNotBlank() }
            ?: u.universityShortName?.takeIf { it.isNotBlank() }
            ?: u.studentProfile?.university?.takeIf { it.isNotBlank() }
        val showUniv = u.role == User.Role.STUDENT || !resolvedUniversity.isNullOrBlank()
        val showBiz = !showUniv && u.role == User.Role.OWNER
        val birthDisplay = if (u.birthDate > 0L) dateFormat.format(Date(u.birthDate)) else ""

        formState = EditProfileFormState(
            avatarUrl = u.avatarUrl,
            fullName = u.fullName.orEmpty(),
            username = u.username.orEmpty(),
            email = u.email.orEmpty(),
            gender = u.gender.orEmpty(),
            birthDateMillis = u.birthDate,
            birthDateDisplay = birthDisplay,
            bio = u.bio.orEmpty(),
            showUniversityField = showUniv,
            universityName = resolvedUniversity ?: "Chưa cập nhật trường",
            showBusinessLicenseField = showBiz,
            businessLicense = u.ownerProfile?.businessLicense.orEmpty()
        )
    }

    LaunchedEffect(updateResult) {
        val result = updateResult ?: return@LaunchedEffect
        val message = result.getMessage()
        if (!message.isNullOrBlank()) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
        viewModel.consumeUpdateResult()
        if (result.isSuccess()) {
            onNavigateBack()
        }
    }

    // Photo gallery picker (Photo Picker API — works without storage permissions on Android 13+)
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            formState = formState.copy(avatarUrl = uri.toString())
        }
    }

    // Camera capture
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && pendingCameraUri != null) {
            formState = formState.copy(avatarUrl = pendingCameraUri.toString())
        }
    }

    fun launchCamera() {
        try {
            val dir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
            val photoFile = File(dir, "IMG_${System.currentTimeMillis()}.jpg")
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                photoFile
            )
            pendingCameraUri = uri
            cameraLauncher.launch(uri)
        } catch (e: Exception) {
            Toast.makeText(context, "Không thể mở camera: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchCamera()
        } else {
            Toast.makeText(context, "Cần quyền Camera để chụp ảnh", Toast.LENGTH_SHORT).show()
        }
    }

    EditProfileScreen(
        uiState = formState.copy(isLoading = isLoading == true),
        onBackClick = onNavigateBack,
        onAvatarClick = { showAvatarSheet = true },
        onFullNameChange = { formState = formState.copy(fullName = it, fullNameError = null) },
        onUsernameChange = { formState = formState.copy(username = it) },
        onGenderChange = { formState = formState.copy(gender = it) },
        onBirthDateClick = {
            val cal = Calendar.getInstance()
            if (formState.birthDateMillis > 0L) {
                cal.timeInMillis = formState.birthDateMillis
            }
            DatePickerDialog(
                context,
                { _, year, month, dayOfMonth ->
                    val picked = Calendar.getInstance().apply {
                        set(year, month, dayOfMonth, 0, 0, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                    val ts = picked.timeInMillis
                    formState = formState.copy(
                        birthDateMillis = ts,
                        birthDateDisplay = dateFormat.format(Date(ts))
                    )
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            ).show()
        },
        onBioChange = { formState = formState.copy(bio = it) },
        onBusinessLicenseChange = { formState = formState.copy(businessLicense = it) },
        onConfirmClick = {
            val trimmedName = formState.fullName.trim()
            if (trimmedName.isEmpty()) {
                formState = formState.copy(fullNameError = "Vui lòng nhập họ tên")
                return@EditProfileScreen
            }
            viewModel.updateProfile(
                fullName = trimmedName,
                username = formState.username.trim(),
                avatarUri = formState.avatarUrl,
                bio = formState.bio.trim(),
                gender = formState.gender.trim(),
                birthDate = formState.birthDateMillis,
                university = if (formState.showUniversityField) formState.universityName else null,
                businessLicense = if (formState.showBusinessLicenseField) formState.businessLicense.trim() else null
            )
        }
    )

    if (showAvatarSheet) {
        val currentPreset = remember(formState.avatarUrl) {
            val url = formState.avatarUrl ?: return@remember null
            PRESET_AVATARS.firstOrNull { resId ->
                val entryName = context.resources.getResourceEntryName(resId)
                url.endsWith("/$entryName") || url.endsWith("/$resId")
            }
        }
        AvatarPickerSheet(
            initialSelectedResId = currentPreset,
            onConfirmPreset = { resId ->
                val entryName = context.resources.getResourceEntryName(resId)
                val uriStr = "android.resource://${context.packageName}/drawable/$entryName"
                formState = formState.copy(avatarUrl = uriStr)
            },
            onPickFromPhoneClick = {
                showAvatarSheet = false
                showPhotoSourceDialog = true
            },
            onDismiss = { showAvatarSheet = false }
        )
    }

    if (showPhotoSourceDialog) {
        com.example.studentfood.core.ui.components.ImageSourcePickerDialog(
            title = "Thay đổi ảnh đại diện",
            subtitle = "Chụp ảnh trực tiếp hoặc chọn ảnh có sẵn từ thiết bị",
            onCameraSelected = {
                showPhotoSourceDialog = false
                if (ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.CAMERA
                    ) == PackageManager.PERMISSION_GRANTED
                ) {
                    launchCamera()
                } else {
                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                }
            },
            onGallerySelected = {
                showPhotoSourceDialog = false
                galleryLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onDismiss = { showPhotoSourceDialog = false }
        )
    }
}
