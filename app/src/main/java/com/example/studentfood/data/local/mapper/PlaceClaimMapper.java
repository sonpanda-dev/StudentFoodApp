package com.example.studentfood.data.local.mapper;

import com.example.studentfood.data.local.entity.PlaceClaimEntity;
import com.example.studentfood.domain.model.PlaceClaim;

public class PlaceClaimMapper {

    // ==========================
    // ENTITY -> DOMAIN
    // ==========================

    public static PlaceClaim toDomain(PlaceClaimEntity e) {
        if (e == null) return null;

        PlaceClaim c = new PlaceClaim();

        // ===== Base fields =====
        c.setClaimId(e.getClaimId());
        c.setOwnerId(e.getOwnerId());
        c.setPlaceId(e.getPlaceId());
        c.setNote(e.getNote());
        c.setStatus(e.getStatus());
        c.setReviewedBy(e.getReviewedBy());
        c.setRejectReason(e.getRejectReason());
        c.setCreatedAt(e.getCreatedAt());
        c.setUpdatedAt(e.getUpdatedAt());

        return c;
    }

    // ==========================
    // DOMAIN -> ENTITY
    // ==========================

    public static PlaceClaimEntity toEntity(PlaceClaim c) {
        if (c == null) return null;

        PlaceClaimEntity e = new PlaceClaimEntity();

        // ===== Base fields =====
        e.setClaimId(c.getClaimId());
        e.setOwnerId(c.getOwnerId());
        e.setPlaceId(c.getPlaceId());
        e.setNote(c.getNote());
        e.setStatus(c.getStatus());
        e.setReviewedBy(c.getReviewedBy());
        e.setRejectReason(c.getRejectReason());
        e.setCreatedAt(c.getCreatedAt());
        e.setUpdatedAt(c.getUpdatedAt());

        return e;
    }
}