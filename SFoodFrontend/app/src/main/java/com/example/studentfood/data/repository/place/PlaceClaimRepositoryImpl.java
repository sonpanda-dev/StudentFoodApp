package com.example.studentfood.data.repository.place;

import android.util.Log;

import com.example.studentfood.data.dto.DtoMapUtils;
import com.example.studentfood.data.mapper.PlaceClaimMapper;
import com.example.studentfood.data.remote.datasource.AdminRemoteDataSource;
import com.example.studentfood.data.remote.datasource.OwnerRemoteDataSource;
import com.example.studentfood.data.remote.datasource.PlaceModerationRemoteDataSource;
import com.example.studentfood.domain.model.place.PlaceClaim;
import com.example.studentfood.domain.repository.place.PlaceClaimRepository;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentHashMap;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;
import io.reactivex.rxjava3.subjects.BehaviorSubject;

@Singleton
public class PlaceClaimRepositoryImpl implements PlaceClaimRepository {

    private static final String TAG = "PlaceClaimRepoImpl";

    private final PlaceModerationRemoteDataSource moderationRemoteDataSource;
    private final AdminRemoteDataSource adminRemoteDataSource;
    private final OwnerRemoteDataSource ownerRemoteDataSource;

    private final ConcurrentHashMap<Integer, PlaceClaim> claimCache = new ConcurrentHashMap<>();
    private final BehaviorSubject<List<PlaceClaim>> cacheSubject = BehaviorSubject.createDefault(new ArrayList<>());

    @Inject
    public PlaceClaimRepositoryImpl(
            PlaceModerationRemoteDataSource moderationRemoteDataSource,
            AdminRemoteDataSource adminRemoteDataSource,
            OwnerRemoteDataSource ownerRemoteDataSource
    ) {
        this.moderationRemoteDataSource = moderationRemoteDataSource;
        this.adminRemoteDataSource = adminRemoteDataSource;
        this.ownerRemoteDataSource = ownerRemoteDataSource;
    }

    // ==========================
    // INSERT / UPDATE / DELETE (IN-MEMORY CACHE)
    // ==========================

    @Override
    public Single<Long> insert(PlaceClaim claim) {
        if (claim == null) return Single.just(-1L);
        return Single.fromCallable(() -> {
            cacheClaim(claim);
            return (long) claim.claimId;
        }).subscribeOn(Schedulers.io());
    }

    @Override
    public Single<List<Long>> insertAll(List<PlaceClaim> claims) {
        if (claims == null || claims.isEmpty()) return Single.just(new ArrayList<>());
        return Single.fromCallable(() -> {
            List<Long> ids = new ArrayList<>();
            for (PlaceClaim c : claims) {
                if (c != null) {
                    claimCache.put(c.claimId, c);
                    ids.add((long) c.claimId);
                }
            }
            emitCacheSnapshot();
            return ids;
        }).subscribeOn(Schedulers.io());
    }

    @Override
    public Completable update(PlaceClaim claim) {
        if (claim == null) return Completable.complete();
        return Completable.fromAction(() -> cacheClaim(claim))
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Completable delete(PlaceClaim claim) {
        if (claim == null) return Completable.complete();
        return Completable.fromAction(() -> {
            claimCache.remove(claim.claimId);
            emitCacheSnapshot();
        }).subscribeOn(Schedulers.io());
    }

    @Override
    public Completable deleteById(int claimId) {
        return ownerRemoteDataSource.cancelClaim(claimId)
                .subscribeOn(Schedulers.io())
                .doFinally(() -> {
                    claimCache.remove(claimId);
                    emitCacheSnapshot();
                });
    }

    @Override
    public Completable deleteOldClaimsByOwner(String ownerId) {
        return Completable.fromAction(() -> {
            if (ownerId != null) {
                claimCache.values().removeIf(c -> ownerId.equals(c.ownerId));
                emitCacheSnapshot();
            }
        }).subscribeOn(Schedulers.io());
    }

    // ==========================
    // GET BY ID
    // ==========================

    @Override
    public Single<PlaceClaim> getById(int claimId) {
        PlaceClaim cached = claimCache.get(claimId);
        if (cached != null) {
            return Single.just(cached);
        }
        return moderationRemoteDataSource.getClaimDetail(String.valueOf(claimId))
                .map(map -> {
                    PlaceClaim claim = fromBackendMap(map);
                    if (claim == null) {
                        throw new NoSuchElementException("Không tìm thấy yêu cầu xác nhận sở hữu với ID: " + claimId);
                    }
                    cacheClaim(claim);
                    return claim;
                })
                .subscribeOn(Schedulers.io());
    }

    // ==========================
    // OWNER FLOW (REMOTE-FIRST)
    // ==========================

    @Override
    public Single<List<PlaceClaim>> getByOwnerId(String ownerId) {
        return ownerRemoteDataSource.getOwnerClaims()
                .map(maps -> {
                    List<PlaceClaim> claims = parseClaimMaps(maps);
                    cacheAll(claims);
                    return claims;
                })
                .onErrorResumeNext(err -> Single.fromCallable(() -> filterByOwner(ownerId)))
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Single<PlaceClaim> getLastClaimByOwner(String ownerId) {
        return ownerRemoteDataSource.getMyLatestClaim()
                .subscribeOn(Schedulers.io())
                .map(dto -> {
                    if (dto != null && DtoMapUtils.intObj(dto, "claimId") != null) {
                        PlaceClaim domainClaim = PlaceClaimMapper.toDomain(dto);
                        if (domainClaim != null) {
                            cacheClaim(domainClaim);
                            return domainClaim;
                        }
                    }
                    PlaceClaim cached = findLatestByOwner(ownerId);
                    if (cached != null) {
                        return cached;
                    }
                    throw new NoSuchElementException("Không tìm thấy yêu cầu nào của chủ quán: " + ownerId);
                })
                .onErrorResumeNext(err -> {
                    Log.w(TAG, "Lỗi lấy claim từ backend: " + err.getMessage());
                    PlaceClaim cached = findLatestByOwner(ownerId);
                    if (cached != null) {
                        return Single.just(cached);
                    }
                    return Single.error(err);
                });
    }

    @Override
    public Observable<PlaceClaim> observeLatestClaimByOwner(String ownerId) {
        ownerRemoteDataSource.getMyLatestClaim()
                .subscribeOn(Schedulers.io())
                .subscribe(dto -> {
                    if (dto != null && DtoMapUtils.intObj(dto, "claimId") != null) {
                        PlaceClaim domainClaim = PlaceClaimMapper.toDomain(dto);
                        if (domainClaim != null) {
                            cacheClaim(domainClaim);
                        }
                    }
                }, err -> {});

        return cacheSubject
                .map(list -> {
                    PlaceClaim latest = findLatestByOwner(ownerId);
                    return latest != null ? latest : new PlaceClaim();
                })
                .filter(c -> c.claimId > 0)
                .subscribeOn(Schedulers.io());
    }

    // ==========================
    // PLACE FLOW
    // ==========================

    @Override
    public Single<List<PlaceClaim>> getByPlaceId(String placeId) {
        return Single.fromCallable(() -> filterByPlace(placeId))
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Single<PlaceClaim> getLatestClaimOfPlace(String placeId) {
        return Single.fromCallable(() -> {
            List<PlaceClaim> list = filterByPlace(placeId);
            if (list.isEmpty()) {
                throw new NoSuchElementException("Không có yêu cầu nào cho quán: " + placeId);
            }
            return list.get(0);
        }).subscribeOn(Schedulers.io());
    }

    // ==========================
    // STATUS FLOW
    // ==========================

    @Override
    public Single<List<PlaceClaim>> getByStatus(String status) {
        return adminRemoteDataSource.getClaims(status, 0, 50)
                .map(page -> {
                    List<PlaceClaim> claims = page != null ? parseClaimMaps(page.getContent()) : new ArrayList<>();
                    cacheAll(claims);
                    return claims;
                })
                .onErrorResumeNext(err -> Single.fromCallable(() -> filterByStatus(status)))
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Single<List<PlaceClaim>> getPendingClaims() {
        return getByStatus("PENDING");
    }

    @Override
    public Single<List<PlaceClaim>> getApprovedClaims() {
        return getByStatus("APPROVED");
    }

    @Override
    public Single<List<PlaceClaim>> getRejectedClaims() {
        return getByStatus("REJECTED");
    }

    // ==========================
    // ADMIN FLOW
    // ==========================

    @Override
    public Single<List<PlaceClaim>> getByReviewer(String adminId) {
        return Single.fromCallable(() -> {
            List<PlaceClaim> result = new ArrayList<>();
            if (adminId == null) return result;
            for (PlaceClaim c : claimCache.values()) {
                if (adminId.equals(c.reviewedBy)) {
                    result.add(c);
                }
            }
            return result;
        }).subscribeOn(Schedulers.io());
    }

    // ==========================
    // CHECK DUPLICATE
    // ==========================

    @Override
    public Single<Boolean> exists(String ownerId, String placeId) {
        return countByOwnerAndPlace(ownerId, placeId).map(cnt -> cnt > 0);
    }

    @Override
    public Single<Integer> countByOwnerAndPlace(String ownerId, String placeId) {
        return Single.fromCallable(() -> {
            if (ownerId == null || placeId == null) return 0;
            int count = 0;
            for (PlaceClaim c : claimCache.values()) {
                if (ownerId.equals(c.ownerId) && placeId.equals(c.placeId)) {
                    count++;
                }
            }
            return count;
        }).subscribeOn(Schedulers.io());
    }

    // ==========================
    // ACTIONS & SYNC (REMOTE-FIRST)
    // ==========================

    @Override
    public Completable approveClaim(int claimId, String adminId) {
        return Completable.fromAction(() -> {
            PlaceClaim existing = claimCache.get(claimId);
            if (existing != null) {
                existing.status = "APPROVED";
                existing.reviewedBy = adminId;
                existing.updatedAt = System.currentTimeMillis();
                emitCacheSnapshot();
            }
        }).subscribeOn(Schedulers.io());
    }

    @Override
    public Completable rejectClaim(int claimId, String adminId, String reason) {
        return Completable.fromAction(() -> {
            PlaceClaim existing = claimCache.get(claimId);
            if (existing != null) {
                existing.status = "REJECTED";
                existing.reviewedBy = adminId;
                existing.rejectReason = reason;
                existing.updatedAt = System.currentTimeMillis();
                emitCacheSnapshot();
            }
        }).subscribeOn(Schedulers.io());
    }

    @Override
    public Completable syncApproveClaim(PlaceClaim claim, String adminId) {
        if (claim == null) return Completable.complete();
        return adminRemoteDataSource.approveClaim(String.valueOf(claim.claimId))
                .andThen(approveClaim(claim.claimId, adminId));
    }

    @Override
    public Completable syncRejectClaim(PlaceClaim claim, String adminId, String reason) {
        if (claim == null) return Completable.complete();
        Map<String, Object> req = new HashMap<>();
        req.put("reason", reason);

        return adminRemoteDataSource.rejectClaim(String.valueOf(claim.claimId), req)
                .andThen(rejectClaim(claim.claimId, adminId, reason));
    }

    @Override
    public Completable submitClaim(PlaceClaim claim) {
        if (claim == null) return Completable.complete();

        Map<String, Object> req = PlaceClaimMapper.toRequestDto(claim);

        return ownerRemoteDataSource.submitPlaceClaim(req)
                .subscribeOn(Schedulers.io())
                .flatMapCompletable(responseDto -> {
                    PlaceClaim created = PlaceClaimMapper.toDomain(responseDto);
                    if (created != null) {
                        cacheClaim(created);
                    }
                    return Completable.complete();
                });
    }

    // ==========================
    // COUNT
    // ==========================

    @Override
    public Single<Integer> countAll() {
        return adminRemoteDataSource.getClaims(null, 0, 1)
                .map(page -> page != null ? (int) page.getTotalElements() : claimCache.size())
                .onErrorReturnItem(claimCache.size())
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Single<Integer> countByStatus(String status) {
        return adminRemoteDataSource.getClaims(status, 0, 1)
                .map(page -> page != null ? (int) page.getTotalElements() : filterByStatus(status).size())
                .onErrorReturn(err -> filterByStatus(status).size())
                .subscribeOn(Schedulers.io());
    }

    // ==========================
    // HELPERS
    // ==========================

    private void cacheClaim(PlaceClaim claim) {
        if (claim == null) return;
        claimCache.put(claim.claimId, claim);
        emitCacheSnapshot();
    }

    private void cacheAll(List<PlaceClaim> claims) {
        if (claims == null || claims.isEmpty()) return;
        for (PlaceClaim c : claims) {
            if (c != null) {
                claimCache.put(c.claimId, c);
            }
        }
        emitCacheSnapshot();
    }

    private void emitCacheSnapshot() {
        cacheSubject.onNext(new ArrayList<>(claimCache.values()));
    }

    private List<PlaceClaim> filterByOwner(String ownerId) {
        List<PlaceClaim> result = new ArrayList<>();
        if (ownerId == null) return result;
        for (PlaceClaim c : claimCache.values()) {
            if (ownerId.equals(c.ownerId)) {
                result.add(c);
            }
        }
        result.sort(Comparator.comparingLong((PlaceClaim c) -> c.createdAt).reversed());
        return result;
    }

    private PlaceClaim findLatestByOwner(String ownerId) {
        List<PlaceClaim> list = filterByOwner(ownerId);
        return list.isEmpty() ? null : list.get(0);
    }

    private List<PlaceClaim> filterByPlace(String placeId) {
        List<PlaceClaim> result = new ArrayList<>();
        if (placeId == null) return result;
        for (PlaceClaim c : claimCache.values()) {
            if (placeId.equals(c.placeId)) {
                result.add(c);
            }
        }
        result.sort(Comparator.comparingLong((PlaceClaim c) -> c.createdAt).reversed());
        return result;
    }

    private List<PlaceClaim> filterByStatus(String status) {
        List<PlaceClaim> result = new ArrayList<>();
        for (PlaceClaim c : claimCache.values()) {
            if (status == null || status.equalsIgnoreCase(c.status)) {
                result.add(c);
            }
        }
        result.sort(Comparator.comparingLong((PlaceClaim c) -> c.createdAt).reversed());
        return result;
    }

    private List<PlaceClaim> parseClaimMaps(List<Map<String, Object>> maps) {
        List<PlaceClaim> result = new ArrayList<>();
        if (maps == null) return result;
        for (Map<String, Object> m : maps) {
            PlaceClaim c = fromBackendMap(m);
            if (c != null) result.add(c);
        }
        return result;
    }

    @SuppressWarnings("unchecked")
    private PlaceClaim fromBackendMap(Map<String, Object> map) {
        if (map == null || map.isEmpty()) return null;
        PlaceClaim c = new PlaceClaim();
        Object idObj = map.get("claimId");
        if (idObj instanceof Number) {
            c.claimId = ((Number) idObj).intValue();
        } else if (idObj != null) {
            try {
                c.claimId = Integer.parseInt(String.valueOf(idObj));
            } catch (Exception ignored) {}
        }
        if (c.claimId == 0 && map.get("ownerId") == null && map.get("placeId") == null) {
            return null;
        }
        c.ownerId = map.get("ownerId") != null ? String.valueOf(map.get("ownerId")) : null;
        c.placeId = map.get("placeId") != null ? String.valueOf(map.get("placeId")) : null;
        c.placeName = map.get("placeName") != null ? String.valueOf(map.get("placeName")) : null;
        c.address = map.get("address") != null ? String.valueOf(map.get("address")) : null;
        c.phone = map.get("phone") != null ? String.valueOf(map.get("phone")) : null;
        c.proofImage = map.get("proofImage") != null ? String.valueOf(map.get("proofImage")) : null;
        if (map.get("proofImages") instanceof List) {
            List<String> imgs = new ArrayList<>();
            for (Object item : (List<?>) map.get("proofImages")) {
                if (item != null) imgs.add(String.valueOf(item));
            }
            c.proofImages = imgs;
        }
        c.note = map.get("note") != null ? String.valueOf(map.get("note")) : null;
        c.status = map.get("status") != null ? String.valueOf(map.get("status")) : null;
        c.reviewedBy = map.get("reviewedBy") != null ? String.valueOf(map.get("reviewedBy")) : null;
        c.rejectReason = map.get("rejectReason") != null ? String.valueOf(map.get("rejectReason")) : null;
        c.createdAt = parseTimestamp(map.get("createdAt"));
        c.updatedAt = parseTimestamp(map.get("updatedAt"));
        return c;
    }

    private long parseTimestamp(Object v) {
        if (v == null) return 0L;
        if (v instanceof Number) return ((Number) v).longValue();
        String s = String.valueOf(v).trim();
        try {
            return Instant.parse(s).toEpochMilli();
        } catch (Exception ignored) {}
        try {
            return (long) Double.parseDouble(s);
        } catch (Exception ignored) {}
        return 0L;
    }
}
