package com.example.studentfood.data.repository;

import com.example.studentfood.data.local.dao.MenuCategoryDao;
import com.example.studentfood.data.local.entity.MenuCategoryEntity;

import java.util.List;

public class MenuCategoryRepository {

    private final MenuCategoryDao dao;

    public MenuCategoryRepository(MenuCategoryDao dao) {
        this.dao = dao;
    }

    // ================= INSERT =================
    public void insert(MenuCategoryEntity entity) {
        dao.insert(entity);
    }

    public void insertAll(List<MenuCategoryEntity> list) {
        dao.insertAll(list);
    }

    // ================= READ =================
    public List<MenuCategoryEntity> getByPlace(String placeId) {
        return dao.getByPlace(placeId);
    }

    public List<MenuCategoryEntity> getActiveByPlace(String placeId) {
        return dao.getActiveByPlace(placeId);
    }

    public MenuCategoryEntity getById(String id) {
        return dao.getById(id);
    }

    public int countByPlace(String placeId) {
        return dao.countByPlace(placeId);
    }

    // ================= UPDATE =================
    public void update(MenuCategoryEntity entity) {
        dao.update(entity);
    }

    public void updateStatus(String id, boolean isActive) {
        dao.updateStatus(id, isActive);
    }

    // ================= DELETE =================
    public void deleteById(String id) {
        dao.deleteById(id);
    }

    public void deleteByPlace(String placeId) {
        dao.deleteByPlace(placeId);
    }
}