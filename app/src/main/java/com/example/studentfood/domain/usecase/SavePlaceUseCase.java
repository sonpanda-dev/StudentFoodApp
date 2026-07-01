package com.example.studentfood.domain.usecase;

import com.example.studentfood.domain.model.Place;
import com.example.studentfood.domain.repository.PlaceRepository;

import io.reactivex.rxjava3.core.Completable;

public class SavePlaceUseCase {
    private final PlaceRepository placeRepository;

    public SavePlaceUseCase(PlaceRepository placeRepository) {
        this.placeRepository = placeRepository;
    }

    public Completable execute(Place place) {
        return placeRepository.savePlace(place);
    }
}
