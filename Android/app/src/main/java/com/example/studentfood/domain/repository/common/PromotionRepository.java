package com.example.studentfood.domain.repository.common;

import com.example.studentfood.domain.model.place.Promotion;

import java.util.List;
import java.util.Map;

import io.reactivex.rxjava3.core.Single;

public interface PromotionRepository {
    void insert(Promotion promotion);
    void insertAll(List<Promotion> promotions);
    void update(Promotion promotion);
    void deletePromotion(String promoId);
    void setActivationStatus(String promoId, boolean active);
    Promotion getPromotionById(String promoId);
    Promotion getPromotionByCode(String code);
    List<Promotion> getByRef(String refId, Promotion.PromoRefType refType);
    List<Promotion> getAllActive();
    List<Promotion> getActiveByRef(String refId, Promotion.PromoRefType refType);
    List<Promotion> getValidPromotions();
    List<Promotion> getByCreator(String userId);

    // Backend remote-first operations (Bảng tin Ưu đãi / Deal tại quán)
    Single<List<Promotion>> getRestaurantPromotionsRemote(String placeId, boolean activeOnly);
    Single<Promotion> createPromotionRemote(String placeId, Promotion promotion);
    Single<Boolean> checkPromoCodeAvailable(String placeId, String promoCode);
    Single<Boolean> updatePromotionStatusRemote(String promoId, boolean active);
    Single<Boolean> deletePromotionRemote(String promoId);
    Single<Map<String, Object>> toggleSavePromotionRemote(String promoId);
    Single<Map<String, Object>> votePromotionRemote(String promoId, String voteType);
    Single<List<Promotion>> getMySavedPromotionsRemote();
    Single<List<Promotion>> getActiveDealsRemote(String universityId, int limit);
}
