package com.example.studentfood.data.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.example.studentfood.data.local.db.AppDatabase;
import com.example.studentfood.data.local.entity.FavoriteEntity;
import com.example.studentfood.domain.model.Favorite;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FavoriteRepository {

    private static volatile FavoriteRepository INSTANCE;
    private final AppDatabase database;
    private final ExecutorService executor;
    private final Handler mainHandler;

    public FavoriteRepository(Context context) {
        this.database = AppDatabase.getInstance(context);
        this.executor = Executors.newSingleThreadExecutor();
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    public static FavoriteRepository getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (FavoriteRepository.class) {
                if (INSTANCE == null) {
                    INSTANCE = new FavoriteRepository(context);
                }
            }
        }
        return INSTANCE;
    }

    // ================= INSERT =================

    public void insert(Favorite favorite) {
        executor.execute(() -> {
            FavoriteEntity entity = mapToEntity(favorite);
            database.favoriteDao().insert(entity);
        });
    }

    // ================= SYNC CHECK (IMPORTANT) =================

    public boolean isFavoritedSync(String userId, String targetId, String targetType) {
        return database.favoriteDao()
                .isFavorited(userId, targetId, targetType);
    }

    // ================= ASYNC CHECK =================

    public void isFavorited(String userId,
                            String targetId,
                            String targetType,
                            Callback<Boolean> callback) {

        executor.execute(() -> {
            boolean result = database.favoriteDao()
                    .isFavorited(userId, targetId, targetType);

            postResult(callback, result);
        });
    }

    // ================= TOGGLE (OPTIMIZED) =================

    public void toggleFavorite(String userId,
                               String targetId,
                               String targetType,
                               Callback<Boolean> callback) {

        executor.execute(() -> {

            boolean isFav = database.favoriteDao()
                    .isFavorited(userId, targetId, targetType);

            if (isFav) {
                database.favoriteDao()
                        .deleteToggle(userId, targetId, targetType);

                postResult(callback, false);
            } else {
                FavoriteEntity entity = new FavoriteEntity();
                entity.setFavoriteId(userId + "_" + targetId + "_" + targetType);
                entity.setUserId(userId);
                entity.setTargetId(targetId);
                entity.setTargetType(targetType);
                entity.setSynced(false);
                entity.setCreatedAt(System.currentTimeMillis());

                database.favoriteDao().insert(entity);

                postResult(callback, true);
            }
        });
    }

    // ================= COUNT =================

    public void countByTarget(String targetId,
                              String targetType,
                              Callback<Integer> callback) {

        executor.execute(() -> {
            int count = database.favoriteDao()
                    .countByTarget(targetId, targetType);

            postResult(callback, count);
        });
    }

    public void countByUser(String userId,
                            Callback<Integer> callback) {

        executor.execute(() -> {
            int count = database.favoriteDao()
                    .countByUser(userId);

            postResult(callback, count);
        });
    }

    // ================= LIST =================

    public void getFavoritesByUser(String userId,
                                   Callback<List<Favorite>> callback) {

        executor.execute(() -> {

            List<FavoriteEntity> entities =
                    database.favoriteDao().getFavoritesByUser(userId);

            List<Favorite> result = new ArrayList<>();

            for (FavoriteEntity e : entities) {
                result.add(mapToDomain(e));
            }

            postResult(callback, result);
        });
    }

    public void getFavoritesByType(String userId,
                                   String targetType,
                                   Callback<List<Favorite>> callback) {

        executor.execute(() -> {

            List<FavoriteEntity> entities =
                    database.favoriteDao().getFavoritesByType(userId, targetType);

            List<Favorite> result = new ArrayList<>();

            for (FavoriteEntity e : entities) {
                result.add(mapToDomain(e));
            }

            postResult(callback, result);
        });
    }

    // ================= DELETE =================

    public void deleteById(String favoriteId) {
        executor.execute(() ->
                database.favoriteDao().deleteById(favoriteId)
        );
    }

    public void deleteToggle(String userId,
                             String targetId,
                             String targetType) {

        executor.execute(() ->
                database.favoriteDao()
                        .deleteToggle(userId, targetId, targetType)
        );
    }

    public void clearUserFavorites(String userId) {
        executor.execute(() ->
                database.favoriteDao().clearUserFavorites(userId)
        );
    }

    // ================= MAPPERS =================

    private FavoriteEntity mapToEntity(Favorite f) {
        FavoriteEntity e = new FavoriteEntity();
        e.setFavoriteId(f.getFavoriteId());
        e.setUserId(f.getUserId());
        e.setTargetId(f.getTargetId());
        e.setTargetType(f.getTargetTypeString());
        e.setSynced(f.isSynced());
        e.setCreatedAt(f.getCreatedAt());
        return e;
    }

    private Favorite mapToDomain(FavoriteEntity e) {
        Favorite f = new Favorite();
        f.setFavoriteId(e.getFavoriteId());
        f.setUserId(e.getUserId());
        f.setTargetId(e.getTargetId());
        f.setTargetType(Favorite.TargetType.fromString(e.getTargetType()));
        f.setSynced(e.isSynced());
        f.setCreatedAt(e.getCreatedAt());
        return f;
    }

    // ================= MAIN THREAD HELPER =================

    private <T> void postResult(Callback<T> callback, T data) {
        mainHandler.post(() -> {
            if (callback != null) callback.onResult(data);
        });
    }

    // ================= CALLBACK =================

    public interface Callback<T> {
        void onResult(T result);
    }
}