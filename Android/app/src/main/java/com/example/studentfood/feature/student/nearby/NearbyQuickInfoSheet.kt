package com.example.studentfood.feature.student.nearby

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.studentfood.R
import com.example.studentfood.core.ui.theme.StudentBottomSheet
import com.example.studentfood.core.ui.theme.StudentOutlinedSmallButton
import com.example.studentfood.core.ui.theme.StudentPrimaryButton
import com.example.studentfood.core.ui.theme.StudentStatusBadge
import com.example.studentfood.core.ui.theme.StudentTheme
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.feature.home.common.resolvePlacePlaceholder
import com.example.studentfood.feature.place.PlaceUiMapper
import com.example.studentfood.feature.place.place_detail.PlaceOpenStatus
import java.util.Locale

/**
 * BottomSheet xem nhanh tức thì khi chọn một quán trên bản đồ Nearby (Feature 1.4):
 * hiển thị ngay Giá trung bình, Giờ mở tin cậy, Món nổi bật + Ảnh món ăn, và Review thực tế từ SV.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NearbyQuickInfoBottomSheet(
    place: Place,
    refLat: Double,
    refLng: Double,
    preview: NearbyPlacePreviewUi? = null,
    isPreviewLoading: Boolean = false,
    anchorLabel: String? = null,
    isReportingLiveStatus: Boolean = false,
    onReportLiveStatus: (Place, String) -> Unit = { _, _ -> },
    onDismiss: () -> Unit,
    onShareClick: (Place) -> Unit,
    onDetailClick: (Place) -> Unit,
    onDirectionsClick: (Place) -> Unit
) {
    StudentBottomSheet(onDismissRequest = onDismiss) {
        NearbyQuickInfoContent(
            place = place,
            refLat = refLat,
            refLng = refLng,
            preview = preview,
            isPreviewLoading = isPreviewLoading,
            anchorLabel = anchorLabel,
            isReportingLiveStatus = isReportingLiveStatus,
            onReportLiveStatus = { status -> onReportLiveStatus(place, status) },
            onCloseClick = onDismiss,
            onShareClick = { onShareClick(place) },
            onDetailClick = { onDetailClick(place) },
            onDirectionsClick = { onDirectionsClick(place) }
        )
    }
}

@Composable
internal fun NearbyQuickInfoContent(
    place: Place,
    refLat: Double,
    refLng: Double,
    preview: NearbyPlacePreviewUi? = null,
    isPreviewLoading: Boolean = false,
    anchorLabel: String? = null,
    isReportingLiveStatus: Boolean = false,
    onReportLiveStatus: (String) -> Unit = {},
    onCloseClick: () -> Unit,
    onShareClick: () -> Unit,
    onDetailClick: () -> Unit,
    onDirectionsClick: () -> Unit = {}
) {
    val dimens = StudentTheme.dimens
    val studentColors = StudentTheme.colors
    val scrollState = rememberScrollState()

    val placeholderRes = remember(place.placeId, place.type) { resolvePlacePlaceholder(place) }
    val heroPhotoUrl = remember(place.placeId, preview?.foodPhotos) {
        PlaceUiMapper.getAvatarUrl(place)?.takeIf { it.isNotBlank() }
            ?: preview?.foodPhotos?.firstOrNull()
    }
    val placeName = remember(place.placeId, place.name) { PlaceUiMapper.getName(place) }
    val placeAddress = place.address?.takeIf { it.isNotBlank() } ?: "Chưa có địa chỉ"
    val displayType = remember(place.placeId, place.type, place.spotType) {
        place.spotTypeLabel() ?: PlaceUiMapper.getDisplayType(place)?.displayName ?: "Quán ăn"
    }
    val priceRangeText = remember(place.placeId, place.minPrice, place.maxPrice) {
        PlaceUiMapper.formatPriceRange(place)
    }
    val avgPriceVnd = preview?.avgPriceVnd ?: NearbyMapHelpers.resolveEffectiveAveragePriceVnd(place)
    val distanceText = remember(place.placeId, refLat, refLng) {
        if (refLat != 0.0 || refLng != 0.0) {
            PlaceUiMapper.getDistanceDisplay(place, refLat, refLng)
        } else {
            null
        }
    }
    val openEval = remember(
        place.placeId,
        place.openingHours,
        place.openTime,
        place.closeTime,
        place.is24h,
        place.isActive,
        place.liveStatus
    ) {
        NearbyMapHelpers.evaluateReliableOpenStatus(place)
    }
    val dealBadge = remember(
        place.placeId,
        place.activeDealId,
        place.activeDealTitle,
        place.activeDealDiscountType,
        place.activeDealDiscountValue
    ) {
        place.activeDealBadgeText()
    }

    val (statusContainer, statusContent) = when (openEval.statusType) {
        PlaceOpenStatus.Type.OPEN ->
            studentColors.statusOpenContainer to studentColors.statusOpen
        PlaceOpenStatus.Type.CLOSING_SOON,
        PlaceOpenStatus.Type.CLOSING_IN_MINUTES ->
            studentColors.statusClosingContainer to studentColors.statusClosing
        PlaceOpenStatus.Type.CLOSED,
        PlaceOpenStatus.Type.UNAVAILABLE ->
            studentColors.statusClosedContainer to studentColors.statusClosed
        else ->
            MaterialTheme.colorScheme.surfaceVariant to studentColors.statusUnknown
    }

    val featuredDishes = preview?.featuredDishes.orEmpty()
    val foodPhotos = preview?.foodPhotos.orEmpty()
    val recentReviews = preview?.recentReviews.orEmpty()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(scrollState)
    ) {
        // Ảnh cover + badges + nút đóng/chia sẻ
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(162.dp)
                .clip(RoundedCornerShape(dimens.radiusL))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            AsyncImage(
                model = heroPhotoUrl?.ifBlank { placeholderRes } ?: placeholderRes,
                contentDescription = placeName,
                placeholder = painterResource(placeholderRes),
                error = painterResource(placeholderRes),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Type badge góc trên trái
            Surface(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(dimens.spacingS),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
            ) {
                Text(
                    text = displayType,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            // Nút chia sẻ & đóng góc trên phải
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(dimens.spacingS),
                horizontalArrangement = Arrangement.spacedBy(dimens.spacingXs)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                ) {
                    IconButton(
                        onClick = onShareClick,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Chia sẻ địa điểm",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                ) {
                    IconButton(
                        onClick = onCloseClick,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Đóng",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Trạng thái mở cửa tin cậy + ưu đãi SV góc dưới ảnh
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(dimens.spacingS),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StudentStatusBadge(
                    text = openEval.label,
                    containerColor = statusContainer,
                    contentColor = statusContent
                )
                if (!dealBadge.isNullOrBlank()) {
                    StudentStatusBadge(
                        text = dealBadge,
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(dimens.spacingM))

        // Tên quán + icon xác thực + điểm đánh giá
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = placeName,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (place.verificationStatus == Place.VerificationStatus.APPROVED) {
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Đối tác xác thực",
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(dimens.spacingXs))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = StudentTheme.colors.starGold,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = String.format(Locale.getDefault(), "%.1f", place.rating),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "(${place.totalReviews} đánh giá)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (!distanceText.isNullOrBlank()) {
                val distSuffix = anchorLabel?.takeIf { it.isNotBlank() }?.let { " • $it" }.orEmpty()
                Text(
                    text = "• $distanceText$distSuffix",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.tertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.height(dimens.spacingXs))

        // Địa chỉ
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_location),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(15.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = place.landmarkHint?.takeIf { it.isNotBlank() } ?: placeAddress,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(dimens.spacingS))

        // 2 ô KPI nổi bật: Giá trung bình SV + Giờ hoạt động tin cậy
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(dimens.radiusM),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f))
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBalanceWallet,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Giá TB sinh viên",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (avgPriceVnd != null) "~${NearbyMapHelpers.formatVnd(avgPriceVnd)}"
                        else priceRangeText.ifBlank { "Đang cập nhật" },
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val subPrice = when {
                        preview?.avgSpentFromReviewsVnd != null ->
                            "SV thực trả: ${NearbyMapHelpers.formatVnd(preview.avgSpentFromReviewsVnd)}"
                        priceRangeText.isNotBlank() -> priceRangeText
                        else -> "Chưa có khoảng giá"
                    }
                    Text(
                        text = subPrice,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(dimens.radiusM),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.AccessTime,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Giờ hoạt động",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = openEval.label,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = statusContent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (openEval.hasReliableHours) {
                            openEval.hoursText ?: "Giờ hoạt động đã xác nhận"
                        } else {
                            "Chưa có dữ liệu giờ tin cậy"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // ====== SECTION 1: MÓN NỔI BẬT & ẢNH MÓN ĂN ======
        Spacer(modifier = Modifier.height(dimens.spacingM))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.RestaurantMenu,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Món nổi bật & Ảnh món",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            if (isPreviewLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(14.dp),
                    strokeWidth = 2.dp
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        when {
            featuredDishes.isNotEmpty() -> {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(end = 4.dp)
                ) {
                    items(items = featuredDishes, key = { it.itemId }) { dish ->
                        FeaturedDishMiniCard(
                            dish = dish,
                            placeholderRes = placeholderRes
                        )
                    }
                }
            }
            foodPhotos.size > 1 -> {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(end = 4.dp)
                ) {
                    items(items = foodPhotos.take(6), key = { it }) { url ->
                        AsyncImage(
                            model = url,
                            contentDescription = "Ảnh món ăn tại $placeName",
                            placeholder = painterResource(placeholderRes),
                            error = painterResource(placeholderRes),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(width = 96.dp, height = 74.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                        )
                    }
                }
            }
            isPreviewLoading -> {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(3) {
                        Box(
                            modifier = Modifier
                                .width(124.dp)
                                .height(84.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                        )
                    }
                }
            }
            else -> {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = "Quán chưa cập nhật thực đơn chi tiết. Bấm Xem chi tiết để xem thêm.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }
        }

        // ====== SECTION 2: REVIEW THỰC TẾ TỪ SINH VIÊN ======
        Spacer(modifier = Modifier.height(dimens.spacingM))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.RateReview,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Review thực tế gần nhất",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "Xem tất cả (${place.totalReviews})",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onDetailClick)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        when {
            recentReviews.isNotEmpty() -> {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    recentReviews.take(2).forEach { rv ->
                        NearbyReviewSnippetCard(
                            review = rv,
                            placeholderRes = placeholderRes
                        )
                    }
                }
            }
            isPreviewLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(74.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                )
            }
            else -> {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = if (place.totalReviews > 0) {
                            "Đã có ${place.totalReviews} lượt chấm điểm tổng hợp • Chưa có bài review chi tiết mới."
                        } else {
                            "Chưa có review thực tế cho quán này. Hãy trải nghiệm và chia sẻ đánh giá đầu tiên!"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }
        }

        // Mốc tìm đường & khung giờ bán (nếu quán vỉa hè / xe đẩy)
        val landmark = place.landmarkHint?.takeIf { it.isNotBlank() }
        val slotsText = place.timeSlotsDisplayText()
        if (landmark != null || slotsText != null) {
            Spacer(modifier = Modifier.height(dimens.spacingS))
            Surface(
                shape = RoundedCornerShape(dimens.radiusM),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (landmark != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Place,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Mốc tìm: $landmark",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    if (slotsText != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.AccessTime,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Khung giờ bán: $slotsText",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Thanh cập nhật trạng thái bán trực tiếp kiểu Waze ("Hôm nay có bán không?")
        val isDbPlace = !place.placeId.isNullOrBlank() && !place.placeId!!.startsWith("osm_")
        if (isDbPlace) {
            Spacer(modifier = Modifier.height(dimens.spacingS))
            Surface(
                shape = RoundedCornerShape(dimens.radiusM),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (!place.liveStatusReporterName.isNullOrBlank() && !place.liveStatus.isNullOrBlank()) {
                                "${place.liveStatusReporterName} vừa báo trạng thái • Cập nhật (+3đ)"
                            } else {
                                "Hôm nay quán có bán không? (+3 điểm)"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (isReportingLiveStatus) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val currentLive = place.liveStatus?.uppercase(Locale.ROOT)
                        LiveStatusQuickChip(
                            label = "Đang bán",
                            selected = currentLive == "SELLING_NOW",
                            activeBg = studentColors.statusOpenContainer,
                            activeFg = studentColors.statusOpen,
                            enabled = !isReportingLiveStatus,
                            onClick = { onReportLiveStatus("SELLING_NOW") },
                            modifier = Modifier.weight(1f)
                        )
                        LiveStatusQuickChip(
                            label = "Sắp hết",
                            selected = currentLive == "SOLD_OUT",
                            activeBg = studentColors.statusClosingContainer,
                            activeFg = studentColors.statusClosing,
                            enabled = !isReportingLiveStatus,
                            onClick = { onReportLiveStatus("SOLD_OUT") },
                            modifier = Modifier.weight(1f)
                        )
                        LiveStatusQuickChip(
                            label = "Hôm nay nghỉ",
                            selected = currentLive == "CLOSED_TODAY",
                            activeBg = studentColors.statusClosedContainer,
                            activeFg = studentColors.statusClosed,
                            enabled = !isReportingLiveStatus,
                            onClick = { onReportLiveStatus("CLOSED_TODAY") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(dimens.spacingM))

        // Nút chỉ đường + xem chi tiết
        val hasCoords = place.lat != null && place.lon != null &&
            (place.lat != 0.0 || place.lon != 0.0)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)
        ) {
            if (hasCoords) {
                StudentOutlinedSmallButton(
                    text = "Chỉ đường",
                    onClick = onDirectionsClick,
                    modifier = Modifier.weight(0.38f)
                )
            }
            StudentPrimaryButton(
                text = "Xem chi tiết quán",
                onClick = onDetailClick,
                modifier = Modifier.weight(if (hasCoords) 0.62f else 1f)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun FeaturedDishMiniCard(
    dish: NearbyFeaturedDishUi,
    placeholderRes: Int
) {
    Surface(
        modifier = Modifier.width(136.dp),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(78.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                AsyncImage(
                    model = dish.photoUrl?.ifBlank { placeholderRes } ?: placeholderRes,
                    contentDescription = dish.name,
                    placeholder = painterResource(placeholderRes),
                    error = painterResource(placeholderRes),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (dish.isSignature) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp),
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xCC111827)
                    ) {
                        Text(
                            text = "Đặc sắc",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color(0xFFFCD34D),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Column(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = dish.name,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = NearbyMapHelpers.formatVnd(dish.priceVnd),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun NearbyReviewSnippetCard(
    review: NearbyReviewSnippetUi,
    placeholderRes: Int
) {
    val studentColors = StudentTheme.colors
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = review.authorName,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!review.authorUniversity.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                        ) {
                            Text(
                                text = review.authorUniversity,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                    if (review.isVerifiedCheckin) {
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = "Đã trải nghiệm",
                            tint = studentColors.statusOpen,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                // Rating + Giá thực trả + Khẩu phần
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = studentColors.starGold,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = String.format(Locale.getDefault(), "%.1f", review.rating),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (review.spentAmountVnd != null && review.spentAmountVnd > 0L) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = studentColors.statusOpenContainer
                        ) {
                            Text(
                                text = "Trả ${NearbyMapHelpers.formatVnd(review.spentAmountVnd)}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = studentColors.statusOpen,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                    if (review.portionRating != null && review.portionRating > 0f) {
                        Text(
                            text = "Khẩu phần ${String.format(Locale.getDefault(), "%.1f", review.portionRating)}/5",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }

                if (review.content.isNotBlank()) {
                    Text(
                        text = review.content,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (!review.photoUrl.isNullOrBlank()) {
                AsyncImage(
                    model = review.photoUrl,
                    contentDescription = "Ảnh món sinh viên chụp",
                    placeholder = painterResource(placeholderRes),
                    error = painterResource(placeholderRes),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
            }
        }
    }
}

@Composable
private fun LiveStatusQuickChip(
    label: String,
    selected: Boolean,
    activeBg: Color,
    activeFg: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) activeBg else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) activeFg else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 7.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) activeFg else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// ==================== PREVIEWS ====================

private fun previewQuickInfoPlace(): Place = Place().apply {
    placeId = "preview_1"
    name = "Cơm Gà Cô Lan"
    address = "144 Xuân Thủy, Dịch Vọng Hậu, Cầu Giấy, Hà Nội"
    rating = 4.7f
    totalReviews = 96
    minPrice = 25000f
    maxPrice = 40000f
    openingHours = "07:00 - 22:30"
    isActive = true
    type = Place.PlaceType.RESTAURANT
    verificationStatus = Place.VerificationStatus.APPROVED
}

private fun previewQuickInfoExtra(): NearbyPlacePreviewUi = NearbyPlacePreviewUi(
    placeId = "preview_1",
    avgPriceVnd = 32_000L,
    avgSpentFromReviewsVnd = 32_000L,
    featuredDishes = listOf(
        NearbyFeaturedDishUi("d1", "Cơm gà xối mỡ", 32_000L, null, true, 24),
        NearbyFeaturedDishUi("d2", "Cơm đùi gà quay", 38_000L, null, false, 12)
    ),
    recentReviews = listOf(
        NearbyReviewSnippetUi(
            reviewId = "r1",
            authorName = "Minh Anh",
            authorUniversity = "UTC",
            rating = 4.5f,
            spentAmountVnd = 32_000L,
            portionRating = 4.0f,
            content = "Giá sinh viên, phần ăn khá đầy đặn, phù hợp ăn trưa gần trường.",
            isVerifiedCheckin = true
        )
    )
)

@Preview(showBackground = true, name = "Quick Info Sheet - Light")
@Composable
private fun NearbyQuickInfoLightPreview() {
    StudentTheme(darkTheme = false) {
        Surface(color = StudentTheme.colors.bottomSheet) {
            Box(modifier = Modifier.padding(20.dp)) {
                NearbyQuickInfoContent(
                    place = previewQuickInfoPlace(),
                    refLat = 0.0,
                    refLng = 0.0,
                    preview = previewQuickInfoExtra(),
                    anchorLabel = "UTC",
                    onCloseClick = {},
                    onShareClick = {},
                    onDetailClick = {}
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Quick Info Sheet - Dark")
@Composable
private fun NearbyQuickInfoDarkPreview() {
    StudentTheme(darkTheme = true) {
        Surface(color = StudentTheme.colors.bottomSheet) {
            Box(modifier = Modifier.padding(20.dp)) {
                NearbyQuickInfoContent(
                    place = previewQuickInfoPlace(),
                    refLat = 0.0,
                    refLng = 0.0,
                    preview = previewQuickInfoExtra(),
                    anchorLabel = "UTC",
                    onCloseClick = {},
                    onShareClick = {},
                    onDetailClick = {}
                )
            }
        }
    }
}
