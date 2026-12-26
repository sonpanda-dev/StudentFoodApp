package com.example.studentfood.data.remote.api;


import com.example.studentfood.data.dto.ApiResponse;
import com.example.studentfood.data.dto.PageResponse;

import java.util.Map;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface NotificationApiService {

    @GET("api/v1/notifications")
    Single<ApiResponse<PageResponse<Map<String, Object>>>> getMyNotifications(
            @Query("page") int page,
            @Query("size") int size
    );

    @GET("api/v1/notifications/unread-count")
    Single<ApiResponse<Map<String, Long>>> getUnreadCount();

    @PATCH("api/v1/notifications/{id}/read")
    Completable markAsRead(
            @Path("id") String notificationId
    );

    @PATCH("api/v1/notifications/read-all")
    Completable markAllAsRead();

    @DELETE("api/v1/notifications/{id}")
    Completable deleteNotification(
            @Path("id") String notificationId
    );

    @POST("api/v1/notifications")
    Single<ApiResponse<Map<String, Object>>> createNotification(
            @Body Map<String, Object> notification
    );

    @POST("api/v1/notifications/devices")
    Single<ApiResponse<Map<String, Object>>> registerDevice(
            @Body Map<String, String> body
    );

    @DELETE("api/v1/notifications/devices")
    Completable deactivateDevice(
            @Query("fcmToken") String fcmToken
    );
}
