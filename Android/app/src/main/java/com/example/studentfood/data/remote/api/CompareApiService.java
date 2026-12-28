package com.example.studentfood.data.remote.api;

import com.example.studentfood.data.dto.ApiResponse;

import java.util.List;
import java.util.Map;

import io.reactivex.rxjava3.core.Single;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface CompareApiService {

    @GET("api/v1/compare/dishes")
    Single<ApiResponse<Map<String, Object>>> compareDishes(
            @Query("q") String query,
            @Query("latitude") Double latitude,
            @Query("longitude") Double longitude,
            @Query("radiusKm") Double radiusKm,
            @Query("universityId") String universityId,
            @Query("sortBy") String sortBy
    );

    @GET("api/v1/compare/popular-dishes")
    Single<ApiResponse<List<Map<String, Object>>>> getPopularCompareDishes(
            @Query("universityId") String universityId
    );
}
