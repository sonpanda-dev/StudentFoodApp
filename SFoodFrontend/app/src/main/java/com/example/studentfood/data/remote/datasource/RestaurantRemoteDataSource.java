package com.example.studentfood.data.remote.datasource;


import com.example.studentfood.data.mapper.RestaurantBackendMapper;
import com.example.studentfood.data.remote.api.RestaurantApiService;
import com.example.studentfood.domain.model.place.Place;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Single;

@Singleton
public class RestaurantRemoteDataSource {

    private final RestaurantApiService restaurantApiService;

    @Inject
    public RestaurantRemoteDataSource(RestaurantApiService restaurantApiService) {
        this.restaurantApiService = restaurantApiService;
    }

    public Single<List<Place>> getOsmNearbyRestaurants(double lat, double lng, double radiusMeters) {
        return restaurantApiService.getOsmNearby(lat, lng, radiusMeters)
                .map(res -> {
                    if (res != null && res.isSuccess() && res.getData() != null) {
                        return RestaurantBackendMapper.toDomainList(res.getData());
                    }
                    return Collections.<Place>emptyList();
                });
    }

    public Single<List<Place>> getNearbyRestaurants(double lat, double lng, double radiusKm) {
        return restaurantApiService.getNearby(lat, lng, radiusKm, null, "distance", 0, 50)
                .map(res -> {
                    if (res != null && res.isSuccess() && res.getData() != null) {
                        return RestaurantBackendMapper.toDomainList(res.getData().getContent());
                    }
                    return Collections.<Place>emptyList();
                });
    }

    public Single<List<Place>> searchRestaurants(String query, int page, int size) {
        return restaurantApiService.search(query, null, null, null, null, "rating", page, size)
                .map(res -> {
                    if (res != null && res.isSuccess() && res.getData() != null) {
                        return RestaurantBackendMapper.toDomainList(res.getData().getContent());
                    }
                    return Collections.<Place>emptyList();
                });
    }

    public Single<List<Place>> getTrendingRestaurants(int limit) {
        return restaurantApiService.getTrending(limit)
                .map(res -> {
                    if (res != null && res.isSuccess() && res.getData() != null) {
                        return RestaurantBackendMapper.toDomainList(res.getData());
                    }
                    return Collections.<Place>emptyList();
                });
    }

    public Single<Place> getRestaurantDetail(String placeId) {
        return restaurantApiService.getDetail(placeId)
                .map(res -> {
                    if (res != null && res.isSuccess() && res.getData() != null) {
                        return RestaurantBackendMapper.toDomain(res.getData());
                    }
                    throw new Exception("Không tìm thấy thông tin quán");
                });
    }

    public Single<List<Map<String, Object>>> getCategories() {
        return restaurantApiService.getCategories()
                .map(res -> {
                    if (res != null && res.isSuccess() && res.getData() != null) {
                        return res.getData();
                    }
                    return Collections.emptyList();
                });
    }

    public Single<List<Place>> getFavoriteRestaurants(int page, int size) {
        return restaurantApiService.getFavorites(page, size)
                .map(res -> {
                    if (res != null && res.isSuccess() && res.getData() != null) {
                        return RestaurantBackendMapper.toDomainList(res.getData().getContent());
                    }
                    return Collections.<Place>emptyList();
                });
    }

    public Single<Map<String, Object>> addFavorite(String placeId) {
        return restaurantApiService.addFavorite(placeId)
                .map(res -> res != null && res.getData() != null ? res.getData() : Collections.emptyMap());
    }

    public Single<Map<String, Object>> removeFavorite(String placeId) {
        return restaurantApiService.removeFavorite(placeId)
                .map(res -> res != null && res.getData() != null ? res.getData() : Collections.emptyMap());
    }

    public Single<Map<String, Object>> suggestRestaurant(Map<String, Object> req) {
        return restaurantApiService.suggestRestaurant(req)
                .map(res -> res != null && res.getData() != null ? res.getData() : Collections.emptyMap());
    }

    public Single<Map<String, Object>> reportRestaurant(String placeId, Map<String, Object> body) {
        return restaurantApiService.reportRestaurant(placeId, body)
                .map(res -> res != null && res.getData() != null ? res.getData() : Collections.emptyMap());
    }

    public Single<Place> pinStreetFoodSpot(Map<String, Object> body) {
        return restaurantApiService.pinStreetFoodSpot(body)
                .map(res -> {
                    if (res != null && res.isSuccess() && res.getData() != null) {
                        return RestaurantBackendMapper.toDomain(res.getData());
                    }
                    String msg = (res != null && res.getMessage() != null) ? res.getMessage() : "Không thể ghim quán vỉa hè";
                    throw new Exception(msg);
                });
    }

    public Single<Map<String, Object>> reportLiveStatus(String placeId, String status) {
        Map<String, String> body = Collections.singletonMap("status", status);
        return restaurantApiService.reportLiveStatus(placeId, body)
                .map(res -> {
                    if (res != null && res.isSuccess() && res.getData() != null) {
                        return res.getData();
                    }
                    String msg = (res != null && res.getMessage() != null) ? res.getMessage() : "Không thể cập nhật trạng thái quán";
                    throw new Exception(msg);
                });
    }
}
