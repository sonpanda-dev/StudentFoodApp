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
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface SearchHistoryApiService {

    @GET("api/v1/search-history")
    Single<ApiResponse<List<Map<String, Object>>>> getRecentSearches(@Query("limit") int limit);

    @POST("api/v1/search-history")
    Single<ApiResponse<Map<String, Object>>> saveSearch(@Body Map<String, String> body);

    @DELETE("api/v1/search-history/{historyId}")
    Completable deleteSearchItem(@Path("historyId") long historyId);

    @DELETE("api/v1/search-history")
    Completable clearAll();
}
