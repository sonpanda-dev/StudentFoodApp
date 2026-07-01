package com.example.studentfood.data.local.repository;

import com.example.studentfood.data.local.dao.PlaceCategoryDao;
import com.example.studentfood.data.local.entity.PlaceCategoryEntity;

import java.util.List;

public class PlaceCategoryRepository {

    private final PlaceCategoryDao dao;

    public PlaceCategoryRepository(PlaceCategoryDao dao) {
        this.dao = dao;
    }

    // ================= INSERT =================
    public void add(String placeId, String categoryId) {
        dao.insert(new PlaceCategoryEntity(placeId, categoryId));
    }

    public void addAll(List<PlaceCategoryEntity> list) {
        dao.insertAll(list);
    }

    // ================= QUERY =================
    public List<PlaceCategoryEntity> getCategoriesByPlace(String placeId) {
        return dao.getCategoriesByPlace(placeId);
    }

    public List<PlaceCategoryEntity> getPlacesByCategory(String categoryId) {
        return dao.getPlacesByCategory(categoryId);
    }

    // ================= DELETE =================
    public void deleteByPlace(String placeId) {
        dao.deleteByPlace(placeId);
    }

    public void deleteByCategory(String categoryId) {
        dao.deleteByCategory(categoryId);
    }
}