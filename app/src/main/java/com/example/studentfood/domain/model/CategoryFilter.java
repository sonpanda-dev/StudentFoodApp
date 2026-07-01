package com.example.studentfood.domain.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Model chứa các tiêu chí lọc cho danh mục sản phẩm/cửa hàng.
 * Được sử dụng để truyền dữ liệu giữa Activity và ViewModel/Repository.
 * Tuân thủ Clean Architecture: thuộc lớp Domain Model.
 */
public class CategoryFilter implements Serializable {

    private float minPrice;
    private float maxPrice;
    private float minRating;
    private int sortMode; // 0: Mặc định, 1: Rẻ nhất, 2: Bán chạy, 3: Gần nhất, 4: Đánh giá cao

    // Additional boolean filters
    private boolean isPartner;
    private boolean isOpenOnly;
    private boolean isWifiOnly;
    private boolean isParkingOnly;
    private boolean isDeliveryOnly;
    private boolean isStudentFavOnly;
    private boolean isNightFoodOnly;

    public CategoryFilter() {
        reset();
    }

    public void reset() {
        this.minPrice = 0;
        this.maxPrice = Float.MAX_VALUE;
        this.minRating = 0;
        this.sortMode = 0;
        this.isPartner = false;
        this.isOpenOnly = false;
        this.isWifiOnly = false;
        this.isParkingOnly = false;
        this.isDeliveryOnly = false;
        this.isStudentFavOnly = false;
        this.isNightFoodOnly = false;
    }

    // Getters and Setters
    public float getMinPrice() { return minPrice; }
    public void setMinPrice(float minPrice) { this.minPrice = minPrice; }

    public float getMaxPrice() { return maxPrice; }
    public void setMaxPrice(float maxPrice) { this.maxPrice = maxPrice; }

    public float getMinRating() { return minRating; }
    public void setMinRating(float minRating) { this.minRating = minRating; }

    public int getSortMode() { return sortMode; }
    public void setSortMode(int sortMode) { this.sortMode = sortMode; }

    public boolean isPartner() { return isPartner; }
    public void setPartner(boolean partner) { isPartner = partner; }

    public boolean isOpenOnly() { return isOpenOnly; }
    public void setOpenOnly(boolean openOnly) { isOpenOnly = openOnly; }

    public boolean isWifiOnly() { return isWifiOnly; }
    public void setWifiOnly(boolean wifiOnly) { isWifiOnly = wifiOnly; }

    public boolean isParkingOnly() { return isParkingOnly; }
    public void setParkingOnly(boolean parkingOnly) { isParkingOnly = parkingOnly; }

    public boolean isDeliveryOnly() { return isDeliveryOnly; }
    public void setDeliveryOnly(boolean deliveryOnly) { isDeliveryOnly = deliveryOnly; }

    public boolean isStudentFavOnly() { return isStudentFavOnly; }
    public void setStudentFavOnly(boolean studentFavOnly) { isStudentFavOnly = studentFavOnly; }

    public boolean isNightFoodOnly() { return isNightFoodOnly; }
    public void setNightFoodOnly(boolean nightFoodOnly) { isNightFoodOnly = nightFoodOnly; }

    /**
     * Kiểm tra xem bộ lọc có đang ở trạng thái mặc định hay không
     */
    public boolean isDefault() {
        return minPrice == 0 &&
                maxPrice == Float.MAX_VALUE &&
                minRating == 0 &&
                sortMode == 0 &&
                !isPartner &&
                !isOpenOnly &&
                !isWifiOnly &&
                !isParkingOnly &&
                !isDeliveryOnly &&
                !isStudentFavOnly &&
                !isNightFoodOnly;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CategoryFilter that = (CategoryFilter) o;
        return Float.compare(that.minPrice, minPrice) == 0 &&
                Float.compare(that.maxPrice, maxPrice) == 0 &&
                Float.compare(that.minRating, minRating) == 0 &&
                sortMode == that.sortMode &&
                isPartner == that.isPartner &&
                isOpenOnly == that.isOpenOnly &&
                isWifiOnly == that.isWifiOnly &&
                isParkingOnly == that.isParkingOnly &&
                isDeliveryOnly == that.isDeliveryOnly &&
                isStudentFavOnly == that.isStudentFavOnly &&
                isNightFoodOnly == that.isNightFoodOnly;
    }

    @Override
    public int hashCode() {
        return Objects.hash(minPrice, maxPrice, minRating, sortMode, isPartner, isOpenOnly, isWifiOnly, isParkingOnly, isDeliveryOnly, isStudentFavOnly, isNightFoodOnly);
    }

    @Override
    public String toString() {
        return "CategoryFilter{" +
                "minPrice=" + minPrice +
                ", maxPrice=" + maxPrice +
                ", minRating=" + minRating +
                ", sortMode=" + sortMode +
                ", isPartner=" + isPartner +
                ", isOpenOnly=" + isOpenOnly +
                ", isWifiOnly=" + isWifiOnly +
                ", isParkingOnly=" + isParkingOnly +
                ", isDeliveryOnly=" + isDeliveryOnly +
                ", isStudentFavOnly=" + isStudentFavOnly +
                ", isNightFoodOnly=" + isNightFoodOnly +
                '}';
    }
}
