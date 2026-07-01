package com.example.studentfood.data.local.mapper;

import com.example.studentfood.data.local.entity.MealReceiptEntity;
import com.example.studentfood.domain.model.MealReceipt;

public class MealReceiptMapper {

    public static MealReceipt toDomain(MealReceiptEntity e) {
        if (e == null) return null;

        MealReceipt r = new MealReceipt();
        r.setReceiptId(e.getReceiptId());
        r.setUserId(e.getUserId());
        r.setPlaceId(e.getPlaceId());
        r.setAmount(e.getAmount());
        r.setNote(e.getNote());
        
        // Chuyển String (DB) -> Enum (Domain)
        if (e.getMealType() != null) {
            try {
                r.setMealType(MealReceipt.MealType.valueOf(e.getMealType()));
            } catch (IllegalArgumentException ex) {
                r.setMealType(MealReceipt.MealType.OTHER);
            }
        }

        r.setGroupSize(e.getGroupSize());
        r.setVisitDate(e.getVisitDate());
        r.setCreatedAt(e.getCreatedAt());

        return r;
    }

    public static MealReceiptEntity toEntity(MealReceipt r) {
        if (r == null) return null;

        MealReceiptEntity e = new MealReceiptEntity();
        e.setReceiptId(r.getReceiptId());
        e.setUserId(r.getUserId());
        e.setPlaceId(r.getPlaceId());
        e.setAmount(r.getAmount());
        e.setNote(r.getNote());
        
        // Chuyển Enum (Domain) -> String (DB)
        if (r.getMealType() != null) {
            e.setMealType(r.getMealType().name());
        }

        e.setGroupSize(r.getGroupSize());
        e.setVisitDate(r.getVisitDate());
        e.setCreatedAt(r.getCreatedAt());

        return e;
    }
}
