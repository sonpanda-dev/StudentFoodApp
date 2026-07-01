package com.example.studentfood.domain.usecase;

import com.example.studentfood.domain.model.Place;
import com.example.studentfood.domain.repository.PlaceRepository;

import java.util.ArrayList;
import java.util.List;

import io.reactivex.rxjava3.core.Single;

public class GetCategoryPlacesUseCase {

    private final PlaceRepository placeRepository;

    public GetCategoryPlacesUseCase(PlaceRepository placeRepository) {
        this.placeRepository = placeRepository;
    }

    public Single<List<Place>> execute(String categoryId, String searchQuery) {
        Place.Type type = mapCategoryIdToType(categoryId);

        Single<List<Place>> sourceSingle;

        if (isMarketCategory(categoryId)) {
            sourceSingle = Single.zip(
                    placeRepository.getActiveByType(Place.Type.MARKET.name()),
                    placeRepository.getActiveByType(Place.Type.SUPERMARKET.name()),
                    placeRepository.getActiveByType(Place.Type.CONVENIENCE.name()),
                    (list1, list2, list3) -> {
                        List<Place> combined = new ArrayList<>();
                        combined.addAll(list1);
                        combined.addAll(list2);
                        combined.addAll(list3);
                        return combined;
                    }
            );
        } else if (type != null) {
            sourceSingle = placeRepository.getActiveByType(type.name());
        } else if (searchQuery != null && !searchQuery.trim().isEmpty()) {
            sourceSingle = placeRepository.search(searchQuery.trim());
        } else {
            sourceSingle = placeRepository.getActive();
        }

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

    private Place.Type mapCategoryIdToType(String categoryId) {
        if (categoryId == null) return null;

        switch (categoryId.toLowerCase()) {
            case "res":
            case "restaurant":
                return Place.Type.RESTAURANT;
            case "cafe":
            case "drink":
                return Place.Type.CAFE;
            case "fastfood":
            case "fast_food":
                return Place.Type.FAST_FOOD;
            case "market":
            case "supermarket":
                return Place.Type.MARKET;
            case "vending":
                return Place.Type.VENDING;
            default:
                return null;
        }
    }

    private boolean isMarketCategory(String categoryId) {
        if (categoryId == null) return false;
        String value = categoryId.toLowerCase();
        return "market".equals(value) || "supermarket".equals(value);
    }

    private boolean matchesSearch(Place place, String searchQuery) {
        if (searchQuery == null || searchQuery.trim().isEmpty()) return true;
        if (place == null) return false;

        String query = searchQuery.trim().toLowerCase();
        return contains(place.getPlaceName(), query)
                || contains(place.getDescription(), query)
                || contains(place.getCuisine(), query)
                || contains(place.getStatusNote(), query)
                || contains(place.getAddress(), query);
    }

    private boolean contains(String source, String query) {
        return source != null && source.toLowerCase().contains(query);
    }
}
