package com.example.studentfood.data.repository.common;

import android.util.Log;

import com.example.studentfood.core.common.AppSchedulers;
import com.example.studentfood.data.remote.api.FavoriteApiService;
import com.example.studentfood.data.remote.datasource.RestaurantRemoteDataSource;
import com.example.studentfood.domain.model.common.Favorite;
import com.example.studentfood.domain.repository.common.FavoriteRepository;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

@Singleton
public class FavoriteRepositoryImpl implements FavoriteRepository {

    private static final String TAG = "FavoriteRepoImpl";

    private final RestaurantRemoteDataSource restaurantRemoteDataSource;
    private final FavoriteApiService favoriteApiService;
    private final ConcurrentHashMap<String, Favorite> cache = new ConcurrentHashMap<>();

    @Inject
    public FavoriteRepositoryImpl(
            RestaurantRemoteDataSource restaurantRemoteDataSource,
            FavoriteApiService favoriteApiService
    ) {
        this.restaurantRemoteDataSource = restaurantRemoteDataSource;
        this.favoriteApiService = favoriteApiService;
    }

    @Override
    public Single<Boolean> isFavorited(String userId, String targetId, String targetType) {
        String safeType = normalizeType(targetType);
        return favoriteApiService.checkFavorite(targetId, safeType)
                .subscribeOn(AppSchedulers.io())
                .map(res -> {
                    if (res != null && res.isSuccess() && res.getData() != null) {
                        boolean fav = Boolean.TRUE.equals(res.getData());
                        updateCacheEntry(userId, targetId, safeType, fav);
                        return fav;
                    }
                    return isFavoritedSync(userId, targetId, safeType);
                })
                .onErrorReturnItem(isFavoritedSync(userId, targetId, safeType));
    }

    @Override
    public Single<Boolean> toggleFavorite(String userId, String targetId, String targetType) {
        String safeType = normalizeType(targetType);
        return Single.fromCallable(() -> isFavoritedSync(userId, targetId, safeType))
                .subscribeOn(AppSchedulers.io())
                .flatMap(isFav -> {
                    boolean nextState = !isFav;
                    updateCacheEntry(userId, targetId, safeType, nextState);

                    Map<String, String> body = new HashMap<>();
                    body.put("targetId", targetId);
                    body.put("targetType", safeType);

                    return favoriteApiService.toggleFavorite(body)
                            .map(res -> {
                                boolean serverState = nextState;
                                if (res != null && res.isSuccess() && res.getData() != null
                                        && res.getData().get("isFavorited") instanceof Boolean) {
                                    serverState = (Boolean) res.getData().get("isFavorited");
                                }
                                updateCacheEntry(userId, targetId, safeType, serverState);
                                return serverState;
                            })
                            .onErrorReturn(err -> {
                                Log.w(TAG, "toggleFavorite API fallback to local state: " + err.getMessage());
                                return nextState;
                            });
                });
    }

    @Override
    public Single<List<Favorite>> getFavoritesByUserId(String userId) {
        return favoriteApiService.getMyFavorites(null, 0, 100)
                .subscribeOn(AppSchedulers.io())
                .map(res -> {
                    if (res != null && res.isSuccess() && res.getData() != null && res.getData().getContent() != null) {
                        List<Favorite> remoteList = mapRemoteList(userId, null, res.getData().getContent());
                        replaceUserCache(userId, null, remoteList);
                        return remoteList;
                    }
                    return getCachedByUser(userId, null);
                })
                .onErrorReturn(err -> {
                    Log.w(TAG, "getFavoritesByUserId fallback to cache: " + err.getMessage());
                    return getCachedByUser(userId, null);
                });
    }

    @Override
    public Single<List<Favorite>> getFavoritesByType(String userId, String targetType) {
        String safeType = normalizeType(targetType);
        return favoriteApiService.getMyFavorites(safeType, 0, 50)
                .subscribeOn(AppSchedulers.io())
                .map(res -> {
                    if (res != null && res.isSuccess() && res.getData() != null && res.getData().getContent() != null) {
                        List<Favorite> remoteList = mapRemoteList(userId, safeType, res.getData().getContent());
                        replaceUserCache(userId, safeType, remoteList);
                        return remoteList;
                    }
                    return getCachedByUser(userId, safeType);
                })
                .onErrorReturn(err -> {
                    Log.w(TAG, "getFavoritesByType fallback to cache: " + err.getMessage());
                    return getCachedByUser(userId, safeType);
                });
    }

    @Override
    public Completable removeFavorite(String favoriteId) {
        return Completable.defer(() -> {
            if (favoriteId == null || favoriteId.trim().isEmpty()) {
                return Completable.complete();
            }
            Favorite removed = cache.remove(favoriteId);
            if (removed != null && removed.getTargetId() != null) {
                String safeType = normalizeType(removed.getTargetTypeString());
                Map<String, String> body = new HashMap<>();
                body.put("targetId", removed.getTargetId());
                body.put("targetType", safeType);
                return favoriteApiService.toggleFavorite(body)
                        .ignoreElement()
                        .onErrorComplete();
            }
            return Completable.complete();
        }).subscribeOn(AppSchedulers.io());
    }

    @Override
    public void insert(Favorite favorite) {
        if (favorite == null) return;
        String safeType = normalizeType(favorite.getTargetTypeString());
        String favId = favorite.getFavoriteId();
        if (favId == null || favId.trim().isEmpty()) {
            favId = favoriteId(favorite.getUserId(), favorite.getTargetId(), safeType);
            favorite.setFavoriteId(favId);
        }
        cache.put(favId, favorite);
    }

    @Override
    public void deleteToggle(String userId, String targetId, String targetType) {
        String safeType = normalizeType(targetType);
        cache.remove(favoriteId(userId, targetId, safeType));
        if (targetType != null) {
            cache.remove(favoriteId(userId, targetId, targetType));
        }
    }

    @Override
    public boolean isFavoritedSync(String userId, String targetId, String targetType) {
        String safeType = normalizeType(targetType);
        if (cache.containsKey(favoriteId(userId, targetId, safeType))) {
            return true;
        }
        return targetType != null && cache.containsKey(favoriteId(userId, targetId, targetType));
    }

    private void updateCacheEntry(String userId, String targetId, String safeType, boolean favorited) {
        String favId = favoriteId(userId, targetId, safeType);
        if (favorited) {
            cache.put(favId, createDomainFavorite(userId, targetId, safeType, favId, System.currentTimeMillis()));
        } else {
            cache.remove(favId);
        }
    }

    private List<Favorite> mapRemoteList(String userId, String fallbackType, List<Map<String, Object>> content) {
        List<Favorite> remoteList = new ArrayList<>();
        for (Map<String, Object> m : content) {
            if (m == null || m.get("targetId") == null) continue;
            String tid = String.valueOf(m.get("targetId"));
            String tt = m.get("targetType") != null
                    ? normalizeType(String.valueOf(m.get("targetType")))
                    : normalizeType(fallbackType);
            String fid = favoriteId(userId, tid, tt);
            long createdAt = parseCreatedAt(m.get("createdAt"));
            remoteList.add(createDomainFavorite(userId, tid, tt, fid, createdAt));
        }
        return remoteList;
    }

    private void replaceUserCache(String userId, String filterType, List<Favorite> freshItems) {
        for (Map.Entry<String, Favorite> entry : cache.entrySet()) {
            Favorite fav = entry.getValue();
            if (fav == null) continue;
            boolean sameUser = userId == null || userId.equals(fav.getUserId());
            boolean sameType = filterType == null || filterType.equalsIgnoreCase(fav.getTargetTypeString());
            if (sameUser && sameType) {
                cache.remove(entry.getKey());
            }
        }
        for (Favorite fav : freshItems) {
            if (fav != null && fav.getFavoriteId() != null) {
                cache.put(fav.getFavoriteId(), fav);
            }
        }
    }

    private List<Favorite> getCachedByUser(String userId, String filterType) {
        List<Favorite> list = new ArrayList<>();
        for (Favorite fav : cache.values()) {
            if (fav == null) continue;
            if (userId != null && !userId.equals(fav.getUserId())) continue;
            if (filterType != null && !filterType.equalsIgnoreCase(fav.getTargetTypeString())) continue;
            list.add(fav);
        }
        list.sort(Comparator.comparingLong(Favorite::getCreatedAt).reversed());
        return list;
    }

    private long parseCreatedAt(Object raw) {
        if (raw instanceof Number) {
            return ((Number) raw).longValue();
        }
        if (raw != null) {
            try {
                return Instant.parse(String.valueOf(raw)).toEpochMilli();
            } catch (Exception ignored) {
                try {
                    return Long.parseLong(String.valueOf(raw));
                } catch (Exception ignored2) {
                    return System.currentTimeMillis();
                }
            }
        }
        return System.currentTimeMillis();
    }

    private String normalizeType(String targetType) {
        return (targetType != null && !targetType.trim().isEmpty())
                ? targetType.trim().toUpperCase(Locale.ROOT)
                : "PLACE";
    }

    private String favoriteId(String userId, String targetId, String targetType) {
        return userId + "_" + targetId + "_" + targetType;
    }

    private Favorite createDomainFavorite(
            String userId,
            String targetId,
            String targetType,
            String favoriteId,
            long createdAt
    ) {
        Favorite domain = new Favorite();
        domain.setFavoriteId(favoriteId);
        domain.setUserId(userId);
        domain.setTargetId(targetId);
        domain.setTargetType(Favorite.TargetType.fromString(targetType));
        domain.setCreatedAt(createdAt);
        return domain;
    }
}
