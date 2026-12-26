package com.example.studentfood.data.remote.api;


import com.example.studentfood.data.dto.ApiResponse;
import com.example.studentfood.data.dto.PageResponse;

import java.util.Map;

import io.reactivex.rxjava3.core.Single;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface PlaceEditSuggestionApiService {

    @POST("api/v1/places/{placeId}/edit-suggestions")
    Single<ApiResponse<Map<String, Object>>> createEditSuggestion(
            @Path("placeId") String placeId,
            @Body Map<String, Object> request
    );

    @GET("api/v1/places/edit-suggestions/my")
    Single<ApiResponse<PageResponse<Map<String, Object>>>> getMyEditSuggestions(
            @Query("page") int page,
            @Query("size") int size
    );

    @GET("api/v1/admin/edit-suggestions")
    Single<ApiResponse<PageResponse<Map<String, Object>>>> getAdminEditSuggestions(
            @Query("status") String status,
            @Query("page") int page,
            @Query("size") int size
    );

    @PATCH("api/v1/admin/edit-suggestions/{editSuggestionId}/review")
    Single<ApiResponse<Map<String, Object>>> reviewEditSuggestion(
            @Path("editSuggestionId") long editSuggestionId,
            @Body Map<String, String> body
    );
}
