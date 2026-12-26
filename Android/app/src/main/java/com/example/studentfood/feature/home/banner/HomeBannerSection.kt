package com.example.studentfood.feature.home.banner

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.studentfood.domain.model.common.Weather
import com.example.studentfood.feature.home.common.components.HomeBannerShimmer
import com.example.studentfood.feature.home.weather.WeatherUiMapper
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentTheme
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.Locale
import kotlin.math.absoluteValue
import kotlin.math.roundToInt

@Composable
fun HomeBannerSection(
    banners: List<BannerItem>,
    weather: Weather?,
    isLoading: Boolean,
    onWeatherClick: (Weather) -> Unit,
    onBannerClick: (BannerItem) -> Unit,
    modifier: Modifier = Modifier,
    userName: String? = null,
    universityName: String? = null,
    onChangeLocationClick: () -> Unit = {},
    initialPage: Int = 0,
    onPageSettled: ((Int) -> Unit)? = null,
    isParentScrolling: () -> Boolean = { false }
) {
    val dimens = StudentTheme.dimens
    val combinedItems = remember(banners, weather) {
        buildList {
            add(BannerItem.createGreetingItem())
            if (weather != null) {
                BannerItem.createWeatherItem(weather)?.let { add(it) }
            }
            addAll(banners)
        }
    }

    if (combinedItems.isEmpty()) {
        if (isLoading) {
            HomeBannerShimmer(modifier = modifier)
        }
        return
    }

    val safeInitialPage = initialPage.coerceIn(0, (combinedItems.size - 1).coerceAtLeast(0))
    val pagerState = rememberPagerState(initialPage = safeInitialPage, pageCount = { combinedItems.size })

    // Không đọc pagerState.currentPage / isScrollInProgress trong body để tránh recompose cả Banner khi trượt
    LaunchedEffect(pagerState, combinedItems.size) {
        if (combinedItems.size <= 1) return@LaunchedEffect
        while (true) {
            val currentIdx = pagerState.currentPage
            onPageSettled?.invoke(currentIdx)
            val currentItem = combinedItems.getOrNull(currentIdx)
            val slideDelay = if (currentItem?.isWeather == true || currentItem?.isGreeting == true) 5000L else 3500L
            delay(slideDelay)
            if (!isParentScrolling() && !pagerState.isScrollInProgress) {
                val nextPage = (pagerState.currentPage + 1) % combinedItems.size
                pagerState.animateScrollToPage(nextPage)
                onPageSettled?.invoke(nextPage)
            }
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = dimens.spacingL),
            pageSpacing = dimens.spacingM,
            beyondViewportPageCount = 0,
            key = { page -> combinedItems[page].id ?: "banner_$page" },
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
        ) { page ->
            val item = combinedItems[page]

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val pageOffset = (
                            (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                        ).absoluteValue
                        scaleY = 0.94f + (1f - pageOffset.coerceIn(0f, 1f)) * 0.06f
                    }
            ) {
                when {
                    item.isGreeting -> {
                        StudentGreetingBannerCard(
                            userName = userName,
                            universityName = universityName,
                            onChangeLocationClick = onChangeLocationClick
                        )
                    }
                    item.isWeather && item.weatherData != null -> {
                        WeatherBannerCard(
                            weather = item.weatherData!!,
                            onClick = { onWeatherClick(item.weatherData!!) }
                        )
                    }
                    else -> {
                        PromoBannerCard(
                            banner = item,
                            onClick = { onBannerClick(item) }
                        )
                    }
                }
            }
        }

        if (combinedItems.size > 1) {
            Spacer(modifier = Modifier.height(dimens.spacingS))
            BannerPageIndicator(
                pagerState = pagerState,
                count = combinedItems.size
            )
        }
    }
}

/** Tách riêng scope indicator để khi đổi trang chỉ recompose hàng chấm nhỏ, không recompose cả Pager. */
@Composable
private fun BannerPageIndicator(
    pagerState: PagerState,
    count: Int
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val currentPage = pagerState.currentPage
        repeat(count) { index ->
            val isSelected = currentPage == index
            val width by animateDpAsState(
                targetValue = if (isSelected) 18.dp else 6.dp,
                animationSpec = tween(220),
                label = "banner_dot_width"
            )
            Box(
                modifier = Modifier
                    .height(6.dp)
                    .width(width)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) {
                            MaterialTheme.colorScheme.tertiary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant
                        }
                    )
            )
        }
    }
}

@Composable
private fun StudentGreetingBannerCard(
    userName: String?,
    universityName: String?,
    onChangeLocationClick: () -> Unit
) {
    val dimens = StudentTheme.dimens
    val hour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
    val greetingPrefix = remember(hour) {
        when (hour) {
            in 5..10 -> "Chào buổi sáng"
            in 11..13 -> "Chào buổi trưa"
            in 14..17 -> "Chào buổi chiều"
            else -> "Chào buổi tối"
        }
    }
    val headline = remember(greetingPrefix, userName, universityName) {
        when {
            !universityName.isNullOrBlank() -> "$greetingPrefix, sinh viên $universityName!"
            !userName.isNullOrBlank() -> "$greetingPrefix, $userName!"
            else -> "$greetingPrefix! Hôm nay ăn gì?"
        }
    }
    val subtitle = remember(universityName) {
        if (!universityName.isNullOrBlank()) {
            "Hôm nay bạn muốn ăn gì? Khám phá món ngon quanh $universityName."
        } else {
            "Hôm nay bạn muốn ăn gì? Khám phá quán ngon hợp túi tiền quanh bạn."
        }
    }
    val gradientColors = remember(hour) {
        when (hour) {
            in 5..10 -> listOf(Color(0xFF1B7F5C), Color(0xFF38B27A))
            in 11..13 -> listOf(Color(0xFF2D6A4F), Color(0xFF52B788))
            in 14..17 -> listOf(Color(0xFF1F6E6C), Color(0xFF3FA796))
            else -> listOf(Color(0xFF1E3A5F), Color(0xFF345B8A))
        }
    }
    val gradientBrush = remember(gradientColors) { Brush.linearGradient(gradientColors) }
    val badgeIcon = if (!universityName.isNullOrBlank()) Icons.Rounded.School else Icons.Rounded.LocationOn
    val heroIcon = if (!universityName.isNullOrBlank()) Icons.Rounded.School else Icons.Rounded.Restaurant

    Surface(
        onClick = onChangeLocationClick,
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(dimens.radiusXl),
        shadowElevation = 0.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradientBrush)
                .padding(dimens.spacingL)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 24.dp, y = (-24).dp)
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.10f))
            )

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.2f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = badgeIcon,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = universityName?.takeIf { it.isNotBlank() } ?: "StudentFood Campus",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = headline,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(dimens.spacingM))

                    Icon(
                        imageVector = heroIcon,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.92f),
                        modifier = Modifier.size(48.dp)
                    )
                }

                // Chip đổi nhanh khu vực (đồng bộ CTA chip của WeatherBannerCard)
                Surface(
                    onClick = onChangeLocationClick,
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (!universityName.isNullOrBlank()) {
                                "Đổi khu vực • $universityName"
                            } else {
                                "Đổi nhanh khu vực"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherBannerCard(
    weather: Weather,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val dimens = StudentTheme.dimens
    val weatherUi = remember(weather) {
        WeatherUiMapper.mapWeatherDomainToUi(weather, context, false)
    }
    val isNight = remember(weather) { WeatherUiMapper.isCurrentlyNight(weather) }
    val conditionUpper = remember(weather.condition) {
        weather.condition.orEmpty().uppercase(Locale.getDefault())
    }
    val (headline, subtext) = remember(conditionUpper, weather.temperature, isNight) {
        when {
            conditionUpper.contains("RAIN") || conditionUpper.contains("DRIZZLE") || conditionUpper.contains("STORM") ->
                "Trời mưa se lạnh" to "Làm bát phở nóng hay nồi lẩu mini ấm bụng ngay!"
            weather.temperature >= 33f ->
                "Nắng nóng oi bức" to "Giải nhiệt ngày hè với trà sữa, nước ép mát lạnh!"
            weather.temperature <= 19f ->
                "Trời trở lạnh rồi" to "Phở nóng hổi hay đồ nướng thơm lừng ấm bụng nào!"
            isNight ->
                "Bữa tối thảnh thơi" to "Tự thưởng cho mình bữa ăn ấm cúng tối nay nhé!"
            else ->
                "Hôm nay ăn gì nhỉ?" to "Khám phá ngay thực đơn gợi ý món hợp vibe hôm nay!"
        }
    }
    val gradientColors = remember(conditionUpper, weather.temperature, isNight) {
        when {
            conditionUpper.contains("STORM") || conditionUpper.contains("RAIN") || conditionUpper.contains("DRIZZLE") ->
                listOf(Color(0xFF2B4C7E), Color(0xFF4A78A8))
            isNight ->
                listOf(Color(0xFF1E293B), Color(0xFF334155))
            weather.temperature >= 33f ->
                listOf(Color(0xFFE67E22), Color(0xFFF39C12))
            weather.temperature <= 19f ->
                listOf(Color(0xFF1E6091), Color(0xFF34A0A4))
            else ->
                listOf(Color(0xFF2D6A4F), Color(0xFF52B788))
        }
    }
    val weatherIcon: ImageVector = remember(conditionUpper, isNight) {
        when {
            conditionUpper.contains("STORM") -> Icons.Rounded.Thunderstorm
            conditionUpper.contains("RAIN") || conditionUpper.contains("DRIZZLE") -> Icons.Rounded.WaterDrop
            conditionUpper.contains("SNOW") -> Icons.Rounded.AcUnit
            conditionUpper.contains("CLOUD") -> Icons.Rounded.Cloud
            isNight -> Icons.Rounded.NightsStay
            else -> Icons.Rounded.WbSunny
        }
    }

    val gradientBrush = remember(gradientColors) { Brush.linearGradient(gradientColors) }

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(dimens.radiusXl),
        shadowElevation = 0.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradientBrush)
                .padding(dimens.spacingL)
        ) {
            // Subtle decorative ambient circle
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 24.dp, y = (-24).dp)
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.10f))
            )

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${weather.temperature.roundToInt()}°C",
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "${weatherUi.cityName.orEmpty()} • ${weatherUi.weatherDescription.orEmpty()}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = headline,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = subtext,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(dimens.spacingM))

                    Icon(
                        imageVector = weatherIcon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(52.dp)
                    )
                }

                // Explore CTA chip
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Xem gợi ý món hợp thời tiết",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PromoBannerCard(
    banner: BannerItem,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val dimens = StudentTheme.dimens
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val placeholderPainter = remember(surfaceVariant) { ColorPainter(surfaceVariant) }
    val model = remember(banner.id, banner.imageUrl, banner.imageResId, banner.imageValue) {
        banner.getImageSource(context) ?: R.drawable.img_banner1
    }
    val imageRequest = remember(context, model) {
        ImageRequest.Builder(context)
            .data(model)
            .size(960, 480)
            .precision(Precision.INEXACT)
            .error(R.drawable.img_banner1)
            .crossfade(false)
            .build()
    }

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(dimens.radiusXl),
        color = surfaceVariant,
        border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 0.dp
    ) {
        AsyncImage(
            model = imageRequest,
            contentDescription = banner.title ?: "Banner ưu đãi",
            placeholder = placeholderPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

// ==================== PREVIEWS ====================

@Preview(showBackground = true, name = "Home Banner - Greeting (UTC) - Light")
@Composable
private fun HomeBannerLightPreview() {
    StudentTheme(darkTheme = false) {
        StudentAmbientBackground {
            HomeBannerSection(
                banners = listOf(
                    BannerItem("1", R.drawable.img_banner1),
                    BannerItem("2", R.drawable.img_banner4)
                ),
                weather = Weather(
                    temperature = 27.5f,
                    humidity = 70f,
                    condition = "Clear",
                    description = "Trời quang",
                    cityName = "Hà Nội",
                    sunrise = 0L,
                    sunset = 0L,
                    timestamp = 0L,
                    lat = 21.0285,
                    lon = 105.8542
                ),
                isLoading = false,
                onWeatherClick = {},
                onBannerClick = {},
                userName = "Nguyễn Việt Sơn",
                universityName = "UTC",
                onChangeLocationClick = {},
                initialPage = 0,
                modifier = Modifier.padding(vertical = 12.dp)
            )
        }
    }
}

@Preview(showBackground = true, name = "Home Banner - Greeting (No Uni) - Dark")
@Composable
private fun HomeBannerDarkPreview() {
    StudentTheme(darkTheme = true) {
        StudentAmbientBackground {
            HomeBannerSection(
                banners = listOf(BannerItem("1", R.drawable.img_banner1)),
                weather = Weather(
                    temperature = 18.0f,
                    humidity = 85f,
                    condition = "Rain",
                    description = "Mưa nhẹ",
                    cityName = "Hà Nội",
                    sunrise = 0L,
                    sunset = 0L,
                    timestamp = 0L,
                    lat = 21.0285,
                    lon = 105.8542
                ),
                isLoading = false,
                onWeatherClick = {},
                onBannerClick = {},
                userName = "Minh Anh",
                universityName = null,
                onChangeLocationClick = {},
                initialPage = 0,
                modifier = Modifier.padding(vertical = 12.dp)
            )
        }
    }
}

@Preview(showBackground = true, name = "Home Banner - Weather Slide")
@Composable
private fun HomeBannerWeatherSlidePreview() {
    StudentTheme(darkTheme = false) {
        StudentAmbientBackground {
            HomeBannerSection(
                banners = listOf(BannerItem("1", R.drawable.img_banner1)),
                weather = Weather(
                    temperature = 27.5f,
                    humidity = 70f,
                    condition = "Clear",
                    description = "Trời quang",
                    cityName = "Hà Nội",
                    sunrise = 0L,
                    sunset = 0L,
                    timestamp = 0L,
                    lat = 21.0285,
                    lon = 105.8542
                ),
                isLoading = false,
                onWeatherClick = {},
                onBannerClick = {},
                userName = "Nguyễn Việt Sơn",
                universityName = "UTC",
                initialPage = 1,
                modifier = Modifier.padding(vertical = 12.dp)
            )
        }
    }
}
