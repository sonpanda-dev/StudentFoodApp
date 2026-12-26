package com.example.studentfood.data.remote.api;


import com.example.studentfood.data.dto.ApiResponse;

import java.util.Map;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface AuthApiService {

    @POST("api/v1/auth/login")
    Single<ApiResponse<Map<String, Object>>> login(@Body Map<String, Object> request);

    @POST("api/v1/auth/register")
    Single<ApiResponse<Map<String, Object>>> register(@Body Map<String, Object> request);

    @POST("api/v1/auth/google")
    Single<ApiResponse<Map<String, Object>>> loginGoogle(@Body Map<String, Object> request);

    @POST("api/v1/auth/register/send-otp")
    Single<ApiResponse<Map<String, Object>>> sendRegisterOtp(@Body Map<String, Object> request);

    @POST("api/v1/auth/verify-otp")
    Single<ApiResponse<Map<String, Object>>> verifyOtp(@Body Map<String, Object> request);

    @POST("api/v1/auth/forgot-password")
    Single<ApiResponse<Map<String, Object>>> forgotPassword(@Body Map<String, Object> request);

    @POST("api/v1/auth/refresh-token")
    Single<ApiResponse<Map<String, Object>>> refreshToken(@Body Map<String, Object> request);

    @GET("api/v1/auth/me")
    Single<ApiResponse<Map<String, Object>>> getCurrentUser();

    @POST("api/v1/auth/logout")
    Completable logout(@Body Map<String, String> body);
}
