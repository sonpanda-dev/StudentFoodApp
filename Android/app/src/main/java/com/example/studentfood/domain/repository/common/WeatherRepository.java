package com.example.studentfood.domain.repository.common;

import com.example.studentfood.domain.model.common.Weather;
import io.reactivex.rxjava3.core.Single;

public interface WeatherRepository {
    Single<Weather> getWeather(String city);
    Single<Weather> getWeatherByCoords(double lat, double lon);
}
