package com.example.studentfood.feature.home.weather

import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.asFlow
import com.example.studentfood.R
import com.example.studentfood.core.common.UiState
import com.example.studentfood.core.ui.components.StudentEmptyState
import com.example.studentfood.core.ui.components.StudentTopBar
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentTheme
import com.example.studentfood.domain.model.common.WeatherFoodSuggestionItem
import com.example.studentfood.domain.model.place.MenuItem
import com.example.studentfood.feature.home.header.location.LocationViewModel
import kotlin.math.roundToInt

/**
 * Stateful Compose Route cho màn hình Gợi ý món ăn theo thời tiết.
 */
@Composable
fun WeatherFoodSuggestionRoute(
    viewModel: WeatherSuggestionViewModel,
    locationViewModel: LocationViewModel,
    weatherViewModel: WeatherViewModel,
    initialLat: Double,
    initialLng: Double,
    initialCityName: String?,
    onBack: () -> Unit,
    onPlaceClick: (placeId: String, distanceLabel: String?) -> Unit
) {
    val context = LocalContext.current

    val selectedLatLng by remember(locationViewModel) { locationViewModel.getSelectedLatLng().asFlow() }
        .collectAsState(initial = locationViewModel.getSelectedLatLng().value)
    val weatherUiState by remember(weatherViewModel) { weatherViewModel.getWeatherUiState().asFlow() }
        .collectAsState(initial = weatherViewModel.getWeatherUiState().value)
    val header by remember(viewModel) { viewModel.getHeader().asFlow() }
        .collectAsState(initial = viewModel.getHeader().value)
    val moodText by remember(viewModel) { viewModel.getMoodText().asFlow() }
        .collectAsState(initial = viewModel.getMoodText().value.orEmpty())
    val suggestionsRes by remember(viewModel) { viewModel.getSuggestions().asFlow() }
        .collectAsState(initial = viewModel.getSuggestions().value)

    // Khởi tạo tải dữ liệu thời tiết & gợi ý món lần đầu
    LaunchedEffect(Unit) {
        viewModel.setLocationViewModel(locationViewModel)
        val cached = weatherViewModel.getWeatherUiState().value?.data
        val lat = if (initialLat != 0.0) initialLat else selectedLatLng?.latitude ?: 0.0
        val lng = if (initialLng != 0.0) initialLng else selectedLatLng?.longitude ?: 0.0
        if (cached != null) {
            val city = initialCityName?.takeIf { it.isNotBlank() } ?: cached.cityName
            viewModel.loadWithData(cached, city, lat, lng)
        } else if (lat != 0.0 && lng != 0.0) {
            weatherViewModel.getWeatherByLocation(lat, lng, false)
        } else {
            locationViewModel.startLocationUpdates()
        }
    }

    // Đồng bộ lại thời tiết khi tọa độ người dùng thay đổi từ LocationViewModel
    LaunchedEffect(selectedLatLng) {
        val loc = selectedLatLng ?: return@LaunchedEffect
        if (loc.latitude != 0.0 || loc.longitude != 0.0) {
            if (weatherViewModel.getWeatherUiState().value?.data == null) {
                weatherViewModel.getWeatherByLocation(loc.latitude, loc.longitude, false)
            }
        }
    }

    // Cập nhật gợi ý món mỗi khi WeatherViewModel trả về dữ liệu thời tiết mới
    LaunchedEffect(weatherUiState) {
        val state = weatherUiState ?: return@LaunchedEffect
        if (state.status == UiState.Status.SUCCESS && state.data != null) {
            val weather = state.data!!
            val lat = selectedLatLng?.latitude?.takeIf { it != 0.0 } ?: initialLat
            val lng = selectedLatLng?.longitude?.takeIf { it != 0.0 } ?: initialLng
            if (header == null) {
                val city = initialCityName?.takeIf { it.isNotBlank() } ?: weather.cityName
                viewModel.loadWithData(weather, city, lat, lng)
            } else {
                viewModel.updateWeatherData(weather)
            }
        }
    }

    // Thông báo lỗi nếu có
    LaunchedEffect(suggestionsRes) {
        val res = suggestionsRes ?: return@LaunchedEffect
        if (res.isError && !res.message.isNullOrBlank()) {
            Toast.makeText(context, res.message, Toast.LENGTH_LONG).show()
        }
    }

    val currentWeather = weatherUiState?.data
    val mappedWeather = remember(currentWeather) {
        WeatherUiMapper.mapWeatherDomainToUi(
            currentWeather,
            context,
            weatherUiState?.status == UiState.Status.LOADING
        )
    }

    val isLoadingSuggestions = suggestionsRes == null || suggestionsRes?.isLoading == true
    val items = remember(suggestionsRes) {
        suggestionsRes?.data?.filterNotNull().orEmpty()
    }

    val feelsLikeText = remember(currentWeather?.temperature) {
        currentWeather?.let { "Cảm giác ${it.temperature.roundToInt()}°C" }
    }

    WeatherFoodSuggestionScreen(
        cityName = header?.cityDisplayName?.takeIf { it.isNotBlank() }
            ?: mappedWeather.cityName.orEmpty(),
        tempText = header?.tempLine?.takeIf { it.isNotBlank() }
            ?: currentWeather?.let { "${it.temperature.roundToInt()}°C" }.orEmpty(),
        description = mappedWeather.weatherDescription?.takeIf { it.isNotBlank() }
            ?: header?.conditionLine.orEmpty(),
        humidityText = header?.humidityLine.orEmpty(),
        feelsLikeText = feelsLikeText,
        profileLine = header?.profileLine.orEmpty(),
        weatherIconRes = mappedWeather.weatherIcon,
        backgroundRes = mappedWeather.backgroundResource,
        animationType = if (mappedWeather.shouldAnimate) mappedWeather.animationType else WeatherUiState.AnimationType.NONE,
        isNight = header?.isNight ?: WeatherUiMapper.isCurrentlyNight(currentWeather),
        moodText = moodText.orEmpty(),
        items = items,
        isLoading = isLoadingSuggestions,
        onBack = onBack,
        onRefreshWeather = {
            val lat = selectedLatLng?.latitude?.takeIf { it != 0.0 } ?: initialLat
            val lng = selectedLatLng?.longitude?.takeIf { it != 0.0 } ?: initialLng
            if (lat != 0.0 && lng != 0.0) {
                weatherViewModel.getWeatherByLocation(lat, lng, true)
            } else {
                weatherViewModel.refresh()
            }
        },
        onShuffle = { viewModel.shuffleSuggestions() },
        onItemClick = { item ->
            val pid = item.restaurantId
            if (!pid.isNullOrBlank()) {
                onPlaceClick(pid, item.distanceLabel)
            }
        }
    )
}

/**
 * Màn hình chi tiết Gợi ý món ăn theo thời tiết đồng bộ hoàn toàn với hệ thiết kế của app
 * (StudentTopBar, card phẳng 0.dp elevation + viền mảnh, section header vạch xanh, shimmer động).
 */
@Composable
fun WeatherFoodSuggestionScreen(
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
    moodText: String,
    items: List<WeatherFoodSuggestionItem>,
    isLoading: Boolean,
    onBack: () -> Unit,
    onRefreshWeather: () -> Unit,
    onShuffle: () -> Unit,
    onItemClick: (WeatherFoodSuggestionItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    val studentColors = StudentTheme.colors

    StudentAmbientBackground(modifier = modifier) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                StudentTopBar(
                    title = "Gợi ý theo thời tiết",
                    showBack = true,
                    onBackClick = onBack
                )
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(
                    start = dimens.spacingL,
                    end = dimens.spacingL,
                    top = dimens.spacingM,
                    bottom = dimens.spacing2xl
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Header thời tiết chi tiết (đồng bộ bảng màu WeatherBannerCard trên Home)
                item(key = "weather_header_card") {
                    WeatherDetailHeaderCard(
                        cityName = cityName,
                        tempText = tempText,
                        description = description,
                        humidityText = humidityText,
                        feelsLikeText = feelsLikeText,
                        profileLine = profileLine,
                        weatherIconRes = weatherIconRes,
                        backgroundRes = backgroundRes,
                        animationType = animationType,
                        isNight = isNight,
                        onRefreshClick = onRefreshWeather
                    )
                }

                // 2. Mood Card phẳng (0.dp elevation, viền mảnh đồng bộ Profile/Home)
                if (moodText.isNotBlank()) {
                    item(key = "weather_mood_card") {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant),
                            shadowElevation = 0.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = studentColors.brandSoftContainer,
                                    shadowElevation = 0.dp,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = moodText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // 3. Section header đồng bộ Home/Profile + nút "Đổi món" gọn ở bên phải
                item(key = "weather_section_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp),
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
                            text = "Món hợp vibe hôm nay",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = CircleShape,
                            color = studentColors.brandSoftContainer,
                            border = BorderStroke(
                                dimens.borderWidthS,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                            ),
                            shadowElevation = 0.dp,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(enabled = !isLoading, onClick = onShuffle)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Shuffle,
                                    contentDescription = "Đổi món khác",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "Đổi món",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = studentColors.brandText
                                )
                            }
                        }
                    }
                }

                // 4. Danh sách món gợi ý / Shimmer động / EmptyState chuẩn app
                when {
                    isLoading -> {
                        items(5, key = { "weather_shimmer_$it" }) {
                            WeatherFoodSuggestionShimmerCard()
                        }
                    }
                    items.isEmpty() -> {
                        item(key = "weather_empty") {
                            StudentEmptyState(
                                title = "Chưa tìm thấy món gợi ý phù hợp",
                                message = "Thử đổi món khác hoặc cập nhật lại vị trí thời tiết quanh khu vực của bạn.",
                                icon = Icons.Rounded.RestaurantMenu,
                                actionLabel = "Đổi món khác",
                                onAction = onShuffle
                            )
                        }
                    }
                    else -> {
                        items(
                            items = items,
                            key = { "${it.restaurantId}_${it.menuItem?.itemId ?: it.menuItem?.getName()}" }
                        ) { row ->
                            WeatherFoodSuggestionCard(
                                item = row,
                                onClick = { onItemClick(row) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "WeatherFoodSuggestion - Light (Sunny)")
@Composable
private fun WeatherFoodSuggestionLightPreview() {
    StudentTheme(darkTheme = false) {
        WeatherFoodSuggestionScreen(
            cityName = "Hà Nội",
            tempText = "32°C",
            description = "Trời nắng đẹp",
            humidityText = "62% độ ẩm",
            feelsLikeText = "Cảm giác 34°C",
            profileLine = "Gợi ý theo: Trời nóng",
            weatherIconRes = R.drawable.ic_weather_sun,
            backgroundRes = R.drawable.bg_weather_sunny,
            animationType = WeatherUiState.AnimationType.NONE,
            isNight = false,
            moodText = "Trời oi bức - chè, trà sữa, đồ mát cho bớt nóng trong người!",
            items = listOf(
                WeatherFoodSuggestionItem(
                    MenuItem().apply {
                        itemId = "m1"
                        placeId = "p1"
                        itemName = "Trà sữa trân châu đường đen"
                        price = 28000.0
                        rating = 4.8f
                    },
                    "TocoToco Cầu Giấy",
                    "450 m"
                ),
                WeatherFoodSuggestionItem(
                    MenuItem().apply {
                        itemId = "m2"
                        placeId = "p2"
                        itemName = "Chè bưởi sầu riêng"
                        price = 22000.0
                        rating = 4.6f
                    },
                    "Chè Ngon Sinh Viên",
                    "320 m"
                )
            ),
            isLoading = false,
            onBack = {},
            onRefreshWeather = {},
            onShuffle = {},
            onItemClick = {}
        )
    }
}
