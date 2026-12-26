package com.example.studentfood.feature.home.common.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import com.example.studentfood.R
import com.example.studentfood.domain.model.place.Category
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.domain.model.place.Place.PlaceType
import com.example.studentfood.feature.home.common.resolvePlacePlaceholder
import com.example.studentfood.feature.place.PlaceUiMapper
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentTheme
import java.util.Locale

/**
 * Thanh tiêu đề trong suốt đặt trên [StudentAmbientBackground] cho các màn hình con trong Home.
 */
@Composable
fun HomeTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    trailingContent: @Composable RowScope.() -> Unit = {}
) {
    val dimens = StudentTheme.dimens
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = dimens.spacingS, vertical = dimens.spacingXs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Quay lại",
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = dimens.spacingXs)
        )
        trailingContent()
    }
}

/**
 * Tiêu đề một section trên màn hình Home — đồng bộ thanh dọc xanh lá với
 * [com.example.studentfood.feature.home.category.HomeCategorySection] và
 * [com.example.studentfood.feature.home.leaderboard.HomeLeaderboardSection].
 */
@Composable
fun HomeSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null,
    badgeText: String? = null
) {
    val dimens = StudentTheme.dimens
    val studentColors = StudentTheme.colors

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = dimens.spacingL),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(16.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (!actionText.isNullOrBlank() && onActionClick != null) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = actionText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = studentColors.brandText
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = studentColors.brandText,
                    modifier = Modifier.size(16.dp)
                )
            }
        } else if (!badgeText.isNullOrBlank()) {
            Surface(
                shape = CircleShape,
                color = studentColors.brandSoftContainer
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = studentColors.brandText,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                )
            }
        }
    }
}

/**
 * Hàng chip lọc nhanh loại địa điểm trên màn hình Home (đồng bộ pill bo tròn xanh lá).
 */
@Composable
fun HomePlaceFilterRow(
    categories: List<Category>,
    selectedCategoryId: String?,
    onFilterSelected: (String?) -> Unit,
    isLoading: Boolean = false,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    if (isLoading) {
        HomeFilterChipShimmer(modifier = modifier)
        return
    }
    val filters = remember(categories) {
        listOf<Pair<String?, String>>(null to "Tất cả") +
            categories.mapNotNull { cat ->
                val id = cat.categoryId ?: return@mapNotNull null
                val label = cat.categoryName?.takeIf { it.isNotBlank() }
                    ?: return@mapNotNull null
                id to label
            }
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val onPrimaryColor = MaterialTheme.colorScheme.onPrimary
    val surfaceColor = MaterialTheme.colorScheme.surface
    val outlineColor = MaterialTheme.colorScheme.outlineVariant
    val onSurfaceVariantColor = MaterialTheme.colorScheme.onSurfaceVariant

    // Dùng LazyRow cho 19 chip (Tất cả + 18 danh mục) để chỉ compose 4-5 chip đang hiện trên màn hình
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = dimens.spacingL),
        horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)
    ) {
        items(
            items = filters,
            key = { it.first ?: "_all_" },
            contentType = { "home_filter_chip" }
        ) { (categoryId, label) ->
            val selected = selectedCategoryId == categoryId
            Box(
                modifier = Modifier
                    .height(34.dp)
                    .clip(CircleShape)
                    .background(if (selected) primaryColor else surfaceColor)
                    .then(
                        if (selected) Modifier
                        else Modifier.border(dimens.borderWidthS, outlineColor, CircleShape)
                    )
                    .clickable { onFilterSelected(categoryId) }
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                    ),
                    color = if (selected) onPrimaryColor else onSurfaceVariantColor,
                    maxLines = 1
                )
            }
        }
    }
}

// ==================== PLACE CARD (bố cục giống item XML gốc) ====================

private val StatusOpenColor = Color(0xFF2E7D32)
private val StatusClosedColor = Color(0xFFD32F2F)
private val PlaceCardShape = RoundedCornerShape(20.dp)
private val HorizontalThumbShape = RoundedCornerShape(16.dp)
private val VerticalThumbShape = RoundedCornerShape(14.dp)

/**
 * UI model bất biến (@Immutable) cho thẻ quán ăn trên màn Home,
 * giúp Compose Compiler bỏ qua (skip) recomposition khi cuộn LazyColumn / LazyRow.
 */
@Immutable
data class HomePlaceCardModel(
    val id: String,
    val name: String,
    val address: String,
    val avatarUrl: String,
    val placeholderRes: Int,
    val ratingText: String,
    val reviewsText: String,
    val distanceText: String?,
    val priceText: String,
    val checkInText: String,
    val statusText: String?,
    val statusOpen: Boolean,
    val tags: List<String>
)

fun Place.toHomePlaceCardModel(userLat: Double, userLng: Double): HomePlaceCardModel {
    val stableId = placeId?.takeIf { it.isNotBlank() } ?: "${name.orEmpty()}_${address.orEmpty()}"
    val resolvedDistance = if (userLat != 0.0 || userLng != 0.0) {
        PlaceUiMapper.getDistanceDisplay(this, userLat, userLng)
    } else {
        null
    }
    val statusBadge = PlaceUiMapper.openStatusBadge(this)
    val discoveryTags = buildList {
        activeDealBadgeText()?.let { add(it) }
        when {
            PlaceUiMapper.matchesBudget(this@toHomePlaceCardModel, 20_000) -> add("Dưới 20K")
            PlaceUiMapper.matchesBudget(this@toHomePlaceCardModel, 30_000) -> add("Dưới 30K")
        }
        if (PlaceUiMapper.closesAfter22h(this@toHomePlaceCardModel)) add("Mở cửa muộn")
        if (PlaceUiMapper.isGroupFriendly(this@toHomePlaceCardModel)) add("Đi nhóm")
        if (PlaceUiMapper.isStudyFriendly(this@toHomePlaceCardModel)) add("Học tập")
    }.take(2)
    return HomePlaceCardModel(
        id = stableId,
        name = PlaceUiMapper.getName(this),
        address = address?.takeIf { it.isNotBlank() } ?: "Chưa có địa chỉ",
        avatarUrl = PlaceUiMapper.getAvatarUrl(this).orEmpty().trim(),
        placeholderRes = resolvePlacePlaceholder(this),
        ratingText = String.format(Locale.getDefault(), "%.1f", rating),
        reviewsText = "(${totalReviews}+)",
        distanceText = resolvedDistance,
        priceText = PlaceUiMapper.formatPriceRange(this),
        checkInText = PlaceUiMapper.getCheckInDisplay(this),
        statusText = statusBadge?.first,
        statusOpen = statusBadge?.second ?: true,
        tags = discoveryTags
    )
}

/** Badge check-in tối bo tròn đặt góc phải dưới của ảnh để không đè lên badge trạng thái. */
@Composable
private fun PlaceCheckInBadge(
    text: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.5f))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(11.dp)
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold
            ),
            color = Color.White,
            maxLines = 1
        )
    }
}

/** Badge trạng thái mở cửa đặt góc trái trên của ảnh quán. */
@Composable
private fun PlaceStatusBadge(
    text: String,
    isOpen: Boolean,
    modifier: Modifier = Modifier
) {
    val bg = if (isOpen) StatusOpenColor else StatusClosedColor
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(5.dp)
                .clip(CircleShape)
                .background(Color.White)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            ),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Chip nhãn khám phá sinh viên (Ưu đãi SV / Mở cửa muộn / Dưới 30K). */
@Composable
private fun PlaceDiscoveryTag(
    text: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = MaterialTheme.colorScheme.onTertiaryContainer,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

/** Dòng: ★ rating  (reviews+) ......... 📍 khoảng cách */
@Composable
private fun PlaceRatingDistanceRow(
    ratingText: String,
    reviewsText: String,
    distanceText: String?,
    ratingBold: Boolean,
    modifier: Modifier = Modifier
) {
    val studentColors = StudentTheme.colors
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Rounded.Star,
            contentDescription = null,
            tint = studentColors.starGold,
            modifier = Modifier.size(13.dp)
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = ratingText,
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 11.5.sp,
                fontWeight = if (ratingBold) FontWeight.Bold else FontWeight.Normal
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = reviewsText,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
            color = StatusOpenColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (!distanceText.isNullOrBlank()) {
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Rounded.LocationOn,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = distanceText,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

/**
 * Ảnh thumbnail tối ưu hiệu năng cuộn: luôn giải mã & downscale bất đồng bộ qua Coil
 * (kể cả ảnh drawable fallback `img_banner*.png`), tuyệt đối không gọi `painterResource`
 * đồng bộ trên Main Thread cho bitmap lớn để tránh drop frame khi cuộn nhanh.
 */
@Composable
private fun PlaceThumbnailImage(
    avatarUrl: String,
    placeholderRes: Int,
    contentDescription: String,
    targetWidthPx: Int,
    targetHeightPx: Int,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val placeholderPainter = remember(surfaceVariant) { ColorPainter(surfaceVariant) }
    val modelData: Any = avatarUrl.ifEmpty { placeholderRes }
    val request = remember(context, modelData, placeholderRes, targetWidthPx, targetHeightPx) {
        ImageRequest.Builder(context)
            .data(modelData)
            .size(targetWidthPx, targetHeightPx)
            .precision(Precision.INEXACT)
            .apply {
                if (avatarUrl.isEmpty()) {
                    memoryCacheKey("place_default_${placeholderRes}_${targetWidthPx}x${targetHeightPx}")
                }
            }
            .error(placeholderRes)
            .crossfade(false)
            .build()
    }
    AsyncImage(
        model = request,
        contentDescription = contentDescription,
        placeholder = placeholderPainter,
        contentScale = ContentScale.Crop,
        modifier = modifier
    )
}

/** Thẻ quán ăn nằm ngang siêu nhẹ (flat Column thay Surface, dùng model @Immutable). */
@Composable
fun HomePlaceHorizontalCard(
    card: HomePlaceCardModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens

    Column(
        modifier = modifier
            .width(155.dp)
            .clip(PlaceCardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant, PlaceCardShape)
            .clickable(onClick = onClick)
            .padding(4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(108.dp)
                .clip(HorizontalThumbShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            PlaceThumbnailImage(
                avatarUrl = card.avatarUrl,
                placeholderRes = card.placeholderRes,
                contentDescription = card.name,
                targetWidthPx = 360,
                targetHeightPx = 240,
                modifier = Modifier.fillMaxSize()
            )
            if (!card.statusText.isNullOrBlank()) {
                PlaceStatusBadge(
                    text = card.statusText,
                    isOpen = card.statusOpen,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                )
            }
            if (card.checkInText.isNotBlank()) {
                PlaceCheckInBadge(
                    text = card.checkInText,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                )
            }
        }

        Column(modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)) {
            Text(
                text = card.name,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = card.address,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            PlaceRatingDistanceRow(
                ratingText = card.ratingText,
                reviewsText = card.reviewsText,
                distanceText = card.distanceText,
                ratingBold = false
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = card.priceText,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = StatusClosedColor,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/** Overload tương thích ngược cho các màn hình truyền trực tiếp [Place]. */
@Composable
fun HomePlaceHorizontalCard(
    place: Place,
    userLat: Double,
    userLng: Double,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val card = remember(place.placeId, place.rating, place.totalReviews, place.checkInCount, userLat, userLng) {
        place.toHomePlaceCardModel(userLat, userLng)
    }
    HomePlaceHorizontalCard(card = card, onClick = onClick, modifier = modifier)
}

/** Thẻ quán ăn dạng danh sách dọc siêu nhẹ (flat Row thay Surface, dùng model @Immutable). */
@Composable
fun HomePlaceVerticalCard(
    card: HomePlaceCardModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(PlaceCardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant, PlaceCardShape)
            .clickable(onClick = onClick)
            .padding(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(VerticalThumbShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            PlaceThumbnailImage(
                avatarUrl = card.avatarUrl,
                placeholderRes = card.placeholderRes,
                contentDescription = card.name,
                targetWidthPx = 220,
                targetHeightPx = 220,
                modifier = Modifier.fillMaxSize()
            )
            if (!card.statusText.isNullOrBlank()) {
                PlaceStatusBadge(
                    text = card.statusText,
                    isOpen = card.statusOpen,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(4.dp)
                )
            }
            if (card.checkInText.isNotBlank()) {
                PlaceCheckInBadge(
                    text = card.checkInText,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(dimens.spacingM))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = card.name,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = card.address,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            PlaceRatingDistanceRow(
                ratingText = card.ratingText,
                reviewsText = card.reviewsText,
                distanceText = card.distanceText,
                ratingBold = true
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = card.priceText,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = StatusClosedColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (card.tags.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    card.tags.forEach { tag ->
                        PlaceDiscoveryTag(text = tag)
                    }
                }
            }
        }
    }
}

/** Overload tương thích ngược cho các màn hình truyền trực tiếp [Place]. */
@Composable
fun HomePlaceVerticalCard(
    place: Place,
    userLat: Double,
    userLng: Double,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val card = remember(place.placeId, place.rating, place.totalReviews, place.checkInCount, userLat, userLng) {
        place.toHomePlaceCardModel(userLat, userLng)
    }
    HomePlaceVerticalCard(card = card, onClick = onClick, modifier = modifier)
}

// ==================== PREVIEWS ====================

private fun previewPlace(
    id: String = "1",
    name: String = "Bún Đậu Mắm Tôm Phố Cổ",
    address: String = "12 Xuân Thủy, Cầu Giấy, Hà Nội",
    rating: Float = 4.8f,
    reviews: Int = 128
): Place = Place().apply {
    placeId = id
    this.name = name
    this.address = address
    this.rating = rating
    totalReviews = reviews
    minPrice = 30000f
    maxPrice = 55000f
    checkInCount = 42
    type = PlaceType.RESTAURANT
    verificationStatus = Place.VerificationStatus.APPROVED
}

@Preview(showBackground = true, name = "Home Place Cards - Light")
@Composable
private fun HomePlaceCardsLightPreview() {
    StudentTheme(darkTheme = false) {
        StudentAmbientBackground {
            Column(
                modifier = Modifier.padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HomeSectionHeader(title = "Được đánh giá cao", actionText = "Xem tất cả", onActionClick = {})
                HomePlaceFilterRow(
                    categories = emptyList(),
                    selectedCategoryId = null,
                    onFilterSelected = {},
                    isLoading = false
                )
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HomePlaceHorizontalCard(place = previewPlace(), userLat = 21.03, userLng = 105.78, onClick = {})
                }
                HomePlaceVerticalCard(
                    place = previewPlace(),
                    userLat = 21.03,
                    userLng = 105.78,
                    onClick = {},
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Home Place Cards - Dark")
@Composable
private fun HomePlaceCardsDarkPreview() {
    StudentTheme(darkTheme = true) {
        StudentAmbientBackground {
            Column(
                modifier = Modifier.padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HomePlaceVerticalCard(place = previewPlace(), userLat = 0.0, userLng = 0.0, onClick = {})
            }
        }
    }
}