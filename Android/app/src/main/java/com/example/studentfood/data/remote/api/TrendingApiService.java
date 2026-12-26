package com.example.studentfood.data.remote.api;

import com.example.studentfood.data.dto.ApiResponse;

import java.util.List;
import java.util.Map;

import io.reactivex.rxjava3.core.Single;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface TrendingApiService {

    @GET("api/v1/trending/places")
    Single<ApiResponse<List<Map<String, Object>>>> getTrendingPlaces(
            @Query("universityId") String universityId,
            @Query("period") String period,
            @Query("limit") int limit
    );

    @GET("api/v1/trending/dishes")
    Single<ApiResponse<List<Map<String, Object>>>> getTrendingDishes(
            @Query("universityId") String universityId,
            @Query("limit") int limit
    );
}
