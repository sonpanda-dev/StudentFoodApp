package com.example.studentfood.domain.model;

/**
 * Model Owner: Chủ quán ăn.
 */
public class Owner extends User {

    // ================== PERSISTENCE PROPERTIES (DB) ==================
    private String businessLicense; 
    private boolean isVerified;     

    // Runtime / Cache fields
    private String placeId;    // Linked via Place table
    private float ratingAverage;    // From stats

    public Owner() {
        super();
    }

    // ================== GETTERS & SETTERS ==================

    public String getBusinessLicense() { return businessLicense; }
    public void setBusinessLicense(String businessLicense) { this.businessLicense = businessLicense; }

    public boolean isVerified() { return isVerified; }
    public void setVerified(boolean verified) { isVerified = verified; }

    public String getPlaceId() { return placeId; }
    public void setPlaceId(String placeId) { this.placeId = placeId; }

    public String getRestaurantId() { return placeId; }
    public void setRestaurantId(String restaurantId) { this.placeId = restaurantId; }
    public void setRatingAverage(float ratingAverage) { this.ratingAverage = ratingAverage; }

    @Override
    public String toString() {
        return "Owner{" + "businessLicense='" + businessLicense + '\'' + ", isVerified=" + isVerified + '}';
    }
}
