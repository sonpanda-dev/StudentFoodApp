package com.example.studentfood.domain.usecase;

import com.example.studentfood.domain.repository.PlaceDetailRepository;
import io.reactivex.rxjava3.core.Single;

public class GetRatingStatsUseCase {
    private final PlaceDetailRepository repository;

    public GetRatingStatsUseCase(PlaceDetailRepository repository) {
        this.repository = repository;
    }

    public Single<float[]> execute(String placeId) {
        return repository.getRatingStats(placeId);
    }
}
