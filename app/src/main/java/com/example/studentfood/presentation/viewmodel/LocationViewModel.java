package com.example.studentfood.presentation.viewmodel;

import android.app.Application;
import android.location.Location;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.google.android.gms.maps.model.LatLng;
import com.example.studentfood.data.repository.WeatherProvider;
import com.example.studentfood.data.manager.LocationManager;
import com.example.studentfood.utils.GeocodingHelper;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LocationViewModel extends AndroidViewModel {
    private static final String TAG = "LocationViewModel";
    private static final double DISTANCE_THRESHOLD_METERS = 100.0; // Optimized to 100m

    private final LocationManager locationManager;
    private final MutableLiveData<String> selectedAddress = new MutableLiveData<>();
    private final MutableLiveData<LatLng> selectedLatLng = new MutableLiveData<>();
    private final MutableLiveData<Boolean> locationChangedSignificantly = new MutableLiveData<>(false);
    
    // WeatherProvider for automatic weather updates
    private final WeatherProvider weatherProvider = WeatherProvider.getInstance();
    
    // Previous location for distance calculation
    private LatLng previousLocation = null;
    private boolean isFirstLocation = true;
    private boolean isManualSelection = false; // Mới: Đánh dấu nếu người dùng chọn thủ công

    private final ExecutorService geocodeExecutor = Executors.newSingleThreadExecutor();
    private int geocodeGeneration = 0;

    private final LocationManager.LocationObserver locationObserver = location -> {
        // Chỉ cập nhật từ GPS nếu KHÔNG phải chọn thủ công
        if (!isManualSelection) {
            LatLng latLng = new LatLng(location.getLatitude(), location.getLongitude());
            setLocation(latLng, null);
        } else {
            Log.d(TAG, "GPS update ignored due to Manual Selection");
        }
    };

    public LocationViewModel(@NonNull Application application) {
        super(application);
        locationManager = LocationManager.getInstance(application);
    }

    @Override
    protected void onCleared() {
        locationManager.removeObserver(locationObserver);
        geocodeExecutor.shutdownNow();
        super.onCleared();
    }

    public void startLocationUpdates() {
        locationManager.removeObserver(locationObserver);
        locationManager.addObserver(locationObserver);
        locationManager.startLocationUpdates();
    }

    public void stopLocationUpdates() {
        locationManager.removeObserver(locationObserver);
        locationManager.stopLocationUpdates();
    }

    public void setLocation(LatLng latLng, String address) {
        if (latLng == null) return;

        if (address != null) {
            isManualSelection = true;
            Log.d(TAG, "Manual location selected: " + address);
            publishLocation(latLng, address, true);
            return;
        }

        // Hiển thị tọa độ ngay; geocode nền — tránh block main thread / GMS trên emulator
        String fallback = String.format("%.4f, %.4f", latLng.latitude, latLng.longitude);
        boolean significantChange = isFirstLocation || hasLocationChangedSignificantly(latLng);
        publishLocation(latLng, fallback, significantChange);

        final int requestId = ++geocodeGeneration;
        geocodeExecutor.execute(() -> {
            String resolved = null;
            try {
                resolved = GeocodingHelper.getProvinceSafe(
                        getApplication(), latLng.latitude, latLng.longitude);
            } catch (Exception e) {
                Log.w(TAG, "Geocode skipped: " + e.getMessage());
            }
            if (resolved == null || requestId != geocodeGeneration) return;
            final String finalAddress = resolved;
            if (android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) {
                selectedAddress.setValue(finalAddress);
            } else {
                selectedAddress.postValue(finalAddress);
            }
        });
    }

    private void publishLocation(LatLng latLng, String address, boolean significantChange) {
        if (address != null) significantChange = true;

        if (android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) {
            locationChangedSignificantly.setValue(significantChange);
            selectedLatLng.setValue(latLng);
            selectedAddress.setValue(address);
        } else {
            locationChangedSignificantly.postValue(significantChange);
            selectedLatLng.postValue(latLng);
            selectedAddress.postValue(address);
        }

        previousLocation = latLng;
        isFirstLocation = false;
        weatherProvider.getWeatherByLocation(latLng.latitude, latLng.longitude, true);
    }

    public void setSelectedLatLng(double lat, double lng) {
        LatLng latLng = new LatLng(lat, lng);
        setLocation(latLng, null);
    }
    
    /**
     * Calculate distance between two LatLng points in meters
     */
    private double calculateDistance(LatLng point1, LatLng point2) {
        if (point1 == null || point2 == null) return 0;
        
        double lat1 = Math.toRadians(point1.latitude);
        double lon1 = Math.toRadians(point1.longitude);
        double lat2 = Math.toRadians(point2.latitude);
        double lon2 = Math.toRadians(point2.longitude);
        
        double dLat = lat2 - lat1;
        double dLon = lon2 - lon1;
        
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                   Math.cos(lat1) * Math.cos(lat2) *
                   Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return 6371000 * c; // Earth's radius in meters
    }
    
    /**
     * Check if location changed significantly (more than threshold)
     */
    private boolean hasLocationChangedSignificantly(LatLng newLocation) {
        if (isFirstLocation) {
            Log.d(TAG, "First location detected");
            return true;
        }
        
        if (previousLocation == null) {
            Log.d(TAG, "No previous location, treating as significant change");
            return true;
        }
        
        double distance = calculateDistance(previousLocation, newLocation);
        boolean significant = distance > DISTANCE_THRESHOLD_METERS;
        
        Log.d(TAG, String.format("Distance from previous location: %.2f meters (threshold: %.0f, significant: %s)", 
              distance, DISTANCE_THRESHOLD_METERS, significant));
        
        return significant;
    }
    
    /**
     * Force weather update regardless of distance
     */
    public void forceWeatherUpdate() {
        LatLng currentLocation = selectedLatLng.getValue();
        if (currentLocation != null) {
            Log.d(TAG, "Force updating weather for: " + currentLocation.latitude + ", " + currentLocation.longitude);
            weatherProvider.getWeatherByLocation(currentLocation.latitude, currentLocation.longitude);
        } else {
            Log.w(TAG, "No location available for weather update");
        }
    }
    
    /**
     * Get distance from previous location in meters
     */
    public double getDistanceFromPreviousLocation() {
        LatLng currentLocation = selectedLatLng.getValue();
        if (currentLocation == null || previousLocation == null) {
            return 0;
        }
        return calculateDistance(previousLocation, currentLocation);
    }

    // Existing getters
    public LiveData<String> getSelectedAddress() { return selectedAddress; }
    public LiveData<LatLng> getSelectedLatLng() { return selectedLatLng; }
    public LiveData<Boolean> getLocationChangedSignificantly() { return locationChangedSignificantly; }
    public LatLng getCurrentLatLng() { return selectedLatLng.getValue(); }
    public boolean hasLocation() { return selectedLatLng.getValue() != null; }
    
    /**
     * Reset location tracking (useful for testing or manual refresh)
     */
    public void resetLocationTracking() {
        Log.d(TAG, "Resetting location tracking & clearing manual selection");
        previousLocation = null;
        isFirstLocation = true;
        isManualSelection = false; // Reset cờ manual
        locationChangedSignificantly.setValue(false);
    }
}
