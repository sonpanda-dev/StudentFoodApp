package com.example.studentfood.data.local.mapper;

import com.example.studentfood.data.local.entity.LocationEntity;
import com.example.studentfood.domain.model.Location;

public class LocationMapper {

    // ================= ENTITY -> DOMAIN =================
    public static Location toDomain(LocationEntity entity) {
        if (entity == null) return null;

        Location location = new Location();

        location.setLocationId(entity.getLocationId());
        location.setAddress(entity.getAddress());
        location.setLatitude(entity.getLatitude());
        location.setLongitude(entity.getLongitude());
        location.setCity(entity.getCity());
        location.setZipCode(entity.getZipCode());
        location.setUpdatedAt(entity.getUpdatedAt());

        // runtime field (KHÔNG có trong DB)
        location.setDistance(0);

        return location;
    }

    // ================= DOMAIN -> ENTITY =================
    public static LocationEntity toEntity(Location model) {
        if (model == null) return null;

        LocationEntity entity = new LocationEntity();

        entity.setLocationId(model.getLocationId());
        entity.setAddress(model.getAddress());
        entity.setLatitude(model.getLatitude());
        entity.setLongitude(model.getLongitude());
        entity.setCity(model.getCity());
        entity.setZipCode(model.getZipCode());
        entity.setUpdatedAt(model.getUpdatedAt());

        return entity;
    }
}