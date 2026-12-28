package com.example.studentfood.data.remote.api;


import com.example.studentfood.data.dto.ApiResponse;
import com.example.studentfood.data.dto.PageResponse;

import java.util.List;
import java.util.Map;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ReviewApiService {

    @GET("api/v1/reviews/recent")
    Single<ApiResponse<List<Map<String, Object>>>> getRecentReviews(
            @Query("limit") int limit
    );

    @GET("api/v1/restaurants/{placeId}/reviews")
    Single<ApiResponse<PageResponse<Map<String, Object>>>> getPlaceReviews(
            @Path("placeId") String placeId,
            @Query("rating") Float rating,
            @Query("sortBy") String sortBy,
            @Query("page") int page,
            @Query("size") int size
    );

    @GET("api/v1/reviews/{reviewId}")
    Single<ApiResponse<Map<String, Object>>> getReviewDetail(
            @Path("reviewId") String reviewId
    );

    @POST("api/v1/restaurants/{placeId}/reviews")
    Single<ApiResponse<Map<String, Object>>> createReview(
            @Path("placeId") String placeId,
            @Body Map<String, Object> request
    );

    @PUT("api/v1/reviews/{reviewId}")
    Single<ApiResponse<Map<String, Object>>> updateReview(
            @Path("reviewId") String reviewId,
            @Body Map<String, Object> request
    );

    @DELETE("api/v1/reviews/{reviewId}")
    Completable deleteReview(
            @Path("reviewId") String reviewId
    );

    @POST("api/v1/reviews/{reviewId}/like")
    Single<ApiResponse<Map<String, Object>>> toggleLike(
            @Path("reviewId") String reviewId
    );

    @POST("api/v1/reviews/{reviewId}/helpful")
    Single<ApiResponse<Map<String, Object>>> toggleHelpful(
            @Path("reviewId") String reviewId
    );

    @POST("api/v1/reviews/{reviewId}/save")
    Single<ApiResponse<Map<String, Object>>> toggleSave(
            @Path("reviewId") String reviewId
    );

    @POST("api/v1/reviews/{reviewId}/share")
    Single<ApiResponse<Map<String, Object>>> shareReview(
            @Path("reviewId") String reviewId
    );

    @POST("api/v1/reviews/{reviewId}/reply")
    Single<ApiResponse<Map<String, Object>>> replyReview(
            @Path("reviewId") String reviewId,
            @Body Map<String, String> request
    );

    @GET("api/v1/reviews/{reviewId}/comments")
    Single<ApiResponse<java.util.List<Map<String, Object>>>> getReviewComments(
            @Path("reviewId") String reviewId
    );

    @POST("api/v1/reviews/{reviewId}/comments")
    Single<ApiResponse<Map<String, Object>>> createReviewComment(
            @Path("reviewId") String reviewId,
            @Body Map<String, Object> request
    );

    @DELETE("api/v1/comments/{commentId}")
    Completable deleteReviewComment(
            @Path("commentId") String commentId
    );
}
