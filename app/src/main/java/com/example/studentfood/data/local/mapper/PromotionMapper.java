package com.example.studentfood.data.local.mapper;

import com.example.studentfood.data.local.entity.PromotionEntity;
import com.example.studentfood.domain.model.Promotion;

public class PromotionMapper {

    public static Promotion toDomain(PromotionEntity e) {
        if (e == null) return null;

        Promotion p = new Promotion();
        p.setPromoId(e.getPromoId());
        p.setRefId(e.getRefId());
        
        // refType: String -> Enum
        if (e.getRefType() != null) {
            try {
                p.setRefType(Promotion.PromoRefType.valueOf(e.getRefType()));
            } catch (IllegalArgumentException ex) {
                p.setRefType(Promotion.PromoRefType.PLACE);
            }
        }

        p.setTitle(e.getTitle());
        p.setDescription(e.getDescription());
        p.setPromoCode(e.getPromoCode());
        
        // discountType: String -> Enum
        if (e.getDiscountType() != null) {
            try {
                p.setDiscountType(Promotion.DiscountType.valueOf(e.getDiscountType()));
            } catch (IllegalArgumentException ex) {
                p.setDiscountType(Promotion.DiscountType.PERCENT);
            }
        }

        p.setDiscountValue(e.getDiscountValue());
        p.setMinOrderValue(e.getMinOrderValue());
        p.setQuantity(e.getQuantity());
        p.setUsedCount(e.getUsedCount());
        p.setCreatedBy(e.getCreatedBy());
        p.setStartDate(e.getStartDate());
        p.setEndDate(e.getEndDate());
        p.setActive(e.isActive());
        p.setCreatedAt(e.getCreatedAt());
        p.setUpdatedAt(e.getUpdatedAt());

        return p;
    }

    public static PromotionEntity toEntity(Promotion p) {
        if (p == null) return null;

        PromotionEntity e = new PromotionEntity();
        e.setPromoId(p.getPromoId());
        e.setRefId(p.getRefId());
        
        // refType: Enum -> String
        if (p.getRefType() != null) {
            e.setRefType(p.getRefType().name());
        }

        e.setTitle(p.getTitle());
        e.setDescription(p.getDescription());
        e.setPromoCode(p.getPromoCode());
        
        // discountType: Enum -> String
        if (p.getDiscountType() != null) {
            e.setDiscountType(p.getDiscountType().name());
        }

        e.setDiscountValue(p.getDiscountValue());
        e.setMinOrderValue(p.getMinOrderValue());
        e.setQuantity(p.getQuantity());
        e.setUsedCount(p.getUsedCount());
        e.setCreatedBy(p.getCreatedBy());
        e.setStartDate(p.getStartDate());
        e.setEndDate(p.getEndDate());
        e.setActive(p.isActive());
        e.setCreatedAt(p.getCreatedAt());
        e.setUpdatedAt(p.getUpdatedAt());

        return e;
    }
}
