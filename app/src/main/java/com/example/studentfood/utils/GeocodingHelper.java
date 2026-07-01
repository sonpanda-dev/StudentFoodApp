package com.example.studentfood.utils;

import android.content.Context;
import android.location.Address;
import android.location.Geocoder;
import android.os.Handler;
import android.os.Looper;

import com.google.android.gms.maps.model.LatLng;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GeocodingHelper {

    private final Context context;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private static final ExecutorService GEO_EXECUTOR = Executors.newSingleThreadExecutor();

    private String lastAddress = "";
    private LatLng lastLatLng = null;
    private int requestId = 0;

    public interface AddressListener {
        void onAddressResult(String address);
    }

    public GeocodingHelper(Context context) {
        this.context = context;
    }

    // --- Hàm 1: Tọa độ -> Địa chỉ (có debounce + cache) ---
    public void getAddressWithDebounce(LatLng latLng, AddressListener listener) {
        handler.removeCallbacksAndMessages(null);

        int currentRequest = ++requestId;

        handler.postDelayed(() -> getAddress(latLng, listener, currentRequest), 400);
    }
    public static String getProvinceSafe(Context context, double lat, double lon) {
        return getProvinceName(context, lat, lon);
    }
    private void getAddress(LatLng latLng, AddressListener listener, int requestId) {
        if (latLng == null || listener == null) return;

        GEO_EXECUTOR.execute(() -> {
            String addressStr = "Không tìm thấy địa chỉ";
            try {
                if (Geocoder.isPresent()) {
                    Geocoder geocoder = new Geocoder(context, Locale.getDefault());
                    List<Address> list = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1);
                    if (list != null && !list.isEmpty() && list.get(0).getAddressLine(0) != null) {
                        addressStr = list.get(0).getAddressLine(0);
                    }
                }
            } catch (IOException | RuntimeException e) {
                addressStr = "Lỗi lấy địa chỉ";
            }

            final String result = addressStr;
            handler.post(() -> {
                if (requestId != this.requestId) return;
                listener.onAddressResult(result);
            });
        });
    }

    // --- Hàm 2: Địa chỉ -> Tọa độ ---
    public LatLng getLatLngFromAddress(String strAddress) {
        if (strAddress == null || strAddress.trim().isEmpty()) return null;

        Geocoder geocoder = new Geocoder(context, Locale.getDefault());
        try {
            List<Address> addressList = geocoder.getFromLocationName(strAddress, 1);
            if (addressList != null && !addressList.isEmpty()) {
                Address location = addressList.get(0);
                return new LatLng(location.getLatitude(), location.getLongitude());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void clear() {
        handler.removeCallbacksAndMessages(null);
        lastLatLng = null;
        lastAddress = "";
    }

    /**
     * Hàm hỗ trợ lấy tên Tỉnh/Thành phố từ tọa độ (Đồng bộ)
     * Dùng cho các trường hợp cần kết quả ngay như WeatherMapper
     */
    public static String getProvinceName(Context context, double lat, double lon) {
        if (context == null) return null;
        if (!Geocoder.isPresent()) return null;

        Geocoder geocoder = new Geocoder(context, new Locale("vi", "VN"));

        try {
            List<Address> addresses = geocoder.getFromLocation(lat, lon, 1);

            if (addresses != null && !addresses.isEmpty()) {
                Address addr = addresses.get(0);

                android.util.Log.d("GeocodingHelper", "FULL ADDRESS = " + addr.getAddressLine(0));
                android.util.Log.d("GeocodingHelper", "ADMIN AREA = " + addr.getAdminArea());
                android.util.Log.d("GeocodingHelper", "SUB ADMIN = " + addr.getSubAdminArea());
                android.util.Log.d("GeocodingHelper", "LOCALITY = " + addr.getLocality());

                // 1. Quét full address trước
                String detected = findProvinceInAddress(addr.getAddressLine(0));
                if (detected != null) return detected;

                // 2. check admin area
                detected = findProvinceInAddress(addr.getAdminArea());
                if (detected != null) return detected;

                // 3. check sub admin area
                detected = findProvinceInAddress(addr.getSubAdminArea());
                if (detected != null) return detected;

                // 4. check locality
                detected = findProvinceInAddress(addr.getLocality());
                if (detected != null) return detected;
            }

        } catch (IOException | RuntimeException e) {
            android.util.Log.w("GeocodingHelper", "Geocoding failed: " + e.getMessage());
        }

        return null;
    }

    /**
     * Quét chuỗi địa chỉ để tìm tên tỉnh Việt Nam chuẩn (Công khai để dùng ở WeatherMapper)
     */
    public static String findProvinceInAddress(String address) {
        if (address == null || address.isEmpty()) return null;

        // Danh sách 63 tỉnh thành để so khớp
        String[] provinces = {
            "Hồ Chí Minh", "Hà Nội", "An Giang", "Bà Rịa - Vũng Tàu", "Bắc Giang", "Bắc Kạn", "Bạc Liêu", "Bắc Ninh", "Bến Tre", "Bình Định", "Bình Dương", "Bình Phước", "Bình Thuận", "Cà Mau", "Cần Thơ", "Cao Bằng", "Đà Nẵng", "Đắk Lắk", "Đắk Nông", "Điện Biên", "Đồng Nai", "Đồng Tháp", "Gia Lai", "Hà Giang", "Hà Nam", "Hà Tĩnh", "Hải Dương", "Hải Phòng", "Hậu Giang", "Hòa Bình", "Hưng Yên", "Khánh Hòa", "Kiên Giang", "Kon Tum", "Lai Châu", "Lâm Đồng", "Lạng Sơn", "Lào Cai", "Long An", "Nam Định", "Nghệ An", "Ninh Bình", "Ninh Thuận", "Phú Thọ", "Phú Yên", "Quảng Bình", "Quảng Nam", "Quảng Ngãi", "Quảng Ninh", "Quảng Trị", "Sóc Trăng", "Sơn La", "Tây Ninh", "Thái Bình", "Thái Nguyên", "Thanh Hóa", "Thừa Thiên Huế", "Tiền Giang", "Trà Vinh", "Tuyên Quang", "Vĩnh Long", "Vĩnh Phúc", "Yên Bái"
        };

        String lowerAddress = address.toLowerCase();
        for (String province : provinces) {
            if (lowerAddress.contains(province.toLowerCase())) {
                return province;
            }
        }
        return null;
    }
}
