package com.example.studentfood.domain.model;

public enum PlaceType {
    RESTAURANT,
    CAFE,
    STREET_FOOD,
    FAST_FOOD,
    BAR,
    UNKNOWN;

    public static PlaceType fromString(String value) {
        if (value == null) return UNKNOWN;
        try {
            return PlaceType.valueOf(value.toUpperCase());
        } catch (Exception e) {
            return UNKNOWN;
        }
    }
}