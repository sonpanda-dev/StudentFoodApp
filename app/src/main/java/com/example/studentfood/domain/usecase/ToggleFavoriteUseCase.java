package com.example.studentfood.domain.usecase;

import com.example.studentfood.domain.repository.FavoriteRepository;
import io.reactivex.rxjava3.core.Single;

public class ToggleFavoriteUseCase {
    private final FavoriteRepository repository;

    public ToggleFavoriteUseCase(FavoriteRepository repository) {
        this.repository = repository;
    }

    public Single<Boolean> execute(String userId, String targetId, String targetType) {
        return repository.toggleFavorite(userId, targetId, targetType);
    }
}
