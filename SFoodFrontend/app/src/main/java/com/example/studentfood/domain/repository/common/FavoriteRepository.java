package com.example.studentfood.domain.repository.common;

import com.example.studentfood.domain.model.common.Favorite;
import java.util.List;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

public interface FavoriteRepository {
    Single<Boolean> isFavorited(String userId, String targetId, String targetType);
    Single<Boolean> toggleFavorite(String userId, String targetId, String targetType);
    Single<List<Favorite>> getFavoritesByUserId(String userId);
    Single<List<Favorite>> getFavoritesByType(String userId, String targetType);
    Completable removeFavorite(String favoriteId);
    
    // Bridge methods for legacy ViewModel code
    void insert(Favorite favorite);
    void deleteToggle(String userId, String targetId, String targetType);
    boolean isFavoritedSync(String userId, String targetId, String targetType);
}
