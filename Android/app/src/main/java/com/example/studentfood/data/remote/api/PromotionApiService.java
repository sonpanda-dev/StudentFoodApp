package com.example.studentfood.data.remote.api;

import com.example.studentfood.data.dto.ApiResponse;

import java.util.List;
import java.util.Map;

import io.reactivex.rxjava3.core.Single;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface PromotionApiService {

    @GET("api/v1/restaurants/{placeId}/promotions")
    Single<ApiResponse<List<Map<String, Object>>>> getRestaurantPromotions(
            @Path("placeId") String placeId,
            @Query("activeOnly") boolean activeOnly
    );

    @GET("api/v1/promotions/active")
    Single<ApiResponse<List<Map<String, Object>>>> getActivePromotions(
            @Query("universityId") String universityId,
            @Query("limit") int limit
    );

    @POST("api/v1/restaurants/{placeId}/promotions")
    Single<ApiResponse<Map<String, Object>>> createPromotion(
            @Path("placeId") String placeId,
            @Body Map<String, Object> request
    );

    @PATCH("api/v1/promotions/{promoId}/status")
    Single<ApiResponse<Map<String, Object>>> updatePromotionStatus(
            @Path("promoId") String promoId,
            @Body Map<String, Object> request
    );

    @DELETE("api/v1/promotions/{promoId}")
    Single<ApiResponse<Map<String, String>>> deletePromotion(
            @Path("promoId") String promoId
    );

    @POST("api/v1/promotions/{promoId}/save")
    Single<ApiResponse<Map<String, Object>>> toggleSavePromotion(
            @Path("promoId") String promoId
    );

    @POST("api/v1/promotions/{promoId}/vote")
    Single<ApiResponse<Map<String, Object>>> votePromotion(
            @Path("promoId") String promoId,
            @Body Map<String, String> request
    );

    @GET("api/v1/promotions/my")
    Single<ApiResponse<List<Map<String, Object>>>> getMySavedPromotions();

    @GET("api/v1/promotions/check-code")
    Single<ApiResponse<Map<String, Object>>> checkPromoCode(
            @Query("placeId") String placeId,
            @Query("promoCode") String promoCode
    );
}
