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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.studentfood.R
import com.example.studentfood.core.ui.theme.StudentBottomSheet
import com.example.studentfood.core.ui.theme.StudentPrimaryButton
import com.example.studentfood.core.ui.theme.StudentTextField
import com.example.studentfood.core.ui.theme.StudentTheme
import com.example.studentfood.domain.model.common.Tag
import com.example.studentfood.domain.model.place.Review
import java.util.Locale

private const val MAX_REVIEW_MEDIA = 6

data class WriteReviewSubmission(
    val rating: Float,
    val tasteRating: Float,
    val portionRating: Float,
    val hygieneRating: Float,
    val priceRating: Float,
    val spaceRating: Float,
    val serviceRating: Float,
    val spentAmount: Long?,
    val orderedItems: List<String>,
    val diningMode: String,
    val visitTimeSlot: String,
    val visitedAt: String,
    val title: String,
    val content: String,
    val tagString: String,
    val mediaPaths: List<String>
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WriteReviewSheet(
    existingReview: Review?,
    availableTags: List<Tag>,
    isSubmitting: Boolean,
    onSubmit: (WriteReviewSubmission) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val dimens = StudentTheme.dimens

    var tasteRating by remember(existingReview) {
        mutableFloatStateOf(existingReview?.tasteRating ?: existingReview?.rating?.takeIf { it > 0f } ?: 4.5f)
    }
    var portionRating by remember(existingReview) {
        mutableFloatStateOf(existingReview?.portionRating ?: existingReview?.rating?.takeIf { it > 0f } ?: 4.0f)
    }
    var hygieneRating by remember(existingReview) {
        mutableFloatStateOf(existingReview?.hygieneRating ?: existingReview?.rating?.takeIf { it > 0f } ?: 4.0f)
    }
    var priceRating by remember(existingReview) {
        mutableFloatStateOf(existingReview?.priceRating ?: existingReview?.rating?.takeIf { it > 0f } ?: 4.5f)
    }
    var serviceRating by remember(existingReview) {
        mutableFloatStateOf(existingReview?.serviceRating ?: existingReview?.rating?.takeIf { it > 0f } ?: 4.5f)
    }
    var spaceRating by remember(existingReview) {
        mutableFloatStateOf(existingReview?.spaceRating ?: existingReview?.rating?.takeIf { it > 0f } ?: 4.0f)
    }

    var dishName by remember(existingReview) {
        mutableStateOf(existingReview?.orderedItems?.joinToString(", ").orEmpty())
    }
    var spentAmountText by remember(existingReview) {
        mutableStateOf(existingReview?.spentAmount?.takeIf { it > 0L }?.toString().orEmpty())
    }
    var diningMode by remember(existingReview) {
        mutableStateOf(existingReview?.diningMode?.takeIf { it.isNotBlank() } ?: "DINE_IN")
    }
    var visitTimeSlot by remember(existingReview) {
        mutableStateOf(
            existingReview?.visitTimeSlot?.takeIf { it.isNotBlank() }
                ?: ReviewStructuredMeta.defaultTimeSlot()
        )
    }
    val visitedAt = remember(existingReview) {
        existingReview?.visitedAt?.takeIf { it.isNotBlank() } ?: ReviewStructuredMeta.todayIso()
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

    val computedOverall = ReviewStructuredMeta.roundHalfStep(
        (tasteRating + portionRating + hygieneRating + priceRating + serviceRating + spaceRating) / 6f
    )
    val parsedSpent = spentAmountText.filter { it.isDigit() }.toLongOrNull()
    val parsedDishes = dishName.split(",").map { it.trim() }.filter { it.isNotEmpty() }.take(6)

    val draftTrust = ReviewStructuredMeta.evaluateTrust(
        isVerifiedCheckin = existingReview?.isVerifiedCheckin == true,
        mediaCount = mediaPaths.size,
        spentAmount = parsedSpent,
        dishesCount = parsedDishes.size,
        criteriaCount = 6,
        hasContext = true,
        contentLength = content.trim().length,
        hasUniversity = true
    )

    val liveValidationError = if (content.isNotBlank()) {
        ReviewStructuredMeta.validateReviewDraft(title, content, parsedSpent)
    } else {
        null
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

    StudentBottomSheet(onDismissRequest = { if (!isSubmitting) onDismiss() }) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(dimens.spacingM)
        ) {
            // Sheet Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (existingReview != null) {
                        "Chỉnh sửa đánh giá sinh viên"
                    } else {
                        "Review thực tế từ sinh viên"
                    },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    shape = CircleShape,
                    color = StudentTheme.colors.starGold.copy(alpha = 0.16f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = StudentTheme.colors.starGold,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "${ReviewStructuredMeta.formatScore(computedOverall)}/5",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Live Trust & Quality Meter
            Surface(
                shape = RoundedCornerShape(dimens.radiusM),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = StudentTheme.colors.statusOpen,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Độ tin cậy đánh giá",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "${draftTrust.score}/100",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = if (draftTrust.score >= 75) {
                                StudentTheme.colors.statusOpen
                            } else {
                                MaterialTheme.colorScheme.primary
                            }
                        )
                    }
                    LinearProgressIndicator(
                        progress = { draftTrust.score / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape),
                        color = if (draftTrust.score >= 75) {
                            StudentTheme.colors.statusOpen
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        trackColor = MaterialTheme.colorScheme.surface
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        TrustChecklistChip("Ảnh món thật", mediaPaths.isNotEmpty())
                        TrustChecklistChip("Giá thực trả", parsedSpent != null && parsedSpent >= 5000L)
                        TrustChecklistChip("Tên món gọi", parsedDishes.isNotEmpty())
                        TrustChecklistChip("Chi tiết ≥50 ký tự", content.trim().length >= 50)
                    }
                }
            }

            // Section 1: Actual Experience (Dish + Price + Mode + Time Slot)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Restaurant,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "1. Trải nghiệm thực tế",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                StudentTextField(
                    value = dishName,
                    onValueChange = { dishName = it },
                    label = "Món đã gọi (VD: Cơm gà cô Lan, Trà đá)",
                    singleLine = true
                )

                StudentTextField(
                    value = spentAmountText,
                    onValueChange = { raw -> spentAmountText = raw.filter { it.isDigit() }.take(8) },
                    label = "Giá tiền thực tế đã trả / người (VNĐ)",
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ReviewStructuredMeta.QUICK_PRICE_PRESETS.forEach { preset ->
                        val active = parsedSpent == preset
                        FilterChip(
                            selected = active,
                            onClick = { spentAmountText = preset.toString() },
                            label = { Text("${preset / 1000}K", style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                Text(
                    text = "Hình thức trải nghiệm",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ReviewStructuredMeta.DINING_MODES.forEach { mode ->
                        FilterChip(
                            selected = diningMode == mode.code,
                            onClick = { diningMode = mode.code },
                            label = { Text(mode.label) }
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "Thời điểm trải nghiệm",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ReviewStructuredMeta.VISIT_TIME_SLOTS.forEach { slot ->
                        FilterChip(
                            selected = visitTimeSlot == slot.code,
                            onClick = { visitTimeSlot = slot.code },
                            label = { Text(slot.label) }
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Section 2: 6 Structured Rating Criteria (0.5 step)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "2. Chấm điểm 6 tiêu chí (bước 0.5 sao)",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                CriterionStepperRow("Hương vị", "Đậm đà, hợp khẩu vị", tasteRating) { tasteRating = it }
                CriterionStepperRow("Khẩu phần", "Đầy đặn, ăn no", portionRating) { portionRating = it }
                CriterionStepperRow("Vệ sinh", "Sạch sẽ, an toàn", hygieneRating) { hygieneRating = it }
                CriterionStepperRow("Giá cả", "Hợp túi tiền sinh viên", priceRating) { priceRating = it }
                CriterionStepperRow("Thái độ phục vụ", "Nhanh nhẹn, thân thiện", serviceRating) { serviceRating = it }
                CriterionStepperRow("Không gian", "Thoáng mát, chỗ ngồi", spaceRating) { spaceRating = it }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Section 3: Real Food Photos
            Column(verticalArrangement = Arrangement.spacedBy(dimens.spacingS)) {
                Text(
                    text = "3. Ảnh món ăn thực tế (${mediaPaths.size}/$MAX_REVIEW_MEDIA)",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Chụp ảnh món ăn hoặc hóa đơn thực tế để đạt nhãn Đã trải nghiệm.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedButton(
                    onClick = {
                        if (mediaPaths.size >= MAX_REVIEW_MEDIA) {
                            Toast.makeText(
                                context,
                                "Bạn đã chọn đủ $MAX_REVIEW_MEDIA ảnh/video.",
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
                    Text("Thêm ảnh món ăn thực tế")
                }

                if (mediaPaths.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)) {
                        itemsIndexed(mediaPaths) { index, path ->
                            val isVideo = isVideoMediaPath(path)
                            Box(
                                modifier = Modifier
                                    .size(84.dp)
                                    .clip(RoundedCornerShape(dimens.radiusM))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                AsyncImage(
                                    model = path,
                                    contentDescription = "Ảnh món ${index + 1}",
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
                                            if (index in mediaPaths.indices) mediaPaths.removeAt(index)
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

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Section 4: Commentary + Tags
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "4. Nhận xét & Nhãn nhanh",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                StudentTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = "Tiêu đề ngắn (VD: Giá sinh viên, phần ăn đầy đặn)",
                    singleLine = true
                )

                StudentTextField(
                    value = content,
                    onValueChange = {
                        content = it
                        contentError = null
                    },
                    label = "Nhận xét chi tiết về món ăn, khẩu phần, giá cả (≥15 ký tự) *",
                    errorText = contentError,
                    singleLine = false,
                    maxLines = 5
                )

                if (liveValidationError != null) {
                    Surface(
                        shape = RoundedCornerShape(dimens.radiusS),
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = liveValidationError,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }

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
                                        selectedTagNames.add(tagName)
                                    }
                                },
                                label = { Text("#$tagName") }
                            )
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
                    val validationErr = ReviewStructuredMeta.validateReviewDraft(
                        title.trim(),
                        trimmedContent,
                        parsedSpent
                    )
                    if (validationErr != null) {
                        contentError = validationErr
                        return@StudentPrimaryButton
                    }
                    val tagString = selectedTagNames.joinToString(" ") {
                        "#${it.lowercase(Locale.getDefault())}"
                    }
                    onSubmit(
                        WriteReviewSubmission(
                            rating = computedOverall,
                            tasteRating = tasteRating,
                            portionRating = portionRating,
                            hygieneRating = hygieneRating,
                            priceRating = priceRating,
                            spaceRating = spaceRating,
                            serviceRating = serviceRating,
                            spentAmount = parsedSpent,
                            orderedItems = parsedDishes,
                            diningMode = diningMode,
                            visitTimeSlot = visitTimeSlot,
                            visitedAt = visitedAt,
                            title = title.trim().ifBlank { parsedDishes.firstOrNull().orEmpty() },
                            content = trimmedContent,
                            tagString = tagString,
                            mediaPaths = mediaPaths.toList()
                        )
                    )
                }
            )
        }
    }
}

@Composable
private fun TrustChecklistChip(label: String, achieved: Boolean) {
    Surface(
        shape = CircleShape,
        color = if (achieved) {
            StudentTheme.colors.statusOpenContainer
        } else {
            MaterialTheme.colorScheme.surface
        }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = if (achieved) {
                    StudentTheme.colors.statusOpen
                } else {
                    MaterialTheme.colorScheme.outline
                },
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (achieved) FontWeight.Bold else FontWeight.Normal
                ),
                color = if (achieved) {
                    StudentTheme.colors.statusOpen
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}

@Composable
private fun CriterionStepperRow(
    label: String,
    hint: String,
    score: Float,
    onScoreChange: (Float) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = hint,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = { onScoreChange(ReviewStructuredMeta.roundHalfStep(score - 0.5f)) },
                    enabled = score > 1.0f,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "Giảm $label",
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = "${ReviewStructuredMeta.formatScore(score)}/5",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(42.dp)
                )
                IconButton(
                    onClick = { onScoreChange(ReviewStructuredMeta.roundHalfStep(score + 0.5f)) },
                    enabled = score < 5.0f,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Tăng $label",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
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

@Preview(showBackground = true, name = "WriteReviewSheet Preview - Dark")
@Composable
private fun WriteReviewSheetDarkPreview() {
    StudentTheme(darkTheme = true) {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CriterionStepperRow("Hương vị", "Đậm đà, hợp khẩu vị", 4.5f) {}
                CriterionStepperRow("Khẩu phần", "Đầy đặn, ăn no", 4.0f) {}
                CriterionStepperRow("Giá cả", "Hợp túi tiền SV", 5.0f) {}
            }
        }
    }
}
