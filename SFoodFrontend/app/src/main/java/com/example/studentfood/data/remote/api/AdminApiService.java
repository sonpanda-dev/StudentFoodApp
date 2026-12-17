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
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface AdminApiService {

    @GET("api/v1/admin/dashboard/overview")
    Single<ApiResponse<Map<String, Object>>> getDashboardOverview();

    @GET("api/v1/admin/dashboard/content-stats")
    Single<ApiResponse<Map<String, Object>>> getContentStats();

    @GET("api/v1/admin/dashboard/recent-activities")
    Single<ApiResponse<List<Map<String, Object>>>> getRecentActivities(
            @Query("limit") int limit
    );

    @GET("api/v1/admin/dashboard/chart-data")
    Single<ApiResponse<List<Float>>> getChartData(
            @Query("days") int days
    );

    @GET("api/v1/admin/claims")
    Single<ApiResponse<PageResponse<Map<String, Object>>>> getClaims(
            @Query("status") String status,
            @Query("page") int page,
            @Query("size") int size
    );

    @GET("api/v1/admin/claims/{claimId}")
    Single<ApiResponse<Map<String, Object>>> getClaimDetail(
            @Path("claimId") String claimId
    );

    @PUT("api/v1/admin/claims/{claimId}/approve")
    Completable approveClaim(
            @Path("claimId") String claimId
    );

    @PUT("api/v1/admin/claims/{claimId}/reject")
    Completable rejectClaim(
            @Path("claimId") String claimId,
            @Body Map<String, Object> request
    );

    @GET("api/v1/admin/reports")
    Single<ApiResponse<PageResponse<Map<String, Object>>>> getReports(
            @Query("status") String status,
            @Query("targetType") String targetType,
            @Query("page") int page,
            @Query("size") int size
    );

    @GET("api/v1/admin/reports/{reportId}")
    Single<ApiResponse<Map<String, Object>>> getReportDetail(
            @Path("reportId") String reportId
    );

    @PUT("api/v1/admin/reports/{reportId}/resolve")
    Completable resolveReport(
            @Path("reportId") String reportId,
            @Body Map<String, Object> request
    );

    @GET("api/v1/admin/users")
    Single<ApiResponse<PageResponse<Map<String, Object>>>> getUsers(
            @Query("search") String search,
            @Query("role") String role,
            @Query("status") String status,
            @Query("page") int page,
            @Query("size") int size
    );

    @PUT("api/v1/admin/users/{userId}/status")
    Completable updateUserStatus(
            @Path("userId") String userId,
            @Body Map<String, Object> request
    );

    @GET("api/v1/admin/profiles/{userId}")
    Single<ApiResponse<Map<String, Object>>> getAdminProfile(
            @Path("userId") String userId
    );

    @PUT("api/v1/admin/profiles/{userId}")
    Single<ApiResponse<Map<String, Object>>> updateAdminProfile(
            @Path("userId") String userId,
            @Body Map<String, Object> request
    );

    // =========================================================================
    // ADMIN COMMUNITY MANAGEMENT
    // =========================================================================

    @GET("api/v1/admin/community/overview")
    Single<ApiResponse<Map<String, Object>>> getCommunityOverview();

    @GET("api/v1/admin/community/posts")
    Single<ApiResponse<PageResponse<Map<String, Object>>>> getCommunityPosts(
            @Query("search") String search,
            @Query("status") String status,
            @Query("mediaType") String mediaType,
            @Query("page") int page,
            @Query("size") int size
    );

    @PUT("api/v1/admin/community/posts/{postId}/status")
    Single<ApiResponse<Map<String, Object>>> updateCommunityPostStatus(
            @Path("postId") String postId,
            @Body Map<String, Object> request
    );

    @DELETE("api/v1/admin/community/posts/{postId}")
    Completable deleteCommunityPost(
            @Path("postId") String postId
    );

    @GET("api/v1/admin/community/comments")
    Single<ApiResponse<PageResponse<Map<String, Object>>>> getCommunityComments(
            @Query("search") String search,
            @Query("status") String status,
            @Query("targetType") String targetType,
            @Query("page") int page,
            @Query("size") int size
    );

    @PUT("api/v1/admin/community/comments/{commentId}/status")
    Single<ApiResponse<Map<String, Object>>> updateCommunityCommentStatus(
            @Path("commentId") String commentId,
            @Body Map<String, Object> request
    );

    @GET("api/v1/admin/community/squads")
    Single<ApiResponse<PageResponse<Map<String, Object>>>> getCommunitySquads(
            @Query("search") String search,
            @Query("status") String status,
            @Query("page") int page,
            @Query("size") int size
    );

    @PUT("api/v1/admin/community/squads/{squadId}/status")
    Single<ApiResponse<Map<String, Object>>> updateCommunitySquadStatus(
            @Path("squadId") String squadId,
            @Body Map<String, Object> request
    );

    @GET("api/v1/admin/community/food-buddies")
    Single<ApiResponse<PageResponse<Map<String, Object>>>> getCommunityFoodBuddies(
            @Query("search") String search,
            @Query("status") String status,
            @Query("page") int page,
            @Query("size") int size
    );

    @PUT("api/v1/admin/community/food-buddies/{requestId}/status")
    Single<ApiResponse<Map<String, Object>>> updateCommunityFoodBuddyStatus(
            @Path("requestId") String requestId,
            @Body Map<String, Object> request
    );

    @DELETE("api/v1/admin/community/food-buddies/{requestId}")
    Completable deleteCommunityFoodBuddy(
            @Path("requestId") String requestId
    );

    @GET("api/v1/admin/community/reports")
    Single<ApiResponse<PageResponse<Map<String, Object>>>> getCommunityReports(
            @Query("status") String status,
            @Query("targetType") String targetType,
            @Query("page") int page,
            @Query("size") int size
    );

    // =========================================================================
    // LAYER 1: PROMOTION APPROVAL (NO CREATE), MENU CONTRIBUTIONS, CATALOG,
    // PLACES/MENU, REVIEWS, SYSTEM HUB
    // =========================================================================

    @GET("api/v1/admin/promotions")
    Single<ApiResponse<PageResponse<Map<String, Object>>>> getAdminPromotions(
            @Query("status") String status,
            @Query("search") String search,
            @Query("page") int page,
            @Query("size") int size
    );

    @PUT("api/v1/admin/promotions/{promoId}/approve")
    Single<ApiResponse<Map<String, Object>>> approvePromotion(@Path("promoId") String promoId);

    @PUT("api/v1/admin/promotions/{promoId}/reject")
    Single<ApiResponse<Map<String, Object>>> rejectPromotion(
            @Path("promoId") String promoId,
            @Body Map<String, Object> body
    );

    @PUT("api/v1/admin/promotions/{promoId}/status")
    Single<ApiResponse<Map<String, Object>>> updatePromotionActive(
            @Path("promoId") String promoId,
            @Body Map<String, Object> body
    );

    @DELETE("api/v1/admin/promotions/{promoId}")
    Completable deleteAdminPromotion(@Path("promoId") String promoId);

    @GET("api/v1/admin/menu-contributions")
    Single<ApiResponse<PageResponse<Map<String, Object>>>> getAdminMenuContributions(
            @Query("status") String status,
            @Query("page") int page,
            @Query("size") int size
    );

    @PUT("api/v1/admin/menu-contributions/{contributionId}/review")
    Single<ApiResponse<Map<String, Object>>> reviewAdminMenuContribution(
            @Path("contributionId") String contributionId,
            @Body Map<String, Object> body
    );

    @GET("api/v1/admin/universities")
    Single<ApiResponse<List<Map<String, Object>>>> getAdminUniversities(
            @Query("search") String search,
            @Query("status") String status
    );

    @POST("api/v1/admin/universities")
    Single<ApiResponse<Map<String, Object>>> createAdminUniversity(@Body Map<String, Object> body);

    @PUT("api/v1/admin/universities/{id}")
    Single<ApiResponse<Map<String, Object>>> updateAdminUniversity(
            @Path("id") String id,
            @Body Map<String, Object> body
    );

    @PATCH("api/v1/admin/universities/{id}/status")
    Single<ApiResponse<Map<String, Object>>> updateAdminUniversityStatus(
            @Path("id") String id,
            @Body Map<String, Object> body
    );

    @DELETE("api/v1/admin/universities/{id}")
    Completable deleteAdminUniversity(@Path("id") String id);

    @PUT("api/v1/admin/universities/reorder")
    Single<ApiResponse<List<Map<String, Object>>>> reorderAdminUniversities(@Body Map<String, List<String>> body);

    @GET("api/v1/admin/tags")
    Single<ApiResponse<List<Map<String, Object>>>> getAdminTags(
            @Query("search") String search,
            @Query("groupType") String groupType,
            @Query("status") String status
    );

    @POST("api/v1/admin/tags")
    Single<ApiResponse<Map<String, Object>>> createAdminTag(@Body Map<String, Object> body);

    @PUT("api/v1/admin/tags/{tagId}")
    Single<ApiResponse<Map<String, Object>>> updateAdminTag(
            @Path("tagId") String tagId,
            @Body Map<String, Object> body
    );

    @PATCH("api/v1/admin/tags/{tagId}/status")
    Single<ApiResponse<Map<String, Object>>> updateAdminTagStatus(
            @Path("tagId") String tagId,
            @Body Map<String, Object> body
    );

    @DELETE("api/v1/admin/tags/{tagId}")
    Completable deleteAdminTag(@Path("tagId") String tagId);

    @PUT("api/v1/admin/tags/reorder")
    Single<ApiResponse<List<Map<String, Object>>>> reorderAdminTags(@Body Map<String, List<String>> body);

    @GET("api/v1/admin/places")
    Single<ApiResponse<PageResponse<Map<String, Object>>>> getAdminPlaces(
            @Query("search") String search,
            @Query("status") String status,
            @Query("page") int page,
            @Query("size") int size
    );

    @PUT("api/v1/admin/places/{placeId}")
    Single<ApiResponse<Map<String, Object>>> updateAdminPlace(
            @Path("placeId") String placeId,
            @Body Map<String, Object> body
    );

    @PATCH("api/v1/admin/places/{placeId}/status")
    Single<ApiResponse<Map<String, Object>>> updateAdminPlaceStatus(
            @Path("placeId") String placeId,
            @Body Map<String, Object> body
    );

    @GET("api/v1/admin/places/{placeId}/menu-highlights")
    Single<ApiResponse<Map<String, Object>>> getAdminPlaceMenuHighlights(@Path("placeId") String placeId);

    @PATCH("api/v1/admin/menu-items/{itemId}/availability")
    Single<ApiResponse<Map<String, Object>>> toggleAdminMenuItem(
            @Path("itemId") String itemId,
            @Body Map<String, Object> body
    );

    @DELETE("api/v1/admin/menu-items/{itemId}")
    Completable deleteAdminMenuItem(@Path("itemId") String itemId);

    @DELETE("api/v1/admin/highlights/{highlightId}")
    Completable deleteAdminHighlight(@Path("highlightId") String highlightId);

    @GET("api/v1/admin/reviews")
    Single<ApiResponse<PageResponse<Map<String, Object>>>> getAdminReviews(
            @Query("search") String search,
            @Query("status") String status,
            @Query("rating") int rating,
            @Query("page") int page,
            @Query("size") int size
    );

    @PUT("api/v1/admin/reviews/{reviewId}/status")
    Single<ApiResponse<Map<String, Object>>> updateAdminReviewStatus(
            @Path("reviewId") String reviewId,
            @Body Map<String, Object> body
    );

    @DELETE("api/v1/admin/reviews/{reviewId}")
    Completable deleteAdminReview(@Path("reviewId") String reviewId);

    @GET("api/v1/admin/notifications")
    Single<ApiResponse<PageResponse<Map<String, Object>>>> getAdminNotifications(
            @Query("page") int page,
            @Query("size") int size
    );

    @POST("api/v1/admin/notifications/broadcast")
    Single<ApiResponse<Map<String, Object>>> broadcastNotification(@Body Map<String, Object> body);

    @DELETE("api/v1/admin/notifications/{notificationId}")
    Completable deleteAdminNotification(@Path("notificationId") String notificationId);

    @GET("api/v1/admin/profiles")
    Single<ApiResponse<PageResponse<Map<String, Object>>>> getAdminProfiles(
            @Query("role") String role,
            @Query("search") String search,
            @Query("page") int page,
            @Query("size") int size
    );

    @PUT("api/v1/admin/owners/{userId}/verify")
    Single<ApiResponse<Map<String, Object>>> verifyOwner(
            @Path("userId") String userId,
            @Body Map<String, Object> body
    );

    @POST("api/v1/admin/students/{userId}/points")
    Single<ApiResponse<Map<String, Object>>> adjustStudentPoints(
            @Path("userId") String userId,
            @Body Map<String, Object> body
    );

    @GET("api/v1/admin/point-transactions")
    Single<ApiResponse<PageResponse<Map<String, Object>>>> getAdminPointTransactions(
            @Query("search") String search,
            @Query("page") int page,
            @Query("size") int size
    );

    @GET("api/v1/admin/leaderboards")
    Single<ApiResponse<List<Map<String, Object>>>> getAdminLeaderboards(@Query("boardType") String boardType);

    @POST("api/v1/admin/leaderboards/snapshot")
    Single<ApiResponse<Map<String, Object>>> refreshAdminLeaderboardSnapshot();

    @GET("api/v1/admin/sessions")
    Single<ApiResponse<PageResponse<Map<String, Object>>>> getAdminSessions(
            @Query("activeOnly") boolean activeOnly,
            @Query("search") String search,
            @Query("page") int page,
            @Query("size") int size
    );

    @PUT("api/v1/admin/sessions/{tokenId}/revoke")
    Completable revokeAdminSession(@Path("tokenId") String tokenId);

    @PUT("api/v1/admin/users/{userId}/revoke-sessions")
    Single<ApiResponse<Map<String, Object>>> revokeAllUserSessions(@Path("userId") String userId);

    @GET("api/v1/admin/devices")
    Single<ApiResponse<PageResponse<Map<String, Object>>>> getAdminDevices(
            @Query("activeOnly") boolean activeOnly,
            @Query("page") int page,
            @Query("size") int size
    );

    @PUT("api/v1/admin/devices/{deviceId}/status")
    Single<ApiResponse<Map<String, Object>>> updateAdminDeviceStatus(
            @Path("deviceId") String deviceId,
            @Body Map<String, Object> body
    );
}
