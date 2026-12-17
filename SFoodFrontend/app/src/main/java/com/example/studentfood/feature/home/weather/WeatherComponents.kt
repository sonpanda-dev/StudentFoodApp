package com.example.studentfood.feature.home.weather

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.studentfood.R
import com.example.studentfood.core.ui.theme.StudentTheme
import com.example.studentfood.domain.model.common.WeatherFoodSuggestionItem
import com.example.studentfood.feature.home.common.components.HomeShimmerBox
import com.example.studentfood.feature.home.common.components.rememberHomeShimmerBrush
import java.util.Locale

/**
 * Biểu tượng thời tiết có hiệu ứng chuyển động Compose:
 * - [WeatherUiState.AnimationType.SUN]: xoay tròn liên tục 360° (6000ms).
 * - [WeatherUiState.AnimationType.CLOUD]: trôi ngang nhẹ nhàng (-12..12px, 6000ms).
 * - [WeatherUiState.AnimationType.RAIN]: nhấp nhô theo chiều dọc (-8..8px, 1400ms).
 */
@Composable
fun AnimatedWeatherIcon(
    @DrawableRes iconRes: Int,
    animationType: WeatherUiState.AnimationType?,
    modifier: Modifier = Modifier,
    size: Dp = 72.dp,
    tint: Color = Color.Unspecified
) {
    val safeIcon = if (iconRes != 0) iconRes else R.drawable.ic_weather_cloud
    val animModifier = when (animationType) {
        WeatherUiState.AnimationType.SUN -> {
            val transition = rememberInfiniteTransition(label = "weather_sun")
            val rotation by transition.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 6000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "sun_rotation"
            )
            Modifier.graphicsLayer { rotationZ = rotation }
        }
        WeatherUiState.AnimationType.CLOUD -> {
            val transition = rememberInfiniteTransition(label = "weather_cloud")
            val offsetX by transition.animateFloat(
                initialValue = -10f,
                targetValue = 10f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 6000, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "cloud_sway"
            )
            Modifier.graphicsLayer { translationX = offsetX }
        }
        WeatherUiState.AnimationType.RAIN -> {
            val transition = rememberInfiniteTransition(label = "weather_rain")
            val offsetY by transition.animateFloat(
                initialValue = -6f,
                targetValue = 6f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 1400, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "rain_bounce"
            )
            Modifier.graphicsLayer { translationY = offsetY }
        }
        else -> Modifier
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(safeIcon),
            contentDescription = null,
            tint = tint,
            modifier = Modifier
                .size(size)
                .then(animModifier)
        )
    }
}

/**
 * Nền gradient đồng bộ 100% bảng màu hiện đại với [WeatherBannerCard] ngoài màn Home.
 */
fun weatherGradientBrush(@DrawableRes backgroundRes: Int): Brush {
    val colors = when (backgroundRes) {
        R.drawable.bg_weather_sunny -> listOf(
            Color(0xFFE67E22),
            Color(0xFFF39C12)
        )
        R.drawable.bg_weather_rain -> listOf(
            Color(0xFF2B4C7E),
            Color(0xFF4A78A8)
        )
        R.drawable.bg_weather_night -> listOf(
            Color(0xFF1E293B),
            Color(0xFF334155)
        )
        else -> listOf(
            Color(0xFF2D6A4F),
            Color(0xFF52B788)
        )
    }
    return Brush.linearGradient(colors = colors)
}

/**
 * Thẻ Header thời tiết chi tiết đồng bộ style phẳng (0.dp elevation) và gradient với Home.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WeatherDetailHeaderCard(
    cityName: String,
    tempText: String,
    description: String,
    humidityText: String,
    feelsLikeText: String?,
    profileLine: String,
    @DrawableRes weatherIconRes: Int,
    @DrawableRes backgroundRes: Int,
    animationType: WeatherUiState.AnimationType?,
    isNight: Boolean,
    onRefreshClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    val effectiveBgRes = if (isNight) R.drawable.bg_weather_night else backgroundRes
    val chipBgColor = Color.White.copy(alpha = 0.18f)
    val bannerBgColor = Color.White.copy(alpha = 0.16f)

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent,
        shadowElevation = 0.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(weatherGradientBrush(effectiveBgRes))
        ) {
            // Vòng tròn trang trí mờ giống WeatherBannerCard trên Home
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 28.dp, y = (-28).dp)
                    .size(136.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.10f))
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimens.spacingL)
            ) {
                // Hàng vị trí + nút làm mới
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = cityName.ifBlank { "Vị trí hiện tại" },
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.18f),
                        shadowElevation = 0.dp
                    ) {
                        IconButton(
                            onClick = onRefreshClick,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Cập nhật thời tiết",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(dimens.spacingM))

                // Khu vực Hero: Icon động + Nhiệt độ + Mô tả + Chips độ ẩm / cảm giác
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AnimatedWeatherIcon(
                        iconRes = weatherIconRes,
                        animationType = animationType,
                        size = 74.dp
                    )
                    Spacer(modifier = Modifier.width(dimens.spacingL))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tempText.ifBlank { "--°C" },
                            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White
                        )
                        if (description.isNotBlank()) {
                            Text(
                                text = description,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White.copy(alpha = 0.92f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (humidityText.isNotBlank()) {
                                WeatherMetricChip(
                                    icon = Icons.Rounded.WaterDrop,
                                    text = humidityText,
                                    containerColor = chipBgColor,
                                    textColor = Color.White
                                )
                            }
                            if (!feelsLikeText.isNullOrBlank()) {
                                WeatherMetricChip(
                                    icon = Icons.Rounded.Thermostat,
                                    text = feelsLikeText,
                                    containerColor = chipBgColor,
                                    textColor = Color.White
                                )
                            }
                        }
                    }
                }

                // Divider + Banner gợi ý nhóm món theo thời tiết
                if (profileLine.isNotBlank()) {
                    Spacer(modifier = Modifier.height(dimens.spacingM))
                    HorizontalDivider(thickness = 0.5.dp, color = Color.White.copy(alpha = 0.25f))
                    Spacer(modifier = Modifier.height(dimens.spacingS))
                    Surface(
                        shape = RoundedCornerShape(dimens.radiusM),
                        color = bannerBgColor,
                        shadowElevation = 0.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = profileLine,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherMetricChip(
    icon: ImageVector,
    text: String,
    containerColor: Color,
    textColor: Color
) {
    Surface(
        shape = CircleShape,
        color = containerColor,
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Thẻ một món ăn gợi ý theo thời tiết đồng bộ style card phẳng (0.dp elevation + viền mảnh).
 */
@Composable
fun WeatherFoodSuggestionCard(
    item: WeatherFoodSuggestionItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    val menu = item.menuItem
    val foodName = menu?.getName()?.takeIf { it.isNotBlank() } ?: "Món gợi ý"
    val priceText = menu?.getFormattedPrice().orEmpty()
    val ratingText = String.format(Locale.getDefault(), "%.1f", menu?.rating ?: 0.0)
    val imageUrl = menu?.imageUrl?.takeIf { it.isNotBlank() }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = imageUrl ?: R.drawable.ic_placeholder,
                contentDescription = foodName,
                placeholder = painterResource(R.drawable.ic_placeholder),
                error = painterResource(R.drawable.ic_placeholder),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(76.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = foodName,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.restaurantName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (priceText.isNotBlank()) {
                            Text(
                                text = priceText,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = StudentTheme.colors.starGold,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = ratingText,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    if (item.distanceLabel.isNotBlank()) {
                        Surface(
                            shape = CircleShape,
                            color = StudentTheme.colors.brandSoftContainer,
                            shadowElevation = 0.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = item.distanceLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = StudentTheme.colors.brandText,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Khung Shimmer có chuyển động đồng bộ với Home & Profile khi tải món gợi ý theo thời tiết.
 */
@Composable
fun WeatherFoodSuggestionShimmerCard(modifier: Modifier = Modifier) {
    val dimens = StudentTheme.dimens
    val brush = rememberHomeShimmerBrush()

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 0.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HomeShimmerBox(
                modifier = Modifier.size(76.dp),
                shape = RoundedCornerShape(14.dp),
                brush = brush
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HomeShimmerBox(
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .height(15.dp),
                    shape = RoundedCornerShape(6.dp),
                    brush = brush
                )
                HomeShimmerBox(
                    modifier = Modifier
                        .fillMaxWidth(0.55f)
                        .height(12.dp),
                    shape = RoundedCornerShape(6.dp),
                    brush = brush
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    HomeShimmerBox(
                        modifier = Modifier
                            .width(84.dp)
                            .height(14.dp),
                        shape = RoundedCornerShape(6.dp),
                        brush = brush
                    )
                    HomeShimmerBox(
                        modifier = Modifier
                            .width(58.dp)
                            .height(18.dp),
                        shape = CircleShape,
                        brush = brush
                    )
                }
            }
        }
    }
}
