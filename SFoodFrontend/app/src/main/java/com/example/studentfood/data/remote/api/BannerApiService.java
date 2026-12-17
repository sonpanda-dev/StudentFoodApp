package com.example.studentfood.data.remote.api;


import com.example.studentfood.data.dto.ApiResponse;

import java.util.List;
import java.util.Map;

import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.Completable;
import retrofit2.http.Body;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.DELETE;
import retrofit2.http.PATCH;
import retrofit2.http.Path;
import retrofit2.http.GET;

public interface BannerApiService {

    @GET("api/v1/banners")
    Single<ApiResponse<List<Map<String, Object>>>> getActiveBanners();

    @GET("api/v1/admin/banners")
    Single<ApiResponse<List<Map<String, Object>>>> getAllBanners();

    @POST("api/v1/admin/banners")
    Single<ApiResponse<Map<String, Object>>> createBanner(@Body Map<String, Object> request);

    @PUT("api/v1/admin/banners/{bannerId}")
    Single<ApiResponse<Map<String, Object>>> updateBanner(@Path("bannerId") String bannerId, @Body Map<String, Object> request);

    @PATCH("api/v1/admin/banners/{bannerId}/status")
    Single<ApiResponse<Map<String, Object>>> updateBannerStatus(@Path("bannerId") String bannerId, @Body Map<String, Object> request);

    @DELETE("api/v1/admin/banners/{bannerId}")
    Completable deleteBanner(@Path("bannerId") String bannerId);

    @PUT("api/v1/admin/banners/reorder")
    Single<ApiResponse<List<Map<String, Object>>>> reorderBanners(@Body Map<String, List<String>> request);
}
