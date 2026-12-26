package com.example.studentfood.data.remote.datasource;


import com.example.studentfood.data.remote.api.FollowApiService;
import com.example.studentfood.domain.model.user.Follow;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

@Singleton
public class FollowRemoteDataSource {

    private final FollowApiService apiService;

    @Inject
    public FollowRemoteDataSource(FollowApiService apiService) {
        this.apiService = apiService;
    }

    public Completable follow(String userId) {
        return apiService.followUser(userId).ignoreElement();
    }

    public Completable unfollow(String userId) {
        return apiService.unfollowUser(userId);
    }

    public Single<Boolean> isFollowing(String userId, String followerId) {
        return apiService.isFollowing(userId, followerId)
                .map(res -> res != null && res.isSuccess() && Boolean.TRUE.equals(res.getData()));
    }

    public Single<List<Follow>> getFollowing(String userId) {
        return apiService.getFollowing(userId)
                .map(res -> {
                    if (res == null || !res.isSuccess() || res.getData() == null) {
                        return Collections.<Follow>emptyList();
                    }
                    List<Follow> list = new ArrayList<>();
                    for (Map<String, Object> map : res.getData()) {
                        list.add(mapToFollow(map));
                    }
                    return list;
                });
    }

    public Single<List<Follow>> getFollowers(String userId) {
        return apiService.getFollowers(userId)
                .map(res -> {
                    if (res == null || !res.isSuccess() || res.getData() == null) {
                        return Collections.<Follow>emptyList();
                    }
                    List<Follow> list = new ArrayList<>();
                    for (Map<String, Object> map : res.getData()) {
                        list.add(mapToFollow(map));
                    }
                    return list;
                });
    }

    public Single<Map<String, Object>> getFollowCounts(String userId) {
        return apiService.getFollowCounts(userId)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null)
                        ? res.getData() : Collections.<String, Object>emptyMap());
    }

    private Follow mapToFollow(Map<String, Object> map) {
        Follow f = new Follow();
        if (map.get("followerId") != null) f.followerId = String.valueOf(map.get("followerId"));
        if (map.get("followingId") != null) f.followingId = String.valueOf(map.get("followingId"));
        Object createdObj = map.get("createdAt");
        if (createdObj instanceof Number) {
            f.createdAt = ((Number) createdObj).longValue();
        } else if (createdObj instanceof String) {
            try {
                f.createdAt = Instant.parse((String) createdObj).toEpochMilli();
            } catch (Exception ignored) {}
        }
        return f;
    }
}
