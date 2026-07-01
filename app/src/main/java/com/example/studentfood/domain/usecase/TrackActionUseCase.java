package com.example.studentfood.domain.usecase;

import com.example.studentfood.domain.repository.UserEventsRepository;
import io.reactivex.rxjava3.core.Completable;

public class TrackActionUseCase {
    private final UserEventsRepository repository;

    public TrackActionUseCase(UserEventsRepository repository) {
        this.repository = repository;
    }

    public Completable execute(String userId, String placeId, int actionType) {
        return repository.trackAction(userId, placeId, actionType);
    }
}
