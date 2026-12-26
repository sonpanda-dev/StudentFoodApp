package com.example.studentfood.domain.repository.admin;

import com.example.studentfood.domain.model.user.AdminRecentActivity;
import com.example.studentfood.domain.model.user.DashboardContentStats;
import com.example.studentfood.domain.model.user.DashboardOverviewStats;

import java.util.List;

import io.reactivex.rxjava3.core.Single;

public interface AdminDashboardRepository {
    Single<DashboardOverviewStats> getOverviewStats();
    Single<DashboardContentStats> getContentStats();
    Single<List<AdminRecentActivity>> getRecentActivities(int limit);
    Single<List<Float>> getActivityChartData(int days);
}
