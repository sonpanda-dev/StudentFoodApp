package com.example.studentfood.data.local.mapper;

import com.example.studentfood.data.local.entity.PlaceStatsEntity;
import com.example.studentfood.domain.model.PlaceStats;

public class PlaceStatsMapper {

    // ========================== ENTITY → DOMAIN ==========================

    public static PlaceStats toDomain(PlaceStatsEntity e) {
        if (e == null) return null;

        PlaceStats stats = new PlaceStats();

        stats.setPlaceId(e.getPlaceId());
        stats.setViewCount(e.getViewCount());
        stats.setLikeCount(e.getLikeCount());
        stats.setFavoriteCount(e.getFavoriteCount());
        stats.setShareCount(e.getShareCount());
        stats.setTotalReviews(e.getTotalReviews());
        stats.setAvgRating(e.getAvgRating());
        stats.setCreatedAt(e.getCreatedAt());
        stats.setUpdatedAt(e.getUpdatedAt());

        return stats;
    }

    // ========================== DOMAIN → ENTITY ==========================

    public static PlaceStatsEntity toEntity(PlaceStats s) {
        if (s == null) return null;

        PlaceStatsEntity e = new PlaceStatsEntity();

        e.setPlaceId(s.getPlaceId());
        e.setViewCount(s.getViewCount());
        e.setLikeCount(s.getLikeCount());
        e.setFavoriteCount(s.getFavoriteCount());
        e.setShareCount(s.getShareCount());
        e.setTotalReviews(s.getTotalReviews());
        e.setAvgRating(s.getAvgRating());
        e.setCreatedAt(s.getCreatedAt());
        e.setUpdatedAt(s.getUpdatedAt());

        return e;
    }

    // ========================== SAFE UPDATE MERGE ==========================
    // dùng khi update partial data (analytics)

    public static PlaceStatsEntity merge(PlaceStatsEntity oldData, PlaceStats newData) {
        if (oldData == null && newData == null) return null;

        PlaceStatsEntity e = oldData != null ? oldData : new PlaceStatsEntity();

        if (newData != null) {
            if (newData.getPlaceId() != null)
                e.setPlaceId(newData.getPlaceId());

            e.setViewCount(newData.getViewCount());
            e.setLikeCount(newData.getLikeCount());
            e.setFavoriteCount(newData.getFavoriteCount());
            e.setShareCount(newData.getShareCount());
            e.setTotalReviews(newData.getTotalReviews());
            e.setAvgRating(newData.getAvgRating());
            e.setCreatedAt(newData.getCreatedAt());
            e.setUpdatedAt(System.currentTimeMillis());
        }

        return e;
    }
}