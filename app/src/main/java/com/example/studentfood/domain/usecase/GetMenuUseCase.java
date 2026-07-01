package com.example.studentfood.domain.usecase;

import com.example.studentfood.domain.model.MenuItem;
import com.example.studentfood.domain.model.Place;
import com.example.studentfood.domain.repository.PlaceDetailRepository;

import java.util.List;
import java.util.Map;

import io.reactivex.rxjava3.core.Single;

public class GetMenuUseCase {
    private final PlaceDetailRepository repository;

    public GetMenuUseCase(PlaceDetailRepository repository) {
        this.repository = repository;
    }

    public Single<Map<String, List<MenuItem>>> execute(String placeId, Place.PlaceType type) {
        return repository.getMenuGrouped(placeId, type);
    }
}
