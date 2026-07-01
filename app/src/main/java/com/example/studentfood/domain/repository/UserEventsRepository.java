package com.example.studentfood.domain.repository;

import io.reactivex.rxjava3.core.Completable;

public interface UserEventsRepository {
    Completable trackAction(String userId, String placeId, int actionType);
}
