package com.example.studentfood.presentation.ui.activity;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.view.animation.BounceInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import com.example.studentfood.R;
import com.example.studentfood.data.manager.LocationHistoryManager;
import com.example.studentfood.data.repository.WeatherProvider;
import com.example.studentfood.utils.GeocodingHelper;
import com.example.studentfood.utils.LocationHelper;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import androidx.core.content.ContextCompat;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

public class MapActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private TextView txtAddress;
    private View imgMarker;
    private LatLng currentLatLng;
    private LocationHelper locationHelper;
    private GeocodingHelper geocodingHelper;
    private Marker selectedLocationMarker;
    private boolean isManualSelect = false; // true = dang dung marker click

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        txtAddress = findViewById(R.id.txtAddress);
        imgMarker = findViewById(R.id.imgMarker);
        locationHelper = new LocationHelper(this);
        geocodingHelper = new GeocodingHelper(this);

        // Get the map fragment
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);

        findViewById(R.id.btnMyLocation).setOnClickListener(v -> moveToCurrentLocation());

        findViewById(R.id.btnConfirm).setOnClickListener(v -> {
            String address = txtAddress.getText().toString();
            if (currentLatLng != null && !address.contains("Đang lấy")) {
                // Lưu kèm tọa độ vào lịch sử
                LocationHistoryManager.saveLocation(this, address, currentLatLng.latitude, currentLatLng.longitude);
                
                Intent resultIntent = new Intent();
                resultIntent.putExtra("address", address);
                resultIntent.putExtra("lat", currentLatLng.latitude);
                resultIntent.putExtra("lng", currentLatLng.longitude);
                setResult(RESULT_OK, resultIntent);
                finish();
            } else {
                Toast.makeText(this, "Vui lòng chọn vị trí", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        mMap.getUiSettings().setMyLocationButtonEnabled(false);

        // Di chuyen camera den vi tri hien tai luc moi mo
        moveToCurrentLocation();

        setupMapClickListeners();
    }

    private void setupMapClickListeners() {
        // Khi user kéo map
        mMap.setOnCameraMoveStartedListener(reason -> {
            if (reason == GoogleMap.OnCameraMoveStartedListener.REASON_GESTURE) {
                if (!isManualSelect) {
                    imgMarker.animate()
                            .translationY(-75)
                            .setDuration(400)
                            .setInterpolator(new OvershootInterpolator())
                            .start();
                }
            }
        });

        // Click chọn vị trí
        mMap.setOnMapClickListener(latLng -> {
            isManualSelect = true;
            imgMarker.setVisibility(View.GONE);

            if (selectedLocationMarker != null) {
                selectedLocationMarker.remove();
            }

            selectedLocationMarker = mMap.addMarker(new MarkerOptions()
                    .position(latLng)
                    .icon(bitmapDescriptorFromVector(R.drawable.ic_maker))
                    .anchor(0.5f, 1.0f)
                    .title("Đang lấy địa chỉ...")
                    .draggable(true));

            if (selectedLocationMarker != null) {
                animateMarkerBounce(selectedLocationMarker);
                selectedLocationMarker.showInfoWindow();
            }

            // Di chuyển camera đến vị trí marker làm trung tâm
            mMap.animateCamera(CameraUpdateFactory.newLatLng(latLng));

            currentLatLng = latLng;
            updateAddress(latLng);
        });

        // Click vào marker
        mMap.setOnMarkerClickListener(marker -> {
            mMap.animateCamera(CameraUpdateFactory.newLatLng(marker.getPosition()));
            marker.showInfoWindow();
            return true;
        });

        // Drag marker
        mMap.setOnMarkerDragListener(new GoogleMap.OnMarkerDragListener() {
            @Override
            public void onMarkerDragStart(Marker marker) {
                txtAddress.setText("Đang di chuyển...");
            }

            @Override
            public void onMarkerDrag(Marker marker) {
                currentLatLng = marker.getPosition();
            }

            @Override
            public void onMarkerDragEnd(Marker marker) {
                currentLatLng = marker.getPosition();
                animateMarkerBounce(marker);
                updateAddress(currentLatLng);
            }
        });

        // Khi map dừng
        mMap.setOnCameraIdleListener(() -> {
            if (!isManualSelect) {
                imgMarker.animate()
                        .translationY(0)
                        .setDuration(600)
                        .setInterpolator(new BounceInterpolator())
                        .start();
                currentLatLng = mMap.getCameraPosition().target;
                updateAddress(currentLatLng);
            }
        });
    }

    private void updateAddress(LatLng latLng) {
        if (latLng == null) return;

        txtAddress.setText("Đang lấy địa chỉ...");

        geocodingHelper.getAddressWithDebounce(latLng, address -> {
            runOnUiThread(() -> {
                String displayAddress = (address != null && !address.isEmpty()) ? address : "Không tìm thấy địa chỉ";
                
                if (address != null && !address.isEmpty()) {
                    txtAddress.setText(address);
                } else {
                    txtAddress.setText("Không tìm thấy địa chỉ");
                }

                if (isManualSelect && selectedLocationMarker != null) {
                    selectedLocationMarker.setTitle(displayAddress);
                    selectedLocationMarker.showInfoWindow();
                }

                // ⭐⭐⭐ THÊM DÒNG QUAN TRỌNG NHẤT ⭐⭐⭐
                fetchWeather(latLng);
            });
        });
    }
    private void fetchWeather(LatLng latLng) {
        if (latLng == null) return;
        
        // Lấy tên tỉnh từ Geocoder trước để gán vào Weather
        String province = GeocodingHelper.findProvinceInAddress(txtAddress.getText().toString());
        if (province != null) {
            WeatherProvider.getInstance()
                    .setPreferredCityName(province);
        }

        // Sử dụng WeatherProvider (Single Source of Truth) thay vì gọi trực tiếp API
        // Điều này đảm bảo khi MapActivity cập nhật, HomeFragment cũng nhận được data mới
        WeatherProvider.getInstance()
                .getWeatherByLocation(latLng.latitude, latLng.longitude, true);
    }
    private void moveToCurrentLocation() {
        isManualSelect = false;

        imgMarker.setVisibility(View.VISIBLE);

        if (selectedLocationMarker != null) {
            try {
                selectedLocationMarker.remove();
            } catch (Exception e) {
                // Ignore if marker is already removed
            }
            selectedLocationMarker = null;
        }

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {

            locationHelper.startLocationUpdates(new LocationHelper.LocationListener() {
                private int updateCount = 0;

                @Override
                public void onLocationUpdated(LatLng latLng, String address) {
                    updateCount++;
                    if (mMap != null) {
                        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 16f));
                    }
                    
                    // Đợi ít nhất 2-3 bản tin GPS để đảm bảo độ chính xác tăng dần
                    if (updateCount >= 3) {
                        locationHelper.stop();
                    }
                }

                @Override
                public void onPermissionDenied() {
                    Toast.makeText(MapActivity.this, "Cần quyền truy cập vị trí", Toast.LENGTH_SHORT).show();
                }
            });

        } else {
            Toast.makeText(this, "Quyen vi tri chua duoc cap", Toast.LENGTH_SHORT).show();
        }
    }

    private BitmapDescriptor bitmapDescriptorFromVector(int vectorResId) {
        Drawable vectorDrawable = ContextCompat.getDrawable(this, vectorResId);
        if (vectorDrawable == null) return BitmapDescriptorFactory.defaultMarker();

        // Giảm kích thước xuống nhỏ hơn (khoảng 32dp x 45dp)
        int width = (int) (32 * getResources().getDisplayMetrics().density);
        int height = (int) (45 * getResources().getDisplayMetrics().density);

        vectorDrawable.setBounds(0, 0, width, height);
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        vectorDrawable.draw(canvas);
        return BitmapDescriptorFactory.fromBitmap(bitmap);
    }

    private void animateMarkerBounce(final Marker marker) {
        if (marker == null) return; // Prevent crash
        
        final android.os.Handler handler = new android.os.Handler();
        final long start = System.currentTimeMillis();
        final long duration = 600;

        final android.view.animation.Interpolator interpolator =
                new android.view.animation.BounceInterpolator();

        handler.post(new Runnable() {
            @Override
            public void run() {
                // Check if marker still exists and is valid
                if (marker == null || selectedLocationMarker == null || !marker.equals(selectedLocationMarker)) {
                    return; // Stop animation if marker was removed
                }
                
                long elapsed = System.currentTimeMillis() - start;
                float t = Math.max(1 - interpolator.getInterpolation((float) elapsed / duration), 0);

                try {
                    marker.setAnchor(0.5f, 1.0f + 0.5f * t);

                    if (t > 0.0) {
                        handler.postDelayed(this, 16);
                    } else {
                        marker.setAnchor(0.5f, 1.0f);
                    }
                } catch (Exception e) {
                    // Prevent crash if marker is removed during animation
                    return;
                }
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Clean up marker
        if (selectedLocationMarker != null) {
            try {
                selectedLocationMarker.remove();
            } catch (Exception e) {
                // Ignore if marker is already removed
            }
            selectedLocationMarker = null;
        }
        if (locationHelper != null) {
            locationHelper.stop();
        }
        if (geocodingHelper != null) {
            geocodingHelper.clear();
        }
    }
}
