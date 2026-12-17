package com.example.studentfood.data.remote.api;


import com.example.studentfood.data.dto.ApiResponse;
import com.example.studentfood.data.dto.PageResponse;

import java.util.List;
import java.util.Map;

import io.reactivex.rxjava3.core.Single;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface RestaurantApiService {

    @GET("api/v1/restaurants/osm/nearby")
    Single<ApiResponse<List<Map<String, Object>>>> getOsmNearby(
            @Query("latitude") double latitude,
            @Query("longitude") double longitude,
            @Query("radius") Double radius
    );

    @GET("api/v1/restaurants/nearby")
    Single<ApiResponse<PageResponse<Map<String, Object>>>> getNearby(
            @Query("latitude") double latitude,
            @Query("longitude") double longitude,
            @Query("radius") Double radius,
            @Query("type") String type,
            @Query("sortBy") String sortBy,
            @Query("page") int page,
            @Query("size") int size
    );

    @GET("api/v1/restaurants/search")
    Single<ApiResponse<PageResponse<Map<String, Object>>>> search(
            @Query("q") String keyword,
            @Query("type") String type,
            @Query("minPrice") Float minPrice,
            @Query("maxPrice") Float maxPrice,
            @Query("minRating") Float minRating,
            @Query("sortBy") String sortBy,
            @Query("page") int page,
            @Query("size") int size
    );

    @GET("api/v1/restaurants/trending")
    Single<ApiResponse<List<Map<String, Object>>>> getTrending(
            @Query("limit") int limit
    );

    @GET("api/v1/restaurants/{id}")
    Single<ApiResponse<Map<String, Object>>> getDetail(
            @Path("id") String id
    );

    @GET("api/v1/restaurants/categories")
    Single<ApiResponse<List<Map<String, Object>>>> getCategories();

    @GET("api/v1/restaurants/favorites")
    Single<ApiResponse<PageResponse<Map<String, Object>>>> getFavorites(
            @Query("page") int page,
            @Query("size") int size
    );

    @POST("api/v1/restaurants/{id}/favorite")
    Single<ApiResponse<Map<String, Object>>> addFavorite(
            @Path("id") String placeId
    );

    @DELETE("api/v1/restaurants/{id}/favorite")
    Single<ApiResponse<Map<String, Object>>> removeFavorite(
            @Path("id") String placeId
    );

    @POST("api/v1/restaurants/suggest")
    Single<ApiResponse<Map<String, Object>>> suggestRestaurant(
            @Body Map<String, Object> request
    );

    @POST("api/v1/restaurants/{id}/report")
    Single<ApiResponse<Map<String, Object>>> reportRestaurant(
            @Path("id") String placeId,
            @Body Map<String, Object> body
    );

    @GET("api/v1/restaurants/{id}/stats")
    Single<ApiResponse<Map<String, Object>>> getRestaurantStats(
            @Path("id") String id
    );

    @POST("api/v1/restaurants/street-food")
    Single<ApiResponse<Map<String, Object>>> pinStreetFoodSpot(
            @Body Map<String, Object> body
    );

    @POST("api/v1/restaurants/{id}/live-status")
    Single<ApiResponse<Map<String, Object>>> reportLiveStatus(
            @Path("id") String placeId,
            @Body Map<String, String> body
    );
}
