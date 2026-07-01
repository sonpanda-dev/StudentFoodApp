package com.example.studentfood.data.repository;

import com.example.studentfood.data.local.dao.PlaceStatsDao;
import com.example.studentfood.data.local.entity.PlaceStatsEntity;
import com.example.studentfood.data.local.mapper.PlaceStatsMapper;
import com.example.studentfood.domain.model.PlaceStats;

import java.util.ArrayList;
import java.util.List;

public class PlaceStatsRepository {

    private final PlaceStatsDao dao;

    public PlaceStatsRepository(PlaceStatsDao dao) {
        this.dao = dao;
    }

    // ========================== GET SINGLE ==========================

    public PlaceStats getByPlaceId(String placeId) {
        PlaceStatsEntity entity = dao.getByPlaceId(placeId);
        return PlaceStatsMapper.toDomain(entity);
    }

    // ========================== TOP LISTS ==========================

    public List<PlaceStats> getTopRated() {
        return map(dao.getTopRated());
    }

    public List<PlaceStats> getMostViewed() {
        return map(dao.getMostViewed());
    }

    public List<PlaceStats> getMostLiked() {
        return map(dao.getMostLiked());
    }

    public List<PlaceStats> getMostFavorited() {
        return map(dao.getMostFavorited());
    }

    public List<PlaceStats> getMostShared() {
        return map(dao.getMostShared());
    }

    public List<PlaceStats> getMostReviewed() {
        return map(dao.getMostReviewed());
    }

    // ========================== TOP LIMIT ==========================

    public List<PlaceStats> getTopByViews(int limit) {
        return map(dao.getTopByViews(limit));
    }

    public List<PlaceStats> getTopByRating(int limit) {
        return map(dao.getTopByRating(limit));
    }

    // ========================== INSERT ==========================

    public void insert(PlaceStats stats) {
        dao.insert(PlaceStatsMapper.toEntity(stats));
    }

    public void insertAll(List<PlaceStats> list) {
        List<PlaceStatsEntity> entities = new ArrayList<>();
        for (PlaceStats s : list) {
            entities.add(PlaceStatsMapper.toEntity(s));
        }
        dao.insertAll(entities);
    }

    // ========================== UPDATE FULL ==========================

    public void update(PlaceStats stats) {
        dao.update(PlaceStatsMapper.toEntity(stats));
    }

    // ========================== INCREMENT OPS ==========================

    public void increaseView(String placeId) {
        dao.increaseView(placeId, System.currentTimeMillis());
    }

    public void increaseLike(String placeId) {
        dao.increaseLike(placeId, System.currentTimeMillis());
    }

    public void increaseFavorite(String placeId) {
        dao.increaseFavorite(placeId, System.currentTimeMillis());
    }

    public void increaseShare(String placeId) {
        dao.increaseShare(placeId, System.currentTimeMillis());
    }

    public void increaseReviewCount(String placeId) {
        dao.increaseReviewCount(placeId, System.currentTimeMillis());
    }

    // ========================== DECREMENT OPS ==========================

    public void decreaseLike(String placeId) {
        dao.decreaseLike(placeId, System.currentTimeMillis());
    }

    public void decreaseFavorite(String placeId) {
        dao.decreaseFavorite(placeId, System.currentTimeMillis());
    }

    // ========================== RATING ==========================

    public void updateRating(String placeId, float avgRating, int totalReviews) {
        dao.updateRating(placeId, avgRating, totalReviews, System.currentTimeMillis());
    }

    // ========================== RESET ==========================

    public void resetStats(String placeId) {
        dao.resetStats(placeId, System.currentTimeMillis());
    }

    public void deleteAll() {
        dao.deleteAll();
    }

    // ========================== MAPPER HELP ==========================

    private List<PlaceStats> map(List<PlaceStatsEntity> entities) {
        List<PlaceStats> result = new ArrayList<>();
        if (entities == null) return result;

        for (PlaceStatsEntity e : entities) {
            result.add(PlaceStatsMapper.toDomain(e));
        }
        return result;
    }
}