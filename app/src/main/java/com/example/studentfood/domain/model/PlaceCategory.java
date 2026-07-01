package com.example.studentfood.domain.model;

import java.io.Serializable;

/**
 * Domain model: mapping giữa Place và Category
 * Dùng cho business logic, không phụ thuộc Room
 */
public class PlaceCategory implements Serializable {

    private String placeId;
    private String categoryId;

    public PlaceCategory() {
    }

    public PlaceCategory(String placeId, String categoryId) {
        this.placeId = placeId;
        this.categoryId = categoryId;
    }

    // ================= GETTERS / SETTERS =================

    public String getPlaceId() {
        return placeId;
    }

    public void setPlaceId(String placeId) {
        this.placeId = placeId;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }

    @Override
    public String toString() {
        return "PlaceCategory{" +
                "placeId='" + placeId + '\'' +
                ", categoryId='" + categoryId + '\'' +
                '}';
    }
}