package com.example.studentfood.data.remote.api;


import com.example.studentfood.data.dto.ApiResponse;

import java.util.List;
import java.util.Map;

import io.reactivex.rxjava3.core.Single;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface CheckInApiService {

    @POST("api/v1/restaurants/{placeId}/check-in")
    Single<ApiResponse<Map<String, Object>>> checkIn(
            @Path("placeId") String placeId,
            @Body Map<String, Object> request
    );

    @GET("api/v1/restaurants/{placeId}/check-ins")
    Single<ApiResponse<List<Map<String, Object>>>> getPlaceCheckIns(
            @Path("placeId") String placeId
    );

    @GET("api/v1/check-ins/user/{userId}")
    Single<ApiResponse<List<Map<String, Object>>>> getUserCheckIns(
            @Path("userId") String userId
    );

    @GET("api/v1/restaurants/{placeId}/check-in-stats")
    Single<ApiResponse<Map<String, Object>>> getCheckInStats(
            @Path("placeId") String placeId,
            @Query("userId") String userId
    );
}
