package com.example.studentfood.data.remote.datasource;


import com.example.studentfood.data.remote.api.LeaderboardApiService;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Single;

@Singleton
public class LeaderboardRemoteDataSource {

    private final LeaderboardApiService leaderboardApiService;

    @Inject
    public LeaderboardRemoteDataSource(LeaderboardApiService leaderboardApiService) {
        this.leaderboardApiService = leaderboardApiService;
    }

    public Single<Map<String, Object>> getOverviewLeaderboard() {
        return leaderboardApiService.getOverviewLeaderboard()
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<List<Map<String, Object>>> getUserLeaderboard() {
        return leaderboardApiService.getUserLeaderboard()
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<Map<String, Object>>emptyList());
    }

    public Single<List<Map<String, Object>>> getPlaceLeaderboard() {
        return leaderboardApiService.getPlaceLeaderboard()
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<Map<String, Object>>emptyList());
    }

    public Single<List<Map<String, Object>>> getReviewLeaderboard() {
        return leaderboardApiService.getReviewLeaderboard()
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<Map<String, Object>>emptyList());
    }

    public Single<List<Map<String, Object>>> getPostLeaderboard() {
        return leaderboardApiService.getPostLeaderboard()
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<Map<String, Object>>emptyList());
    }

    public Single<List<Map<String, Object>>> getUniversityLeaderboard() {
        return leaderboardApiService.getUniversityLeaderboard()
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<Map<String, Object>>emptyList());
    }
}
