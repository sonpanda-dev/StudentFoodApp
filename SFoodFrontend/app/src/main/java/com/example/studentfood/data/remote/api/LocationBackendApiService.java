package com.example.studentfood.data.remote.api;


import com.example.studentfood.data.dto.ApiResponse;

import java.util.List;
import java.util.Map;

import io.reactivex.rxjava3.core.Single;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface LocationBackendApiService {

    @GET("api/v1/locations/weather-suggestions")
    Single<ApiResponse<Map<String, Object>>> getWeatherSuggestions(
            @Query("latitude") double latitude,
            @Query("longitude") double longitude
    );

    @GET("api/v1/locations/campus-nearby")
    Single<ApiResponse<List<Map<String, Object>>>> getCampusNearby(
            @Query("universityId") String universityId,
            @Query("radius") Double radius
    );
}
