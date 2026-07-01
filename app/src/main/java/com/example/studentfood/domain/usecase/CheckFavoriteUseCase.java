package com.example.studentfood.domain.usecase;

import com.example.studentfood.domain.repository.FavoriteRepository;
import io.reactivex.rxjava3.core.Single;

public class CheckFavoriteUseCase {
    private final FavoriteRepository repository;

    public CheckFavoriteUseCase(FavoriteRepository repository) {
        this.repository = repository;
    }

    public Single<Boolean> execute(String userId, String targetId, String targetType) {
        return repository.isFavorited(userId, targetId, targetType);
    }
}
