package com.example.studentfood.data.local;

import android.annotation.SuppressLint;
import android.content.Context;
import android.location.Location;
import android.location.LocationManager;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;

import com.google.android.gms.location.CurrentLocationRequest;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;

import javax.inject.Inject;
import javax.inject.Singleton;

import dagger.hilt.android.qualifiers.ApplicationContext;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.subjects.BehaviorSubject;

@Singleton
public class LocationDataSource {
    private static final String TAG = "LocationDataSource";
    private static final float DISTANCE_THRESHOLD = 100f;
    private static final long UPDATE_INTERVAL = 60_000L;
    private static final long FASTEST_INTERVAL = 30_000L;

    private final FusedLocationProviderClient fusedClient;
    private final Context context;

    private final BehaviorSubject<Location> locationSubject = BehaviorSubject.create();

    private LocationCallback continuousLocationCallback;
    private CancellationTokenSource singleLocationCancellation;
    private volatile Location lastLocation;

    @Inject
    public LocationDataSource(@ApplicationContext Context context) {
        this.context = context.getApplicationContext();
        this.fusedClient = LocationServices.getFusedLocationProviderClient(this.context);
    }

    @SuppressLint("MissingPermission")
    public Single<Location> getCurrentLocation() {
        return Single.create(emitter -> {
            stopSingleLocationRequest();

            CurrentLocationRequest request = new CurrentLocationRequest.Builder()
                    .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
                    .setMaxUpdateAgeMillis(0)
                    .setDurationMillis(15_000L)
                    .build();

            CancellationTokenSource cancellation = new CancellationTokenSource();
            singleLocationCancellation = cancellation;
            emitter.setCancellable(() -> {
                if (singleLocationCancellation == cancellation) {
                    singleLocationCancellation = null;
                }
                cancellation.cancel();
            });

            fusedClient.getCurrentLocation(request, cancellation.getToken())
                    .addOnSuccessListener(location -> {
                        if (singleLocationCancellation == cancellation) {
                            singleLocationCancellation = null;
                        }
                        if (location == null) {
                            if (!emitter.isDisposed()) {
                                emitter.onError(new Exception("Unable to retrieve a fresh location"));
                            }
                            return;
                        }

                        updateLocation(location);
                        if (!emitter.isDisposed()) {
                            emitter.onSuccess(location);
                        }
                    })
                    .addOnFailureListener(error -> {
                        if (singleLocationCancellation == cancellation) {
                            singleLocationCancellation = null;
                        }
                        if (!emitter.isDisposed()) {
                            emitter.onError(error);
                        }
                    });
        });
    }

    @SuppressLint("MissingPermission")
    public Single<Location> getCachedLocation() {
        return Single.create(emitter -> fusedClient.getLastLocation()
                .addOnSuccessListener(location -> {
                    if (location != null) {
                        updateLocation(location);
                        if (!emitter.isDisposed()) emitter.onSuccess(location);
                    } else if (!emitter.isDisposed()) {
                        emitter.onError(new Exception("Cached location is null"));
                    }
                })
                .addOnFailureListener(error -> {
                    if (!emitter.isDisposed()) emitter.onError(error);
                }));
    }

    public Observable<Location> observeLocationUpdates() {
        return locationSubject.hide();
    }

    public Location getLastCachedLocation() {
        return lastLocation;
    }

    public boolean isLocationUpdatesRunning() {
        return continuousLocationCallback != null;
    }

    @SuppressLint("MissingPermission")
    public void startLocationUpdates() {
        if (continuousLocationCallback != null) return;

        LocationRequest request = new LocationRequest.Builder(Priority.PRIORITY_BALANCED_POWER_ACCURACY, UPDATE_INTERVAL)
                .setMinUpdateIntervalMillis(FASTEST_INTERVAL)
                .setMinUpdateDistanceMeters(DISTANCE_THRESHOLD)
                .setWaitForAccurateLocation(false)
                .build();

        LocationCallback callback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult result) {
                Location location = result.getLastLocation();
                if (location == null) return;
                if (shouldUpdate(location)) {
                    updateLocation(location);
                }
            }
        };
        continuousLocationCallback = callback;

        try {
            fusedClient.requestLocationUpdates(request, callback, Looper.getMainLooper())
                    .addOnFailureListener(error -> {
                        if (continuousLocationCallback == callback) {
                            continuousLocationCallback = null;
                        }
                        Log.e(TAG, "Cannot start continuous location updates", error);
                    });
        } catch (SecurityException e) {
            Log.e(TAG, "Location permission is missing", e);
            continuousLocationCallback = null;
        }
    }

    public void stopLocationUpdates() {
        if (continuousLocationCallback == null) return;
        fusedClient.removeLocationUpdates(continuousLocationCallback);
        continuousLocationCallback = null;
    }

    private void stopSingleLocationRequest() {
        if (singleLocationCancellation != null) {
            singleLocationCancellation.cancel();
            singleLocationCancellation = null;
        }
    }

    /**
     * Dừng toàn bộ tất cả các loại request location (Cả stream lẫn single-shot request)
     */
    public void stopAllLocationRequests() {
        stopLocationUpdates();
        stopSingleLocationRequest();
    }

    public boolean isGpsEnabled() {
        LocationManager locationManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
        if (locationManager == null) return false;
        try {
            // Kiểm tra cả GPS và Network provider cho độ tin cậy cao hơn
            return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                    locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);
        } catch (Exception e) {
            Log.e(TAG, "Cannot check GPS state", e);
            return false;
        }
    }

    private void updateLocation(Location location) {
        if (location == null) return;
        lastLocation = location;
        locationSubject.onNext(location);
    }

    private boolean shouldUpdate(Location newLocation) {
        if (newLocation == null) return false;
        if (lastLocation == null) return true;
        return lastLocation.distanceTo(newLocation) >= DISTANCE_THRESHOLD;
    }

}
