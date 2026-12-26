package com.example.studentfood.data.remote.datasource;

import com.example.studentfood.data.remote.api.WeatherApiService;

import java.util.Map;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Single;

/**
 * RemoteDataSource for Weather module.
 * Calls StudentFood Backend Weather API instead of third-party OpenWeather directly.
 */
@Singleton
public class WeatherRemoteDataSource {

    private final WeatherApiService apiService;

    @Inject
    public WeatherRemoteDataSource(WeatherApiService apiService) {
        this.apiService = apiService;
    }

    public Single<Map<String, Object>> getCurrentWeather(double latitude, double longitude) {
        return apiService.getCurrentWeather(latitude, longitude)
                .map(response -> {
                    if (response != null && response.isSuccess() && response.getData() != null) {
                        return response.getData();
                    }
                    throw new RuntimeException("Không thể lấy dữ liệu thời tiết từ backend");
                });
    }
}
