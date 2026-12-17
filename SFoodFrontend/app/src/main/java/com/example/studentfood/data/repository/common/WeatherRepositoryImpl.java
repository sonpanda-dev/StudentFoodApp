package com.example.studentfood.data.repository.common;

import com.example.studentfood.data.dto.DtoMapUtils;
import com.example.studentfood.data.remote.datasource.WeatherRemoteDataSource;
import com.example.studentfood.domain.model.common.Weather;
import com.example.studentfood.domain.repository.common.WeatherRepository;

import java.util.Map;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;

/**
 * WeatherRepository implementation.
 * Queries weather exclusively through StudentFood Backend.
 */
@Singleton
public class WeatherRepositoryImpl implements WeatherRepository {

    private static final double DEFAULT_LAT = 21.0285;
    private static final double DEFAULT_LON = 105.8542;

    private final WeatherRemoteDataSource remoteDataSource;

    @Inject
    public WeatherRepositoryImpl(WeatherRemoteDataSource remoteDataSource) {
        this.remoteDataSource = remoteDataSource;
    }

    @Override
    public Single<Weather> getWeather(String city) {
        return getWeatherByCoords(DEFAULT_LAT, DEFAULT_LON)
                .map(weather -> weather.withCityName(city != null && !city.isEmpty() ? city : weather.cityName))
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Single<Weather> getWeatherByCoords(double lat, double lon) {
        return remoteDataSource.getCurrentWeather(lat, lon)
                .map(map -> mapToDomain(map, lat, lon))
                .subscribeOn(Schedulers.io());
    }

    private Weather mapToDomain(Map<String, Object> map, double lat, double lon) {
        if (map == null) {
            throw new RuntimeException("Dữ liệu thời tiết rỗng");
        }
        String condition = DtoMapUtils.str(map, "condition");
        String description = DtoMapUtils.str(map, "description");
        String cityName = DtoMapUtils.str(map, "cityName");
        return new Weather(
                DtoMapUtils.floatVal(map, "temperature", 0f),
                DtoMapUtils.floatVal(map, "humidity", 0f),
                condition != null ? condition : "CLEAR",
                description != null ? description : "Thời tiết dễ chịu",
                cityName != null ? cityName : "Hà Nội",
                0L,
                0L,
                System.currentTimeMillis() / 1000L,
                lat,
                lon
        );
    }
}
