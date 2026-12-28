package com.example.studentfood.core.location;

import android.content.Context;
import android.location.Address;
import android.location.Geocoder;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.studentfood.core.common.AppSchedulers;
import org.maplibre.android.geometry.LatLng;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.disposables.Disposable;

public final class GeocodingHelper {
    private static final String TAG = "GeocodingHelper";
    private static final long DEBOUNCE_DELAY_MS = 400L;

    private final Context context;

    @Nullable
    private volatile Disposable debounceDisposable;
    @Nullable
    private volatile Disposable requestDisposable;

    public interface AddressListener {
        void onAddressResult(@Nullable String address);
    }

    public interface LatLngListener {
        void onLatLngResult(@Nullable LatLng latLng);
    }

    public GeocodingHelper(@NonNull Context context) {
        this.context = context.getApplicationContext();
    }

    // =========================================================
    // LAT LNG -> ADDRESS
    // =========================================================

    public void getAddressWithDebounce(@Nullable LatLng latLng, @Nullable AddressListener listener) {
        if (latLng == null || listener == null) return;

        if (debounceDisposable != null && !debounceDisposable.isDisposed()) {
            debounceDisposable.dispose();
        }

        debounceDisposable = Single.just(latLng)
                .delay(DEBOUNCE_DELAY_MS, TimeUnit.MILLISECONDS, AppSchedulers.computation())
                .observeOn(AppSchedulers.main())
                .subscribe(
                        value -> getAddress(value, listener),
                        error -> Log.w(TAG, "Debounce failed: " + error.getMessage())
                );
    }

    public void getAddress(@Nullable LatLng latLng, @Nullable AddressListener listener) {
        if (latLng == null || listener == null) return;

        if (requestDisposable != null && !requestDisposable.isDisposed()) {
            requestDisposable.dispose();
        }

        requestDisposable = Maybe.fromCallable(() -> getAddressSync(context, latLng.getLatitude(), latLng.getLongitude()))
                .timeout(10, TimeUnit.SECONDS)
                .subscribeOn(AppSchedulers.io())
                .observeOn(AppSchedulers.main())
                .subscribe(
                        listener::onAddressResult,
                        error -> {
                            Log.w(TAG, "Get address failed: " + error.getMessage());
                            listener.onAddressResult(null);
                        },
                        () -> listener.onAddressResult(null)
                );
    }

    @Nullable
    public static String getAddressSync(@NonNull Context context, double latitude, double longitude) {
        if (!Geocoder.isPresent()) {
            Log.w(TAG, "Geocoder is not available");
            return null;
        }

        Geocoder geocoder = new Geocoder(context.getApplicationContext(), Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocation(latitude, longitude, 1);
            if (addresses == null || addresses.isEmpty()) return null;

            Address address = addresses.get(0);
            String result = address.getAddressLine(0);
            if (result == null || result.trim().isEmpty()) return null;

            return result.trim();
        } catch (IOException | RuntimeException e) {
            Log.w(TAG, "Reverse geocoding failed: " + e.getMessage());
            return null;
        }
    }

    // =========================================================
    // ADDRESS -> LAT LNG
    // =========================================================

    public void getLatLngFromAddress(@Nullable String address, @Nullable LatLngListener listener) {
        if (address == null || address.trim().isEmpty() || listener == null) return;
        String query = address.trim();

        Maybe.fromCallable(() -> getLatLngFromAddressSync(context, query))
                .subscribeOn(AppSchedulers.io())
                .observeOn(AppSchedulers.main())
                .subscribe(
                        listener::onLatLngResult,
                        error -> {
                            Log.w(TAG, "Get lat/lng failed: " + error.getMessage());
                            listener.onLatLngResult(null);
                        },
                        () -> listener.onLatLngResult(null)
                );
    }

    @Nullable
    public static LatLng getLatLngFromAddressSync(@NonNull Context context, @Nullable String address) {
        if (address == null || address.trim().isEmpty()) return null;
        if (!Geocoder.isPresent()) {
            Log.w(TAG, "Geocoder is not available");
            return null;
        }

        Geocoder geocoder = new Geocoder(context.getApplicationContext(), Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocationName(address.trim(), 1);
            if (addresses == null || addresses.isEmpty()) return null;

            Address result = addresses.get(0);
            return new LatLng(result.getLatitude(), result.getLongitude());
        } catch (IOException | RuntimeException e) {
            Log.w(TAG, "Forward geocoding failed: " + e.getMessage());
            return null;
        }
    }

    // =========================================================
    // SEARCH ADDRESSES (AUTO-SUGGEST)
    // =========================================================

    @NonNull
    public static List<Address> searchAddressesSync(@NonNull Context context, @NonNull String query, int maxResults) {
        if (!Geocoder.isPresent() || query.trim().isEmpty()) {
            return java.util.Collections.emptyList();
        }

        String trimmed = query.trim();
        try {
            Geocoder geocoder = new Geocoder(context.getApplicationContext(), new Locale("vi", "VN"));
            List<Address> addresses = geocoder.getFromLocationName(trimmed, maxResults);
            if ((addresses == null || addresses.isEmpty())
                    && !trimmed.toLowerCase(Locale.ROOT).contains("việt nam")
                    && !trimmed.toLowerCase(Locale.ROOT).contains("vietnam")) {
                addresses = geocoder.getFromLocationName(trimmed + ", Việt Nam", maxResults);
            }
            return (addresses != null) ? addresses : java.util.Collections.emptyList();
        } catch (IOException | RuntimeException e) {
            Log.w(TAG, "Search addresses failed for query '" + trimmed + "': " + e.getMessage());
            return java.util.Collections.emptyList();
        }
    }

    // =========================================================
    // PROVINCE
    // =========================================================

    @NonNull
    public static String getProvinceSafe(@NonNull Context context, double latitude, double longitude) {
        if (!Geocoder.isPresent()) {
            Log.w(TAG, "Geocoder is not available");
            return "Hà Nội, Việt Nam";
        }

        try {
            String name = getProvinceName(context, latitude, longitude);
            return (name != null && !name.trim().isEmpty()) ? name : "Hà Nội, Việt Nam";
        } catch (Exception e) {
            Log.w(TAG, "Province geocoding failed: " + e.getMessage());
            return "Hà Nội, Việt Nam";
        }
    }

    @Nullable
    public static String getProvinceName(@NonNull Context context, double latitude, double longitude) {
        if (!Geocoder.isPresent()) return null;

        Geocoder geocoder = new Geocoder(context.getApplicationContext(), new Locale("vi", "VN"));
        try {
            List<Address> addresses = geocoder.getFromLocation(latitude, longitude, 1);
            if (addresses == null || addresses.isEmpty()) return null;

            Address address = addresses.get(0);

            // ƯU TIÊN 1: Lấy Admin Area (Tỉnh/Thành phố trực thuộc Trung ương) trước
            String province = normalizeProvince(address.getAdminArea());
            if (province != null) return province;

            province = normalizeProvince(address.getLocality());
            if (province != null) return province;

            province = normalizeProvince(address.getSubAdminArea());
            if (province != null) return province;

            // Fallback cuối cùng mới quét trong chuỗi full address
            String fullAddress = address.getAddressLine(0);
            return findProvinceInAddress(fullAddress);

        } catch (IOException | RuntimeException e) {
            Log.w(TAG, "Province geocoding failed: " + e.getMessage());
            return null;
        }
    }

    // =========================================================
    // PROVINCE NORMALIZATION & HELPERS
    // =========================================================

    @Nullable
    private static String normalizeProvince(@Nullable String value) {
        if (value == null || value.trim().isEmpty()) return null;

        String normalized = value.trim().replace("Thành phố ", "").replace("Tỉnh ", "").trim();
        String matched = findProvinceInAddress(normalized);
        return matched != null ? matched : normalized;
    }

    @Nullable
    public static String findProvinceInAddress(@Nullable String address) {
        if (address == null || address.trim().isEmpty()) return null;

        String normalized = address.trim().toLowerCase(Locale.ROOT);
        String[] provinces = {
                "Hồ Chí Minh", "Hà Nội", "An Giang", "Bà Rịa - Vũng Tàu", "Bắc Giang", "Bắc Kạn",
                "Bạc Liêu", "Bắc Ninh", "Bến Tre", "Bình Định", "Bình Dương", "Bình Phước",
                "Bình Thuận", "Cà Mau", "Cần Thơ", "Cao Bằng", "Đà Nẵng", "Đắk Lắk", "Đắk Nông",
                "Điện Biên", "Đồng Nai", "Đồng Tháp", "Gia Lai", "Hà Giang", "Hà Nam", "Hà Tĩnh",
                "Hải Dương", "Hải Phòng", "Hậu Giang", "Hòa Bình", "Hưng Yên", "Khánh Hòa",
                "Kiên Giang", "Kon Tum", "Lai Châu", "Lâm Đồng", "Lạng Sơn", "Lào Cai", "Long An",
                "Nam Định", "Nghệ An", "Ninh Bình", "Ninh Thuận", "Phú Thọ", "Phú Yên", "Quảng Bình",
                "Quảng Nam", "Quảng Ngãi", "Quảng Ninh", "Quảng Trị", "Sóc Trăng", "Sơn La",
                "Tây Ninh", "Thái Bình", "Thái Nguyên", "Thanh Hóa", "Thừa Thiên Huế", "Tiền Giang",
                "Trà Vinh", "Tuyên Quang", "Vĩnh Long", "Vĩnh Phúc", "Yên Bái"
        };

        for (String province : provinces) {
            if (normalized.contains(province.toLowerCase(Locale.ROOT))) {
                return province;
            }
        }
        return null;
    }

    public void clear() {
        if (debounceDisposable != null && !debounceDisposable.isDisposed()) {
            debounceDisposable.dispose();
        }
        if (requestDisposable != null && !requestDisposable.isDisposed()) {
            requestDisposable.dispose();
        }
    }

    public static void shutdown() {
        // No-op: mỗi GeocodingHelper tự quản lý Disposable riêng qua clear()
    }
}
