package com.example.studentfood.data.repository;

import android.content.Context;

import com.example.studentfood.data.local.dao.MenuItemDao;
import com.example.studentfood.data.local.db.AppDatabase;
import com.example.studentfood.data.local.entity.MenuItemEntity;
import com.example.studentfood.data.local.mapper.MenuItemMapper;
import com.example.studentfood.domain.model.MenuItem;
import com.example.studentfood.domain.repository.MenuItemRepository;

import java.util.ArrayList;
import java.util.List;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

public class MenuItemRepositoryImpl implements MenuItemRepository {

    private static volatile MenuItemRepositoryImpl INSTANCE;
    private final MenuItemDao dao;

    private MenuItemRepositoryImpl(MenuItemDao dao) {
        this.dao = dao;
    }

    public static MenuItemRepositoryImpl getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (MenuItemRepositoryImpl.class) {
                if (INSTANCE == null) {
                    AppDatabase db = AppDatabase.getInstance(context);
                    INSTANCE = new MenuItemRepositoryImpl(db.menuItemDao());
                }
            }
        }
        return INSTANCE;
    }

    // ================= INSERT =================
    @Override
    public Completable insert(MenuItem menuItem) {
        return Completable.fromAction(() -> dao.insert(MenuItemMapper.toEntity(menuItem)));
    }

    @Override
    public Completable insertAll(List<MenuItem> menuItems) {
        return Completable.fromAction(() -> {
            List<MenuItemEntity> entities = new ArrayList<>();
            for (MenuItem menuItem : menuItems) {
                entities.add(MenuItemMapper.toEntity(menuItem));
            }
            dao.insertAll(entities);
        });
    }

    // ================= READ =================
    @Override
    public Single<List<MenuItem>> getAll() {
        return dao.getAll().map(entities -> {
            List<MenuItem> result = new ArrayList<>();
            for (MenuItemEntity entity : entities) {
                result.add(MenuItemMapper.toDomain(entity));
            }
            return result;
        });
    }

    @Override
    public Single<List<MenuItem>> getByPlace(String placeId) {
        return Single.fromCallable(() -> {
            List<MenuItemEntity> entities = dao.getByPlace(placeId);
            List<MenuItem> result = new ArrayList<>();
            for (MenuItemEntity entity : entities) {
                result.add(MenuItemMapper.toDomain(entity));
            }
            return result;
        });
    }

    @Override
    public Single<List<MenuItem>> getByCategory(String categoryId) {
        return Single.fromCallable(() -> {
            List<MenuItemEntity> entities = dao.getByCategory(categoryId);
            List<MenuItem> result = new ArrayList<>();
            for (MenuItemEntity entity : entities) {
                result.add(MenuItemMapper.toDomain(entity));
            }
            return result;
        });
    }

    @Override
    public Single<List<MenuItem>> getBestSeller() {
        return Single.fromCallable(() -> {
            List<MenuItemEntity> entities = dao.getBestSeller();
            List<MenuItem> result = new ArrayList<>();
            for (MenuItemEntity entity : entities) {
                result.add(MenuItemMapper.toDomain(entity));
            }
            return result;
        });
    }

    @Override
    public Single<List<MenuItem>> searchByName(String keyword) {
        return Single.fromCallable(() -> {
            List<MenuItemEntity> entities = dao.searchByName(keyword);
            List<MenuItem> result = new ArrayList<>();
            for (MenuItemEntity entity : entities) {
                result.add(MenuItemMapper.toDomain(entity));
            }
            return result;
        });
    }

    @Override
    public Single<List<MenuItem>> getActiveAvailableByPlace(String placeId) {
        return Single.fromCallable(() -> {
            List<MenuItemEntity> entities = dao.getActiveAvailableByPlace(placeId);
            List<MenuItem> result = new ArrayList<>();
            for (MenuItemEntity entity : entities) {
                result.add(MenuItemMapper.toDomain(entity));
            }
            return result;
        });
    }

    @Override
    public Single<Integer> countByPlace(String placeId) {
        return Single.fromCallable(() -> dao.countByPlace(placeId));
    }

    // ================= UPDATE =================
    @Override
    public Completable update(MenuItem menuItem) {
        return Completable.fromAction(() -> dao.update(MenuItemMapper.toEntity(menuItem)));
    }

    @Override
    public Completable updateAvailable(String itemId, boolean available) {
        return Completable.fromAction(() -> dao.updateAvailable(itemId, available));
    }

    @Override
    public Completable addSoldCount(String itemId, int count) {
        return Completable.fromAction(() -> dao.addSoldCount(itemId, count));
    }

    // ================= DELETE =================
    @Override
    public Completable deleteById(String itemId) {
        return Completable.fromAction(() -> dao.deleteById(itemId));
    }

    @Override
    public Completable deleteByPlace(String placeId) {
        return Completable.fromAction(() -> dao.deleteByPlace(placeId));
    }
}
