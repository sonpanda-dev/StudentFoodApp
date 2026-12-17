package com.example.studentfood.feature.home.common.components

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import com.example.studentfood.R
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentTheme
import com.example.studentfood.feature.home.StudentDealUiModel
import com.example.studentfood.feature.home.TrendingDishUiModel
import com.example.studentfood.feature.home.TrendingPlaceUiModel

/**
 * Khu vực "Ưu đãi sinh viên" (Student Deals) — chỉ hiển thị khi hệ thống có deal đang còn hiệu lực.
 */
@Composable
fun HomeStudentDealsSection(
    deals: List<StudentDealUiModel>,
    isLoading: Boolean,
    onDealClick: (StudentDealUiModel) -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    if (!isLoading && deals.isEmpty()) return

    Column(modifier = modifier.fillMaxWidth()) {
        HomeSectionHeader(
            title = "Ưu đãi sinh viên hôm nay",
            badgeText = if (deals.isNotEmpty()) "${deals.size} ưu đãi" else null
        )
        Spacer(modifier = Modifier.height(10.dp))
        if (isLoading && deals.isEmpty()) {
            HomePlaceHorizontalShimmer()
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = dimens.spacingL),
                horizontalArrangement = Arrangement.spacedBy(dimens.spacingM)
            ) {
                items(
                    items = deals,
                    key = { "deal_${it.promoId}" },
                    contentType = { "home_student_deal_card" }
                ) { deal ->
                    StudentDealCard(
                        deal = deal,
                        onClick = { onDealClick(deal) }
                    )
                }
            }
        }
    }
}

@Composable
private fun StudentDealCard(
    deal: StudentDealUiModel,
    onClick: () -> Unit
) {
    val dimens = StudentTheme.dimens
    val studentColors = StudentTheme.colors
    Surface(
        modifier = Modifier
            .width(244.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalOffer,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = deal.discountBadge,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onPrimary,
                            maxLines = 1
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                if (!deal.promoCode.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = studentColors.brandSoftContainer
                    ) {
                        Text(
                            text = deal.promoCode,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = studentColors.brandText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = deal.title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(3.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Storefront,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = deal.placeName,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = deal.conditionText,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            val confirmText = if (deal.confirmCount > 0) "${deal.confirmCount} xác nhận còn áp dụng" else null
            val footer = listOfNotNull(deal.expiryText, confirmText).joinToString(" • ")
            if (footer.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = footer,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = studentColors.brandText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Khu vực "Sinh viên đang ăn gì tuần này?" (Campus Food Trending):
 * tập trung hiển thị hàng món ăn đang hot (chạm vào món mở quán bán món đó),
 * không lặp lại danh sách thẻ quán với các mục bên dưới trên Home.
 */
@Composable
fun HomeCampusTrendingSection(
    universityName: String?,
    dishes: List<TrendingDishUiModel>,
    isLoading: Boolean,
    onPlaceClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    if (!isLoading && dishes.isEmpty()) return

    val title = if (!universityName.isNullOrBlank()) {
        "Sinh viên $universityName đang ăn gì?"
    } else {
        "Sinh viên đang ăn gì tuần này?"
    }

    Column(modifier = modifier.fillMaxWidth()) {
        HomeSectionHeader(
            title = title,
            badgeText = if (dishes.isNotEmpty()) "${dishes.size} món hot" else null
        )

        if (isLoading && dishes.isEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            HomePlaceHorizontalShimmer()
            return
        }

        if (dishes.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = dimens.spacingL),
                horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)
            ) {
                items(
                    items = dishes,
                    key = { "dish_${it.itemId}" },
                    contentType = { "home_trending_dish_chip" }
                ) { dish ->
                    TrendingDishChipCard(
                        dish = dish,
                        onClick = { if (dish.placeId.isNotBlank()) onPlaceClick(dish.placeId) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TrendingDishChipCard(
    dish: TrendingDishUiModel,
    onClick: () -> Unit
) {
    val dimens = StudentTheme.dimens
    val context = LocalContext.current
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val placeholderPainter = remember(surfaceVariant) { ColorPainter(surfaceVariant) }
    val modelData: Any = dish.imageUrl.ifBlank { R.drawable.img_place_default }
    val request = remember(context, modelData) {
        ImageRequest.Builder(context)
            .data(modelData)
            .size(96, 96)
            .precision(Precision.INEXACT)
            .error(R.drawable.img_place_default)
            .crossfade(false)
            .build()
    }

    Surface(
        modifier = Modifier
            .width(205.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = request,
                contentDescription = dish.name,
                placeholder = placeholderPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = dish.name,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = dish.placeName,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val meta = buildString {
                    if (!dish.priceText.isNullOrBlank()) append(dish.priceText)
                    if (dish.mentionCount > 0) {
                        if (isNotEmpty()) append(" • ")
                        append("${dish.mentionCount} gợi ý")
                    }
                }
                if (meta.isNotBlank()) {
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun TrendingPlaceCard(
    place: TrendingPlaceUiModel,
    onClick: () -> Unit
) {
    val dimens = StudentTheme.dimens
    val studentColors = StudentTheme.colors
    val context = LocalContext.current
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val placeholderPainter = remember(surfaceVariant) { ColorPainter(surfaceVariant) }
    val modelData: Any = place.coverPhotoUrl.ifBlank { R.drawable.img_place_default }
    val request = remember(context, modelData) {
        ImageRequest.Builder(context)
            .data(modelData)
            .size(360, 220)
            .precision(Precision.INEXACT)
            .error(R.drawable.img_place_default)
            .crossfade(false)
            .build()
    }

    Surface(
        modifier = Modifier
            .width(196.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(6.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(106.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(surfaceVariant)
            ) {
                AsyncImage(
                    model = request,
                    contentDescription = place.name,
                    placeholder = placeholderPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.62f))
                        .padding(horizontal = 7.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = Color(0xFFFFB300),
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = place.reason,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Column(modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)) {
                Text(
                    text = place.name,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = studentColors.starGold,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = place.ratingText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (!place.priceText.isNullOrBlank()) {
                        Text(
                            text = " • ${place.priceText}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = place.address,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Home Deals & Trending - Light")
@Composable
private fun HomeDiscoverySectionsPreview() {
    StudentTheme(darkTheme = false) {
        StudentAmbientBackground {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                HomeStudentDealsSection(
                    deals = listOf(
                        StudentDealUiModel(
                            promoId = "p1",
                            placeId = "pl1",
                            placeName = "Cơm Gà Xối Mỡ 68",
                            title = "Xuất trình thẻ sinh viên giảm 20%",
                            description = null,
                            promoCode = null,
                            discountBadge = "Giảm 20% SV",
                            conditionText = "Áp dụng khi xuất trình thẻ sinh viên tại quán",
                            expiryText = "Đang áp dụng",
                            confirmCount = 18
                        ),
                        StudentDealUiModel(
                            promoId = "p2",
                            placeId = "pl2",
                            placeName = "Trà Sữa Toco Chùa Láng",
                            title = "Khung giờ 14h–17h đồng giá 19K",
                            description = null,
                            promoCode = null,
                            discountBadge = "Đồng giá 19K",
                            conditionText = "Áp dụng trực tiếp tại quán các ngày trong tuần",
                            expiryText = "HSD: 25/12/2026",
                            confirmCount = 12
                        )
                    ),
                    isLoading = false,
                    onDealClick = {}
                )

                HomeCampusTrendingSection(
                    universityName = "UTC",
                    dishes = listOf(
                        TrendingDishUiModel(
                            itemId = "d1",
                            name = "Cơm gà xối mỡ",
                            placeId = "pl1",
                            placeName = "Cơm Gà 68",
                            priceText = "30,000đ",
                            imageUrl = "",
                            mentionCount = 86
                        ),
                        TrendingDishUiModel(
                            itemId = "d2",
                            name = "Bún đậu đầy đủ",
                            placeId = "pl2",
                            placeName = "Bún Đậu Phố Cổ",
                            priceText = "35,000đ",
                            imageUrl = "",
                            mentionCount = 64
                        )
                    ),
                    isLoading = false,
                    onPlaceClick = {}
                )
            }
        }
    }
}
