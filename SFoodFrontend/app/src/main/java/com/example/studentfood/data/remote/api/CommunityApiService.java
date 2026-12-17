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

public interface CommunityApiService {

    @GET("api/v1/community/posts")
    Single<ApiResponse<PageResponse<Map<String, Object>>>> getPosts(
            @Query("page") int page,
            @Query("size") int size,
            @Query("universityId") String universityId,
            @Query("placeId") String placeId,
            @Query("sortBy") String sortBy
    );

    @GET("api/v1/community/posts/{postId}")
    Single<ApiResponse<Map<String, Object>>> getPostDetail(
            @Path("postId") String postId
    );

    @POST("api/v1/community/posts")
    Single<ApiResponse<Map<String, Object>>> createPost(
            @Body Map<String, Object> request
    );

    @PUT("api/v1/community/posts/{postId}")
    Single<ApiResponse<Map<String, Object>>> updatePost(
            @Path("postId") String postId,
            @Body Map<String, Object> request
    );

    @DELETE("api/v1/community/posts/{postId}")
    Completable deletePost(
            @Path("postId") String postId
    );

    @GET("api/v1/community/videos")
    Single<ApiResponse<PageResponse<Map<String, Object>>>> getVideos(
            @Query("page") int page,
            @Query("size") int size
    );

    @POST("api/v1/community/videos")
    Single<ApiResponse<Map<String, Object>>> createVideo(
            @Body Map<String, Object> request
    );

    @POST("api/v1/community/posts/{postId}/like")
    Single<ApiResponse<Map<String, Object>>> likePost(
            @Path("postId") String postId
    );

    @POST("api/v1/community/posts/{postId}/save")
    Single<ApiResponse<Map<String, Object>>> savePost(
            @Path("postId") String postId
    );

    @POST("api/v1/community/posts/{postId}/share")
    Single<ApiResponse<Map<String, Object>>> sharePost(
            @Path("postId") String postId
    );

    @GET("api/v1/community/posts/{postId}/comments")
    Single<ApiResponse<List<Map<String, Object>>>> getComments(
            @Path("postId") String postId
    );

    @POST("api/v1/community/posts/{postId}/comments")
    Single<ApiResponse<Map<String, Object>>> createComment(
            @Path("postId") String postId,
            @Body Map<String, Object> request
    );

    @GET("api/v1/community/users/{userId}/posts")
    Single<ApiResponse<PageResponse<Map<String, Object>>>> getUserPosts(
            @Path("userId") String userId,
            @Query("page") int page,
            @Query("size") int size
    );

    @GET("api/v1/community/posts/saved")
    Single<ApiResponse<PageResponse<Map<String, Object>>>> getSavedPosts(
            @Query("page") int page,
            @Query("size") int size
    );
}
