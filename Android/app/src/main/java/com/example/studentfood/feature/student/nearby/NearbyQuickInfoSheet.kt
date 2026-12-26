package com.example.studentfood.feature.student.nearby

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
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.studentfood.R
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.feature.home.common.resolvePlacePlaceholder
import com.example.studentfood.feature.place.PlaceUiMapper
import com.example.studentfood.feature.place.place_detail.PlaceOpenStatus
import com.example.studentfood.core.ui.theme.StudentBottomSheet
import com.example.studentfood.core.ui.theme.StudentOutlinedSmallButton
import com.example.studentfood.core.ui.theme.StudentPrimaryButton
import com.example.studentfood.core.ui.theme.StudentStatusBadge
import com.example.studentfood.core.ui.theme.StudentTheme
import java.util.Locale

/**
 * BottomSheet thông tin nhanh của một địa điểm khi chọn trên bản đồ hoặc danh sách Lân cận.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NearbyQuickInfoBottomSheet(
    place: Place,
    refLat: Double,
    refLng: Double,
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
    isReportingLiveStatus: Boolean = false,
    onReportLiveStatus: (String) -> Unit = {},
    onCloseClick: () -> Unit,
    onShareClick: () -> Unit,
    onDetailClick: () -> Unit,
    onDirectionsClick: () -> Unit = {}
) {
    val dimens = StudentTheme.dimens
    val studentColors = StudentTheme.colors

    val placeholderRes = remember(place.placeId, place.type) { resolvePlacePlaceholder(place) }
    val avatarUrl = remember(place.placeId) { PlaceUiMapper.getAvatarUrl(place) }
    val placeName = remember(place.placeId, place.name) { PlaceUiMapper.getName(place) }
    val placeAddress = place.address?.takeIf { it.isNotBlank() } ?: "Chưa có địa chỉ"
    val displayType = remember(place.placeId, place.type, place.spotType) {
        place.spotTypeLabel() ?: PlaceUiMapper.getDisplayType(place)?.displayName ?: "Quán ăn"
    }
    val priceText = remember(place.placeId, place.minPrice, place.maxPrice) {
        PlaceUiMapper.formatPriceRange(place)
    }
    val distanceText = remember(place.placeId, refLat, refLng) {
        if (refLat != 0.0 || refLng != 0.0) {
            PlaceUiMapper.getDistanceDisplay(place, refLat, refLng)
        } else {
            null
        }
    }
    val openStatus = remember(
        place.placeId,
        place.openingHours,
        place.openTime,
        place.closeTime,
        place.is24h,
        place.isActive,
        place.liveStatus
    ) {
        PlaceOpenStatus.fromPlace(place)
    }
    val dealBadge = remember(place.placeId, place.activeDealId, place.activeDealTitle, place.activeDealDiscountType, place.activeDealDiscountValue) {
        place.activeDealBadgeText()
    }

    val (statusContainer, statusContent) = when (openStatus.type) {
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

    Column(modifier = Modifier.fillMaxWidth()) {
        // Ảnh cover + badges + nút đóng/chia sẻ
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(168.dp)
                .clip(RoundedCornerShape(dimens.radiusL))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            AsyncImage(
                model = avatarUrl?.ifBlank { placeholderRes } ?: placeholderRes,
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

            // Trạng thái mở cửa + badge ưu đãi SV (nếu có deal thật) ở góc dưới ảnh
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(dimens.spacingS),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StudentStatusBadge(
                    text = openStatus.label,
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

        // Tên quán + icon đối tác xác thực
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

        // Đánh giá + Khoảng cách + Mức giá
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
                Text(
                    text = "• $distanceText",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.tertiary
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
                text = placeAddress,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (priceText.isNotBlank()) {
            Spacer(modifier = Modifier.height(dimens.spacingXs))
            Surface(
                shape = RoundedCornerShape(dimens.radiusS),
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Text(
                    text = "Khoảng giá: $priceText",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        // Mốc tìm đường & khung giờ bán (đặc sản của quán vỉa hè / xe đẩy sinh viên)
        val landmark = place.landmarkHint?.takeIf { it.isNotBlank() }
        val slotsText = place.timeSlotsDisplayText()
        if (landmark != null || slotsText != null) {
            Spacer(modifier = Modifier.height(dimens.spacingS))
            Surface(
                shape = RoundedCornerShape(dimens.radiusM),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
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
    }
}

@Composable
private fun LiveStatusQuickChip(
    label: String,
    selected: Boolean,
    activeBg: androidx.compose.ui.graphics.Color,
    activeFg: androidx.compose.ui.graphics.Color,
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
    name = "Cơm Tấm Sinh Viên 24/7"
    address = "144 Xuân Thủy, Dịch Vọng Hậu, Cầu Giấy, Hà Nội"
    rating = 4.7f
    totalReviews = 96
    minPrice = 25000f
    maxPrice = 45000f
    openingHours = "07:00 - 22:30"
    isActive = true
    type = Place.PlaceType.RESTAURANT
    verificationStatus = Place.VerificationStatus.APPROVED
}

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
                    onCloseClick = {},
                    onShareClick = {},
                    onDetailClick = {}
                )
            }
        }
    }
}
