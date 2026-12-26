package com.example.studentfood.feature.community.feed.create

import android.Manifest
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Videocam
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.asFlow
import coil.compose.AsyncImage
import com.example.studentfood.R
import com.example.studentfood.core.location.LocationHelper
import com.example.studentfood.core.media.video.VideoValidationHelper
import com.example.studentfood.core.utils.FileUtils
import com.example.studentfood.domain.model.common.Image
import com.example.studentfood.domain.model.community.Post
import com.example.studentfood.core.ui.theme.StudentBottomSheet
import com.example.studentfood.core.ui.theme.StudentPrimaryButton
import com.example.studentfood.core.ui.theme.StudentTextField
import com.example.studentfood.core.ui.theme.StudentTheme

/**
 * Pure Compose BottomSheet tạo / chỉnh sửa bài viết cộng đồng.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostSheet(
    viewModel: CreatePostViewModel,
    targetUniversityId: String? = null,
    targetUniversityName: String? = null,
    targetUniversityShortName: String? = null,
    postToEdit: Post? = null,
    onDismiss: () -> Unit,
    onPostCreated: (Post) -> Unit
) {
    val context = LocalContext.current

    val currentUser by remember(viewModel) { viewModel.getCurrentUserLiveData().asFlow() }
        .collectAsState(initial = viewModel.getCurrentUserLiveData().value)
    val mediaPreviewRaw by remember(viewModel) { viewModel.getSelectedMediaPreviewLiveData().asFlow() }
        .collectAsState(initial = emptyList())
    val selectedLocation by remember(viewModel) { viewModel.getSelectedLocationLiveData().asFlow() }
        .collectAsState(initial = null)
    val isPosting by remember(viewModel) { viewModel.getIsPostingLiveData().asFlow() }
        .collectAsState(initial = false)
    val toastMsg by remember(viewModel) { viewModel.getToastMessageLiveData().asFlow() }
        .collectAsState(initial = null)
    val createdPost by remember(viewModel) { viewModel.getPostCreatedLiveData().asFlow() }
        .collectAsState(initial = null)

    var titleText by remember(postToEdit?.postId) { mutableStateOf(postToEdit?.title.orEmpty()) }
    var contentText by remember(postToEdit?.postId) { mutableStateOf(postToEdit?.content.orEmpty()) }
    var showLocationDialog by remember { mutableStateOf(false) }

    LaunchedEffect(targetUniversityId, targetUniversityName, targetUniversityShortName, postToEdit) {
        viewModel.refreshCurrentUser()
        if (postToEdit != null) {
            viewModel.setEditPost(postToEdit)
        } else {
            viewModel.resetForCreate()
            if (!targetUniversityId.isNullOrBlank()) {
                viewModel.setTargetUniversity(
                    targetUniversityId,
                    targetUniversityName,
                    targetUniversityShortName
                )
            } else {
                viewModel.setTargetUniversity(null, null, null)
            }
        }
    }

    LaunchedEffect(toastMsg) {
        if (!toastMsg.isNullOrBlank()) {
            Toast.makeText(context, toastMsg, Toast.LENGTH_SHORT).show()
            viewModel.consumeToastMessage()
        }
    }

    LaunchedEffect(createdPost) {
        val post = createdPost ?: return@LaunchedEffect
        viewModel.consumePostCreated()
        onPostCreated(post)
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

    val pickImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val uri = result.data?.data ?: return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
        val copied = FileUtils.copyUriToInternalStorage(
            context,
            uri,
            "post_images",
            "img_${System.currentTimeMillis()}.jpg"
        )
        viewModel.addSelectedMedia(copied ?: uri, false)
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
            "vid_${System.currentTimeMillis()}.mp4"
        )
        viewModel.addSelectedMedia(copied ?: uri, true)
    }

    val headerTitle = when {
        postToEdit != null -> "Chỉnh sửa bài viết"
        !targetUniversityShortName.isNullOrBlank() -> "Đăng bài • $targetUniversityShortName"
        !targetUniversityName.isNullOrBlank() -> "Đăng bài • $targetUniversityName"
        else -> "Tạo bài viết mới"
    }

    StudentBottomSheet(onDismissRequest = { if (isPosting != true) onDismiss() }) {
        CreatePostSheetContent(
            headerTitle = headerTitle,
            userName = currentUser?.fullName?.takeIf { it.isNotBlank() } ?: "Sinh viên",
            userAvatar = currentUser?.avatarUrl,
            selectedLocation = selectedLocation,
            title = titleText,
            content = contentText,
            mediaPreview = mediaPreviewRaw?.filterNotNull().orEmpty(),
            isEditMode = postToEdit != null,
            isPosting = isPosting == true,
            onTitleChange = { titleText = it },
            onContentChange = { contentText = it },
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
            onAddPhotoClick = {
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "image/*"
                }
                pickImageLauncher.launch(intent)
            },
            onAddVideoClick = {
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "video/*"
                }
                pickVideoLauncher.launch(intent)
            },
            onRemoveMediaAt = viewModel::removeImageAt,
            onSubmitClick = {
                viewModel.submitPost(titleText.trim(), contentText.trim())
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
internal fun CreatePostSheetContent(
    headerTitle: String,
    userName: String,
    userAvatar: String?,
    selectedLocation: String?,
    title: String,
    content: String,
    mediaPreview: List<Image>,
    isEditMode: Boolean,
    isPosting: Boolean,
    onTitleChange: (String) -> Unit,
    onContentChange: (String) -> Unit,
    onLocationClick: () -> Unit,
    onAddPhotoClick: () -> Unit,
    onAddVideoClick: () -> Unit,
    onRemoveMediaAt: (Int) -> Unit,
    onSubmitClick: () -> Unit
) {
    val dimens = StudentTheme.dimens
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = headerTitle,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(dimens.spacingM))

        // Tác giả + nút chọn địa điểm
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
                        .clickable(enabled = !isPosting, onClick = onLocationClick)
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
                            text = selectedLocation?.takeIf { it.isNotBlank() } ?: "Thêm vị trí",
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

        StudentTextField(
            value = title,
            onValueChange = onTitleChange,
            label = "Tiêu đề ngắn (tùy chọn)",
            enabled = !isPosting
        )

        Spacer(modifier = Modifier.height(dimens.spacingS))

        StudentTextField(
            value = content,
            onValueChange = onContentChange,
            label = "Bạn muốn chia sẻ điều gì hôm nay?",
            enabled = !isPosting,
            singleLine = false,
            maxLines = 5
        )

        if (mediaPreview.isNotEmpty()) {
            Spacer(modifier = Modifier.height(dimens.spacingM))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(dimens.spacingS),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                itemsIndexed(mediaPreview) { idx, item ->
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(RoundedCornerShape(dimens.radiusM))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        AsyncImage(
                            model = item.getImageValue(),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (item.isVideo) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .size(28.dp)
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.65f),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                                .size(22.dp)
                                .clickable(enabled = !isPosting) { onRemoveMediaAt(idx) }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Xóa media",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(dimens.spacingM))

        // Thanh thêm ảnh / video
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)
        ) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clickable(enabled = !isPosting, onClick = onAddPhotoClick),
                shape = RoundedCornerShape(dimens.radiusM),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PhotoLibrary,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Thêm ảnh",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clickable(enabled = !isPosting, onClick = onAddVideoClick),
                shape = RoundedCornerShape(dimens.radiusM),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Videocam,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Thêm video",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(dimens.spacingL))

        StudentPrimaryButton(
            text = if (isEditMode) "Cập nhật bài viết" else "Đăng bài viết",
            onClick = onSubmitClick,
            enabled = content.isNotBlank() || mediaPreview.isNotEmpty(),
            isLoading = isPosting
        )
    }
}

// ==================== PREVIEWS ====================

@Preview(showBackground = true, name = "Create Post Sheet - Light")
@Composable
private fun CreatePostSheetLightPreview() {
    StudentTheme(darkTheme = false) {
        Surface(color = StudentTheme.colors.bottomSheet) {
            Box(modifier = Modifier.padding(20.dp)) {
                CreatePostSheetContent(
                    headerTitle = "Tạo bài viết mới",
                    userName = "Hùng Anh",
                    userAvatar = null,
                    selectedLocation = "Cầu Giấy, Hà Nội",
                    title = "Quán cơm sinh viên ngon bổ rẻ",
                    content = "Hôm nay đi ăn thử cơm niêu cổng sau UTC thấy siêu ổn!",
                    mediaPreview = emptyList(),
                    isEditMode = false,
                    isPosting = false,
                    onTitleChange = {},
                    onContentChange = {},
                    onLocationClick = {},
                    onAddPhotoClick = {},
                    onAddVideoClick = {},
                    onRemoveMediaAt = {},
                    onSubmitClick = {}
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Create Post Sheet - Dark")
@Composable
private fun CreatePostSheetDarkPreview() {
    StudentTheme(darkTheme = true) {
        Surface(color = StudentTheme.colors.bottomSheet) {
            Box(modifier = Modifier.padding(20.dp)) {
                CreatePostSheetContent(
                    headerTitle = "Chỉnh sửa bài viết",
                    userName = "Minh Anh",
                    userAvatar = null,
                    selectedLocation = null,
                    title = "",
                    content = "",
                    mediaPreview = emptyList(),
                    isEditMode = true,
                    isPosting = false,
                    onTitleChange = {},
                    onContentChange = {},
                    onLocationClick = {},
                    onAddPhotoClick = {},
                    onAddVideoClick = {},
                    onRemoveMediaAt = {},
                    onSubmitClick = {}
                )
            }
        }
    }
}
