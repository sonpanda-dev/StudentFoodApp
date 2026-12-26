package com.example.studentfood.data.remote.api;


import com.example.studentfood.data.dto.ApiResponse;

import java.util.List;
import java.util.Map;

import io.reactivex.rxjava3.core.Single;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.PATCH;
import retrofit2.http.DELETE;
import retrofit2.http.Body;
import retrofit2.http.Path;

public interface CategoryApiService {

    @GET("api/v1/categories")
    Single<ApiResponse<List<Map<String, Object>>>> getCategories();

    @GET("api/v1/admin/categories")
    Single<ApiResponse<List<Map<String, Object>>>> getAllCategories();

    @POST("api/v1/admin/categories")
    Single<ApiResponse<Map<String, Object>>> createCategory(@Body Map<String, Object> request);

    @PUT("api/v1/admin/categories/{id}")
    Single<ApiResponse<Map<String, Object>>> updateCategory(@Path("id") String id, @Body Map<String, Object> request);

    @PATCH("api/v1/admin/categories/{id}/status")
    Single<ApiResponse<Map<String, Object>>> updateCategoryStatus(@Path("id") String id, @Body Map<String, Object> request);

    @DELETE("api/v1/admin/categories/{id}")
    io.reactivex.rxjava3.core.Completable deleteCategory(@Path("id") String id);

    @PUT("api/v1/admin/categories/reorder")
    Single<ApiResponse<List<Map<String, Object>>>> reorderCategories(@Body Map<String, List<String>> request);
}
