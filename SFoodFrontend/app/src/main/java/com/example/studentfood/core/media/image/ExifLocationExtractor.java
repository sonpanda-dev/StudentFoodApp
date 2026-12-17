package com.example.studentfood.core.media.image;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.location.Location;
import android.net.Uri;
import android.util.Log;

import androidx.exifinterface.media.ExifInterface;

import java.io.IOException;
import java.io.InputStream;

/**
 * Utility để trích xuất GPS location từ EXIF metadata của ảnh.
 * Hỗ trợ cả ảnh local (file://) và content URI (content://).
 */
public class ExifLocationExtractor {

    private static final String TAG = "ExifLocationExtractor";

    /**
     * Kết quả trích xuất GPS từ ảnh
     */
    public static class GpsResult {
        public final Double latitude;
        public final Double longitude;
        public final boolean hasGps;

        public GpsResult(Double latitude, Double longitude) {
            this.latitude = latitude;
            this.longitude = longitude;
            this.hasGps = latitude != null && longitude != null;
        }
    }

    /**
     * Trích xuất GPS location từ Uri của ảnh
     * @param context Context để truy cập ContentResolver
     * @param imageUri Uri của ảnh (content:// hoặc file://)
     * @return GpsResult chứa latitude/longitude hoặc null nếu không có GPS
     */
    public static GpsResult extractGpsFromUri(Context context, Uri imageUri) {
        if (context == null || imageUri == null) {
            Log.w(TAG, "Context hoặc imageUri null");
            return new GpsResult(null, null);
        }

        InputStream inputStream = null;
        try {
            inputStream = context.getContentResolver().openInputStream(imageUri);
            if (inputStream == null) {
                Log.w(TAG, "Không thể mở InputStream cho Uri: " + imageUri);
                return new GpsResult(null, null);
            }

            ExifInterface exif = new ExifInterface(inputStream);
            return extractGpsFromExif(exif);

        } catch (IOException e) {
            Log.e(TAG, "Lỗi đọc EXIF từ Uri: " + imageUri, e);
            return new GpsResult(null, null);
        } finally {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (IOException e) {
                    Log.w(TAG, "Lỗi đóng InputStream", e);
                }
            }
        }
    }

    /**
     * Trích xuất GPS location từ file path
     * @param filePath Đường dẫn file ảnh
     * @return GpsResult chứa latitude/longitude hoặc null nếu không có GPS
     */
    public static GpsResult extractGpsFromFile(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            return new GpsResult(null, null);
        }

        try {
            ExifInterface exif = new ExifInterface(filePath);
            return extractGpsFromExif(exif);
        } catch (IOException e) {
            Log.e(TAG, "Lỗi đọc EXIF từ file: " + filePath, e);
            return new GpsResult(null, null);
        }
    }

    /**
     * Trích xuất GPS từ ExifInterface object
     */
    private static GpsResult extractGpsFromExif(ExifInterface exif) {
        try {
            // Lấy GPS latitude
            String latValue = exif.getAttribute(ExifInterface.TAG_GPS_LATITUDE);
            String latRef = exif.getAttribute(ExifInterface.TAG_GPS_LATITUDE_REF);

            // Lấy GPS longitude
            String lonValue = exif.getAttribute(ExifInterface.TAG_GPS_LONGITUDE);
            String lonRef = exif.getAttribute(ExifInterface.TAG_GPS_LONGITUDE_REF);

            if (latValue == null || lonValue == null) {
                Log.d(TAG, "Ảnh không có GPS metadata");
                return new GpsResult(null, null);
            }

            double latitude = convertGpsToDecimal(latValue, latRef);
            double longitude = convertGpsToDecimal(lonValue, lonRef);

            // Validate tọa độ hợp lệ
            if (latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180) {
                Log.w(TAG, "Tọa độ GPS không hợp lệ: " + latitude + ", " + longitude);
                return new GpsResult(null, null);
            }

            Log.d(TAG, "GPS extracted: " + latitude + ", " + longitude);
            return new GpsResult(latitude, longitude);

        } catch (Exception e) {
            Log.e(TAG, "Lỗi parse GPS từ EXIF", e);
            return new GpsResult(null, null);
        }
    }

    /**
     * Chuyển đổi GPS format từ EXIF (degrees, minutes, seconds) sang decimal degrees
     * Format EXIF: "51/1, 30/1, 26.6400/1" với ref "N" hoặc "S"
     */
    private static double convertGpsToDecimal(String gpsValue, String ref) {
        if (gpsValue == null || gpsValue.isEmpty()) {
            return 0.0;
        }

        try {
            String[] parts = gpsValue.split(",");
            if (parts.length != 3) {
                Log.w(TAG, "GPS format không đúng, expected 3 parts: " + gpsValue);
                return 0.0;
            }

            double degrees = parseGpsPart(parts[0]);
            double minutes = parseGpsPart(parts[1]);
            double seconds = parseGpsPart(parts[2]);

            double decimal = degrees + (minutes / 60.0) + (seconds / 3600.0);

            // Apply reference (N/S cho latitude, E/W cho longitude)
            if (ref != null) {
                if (ref.equalsIgnoreCase("S") || ref.equalsIgnoreCase("W")) {
                    decimal = -decimal;
                }
            }

            return decimal;

        } catch (Exception e) {
            Log.e(TAG, "Lỗi convert GPS to decimal: " + gpsValue, e);
            return 0.0;
        }
    }

    /**
     * Parse một phần của GPS value (có thể là "51/1" hoặc "51.5")
     */
    private static double parseGpsPart(String part) {
        if (part == null || part.isEmpty()) {
            return 0.0;
        }

        try {
            // Handle format "degrees/minutes" (e.g., "51/1")
            if (part.contains("/")) {
                String[] fraction = part.split("/");
                if (fraction.length == 2) {
                    double numerator = Double.parseDouble(fraction[0].trim());
                    double denominator = Double.parseDouble(fraction[1].trim());
                    if (denominator != 0) {
                        return numerator / denominator;
                    }
                }
            }
            // Handle format decimal (e.g., "51.5")
            return Double.parseDouble(part.trim());
        } catch (NumberFormatException e) {
            Log.w(TAG, "Không thể parse GPS part: " + part);
            return 0.0;
        }
    }

    /**
     * Tính khoảng cách giữa 2 điểm GPS (Haversine formula)
     * @return Khoảng cách tính bằng meters
     */
    public static double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371000; // Bán kính Trái Đất (meters)

        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);

        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return R * c;
    }

    /**
     * Kiểm tra xem ảnh có GPS hợp lệ và nằm trong khoảng cách cho phép so với place không
     * @param context Context
     * @param imageUri Uri của ảnh
     * @param placeLat Latitude của place
     * @param placeLon Longitude của place
     * @param maxDistanceMeters Khoảng cách tối đa cho phép (mặc định 100m)
     * @return true nếu ảnh có GPS và nằm trong khoảng cách cho phép
     */
    public static boolean isImageNearPlace(Context context, Uri imageUri,
                                           double placeLat, double placeLon,
                                           double maxDistanceMeters) {
        GpsResult gps = extractGpsFromUri(context, imageUri);
        if (!gps.hasGps) {
            Log.d(TAG, "Ảnh không có GPS data");
            return false;
        }

        double distance = calculateDistance(gps.latitude, gps.longitude, placeLat, placeLon);
        Log.d(TAG, "Distance to place: " + distance + "m (max: " + maxDistanceMeters + "m)");

        return distance <= maxDistanceMeters;
    }
}
