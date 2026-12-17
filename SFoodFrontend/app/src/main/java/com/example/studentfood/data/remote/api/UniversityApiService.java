package com.example.studentfood.data.remote.api;


import com.example.studentfood.data.dto.ApiResponse;

import java.util.List;
import java.util.Map;

import io.reactivex.rxjava3.core.Single;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface UniversityApiService {

    @GET("api/v1/universities")
    Single<ApiResponse<List<Map<String, Object>>>> getUniversities(
            @Query("province") String province,
            @Query("keyword") String keyword
    );

    @GET("api/v1/universities/{id}")
    Single<ApiResponse<Map<String, Object>>> getUniversityById(
            @Path("id") String id
    );

    @GET("api/v1/universities/{id}/member-count")
    Single<ApiResponse<Map<String, Object>>> getUniversityMemberCount(
            @Path("id") String id
    );
}
