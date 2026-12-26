package com.example.studentfood.data.repository.place;

import com.example.studentfood.data.remote.datasource.PlaceHighlightRemoteDataSource;
import com.example.studentfood.domain.model.place.PlaceHighlight;
import com.example.studentfood.domain.repository.place.PlaceHighlightRepository;

import java.util.List;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;

@Singleton
public class PlaceHighlightRepositoryImpl implements PlaceHighlightRepository {

    private final PlaceHighlightRemoteDataSource remoteDataSource;

    @Inject
    public PlaceHighlightRepositoryImpl(PlaceHighlightRemoteDataSource remoteDataSource) {
        this.remoteDataSource = remoteDataSource;
    }

    @Override
    public Single<List<PlaceHighlight>> getByPlace(String placeId) {
        return remoteDataSource.getHighlights(placeId)
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Single<String> add(PlaceHighlight highlight) {
        return remoteDataSource.createHighlight(highlight)
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Completable update(PlaceHighlight highlight) {
        return remoteDataSource.updateHighlight(highlight)
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Completable delete(String id) {
        return remoteDataSource.deleteHighlight(id)
                .subscribeOn(Schedulers.io());
    }
}
