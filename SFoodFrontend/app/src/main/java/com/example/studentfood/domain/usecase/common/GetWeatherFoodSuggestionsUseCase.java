package com.example.studentfood.domain.usecase.common;

import com.example.studentfood.core.location.LocationUtils;
import com.example.studentfood.domain.model.place.MenuItem;
import com.example.studentfood.domain.model.place.Place;
import com.example.studentfood.domain.model.common.Weather;
import com.example.studentfood.domain.model.common.WeatherFoodSuggestionItem;
import com.example.studentfood.domain.repository.menu.MenuItemRepository;
import com.example.studentfood.domain.repository.place.PlaceRepository;
import com.example.studentfood.domain.usecase.base.UseCase;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import javax.inject.Inject;

import io.reactivex.rxjava3.core.Single;

/**
 * UseCase tổng hợp dữ liệu từ thời tiết, vị trí và menu để đưa ra gợi ý món ăn phù hợp.
 */
public class GetWeatherFoodSuggestionsUseCase extends UseCase<GetWeatherFoodSuggestionsUseCase.Params, List<WeatherFoodSuggestionItem>> {

    public enum FoodProfile {
        MORNING,
        COLD_OR_WET,
        HOT,
        NEUTRAL
    }

    private final PlaceRepository placeRepository;
    private final MenuItemRepository menuItemRepository;
    private final Random random = new Random();

    @Inject
    public GetWeatherFoodSuggestionsUseCase(PlaceRepository placeRepository, MenuItemRepository menuItemRepository) {
        this.placeRepository = placeRepository;
        this.menuItemRepository = menuItemRepository;
    }

    @Override
    public Single<List<WeatherFoodSuggestionItem>> execute(Params params) {
        if (params == null || params.weather == null) {
            return Single.error(new IllegalArgumentException("Weather data is required"));
        }

        return Single.zip(
                menuItemRepository.getAll(),
                placeRepository.getAllPlaces(params.userLat, params.userLng),
                (items, places) -> {
                    Map<String, Place> placeMap = new HashMap<>();
                    if (places != null) {
                        for (Place p : places) {
                            if (p != null && p.placeId != null) {
                                placeMap.put(p.placeId, p);
                            }
                        }
                    }

                    FoodProfile profile = classify(params.weather);
                    return pickSuggestions(items, placeMap, profile, random, params.limit, params.userLat, params.userLng);
                }
        );
    }

    public static class Params {
        public final Weather weather;
        public final double userLat;
        public final double userLng;
        public final int limit;

        public Params(Weather weather, double userLat, double userLng, int limit) {
            this.weather = weather;
            this.userLat = userLat;
            this.userLng = userLng;
            this.limit = limit;
        }
    }

    /**
     * Phân loại FoodProfile dựa trên model Weather.
     */
    public static FoodProfile classify(Weather weather) {
        if (weather == null) return FoodProfile.NEUTRAL;

        if ("MORNING".equalsIgnoreCase(weather.getTimePeriod())) {
            return FoodProfile.MORNING;
        }

        float tempC = weather.temperature;
        float humidity = weather.humidity;
        String condition = weather.condition != null ? weather.condition.trim() : "";

        boolean strictlyWet = condition.equalsIgnoreCase("Rain")
                || condition.equalsIgnoreCase("Drizzle")
                || condition.equalsIgnoreCase("Thunderstorm")
                || condition.equalsIgnoreCase("Snow");

        if (strictlyWet || tempC < 17f || (tempC < 20f && humidity > 92)) {
            return FoodProfile.COLD_OR_WET;
        }

        if (tempC >= 29f) {
            return FoodProfile.HOT;
        }

        return FoodProfile.NEUTRAL;
    }

    private static Set<String> categoryIdsFor(FoodProfile profile) {
        Set<String> ids = new HashSet<>();
        switch (profile) {
            case MORNING:
                ids.addAll(Arrays.asList("CAT_05", "CAT_07", "CAT_13", "CAT_01"));
                break;
            case COLD_OR_WET:
                ids.addAll(Arrays.asList("CAT_09", "CAT_02", "CAT_01", "CAT_15", "CAT_04"));
                break;
            case HOT:
                ids.addAll(Arrays.asList("CAT_03", "CAT_11", "CAT_16", "CAT_12", "CAT_02"));
                break;
            case NEUTRAL:
            default:
                ids.addAll(Arrays.asList("CAT_02", "CAT_01", "CAT_07", "CAT_03", "CAT_05"));
                break;
        }
        return ids;
    }

    private static List<WeatherFoodSuggestionItem> pickSuggestions(
            List<MenuItem> allItems,
            Map<String, Place> restaurantById,
            FoodProfile profile,
            Random random,
            int limit,
            double userLat,
            double userLng
    ) {
        Set<String> wanted = categoryIdsFor(profile);
        List<MenuItem> pool = new ArrayList<>();

        if (allItems != null) {
            for (MenuItem item : allItems) {
                if (item == null || !item.isAvailable()) continue;
                if (wanted.contains(item.getMenuCategoryId())) {
                    pool.add(item);
                }
            }

            if (pool.isEmpty()) {
                wanted = categoryIdsFor(FoodProfile.NEUTRAL);
                for (MenuItem item : allItems) {
                    if (item != null && item.isAvailable() && wanted.contains(item.getMenuCategoryId())) {
                        pool.add(item);
                    }
                }
            }

            if (pool.isEmpty()) {
                for (MenuItem item : allItems) {
                    if (item != null && item.isAvailable()) pool.add(item);
                }
            }
        }

        Collections.shuffle(pool, random);
        int n = Math.min(limit, pool.size());
        List<WeatherFoodSuggestionItem> out = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            MenuItem item = pool.get(i);
            Place r = restaurantById.get(item.getPlaceId());
            String resName = (r != null && r.name != null) ? r.name : "Quán ăn";

            String dist = "--";
            if (r != null && r.lat != null && r.lon != null && userLat != 0.0 && userLng != 0.0) {
                double distanceKm = LocationUtils.calculateDistance(userLat, userLng, r.lat, r.lon);
                dist = LocationUtils.formatDistance(distanceKm);
            }

            out.add(new WeatherFoodSuggestionItem(item, resName, dist));
        }

        return out;
    }
}