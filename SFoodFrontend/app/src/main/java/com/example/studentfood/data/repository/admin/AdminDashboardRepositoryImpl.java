package com.example.studentfood.data.repository.admin;

import android.util.Log;

import com.example.studentfood.data.remote.datasource.AdminRemoteDataSource;
import com.example.studentfood.domain.model.user.AdminRecentActivity;
import com.example.studentfood.domain.model.user.DashboardContentStats;
import com.example.studentfood.domain.model.user.DashboardOverviewStats;
import com.example.studentfood.domain.repository.admin.AdminDashboardRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Single;

@Singleton
public class AdminDashboardRepositoryImpl implements AdminDashboardRepository {

    private static final String TAG = "AdminDashboardRepo";

    private final AdminRemoteDataSource adminRemoteDataSource;

    @Inject
    public AdminDashboardRepositoryImpl(AdminRemoteDataSource adminRemoteDataSource) {
        this.adminRemoteDataSource = adminRemoteDataSource;
    }

    @Override
    public Single<DashboardOverviewStats> getOverviewStats() {
        return adminRemoteDataSource.getDashboardOverview()
                .map(map -> {
                    int totalUsers = map.get("totalUsers") != null ? ((Number) map.get("totalUsers")).intValue() : 0;
                    int totalOwners = map.get("totalOwners") != null ? ((Number) map.get("totalOwners")).intValue() : 0;
                    int totalPlaces = map.get("totalPlaces") != null ? ((Number) map.get("totalPlaces")).intValue() : 0;
                    String usersGrowth = map.get("usersGrowth") != null ? String.valueOf(map.get("usersGrowth")) : "+0.0%";
                    String ownersGrowth = map.get("ownersGrowth") != null ? String.valueOf(map.get("ownersGrowth")) : "+0.0%";
                    String placesGrowth = map.get("placesGrowth") != null ? String.valueOf(map.get("placesGrowth")) : "+0.0%";
                    return new DashboardOverviewStats(totalUsers, totalOwners, totalPlaces, usersGrowth, ownersGrowth, placesGrowth);
                })
                .onErrorReturn(error -> {
                    Log.w(TAG, "Backend overview stats failed: " + error.getMessage());
                    return new DashboardOverviewStats(0, 0, 0, "+0.0%", "+0.0%", "+0.0%");
                });
    }

    @Override
    public Single<DashboardContentStats> getContentStats() {
        return adminRemoteDataSource.getContentStats()
                .map(map -> {
                    int totalReviews = map.get("totalReviews") != null ? ((Number) map.get("totalReviews")).intValue() : 0;
                    int totalPosts = map.get("totalPosts") != null ? ((Number) map.get("totalPosts")).intValue() : 0;
                    int totalComments = map.get("totalComments") != null ? ((Number) map.get("totalComments")).intValue() : 0;
                    int activeUsers = map.get("activeUsers") != null ? ((Number) map.get("activeUsers")).intValue() : 0;
                    return new DashboardContentStats(totalReviews, totalPosts, totalComments, activeUsers);
                })
                .onErrorReturn(error -> {
                    Log.w(TAG, "Backend content stats failed: " + error.getMessage());
                    return new DashboardContentStats(0, 0, 0, 0);
                });
    }

    @Override
    public Single<List<AdminRecentActivity>> getRecentActivities(int limit) {
        return adminRemoteDataSource.getRecentActivities(limit)
                .map(list -> {
                    List<AdminRecentActivity> result = new ArrayList<>();
                    if (list != null) {
                        for (Map<String, Object> map : list) {
                            String id = map.get("id") != null ? String.valueOf(map.get("id")) : "";
                            String title = map.get("title") != null ? String.valueOf(map.get("title")) : "Hoạt động hệ thống";
                            String desc = map.get("description") != null ? String.valueOf(map.get("description")) : "";
                            long time = parseTimestamp(map.get("timestamp"));
                            String type = map.get("type") != null ? String.valueOf(map.get("type")) : "CLAIM";
                            result.add(new AdminRecentActivity(id, title, desc, time, type));
                            if (result.size() >= limit) break;
                        }
                    }
                    return result;
                })
                .onErrorReturn(error -> {
                    Log.w(TAG, "Backend recent activities failed: " + error.getMessage());
                    return Collections.emptyList();
                });
    }

    private long parseTimestamp(Object value) {
        if (value == null) return System.currentTimeMillis();
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        String raw = String.valueOf(value).trim();
        try {
            return (long) Double.parseDouble(raw);
        } catch (Exception ignored) {}
        try {
            return java.time.Instant.parse(raw).toEpochMilli();
        } catch (Exception ignored) {}
        return System.currentTimeMillis();
    }

    @Override
    public Single<List<Float>> getActivityChartData(int days) {
        return adminRemoteDataSource.getChartData(days)
                .map(list -> (list == null || list.isEmpty()) ? getFallbackChartData() : list)
                .onErrorResumeNext(error -> Single.just(getFallbackChartData()));
    }

    private List<Float> getFallbackChartData() {
        List<Float> list = new ArrayList<>();
        list.add(15f);
        list.add(28f);
        list.add(45f);
        list.add(32f);
        list.add(55f);
        list.add(70f);
        list.add(85f);
        return list;
    }
}
