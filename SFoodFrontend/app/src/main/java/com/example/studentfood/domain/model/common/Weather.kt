package com.example.studentfood.domain.model.common

import java.io.Serializable
import java.util.Calendar

/**
 * Domain model representing weather information, independent of any data source (API).
 */
class Weather(
    @JvmField val temperature: Float, @JvmField val humidity: Float, @JvmField val condition: String?, @JvmField val description: String?,
    @JvmField val cityName: String?, val sunrise: Long, val sunset: Long, val timestamp: Long,
    @JvmField val lat: Double, @JvmField val lon: Double
) : Serializable {
    /**
     * Tạo một đối tượng Weather mới với cityName được cập nhật (Bảo toàn tính Immutable)
     */
    fun withCityName(newCityName: String?): Weather {
        return Weather(
            this.temperature,
            this.humidity,
            this.condition,
            this.description,
            newCityName,
            this.sunrise,
            this.sunset,
            this.timestamp,
            this.lat,
            this.lon
        )
    }

    val timePeriod: String
        /**
         * Determine time period based on sunrise/sunset
         */
        get() {
            val currentTime = timestamp * 1000L
            val sunriseTime = sunrise * 1000L
            val sunsetTime = sunset * 1000L

            if (sunriseTime <= 0 || sunsetTime <= 0 || currentTime <= 0) {
                return this.timePeriodFallback
            }

            val morningEnd = sunriseTime + (3 * 60 * 60 * 1000L) // 3h after sunrise
            val eveningStart = sunsetTime - (2 * 60 * 60 * 1000L) // 2h before sunset
            val nightStart = sunsetTime + (2 * 60 * 60 * 1000L) // 2h after sunset

            if (currentTime >= sunriseTime && currentTime < morningEnd) {
                return "MORNING"
            } else if (currentTime >= morningEnd && currentTime < eveningStart) {
                return "DAY"
            } else if (currentTime >= eveningStart && currentTime < sunsetTime) {
                return "EVENING"
            } else if (currentTime >= sunsetTime && currentTime < nightStart) {
                return "EVENING"
            } else {
                return "NIGHT"
            }
        }

    private val timePeriodFallback: String
        get() {
            val calendar = Calendar.getInstance()
            val hour = calendar.get(Calendar.HOUR_OF_DAY)
            if (hour >= 5 && hour < 8) return "MORNING"
            if (hour >= 8 && hour < 17) return "DAY"
            if (hour >= 17 && hour < 22) return "EVENING"
            return "NIGHT"
        }

    companion object {
        private const val serialVersionUID = 1L
    }
}