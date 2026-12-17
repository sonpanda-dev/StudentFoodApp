package com.example.studentfood.data.remote.api;


import com.example.studentfood.data.dto.ApiResponse;
import com.example.studentfood.data.dto.PageResponse;

import java.util.Map;

import io.reactivex.rxjava3.core.Single;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface ReportApiService {

    @POST("api/v1/reports")
    Single<ApiResponse<Map<String, Object>>> createReport(
            @Body Map<String, Object> request
    );

    @GET("api/v1/reports/my-reports")
    Single<ApiResponse<PageResponse<Map<String, Object>>>> getMyReports(
            @Query("page") int page,
            @Query("size") int size
    );
}
