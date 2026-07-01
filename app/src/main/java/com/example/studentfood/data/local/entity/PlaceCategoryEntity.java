package com.example.studentfood.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;

@Entity(
        tableName = "place_categories",
        primaryKeys = {"placeId", "categoryId"},
        foreignKeys = {
                @ForeignKey(
                        entity = PlaceEntity.class,
                        parentColumns = "placeId",
                        childColumns = "placeId",
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = CategoryEntity.class,
                        parentColumns = "categoryId",
                        childColumns = "categoryId",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {
                @Index("categoryId")
        }
)
public class PlaceCategoryEntity {

    @NonNull
    private String placeId;

    @NonNull
    private String categoryId;

    public PlaceCategoryEntity() {}

    public PlaceCategoryEntity(@NonNull String placeId, @NonNull String categoryId) {
        this.placeId = placeId;
        this.categoryId = categoryId;
    }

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
}