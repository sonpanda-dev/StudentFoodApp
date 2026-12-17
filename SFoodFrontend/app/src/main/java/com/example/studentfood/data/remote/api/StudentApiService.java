package com.example.studentfood.data.remote.api;


import com.example.studentfood.data.dto.ApiResponse;
import com.example.studentfood.data.dto.PageResponse;

import java.util.List;
import java.util.Map;

import io.reactivex.rxjava3.core.Single;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface StudentApiService {

    @GET("api/v1/students/{userId}")
    Single<ApiResponse<Map<String, Object>>> getStudentProfile(@Path("userId") String userId);

    @PUT("api/v1/students/{userId}")
    Single<ApiResponse<Map<String, Object>>> updateProfile(
            @Path("userId") String userId,
            @Body Map<String, Object> request
    );

    @POST("api/v1/students/{userId}/points")
    Single<ApiResponse<Map<String, Object>>> updatePoints(
            @Path("userId") String userId,
            @Query("points") int points
    );

    @GET("api/v1/students/{userId}/point-transactions")
    Single<ApiResponse<PageResponse<Map<String, Object>>>> getPointTransactions(
            @Path("userId") String userId,
            @Query("page") int page,
            @Query("size") int size
    );

    @GET("api/v1/students/leaderboard")
    Single<ApiResponse<List<Map<String, Object>>>> getLeaderboard(@Query("limit") int limit);

    @GET("api/v1/students/{userId}/points-summary")
    Single<ApiResponse<Map<String, Object>>> getPointsSummary(@Path("userId") String userId);

    @PUT("api/v1/students/{userId}/equip-title")
    Single<ApiResponse<Map<String, Object>>> equipTitle(
            @Path("userId") String userId,
            @Body Map<String, String> body
    );
}
