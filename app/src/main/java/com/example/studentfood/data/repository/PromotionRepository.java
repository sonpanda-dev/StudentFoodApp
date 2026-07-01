package com.example.studentfood.data.repository;

import com.example.studentfood.data.local.dao.PromotionDao;
import com.example.studentfood.data.local.entity.PromotionEntity;
import com.example.studentfood.data.local.mapper.PromotionMapper;
import com.example.studentfood.domain.model.Promotion;

import java.util.ArrayList;
import java.util.List;

public class PromotionRepository {

    private final PromotionDao promotionDao;

    public PromotionRepository(PromotionDao promotionDao) {
        this.promotionDao = promotionDao;
    }

    // ========================== WRITE ==========================

    public void insert(Promotion promotion) {
        promotionDao.insert(PromotionMapper.toEntity(promotion));
    }

    public void insertAll(List<Promotion> promotions) {
        List<PromotionEntity> entities = new ArrayList<>();
        for (Promotion p : promotions) {
            entities.add(PromotionMapper.toEntity(p));
        }
        promotionDao.insertAll(entities);
    }

    public void update(Promotion promotion) {
        promotionDao.update(PromotionMapper.toEntity(promotion));
    }

    public void deletePromotion(String promoId) {
        promotionDao.deleteById(promoId);
    }

    public void setActivationStatus(String promoId, boolean active) {
        promotionDao.setActivationStatus(promoId, active);
    }

    // ========================== READ ==========================

    public Promotion getPromotionById(String promoId) {
        return PromotionMapper.toDomain(promotionDao.getById(promoId));
    }

    public Promotion getPromotionByCode(String code) {
        return PromotionMapper.toDomain(promotionDao.getByCode(code));
    }

    public List<Promotion> getByRef(String refId, Promotion.PromoRefType refType) {
        return mapList(promotionDao.getByRef(refId, refType.name()));
    }

    public List<Promotion> getAllActive() {
        return mapList(promotionDao.getAllActive());
    }

    public List<Promotion> getActiveByRef(String refId, Promotion.PromoRefType refType) {
        return mapList(promotionDao.getActiveByRef(refId, refType.name()));
    }

    public List<Promotion> getValidPromotions() {
        return mapList(promotionDao.getValidPromotions(System.currentTimeMillis()));
    }

    public List<Promotion> getByCreator(String userId) {
        return mapList(promotionDao.getByCreator(userId));
    }

    // ========================== HELPER ==========================

    private List<Promotion> mapList(List<PromotionEntity> entities) {
        List<Promotion> result = new ArrayList<>();
        if (entities == null) return result;

        for (PromotionEntity e : entities) {
            result.add(PromotionMapper.toDomain(e));
        }
        return result;
    }
}
