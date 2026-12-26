package com.example.studentfood.data.mapper;

import com.example.studentfood.data.dto.DtoMapUtils;
import com.example.studentfood.domain.model.place.Promotion;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;

public class PromotionMapper {

    public static Promotion toDomain(Map<String, Object> map) {
        if (map == null) return null;

        Promotion p = new Promotion();
        p.promoId = DtoMapUtils.str(map, "promoId");
        p.refId = DtoMapUtils.str(map, "placeId");
        p.placeName = DtoMapUtils.str(map, "placeName");
        p.refType = Promotion.PromoRefType.PLACE;
        p.title = DtoMapUtils.str(map, "title");
        p.description = DtoMapUtils.str(map, "description");
        p.dealTag = DtoMapUtils.str(map, "dealTag");
        p.conditionText = DtoMapUtils.str(map, "conditionText");
        p.promoCode = DtoMapUtils.str(map, "promoCode");

        String discountTypeStr = DtoMapUtils.str(map, "discountType");
        if (discountTypeStr != null) {
            String upper = discountTypeStr.trim().toUpperCase();
            if ("FIXED_AMOUNT".equals(upper)) {
                p.discountType = Promotion.DiscountType.FIXED;
            } else {
                try {
                    p.discountType = Promotion.DiscountType.valueOf(upper);
                } catch (IllegalArgumentException ex) {
                    p.discountType = Promotion.DiscountType.INFO;
                }
            }
        }

        p.discountValue = DtoMapUtils.dblVal(map, "discountValue", 0.0);
        p.minOrderValue = DtoMapUtils.dblVal(map, "minOrderValue", 0.0);
        p.quantity = DtoMapUtils.intVal(map, "quantity", 0);
        p.usedCount = DtoMapUtils.intVal(map, "usedCount", 0);
        p.confirmCount = DtoMapUtils.intVal(map, "confirmCount", 0);
        p.reportExpiredCount = DtoMapUtils.intVal(map, "reportExpiredCount", 0);
        p.saveCount = DtoMapUtils.intVal(map, "saveCount", 0);
        p.isSaved = DtoMapUtils.boolVal(map, "isSaved", false);
        p.myVote = DtoMapUtils.str(map, "myVote");
        p.createdByName = DtoMapUtils.str(map, "createdByName");
        p.createdByRole = DtoMapUtils.str(map, "createdByRole");
        p.startDate = parseIsoInstantOrZero(DtoMapUtils.str(map, "startDate"));
        p.endDate = parseIsoInstantOrZero(DtoMapUtils.str(map, "endDate"));
        Boolean isActive = DtoMapUtils.boolObj(map, "isActive");
        p.setActive(isActive == null || Boolean.TRUE.equals(isActive));
        p.createdAt = parseIsoInstantOrZero(DtoMapUtils.str(map, "createdAt"));
        p.updatedAt = System.currentTimeMillis();

        return p;
    }

    public static Map<String, Object> toCreateMap(Promotion p) {
        if (p == null) return null;

        String discType = p.discountType != null ? p.discountType.name() : "INFO";
        String startIso = p.startDate > 0 ? formatIsoInstant(p.startDate) : formatIsoInstant(System.currentTimeMillis());
        String endIso = p.endDate > 0 ? formatIsoInstant(p.endDate) : null;

        Map<String, Object> body = new HashMap<>();
        body.put("title", p.title);
        body.put("description", p.description);
        body.put("dealTag", p.dealTag);
        body.put("conditionText", p.conditionText);
        body.put("promoCode", p.promoCode);
        body.put("discountType", discType);
        body.put("discountValue", p.discountValue);
        body.put("minOrderValue", p.minOrderValue);
        body.put("quantity", p.quantity);
        body.put("startDate", startIso);
        body.put("endDate", endIso);
        return body;
    }

    private static long parseIsoInstantOrZero(String isoString) {
        if (isoString == null || isoString.trim().isEmpty()) {
            return 0L;
        }
        String trimmed = isoString.trim();
        try {
            return Instant.parse(trimmed).toEpochMilli();
        } catch (Exception e) {
            try {
                return LocalDateTime.parse(trimmed).toInstant(ZoneOffset.UTC).toEpochMilli();
            } catch (Exception e2) {
                try {
                    return Long.parseLong(trimmed);
                } catch (Exception ignored) {
                    return 0L;
                }
            }
        }
    }

    private static String formatIsoInstant(long millis) {
        try {
            return Instant.ofEpochMilli(millis).toString();
        } catch (Exception e) {
            return Instant.now().toString();
        }
    }
}
