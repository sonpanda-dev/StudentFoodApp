package com.example.studentfood.core.location;

import com.example.studentfood.domain.repository.common.LocationRepository;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;

import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;

/** Permission helpers only. Location fixes are requested through LocationRepository. */
public final class LocationHelper {

    private LocationHelper() {
        // Utility class.
    }

    public static boolean hasFineLocationPermission(@NonNull Context context) {
        return ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED;
    }

    public static boolean hasCoarseLocationPermission(@NonNull Context context) {
        return ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED;
    }

    public static boolean hasLocationPermission(@NonNull Context context) {
        return hasFineLocationPermission(context) || hasCoarseLocationPermission(context);
    }

    public static boolean hasPreciseLocationPermission(@NonNull Context context) {
        return hasFineLocationPermission(context);
    }

    public static void requestLocationPermission(@NonNull ActivityResultLauncher<String[]> launcher) {
        launcher.launch(new String[]{
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
        });
    }

    public static void requestPreciseLocationPermission(@NonNull ActivityResultLauncher<String[]> launcher) {
        launcher.launch(new String[]{Manifest.permission.ACCESS_FINE_LOCATION});
    }
}
