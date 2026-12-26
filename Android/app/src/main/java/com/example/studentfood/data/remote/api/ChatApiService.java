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

public interface ChatApiService {

    @GET("api/v1/chat/conversations")
    Single<ApiResponse<List<Map<String, Object>>>> getConversations();

    @POST("api/v1/chat/conversations")
    Single<ApiResponse<Map<String, Object>>> createOrGetConversation(
            @Body Map<String, Object> request
    );

    @GET("api/v1/chat/conversations/{conversationId}")
    Single<ApiResponse<Map<String, Object>>> getConversationDetail(
            @Path("conversationId") String conversationId
    );

    @GET("api/v1/chat/conversations/{conversationId}/messages")
    Single<ApiResponse<PageResponse<Map<String, Object>>>> getMessages(
            @Path("conversationId") String conversationId,
            @Query("page") int page,
            @Query("size") int size
    );

    @POST("api/v1/chat/conversations/{conversationId}/messages")
    Single<ApiResponse<Map<String, Object>>> sendMessage(
            @Path("conversationId") String conversationId,
            @Body Map<String, Object> request
    );

    @PUT("api/v1/chat/conversations/{conversationId}/read")
    Completable markAsRead(
            @Path("conversationId") String conversationId
    );

    @DELETE("api/v1/chat/conversations/{conversationId}")
    Completable deleteConversation(
            @Path("conversationId") String conversationId
    );

    @GET("api/v1/chat/squads/{squadId}/messages")
    Single<ApiResponse<PageResponse<Map<String, Object>>>> getSquadMessages(
            @Path("squadId") String squadId,
            @Query("page") int page,
            @Query("size") int size
    );

    @POST("api/v1/chat/squads/{squadId}/messages")
    Single<ApiResponse<Map<String, Object>>> sendSquadMessage(
            @Path("squadId") String squadId,
            @Body Map<String, Object> request
    );

    @GET("api/v1/chat/conversations/{conversationId}/members")
    Single<ApiResponse<List<Map<String, Object>>>> getConversationMembers(
            @Path("conversationId") String conversationId
    );

    @POST("api/v1/chat/conversations/{conversationId}/members")
    Single<ApiResponse<Map<String, Object>>> addConversationMember(
            @Path("conversationId") String conversationId,
            @Body Map<String, String> body
    );
}
