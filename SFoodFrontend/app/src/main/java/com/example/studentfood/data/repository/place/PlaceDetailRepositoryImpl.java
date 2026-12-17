package com.example.studentfood.data.repository.place;

import com.example.studentfood.data.remote.datasource.MenuRemoteDataSource;
import com.example.studentfood.data.remote.datasource.RestaurantRemoteDataSource;
import com.example.studentfood.domain.model.common.Image;
import com.example.studentfood.domain.model.place.MenuItem;
import com.example.studentfood.domain.model.place.Place;
import com.example.studentfood.domain.repository.place.PlaceDetailRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;

@Singleton
public class PlaceDetailRepositoryImpl implements PlaceDetailRepository {

    private final MenuRemoteDataSource menuRemoteDataSource;
    private final RestaurantRemoteDataSource restaurantRemoteDataSource;
    private final ConcurrentHashMap<String, Place> detailCache = new ConcurrentHashMap<>();

    @Inject
    public PlaceDetailRepositoryImpl(
            MenuRemoteDataSource menuRemoteDataSource,
            RestaurantRemoteDataSource restaurantRemoteDataSource
    ) {
        this.menuRemoteDataSource = menuRemoteDataSource;
        this.restaurantRemoteDataSource = restaurantRemoteDataSource;
    }

    @Override
    public Single<Place> getPlaceDetail(String placeId) {
        return restaurantRemoteDataSource.getRestaurantDetail(placeId)
                .doOnSuccess(remotePlace -> {
                    if (remotePlace != null && placeId != null) {
                        detailCache.put(placeId, remotePlace);
                    }
                })
                .onErrorResumeNext(err -> {
                    Place cached = placeId != null ? detailCache.get(placeId) : null;
                    if (cached != null) {
                        return Single.just(cached);
                    }
                    return Single.error(err);
                })
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Single<Map<String, List<MenuItem>>> getMenuGrouped(String placeId, Place.PlaceType type) {
        return menuRemoteDataSource.getRestaurantMenu(placeId, false)
                .map(menuData -> {
                    Map<String, List<MenuItem>> parsed = parseBackendMenu(placeId, menuData);
                    return parsed != null ? parsed : Collections.<String, List<MenuItem>>emptyMap();
                })
                .onErrorReturnItem(Collections.emptyMap())
                .subscribeOn(Schedulers.io());
    }

    @SuppressWarnings("unchecked")
    private Map<String, List<MenuItem>> parseBackendMenu(String placeId, Map<String, Object> menuData) {
        if (menuData == null || menuData.isEmpty()) return null;

        Map<String, List<MenuItem>> result = new LinkedHashMap<>();
        Object catsObj = menuData.get("categories");
        if (catsObj instanceof List) {
            List<?> catList = (List<?>) catsObj;
            for (Object cObj : catList) {
                if (cObj instanceof Map) {
                    Map<String, Object> catMap = (Map<String, Object>) cObj;
                    String catName = catMap.get("name") != null ? String.valueOf(catMap.get("name")) : "Thực đơn";
                    String catId = catMap.get("categoryId") != null ? String.valueOf(catMap.get("categoryId")) : null;

                    List<MenuItem> items = new ArrayList<>();
                    Object itemsObj = catMap.get("items");
                    if (itemsObj instanceof List) {
                        for (Object iObj : (List<?>) itemsObj) {
                            if (iObj instanceof Map) {
                                Map<String, Object> itemMap = (Map<String, Object>) iObj;
                                MenuItem item = new MenuItem();
                                item.setItemId(String.valueOf(itemMap.get("itemId")));
                                item.setPlaceId(placeId);
                                item.setMenuCategoryId(catId);
                                item.setItemName(String.valueOf(itemMap.get("name")));
                                if (itemMap.get("description") != null) {
                                    item.setDescription(String.valueOf(itemMap.get("description")));
                                }
                                if (itemMap.get("price") != null) {
                                    try {
                                        item.setPrice(Double.parseDouble(String.valueOf(itemMap.get("price"))));
                                    } catch (Exception ignored) {}
                                }
                                if (itemMap.get("imageUrl") != null) {
                                    Image img = new Image(String.valueOf(itemMap.get("imageUrl")));
                                    item.setImage(img);
                                }
                                item.setAvailable(itemMap.get("isAvailable") == null || Boolean.TRUE.equals(itemMap.get("isAvailable")));
                                items.add(item);
                            }
                        }
                    }
                    if (!items.isEmpty()) {
                        result.put(catName, items);
                    }
                }
            }
        }
        return result.isEmpty() ? null : result;
    }

    @Override
    public Single<float[]> getRatingStats(String placeId) {
        if (placeId == null || placeId.trim().isEmpty()) {
            return Single.just(new float[]{0f, 0f});
        }
        Place cached = detailCache.get(placeId);
        if (cached != null) {
            return Single.just(new float[]{cached.rating, (float) cached.totalReviews});
        }
        return restaurantRemoteDataSource.getRestaurantDetail(placeId)
                .map(place -> {
                    if (place != null) {
                        detailCache.put(placeId, place);
                        return new float[]{place.rating, (float) place.totalReviews};
                    }
                    return new float[]{0f, 0f};
                })
                .onErrorReturnItem(new float[]{0f, 0f})
                .subscribeOn(Schedulers.io());
    }
}
