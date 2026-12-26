package com.example.studentfood.data.remote.api;


import com.example.studentfood.data.dto.ApiResponse;

import java.util.List;
import java.util.Map;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface AiBackendApiService {

    @POST("api/v1/ai/chat")
    Single<ApiResponse<Map<String, Object>>> askStudentAi(
            @Body Map<String, Object> request
    );

    @GET("api/v1/ai/chat/history")
    Single<ApiResponse<List<Map<String, Object>>>> getChatHistory(
            @Query("sessionId") String sessionId
    );

    @GET("api/v1/ai/prompts")
    Single<ApiResponse<List<String>>> getQuickPrompts();

    @GET("api/v1/ai/recommendations/top")
    Single<ApiResponse<List<Map<String, Object>>>> getTopRecommendations();

    @DELETE("api/v1/ai/chat/history")
    Completable clearChatHistory();
}
