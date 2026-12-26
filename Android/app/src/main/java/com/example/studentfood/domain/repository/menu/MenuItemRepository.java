package com.example.studentfood.domain.repository.menu;

import com.example.studentfood.domain.model.place.MenuItem;

import java.util.List;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

public interface MenuItemRepository {
    // ================= INSERT =================
    Completable insert(MenuItem menuItem);

    Completable insertAll(List<MenuItem> menuItems);

    // ================= READ =================
    Single<List<MenuItem>> getAll();

    Single<MenuItem> getById(String itemId);

    Single<List<MenuItem>> getByPlace(String placeId);

    Single<List<MenuItem>> getByCategory(String categoryId);

    Single<List<MenuItem>> getBestSeller();

    Single<List<MenuItem>> searchByName(String keyword);

    Single<List<MenuItem>> getActiveAvailableByPlace(String placeId);

    Single<Integer> countByPlace(String placeId);

    // ================= UPDATE =================
    Completable update(MenuItem menuItem);

    Completable updateAvailable(String itemId, boolean available);

    Completable addSoldCount(String itemId, int count);

    // ================= DELETE =================
    Completable deleteById(String itemId);

    Completable deleteByPlace(String placeId);

    // ================= CONTRIBUTION =================
    Completable contributeMenuItem(String placeId, String categoryName, String dishName, double price, String description, String photoUrl);
}
