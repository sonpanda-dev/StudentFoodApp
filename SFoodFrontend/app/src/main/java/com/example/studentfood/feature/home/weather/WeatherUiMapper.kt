package com.example.studentfood.feature.home.weather

import android.content.Context
import android.graphics.Color
import com.example.studentfood.R
import com.example.studentfood.core.location.GeocodingHelper
import com.example.studentfood.domain.model.common.Weather
import com.example.studentfood.domain.model.common.WeatherType
import com.example.studentfood.domain.model.common.WeatherType.Companion.fromString
import com.example.studentfood.domain.usecase.common.GetWeatherFoodSuggestionsUseCase.FoodProfile
import com.google.android.material.color.MaterialColors
import java.util.Locale
import java.util.Random

object WeatherUiMapper {
    private val RANDOM = Random()

    // 1. MAP WEATHER DOMAIN SANG WEATHER DATA (DÙNG CHO CARD TRANG HOME)
    fun mapWeatherDomainToUi(
        weather: Weather?,
        context: Context,
        isLoading: Boolean
    ): WeatherUiState {
        if (weather == null) {
            return getDefaultWeatherData(context, isLoading)
        }

        val state = WeatherUiState()
        state.isLoading = isLoading
        val temp = weather.temperature

        // Tên thành phố / Vị trí
        var cityName = weather.cityName
        if (cityName == null || cityName.trim { it <= ' ' }.isEmpty() || cityName.equals(
                "Globe",
                ignoreCase = true
            ) || cityName.equals("Unknown", ignoreCase = true)
        ) {
            val geocodedName = GeocodingHelper.getProvinceSafe(context, weather.lat, weather.lon)
            if (geocodedName != null && !geocodedName.trim { it <= ' ' }.isEmpty()) {
                cityName = geocodedName
            }
        }
        state.cityName = translateCityName(cityName)

        // Trạng thái ban đêm
        val isNight = isCurrentlyNight(weather)

        // Map Icon & Weather Description
        val weatherMain = if (weather.condition != null) weather.condition else "Unknown"
        mapWeatherConditions(state, weatherMain, temp, isNight)

        // ĐẶT TEXT CỐ ĐỊNH CHO MỤC HOME
        state.foodSuggestion = homeStaticSuggestion

        // Cập nhật màu sắc UI theo ban ngày / ban đêm
        setWeatherColors(context, state, isNight)

        return state
    }

    val homeStaticSuggestion: String
        // TEXT CỐ ĐỊNH CHO TẠI MỤC HOME
        get() = "Bấm để xem gợi ý món hợp vibe hôm nay >"

    fun isCurrentlyNight(weather: Weather?): Boolean {
        if (weather == null) return false
        return "NIGHT" == weather.timePeriod
    }

    // 2. SUGGESTION FOOD / MOOD MESSAGES (DÙNG CHO TRANG CHI TIẾT GỢI Ý)
    fun getMoodMessage(profile: FoodProfile?, cityLabel: String?, random: Random?): String? {
        var profile = profile
        val city = if (cityLabel != null && !cityLabel.isEmpty()) cityLabel else "bạn"
        val pool: MutableList<String?> = ArrayList<String?>()

        if (profile == null) profile = FoodProfile.NEUTRAL

        when (profile) {
            FoodProfile.MORNING -> {
                pool.add("Sáng rồi " + city + " ơi - xôi bánh mì nhanh gọn cho kịp tiết!")
                pool.add("Trời sáng trong veo, ăn sáng no bụng rồi cày tiếp nhé!")
            }

            FoodProfile.COLD_OR_WET -> {
                pool.add("Trời mưa lâm thâm - bát mì cay hay lẩu nóng là ấm cái bụng!")
                pool.add("Se se lạnh rồi: phở bún nóng hổi hay đồ nướng thơm lừng chưa?")
            }

            FoodProfile.HOT -> {
                pool.add("Trời oi bức - chè, trà sữa, đồ mát cho bớt nóng trong người!")
                pool.add("Nắng gắt thế này: đồ uống mát, trái cây hoặc bún nhẹ là hợp vibe!")
            }

            FoodProfile.NEUTRAL -> pool.add("Ăn gì cũng đủ - để tớ chọn giúp vài món hợp gu nhé!")
            else -> pool.add("Ăn gì cũng đủ - để tớ chọn giúp vài món hợp gu nhé!")
        }

        val rng = if (random != null) random else RANDOM
        return pool.get(rng.nextInt(pool.size))
    }

    fun formatHumidity(humidity: Float): String {
        return String.format(Locale.getDefault(), "%d%% độ ẩm", Math.round(humidity))
    }

    fun getProfileLabel(profile: FoodProfile?): String {
        if (profile == null) return "Gợi ý chung"
        when (profile) {
            FoodProfile.MORNING -> return "Buổi sáng"
            FoodProfile.COLD_OR_WET -> return "Trời lạnh / mưa"
            FoodProfile.HOT -> return "Trời nóng"
            FoodProfile.NEUTRAL -> return "Gợi ý chung"
            else -> return "Gợi ý chung"
        }
    }

    // 3. PRIVATE HELPER METHODS
    private fun mapWeatherConditions(
        state: WeatherUiState,
        weatherMain: String?,
        temp: Float,
        isNight: Boolean
    ) {
        val type = fromString(weatherMain)
        when (type) {
            WeatherType.CLEAR -> if (!isNight) {
                state.weatherIcon = R.drawable.ic_weather_sun
                state.animationType = WeatherUiState.AnimationType.SUN
                state.backgroundResource =
                    if (temp <= 20) R.drawable.bg_weather_cloud else R.drawable.bg_weather_sunny
                state.weatherDescription = if (temp >= 36) "Nắng gắt" else "Trời nắng đẹp"
            } else {
                state.weatherIcon = R.drawable.ic_weather_moon
                state.backgroundResource = R.drawable.bg_weather_night
                state.animationType = WeatherUiState.AnimationType.NONE
                state.weatherDescription = "Đêm quang"
            }

            WeatherType.RAIN, WeatherType.DRIZZLE -> {
                state.weatherIcon =
                    if (isNight) R.drawable.ic_weather_rain_night else R.drawable.ic_weather_rain
                state.backgroundResource =
                    if (isNight) R.drawable.bg_weather_night else R.drawable.bg_weather_rain
                state.animationType = WeatherUiState.AnimationType.RAIN
                state.weatherDescription = "Trời đang mưa"
            }

            else -> {
                state.weatherIcon =
                    if (isNight) R.drawable.ic_weather_cloud_night else R.drawable.ic_weather_cloud
                state.backgroundResource =
                    if (isNight) R.drawable.bg_weather_night else R.drawable.bg_weather_cloud
                state.animationType = WeatherUiState.AnimationType.CLOUD
                state.weatherDescription = if (isNight) "Đêm nhiều mây" else "Trời nhiều mây"
            }
        }
        state.shouldAnimate = state.animationType != WeatherUiState.AnimationType.NONE
    }

    private fun setWeatherColors(context: Context?, state: WeatherUiState, isNight: Boolean) {
        if (isNight) {
            state.textColor = Color.WHITE
            state.subTextColor = Color.parseColor("#E0E0E0")
            state.dividerColor = Color.parseColor("#40FFFFFF")
        } else {
            var darkColor = Color.parseColor("#212121")
            var subDarkColor = Color.parseColor("#616161")

            if (context != null) {
                darkColor = MaterialColors.getColor(
                    context,
                    com.google.android.material.R.attr.colorOnSurface,
                    darkColor
                )
                subDarkColor = MaterialColors.getColor(
                    context,
                    com.google.android.material.R.attr.colorOnSurfaceVariant,
                    subDarkColor
                )
            }

            state.textColor = darkColor
            state.subTextColor = subDarkColor
            state.dividerColor = Color.parseColor("#20000000")
        }

        state.buttonBackground = state.backgroundResource
        state.buttonTextColor = state.textColor
    }

    private fun getDefaultWeatherData(context: Context?, isLoading: Boolean): WeatherUiState {
        val state = WeatherUiState()
        state.isLoading = isLoading
        state.cityName = "Đang tải..."
        state.weatherDescription = "..."
        state.weatherIcon = R.drawable.ic_weather_cloud
        state.backgroundResource = R.drawable.bg_weather_cloud
        state.foodSuggestion = homeStaticSuggestion
        state.animationType = WeatherUiState.AnimationType.NONE
        state.shouldAnimate = false
        setWeatherColors(context, state, false)
        return state
    }

    fun translateCityName(englishName: String?): String {
        if (englishName == null || englishName.trim { it <= ' ' }
                .isEmpty()) return "Vị trí hiện tại"
        val key =
            englishName.lowercase(Locale.getDefault()).replace("province", "").replace("city", "")
                .trim { it <= ' ' }
        val vnName = WeatherUiState.CITY_MAP.get(key)
        return if (vnName != null) vnName else englishName
    }
}