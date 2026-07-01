package com.example.studentfood.data.local.mapper;

import com.example.studentfood.data.local.entity.FavoriteEntity;
import com.example.studentfood.domain.model.Favorite;

public class FavoriteMapper {

    // ================= DOMAIN -> ENTITY =================

    public static FavoriteEntity toEntity(Favorite favorite) {
        if (favorite == null) return null;

        FavoriteEntity entity = new FavoriteEntity();
        entity.setFavoriteId(favorite.getFavoriteId());
        entity.setUserId(favorite.getUserId());
        entity.setTargetId(favorite.getTargetId());
        entity.setTargetType(
                favorite.getTargetType() != null
                        ? favorite.getTargetType().name()
                        : Favorite.TargetType.PLACE.name()
        );
        entity.setSynced(favorite.isSynced());
        entity.setCreatedAt(favorite.getCreatedAt());

        return entity;
    }

    // ================= ENTITY -> DOMAIN =================

    public static Favorite toDomain(FavoriteEntity entity) {
        if (entity == null) return null;

        Favorite favorite = new Favorite();
        favorite.setFavoriteId(entity.getFavoriteId());
        favorite.setUserId(entity.getUserId());
        favorite.setTargetId(entity.getTargetId());
        favorite.setTargetType(
                Favorite.TargetType.fromString(entity.getTargetType())
        );
        favorite.setSynced(entity.isSynced());
        favorite.setCreatedAt(entity.getCreatedAt());

        return favorite;
    }
}