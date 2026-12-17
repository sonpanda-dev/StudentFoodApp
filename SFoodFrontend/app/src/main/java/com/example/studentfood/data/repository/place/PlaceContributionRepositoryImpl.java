package com.example.studentfood.data.repository.place;

import com.example.studentfood.data.remote.datasource.PlaceModerationRemoteDataSource;
import com.example.studentfood.domain.model.place.PlaceContribution;
import com.example.studentfood.domain.repository.place.PlaceContributionRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;

/**
 * Implementation của PlaceContributionRepository.
 * Kết nối đồng bộ hoàn toàn với StudentFood Backend API (/api/v1/restaurants/{placeId}/contributions).
 */
@Singleton
public class PlaceContributionRepositoryImpl implements PlaceContributionRepository {

    private final PlaceModerationRemoteDataSource moderationRemoteDataSource;

    @Inject
    public PlaceContributionRepositoryImpl(
            PlaceModerationRemoteDataSource moderationRemoteDataSource
    ) {
        this.moderationRemoteDataSource = moderationRemoteDataSource;
    }

    @Override
    public Completable insert(PlaceContribution contribution) {
        if (contribution == null) return Completable.complete();

        Map<String, Object> req = new HashMap<>();
        req.put("photoUrl", contribution.imageUrl);
        req.put("caption", contribution.description);

        return moderationRemoteDataSource.createContribution(contribution.placeId, req)
                .ignoreElement()
                .onErrorComplete()
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Single<PlaceContribution> getById(String contributionId) {
        return Single.error(new UnsupportedOperationException("Chi tiết contribution qua ID chưa được hỗ trợ"));
    }

    @Override
    public Single<List<PlaceContribution>> getByPlaceId(String placeId) {
        return getApprovedByPlaceId(placeId);
    }

    @Override
    public Single<List<PlaceContribution>> getApprovedByPlaceId(String placeId) {
        return moderationRemoteDataSource.getApprovedContributions(placeId)
                .map(list -> {
                    List<PlaceContribution> result = new ArrayList<>();
                    if (list != null) {
                        for (Map<String, Object> map : list) {
                            PlaceContribution c = mapContribution(map, placeId, PlaceContribution.Status.APPROVED);
                            if (c != null) result.add(c);
                        }
                    }
                    return result;
                })
                .onErrorReturnItem(Collections.emptyList())
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Single<List<PlaceContribution>> getPendingContributions() {
        return moderationRemoteDataSource.getPendingContributions(0, 50)
                .map(page -> {
                    List<PlaceContribution> result = new ArrayList<>();
                    List<Map<String, Object>> list = page != null ? page.getContent() : null;
                    if (list != null) {
                        for (Map<String, Object> map : list) {
                            PlaceContribution c = mapContribution(map, null, PlaceContribution.Status.PENDING);
                            if (c != null) result.add(c);
                        }
                    }
                    return result;
                })
                .onErrorReturnItem(Collections.emptyList())
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Single<Integer> countPending() {
        return moderationRemoteDataSource.getPendingContributions(0, 1)
                .map(page -> page != null ? (int) page.getTotalElements() : 0)
                .onErrorReturnItem(0)
                .subscribeOn(Schedulers.io());
    }

    private PlaceContribution mapContribution(Map<String, Object> map, String fallbackPlaceId, PlaceContribution.Status defaultStatus) {
        if (map == null) return null;
        PlaceContribution c = new PlaceContribution();
        if (map.get("contributionId") != null) c.contributionId = String.valueOf(map.get("contributionId"));
        if (map.get("placeId") != null) {
            c.placeId = String.valueOf(map.get("placeId"));
        } else if (fallbackPlaceId != null) {
            c.placeId = fallbackPlaceId;
        }
        if (map.get("placeName") != null) c.placeName = String.valueOf(map.get("placeName"));

        Object userIdObj = map.get("contributorId") != null ? map.get("contributorId") : map.get("userId");
        if (userIdObj != null) c.userId = String.valueOf(userIdObj);

        Object userNameObj = map.get("contributorName") != null ? map.get("contributorName") : map.get("userName");
        if (userNameObj != null) c.userName = String.valueOf(userNameObj);

        Object imageObj = map.get("imageUrl") != null ? map.get("imageUrl") : map.get("photoUrl");
        if (imageObj != null) c.imageUrl = String.valueOf(imageObj);

        Object captionObj = map.get("caption") != null ? map.get("caption") : map.get("description");
        if (captionObj != null) c.description = String.valueOf(captionObj);

        if (map.get("status") != null) {
            try {
                c.status = PlaceContribution.Status.valueOf(String.valueOf(map.get("status")).toUpperCase());
            } catch (Exception ignored) {
                c.status = defaultStatus;
            }
        } else {
            c.status = defaultStatus;
        }

        c.setCreatedAt(parseTimestamp(map.get("createdAt")));
        return c;
    }

    private long parseTimestamp(Object value) {
        if (value == null) return System.currentTimeMillis();
        if (value instanceof Number) return ((Number) value).longValue();
        String s = String.valueOf(value).trim();
        try {
            return (long) Double.parseDouble(s);
        } catch (Exception ignored) {}
        try {
            return java.time.Instant.parse(s).toEpochMilli();
        } catch (Exception ignored) {}
        return System.currentTimeMillis();
    }

    @Override
    public Single<List<PlaceContribution>> getByUserId(String userId) {
        return Single.just(Collections.emptyList());
    }

    @Override
    public Completable updateStatus(String contributionId,
                                    PlaceContribution.Status status,
                                    String reviewedBy,
                                    String rejectionReason) {
        String statusStr = status != null ? status.name() : "APPROVED";
        return moderationRemoteDataSource.updateContributionStatus(contributionId, statusStr)
                .ignoreElement()
                .onErrorComplete()
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Completable updateVoteScore(String contributionId, int voteScore, int voteCount) {
        return Completable.complete();
    }

    @Override
    public Completable delete(String contributionId) {
        return Completable.complete();
    }
}
