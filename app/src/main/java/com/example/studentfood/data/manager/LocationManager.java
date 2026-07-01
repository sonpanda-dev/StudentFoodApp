package com.example.studentfood.data.manager;

import android.annotation.SuppressLint;
import android.content.Context;
import android.location.Location;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.android.gms.location.*;

import java.util.concurrent.CopyOnWriteArrayList;

/**
 * MVVM-ready LocationManager
 * - No UI coupling
 * - Exposes LiveData
 * - Safe for multiple ViewModels
 */
public class LocationManager {

    private static final String TAG = "LocationManager";

    private static final float DISTANCE_THRESHOLD = 100f;
    private static final long UPDATE_INTERVAL = 60000;
    private static final long FASTEST_INTERVAL = 30000;

    private static LocationManager instance;

    private final FusedLocationProviderClient fusedClient;

    private Location lastLocation;

    // ================= LIVE DATA =================
    private final MutableLiveData<Location> locationLiveData = new MutableLiveData<>();

    // ================= LOCATION CALLBACK =================
    private LocationCallback locationCallback;

    // optional: observers list (for non-ViewModel usage)
    private final CopyOnWriteArrayList<LocationObserver> observers = new CopyOnWriteArrayList<>();

    public interface LocationObserver {
        void onLocationChanged(Location location);
    }

    private LocationManager(Context context) {
        this.fusedClient =
                LocationServices.getFusedLocationProviderClient(
                        context.getApplicationContext()
                );
    }

    public static synchronized LocationManager getInstance(Context context) {
        if (instance == null) {
            instance = new LocationManager(context);
        }
        return instance;
    }

    // ================= MVVM OUTPUT =================

    public LiveData<Location> getLocationLiveData() {
        return locationLiveData;
    }

    public Location getCachedLocation() {
        return lastLocation;
    }

    // ================= ONE SHOT LOCATION =================

    @SuppressLint("MissingPermission")
    public void getLastLocation(OnLocationResult callback) {
        fusedClient.getLastLocation()
                .addOnSuccessListener(location -> {
                    if (location != null) {
                        updateLocation(location);
                        callback.onResult(location);
                    } else {
                        requestSingleUpdate(callback);
                    }
                });
    }

    public interface OnLocationResult {
        void onResult(Location location);
    }

    @SuppressLint("MissingPermission")
    private void requestSingleUpdate(OnLocationResult callback) {

        LocationRequest request = new LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY,
                1000
        ).setMaxUpdates(1).build();

        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult result) {
                Location loc = result.getLastLocation();
                if (loc != null) {
                    updateLocation(loc);
                    callback.onResult(loc);
                }
                stopLocationUpdates();
            }
        };

        fusedClient.requestLocationUpdates(
                request,
                locationCallback,
                Looper.getMainLooper()
        );
    }

    // ================= CONTINUOUS UPDATES =================

    @SuppressLint("MissingPermission")
    public void startLocationUpdates() {

        if (locationCallback != null) return;

        LocationRequest request = new LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY,
                UPDATE_INTERVAL
        )
                .setMinUpdateIntervalMillis(FASTEST_INTERVAL)
                .setMinUpdateDistanceMeters(DISTANCE_THRESHOLD)
                .build();

        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult result) {
                Location loc = result.getLastLocation();
                if (loc != null && shouldUpdate(loc)) {
                    updateLocation(loc);
                }
            }
        };

        try {
            fusedClient.requestLocationUpdates(
                    request,
                    locationCallback,
                    Looper.getMainLooper()
            );
        } catch (SecurityException e) {
            Log.e(TAG, "Permission error: " + e.getMessage());
        }
    }

    public void stopLocationUpdates() {
        if (locationCallback != null) {
            fusedClient.removeLocationUpdates(locationCallback);
            locationCallback = null;
        }
    }

    // ================= CORE UPDATE =================

    private void updateLocation(Location location) {
        lastLocation = location;

        // LiveData for MVVM
        locationLiveData.postValue(location);

        // manual observers (optional legacy support)
        for (LocationObserver obs : observers) {
            obs.onLocationChanged(location);
        }
    }

    private boolean shouldUpdate(Location newLocation) {
        if (lastLocation == null) return true;
        return lastLocation.distanceTo(newLocation) >= DISTANCE_THRESHOLD;
    }

    // ================= OPTIONAL OBSERVER API =================

    public void addObserver(LocationObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(LocationObserver observer) {
        observers.remove(observer);
    }
}