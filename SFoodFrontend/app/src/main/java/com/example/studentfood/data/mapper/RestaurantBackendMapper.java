package com.example.studentfood.data.mapper;

import com.example.studentfood.data.dto.DtoMapUtils;
import com.example.studentfood.domain.model.common.Image;
import com.example.studentfood.domain.model.place.Place;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class RestaurantBackendMapper {

    public static Place toDomain(Map<String, Object> dto) {
        if (dto == null) return null;

        Place place = new Place();
        place.placeId = DtoMapUtils.str(dto, "placeId");
        place.name = DtoMapUtils.str(dto, "name");
        place.address = DtoMapUtils.str(dto, "address");
        place.lat = DtoMapUtils.dblObj(dto, "latitude");
        place.lon = DtoMapUtils.dblObj(dto, "longitude");
        place.type = Place.PlaceType.fromString(DtoMapUtils.str(dto, "type"));
        place.cuisine = DtoMapUtils.str(dto, "cuisine");

        Double ratingVal = DtoMapUtils.dblObj(dto, "rating");
        if (ratingVal == null) ratingVal = DtoMapUtils.dblObj(dto, "ratingAverage");
        place.rating = ratingVal != null ? ratingVal.floatValue() : 0.0f;

        Integer totalReviewsVal = DtoMapUtils.intObj(dto, "totalReviews");
        if (totalReviewsVal == null) totalReviewsVal = DtoMapUtils.intObj(dto, "reviewCount");
        place.totalReviews = totalReviewsVal != null ? totalReviewsVal : 0;

        place.checkInCount = DtoMapUtils.intVal(dto, "checkInCount", 0);
        place.description = DtoMapUtils.str(dto, "description");

        Double minPriceVal = DtoMapUtils.dblObj(dto, "minPrice");
        if (minPriceVal == null) minPriceVal = DtoMapUtils.dblObj(dto, "priceMin");
        place.minPrice = minPriceVal != null ? minPriceVal.floatValue() : 0.0f;

        Double maxPriceVal = DtoMapUtils.dblObj(dto, "maxPrice");
        if (maxPriceVal == null) maxPriceVal = DtoMapUtils.dblObj(dto, "priceMax");
        place.maxPrice = maxPriceVal != null ? maxPriceVal.floatValue() : 0.0f;

        String phone = DtoMapUtils.str(dto, "phone");
        if (phone == null) phone = DtoMapUtils.str(dto, "phoneNumber");
        place.phone = phone;

        place.website = DtoMapUtils.str(dto, "website");
        place.openingHours = DtoMapUtils.str(dto, "openingHours");
        place.openTime = DtoMapUtils.str(dto, "openTime");
        place.closeTime = DtoMapUtils.str(dto, "closeTime");
        place.is24h = DtoMapUtils.boolVal(dto, "is24h", false);
        place.groupFriendly = DtoMapUtils.boolVal(dto, "groupFriendly", false);
        place.studyFriendly = DtoMapUtils.boolVal(dto, "studyFriendly", false);
        place.statusNote = DtoMapUtils.str(dto, "statusNote");

        Boolean isActiveVal = DtoMapUtils.boolObj(dto, "isActive");
        if (isActiveVal == null) isActiveVal = DtoMapUtils.boolObj(dto, "active");
        place.isActive = isActiveVal != null ? isActiveVal : true;

        place.isPartner = DtoMapUtils.boolVal(dto, "isPartner", false);
        place.verificationStatus = parseVerificationStatus(DtoMapUtils.str(dto, "verificationStatus"));

        String spotType = DtoMapUtils.str(dto, "spotType");
        place.spotType = spotType != null ? spotType : "FIXED_SHOP";
        place.landmarkHint = DtoMapUtils.str(dto, "landmarkHint");

        if (dto.get("timeSlots") != null) {
            place.setTimeSlots(DtoMapUtils.strList(dto, "timeSlots"));
        }
        place.liveStatus = DtoMapUtils.str(dto, "liveStatus");
        place.liveStatusUpdatedAt = DtoMapUtils.str(dto, "liveStatusUpdatedAt");
        place.liveStatusReporterName = DtoMapUtils.str(dto, "liveStatusReporterName");
        applyActiveDeal(place, DtoMapUtils.subMap(dto, "activeDeal"));

        if (dto.get("amenities") != null) {
            place.setAmenities(DtoMapUtils.strList(dto, "amenities"));
        }
        if (dto.get("categoryIds") != null) {
            place.setCategoryIds(DtoMapUtils.strList(dto, "categoryIds"));
        }
        if (dto.get("categoryNames") != null) {
            place.setCategoryNames(DtoMapUtils.strList(dto, "categoryNames"));
        }

        List<String> photos = DtoMapUtils.strList(dto, "photos");
        if (!photos.isEmpty()) {
            List<Image> images = new ArrayList<>();
            for (String photoUrl : photos) {
                if (photoUrl != null && !photoUrl.isEmpty()) {
                    Image img = new Image();
                    img.setImageValue(photoUrl);
                    img.source = Image.ImageSource.URL;
                    img.refId = place.placeId;
                    images.add(img);
                }
            }
            place.setImages(images);
        } else {
            String featuredImage = resolveFeaturedImage(dto);
            if (featuredImage != null && !featuredImage.isEmpty()) {
                List<Image> images = new ArrayList<>();
                Image img = new Image();
                img.setImageValue(featuredImage);
                img.source = Image.ImageSource.URL;
                img.refId = place.placeId;
                images.add(img);
                place.setImages(images);
            }
        }

        return place;
    }

    public static List<Place> toDomainList(List<Map<String, Object>> dtos) {
        List<Place> list = new ArrayList<>();
        if (dtos == null) return list;
        for (Map<String, Object> dto : dtos) {
            Place p = toDomain(dto);
            if (p != null) list.add(p);
        }
        return list;
    }

    private static String resolveFeaturedImage(Map<String, Object> dto) {
        String featuredImage = DtoMapUtils.str(dto, "featuredImage");
        if (featuredImage == null || featuredImage.isEmpty()) {
            featuredImage = DtoMapUtils.str(dto, "coverPhotoUrl");
        }
        if (featuredImage != null && !featuredImage.isEmpty()) return featuredImage;
        String coverUrl = DtoMapUtils.str(dto, "coverUrl");
        if (coverUrl != null && !coverUrl.isEmpty()) return coverUrl;
        return DtoMapUtils.str(dto, "avatarUrl");
    }

    private static void applyActiveDeal(Place place, Map<String, Object> deal) {
        if (place == null || deal == null) return;
        place.activeDealId = DtoMapUtils.str(deal, "promoId");
        place.activeDealTitle = DtoMapUtils.str(deal, "title");
        place.activeDealDiscountType = DtoMapUtils.str(deal, "discountType");
        place.activeDealDiscountValue = DtoMapUtils.dblVal(deal, "discountValue", 0.0);
        place.activeDealEndDate = DtoMapUtils.str(deal, "endDate");
    }

    private static Place.VerificationStatus parseVerificationStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            return Place.VerificationStatus.APPROVED;
        }
        try {
            return Place.VerificationStatus.valueOf(status.trim().toUpperCase());
        } catch (Exception e) {
            return Place.VerificationStatus.APPROVED;
        }
    }
}
