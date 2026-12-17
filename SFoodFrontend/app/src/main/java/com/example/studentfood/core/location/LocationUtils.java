package com.example.studentfood.core.location;

import java.util.Locale;

public final class LocationUtils {

    private static final int EARTH_RADIUS_KM = 6371;

    private LocationUtils() {
        // Utility class không cho phép khởi tạo instance
    }

    /**
     * Tính khoảng cách giữa hai tọa độ địa lý theo công thức Haversine.
     */
    public static double calculateDistance(Double lat1, Double lon1, Double lat2, Double lon2) {
        if (lat1 == null || lon1 == null || lat2 == null || lon2 == null) {
            return 0.0;
        }

        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS_KM * c;
    }

    /**
     * Format hiển thị khoảng cách thân thiện trên UI.
     */
    public static String formatDistance(double distanceKm) {
        if (distanceKm <= 0) {
            return "";
        }
        if (distanceKm < 1.0) {
            return String.format(Locale.getDefault(), "%.0f m", distanceKm * 1000);
        }
        return String.format(Locale.getDefault(), "%.1f km", distanceKm);
    }
}