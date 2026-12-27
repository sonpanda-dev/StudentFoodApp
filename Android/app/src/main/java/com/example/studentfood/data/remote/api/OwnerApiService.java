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
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface OwnerApiService {

    @GET("api/v1/owner/profile")
    Single<ApiResponse<Map<String, Object>>> getOwnerProfile();

    @PUT("api/v1/owner/profile")
    Single<ApiResponse<Map<String, Object>>> updateOwnerProfile(
            @Body Map<String, Object> request
    );

    @GET("api/v1/owner/place")
    Single<ApiResponse<Map<String, Object>>> getOwnerPlace();

    @PUT("api/v1/owner/place")
    Single<ApiResponse<Map<String, Object>>> updateOwnerPlace(
            @Body Map<String, Object> request
    );

    @GET("api/v1/owner/menu")
    Single<ApiResponse<Map<String, Object>>> getOwnerMenu();

    @GET("api/v1/owner/promotions")
    Single<ApiResponse<List<Map<String, Object>>>> getOwnerPromotions();

    @GET("api/v1/owner/stats")
    Single<ApiResponse<Map<String, Object>>> getOwnerStats();

    // ================== CLAIMS ==================

    @POST("api/v1/owner/claims")
    Single<ApiResponse<Map<String, Object>>> submitPlaceClaim(
            @Body Map<String, Object> request
    );

    @GET("api/v1/owner/claims/my-claim")
    Single<ApiResponse<Map<String, Object>>> getMyLatestClaim();

    @GET("api/v1/owner/claims")
    Single<ApiResponse<List<Map<String, Object>>>> getOwnerClaims();

    @DELETE("api/v1/owner/claims/{claimId}")
    Single<ApiResponse<Void>> cancelClaim(
            @Path("claimId") int claimId
    );

    // ================== PLACE DELETE REQUEST ==================

    @POST("api/v1/owner/place/request-delete")
    Single<ApiResponse<Void>> requestDeletePlace(
            @Body Map<String, Object> request
    );

    @DELETE("api/v1/owner/place/request-delete")
    Single<ApiResponse<Void>> cancelDeletePlaceRequest();

    // ================== LOCATION CHANGE REQUEST ==================

    @GET("api/v1/owner/place/location-change-request")
    Single<ApiResponse<Map<String, Object>>> getLatestLocationChangeRequest();

    @POST("api/v1/owner/place/location-change-request")
    Single<ApiResponse<Map<String, Object>>> submitLocationChangeRequest(
            @Body Map<String, Object> request
    );

    @DELETE("api/v1/owner/place/location-change-request")
    Single<ApiResponse<Void>> cancelLocationChangeRequest();

    // ================== DASHBOARD & REVIEWS ==================

    @GET("api/v1/owner/dashboard/overview")
    Single<ApiResponse<Map<String, Object>>> getDashboardOverview();

    @GET("api/v1/owner/dashboard/reviews")
    Single<ApiResponse<PageResponse<Map<String, Object>>>> getOwnerReviews(
            @Query("replied") Boolean replied,
            @Query("page") int page,
            @Query("size") int size
    );

    @POST("api/v1/owner/dashboard/reviews/{reviewId}/reply")
    Single<ApiResponse<Map<String, Object>>> replyReview(
            @Path("reviewId") String reviewId,
            @Body Map<String, Object> request
    );
}
