package com.example.studentfood.domain.repository.user;

import com.example.studentfood.domain.model.place.Place;
import java.util.List;

import io.reactivex.rxjava3.core.Completable;

public interface UserEventsRepository {
    Completable trackAction(String userId, String placeId, int actionType);
    void checkIsFavorited(String userId, String placeId, EventCallback<Boolean> cb);
    void getRecentHistory(String userId, EventCallback<List<Place>> cb);

    interface EventCallback<T> {
        void onSuccess(T result);
        void onError(String msg);
    }
}
