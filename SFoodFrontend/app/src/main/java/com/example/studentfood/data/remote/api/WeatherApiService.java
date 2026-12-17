package com.example.studentfood.data.remote.api;


import com.example.studentfood.data.dto.ApiResponse;

import java.util.Map;

import io.reactivex.rxjava3.core.Single;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface WeatherApiService {

    @GET("api/v1/weather/current")
    Single<ApiResponse<Map<String, Object>>> getCurrentWeather(
            @Query("latitude") double latitude,
            @Query("longitude") double longitude
    );
}
