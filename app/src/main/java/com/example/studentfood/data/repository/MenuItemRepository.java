package com.example.studentfood.data.repository;

import android.content.Context;

import com.example.studentfood.data.local.dao.MenuItemDao;
import com.example.studentfood.data.local.db.AppDatabase;
import com.example.studentfood.data.local.entity.MenuItemEntity;
import com.example.studentfood.data.local.mapper.MenuItemMapper;
import com.example.studentfood.domain.model.MenuItem;

import java.util.ArrayList;
import java.util.List;

public class MenuItemRepository {

    private static volatile MenuItemRepository INSTANCE;
    private final MenuItemDao dao;

    public MenuItemRepository(MenuItemDao dao) {
        this.dao = dao;
    }

    public static MenuItemRepository getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (MenuItemRepository.class) {
                if (INSTANCE == null) {
                    AppDatabase db = AppDatabase.getInstance(context);
                    INSTANCE = new MenuItemRepository(db.menuItemDao());
                }
            }
        }
        return INSTANCE;
    }

    // ================= INSERT =================
    public void insert(MenuItem menuItem) {
        dao.insert(MenuItemMapper.toEntity(menuItem));
    }

    public void insertAll(List<MenuItem> list) {
        List<MenuItemEntity> entities = new ArrayList<>();
        for (MenuItem m : list) {
            entities.add(MenuItemMapper.toEntity(m));
        }
        dao.insertAll(entities);
    }

    // ================= READ =================
    public List<MenuItem> getByPlaceId(String placeId) {
        List<MenuItemEntity> entities = dao.getByPlace(placeId);
        List<MenuItem> result = new ArrayList<>();
        for (MenuItemEntity e : entities) {
            result.add(MenuItemMapper.toDomain(e));
        }
        return result;
    }

    public int countByPlace(String placeId) {
        return dao.countByPlace(placeId);
    }

    // ================= UPDATE =================
    public void update(MenuItem menuItem) {
        dao.update(MenuItemMapper.toEntity(menuItem));
    }

    public void updateAvailable(String id, boolean available) {
        dao.updateAvailable(id, available);
    }

    // ================= DELETE =================
    public void deleteById(String id) {
        dao.deleteById(id);
    }
}
