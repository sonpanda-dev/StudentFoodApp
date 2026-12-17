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

public interface PlaceClaimApiService {

    @POST("api/v1/claims")
    Single<ApiResponse<Map<String, Object>>> submitPlaceClaim(
            @Body Map<String, Object> request
    );

    @GET("api/v1/claims/my-claim")
    Single<ApiResponse<Map<String, Object>>> getMyLatestClaim();

    @GET("api/v1/claims")
    Single<ApiResponse<List<Map<String, Object>>>> getMyClaims();

    @GET("api/v1/claims/{claimId}")
    Single<ApiResponse<Map<String, Object>>> getClaimDetail(
            @Path("claimId") String claimId
    );

    @DELETE("api/v1/claims/{claimId}")
    Completable cancelClaim(
            @Path("claimId") String claimId
    );

    @PUT("api/v1/claims/{claimId}/resubmit")
    Single<ApiResponse<Map<String, Object>>> resubmitClaim(
            @Path("claimId") String claimId,
            @Body Map<String, Object> request
    );
}
