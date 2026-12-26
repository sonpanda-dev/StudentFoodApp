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
import retrofit2.http.Query;

public interface FollowApiService {

    @POST("api/v1/users/{userId}/follow")
    Single<ApiResponse<Map<String, Object>>> followUser(
            @Path("userId") String userId
    );

    @DELETE("api/v1/users/{userId}/follow")
    Completable unfollowUser(
            @Path("userId") String userId
    );

    @GET("api/v1/users/{userId}/is-following")
    Single<ApiResponse<Boolean>> isFollowing(
            @Path("userId") String userId,
            @Query("followerId") String followerId
    );

    @GET("api/v1/users/{userId}/following")
    Single<ApiResponse<List<Map<String, Object>>>> getFollowing(
            @Path("userId") String userId
    );

    @GET("api/v1/users/{userId}/followers")
    Single<ApiResponse<List<Map<String, Object>>>> getFollowers(
            @Path("userId") String userId
    );

    @GET("api/v1/users/{userId}/follow-counts")
    Single<ApiResponse<Map<String, Object>>> getFollowCounts(
            @Path("userId") String userId
    );
}
