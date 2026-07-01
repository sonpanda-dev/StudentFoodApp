package com.example.studentfood.data.repository;

import com.example.studentfood.data.local.dao.FavoriteDao;
import com.example.studentfood.data.local.entity.FavoriteEntity;
import com.example.studentfood.domain.repository.FavoriteRepository;

import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;

import com.example.studentfood.domain.model.Favorite;
import java.util.List;
import java.util.stream.Collectors;
import io.reactivex.rxjava3.core.Completable;

public class FavoriteRepositoryImpl implements FavoriteRepository {
    private final FavoriteDao dao;

    public FavoriteRepositoryImpl(FavoriteDao dao) {
        this.dao = dao;
    }

    @Override
    public Single<Boolean> isFavorited(String userId, String targetId, String targetType) {
        return Single.fromCallable(() -> dao.isFavorited(userId, targetId, targetType))
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Single<Boolean> toggleFavorite(String userId, String targetId, String targetType) {
        return Single.fromCallable(() -> {
            boolean isFav = dao.isFavorited(userId, targetId, targetType);
            if (isFav) {
                dao.deleteToggle(userId, targetId, targetType);
                return false;
            } else {
                FavoriteEntity entity = new FavoriteEntity();
                entity.setFavoriteId(userId + "_" + targetId + "_" + targetType);
                entity.setUserId(userId);
                entity.setTargetId(targetId);
                entity.setTargetType(targetType);
                entity.setCreatedAt(System.currentTimeMillis());
                dao.insert(entity);
                return true;
            }
        }).subscribeOn(Schedulers.io());
    }

    @Override
    public Single<List<Favorite>> getFavoritesByUserId(String userId) {
        return Single.fromCallable(() -> dao.getFavoritesByUser(userId).stream()
                .map(this::mapToDomain)
                .collect(Collectors.toList()))
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Single<List<Favorite>> getFavoritesByType(String userId, String targetType) {
        return Single.fromCallable(() -> dao.getFavoritesByType(userId, targetType).stream()
                .map(this::mapToDomain)
                .collect(Collectors.toList()))
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Completable removeFavorite(String favoriteId) {
        return Completable.fromAction(() -> dao.deleteById(favoriteId))
                .subscribeOn(Schedulers.io());
    }

    private Favorite mapToDomain(FavoriteEntity entity) {
        Favorite domain = new Favorite();
        domain.setFavoriteId(entity.getFavoriteId());
        domain.setUserId(entity.getUserId());
        domain.setTargetId(entity.getTargetId());
        domain.setTargetType(Favorite.TargetType.fromString(entity.getTargetType()));
        domain.setCreatedAt(entity.getCreatedAt());
        return domain;
    }
}
