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

public interface FoodBuddyApiService {

    @GET("api/v1/social/food-buddy")
    Single<ApiResponse<PageResponse<Map<String, Object>>>> getFoodBuddyRequests(
            @Query("page") int page,
            @Query("size") int size,
            @Query("universityId") String universityId,
            @Query("mealType") String mealType
    );

    @GET("api/v1/social/food-buddy/{requestId}")
    Single<ApiResponse<Map<String, Object>>> getFoodBuddyDetail(
            @Path("requestId") String requestId
    );

    @POST("api/v1/social/food-buddy")
    Single<ApiResponse<Map<String, Object>>> createFoodBuddyRequest(
            @Body Map<String, Object> request
    );

    @POST("api/v1/social/food-buddy/{requestId}/interest")
    Single<ApiResponse<Map<String, Object>>> expressInterest(
            @Path("requestId") String requestId,
            @Body Map<String, Object> request
    );

    @GET("api/v1/social/food-buddy/{requestId}/interests")
    Single<ApiResponse<List<Map<String, Object>>>> getInterests(
            @Path("requestId") String requestId
    );

    @PATCH("api/v1/social/food-buddy/{requestId}/interests/{userId}")
    Single<ApiResponse<Map<String, Object>>> respondToInterest(
            @Path("requestId") String requestId,
            @Path("userId") String userId,
            @Query("status") String status
    );

    @PUT("api/v1/social/food-buddy/{requestId}/status")
    Single<ApiResponse<Map<String, Object>>> updateFoodBuddyStatus(
            @Path("requestId") String requestId,
            @Body Map<String, String> body
    );

    @GET("api/v1/social/food-buddy/{requestId}/chat/info")
    Single<ApiResponse<Map<String, Object>>> getTempChatInfo(
            @Path("requestId") String requestId
    );

    @GET("api/v1/social/food-buddy/{requestId}/chat/messages")
    Single<ApiResponse<PageResponse<Map<String, Object>>>> getTempChatMessages(
            @Path("requestId") String requestId,
            @Query("page") int page,
            @Query("size") int size
    );

    @POST("api/v1/social/food-buddy/{requestId}/chat/messages")
    Single<ApiResponse<Map<String, Object>>> sendTempChatMessage(
            @Path("requestId") String requestId,
            @Body Map<String, Object> body
    );

    @DELETE("api/v1/social/food-buddy/{requestId}")
    Completable deleteFoodBuddyRequest(
            @Path("requestId") String requestId
    );

    @GET("api/v1/social/squads")
    Single<ApiResponse<PageResponse<Map<String, Object>>>> getSquads(
            @Query("page") int page,
            @Query("size") int size,
            @Query("universityId") String universityId,
            @Query("keyword") String keyword
    );

    @GET("api/v1/social/squads/{squadId}")
    Single<ApiResponse<Map<String, Object>>> getSquadDetail(
            @Path("squadId") String squadId
    );

    @POST("api/v1/social/squads")
    Single<ApiResponse<Map<String, Object>>> createSquad(
            @Body Map<String, Object> request
    );

    @POST("api/v1/social/squads/{squadId}/join")
    Single<ApiResponse<Map<String, Object>>> joinSquad(
            @Path("squadId") String squadId
    );

    @GET("api/v1/social/squads/{squadId}/members")
    Single<ApiResponse<List<Map<String, Object>>>> getSquadMembers(
            @Path("squadId") String squadId
    );

    @GET("api/v1/social/squads/{squadId}/meetups")
    Single<ApiResponse<List<Map<String, Object>>>> getSquadMeetups(
            @Path("squadId") String squadId
    );

    @POST("api/v1/social/squads/{squadId}/meetups")
    Single<ApiResponse<Map<String, Object>>> createSquadMeetup(
            @Path("squadId") String squadId,
            @Body Map<String, Object> request
    );

    @POST("api/v1/social/meetups/{meetupId}/join")
    Single<ApiResponse<Map<String, Object>>> joinMeetup(
            @Path("meetupId") String meetupId
    );
}
