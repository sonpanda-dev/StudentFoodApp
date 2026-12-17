package com.example.studentfood.data.repository.common;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.example.studentfood.core.common.AppSchedulers;
import com.example.studentfood.data.remote.api.SearchHistoryApiService;
import com.example.studentfood.domain.model.common.SearchHistory;
import com.example.studentfood.domain.model.place.Category;
import com.example.studentfood.domain.repository.common.AppStateRepository;
import com.example.studentfood.domain.repository.common.SearchHistoryRepository;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import javax.inject.Inject;
import javax.inject.Singleton;

import dagger.hilt.android.qualifiers.ApplicationContext;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

@Singleton
public class SearchHistoryRepositoryImpl implements SearchHistoryRepository {

    private static final String TAG = "SearchHistoryRepoImpl";
    private static final String PREFS_NAME = "student_food_search_history_prefs";
    private static final String KEY_SEARCH_HISTORY = "search_history_json";
    private static final int MAX_LOCAL_ITEMS = 100;

    private final SearchHistoryApiService searchHistoryApiService;
    private final AppStateRepository appStateRepository;
    private final SharedPreferences sharedPreferences;
    private final Gson gson;
    private final Object lock = new Object();
    private final List<SearchHistory> localHistory = new ArrayList<>();

    @Inject
    public SearchHistoryRepositoryImpl(
            SearchHistoryApiService searchHistoryApiService,
            AppStateRepository appStateRepository,
            @ApplicationContext Context context,
            Gson gson
    ) {
        this.searchHistoryApiService = searchHistoryApiService;
        this.appStateRepository = appStateRepository;
        this.sharedPreferences = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        this.gson = gson;
        loadFromPrefs();
    }

    // ==========================
    // INSERT
    // ==========================

    @Override
    public Completable insert(SearchHistory searchHistory) {
        Completable local = Completable.fromAction(() -> {
            if (searchHistory == null) return;
            synchronized (lock) {
                upsertLocked(searchHistory);
                persistToPrefsLocked();
            }
        });
        if (searchHistory == null || !appStateRepository.isLoggedIn() || searchHistory.getQueryText() == null) {
            return local.subscribeOn(AppSchedulers.io());
        }
        Map<String, String> body = new HashMap<>();
        body.put("keyword", searchHistory.getQueryText());
        if (searchHistory.getRefId() != null) {
            body.put("placeId", searchHistory.getRefId());
        }
        return local.andThen(searchHistoryApiService.saveSearch(body).ignoreElement().onErrorComplete())
                .subscribeOn(AppSchedulers.io());
    }

    @Override
    public Completable insertAll(List<SearchHistory> searchHistories) {
        return Completable.fromAction(() -> {
            if (searchHistories == null || searchHistories.isEmpty()) return;
            synchronized (lock) {
                for (SearchHistory history : searchHistories) {
                    if (history != null) {
                        upsertLocked(history);
                    }
                }
                persistToPrefsLocked();
            }
        }).subscribeOn(AppSchedulers.io());
    }

    // ==========================
    // UPDATE
    // ==========================

    @Override
    public Completable update(SearchHistory searchHistory) {
        return Completable.fromAction(() -> {
            if (searchHistory == null) return;
            synchronized (lock) {
                upsertLocked(searchHistory);
                persistToPrefsLocked();
            }
        }).subscribeOn(AppSchedulers.io());
    }

    // ==========================
    // DELETE
    // ==========================

    @Override
    public Completable delete(SearchHistory searchHistory) {
        if (searchHistory == null) {
            return Completable.complete();
        }
        return deleteById(searchHistory.getSearchId());
    }

    @Override
    public Completable deleteById(String searchId) {
        Completable local = Completable.fromAction(() -> {
            if (searchId == null || searchId.trim().isEmpty()) return;
            synchronized (lock) {
                Iterator<SearchHistory> it = localHistory.iterator();
                boolean changed = false;
                while (it.hasNext()) {
                    SearchHistory item = it.next();
                    if (item != null && searchId.equals(item.getSearchId())) {
                        it.remove();
                        changed = true;
                    }
                }
                if (changed) {
                    persistToPrefsLocked();
                }
            }
        });

        if (!appStateRepository.isLoggedIn() || searchId == null) {
            return local.subscribeOn(AppSchedulers.io());
        }
        try {
            long remoteId = Long.parseLong(searchId.trim());
            return local.andThen(searchHistoryApiService.deleteSearchItem(remoteId).onErrorComplete())
                    .subscribeOn(AppSchedulers.io());
        } catch (NumberFormatException ignored) {
            return local.subscribeOn(AppSchedulers.io());
        }
    }

    @Override
    public Completable clearUserSearchHistory(String userId) {
        Completable local = Completable.fromAction(() -> {
            synchronized (lock) {
                Iterator<SearchHistory> it = localHistory.iterator();
                boolean changed = false;
                while (it.hasNext()) {
                    SearchHistory item = it.next();
                    if (item != null && matchesUser(item, userId)) {
                        it.remove();
                        changed = true;
                    }
                }
                if (changed) {
                    persistToPrefsLocked();
                }
            }
        });
        if (!appStateRepository.isLoggedIn()) {
            return local.subscribeOn(AppSchedulers.io());
        }
        return local.andThen(searchHistoryApiService.clearAll().onErrorComplete())
                .subscribeOn(AppSchedulers.io());
    }

    // ==========================
    // GET BY ID
    // ==========================

    @Override
    public SearchHistory getById(String searchId) {
        if (searchId == null) return null;
        synchronized (lock) {
            for (SearchHistory item : localHistory) {
                if (item != null && searchId.equals(item.getSearchId())) {
                    return item;
                }
            }
        }
        return null;
    }

    // ==========================
    // USER HISTORY
    // ==========================

    @Override
    public Single<List<SearchHistory>> getByUserId(String userId) {
        return Single.fromCallable(() -> getLocalByUser(userId, Integer.MAX_VALUE))
                .subscribeOn(AppSchedulers.io());
    }

    // ==========================
    // RECENT SEARCHES
    // ==========================

    @Override
    public Single<List<SearchHistory>> getRecentSearches(String userId, int limit) {
        if (!appStateRepository.isLoggedIn()) {
            return Single.fromCallable(() -> getLocalByUser(userId, limit))
                    .subscribeOn(AppSchedulers.io());
        }
        return searchHistoryApiService.getRecentSearches(limit)
                .subscribeOn(AppSchedulers.io())
                .map(res -> {
                    if (res != null && res.isSuccess() && res.getData() != null && !res.getData().isEmpty()) {
                        List<SearchHistory> remoteList = new ArrayList<>();
                        for (Map<String, Object> m : res.getData()) {
                            if (m == null) continue;
                            SearchHistory sh = new SearchHistory();
                            sh.setSearchId(m.get("historyId") != null
                                    ? String.valueOf(m.get("historyId"))
                                    : UUID.randomUUID().toString());
                            sh.setUserId(userId);
                            sh.setQueryText(m.get("keyword") != null ? String.valueOf(m.get("keyword")) : "");
                            if (m.get("placeId") != null) {
                                sh.setRefId(String.valueOf(m.get("placeId")));
                                sh.setRefType(SearchHistory.RefType.PLACE);
                            } else {
                                sh.setRefType(SearchHistory.RefType.UNKNOWN);
                            }
                            sh.setCreatedAt(parseTimestamp(m.get("createdAt")));
                            remoteList.add(sh);
                        }
                        synchronized (lock) {
                            for (SearchHistory sh : remoteList) {
                                upsertLocked(sh);
                            }
                            persistToPrefsLocked();
                        }
                        return remoteList;
                    }
                    throw new RuntimeException("Fallback local searches");
                })
                .onErrorResumeNext(err -> Single.fromCallable(() -> getLocalByUser(userId, limit))
                        .subscribeOn(AppSchedulers.io()));
    }

    // ==========================
    // REF TYPE
    // ==========================

    @Override
    public Single<List<SearchHistory>> getByRefType(String userId, SearchHistory.RefType refType) {
        return Single.fromCallable(() -> {
            List<SearchHistory> result = new ArrayList<>();
            synchronized (lock) {
                for (SearchHistory item : localHistory) {
                    if (item != null && matchesUser(item, userId) && item.getRefType() == refType) {
                        result.add(item);
                    }
                }
            }
            result.sort(Comparator.comparingLong(SearchHistory::getCreatedAt).reversed());
            return result;
        }).subscribeOn(AppSchedulers.io());
    }

    // ==========================
    // SEARCH TYPE
    // ==========================

    @Override
    public Single<List<SearchHistory>> getBySearchType(String userId, String searchType) {
        return Single.fromCallable(() -> {
            List<SearchHistory> result = new ArrayList<>();
            synchronized (lock) {
                for (SearchHistory item : localHistory) {
                    if (item != null && matchesUser(item, userId)
                            && searchType != null && searchType.equalsIgnoreCase(item.getSearchType())) {
                        result.add(item);
                    }
                }
            }
            result.sort(Comparator.comparingLong(SearchHistory::getCreatedAt).reversed());
            return result;
        }).subscribeOn(AppSchedulers.io());
    }

    // ==========================
    // SEARCH KEYWORD
    // ==========================

    @Override
    public Single<List<SearchHistory>> searchByKeyword(String keyword) {
        return Single.fromCallable(() -> {
            List<SearchHistory> result = new ArrayList<>();
            String query = keyword != null ? keyword.trim().toLowerCase(Locale.ROOT) : "";
            synchronized (lock) {
                for (SearchHistory item : localHistory) {
                    if (item != null && item.getQueryText() != null
                            && item.getQueryText().toLowerCase(Locale.ROOT).contains(query)) {
                        result.add(item);
                    }
                }
            }
            result.sort(Comparator.comparingLong(SearchHistory::getCreatedAt).reversed());
            return result;
        }).subscribeOn(AppSchedulers.io());
    }

    // ==========================
    // AUTOCOMPLETE
    // ==========================

    @Override
    public Single<List<String>> getSearchSuggestions(String prefix) {
        return Single.fromCallable(() -> {
            String query = prefix != null ? prefix.trim().toLowerCase(Locale.ROOT) : "";
            List<SearchHistory> snapshot;
            synchronized (lock) {
                snapshot = new ArrayList<>(localHistory);
            }
            snapshot.sort(Comparator.comparingLong(SearchHistory::getCreatedAt).reversed());
            Set<String> suggestions = new LinkedHashSet<>();
            for (SearchHistory item : snapshot) {
                if (item != null && item.getQueryText() != null) {
                    String text = item.getQueryText().trim();
                    if (!text.isEmpty() && text.toLowerCase(Locale.ROOT).contains(query)) {
                        suggestions.add(text);
                    }
                }
            }
            return (List<String>) new ArrayList<>(suggestions);
        }).subscribeOn(AppSchedulers.io());
    }

    // ==========================
    // EXISTS
    // ==========================

    @Override
    public boolean exists(String userId, String query) {
        if (query == null) return false;
        String normalized = query.trim();
        synchronized (lock) {
            for (SearchHistory item : localHistory) {
                if (item != null && matchesUser(item, userId)
                        && item.getQueryText() != null
                        && item.getQueryText().trim().equalsIgnoreCase(normalized)) {
                    return true;
                }
            }
        }
        return false;
    }

    // ==========================
    // COUNT
    // ==========================

    @Override
    public Single<Integer> countByUserId(String userId) {
        return Single.fromCallable(() -> getLocalByUser(userId, Integer.MAX_VALUE).size())
                .subscribeOn(AppSchedulers.io());
    }

    // ==========================
    // LAST SEARCH
    // ==========================

    @Override
    public SearchHistory getLastSearch(String userId) {
        List<SearchHistory> userSearches = getLocalByUser(userId, 1);
        return userSearches.isEmpty() ? null : userSearches.get(0);
    }

    @Override
    public Completable saveSearchHistory(SearchHistory history) {
        return insert(history);
    }

    @Override
    public Completable deleteHistoryById(int id) {
        return deleteById(String.valueOf(id));
    }

    @Override
    public Completable clearAllHistory(String userId) {
        return clearUserSearchHistory(userId);
    }

    @Override
    public Single<List<Category>> getAllCategories() {
        return Single.just(new ArrayList<>());
    }

    private List<SearchHistory> getLocalByUser(String userId, int limit) {
        List<SearchHistory> result = new ArrayList<>();
        synchronized (lock) {
            for (SearchHistory item : localHistory) {
                if (item != null && matchesUser(item, userId)) {
                    result.add(item);
                }
            }
        }
        result.sort(Comparator.comparingLong(SearchHistory::getCreatedAt).reversed());
        if (limit > 0 && result.size() > limit) {
            return new ArrayList<>(result.subList(0, limit));
        }
        return result;
    }

    private boolean matchesUser(SearchHistory item, String userId) {
        if (userId == null || userId.trim().isEmpty()) return true;
        return userId.equals(item.getUserId());
    }

    private void upsertLocked(SearchHistory history) {
        if (history.getSearchId() == null || history.getSearchId().trim().isEmpty()) {
            history.setSearchId(UUID.randomUUID().toString());
        }
        if (history.getCreatedAt() <= 0) {
            history.setCreatedAt(System.currentTimeMillis());
        }
        Iterator<SearchHistory> it = localHistory.iterator();
        while (it.hasNext()) {
            SearchHistory existing = it.next();
            if (existing == null) {
                it.remove();
                continue;
            }
            boolean sameId = history.getSearchId().equals(existing.getSearchId());
            boolean sameUserAndQuery = history.getQueryText() != null
                    && existing.getQueryText() != null
                    && history.getQueryText().trim().equalsIgnoreCase(existing.getQueryText().trim())
                    && matchesSameUserId(history.getUserId(), existing.getUserId());
            if (sameId || sameUserAndQuery) {
                it.remove();
            }
        }
        localHistory.add(0, history);
        localHistory.sort(Comparator.comparingLong(SearchHistory::getCreatedAt).reversed());
        while (localHistory.size() > MAX_LOCAL_ITEMS) {
            localHistory.remove(localHistory.size() - 1);
        }
    }

    private boolean matchesSameUserId(String u1, String u2) {
        if (u1 == null && u2 == null) return true;
        return u1 != null && u1.equals(u2);
    }

    private long parseTimestamp(Object raw) {
        if (raw instanceof Number) {
            return ((Number) raw).longValue();
        }
        if (raw != null) {
            try {
                return Instant.parse(String.valueOf(raw)).toEpochMilli();
            } catch (Exception ignored) {
                try {
                    return Long.parseLong(String.valueOf(raw));
                } catch (Exception ignored2) {
                    return System.currentTimeMillis();
                }
            }
        }
        return System.currentTimeMillis();
    }

    private void loadFromPrefs() {
        synchronized (lock) {
            try {
                String json = sharedPreferences.getString(KEY_SEARCH_HISTORY, null);
                if (json != null && !json.trim().isEmpty()) {
                    Type listType = new TypeToken<List<SearchHistory>>() {}.getType();
                    List<SearchHistory> loaded = gson.fromJson(json, listType);
                    if (loaded != null) {
                        localHistory.clear();
                        for (SearchHistory item : loaded) {
                            if (item != null) {
                                localHistory.add(item);
                            }
                        }
                    }
                }
            } catch (Exception e) {
                Log.w(TAG, "Failed to load search history from SharedPreferences", e);
            }
        }
    }

    private void persistToPrefsLocked() {
        try {
            sharedPreferences.edit()
                    .putString(KEY_SEARCH_HISTORY, gson.toJson(localHistory))
                    .apply();
        } catch (Exception e) {
            Log.w(TAG, "Failed to persist search history to SharedPreferences", e);
        }
    }
}
