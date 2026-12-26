package com.example.studentfood.domain.repository.place;

import com.example.studentfood.domain.model.place.PlaceHighlight;

import java.util.List;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

public interface PlaceHighlightRepository {

    Single<List<PlaceHighlight>> getByPlace(String placeId);

    Single<String> add(PlaceHighlight highlight);

    Completable update(PlaceHighlight highlight);

    Completable delete(String id);
}
