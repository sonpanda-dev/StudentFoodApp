package com.example.studentfood.utils;

public enum WeatherType {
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

    private final String main;

    WeatherType(String main) {
        this.main = main;
    }

    public String getMain() {
        return main;
    }

    public static WeatherType fromString(String main) {
        if (main == null) return UNKNOWN;
        for (WeatherType type : values()) {
            if (type.main.equalsIgnoreCase(main)) {
                return type;
            }
        }
        return UNKNOWN;
    }
}
