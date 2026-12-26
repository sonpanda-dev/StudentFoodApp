package com.example.studentfood.data.repository.place;

import com.example.studentfood.data.remote.datasource.PlaceModerationRemoteDataSource;
import com.example.studentfood.domain.model.place.PlaceSuggestion;
import com.example.studentfood.domain.repository.place.PlaceSuggestionRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;

@Singleton
public class PlaceSuggestionRepositoryImpl implements PlaceSuggestionRepository {

    private final PlaceModerationRemoteDataSource moderationRemoteDataSource;
    private final ConcurrentHashMap<Long, PlaceSuggestion> suggestionCache = new ConcurrentHashMap<>();
    private final AtomicLong localIdGenerator = new AtomicLong(1L);

    @Inject
    public PlaceSuggestionRepositoryImpl(PlaceModerationRemoteDataSource moderationRemoteDataSource) {
        this.moderationRemoteDataSource = moderationRemoteDataSource;
    }

    @Override
    public Completable insert(PlaceSuggestion suggestion) {
        if (suggestion == null) return Completable.complete();

        Map<String, Object> req = new HashMap<>();
        req.put("placeName", suggestion.getPlaceName() != null ? suggestion.getPlaceName() : suggestion.getName());
        req.put("address", suggestion.address);
        req.put("latitude", suggestion.latitude);
        req.put("longitude", suggestion.longitude);
        req.put("description", suggestion.description);
        req.put("phone", suggestion.phone);
        req.put("priceRange", suggestion.priceRange);
        req.put("photoUrl", suggestion.getPhotoUrl());

        return moderationRemoteDataSource.submitSuggestion(req)
                .doOnSuccess(respMap -> {
                    PlaceSuggestion parsed = fromBackendMap(respMap);
                    cacheSuggestionSync(parsed != null ? parsed : suggestion);
                })
                .ignoreElement()
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Completable update(PlaceSuggestion suggestion) {
        if (suggestion == null) return Completable.complete();
        return Completable.fromAction(() -> cacheSuggestionSync(suggestion))
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Single<PlaceSuggestion> getById(long suggestionId) {
        return Single.fromCallable(() -> {
            PlaceSuggestion cached = suggestionCache.get(suggestionId);
            if (cached == null) {
                throw new NoSuchElementException("PlaceSuggestion not found: " + suggestionId);
            }
            return cached;
        }).subscribeOn(Schedulers.io());
    }

    @Override
    public Single<List<PlaceSuggestion>> getByUser(String userId) {
        return moderationRemoteDataSource.getMySuggestions(0, 50)
                .map(pageResp -> {
                    List<PlaceSuggestion> list = new ArrayList<>();
                    if (pageResp != null && pageResp.getContent() != null) {
                        for (Map<String, Object> m : pageResp.getContent()) {
                            PlaceSuggestion s = fromBackendMap(m);
                            if (s != null) {
                                cacheSuggestionSync(s);
                                list.add(s);
                            }
                        }
                    }
                    return list;
                })
                .onErrorResumeNext(err -> Single.fromCallable(() -> {
                    List<PlaceSuggestion> list = new ArrayList<>();
                    for (PlaceSuggestion s : suggestionCache.values()) {
                        if (userId == null || userId.equals(s.suggestedBy)) {
                            list.add(s);
                        }
                    }
                    return list;
                }))
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Single<List<PlaceSuggestion>> getByStatus(PlaceSuggestion.SuggestionStatus status) {
        String statusStr = status != null ? status.name() : null;
        return moderationRemoteDataSource.getAllSuggestions(statusStr, 0, 50)
                .map(pageResp -> {
                    List<PlaceSuggestion> list = new ArrayList<>();
                    if (pageResp != null && pageResp.getContent() != null) {
                        for (Map<String, Object> m : pageResp.getContent()) {
                            PlaceSuggestion s = fromBackendMap(m);
                            if (s != null) {
                                cacheSuggestionSync(s);
                                list.add(s);
                            }
                        }
                    }
                    return list;
                })
                .onErrorResumeNext(err -> Single.fromCallable(() -> {
                    List<PlaceSuggestion> list = new ArrayList<>();
                    for (PlaceSuggestion s : suggestionCache.values()) {
                        if (status == null || status == s.status) {
                            list.add(s);
                        }
                    }
                    return list;
                }))
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Single<List<PlaceSuggestion>> getPending() {
        return getByStatus(PlaceSuggestion.SuggestionStatus.PENDING);
    }

    @Override
    public Single<Integer> countPending() {
        return moderationRemoteDataSource.getAllSuggestions("PENDING", 0, 1)
                .map(pageResp -> pageResp != null ? (int) pageResp.getTotalElements() : 0)
                .onErrorResumeNext(err -> Single.fromCallable(() -> {
                    int count = 0;
                    for (PlaceSuggestion s : suggestionCache.values()) {
                        if (s.status == PlaceSuggestion.SuggestionStatus.PENDING) {
                            count++;
                        }
                    }
                    return count;
                }))
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Completable review(long suggestionId,
                              PlaceSuggestion.SuggestionStatus status,
                              String reviewerId,
                              String note) {
        return reviewByPlaceId(String.valueOf(suggestionId), suggestionId, status, reviewerId, note);
    }

    @Override
    public Completable reviewByPlaceId(String remotePlaceId,
                                       long localSuggestionId,
                                       PlaceSuggestion.SuggestionStatus status,
                                       String reviewerId,
                                       String note) {
        PlaceSuggestion.SuggestionStatus resolvedStatus = status != null ? status : PlaceSuggestion.SuggestionStatus.APPROVED;
        String statusStr = resolvedStatus.name();
        String targetId = (remotePlaceId != null && !remotePlaceId.trim().isEmpty())
                ? remotePlaceId.trim()
                : String.valueOf(localSuggestionId);
        String resolvedNote = note != null ? note : (resolvedStatus == PlaceSuggestion.SuggestionStatus.APPROVED ? "Đã duyệt" : "Từ chối");

        return moderationRemoteDataSource.reviewSuggestion(targetId, statusStr, resolvedNote)
                .doOnSuccess(resp -> updateCachedReview(localSuggestionId, resolvedStatus, reviewerId, resolvedNote, targetId))
                .ignoreElement()
                .subscribeOn(Schedulers.io());
    }

    public Completable updateReview(long suggestionId,
                                    PlaceSuggestion.SuggestionStatus status,
                                    String reviewerId,
                                    String note) {
        return review(suggestionId, status, reviewerId, note);
    }

    @Override
    public Completable deleteById(long suggestionId) {
        return Completable.fromAction(() -> suggestionCache.remove(suggestionId))
                .subscribeOn(Schedulers.io());
    }

    public Single<List<PlaceSuggestion>> search(String query) {
        String q = query != null ? query.trim().toLowerCase(Locale.ROOT) : "";
        return getByStatus(null)
                .map(all -> {
                    if (q.isEmpty()) return all;
                    List<PlaceSuggestion> filtered = new ArrayList<>();
                    for (PlaceSuggestion s : all) {
                        if (s == null) continue;
                        String name = s.getPlaceName() != null ? s.getPlaceName().toLowerCase(Locale.ROOT) : "";
                        String addr = s.address != null ? s.address.toLowerCase(Locale.ROOT) : "";
                        String cuisine = s.cuisine != null ? s.cuisine.toLowerCase(Locale.ROOT) : "";
                        if (name.contains(q) || addr.contains(q) || cuisine.contains(q)) {
                            filtered.add(s);
                        }
                    }
                    return filtered;
                });
    }

    private void cacheSuggestionSync(PlaceSuggestion suggestion) {
        if (suggestion == null) return;
        if (suggestion.suggestionId <= 0L) {
            suggestion.suggestionId = localIdGenerator.getAndIncrement();
        }
        suggestionCache.put(suggestion.suggestionId, suggestion);
    }

    private void updateCachedReview(long suggestionId,
                                    PlaceSuggestion.SuggestionStatus status,
                                    String reviewerId,
                                    String note,
                                    String approvedPlaceId) {
        PlaceSuggestion existing = suggestionCache.get(suggestionId);
        if (existing != null) {
            existing.status = status;
            existing.reviewedBy = reviewerId;
            existing.reviewNote = note;
            existing.updatedAt = System.currentTimeMillis();
            existing.approvedPlaceId = approvedPlaceId;
        }
    }

    @SuppressWarnings("unchecked")
    private static PlaceSuggestion fromBackendMap(Map<String, Object> map) {
        if (map == null || map.isEmpty()) return null;
        PlaceSuggestion s = new PlaceSuggestion();
        if (map.get("suggestionId") instanceof Number) {
            s.suggestionId = ((Number) map.get("suggestionId")).longValue();
        }
        String placeIdStr = map.get("placeId") != null ? String.valueOf(map.get("placeId")) : null;
        s.suggestedBy = map.get("suggestedBy") != null ? String.valueOf(map.get("suggestedBy")) : null;
        s.setPlaceName(map.get("placeName") != null ? String.valueOf(map.get("placeName")) : null);
        s.placeType = map.get("placeType") != null ? String.valueOf(map.get("placeType")) : null;
        s.address = map.get("address") != null ? String.valueOf(map.get("address")) : null;
        if (map.get("latitude") instanceof Number) {
            s.latitude = ((Number) map.get("latitude")).doubleValue();
        }
        if (map.get("longitude") instanceof Number) {
            s.longitude = ((Number) map.get("longitude")).doubleValue();
        }
        s.phone = map.get("phone") != null ? String.valueOf(map.get("phone")) : null;
        s.website = map.get("website") != null ? String.valueOf(map.get("website")) : null;
        s.openingHours = map.get("openingHours") != null ? String.valueOf(map.get("openingHours")) : null;
        s.priceRange = map.get("priceRange") != null ? String.valueOf(map.get("priceRange")) : null;
        s.cuisine = map.get("cuisine") != null ? String.valueOf(map.get("cuisine")) : null;
        s.description = map.get("description") != null ? String.valueOf(map.get("description")) : null;
        if (map.get("images") instanceof List) {
            s.setImages((List<String>) map.get("images"));
        }
        if (map.get("features") instanceof List) {
            s.setFeatures((List<String>) map.get("features"));
        }
        String status = map.get("status") != null ? String.valueOf(map.get("status")) : null;
        if (status != null) {
            try {
                s.status = PlaceSuggestion.SuggestionStatus.valueOf(status.toUpperCase());
            } catch (Exception ignored) {
                s.status = PlaceSuggestion.SuggestionStatus.PENDING;
            }
        }
        s.reviewedBy = map.get("reviewedBy") != null ? String.valueOf(map.get("reviewedBy")) : null;
        s.reviewNote = map.get("reviewNote") != null ? String.valueOf(map.get("reviewNote")) : null;
        String approvedPlaceId = map.get("approvedPlaceId") != null ? String.valueOf(map.get("approvedPlaceId")) : null;
        s.approvedPlaceId = (approvedPlaceId != null && !approvedPlaceId.isEmpty()) ? approvedPlaceId : placeIdStr;
        s.createdAt = parseTimestamp(map.get("createdAt"));
        s.updatedAt = parseTimestamp(map.get("updatedAt"));
        return s;
    }

    private static long parseTimestamp(Object v) {
        if (v == null) return 0L;
        if (v instanceof Number) return ((Number) v).longValue();
        String s = String.valueOf(v).trim();
        try {
            return (long) Double.parseDouble(s);
        } catch (Exception ignored) {}
        try {
            return java.time.Instant.parse(s).toEpochMilli();
        } catch (Exception ignored) {}
        return 0L;
    }
}
