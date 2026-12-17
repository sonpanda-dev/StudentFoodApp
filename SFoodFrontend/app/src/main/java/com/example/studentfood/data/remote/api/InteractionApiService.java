package com.example.studentfood.data.remote.api;


import com.example.studentfood.data.dto.ApiResponse;

import java.util.Map;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface InteractionApiService {

    @POST("api/v1/interactions")
    Single<ApiResponse<Map<String, Object>>> recordInteraction(@Body Map<String, Object> body);

    @DELETE("api/v1/interactions")
    Completable removeInteraction(
            @Query("refId") String refId,
            @Query("refType") String refType,
            @Query("interactionType") String interactionType
    );

    @GET("api/v1/interactions/status")
    Single<ApiResponse<Boolean>> checkStatus(
            @Query("refId") String refId,
            @Query("refType") String refType,
            @Query("interactionType") String interactionType,
            @Query("userId") String userId
    );

    @GET("api/v1/interactions/count")
    Single<ApiResponse<Long>> getCount(
            @Query("refId") String refId,
            @Query("refType") String refType,
            @Query("interactionType") String interactionType
    );
}
