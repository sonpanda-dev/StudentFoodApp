package com.example.studentfood.domain.usecase;

import com.example.studentfood.domain.model.Favorite;
import com.example.studentfood.domain.repository.FavoriteRepository;
import java.util.List;
import io.reactivex.rxjava3.core.Single;

public class GetFavoritesUseCase {
    private final FavoriteRepository repository;

    public GetFavoritesUseCase(FavoriteRepository repository) {
        this.repository = repository;
    }

    public Single<List<Favorite>> execute(String userId) {
        return repository.getFavoritesByUserId(userId);
    }
}
