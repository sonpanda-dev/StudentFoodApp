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
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface PlaceHighlightApiService {

    @GET("api/v1/restaurants/{placeId}/highlights")
    Single<ApiResponse<List<Map<String, Object>>>> getHighlights(
            @Path("placeId") String placeId
    );

    @POST("api/v1/restaurants/{placeId}/highlights")
    Single<ApiResponse<Map<String, Object>>> createHighlight(
            @Path("placeId") String placeId,
            @Body Map<String, Object> request
    );

    @PUT("api/v1/highlights/{id}")
    Single<ApiResponse<Map<String, Object>>> updateHighlight(
            @Path("id") String id,
            @Body Map<String, Object> request
    );

    @DELETE("api/v1/highlights/{id}")
    Completable deleteHighlight(
            @Path("id") String id
    );
}
