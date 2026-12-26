package com.example.studentfood.data.remote.datasource;


import com.example.studentfood.data.remote.api.MenuApiService;

import java.util.Collections;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Single;

@Singleton
public class MenuRemoteDataSource {

    private final MenuApiService menuApiService;

    @Inject
    public MenuRemoteDataSource(MenuApiService menuApiService) {
        this.menuApiService = menuApiService;
    }

    public Single<Map<String, Object>> getRestaurantMenu(String placeId, boolean includeUnavailable) {
        return menuApiService.getRestaurantMenu(placeId, includeUnavailable)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<Map<String, Object>> getMenuItemDetail(String itemId) {
        return menuApiService.getMenuItemDetail(itemId)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<Map<String, Object>> createCategory(String placeId, Map<String, Object> request) {
        return menuApiService.createCategory(placeId, request)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<Map<String, Object>> updateCategory(String categoryId, Map<String, Object> request) {
        return menuApiService.updateCategory(categoryId, request)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<Boolean> deleteCategory(String categoryId) {
        return menuApiService.deleteCategory(categoryId)
                .map(res -> res != null && res.isSuccess());
    }

    public Single<Map<String, Object>> createMenuItem(String placeId, Map<String, Object> request) {
        return menuApiService.createMenuItem(placeId, request)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<Map<String, Object>> updateMenuItem(String itemId, Map<String, Object> request) {
        return menuApiService.updateMenuItem(itemId, request)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<Boolean> deleteMenuItem(String itemId) {
        return menuApiService.deleteMenuItem(itemId)
                .map(res -> res != null && res.isSuccess());
    }

    public Single<Map<String, Object>> updateItemAvailability(String itemId, boolean isAvailable) {
        Map<String, Object> body = Collections.singletonMap("isAvailable", isAvailable);
        return menuApiService.updateItemAvailability(itemId, body)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<Map<String, Object>> contributeMenuItem(String placeId, Map<String, Object> request) {
        return menuApiService.contributeMenuItem(placeId, request)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<java.util.List<Map<String, Object>>> getMenuContributions(String placeId, String status) {
        return menuApiService.getMenuContributions(placeId, status)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.emptyList());
    }

    public Single<Map<String, Object>> getPendingMenuContributions(int page, int size) {
        return menuApiService.getPendingMenuContributions(page, size)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }

    public Single<Map<String, Object>> reviewMenuContribution(String contributionId, Map<String, Object> request) {
        return menuApiService.reviewMenuContribution(contributionId, request)
                .map(res -> (res != null && res.isSuccess() && res.getData() != null) ? res.getData() : Collections.<String, Object>emptyMap());
    }
}
