package com.example.studentfood.feature.community.video.create

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.asFlow
import coil.compose.AsyncImage
import com.example.studentfood.R
import com.example.studentfood.core.location.LocationHelper
import com.example.studentfood.core.media.video.VideoValidationHelper
import com.example.studentfood.core.utils.FileUtils
import com.example.studentfood.domain.model.community.Post
import com.example.studentfood.core.ui.theme.StudentBottomSheet
import com.example.studentfood.core.ui.theme.StudentPrimaryButton
import com.example.studentfood.core.ui.theme.StudentTextField
import com.example.studentfood.core.ui.theme.StudentTheme

/**
 * Pure Compose BottomSheet đăng Video Ngắn (Reels).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateVideoSheet(
    viewModel: CreateVideoViewModel,
    onDismiss: () -> Unit,
    onVideoCreated: (Post) -> Unit
) {
    val context = LocalContext.current

    val currentUser by remember(viewModel) { viewModel.currentUserLiveData.asFlow() }
        .collectAsState(initial = viewModel.currentUserLiveData.value)
    val selectedUri by remember(viewModel) { viewModel.selectedVideoUriLiveData.asFlow() }
        .collectAsState(initial = null)
    val videoInfo by remember(viewModel) { viewModel.videoInfoSummaryLiveData.asFlow() }
        .collectAsState(initial = null)
    val selectedLocation by remember(viewModel) { viewModel.selectedLocationLiveData.asFlow() }
        .collectAsState(initial = null)
    val isUploading by remember(viewModel) { viewModel.isUploadingLiveData.asFlow() }
        .collectAsState(initial = false)
    val toastMsg by remember(viewModel) { viewModel.toastMessageLiveData.asFlow() }
        .collectAsState(initial = null)
    val createdPost by remember(viewModel) { viewModel.videoCreatedLiveData.asFlow() }
        .collectAsState(initial = null)

    var caption by remember { mutableStateOf("") }
    var showLocationDialog by remember { mutableStateOf(false) }

    LaunchedEffect(toastMsg) {
        if (!toastMsg.isNullOrBlank()) {
            Toast.makeText(context, toastMsg, Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(createdPost) {
        val post = createdPost ?: return@LaunchedEffect
        onVideoCreated(post)
        onDismiss()
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            viewModel.fetchCurrentLocation(context)
        } else {
            Toast.makeText(context, "Cần quyền vị trí để gắn địa điểm", Toast.LENGTH_SHORT).show()
        }
    }

    val pickVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val uri = result.data?.data ?: return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
        val validation = VideoValidationHelper.validate(context, uri)
        if (!validation.isValid) {
            Toast.makeText(context, validation.errorMessage, Toast.LENGTH_LONG).show()
            return@rememberLauncherForActivityResult
        }
        val copied = FileUtils.copyUriToInternalStorage(
            context,
            uri,
            "videos",
            "vid_short_${System.currentTimeMillis()}.mp4"
        )
        viewModel.setVideoUri(copied ?: uri, validation.summaryInfo)
    }

    fun openVideoPicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "video/*"
        }
        pickVideoLauncher.launch(intent)
    }

    StudentBottomSheet(onDismissRequest = { if (isUploading != true) onDismiss() }) {
        CreateVideoSheetContent(
            userName = currentUser?.fullName?.takeIf { it.isNotBlank() } ?: "Sinh viên",
            userAvatar = currentUser?.avatarUrl,
            selectedUri = selectedUri,
            videoInfo = videoInfo,
            selectedLocation = selectedLocation,
            caption = caption,
            isUploading = isUploading == true,
            onCaptionChange = { caption = it },
            onPickVideoClick = ::openVideoPicker,
            onLocationClick = {
                if (selectedLocation.isNullOrBlank()) {
                    if (LocationHelper.hasLocationPermission(context)) {
                        viewModel.fetchCurrentLocation(context)
                    } else {
                        locationPermissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                } else {
                    showLocationDialog = true
                }
            },
            onSubmitClick = {
                viewModel.submitVideo(caption.trim(), context)
            }
        )
    }

    if (showLocationDialog) {
        AlertDialog(
            onDismissRequest = { showLocationDialog = false },
            title = { Text("Tùy chọn địa điểm") },
            text = { Text("Bạn muốn cập nhật vị trí GPS hiện tại hay xóa địa điểm đang gắn?") },
            confirmButton = {
                TextButton(onClick = {
                    showLocationDialog = false
                    if (LocationHelper.hasLocationPermission(context)) {
                        viewModel.fetchCurrentLocation(context)
                    } else {
                        locationPermissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                }) {
                    Text("Cập nhật GPS")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showLocationDialog = false
                    viewModel.setLocation("")
                }) {
                    Text("Xóa vị trí", color = MaterialTheme.colorScheme.error)
                }
            }
        )
    }
}

@Composable
internal fun CreateVideoSheetContent(
    userName: String,
    userAvatar: String?,
    selectedUri: Uri?,
    videoInfo: String?,
    selectedLocation: String?,
    caption: String,
    isUploading: Boolean,
    onCaptionChange: (String) -> Unit,
    onPickVideoClick: () -> Unit,
    onLocationClick: () -> Unit,
    onSubmitClick: () -> Unit
) {
    val dimens = StudentTheme.dimens
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Đăng Video Ngắn (Reels)",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(dimens.spacingM))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = userAvatar?.takeIf { it.isNotBlank() } ?: R.drawable.ic_user_bg,
                contentDescription = userName,
                placeholder = painterResource(R.drawable.ic_user_bg),
                error = painterResource(R.drawable.ic_user_bg),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
            Spacer(modifier = Modifier.width(dimens.spacingS))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = userName,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                    modifier = Modifier
                        .padding(top = 3.dp)
                        .clickable(enabled = !isUploading, onClick = onLocationClick)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_location),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = selectedLocation?.takeIf { it.isNotBlank() } ?: "Thêm vị trí quán",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(dimens.spacingM))

        // Khung chọn / xem trước video
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
                .clip(RoundedCornerShape(dimens.radiusL))
                .clickable(enabled = !isUploading, onClick = onPickVideoClick),
            shape = RoundedCornerShape(dimens.radiusL),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant)
        ) {
            if (selectedUri == null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(dimens.spacingL),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VideoLibrary,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(dimens.spacingS))
                    Text(
                        text = "Chạm để chọn video từ thiết bị",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Định dạng MP4 • Tỷ lệ dọc 9:16 tốt nhất • Tối đa 60 giây",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    AsyncImage(
                        model = selectedUri,
                        contentDescription = "Video đã chọn",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.28f))
                    )
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(44.dp)
                    )
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.6f),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "Đổi video",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    if (!videoInfo.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(dimens.radiusS),
                            color = Color.Black.copy(alpha = 0.6f),
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(10.dp)
                        ) {
                            Text(
                                text = videoInfo,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(dimens.spacingM))

        StudentTextField(
            value = caption,
            onValueChange = onCaptionChange,
            label = "Thêm mô tả cho video... #monngon #review",
            enabled = !isUploading,
            singleLine = false,
            maxLines = 4
        )

        Spacer(modifier = Modifier.height(dimens.spacingL))

        StudentPrimaryButton(
            text = if (isUploading) "Đang tối ưu & tải video..." else "Đăng Video Ngắn Ngay",
            onClick = onSubmitClick,
            enabled = selectedUri != null,
            isLoading = isUploading
        )
    }
}

// ==================== PREVIEWS ====================

@Preview(showBackground = true, name = "Create Video Sheet - Light")
@Composable
private fun CreateVideoSheetLightPreview() {
    StudentTheme(darkTheme = false) {
        Surface(color = StudentTheme.colors.bottomSheet) {
            Box(modifier = Modifier.padding(20.dp)) {
                CreateVideoSheetContent(
                    userName = "Thanh Thảo",
                    userAvatar = null,
                    selectedUri = null,
                    videoInfo = null,
                    selectedLocation = "Cầu Giấy, Hà Nội",
                    caption = "Review quán bún đậu 30k siêu đỉnh #review",
                    isUploading = false,
                    onCaptionChange = {},
                    onPickVideoClick = {},
                    onLocationClick = {},
                    onSubmitClick = {}
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Create Video Sheet - Dark")
@Composable
private fun CreateVideoSheetDarkPreview() {
    StudentTheme(darkTheme = true) {
        Surface(color = StudentTheme.colors.bottomSheet) {
            Box(modifier = Modifier.padding(20.dp)) {
                CreateVideoSheetContent(
                    userName = "Minh Anh",
                    userAvatar = null,
                    selectedUri = null,
                    videoInfo = null,
                    selectedLocation = null,
                    caption = "",
                    isUploading = false,
                    onCaptionChange = {},
                    onPickVideoClick = {},
                    onLocationClick = {},
                    onSubmitClick = {}
                )
            }
        }
    }
}
