package com.example.studentfood.domain.repository.common;

import com.example.studentfood.domain.model.place.Category;
import com.example.studentfood.domain.model.common.SearchHistory;

import java.util.List;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

public interface SearchHistoryRepository {
    Completable insert(SearchHistory searchHistory);
    Completable insertAll(List<SearchHistory> searchHistories);
    Completable update(SearchHistory searchHistory);
    Completable delete(SearchHistory searchHistory);
    Completable deleteById(String searchId);
    Completable clearUserSearchHistory(String userId);
    SearchHistory getById(String searchId);
    Single<List<SearchHistory>> getByUserId(String userId);
    Single<List<SearchHistory>> getRecentSearches(String userId, int limit);
    Single<List<SearchHistory>> getByRefType(String userId, SearchHistory.RefType refType);
    Single<List<SearchHistory>> getBySearchType(String userId, String searchType);
    Single<List<SearchHistory>> searchByKeyword(String keyword);
    Single<List<String>> getSearchSuggestions(String prefix);
    boolean exists(String userId, String query);
    Single<Integer> countByUserId(String userId);
    SearchHistory getLastSearch(String userId);
    Completable saveSearchHistory(SearchHistory history);
    Completable deleteHistoryById(int id);
    Completable clearAllHistory(String userId);
    Single<List<Category>> getAllCategories();
}
