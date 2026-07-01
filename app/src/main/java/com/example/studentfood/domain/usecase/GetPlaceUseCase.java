package com.example.studentfood.domain.usecase;

import com.example.studentfood.domain.model.Place;
import com.example.studentfood.domain.repository.PlaceRepository;

import io.reactivex.rxjava3.core.Single;

public class GetPlaceUseCase {
    private final PlaceRepository placeRepository;

    public GetPlaceUseCase(PlaceRepository placeRepository) {
        this.placeRepository = placeRepository;
    }

    public Single<Place> execute(String placeId) {
        return placeRepository.getById(placeId);
    }
}
