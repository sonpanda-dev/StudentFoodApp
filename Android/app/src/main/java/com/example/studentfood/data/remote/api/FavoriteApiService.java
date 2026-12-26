package com.example.studentfood.data.remote.api;


import com.example.studentfood.data.dto.ApiResponse;
import com.example.studentfood.data.dto.PageResponse;

import java.util.Map;

import io.reactivex.rxjava3.core.Single;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface FavoriteApiService {

    @POST("api/v1/favorites/toggle")
    Single<ApiResponse<Map<String, Object>>> toggleFavorite(@Body Map<String, String> body);

    @GET("api/v1/favorites")
    Single<ApiResponse<PageResponse<Map<String, Object>>>> getMyFavorites(
            @Query("targetType") String targetType,
            @Query("page") int page,
            @Query("size") int size
    );

    @GET("api/v1/favorites/check")
    Single<ApiResponse<Boolean>> checkFavorite(
            @Query("targetId") String targetId,
            @Query("targetType") String targetType
    );
}
