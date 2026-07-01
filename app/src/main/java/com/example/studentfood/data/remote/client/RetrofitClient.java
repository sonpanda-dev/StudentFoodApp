package com.example.studentfood.data.remote.client;
//nơi tạo ra công cụ để gọi API.
import android.util.Log;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
//Tạo Retrofit instance
//Cấu hình HTTP client (OkHttp)
//Áp dụng Singleton pattern (chỉ tạo 1 lần)
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.converter.scalars.ScalarsConverterFactory;

/**
 * RetrofitClient (Singleton Pattern)
 * -----------------------------------
 * - Quản lý Retrofit instance cho Overpass OpenStreetMap API
 */
public final class RetrofitClient {

    //Biến Singleton
    //static → dùng chung toàn app
    //volatile → đảm bảo thread-safe (đa luồng)
    private static volatile Retrofit overpassRetrofit;

    private static final String OVERPASS_BASE_URL = "https://overpass-api.de/";

    private RetrofitClient() {}

    /**
     * Hàm tạo OkHttpClient
     * nó giúp bạn gửi request an toàn, có log để debug, và thêm các header cần thiết.
     */
    private static OkHttpClient getClient() {
        //logging
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);

        return new OkHttpClient.Builder()
                .addInterceptor(logging) //Gắn logging vào request
                .addInterceptor(chain -> {
                    okhttp3.Request originalRequest = chain.request();
                    okhttp3.Request requestWithUserAgent = originalRequest.newBuilder()
                            .header("User-Agent", "StudentFood/1.0 (Android)")
                            .header("Accept", "application/json")
                            .build();
                    return chain.proceed(requestWithUserAgent);
                })
                .connectTimeout(60, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .callTimeout(120, TimeUnit.SECONDS)
                .build();
    }

    /**
     * Hàm lấy Retrofit (Singleton)
     * Hàm này là để đảm bảo bạn chỉ khởi tạo một lần đối tượng Retrofit trong suốt ứng dụng.
     */
    public static Retrofit getOverpassInstance() {
        if (overpassRetrofit == null) {
            synchronized (RetrofitClient.class) {
                if (overpassRetrofit == null) {
                    overpassRetrofit = new Retrofit.Builder()
                            .baseUrl(OVERPASS_BASE_URL)
                            .client(getClient())
                            .addConverterFactory(ScalarsConverterFactory.create())
                            .addConverterFactory(GsonConverterFactory.create())
                            .build();

                    Log.d("RetrofitClient", "Overpass Mirror (FR) đã được khởi tạo");
                }
            }
        }
        return overpassRetrofit;
    }

    public static void resetInstance() {
        overpassRetrofit = null;
    }
}
