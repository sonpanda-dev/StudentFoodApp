package com.example.studentfood.domain.usecase.place;

import com.example.studentfood.domain.model.place.Place;
import com.example.studentfood.domain.repository.place.PlaceRepository;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;

import io.reactivex.rxjava3.core.Single;

public class GetCategoryPlacesUseCase {

    private static final int DEFAULT_LIMIT = 50;
    private static final int DEFAULT_OFFSET = 0;

    private final PlaceRepository placeRepository;

    @Inject
    public GetCategoryPlacesUseCase(PlaceRepository placeRepository) {
        this.placeRepository = placeRepository;
    }

    public Single<List<Place>> execute(String categoryId, String searchQuery) {
        Place.PlaceType type = mapCategoryIdToType(categoryId);

        Single<List<Place>> sourceSingle;

        // Ưu tiên lọc theo categoryIds từ Firebase (nếu có)
        if (categoryId != null && !categoryId.trim().isEmpty() && !isHardcodedCategory(categoryId)) {
            sourceSingle = placeRepository.getByCategoryIds(categoryId)
                    .onErrorReturnItem(new ArrayList<>());
        } else if (isMarketCategory(categoryId)) {
            // Nhóm chợ / siêu thị / cửa hàng tiện lợi
            sourceSingle = Single.zip(
                    placeRepository.getByType(Place.PlaceType.MARKET.name()),
                    placeRepository.getByType(Place.PlaceType.SUPERMARKET.name()),
                    placeRepository.getByType(Place.PlaceType.CONVENIENCE.name()),
                    (list1, list2, list3) -> {
                        List<Place> combined = new ArrayList<>();
                        combined.addAll(list1);
                        combined.addAll(list2);
                        combined.addAll(list3);
                        return combined;
                    }
            ).onErrorReturnItem(new ArrayList<>());
        } else if (type != null) {
            sourceSingle = placeRepository.getByType(type.name());
        } else if (searchQuery != null && !searchQuery.trim().isEmpty()) {
            sourceSingle = placeRepository.search(searchQuery.trim(), DEFAULT_LIMIT, DEFAULT_OFFSET);
        } else {
            sourceSingle = placeRepository.getActiveApproved(DEFAULT_LIMIT, DEFAULT_OFFSET);
        }

        // Lọc bổ sung trong bộ nhớ nếu vừa chọn Category vừa nhập từ khóa tìm kiếm
        return sourceSingle.map(source -> {
            List<Place> result = new ArrayList<>();
            for (Place place : source) {
                if (matchesSearch(place, searchQuery)) {
                    result.add(place);
                }
            }
            return result;
        });
    }

    private Place.PlaceType mapCategoryIdToType(String categoryId) {
        if (categoryId == null) return null;

        return switch (categoryId.toLowerCase()) {
            case "res", "restaurant" -> Place.PlaceType.RESTAURANT;
            case "cafe", "drink" -> Place.PlaceType.CAFE;
            case "street_food", "streetfood" -> Place.PlaceType.STREET_FOOD;
            case "fastfood", "fast_food" -> Place.PlaceType.FAST_FOOD;
            case "canteen" -> Place.PlaceType.CANTEEN;
            case "bakery" -> Place.PlaceType.BAKERY;
            case "market", "supermarket", "cat_market_1", "cat_market_2", "cat_market_3", "cat_22" -> Place.PlaceType.MARKET;
            case "vending" -> Place.PlaceType.VENDING;
            default -> null;
        };
    }

    private boolean isMarketCategory(String categoryId) {
        if (categoryId == null) return false;
        String value = categoryId.toLowerCase();
        return "market".equals(value) || "supermarket".equals(value) || "cat_market_1".equals(value) || "cat_market_2".equals(value) || "cat_market_3".equals(value) || "cat_22".equals(value);
    }

    private boolean isHardcodedCategory(String categoryId) {
        if (categoryId == null) return false;
        String value = categoryId.toLowerCase();
        return switch (value) {
            case "res", "restaurant", "cafe", "drink", "street_food", "streetfood",
                 "fastfood", "fast_food", "canteen", "bakery", "market", "supermarket", "cat_market_1", "cat_market_2", "cat_market_3", "cat_22", "vending" -> true;
            default -> false;
        };
    }

    private boolean matchesSearch(Place place, String searchQuery) {
        if (searchQuery == null || searchQuery.trim().isEmpty()) return true;
        if (place == null) return false;

        String query = searchQuery.trim().toLowerCase();
        return contains(place.name, query)
                || contains(place.description, query)
                || contains(place.cuisine, query)
                || contains(place.statusNote, query)
                || contains(place.address, query);
    }

    private boolean contains(String source, String query) {
        return source != null && source.toLowerCase().contains(query);
    }
}