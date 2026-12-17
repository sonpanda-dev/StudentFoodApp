package com.example.studentfood.data.repository.common;

import android.util.Log;

import com.example.studentfood.data.mapper.PromotionMapper;
import com.example.studentfood.data.remote.datasource.PromotionRemoteDataSource;
import com.example.studentfood.domain.model.place.Promotion;
import com.example.studentfood.domain.repository.common.PromotionRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;

@Singleton
public class PromotionRepositoryImpl implements PromotionRepository {

    private static final String TAG = "PromotionRepoImpl";

    private final PromotionRemoteDataSource promotionRemoteDataSource;
    private final ConcurrentHashMap<String, Promotion> cache = new ConcurrentHashMap<>();

    @Inject
    public PromotionRepositoryImpl(
            PromotionRemoteDataSource promotionRemoteDataSource
    ) {
        this.promotionRemoteDataSource = promotionRemoteDataSource;
    }

    // ========================== WRITE (IN-MEMORY CACHE) ==========================

    @Override
    public void insert(Promotion promotion) {
        if (promotion == null) return;
        if (promotion.promoId == null || promotion.promoId.trim().isEmpty()) {
            promotion.promoId = UUID.randomUUID().toString();
        }
        cache.put(promotion.promoId, promotion);
    }

    @Override
    public void insertAll(List<Promotion> promotions) {
        if (promotions == null || promotions.isEmpty()) return;
        for (Promotion p : promotions) {
            insert(p);
        }
    }

    @Override
    public void update(Promotion promotion) {
        insert(promotion);
    }

    @Override
    public void deletePromotion(String promoId) {
        if (promoId != null) {
            cache.remove(promoId);
        }
    }

    @Override
    public void setActivationStatus(String promoId, boolean active) {
        if (promoId == null) return;
        Promotion existing = cache.get(promoId);
        if (existing != null) {
            existing.setActive(active);
            existing.updatedAt = System.currentTimeMillis();
        }
    }

    // ========================== REMOTE-FIRST OPERATIONS ==========================

    @Override
    public Single<List<Promotion>> getRestaurantPromotionsRemote(String placeId, boolean activeOnly) {
        return promotionRemoteDataSource.getRestaurantPromotions(placeId, activeOnly)
                .subscribeOn(Schedulers.io())
                .map(dtos -> {
                    List<Promotion> result = new ArrayList<>();
                    if (dtos != null) {
                        for (Map<String, Object> dto : dtos) {
                            Promotion p = PromotionMapper.toDomain(dto);
                            if (p != null) {
                                result.add(p);
                            }
                        }
                    }
                    if (!result.isEmpty()) {
                        insertAll(result);
                    }
                    return result;
                })
                .onErrorResumeNext(err -> {
                    Log.w(TAG, "Lỗi tải ưu đãi quán online, fallback cache: " + err.getMessage());
                    return Single.fromCallable(() -> activeOnly
                            ? filterByRef(placeId, Promotion.PromoRefType.PLACE, true)
                            : filterByRef(placeId, Promotion.PromoRefType.PLACE, false));
                });
    }

    @Override
    public Single<Promotion> createPromotionRemote(String placeId, Promotion promotion) {
        if (promotion == null) {
            return Single.error(new IllegalArgumentException("Dữ liệu ưu đãi không hợp lệ"));
        }

        return promotionRemoteDataSource.createPromotion(placeId, PromotionMapper.toCreateMap(promotion))
                .subscribeOn(Schedulers.io())
                .map(responseMap -> {
                    Promotion created = PromotionMapper.toDomain(responseMap);
                    if (created != null) {
                        insert(created);
                    }
                    return created;
                });
    }

    @Override
    public Single<Boolean> checkPromoCodeAvailable(String placeId, String promoCode) {
        if (promoCode == null || promoCode.trim().isEmpty()) {
            return Single.just(true);
        }
        return promotionRemoteDataSource.checkPromoCodeAvailable(placeId, promoCode)
                .subscribeOn(Schedulers.io())
                .onErrorResumeNext(err -> Single.just(true));
    }

    @Override
    public Single<Boolean> updatePromotionStatusRemote(String promoId, boolean active) {
        return promotionRemoteDataSource.updatePromotionStatus(promoId, active)
                .subscribeOn(Schedulers.io())
                .map(responseDto -> {
                    setActivationStatus(promoId, active);
                    return true;
                });
    }

    @Override
    public Single<Boolean> deletePromotionRemote(String promoId) {
        return promotionRemoteDataSource.deletePromotion(promoId)
                .subscribeOn(Schedulers.io())
                .map(success -> {
                    if (Boolean.TRUE.equals(success)) {
                        deletePromotion(promoId);
                    }
                    return Boolean.TRUE.equals(success);
                });
    }

    @Override
    public Single<Map<String, Object>> toggleSavePromotionRemote(String promoId) {
        return promotionRemoteDataSource.toggleSavePromotion(promoId)
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Single<Map<String, Object>> votePromotionRemote(String promoId, String voteType) {
        return promotionRemoteDataSource.votePromotion(promoId, voteType)
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Single<List<Promotion>> getMySavedPromotionsRemote() {
        return promotionRemoteDataSource.getMySavedPromotions()
                .subscribeOn(Schedulers.io())
                .map(dtos -> {
                    List<Promotion> result = new ArrayList<>();
                    if (dtos != null) {
                        for (Map<String, Object> dto : dtos) {
                            Promotion p = PromotionMapper.toDomain(dto);
                            if (p != null) {
                                p.isSaved = true;
                                result.add(p);
                            }
                        }
                    }
                    return result;
                });
    }

    @Override
    public Single<List<Promotion>> getActiveDealsRemote(String universityId, int limit) {
        return promotionRemoteDataSource.getActivePromotions(universityId, limit)
                .subscribeOn(Schedulers.io())
                .map(dtos -> {
                    List<Promotion> result = new ArrayList<>();
                    if (dtos != null) {
                        for (Map<String, Object> dto : dtos) {
                            Promotion p = PromotionMapper.toDomain(dto);
                            if (p != null) {
                                result.add(p);
                            }
                        }
                    }
                    return result;
                });
    }

    // ========================== READ (IN-MEMORY CACHE) ==========================

    @Override
    public Promotion getPromotionById(String promoId) {
        if (promoId == null) return null;
        return cache.get(promoId);
    }

    @Override
    public Promotion getPromotionByCode(String code) {
        if (code == null || code.trim().isEmpty()) return null;
        for (Promotion p : cache.values()) {
            if (p != null && code.equalsIgnoreCase(p.promoCode)) {
                return p;
            }
        }
        return null;
    }

    @Override
    public List<Promotion> getByRef(String refId, Promotion.PromoRefType refType) {
        return filterByRef(refId, refType, false);
    }

    @Override
    public List<Promotion> getAllActive() {
        List<Promotion> result = new ArrayList<>();
        for (Promotion p : cache.values()) {
            if (p != null && p.isActive()) {
                result.add(p);
            }
        }
        result.sort(Comparator.comparingLong((Promotion p) -> p.createdAt).reversed());
        return result;
    }

    @Override
    public List<Promotion> getActiveByRef(String refId, Promotion.PromoRefType refType) {
        try {
            List<Promotion> remote = getRestaurantPromotionsRemote(refId, true).blockingGet();
            if (remote != null && !remote.isEmpty()) {
                return remote;
            }
        } catch (Exception e) {
            Log.w(TAG, "Lỗi lấy promotions từ backend, fallback cache: " + e.getMessage());
        }
        return filterByRef(refId, refType, true);
    }

    @Override
    public List<Promotion> getValidPromotions() {
        long now = System.currentTimeMillis();
        List<Promotion> result = new ArrayList<>();
        for (Promotion p : cache.values()) {
            if (p == null || !p.isActive()) continue;
            boolean started = p.startDate <= 0 || p.startDate <= now;
            boolean notEnded = p.endDate <= 0 || p.endDate >= now;
            if (started && notEnded) {
                result.add(p);
            }
        }
        result.sort(Comparator.comparingLong((Promotion p) -> p.createdAt).reversed());
        return result;
    }

    @Override
    public List<Promotion> getByCreator(String userId) {
        List<Promotion> result = new ArrayList<>();
        if (userId == null) return result;
        for (Promotion p : cache.values()) {
            if (p != null && userId.equals(p.createdBy)) {
                result.add(p);
            }
        }
        result.sort(Comparator.comparingLong((Promotion p) -> p.createdAt).reversed());
        return result;
    }

    private List<Promotion> filterByRef(String refId, Promotion.PromoRefType refType, boolean activeOnly) {
        List<Promotion> result = new ArrayList<>();
        if (refId == null) return result;
        for (Promotion p : cache.values()) {
            if (p == null) continue;
            if (!refId.equals(p.refId)) continue;
            if (refType != null && p.refType != null && refType != p.refType) continue;
            if (activeOnly && !p.isActive()) continue;
            result.add(p);
        }
        result.sort(Comparator.comparingLong((Promotion p) -> p.createdAt).reversed());
        return result;
    }
}
