package com.example.studentfood.data.remote.api;


import com.example.studentfood.data.dto.ApiResponse;

import java.util.List;
import java.util.Map;

import io.reactivex.rxjava3.core.Single;
import retrofit2.http.GET;

public interface LeaderboardApiService {

    @GET("api/v1/leaderboard")
    Single<ApiResponse<Map<String, Object>>> getOverviewLeaderboard();

    @GET("api/v1/leaderboard/users")
    Single<ApiResponse<List<Map<String, Object>>>> getUserLeaderboard();

    @GET("api/v1/leaderboard/places")
    Single<ApiResponse<List<Map<String, Object>>>> getPlaceLeaderboard();

    @GET("api/v1/leaderboard/reviews")
    Single<ApiResponse<List<Map<String, Object>>>> getReviewLeaderboard();

    @GET("api/v1/leaderboard/posts")
    Single<ApiResponse<List<Map<String, Object>>>> getPostLeaderboard();

    @GET("api/v1/leaderboard/universities")
    Single<ApiResponse<List<Map<String, Object>>>> getUniversityLeaderboard();
}
