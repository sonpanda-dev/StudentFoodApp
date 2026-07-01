package com.example.studentfood.utils;

import android.util.Log;
import android.view.View;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.facebook.shimmer.ShimmerFrameLayout;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * LoadingStateManager - Quản lý trạng thái loading tập trung
 * Đảm bảo tất cả shimmer hiển thị/ẩn đồng bộ
 */
public class LoadingStateManager extends ViewModel {
    private static final String TAG = "LoadingStateManager";
    
    // Đếm số lượng task đang loading
    private final AtomicInteger loadingCount = new AtomicInteger(0);
    
    // LiveData để observe trạng thái loading tổng thể
    private final MutableLiveData<Boolean> isGlobalLoading = new MutableLiveData<>(false);
    
    // Map chứa các shimmer components để quản lý tập trung
    private final Map<String, ShimmerFrameLayout> shimmerComponents = new HashMap<>();
    
    // Map chứa các view cần ẩn/hiện khi loading
    private final Map<String, View> contentViews = new HashMap<>();
    
    // Các loại loading task
    public static final String LOADING_WEATHER = "weather";
    public static final String LOADING_PLACES = "places";
    public static final String LOADING_RESTAURANTS = "restaurants";
    public static final String LOADING_NEARBY = "nearby";
    public static final String LOADING_CAFE = "cafe";
    public static final String LOADING_FASTFOOD = "fastfood";
    public static final String LOADING_MARKET = "market";
    public static final String LOADING_VENDING = "vending";
    
    /**
     * Đăng ký shimmer component
     */
    public void registerShimmer(String key, ShimmerFrameLayout shimmer) {
        if (shimmer != null) {
            shimmerComponents.put(key, shimmer);
            Log.d(TAG, "Registered shimmer: " + key);
        }
    }
    
    /**
     * Đăng ký content view
     */
    public void registerContentView(String key, View view) {
        if (view != null) {
            contentViews.put(key, view);
            Log.d(TAG, "Registered content view: " + key);
        }
    }
    
    /**
     * Bắt đầu loading cho một task cụ thể
     */
    public void startLoading(String taskType) {
        int count = loadingCount.incrementAndGet();
        Log.d(TAG, "Start loading: " + taskType + " (total: " + count + ")");
        
        // Nếu là task đầu tiên, bật global loading
        if (count == 1) {
            isGlobalLoading.postValue(true);
            showAllShimmers();
        }
    }
    
    /**
     * Kết thúc loading cho một task cụ thể
     */
    public void stopLoading(String taskType) {
        int currentCount = loadingCount.get();
        
        // Protection: chỉ decrement nếu count > 0
        if (currentCount > 0) {
            int count = loadingCount.decrementAndGet();
            Log.d(TAG, "Stop loading: " + taskType + " (remaining: " + count + ")");
            
            // Nếu không còn task nào, tắt global loading
            if (count <= 0) {
                count = 0;
                loadingCount.set(0);
                isGlobalLoading.postValue(false);
                hideAllShimmers();
            }
        } else {
            Log.w(TAG, "Attempted to stop loading '" + taskType + "' but count is already 0. Ignoring.");
        }
    }
    
    /**
     * Bắt đầu nhiều loading cùng lúc (dùng cho initial load)
     */
    public void startBatchLoading(String... taskTypes) {
        Log.d(TAG, "Starting batch loading for: " + java.util.Arrays.toString(taskTypes));
        for (String taskType : taskTypes) {
            startLoading(taskType);
        }
    }
    
    /**
     * Kết thúc nhiều loading cùng lúc
     */
    public void stopBatchLoading(String... taskTypes) {
        Log.d(TAG, "Stopping batch loading for: " + java.util.Arrays.toString(taskTypes));
        for (String taskType : taskTypes) {
            stopLoading(taskType);
        }
    }
    
    /**
     * Hiển thị tất cả shimmer và ẩn content
     */
    private void showAllShimmers() {
        Log.d(TAG, "Showing ALL shimmers");
        
        // Hiển thị shimmer
        for (Map.Entry<String, ShimmerFrameLayout> entry : shimmerComponents.entrySet()) {
            ShimmerFrameLayout shimmer = entry.getValue();
            if (shimmer != null) {
                shimmer.setVisibility(View.VISIBLE);
                shimmer.startShimmer();
                Log.d(TAG, "Started shimmer: " + entry.getKey());
            }
        }
        
        // Ẩn content views
        for (Map.Entry<String, View> entry : contentViews.entrySet()) {
            View view = entry.getValue();
            if (view != null) {
                view.setVisibility(View.GONE);
                Log.d(TAG, "Hidden content: " + entry.getKey());
            }
        }
    }
    
    /**
     * Ẩn tất cả shimmer và hiển thị content
     */
    private void hideAllShimmers() {
        Log.d(TAG, "Hiding ALL shimmers");
        
        // Dừng shimmer
        for (Map.Entry<String, ShimmerFrameLayout> entry : shimmerComponents.entrySet()) {
            ShimmerFrameLayout shimmer = entry.getValue();
            if (shimmer != null) {
                shimmer.stopShimmer();
                shimmer.setVisibility(View.GONE);
                Log.d(TAG, "Stopped shimmer: " + entry.getKey());
            }
        }
        
        // Hiển thị content views
        for (Map.Entry<String, View> entry : contentViews.entrySet()) {
            View view = entry.getValue();
            if (view != null) {
                view.setVisibility(View.VISIBLE);
                Log.d(TAG, "Shown content: " + entry.getKey());
            }
        }
    }
    
    /**
     * Reset tất cả loading state
     */
    public void resetAll() {
        Log.d(TAG, "Resetting all loading states");
        loadingCount.set(0);
        isGlobalLoading.postValue(false);
        hideAllShimmers();
    }
    
    /**
     * Kiểm tra có đang loading không
     */
    public boolean isLoading() {
        return loadingCount.get() > 0;
    }
    
    /**
     * Get số lượng task đang loading
     */
    public int getLoadingCount() {
        return loadingCount.get();
    }
    
    /**
     * LiveData để observe trạng thái loading
     */
    public androidx.lifecycle.LiveData<Boolean> getGlobalLoadingState() {
        return isGlobalLoading;
    }
    
    /**
     * Cleanup resources
     */
    @Override
    protected void onCleared() {
        super.onCleared();
        Log.d(TAG, "Clearing LoadingStateManager");
        shimmerComponents.clear();
        contentViews.clear();
    }
}
