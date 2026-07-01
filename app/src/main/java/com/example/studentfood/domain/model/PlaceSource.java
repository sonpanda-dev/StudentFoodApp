package com.example.studentfood.domain.model;

public enum PlaceSource {
    OSM,
    USER,
    OWNER,
    GOOGLE,
    UNKNOWN;

    public static PlaceSource fromString(String value) {
        if (value == null) return UNKNOWN;
        try {
            return PlaceSource.valueOf(value.toUpperCase());
        } catch (Exception e) {
            return UNKNOWN;
        }
    }
}