package com.example.studentfood.data.remote.datasource;


import com.example.studentfood.data.remote.api.StudentApiService;
import com.example.studentfood.domain.model.user.StudentProfile;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

@Singleton
public class StudentRemoteDataSource {

    private final StudentApiService apiService;

    @Inject
    public StudentRemoteDataSource(StudentApiService apiService) {
        this.apiService = apiService;
    }

    public Single<StudentProfile> getStudentProfile(String userId) {
        return apiService.getStudentProfile(userId)
                .map(res -> {
                    if (res != null && res.isSuccess() && res.getData() != null) {
                        return mapToStudentProfile(res.getData());
                    }
                    throw new RuntimeException("Failed to fetch student profile");
                });
    }

    public Completable updateUniversity(String userId, String university) {
        Map<String, Object> req = new HashMap<>();
        req.put("universityId", university);
        return apiService.updateProfile(userId, req).ignoreElement();
    }

    public Completable updateProfile(StudentProfile profile) {
        Map<String, Object> req = new HashMap<>();
        req.put("universityId", profile.university);
        req.put("rewardPoints", profile.rewardPoints);
        req.put("totalReviews", profile.totalReviews);
        return apiService.updateProfile(profile.userId, req).ignoreElement();
    }

    public Completable updatePoints(String userId, int points) {
        return apiService.updatePoints(userId, points).ignoreElement();
    }

    public Single<List<StudentProfile>> getLeaderboard(int limit) {
        return apiService.getLeaderboard(limit)
                .map(res -> {
                    if (res == null || !res.isSuccess() || res.getData() == null) {
                        return Collections.<StudentProfile>emptyList();
                    }
                    List<StudentProfile> list = new ArrayList<>();
                    for (Map<String, Object> map : res.getData()) {
                        list.add(mapToStudentProfile(map));
                    }
                    return list;
                });
    }

    private StudentProfile mapToStudentProfile(Map<String, Object> map) {
        StudentProfile profile = new StudentProfile();
        if (map.get("userId") != null) {
            profile.userId = String.valueOf(map.get("userId"));
        }
        if (map.get("universityId") != null) {
            profile.university = String.valueOf(map.get("universityId"));
        }
        if (map.get("rewardPoints") instanceof Number) {
            profile.rewardPoints = ((Number) map.get("rewardPoints")).intValue();
        }
        if (map.get("totalReviews") instanceof Number) {
            profile.totalReviews = ((Number) map.get("totalReviews")).intValue();
        }
        return profile;
    }
}
