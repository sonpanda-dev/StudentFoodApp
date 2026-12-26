package com.example.studentfood.feature.place.place_detail.review

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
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
import com.example.studentfood.domain.model.common.Tag
import com.example.studentfood.domain.model.place.Review
import com.example.studentfood.core.ui.theme.StudentBottomSheet
import com.example.studentfood.core.ui.theme.StudentPrimaryButton
import com.example.studentfood.core.ui.theme.StudentTextField
import com.example.studentfood.core.ui.theme.StudentTheme
import java.util.Locale

private const val MAX_REVIEW_MEDIA = 6

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WriteReviewSheet(
    existingReview: Review?,
    availableTags: List<Tag>,
    isSubmitting: Boolean,
    onSubmit: (
        rating: Float,
        title: String,
        content: String,
        tagString: String,
        mediaPaths: List<String>
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val dimens = StudentTheme.dimens

    var rating by remember(existingReview) {
        mutableFloatStateOf(existingReview?.rating ?: 0f)
    }
    var title by remember(existingReview) {
        mutableStateOf(existingReview?.title.orEmpty())
    }
    var content by remember(existingReview) {
        mutableStateOf(existingReview?.getReviewText().orEmpty())
    }
    var contentError by remember { mutableStateOf<String?>(null) }

    val selectedTagNames = remember(existingReview, availableTags) {
        val initialTagStr = existingReview?.tag?.lowercase(Locale.getDefault()).orEmpty()
        mutableStateListOf<String>().apply {
            if (initialTagStr.isNotEmpty()) {
                availableTags.forEach { tag ->
                    val name = tag.name ?: return@forEach
                    if (initialTagStr.contains("#${name.lowercase(Locale.getDefault())}")) {
                        add(name)
                    }
                }
            }
        }
    }

    val mediaPaths = remember(existingReview) {
        mutableStateListOf<String>().apply {
            existingReview?.images?.forEach { img ->
                val value = img?.getImageValue()
                if (!value.isNullOrBlank()) add(value)
            }
        }
    }

    val multiMediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(MAX_REVIEW_MEDIA)
    ) { uris: List<Uri> ->
        uris.forEach { uri ->
            val value = uri.toString()
            if (mediaPaths.contains(value)) return@forEach
            if (mediaPaths.size >= MAX_REVIEW_MEDIA) {
                Toast.makeText(
                    context,
                    "Đã chọn tối đa $MAX_REVIEW_MEDIA ảnh & video!",
                    Toast.LENGTH_SHORT
                ).show()
                return@forEach
            }
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
            }
            mediaPaths.add(value)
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
                text = if (existingReview != null) {
                    "Chỉnh sửa đánh giá của bạn"
                } else {
                    stringResource(R.string.review_title)
                },
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            // 5-star interactive rating bar
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (star in 1..5) {
                        val filled = rating >= star
                        IconButton(
                            onClick = { rating = star.toFloat() },
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(
                                imageVector = if (filled) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                contentDescription = "$star sao",
                                tint = if (filled) StudentTheme.colors.starGold else MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                }
                Text(
                    text = when (rating.toInt()) {
                        1 -> "Rất tệ (1★)"
                        2 -> "Không hài lòng (2★)"
                        3 -> "Bình thường (3★)"
                        4 -> "Hài lòng (4★)"
                        5 -> "Tuyệt vời (5★)"
                        else -> "Chạm vào sao để đánh giá"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (rating > 0f) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Tag chips (single-select per Tag.type)
            if (availableTags.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    availableTags.forEach { tag ->
                        val tagName = tag.name.orEmpty()
                        val selected = selectedTagNames.any { it.equals(tagName, ignoreCase = true) }
                        FilterChip(
                            selected = selected,
                            onClick = {
                                if (selected) {
                                    selectedTagNames.removeAll { it.equals(tagName, ignoreCase = true) }
                                } else {
                                    // Uncheck any other tag of the same type
                                    val sameTypeNames = availableTags
                                        .filter { it.type == tag.type }
                                        .mapNotNull { it.name }
                                    selectedTagNames.removeAll { existing ->
                                        sameTypeNames.any { it.equals(existing, ignoreCase = true) }
                                    }
                                    selectedTagNames.add(tagName)
                                }
                            },
                            label = { Text(tagName) }
                        )
                    }
                }
            }

            // Optional title
            StudentTextField(
                value = title,
                onValueChange = { title = it },
                label = "Tiêu đề ngắn (không bắt buộc)",
                singleLine = true
            )

            // Content
            StudentTextField(
                value = content,
                onValueChange = {
                    content = it
                    contentError = null
                },
                label = "Chia sẻ cảm nhận chi tiết của bạn *",
                errorText = contentError,
                singleLine = false,
                maxLines = 5
            )

            // Media picker + horizontal preview
            Column(verticalArrangement = Arrangement.spacedBy(dimens.spacingS)) {
                Text(
                    text = if (mediaPaths.isEmpty()) {
                        "Tải ảnh/video (Tối đa $MAX_REVIEW_MEDIA ảnh & video từ thư viện)"
                    } else {
                        "Đã chọn: ${mediaPaths.size}/$MAX_REVIEW_MEDIA • Chạm [X] để xóa, vuốt ngang để xem hết"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedButton(
                    onClick = {
                        if (mediaPaths.size >= MAX_REVIEW_MEDIA) {
                            Toast.makeText(
                                context,
                                "Bạn đã chọn đủ $MAX_REVIEW_MEDIA ảnh/video. Chạm nút [X] trên ảnh nếu muốn chọn ảnh khác!",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            multiMediaPicker.launch(
                                PickVisualMediaRequest(
                                    ActivityResultContracts.PickVisualMedia.ImageAndVideo
                                )
                            )
                        }
                    },
                    shape = RoundedCornerShape(dimens.radiusM),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AddPhotoAlternate,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Thêm ảnh / video")
                }

                if (mediaPaths.isNotEmpty()) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)
                    ) {
                        itemsIndexed(mediaPaths) { index, path ->
                            val isVideo = isVideoMediaPath(path)
                            Box(
                                modifier = Modifier
                                    .size(88.dp)
                                    .clip(RoundedCornerShape(dimens.radiusM))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                AsyncImage(
                                    model = path,
                                    contentDescription = "Media ${index + 1}",
                                    placeholder = painterResource(R.drawable.ic_placeholder),
                                    error = painterResource(R.drawable.ic_placeholder),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                if (isVideo) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.Center)
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(Color.Black.copy(alpha = 0.56f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PlayArrow,
                                            contentDescription = "Video",
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.65f))
                                        .clickable {
                                            if (index in mediaPaths.indices) {
                                                mediaPaths.removeAt(index)
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Xóa",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            StudentPrimaryButton(
                text = if (existingReview != null) {
                    "Cập nhật đánh giá"
                } else {
                    stringResource(R.string.btn_submit_review)
                },
                isLoading = isSubmitting,
                onClick = {
                    val trimmedContent = content.trim()
                    if (rating <= 0f) {
                        Toast.makeText(context, "Vui lòng chọn số sao!", Toast.LENGTH_SHORT).show()
                        return@StudentPrimaryButton
                    }
                    if (trimmedContent.length < 5) {
                        contentError = "Nội dung đánh giá tối thiểu 5 ký tự!"
                        return@StudentPrimaryButton
                    }
                    val tagString = selectedTagNames.joinToString(" ") {
                        "#${it.lowercase(Locale.getDefault())}"
                    }
                    onSubmit(
                        rating,
                        title.trim(),
                        trimmedContent,
                        tagString,
                        mediaPaths.toList()
                    )
                }
            )
        }
    }
}

private fun isVideoMediaPath(path: String): Boolean {
    val lower = path.lowercase(Locale.getDefault())
    return lower.contains("video") ||
        lower.endsWith(".mp4") ||
        lower.endsWith(".mkv") ||
        lower.endsWith(".mov")
}

// ==================== PREVIEWS ====================

@Preview(showBackground = true, name = "WriteReviewSheet Content - Light")
@Composable
private fun WriteReviewSheetLightPreview() {
    StudentTheme(darkTheme = false) {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Viết đánh giá",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(5) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = StudentTheme.colors.starGold,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
                StudentTextField(value = "Đồ ăn ngon, giá rẻ", onValueChange = {}, label = "Tiêu đề ngắn")
                StudentTextField(
                    value = "Quán phục vụ nhanh, nước dùng đậm đà chuẩn vị.",
                    onValueChange = {},
                    label = "Chia sẻ cảm nhận chi tiết *",
                    singleLine = false,
                    maxLines = 4
                )
                StudentPrimaryButton(text = "Gửi đánh giá", onClick = {})
            }
        }
    }
}

@Preview(showBackground = true, name = "WriteReviewSheet Content - Dark")
@Composable
private fun WriteReviewSheetDarkPreview() {
    StudentTheme(darkTheme = true) {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Viết đánh giá",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                StudentTextField(value = "Đồ ăn ngon, giá rẻ", onValueChange = {}, label = "Tiêu đề ngắn")
                StudentPrimaryButton(text = "Gửi đánh giá", onClick = {})
            }
        }
    }
}
