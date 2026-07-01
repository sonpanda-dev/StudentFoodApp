package com.example.studentfood.domain.repository;

import com.example.studentfood.domain.model.Place;

import java.util.List;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

public interface PlaceRepository {
    Single<List<Place>> getAll();

    Single<List<Place>> getActive();

    Single<List<Place>> getActiveByType(String placeType);

    Single<List<Place>> search(String keyword);

    Single<Place> getById(String id);
    Completable savePlace(Place place);
    Completable deletePlace(String id);
}
