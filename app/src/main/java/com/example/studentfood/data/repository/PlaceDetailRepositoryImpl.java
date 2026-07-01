package com.example.studentfood.data.repository;

import android.content.Context;

import com.example.studentfood.data.local.db.AppDatabase;
import com.example.studentfood.data.local.entity.MenuCategoryEntity;
import com.example.studentfood.data.local.entity.MenuItemEntity;
import com.example.studentfood.data.local.entity.PlaceStatsEntity;
import com.example.studentfood.data.local.mapper.MenuItemMapper;
import com.example.studentfood.data.local.mapper.PlaceMapper;
import com.example.studentfood.domain.model.MenuItem;
import com.example.studentfood.domain.model.Place;
import com.example.studentfood.domain.repository.PlaceDetailRepository;
import com.example.studentfood.utils.OSMMapper;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class PlaceDetailRepositoryImpl implements PlaceDetailRepository {
    private final AppDatabase db;

    public PlaceDetailRepositoryImpl(Context context) {
        this.db = AppDatabase.getInstance(context);
    }

    @Override
    public Single<Place> getPlaceDetail(String placeId) {
        return db.placeDao().getById(placeId)
                .map(PlaceMapper::toDomain)
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Single<Map<String, List<MenuItem>>> getMenuGrouped(String placeId, Place.PlaceType type) {
        return Single.fromCallable(() -> {
            Map<String, List<MenuItem>> result = new LinkedHashMap<>();
            
            // 1. Lấy danh sách category của quán từ Room
            List<MenuCategoryEntity> categories = db.menuCategoryDao().getActiveByPlace(placeId);
            
            if (categories == null || categories.isEmpty()) {
                // Nếu không có dữ liệu trong DB, trả về menu mặc định dựa trên loại hình
                return generateHardcodedMenuData(type);
            }

            // 2. Với mỗi category, lấy các món ăn tương ứng
            for (MenuCategoryEntity cat : categories) {
                List<MenuItemEntity> itemEntities = db.menuItemDao().getByPlaceAndCategory(placeId, cat.getMenuCategoryId());
                List<MenuItem> items = new ArrayList<>();
                for (MenuItemEntity ie : itemEntities) {
                    items.add(MenuItemMapper.toDomain(ie));
                }
                if (!items.isEmpty()) {
                    result.put(cat.getMenuCategoryName(), items);
                }
            }
            return result;
        }).subscribeOn(Schedulers.io());
    }

    @Override
    public Single<float[]> getRatingStats(String placeId) {
        return Single.fromCallable(() -> {
            PlaceStatsEntity stats = db.placeStatsDao().getByPlaceId(placeId);
            if (stats != null) {
                return new float[]{stats.getAvgRating(), (float) stats.getTotalReviews()};
            }
            return new float[]{0f, 0f};
        }).subscribeOn(Schedulers.io());
    }

    @Override
    public Single<OSMMapper.OSMData> getOsmData(String placeId) {
        return db.placeDao().getById(placeId)
                .map(entity -> OSMMapper.mapFromJson(entity.getOsmTagsJson()))
                .onErrorReturnItem(OSMMapper.map(null))
                .subscribeOn(Schedulers.io());
    }

    private Map<String, List<MenuItem>> generateHardcodedMenuData(Place.PlaceType type) {
        Map<String, List<MenuItem>> menuData = new LinkedHashMap<>();
        String category = (type == Place.PlaceType.CAFE) ? "Đồ uống" : "Món chính";
        List<MenuItem> items = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            MenuItem item = new MenuItem();
            item.setItemName(category + " " + i);
            item.setPrice(25000.0 + i * 5000);
            item.setAvailable(true);
            items.add(item);
        }
        menuData.put(category, items);
        return menuData;
    }
}
