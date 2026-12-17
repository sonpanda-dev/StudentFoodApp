package com.example.studentfood.domain.model.common

enum class WeatherType(val main: String) {
    CLEAR("Clear"),
    CLOUDS("Clouds"),
    RAIN("Rain"),
    DRIZZLE("Drizzle"),
    THUNDERSTORM("Thunderstorm"),
    MIST("Mist"),
    SMOKE("Smoke"),
    HAZE("Haze"),
    DUST("Dust"),
    FOG("Fog"),
    SNOW("Snow"),
    UNKNOWN("Unknown");

    companion object {
        @JvmStatic
        fun fromString(main: String?): WeatherType {
            if (main == null) return WeatherType.UNKNOWN
            for (type in entries) {
                if (type.main.equals(main, ignoreCase = true)) {
                    return type
                }
            }
            return WeatherType.UNKNOWN
        }
    }
}
