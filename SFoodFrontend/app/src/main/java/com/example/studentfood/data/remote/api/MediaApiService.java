package com.example.studentfood.data.remote.api;


import com.example.studentfood.data.dto.ApiResponse;

import java.util.Map;

import io.reactivex.rxjava3.core.Single;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;

public interface MediaApiService {

    @Multipart
    @POST("api/v1/media/upload")
    Single<ApiResponse<Map<String, Object>>> uploadMedia(
            @Part MultipartBody.Part file,
            @Part("folder") RequestBody folder
    );
}
