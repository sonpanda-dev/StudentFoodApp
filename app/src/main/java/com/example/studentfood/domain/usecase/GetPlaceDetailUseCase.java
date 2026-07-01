package com.example.studentfood.domain.usecase;

import com.example.studentfood.domain.model.Place;
import com.example.studentfood.domain.repository.PlaceDetailRepository;
import io.reactivex.rxjava3.core.Single;

public class GetPlaceDetailUseCase {
    private final PlaceDetailRepository repository;

    public GetPlaceDetailUseCase(PlaceDetailRepository repository) {
        this.repository = repository;
    }

    public Single<Place> execute(String placeId) {
        return repository.getPlaceDetail(placeId);
    }
}
