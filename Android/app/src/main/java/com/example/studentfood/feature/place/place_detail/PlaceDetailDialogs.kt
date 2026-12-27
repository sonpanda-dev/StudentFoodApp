package com.example.studentfood.feature.place.place_detail

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.studentfood.R
import com.example.studentfood.core.media.image.ExifLocationExtractor
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.domain.model.place.PlaceContribution
import com.example.studentfood.domain.model.place.PlaceHighlight
import com.example.studentfood.feature.community.video.ReelMediaPlayerSurface
import com.example.studentfood.core.ui.theme.StudentBottomSheet
import com.example.studentfood.core.ui.theme.StudentOutlinedSmallButton
import com.example.studentfood.core.ui.theme.StudentPrimaryButton
import com.example.studentfood.core.ui.theme.StudentTextField
import com.example.studentfood.core.ui.theme.StudentTheme
import java.util.Locale

private val POPULAR_MENU_CATEGORIES = listOf(
    "Cơm",
    "Món Nước",
    "Bún / Phở / Mì",
    "Đồ Uống",
    "Ăn Vặt",
    "Tráng Miệng",
    "Món Thêm",
    "Combo"
)

private val IMAGE_REPORT_REASONS = listOf(
    "Ảnh không chính xác",
    "Ảnh chất lượng kém",
    "Ảnh không liên quan",
    "Ảnh vi phạm",
    "Khác"
)

// ==================== 1. BANNER FULLSCREEN PREVIEW ====================

@Composable
fun BannerPreviewDialog(
    imageUrls: List<String>,
    initialIndex: Int,
    onDismiss: (finalPage: Int) -> Unit,
    onReportImage: (reason: String) -> Unit
) {
    if (imageUrls.isEmpty()) return
    val safeStart = initialIndex.coerceIn(0, imageUrls.lastIndex)
    val pagerState = rememberPagerState(initialPage = safeStart) { imageUrls.size }
    var showReportDialog by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = { onDismiss(pagerState.currentPage) },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.94f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { onDismiss(pagerState.currentPage) }
                )
        ) {
            // Top bar: counter + report + close
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 12.dp)
                    .align(Alignment.TopCenter),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = "${pagerState.currentPage + 1} / ${imageUrls.size}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = { showReportDialog = true },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Flag,
                            contentDescription = "Báo cáo ảnh",
                            tint = Color.White
                        )
                    }
                    IconButton(
                        onClick = { onDismiss(pagerState.currentPage) },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Đóng",
                            tint = Color.White
                        )
                    }
                }
            }

            // Center Pager
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center)
            ) { page ->
                AsyncImage(
                    model = imageUrls[page],
                    contentDescription = "Ảnh ${page + 1}",
                    placeholder = painterResource(R.drawable.ic_placeholder),
                    error = painterResource(R.drawable.ic_placeholder),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 240.dp, max = 520.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        )
                )
            }

            // Bottom page indicator dots
            if (imageUrls.size > 1) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 36.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(imageUrls.size.coerceAtMost(12)) { idx ->
                        val active = idx == pagerState.currentPage
                        Box(
                            modifier = Modifier
                                .size(if (active) 8.dp else 6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) Color.White else Color.White.copy(alpha = 0.4f)
                                )
                        )
                    }
                }
            }
        }
    }

    if (showReportDialog) {
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            title = { Text("Báo cáo ảnh") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    IMAGE_REPORT_REASONS.forEach { reason ->
                        Surface(
                            onClick = {
                                showReportDialog = false
                                onReportImage(reason)
                                onDismiss(pagerState.currentPage)
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = Color.Transparent,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = reason,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }) {
                    Text("Hủy")
                }
            }
        )
    }
}

// ==================== 2. FULL DESCRIPTION SHEET ====================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaceDescriptionSheet(
    description: String?,
    imageUrls: List<String>,
    onImageClick: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val dimens = StudentTheme.dimens
    StudentBottomSheet(onDismissRequest = onDismiss) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Giới thiệu chi tiết",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Đóng",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant,
            modifier = Modifier.padding(vertical = dimens.spacingS)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(dimens.spacingM)
        ) {
            if (description.isNullOrBlank() && imageUrls.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = dimens.spacing2xl),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_place),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(dimens.spacingS))
                    Text(
                        text = "Chưa có thông tin giới thiệu cho địa điểm này",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                if (!description.isNullOrBlank()) {
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                if (imageUrls.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(dimens.spacingXs)) {
                        imageUrls.chunked(2).forEach { rowUrls ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(dimens.spacingXs)
                            ) {
                                rowUrls.forEach { url ->
                                    AsyncImage(
                                        model = url,
                                        contentDescription = null,
                                        placeholder = painterResource(R.drawable.ic_placeholder),
                                        error = painterResource(R.drawable.ic_placeholder),
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1.35f)
                                            .clip(RoundedCornerShape(dimens.radiusM))
                                            .background(MaterialTheme.colorScheme.surfaceVariant)
                                            .clickable { onImageClick(url) }
                                    )
                                }
                                if (rowUrls.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==================== 3. HIGHLIGHT REEL VIEWER (COMMUNITY VIDEO STYLE) ====================

internal fun isHighlightVideoUrl(url: String?): Boolean {
    if (url.isNullOrBlank()) return false
    val lower = url.lowercase(Locale.ROOT)
    if (lower.contains("/video/upload/")) return true
    val clean = lower.substringBefore('?')
    return clean.endsWith(".mp4") ||
        clean.endsWith(".webm") ||
        clean.endsWith(".mov") ||
        clean.endsWith(".m4v") ||
        clean.endsWith(".ogg")
}

internal fun resolveHighlightThumbnailUrl(url: String?): String? {
    if (url.isNullOrBlank()) return null
    val trimmed = url.trim()
    if (!isHighlightVideoUrl(trimmed)) return trimmed
    // Cloudinary video URL -> instant JPEG thumbnail frame (so_0 = first frame)
    if (trimmed.contains("res.cloudinary.com") && trimmed.contains("/video/upload/")) {
        val base = trimmed.substringBefore('?')
        val withTransform = base.replace("/video/upload/", "/video/upload/so_0,w_480,c_fill/")
        val dotIdx = withTransform.lastIndexOf('.')
        return if (dotIdx > withTransform.lastIndexOf('/')) {
            withTransform.substring(0, dotIdx) + ".jpg"
        } else {
            "$withTransform.jpg"
        }
    }
    return null
}

@Composable
fun HighlightReelViewerDialog(
    highlights: List<PlaceHighlight>,
    initialIndex: Int,
    placeName: String,
    placeAvatarUrl: String? = null,
    isOwner: Boolean,
    onEdit: (PlaceHighlight) -> Unit,
    onDelete: (PlaceHighlight) -> Unit,
    onDismiss: () -> Unit
) {
    if (highlights.isEmpty()) {
        onDismiss()
        return
    }
    val safeInitial = initialIndex.coerceIn(0, highlights.lastIndex)
    val pagerState = rememberPagerState(initialPage = safeInitial, pageCount = { highlights.size })
    var deleteTarget by remember { mutableStateOf<PlaceHighlight?>(null) }

    BackHandler(onBack = onDismiss)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
            VerticalPager(
                state = pagerState,
                beyondViewportPageCount = 1,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val item = highlights[page]
                val isCurrentPage = pagerState.currentPage == page
                val mediaUrl = item.coverImageUrl?.trim().orEmpty()
                val isVideo = isHighlightVideoUrl(mediaUrl)

                var isUserPaused by remember(item.id, isCurrentPage) { mutableStateOf(false) }
                var isBuffering by remember(item.id) { mutableStateOf(isVideo) }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                        .pointerInput(item.id, isVideo) {
                            detectTapGestures(
                                onTap = {
                                    if (isVideo) isUserPaused = !isUserPaused
                                }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (isVideo && mediaUrl.isNotBlank()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            ReelMediaPlayerSurface(
                                videoUrl = mediaUrl,
                                shouldPlay = isCurrentPage && !isUserPaused,
                                onBufferingChange = { isBuffering = it }
                            )
                        }
                    } else if (mediaUrl.isNotBlank()) {
                        AsyncImage(
                            model = mediaUrl,
                            contentDescription = item.title,
                            placeholder = painterResource(R.drawable.ic_placeholder),
                            error = painterResource(R.drawable.ic_placeholder),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .align(Alignment.Center)
                        )
                    }

                    // Bottom gradient scrim for caption legibility
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.88f))
                                )
                            )
                    )

                    // Top subtle scrim
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .align(Alignment.TopCenter)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Black.copy(alpha = 0.6f), Color.Transparent)
                                )
                            )
                    )

                    if (isVideo && isBuffering) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(38.dp)
                        )
                    }

                    AnimatedVisibility(
                        visible = isVideo && isUserPaused && !isBuffering,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier.align(Alignment.Center)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.55f),
                            modifier = Modifier.size(68.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = "Phát tiếp",
                                    tint = Color.White,
                                    modifier = Modifier.size(40.dp)
                                )
                            }
                        }
                    }

                    // Bottom TikTok/Community caption overlay (avatar + tên nhà hàng + tiêu đề + nội dung)
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(start = 16.dp, end = 16.dp, bottom = 24.dp, top = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (placeName.isNotBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.9f)),
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    if (!placeAvatarUrl.isNullOrBlank()) {
                                        AsyncImage(
                                            model = placeAvatarUrl,
                                            contentDescription = placeName,
                                            placeholder = painterResource(R.drawable.ic_place),
                                            error = painterResource(R.drawable.ic_place),
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                painter = painterResource(R.drawable.ic_place),
                                                contentDescription = placeName,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = placeName,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (!item.title.isNullOrBlank()) {
                            Text(
                                text = item.title.orEmpty(),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (!item.content.isNullOrBlank()) {
                            Text(
                                text = item.content.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.92f),
                                maxLines = 5,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Top overlay toolbar (Close + Counter + Owner Edit/Delete)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.52f)
                ) {
                    Text(
                        text = "Tin nổi bật  ${pagerState.currentPage + 1}/${highlights.size}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (isOwner) {
                        val currentItem = highlights.getOrNull(pagerState.currentPage)
                        if (currentItem != null) {
                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.55f),
                                modifier = Modifier.size(40.dp)
                            ) {
                                IconButton(onClick = {
                                    onDismiss()
                                    onEdit(currentItem)
                                }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = "Chỉnh sửa",
                                        tint = Color.White,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.55f),
                                modifier = Modifier.size(40.dp)
                            ) {
                                IconButton(onClick = { deleteTarget = currentItem }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Delete,
                                        contentDescription = "Xóa",
                                        tint = Color.White,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.55f),
                        modifier = Modifier.size(40.dp)
                    ) {
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Đóng",
                                tint = Color.White
                            )
                        }
                    }
                }
            }
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Xóa tin nổi bật") },
            text = { Text("Bạn có chắc muốn xóa tin nổi bật \"${target.title.orEmpty()}\" không?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        deleteTarget = null
                        onDelete(target)
                        onDismiss()
                    }
                ) {
                    Text("Xóa", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text("Hủy")
                }
            }
        )
    }
}

// ==================== 3b. HIGHLIGHT DETAIL SHEET (LEGACY) ====================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HighlightDetailSheet(
    highlight: PlaceHighlight,
    isOwner: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val dimens = StudentTheme.dimens
    var showDeleteConfirm by remember { mutableStateOf(false) }

    StudentBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(dimens.spacingM)
        ) {
            val cover = highlight.coverImageUrl
            if (!cover.isNullOrBlank()) {
                AsyncImage(
                    model = cover,
                    contentDescription = highlight.title,
                    placeholder = painterResource(R.drawable.ic_placeholder),
                    error = painterResource(R.drawable.ic_placeholder),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(dimens.radiusL))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
            }

            Text(
                text = highlight.title.orEmpty(),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            if (!highlight.content.isNullOrBlank()) {
                Text(
                    text = highlight.content.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (isOwner) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)
                ) {
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onEdit()
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(dimens.radiusM)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Chỉnh sửa")
                    }
                    Button(
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(dimens.radiusM),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Xóa")
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Xóa tin nổi bật?") },
            text = { Text("Tin này sẽ bị xóa vĩnh viễn.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDismiss()
                        onDelete()
                    }
                ) {
                    Text("Xóa", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Hủy")
                }
            }
        )
    }
}

// ==================== 4. HIGHLIGHT EDIT / CREATE SHEET ====================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HighlightEditSheet(
    initialHighlight: PlaceHighlight?,
    isSaving: Boolean,
    onSave: (highlight: PlaceHighlight, newCoverUri: Uri?) -> Unit,
    onDismiss: () -> Unit
) {
    val dimens = StudentTheme.dimens
    var title by remember(initialHighlight) { mutableStateOf(initialHighlight?.title.orEmpty()) }
    var content by remember(initialHighlight) { mutableStateOf(initialHighlight?.content.orEmpty()) }
    var titleError by remember { mutableStateOf<String?>(null) }
    var pickedCoverUri by remember(initialHighlight) { mutableStateOf<Uri?>(null) }
    var existingCoverUrl by remember(initialHighlight) {
        mutableStateOf(initialHighlight?.coverImageUrl?.takeIf { it.isNotBlank() })
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedCoverUri = uri
            existingCoverUrl = null
        }
    }

    val previewModel: Any? = pickedCoverUri ?: existingCoverUrl

    StudentBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(dimens.spacingM)
        ) {
            Text(
                text = if (initialHighlight == null) "Thêm tin nổi bật" else "Chỉnh sửa tin nổi bật",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            StudentTextField(
                value = title,
                onValueChange = {
                    title = it
                    titleError = null
                },
                label = "Tiêu đề tin nổi bật *",
                errorText = titleError,
                singleLine = true
            )

            StudentTextField(
                value = content,
                onValueChange = { content = it },
                label = "Nội dung chi tiết",
                singleLine = false,
                maxLines = 5
            )

            // Media section (ảnh hoặc video 9:16 giống Web Owner)
            val context = androidx.compose.ui.platform.LocalContext.current
            val isPickedVideo = remember(pickedCoverUri, existingCoverUrl) {
                if (pickedCoverUri != null) {
                    context.contentResolver.getType(pickedCoverUri!!)?.startsWith("video/") == true
                } else {
                    isHighlightVideoUrl(existingCoverUrl)
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(dimens.spacingS)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = when {
                            previewModel != null && isPickedVideo -> "Đã chọn 1 video ngắn"
                            previewModel != null -> "Đã chọn 1 ảnh bìa"
                            else -> "Ảnh / Video dọc (không bắt buộc)"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    StudentOutlinedSmallButton(
                        text = if (previewModel != null) "Đổi media" else "Chọn ảnh / video",
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                            )
                        }
                    )
                }

                if (previewModel != null) {
                    Box(
                        modifier = Modifier
                            .size(width = 96.dp, height = 148.dp)
                            .clip(RoundedCornerShape(dimens.radiusM))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        val thumbModel: Any? = if (pickedCoverUri == null && isPickedVideo) {
                            existingCoverUrl
                                ?.replace("/video/upload/", "/video/upload/so_0,f_jpg,w_400/")
                                ?.replace(Regex("\\.(mp4|mov|webm|m4v)(\\?.*)?$", RegexOption.IGNORE_CASE), ".jpg$2")
                                ?: existingCoverUrl
                        } else {
                            previewModel
                        }
                        AsyncImage(
                            model = thumbModel,
                            contentDescription = "Media tin nổi bật",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (isPickedVideo) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color.Black.copy(alpha = 0.65f),
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(6.dp)
                            ) {
                                Text(
                                    text = "VIDEO",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                pickedCoverUri = null
                                existingCoverUrl = null
                            },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.6f))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Xóa ảnh",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            StudentPrimaryButton(
                text = "Lưu tin nổi bật",
                isLoading = isSaving,
                onClick = {
                    val trimmedTitle = title.trim()
                    if (trimmedTitle.isEmpty()) {
                        titleError = "Vui lòng nhập tiêu đề"
                        return@StudentPrimaryButton
                    }
                    val target = initialHighlight ?: PlaceHighlight()
                    target.title = trimmedTitle
                    target.content = content.trim()
                    if (pickedCoverUri == null && existingCoverUrl == null) {
                        target.coverImageUrl = null
                    }
                    onSave(target, pickedCoverUri)
                }
            )
        }
    }
}

// ==================== 5. CONTRIBUTE IMAGE SHEET ====================

data class GpsVerificationUi(
    val message: String,
    val statusLevel: Int, // 0 = valid/green, 1 = warning/amber, 2 = error/red
    val photoLat: Double?,
    val photoLon: Double?,
    val distanceMeters: Double?,
    val isVerified: Boolean
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ContributeImageSheet(
    place: Place,
    isSubmitting: Boolean,
    onSubmit: (
        imageUri: Uri,
        category: PlaceContribution.ImageCategory,
        description: String,
        gps: GpsVerificationUi?
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val dimens = StudentTheme.dimens

    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var selectedCategory by remember { mutableStateOf(PlaceContribution.ImageCategory.FOOD) }
    var description by remember { mutableStateOf("") }
    var gpsStatus by remember { mutableStateOf<GpsVerificationUi?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedUri = uri
            errorMessage = null
            gpsStatus = evaluateGps(context, place, uri)
        }
    }

    StudentBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(dimens.spacingM)
        ) {
            Text(
                text = "Đóng góp hình ảnh",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            // Image preview / picker box
            Surface(
                onClick = {
                    imagePicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                shape = RoundedCornerShape(dimens.radiusM),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                if (selectedUri != null) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AsyncImage(
                            model = selectedUri,
                            contentDescription = "Ảnh đã chọn",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.56f),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(dimens.spacingS)
                        ) {
                            Text(
                                text = "Thay đổi ảnh",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddPhotoAlternate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Chọn ảnh từ thư viện",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            if (gpsStatus != null) {
                val gpsColor = when (gpsStatus!!.statusLevel) {
                    0 -> StudentTheme.colors.success
                    1 -> StudentTheme.colors.warning
                    else -> StudentTheme.colors.error
                }
                Text(
                    text = gpsStatus!!.message,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = gpsColor
                )
            }

            // Category chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Phân loại ảnh",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        PlaceContribution.ImageCategory.FOOD to "Món ăn",
                        PlaceContribution.ImageCategory.MENU to "Menu",
                        PlaceContribution.ImageCategory.EXTERIOR to "Mặt tiền",
                        PlaceContribution.ImageCategory.INTERIOR to "Không gian",
                        PlaceContribution.ImageCategory.OTHER to "Khác"
                    ).forEach { (cat, label) ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(label) }
                        )
                    }
                }
            }

            StudentTextField(
                value = description,
                onValueChange = { description = it },
                label = "Mô tả ảnh (không bắt buộc)",
                singleLine = false,
                maxLines = 3
            )

            if (errorMessage != null) {
                Text(
                    text = errorMessage!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    enabled = !isSubmitting,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(dimens.radiusL)
                ) {
                    Text("Hủy")
                }
                Button(
                    onClick = {
                        val uri = selectedUri
                        if (uri == null) {
                            errorMessage = "Vui lòng chọn ảnh"
                            return@Button
                        }
                        onSubmit(uri, selectedCategory, description.trim(), gpsStatus)
                    },
                    enabled = !isSubmitting,
                    modifier = Modifier.weight(1.4f),
                    shape = RoundedCornerShape(dimens.radiusL)
                ) {
                    Text(if (isSubmitting) "Đang tải lên..." else "Gửi đóng góp")
                }
            }
        }
    }
}

private fun evaluateGps(
    context: android.content.Context,
    place: Place,
    uri: Uri
): GpsVerificationUi {
    val placeLat = place.lat
    val placeLon = place.lon
    if (placeLat == null || placeLon == null) {
        return GpsVerificationUi(
            message = "Không thể kiểm tra GPS - địa điểm không có tọa độ",
            statusLevel = 1,
            photoLat = null,
            photoLon = null,
            distanceMeters = null,
            isVerified = false
        )
    }

    val gpsResult = ExifLocationExtractor.extractGpsFromUri(context, uri)
    if (!gpsResult.hasGps) {
        return GpsVerificationUi(
            message = "Ảnh không có dữ liệu GPS - sẽ cần admin kiểm tra thủ công",
            statusLevel = 1,
            photoLat = null,
            photoLon = null,
            distanceMeters = null,
            isVerified = false
        )
    }

    val distanceMeters = ExifLocationExtractor.calculateDistance(
        gpsResult.latitude,
        gpsResult.longitude,
        placeLat,
        placeLon
    )
    val distanceText = String.format(Locale.getDefault(), "%.2f km", distanceMeters / 1000.0)
    return when {
        distanceMeters <= 100.0 -> GpsVerificationUi(
            message = "✓ GPS hợp lệ - Cách địa điểm $distanceText",
            statusLevel = 0,
            photoLat = gpsResult.latitude,
            photoLon = gpsResult.longitude,
            distanceMeters = distanceMeters,
            isVerified = true
        )
        distanceMeters <= 500.0 -> GpsVerificationUi(
            message = "⚠ GPS hơi xa - Cách địa điểm $distanceText",
            statusLevel = 1,
            photoLat = gpsResult.latitude,
            photoLon = gpsResult.longitude,
            distanceMeters = distanceMeters,
            isVerified = false
        )
        else -> GpsVerificationUi(
            message = "✗ GPS quá xa - Cách địa điểm $distanceText",
            statusLevel = 2,
            photoLat = gpsResult.latitude,
            photoLon = gpsResult.longitude,
            distanceMeters = distanceMeters,
            isVerified = false
        )
    }
}

// ==================== 6. CONTRIBUTE MENU ITEM SHEET ====================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContributeMenuItemSheet(
    isSubmitting: Boolean,
    onSubmit: (
        categoryName: String,
        dishName: String,
        price: Double,
        description: String,
        imageUri: Uri?
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val dimens = StudentTheme.dimens
    var category by remember { mutableStateOf("") }
    var categoryExpanded by remember { mutableStateOf(false) }
    var dishName by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }

    var categoryError by remember { mutableStateOf<String?>(null) }
    var dishError by remember { mutableStateOf<String?>(null) }
    var priceError by remember { mutableStateOf<String?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) selectedImageUri = uri
    }

    StudentBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(dimens.spacingM)
        ) {
            Text(
                text = "Đóng góp món ăn",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            // Category dropdown
            ExposedDropdownMenuBox(
                expanded = categoryExpanded,
                onExpandedChange = { categoryExpanded = it }
            ) {
                StudentTextField(
                    value = category,
                    onValueChange = {
                        category = it
                        categoryError = null
                    },
                    label = "Nhóm món ăn *",
                    errorText = categoryError,
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded)
                    },
                    modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryEditable)
                )
                ExposedDropdownMenu(
                    expanded = categoryExpanded,
                    onDismissRequest = { categoryExpanded = false }
                ) {
                    POPULAR_MENU_CATEGORIES.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                category = option
                                categoryError = null
                                categoryExpanded = false
                            }
                        )
                    }
                }
            }

            StudentTextField(
                value = dishName,
                onValueChange = {
                    dishName = it
                    dishError = null
                },
                label = "Tên món ăn *",
                errorText = dishError
            )

            StudentTextField(
                value = priceText,
                onValueChange = { input ->
                    if (input.all { it.isDigit() || it == '.' }) {
                        priceText = input
                        priceError = null
                    }
                },
                label = "Giá món (VNĐ) *",
                errorText = priceError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            StudentTextField(
                value = description,
                onValueChange = { description = it },
                label = "Mô tả món ăn (không bắt buộc)",
                singleLine = false,
                maxLines = 3
            )

            // Optional photo picker
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (selectedImageUri != null) "Đã chọn ảnh món ăn" else "Ảnh món ăn (không bắt buộc)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                StudentOutlinedSmallButton(
                    text = if (selectedImageUri != null) "Thay đổi ảnh" else "Chọn ảnh",
                    onClick = {
                        imagePicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                )
            }

            if (selectedImageUri != null) {
                AsyncImage(
                    model = selectedImageUri,
                    contentDescription = "Ảnh món ăn",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(RoundedCornerShape(dimens.radiusM))
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    enabled = !isSubmitting,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(dimens.radiusL)
                ) {
                    Text("Hủy")
                }
                Button(
                    onClick = {
                        val cat = category.trim()
                        val dish = dishName.trim()
                        val priceStr = priceText.trim()

                        var valid = true
                        if (cat.isEmpty()) {
                            categoryError = "Vui lòng nhập nhóm món"
                            valid = false
                        }
                        if (dish.isEmpty()) {
                            dishError = "Vui lòng nhập tên món ăn"
                            valid = false
                        }
                        val parsedPrice = priceStr.toDoubleOrNull()
                        if (priceStr.isEmpty()) {
                            priceError = "Vui lòng nhập giá món"
                            valid = false
                        } else if (parsedPrice == null || parsedPrice < 0.0) {
                            priceError = "Giá tiền không hợp lệ"
                            valid = false
                        }

                        if (valid && parsedPrice != null) {
                            onSubmit(cat, dish, parsedPrice, description.trim(), selectedImageUri)
                        }
                    },
                    enabled = !isSubmitting,
                    modifier = Modifier.weight(1.4f),
                    shape = RoundedCornerShape(dimens.radiusL)
                ) {
                    Text(if (isSubmitting) "Đang gửi..." else "Gửi đóng góp")
                }
            }
        }
    }
}

// ==================== PREVIEWS ====================

@Preview(showBackground = true, name = "PlaceDetail Dialogs - Light")
@Composable
private fun PlaceDetailDialogsLightPreview() {
    StudentTheme(darkTheme = false) {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Đóng góp món ăn",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                StudentTextField(value = "Bún / Phở / Mì", onValueChange = {}, label = "Nhóm món ăn *")
                StudentTextField(value = "Phở bò tái chín", onValueChange = {}, label = "Tên món ăn *")
                StudentTextField(value = "45000", onValueChange = {}, label = "Giá món (VNĐ) *")
                StudentPrimaryButton(text = "Gửi đóng góp", onClick = {})
            }
        }
    }
}

@Preview(showBackground = true, name = "PlaceDetail Dialogs - Dark")
@Composable
private fun PlaceDetailDialogsDarkPreview() {
    StudentTheme(darkTheme = true) {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Đóng góp món ăn",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                StudentTextField(value = "Bún / Phở / Mì", onValueChange = {}, label = "Nhóm món ăn *")
                StudentTextField(value = "Phở bò tái chín", onValueChange = {}, label = "Tên món ăn *")
                StudentTextField(value = "45000", onValueChange = {}, label = "Giá món (VNĐ) *")
                StudentPrimaryButton(text = "Gửi đóng góp", onClick = {})
            }
        }
    }
}
