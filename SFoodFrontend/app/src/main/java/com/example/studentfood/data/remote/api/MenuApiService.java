package com.example.studentfood.data.remote.api;


import com.example.studentfood.data.dto.ApiResponse;

import java.util.Map;

import io.reactivex.rxjava3.core.Single;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface MenuApiService {

    @GET("api/v1/restaurants/{placeId}/menu")
    Single<ApiResponse<Map<String, Object>>> getRestaurantMenu(
            @Path("placeId") String placeId,
            @Query("includeUnavailable") boolean includeUnavailable
    );

    @GET("api/v1/menu-items/{itemId}")
    Single<ApiResponse<Map<String, Object>>> getMenuItemDetail(
            @Path("itemId") String itemId
    );

    @POST("api/v1/restaurants/{placeId}/menu-categories")
    Single<ApiResponse<Map<String, Object>>> createCategory(
            @Path("placeId") String placeId,
            @Body Map<String, Object> request
    );

    @PUT("api/v1/menu-categories/{categoryId}")
    Single<ApiResponse<Map<String, Object>>> updateCategory(
            @Path("categoryId") String categoryId,
            @Body Map<String, Object> request
    );

    @DELETE("api/v1/menu-categories/{categoryId}")
    Single<ApiResponse<Map<String, Object>>> deleteCategory(
            @Path("categoryId") String categoryId
    );

    @POST("api/v1/restaurants/{placeId}/menu-items")
    Single<ApiResponse<Map<String, Object>>> createMenuItem(
            @Path("placeId") String placeId,
            @Body Map<String, Object> request
    );

    @PUT("api/v1/menu-items/{itemId}")
    Single<ApiResponse<Map<String, Object>>> updateMenuItem(
            @Path("itemId") String itemId,
            @Body Map<String, Object> request
    );

    @DELETE("api/v1/menu-items/{itemId}")
    Single<ApiResponse<Map<String, Object>>> deleteMenuItem(
            @Path("itemId") String itemId
    );

    @PATCH("api/v1/menu-items/{itemId}/availability")
    Single<ApiResponse<Map<String, Object>>> updateItemAvailability(
            @Path("itemId") String itemId,
            @Body Map<String, Object> request
    );

    @POST("api/v1/restaurants/{placeId}/menu-contributions")
    Single<ApiResponse<Map<String, Object>>> contributeMenuItem(
            @Path("placeId") String placeId,
            @Body Map<String, Object> request
    );

    @GET("api/v1/restaurants/{placeId}/menu-contributions")
    Single<ApiResponse<java.util.List<Map<String, Object>>>> getMenuContributions(
            @Path("placeId") String placeId,
            @Query("status") String status
    );

    @GET("api/v1/menu-contributions/pending")
    Single<ApiResponse<Map<String, Object>>> getPendingMenuContributions(
            @Query("page") int page,
            @Query("size") int size
    );

    @PUT("api/v1/menu-contributions/{contributionId}/review")
    Single<ApiResponse<Map<String, Object>>> reviewMenuContribution(
            @Path("contributionId") String contributionId,
            @Body Map<String, Object> request
    );
}
