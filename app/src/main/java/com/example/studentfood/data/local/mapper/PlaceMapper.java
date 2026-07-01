package com.example.studentfood.data.local.mapper;

import com.example.studentfood.data.local.entity.PlaceEntity;
import com.example.studentfood.domain.model.Place;

public class PlaceMapper {

    // ================= ENTITY -> DOMAIN =================
    public static Place toDomain(PlaceEntity entity) {
        if (entity == null) return null;

        Place place = new Place();

        place.setPlaceId(entity.getPlaceId());
        place.setLocationId(entity.getLocationId());
        place.setOwnerId(entity.getOwnerId());

        place.setPlaceName(entity.getPlaceName());
        place.setDescription(entity.getDescription());

        place.setRating(entity.getRating());
        place.setTotalReviews(entity.getTotalReviews());

        if (entity.getPlaceType() != null)
            place.setPlaceType(Place.Type.fromString(entity.getPlaceType()));

        if (entity.getSource() != null)
            place.setSource(Place.Source.fromString(entity.getSource()));

        place.setCuisine(entity.getCuisine());
        place.setStatusNote(entity.getStatusNote());

        place.setPhone(entity.getPhone());
        place.setEmail(entity.getEmail());
        place.setWebsite(entity.getWebsite());

        place.setOpeningHours(entity.getOpeningHours());
        place.setOpenTimeMillis(entity.getOpenTimeMillis());
        place.setCloseTimeMillis(entity.getCloseTimeMillis());

        place.setPartner(entity.isPartner());
        place.setOsmTagsJson(entity.getOsmTagsJson());
        place.setActive(entity.isActive());

        place.setCreatedAt(entity.getCreatedAt());
        place.setUpdatedAt(entity.getUpdatedAt());

        place.setLat(entity.getLat());
        place.setLon(entity.getLon());

        return place;
    }

    // ================= DOMAIN -> ENTITY =================
    public static PlaceEntity toEntity(Place model) {
        if (model == null) return null;

        PlaceEntity entity = new PlaceEntity();

        entity.setPlaceId(model.getPlaceId());
        entity.setLocationId(model.getLocationId());
        entity.setOwnerId(model.getOwnerId());

        entity.setPlaceName(model.getPlaceName());
        entity.setDescription(model.getDescription());

        entity.setRating(model.getRating());
        entity.setTotalReviews(model.getTotalReviews());

        entity.setPlaceType(model.getPlaceTypeString());
        entity.setSource(model.getSourceString());

        entity.setCuisine(model.getCuisine());
        entity.setStatusNote(model.getStatusNote());

        entity.setPhone(model.getPhone());
        entity.setEmail(model.getEmail());
        entity.setWebsite(model.getWebsite());

        entity.setOpeningHours(model.getOpeningHours());
        entity.setOpenTimeMillis(model.getOpenTimeMillis());
        entity.setCloseTimeMillis(model.getCloseTimeMillis());

        entity.setPartner(model.isPartner());
        entity.setOsmTagsJson(model.getOsmTagsJson());
        entity.setActive(model.isActive());

        entity.setCreatedAt(model.getCreatedAt());
        entity.setUpdatedAt(model.getUpdatedAt());

        entity.setLat(model.getLat());
        entity.setLon(model.getLon());

        return entity;
    }
}