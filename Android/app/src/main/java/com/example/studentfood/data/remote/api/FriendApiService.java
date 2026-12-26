package com.example.studentfood.data.remote.api;


import com.example.studentfood.data.dto.ApiResponse;

import java.util.List;
import java.util.Map;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface FriendApiService {

    @GET("api/v1/friends")
    Single<ApiResponse<List<Map<String, Object>>>> getFriends();

    @GET("api/v1/friends/requests")
    Single<ApiResponse<List<Map<String, Object>>>> getPendingRequests();

    @GET("api/v1/friends/status/{otherUserId}")
    Single<ApiResponse<Map<String, Object>>> getStatus(@Path("otherUserId") String otherUserId);

    @POST("api/v1/friends/request/{targetUserId}")
    Single<ApiResponse<Map<String, Object>>> sendRequest(@Path("targetUserId") String targetUserId);

    @POST("api/v1/friends/accept/{requesterId}")
    Single<ApiResponse<Map<String, Object>>> acceptRequest(@Path("requesterId") String requesterId);

    @DELETE("api/v1/friends/{otherUserId}")
    Completable removeRelation(@Path("otherUserId") String otherUserId);
}
