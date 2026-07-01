package com.example.studentfood.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "menu_items",
        foreignKeys = {
                @ForeignKey(
                        entity = PlaceEntity.class,
                        parentColumns = "placeId",
                        childColumns = "placeId",
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = MenuCategoryEntity.class,
                        parentColumns = "menuCategoryId",
                        childColumns = "menuCategoryId",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {
                @Index("placeId"),
                @Index("menuCategoryId"),
                @Index(value = {"placeId", "menuCategoryId"}),
                @Index(value = {"placeId", "sortOrder"}),
                @Index("isAvailable"),
                @Index("isActive"),
                @Index("soldCount"),
                @Index("itemName")
        }
)
public class MenuItemEntity {

    @PrimaryKey
    @NonNull
    private String itemId;

    @NonNull
    private String placeId;

    private String menuCategoryId;

    @NonNull
    private String itemName;

    private String description;

    private double price;

    private double originalPrice;

    private int soldCount;

    private boolean isAvailable;

    private boolean isActive;

    private int sortOrder;

    private long createdAt;

    private long updatedAt;

    public MenuItemEntity() {}

    // ================= GETTERS / SETTERS =================

    public String getItemId() {
        return itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }

    public String getPlaceId() {
        return placeId;
    }

    public void setPlaceId(String placeId) {
        this.placeId = placeId;
    }

    public String getMenuCategoryId() {
        return menuCategoryId;
    }

    public void setMenuCategoryId(String menuCategoryId) {
        this.menuCategoryId = menuCategoryId;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public double getOriginalPrice() {
        return originalPrice;
    }

    public void setOriginalPrice(double originalPrice) {
        this.originalPrice = originalPrice;
    }

    public int getSoldCount() {
        return soldCount;
    }

    public void setSoldCount(int soldCount) {
        this.soldCount = soldCount;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(int sortOrder) {
        this.sortOrder = sortOrder;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }
}