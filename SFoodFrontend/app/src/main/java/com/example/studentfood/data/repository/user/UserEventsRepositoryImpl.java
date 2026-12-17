package com.example.studentfood.data.repository.user;

import com.example.studentfood.core.common.AppSchedulers;
import com.example.studentfood.data.remote.datasource.InteractionRemoteDataSource;
import com.example.studentfood.domain.model.place.Place;
import com.example.studentfood.domain.repository.user.UserEventsRepository;

import java.util.List;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Completable;

@Singleton
public class UserEventsRepositoryImpl implements UserEventsRepository {

    private final InteractionRemoteDataSource interactionRemoteDataSource;

    @Inject
    public UserEventsRepositoryImpl(InteractionRemoteDataSource interactionRemoteDataSource) {
        this.interactionRemoteDataSource = interactionRemoteDataSource;
    }

    @Override
    public Completable trackAction(String userId, String placeId, int actionType) {
        String typeStr;
        switch (actionType) {
            case 1:
                typeStr = "VIEW";
                break;
            case 2:
                typeStr = "LIKE";
                break;
            case 3:
                typeStr = "SAVE";
                break;
            default:
                typeStr = "VIEW";
                break;
        }
        return interactionRemoteDataSource.recordInteraction(userId, placeId, "PLACE", typeStr)
                .onErrorComplete()
                .subscribeOn(AppSchedulers.io());
    }

    @Override
    public void checkIsFavorited(String userId, String placeId, EventCallback<Boolean> cb) {

    }

    @Override
    public void getRecentHistory(String userId, EventCallback<List<Place>> cb) {

    }
}
