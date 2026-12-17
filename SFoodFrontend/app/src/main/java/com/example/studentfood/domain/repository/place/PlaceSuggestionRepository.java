package com.example.studentfood.domain.repository.place;

import com.example.studentfood.domain.model.place.PlaceSuggestion;

import java.util.List;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

public interface PlaceSuggestionRepository {
    Completable insert(PlaceSuggestion suggestion);
    Completable update(PlaceSuggestion suggestion);
    Single<PlaceSuggestion> getById(long suggestionId);
    Single<List<PlaceSuggestion>> getByUser(String userId);
    Single<List<PlaceSuggestion>> getByStatus(PlaceSuggestion.SuggestionStatus status);
    Single<List<PlaceSuggestion>> getPending();
    Single<Integer> countPending();
    Completable review(long suggestionId, PlaceSuggestion.SuggestionStatus status, String reviewerId, String note);
    Completable reviewByPlaceId(String remotePlaceId, long localSuggestionId, PlaceSuggestion.SuggestionStatus status, String reviewerId, String note);
    Completable deleteById(long suggestionId);
}
