package com.example.studentfood.data.remote.api;


import com.example.studentfood.data.dto.ApiResponse;
import com.example.studentfood.data.dto.PageResponse;

import java.util.List;
import java.util.Map;

import io.reactivex.rxjava3.core.Single;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface PlaceContributionApiService {

    @GET("api/v1/restaurants/{placeId}/contributions")
    Single<ApiResponse<List<Map<String, Object>>>> getApprovedContributions(
            @Path("placeId") String placeId
    );

    @POST("api/v1/restaurants/{placeId}/contributions")
    Single<ApiResponse<Map<String, Object>>> createContribution(
            @Path("placeId") String placeId,
            @Body Map<String, Object> request
    );

    @GET("api/v1/admin/contributions/pending")
    Single<ApiResponse<PageResponse<Map<String, Object>>>> getPendingContributions(
            @Query("page") int page,
            @Query("size") int size
    );

    @PATCH("api/v1/admin/contributions/{contributionId}/status")
    Single<ApiResponse<Map<String, Object>>> updateContributionStatus(
            @Path("contributionId") String contributionId,
            @Body Map<String, Object> request
    );
}
