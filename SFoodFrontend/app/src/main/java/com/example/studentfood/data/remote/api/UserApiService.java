package com.example.studentfood.data.remote.api;


import com.example.studentfood.data.dto.ApiResponse;

import java.util.Map;

import io.reactivex.rxjava3.core.Single;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface UserApiService {

    @GET("api/v1/users/{id}")
    Single<ApiResponse<Map<String, Object>>> getUserById(
            @Path("id") String userId
    );

    @PUT("api/v1/users/{id}")
    Single<ApiResponse<Map<String, Object>>> updateUser(
            @Path("id") String userId,
            @Body Map<String, Object> request
    );

    @POST("api/v1/users/{id}/fcm-token")
    Single<ApiResponse<Map<String, Object>>> saveFcmToken(
            @Path("id") String userId,
            @Body Map<String, String> body
    );
}
