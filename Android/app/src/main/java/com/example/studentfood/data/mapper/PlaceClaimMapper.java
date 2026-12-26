package com.example.studentfood.data.mapper;

import com.example.studentfood.data.dto.DtoMapUtils;
import com.example.studentfood.domain.model.place.PlaceClaim;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PlaceClaimMapper {

    // ==========================
    // DTO -> DOMAIN
    // ==========================

    public static PlaceClaim toDomain(Map<String, Object> dto) {
        Integer claimId = DtoMapUtils.intObj(dto, "claimId");
        if (dto == null || claimId == null) return null;

        PlaceClaim c = new PlaceClaim();
        c.claimId = claimId;
        c.ownerId = DtoMapUtils.str(dto, "ownerId");
        c.placeId = DtoMapUtils.str(dto, "placeId");
        c.placeName = DtoMapUtils.str(dto, "placeName");
        c.address = DtoMapUtils.str(dto, "address");
        c.phone = DtoMapUtils.str(dto, "phone");
        c.proofImage = DtoMapUtils.str(dto, "proofImage");
        List<String> proofImages = DtoMapUtils.strList(dto, "proofImages");
        c.proofImages = dto.get("proofImages") != null ? proofImages : null;
        c.note = DtoMapUtils.str(dto, "note");
        c.status = DtoMapUtils.str(dto, "status");
        c.reviewedBy = DtoMapUtils.str(dto, "reviewedBy");
        c.rejectReason = DtoMapUtils.str(dto, "rejectReason");
        c.createdAt = parseIsoInstant(DtoMapUtils.str(dto, "createdAt"));
        c.updatedAt = parseIsoInstant(DtoMapUtils.str(dto, "updatedAt"));

        return c;
    }

    // ==========================
    // DOMAIN -> REQUEST MAP
    // ==========================

    public static Map<String, Object> toRequestDto(PlaceClaim c) {
        if (c == null) return null;
        Map<String, Object> map = new HashMap<>();
        if (c.placeId != null) map.put("placeId", c.placeId);
        if (c.placeName != null) map.put("placeName", c.placeName);
        if (c.address != null) map.put("address", c.address);
        if (c.phone != null) map.put("phone", c.phone);
        if (c.proofImage != null) map.put("proofImage", c.proofImage);
        if (c.note != null) map.put("note", c.note);
        if (c.proofImages != null && !c.proofImages.isEmpty()) {
            map.put("proofImages", new ArrayList<>(c.proofImages));
        }
        return map;
    }

    private static long parseIsoInstant(String isoString) {
        if (isoString == null || isoString.trim().isEmpty()) {
            return System.currentTimeMillis();
        }
        try {
            return Instant.parse(isoString.trim()).toEpochMilli();
        } catch (Exception e) {
            try {
                return Long.parseLong(isoString.trim());
            } catch (Exception ignored) {
                return System.currentTimeMillis();
            }
        }
    }
}
