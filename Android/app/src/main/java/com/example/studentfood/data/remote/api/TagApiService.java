package com.example.studentfood.data.remote.api;


import com.example.studentfood.data.dto.ApiResponse;

import java.util.List;
import java.util.Map;

import io.reactivex.rxjava3.core.Single;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface TagApiService {

    @GET("api/v1/tags")
    Single<ApiResponse<List<Map<String, Object>>>> getTags(@Query("type") String type);
}
