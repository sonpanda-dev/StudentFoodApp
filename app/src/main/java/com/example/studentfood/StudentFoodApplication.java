package com.example.studentfood;

import android.app.Application;
import android.util.Log;

/**
 * Application entry point — khởi tạo tài nguyên dùng chung một lần khi app start.
 */
public class StudentFoodApplication extends Application {

    private static final String TAG = "StudentFoodApp";

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "Application initialized");
    }
}
