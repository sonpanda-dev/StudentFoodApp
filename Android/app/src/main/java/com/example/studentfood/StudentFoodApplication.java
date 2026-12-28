package com.example.studentfood;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;

import java.io.File;

import coil.ImageLoader;
import coil.ImageLoaderFactory;
import coil.disk.DiskCache;
import coil.memory.MemoryCache;
import dagger.hilt.android.HiltAndroidApp;

/**
 * Application entry point — khởi tạo tài nguyên dùng chung một lần khi app start.
 */
@HiltAndroidApp
public class StudentFoodApplication extends Application implements ImageLoaderFactory {

    private static final String TAG = "StudentFoodApp";

    @Override
    public void onCreate() {
        super.onCreate();
        org.maplibre.android.MapLibre.getInstance(this);
        com.example.studentfood.core.utils.DarkModeAnimationHelper.initAppTheme(this);
        com.example.studentfood.core.ui.theme.AppThemeManager.init(this);
        setupRxJavaErrorHandler();
    }

    @NonNull
    @Override
    public ImageLoader newImageLoader() {
        return new ImageLoader.Builder(this)
                .memoryCache(() -> new MemoryCache.Builder(this)
                        .maxSizePercent(0.25)
                        .build())
                .diskCache(() -> new DiskCache.Builder()
                        .directory(new File(getCacheDir(), "coil_image_cache"))
                        .maxSizeBytes(80L * 1024L * 1024L)
                        .build())
                .allowRgb565(true)
                .respectCacheHeaders(false)
                .crossfade(false)
                .build();
    }

    private void setupRxJavaErrorHandler() {
        io.reactivex.rxjava3.plugins.RxJavaPlugins.setErrorHandler(e -> {
            if (e instanceof io.reactivex.rxjava3.exceptions.UndeliverableException) {
                e = e.getCause();
            }
            if ((e instanceof java.io.IOException) || (e instanceof java.net.SocketException)) {
                // Irrelevant network errors
                return;
            }
            if (e instanceof InterruptedException || e instanceof java.io.InterruptedIOException) {
                // Interrupted by disposal
                return;
            }
            if (e instanceof NullPointerException || e instanceof IllegalArgumentException) {
                // Bug in the application
                Thread.currentThread().getUncaughtExceptionHandler()
                        .uncaughtException(Thread.currentThread(), e);
                return;
            }
            if (e instanceof IllegalStateException) {
                // Bug in RxJava or custom operator
                Thread.currentThread().getUncaughtExceptionHandler()
                        .uncaughtException(Thread.currentThread(), e);
                return;
            }
            Log.w(TAG, "Undeliverable exception received, not further handling", e);
        });
    }
}
