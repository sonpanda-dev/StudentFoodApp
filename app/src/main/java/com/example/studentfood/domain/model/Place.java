package com.example.studentfood.domain.model;

import android.os.Parcel;
import android.os.Parcelable;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class Place implements Parcelable, Serializable {

    // ================== ENUMS ==================
    public enum Type {
        RESTAURANT, CAFE, STREET_FOOD, CANTEEN, BAKERY, FAST_FOOD, MARKET, SUPERMARKET, CONVENIENCE, VENDING, UNKNOWN;
        public static Type fromString(String val) {
            try { return Type.valueOf(val); } catch (Exception e) { return RESTAURANT; }
        }
    }

    public enum PlaceType {
        RESTAURANT("Nha hang"),
        CAFE("Cafe"),
        MARKET("Cho"),
        SUPERMARKET("Sieu thi"),
        CONVENIENCE("Cua hang tien loi"),
        FAST_FOOD("Do an nhanh"),
        VENDING("May ban hang"),
        UNKNOWN("Khac");

        private final String displayName;

        PlaceType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    public enum Source {
        INTERNAL, OSM, GOOGLE;
        public static Source fromString(String val) {
            try { return Source.valueOf(val); } catch (Exception e) { return INTERNAL; }
        }
    }

    // ================== PERSISTENCE PROPERTIES ==================
    private String placeId;
    private String locationId;
    private String ownerId;
    private String placeName;
    private String description;
    private float rating;
    private int totalReviews;
    private Type placeType;
    private Source source;
    private String cuisine;
    private String statusNote;
    private String phone;
    private String email;
    private String website;
    private String openingHours;
    private long openTimeMillis;
    private long closeTimeMillis;
    private boolean isPartner;
    private String osmTagsJson;
    private boolean isActive;
    private long createdAt;
    private long updatedAt;

    private Double lat;
    private Double lon;

    private float minPrice;
    private float maxPrice;

    // ================== RUNTIME FIELDS ==================
    private Location location;
    private List<Image> images = new ArrayList<>();
    private Map<String, String> osmTags;
    private double distance;

    public Place() {
        long now = System.currentTimeMillis();
        this.createdAt = now;
        this.updatedAt = now;
        this.isActive = true;
        this.placeType = Type.RESTAURANT;
        this.source = Source.INTERNAL;
    }

    // ================== GETTERS & SETTERS ==================
    public Double getLat() {
        return lat;
    }

    public void setLat(Double lat) {
        this.lat = lat;
    }

    public Double getLon() {
        return lon;
    }

    public void setLon(Double lon) {
        this.lon = lon;
    }

    public float getMinPrice() {
        return minPrice;
    }

    public void setMinPrice(float minPrice) {
        this.minPrice = minPrice;
    }

    public float getMaxPrice() {
        return maxPrice;
    }

    public void setMaxPrice(float maxPrice) {
        this.maxPrice = maxPrice;
    }

    public String getPlaceId() { return placeId; }
    public void setPlaceId(String placeId) { this.placeId = placeId; }
    public String getLocationId() { return locationId; }
    public void setLocationId(String locationId) { this.locationId = locationId; }
    public String getOwnerId() { return ownerId; }
    public void setOwnerId(String ownerId) { this.ownerId = ownerId; }
    public String getPlaceName() { return placeName; }
    public void setPlaceName(String placeName) { this.placeName = placeName; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public float getRating() { return rating; }
    public void setRating(float rating) { this.rating = rating; }
    public int getTotalReviews() { return totalReviews; }
    public void setTotalReviews(int totalReviews) { this.totalReviews = totalReviews; }
    
    public Type getPlaceType() { return placeType; }
    public void setPlaceType(Type placeType) { this.placeType = placeType; }
    public String getPlaceTypeString() { return placeType != null ? placeType.name() : Type.RESTAURANT.name(); }

    public Source getSource() { return source; }
    public void setSource(Source source) { this.source = source; }
    public String getSourceString() { return source != null ? source.name() : Source.INTERNAL.name(); }

    public String getCuisine() { return cuisine; }
    public void setCuisine(String cuisine) { this.cuisine = cuisine; }
    public String getStatusNote() { return statusNote; }
    public void setStatusNote(String statusNote) { this.statusNote = statusNote; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }
    public String getOpeningHours() { return openingHours; }
    public void setOpeningHours(String openingHours) { this.openingHours = openingHours; }
    public long getOpenTimeMillis() { return openTimeMillis; }
    public void setOpenTimeMillis(long openTimeMillis) { this.openTimeMillis = openTimeMillis; }
    public long getCloseTimeMillis() { return closeTimeMillis; }
    public void setCloseTimeMillis(long closeTimeMillis) { this.closeTimeMillis = closeTimeMillis; }
    public boolean isPartner() { return isPartner; }
    public void setPartner(boolean partner) { isPartner = partner; }
    public String getOsmTagsJson() { return osmTagsJson; }
    public void setOsmTagsJson(String osmTagsJson) { this.osmTagsJson = osmTagsJson; }
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }
    public Location getLocation() { return location; }
    public void setLocation(Location location) { this.location = location; }
    public List<Image> getImages() { return images; }
    public void setImages(List<Image> images) { this.images = images; }
    public Map<String, String> getOsmTags() { return osmTags; }
    public void setOsmTags(Map<String, String> osmTags) { this.osmTags = osmTags; }

    // ================== LEGACY UI COMPATIBILITY ==================
    public String getId() { return getPlaceId(); }
    public void setId(String id) { setPlaceId(id); }
    public String getName() { return getPlaceName(); }
    public void setName(String name) { setPlaceName(name); }

    public PlaceType getType() {
        if (placeType == null) return PlaceType.UNKNOWN;
        switch (placeType) {
            case RESTAURANT:
                return PlaceType.RESTAURANT;
            case CAFE:
                return PlaceType.CAFE;
            case FAST_FOOD:
                return PlaceType.FAST_FOOD;
            case MARKET:
                return PlaceType.MARKET;
            case SUPERMARKET:
                return PlaceType.SUPERMARKET;
            case CONVENIENCE:
                return PlaceType.CONVENIENCE;
            case VENDING:
                return PlaceType.VENDING;
            default:
                return PlaceType.UNKNOWN;
        }
    }

    public void setType(PlaceType type) {
        if (type == null) {
            placeType = Type.UNKNOWN;
            return;
        }
        switch (type) {
            case RESTAURANT:
                placeType = Type.RESTAURANT;
                break;
            case CAFE:
                placeType = Type.CAFE;
                break;
            case FAST_FOOD:
                placeType = Type.FAST_FOOD;
                break;
            case MARKET:
                placeType = Type.MARKET;
                break;
            case SUPERMARKET:
                placeType = Type.SUPERMARKET;
                break;
            case CONVENIENCE:
                placeType = Type.CONVENIENCE;
                break;
            case VENDING:
                placeType = Type.VENDING;
                break;
            default:
                placeType = Type.UNKNOWN;
                break;
        }
    }

    public double getLatitude() {
        if (lat != null) return lat;
        return location != null ? location.getLatitude() : 0;
    }

    public void setLatitude(double latitude) {
        this.lat = latitude;
    }

    public double getLongitude() {
        if (lon != null) return lon;
        return location != null ? location.getLongitude() : 0;
    }

    public void setLongitude(double longitude) {
        this.lon = longitude;
    }

    public String getAddress() {
        return location != null ? location.getAddress() : null;
    }

    public String getShortSummary() {
        return description;
    }

    public double getDistance() {
        return distance;
    }

    public void setDistance(double distance) {
        this.distance = distance;
    }

    public void calculateDistance(double userLat, double userLng) {
        double placeLat = getLatitude();
        double placeLng = getLongitude();
        if (userLat == 0 || userLng == 0 || placeLat == 0 || placeLng == 0) {
            distance = 0;
            return;
        }

        float[] result = new float[1];
        android.location.Location.distanceBetween(userLat, userLng, placeLat, placeLng, result);
        distance = result[0] / 1000.0;
    }

    public String getDistanceDisplay() {
        if (distance <= 0) return "";
        return String.format(java.util.Locale.getDefault(), "%.1f km", distance);
    }

    public boolean isCurrentlyOpen() {
        if (openTimeMillis == 0 && closeTimeMillis == 0) return true;

        java.util.Calendar calendar = java.util.Calendar.getInstance();
        long now = (calendar.get(java.util.Calendar.HOUR_OF_DAY) * 60L * 60L * 1000L)
                + (calendar.get(java.util.Calendar.MINUTE) * 60L * 1000L);

        if (openTimeMillis <= closeTimeMillis) {
            return now >= openTimeMillis && now <= closeTimeMillis;
        }
        return now >= openTimeMillis || now <= closeTimeMillis;
    }

    public String getFormattedPriceRange() {
        if (minPrice > 0 && maxPrice > 0) {
            return String.format(java.util.Locale.getDefault(), "%,.0fđ - %,.0fđ", minPrice, maxPrice);
        }
        return "";
    }

    public String getFormattedPrice() {
        return getFormattedPriceRange();
    }

    public String getBrand() {
        return null;
    }

    public String getImageUrl() {
        List<String> urls = getImageUrls();
        return (urls != null && !urls.isEmpty()) ? urls.get(0) : null;
    }

    public String getAvatarUrl() {
        return getImageUrl();
    }

    public List<String> getBannerUrls() {
        return getImageUrls();
    }

    public List<String> getImageUrls() {
        List<String> urls = new ArrayList<>();
        if (images == null) return urls;
        for (Image image : images) {
            if (image != null && image.getImageValue() != null) {
                urls.add(image.getImageValue());
            }
        }
        return urls;
    }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Place)) return false;
        Place place = (Place) o;
        return Objects.equals(placeId, place.placeId);
    }
    @Override public int hashCode() { return Objects.hash(placeId); }

    // ================== PARCELABLE ==================
    protected Place(Parcel in) {
        placeId = in.readString();
        locationId = in.readString();
        ownerId = in.readString();
        placeName = in.readString();
        description = in.readString();
        rating = in.readFloat();
        totalReviews = in.readInt();
        placeType = Type.fromString(in.readString());
        source = Source.fromString(in.readString());
        cuisine = in.readString();
        statusNote = in.readString();
        phone = in.readString();
        email = in.readString();
        website = in.readString();
        openingHours = in.readString();
        openTimeMillis = in.readLong();
        closeTimeMillis = in.readLong();
        isPartner = in.readByte() != 0;
        osmTagsJson = in.readString();
        isActive = in.readByte() != 0;
        createdAt = in.readLong();
        updatedAt = in.readLong();
        minPrice = in.readFloat();
        maxPrice = in.readFloat();
        location = in.readParcelable(Location.class.getClassLoader());
        images = in.createTypedArrayList(Image.CREATOR);
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(placeId);
        dest.writeString(locationId);
        dest.writeString(ownerId);
        dest.writeString(placeName);
        dest.writeString(description);
        dest.writeFloat(rating);
        dest.writeInt(totalReviews);
        dest.writeString(getPlaceTypeString());
        dest.writeString(getSourceString());
        dest.writeString(cuisine);
        dest.writeString(statusNote);
        dest.writeString(phone);
        dest.writeString(email);
        dest.writeString(website);
        dest.writeString(openingHours);
        dest.writeLong(openTimeMillis);
        dest.writeLong(closeTimeMillis);
        dest.writeByte((byte) (isPartner ? 1 : 0));
        dest.writeString(osmTagsJson);
        dest.writeByte((byte) (isActive ? 1 : 0));
        dest.writeLong(createdAt);
        dest.writeLong(updatedAt);
        dest.writeFloat(minPrice);
        dest.writeFloat(maxPrice);
        dest.writeParcelable(location, flags);
        dest.writeTypedList(images);
    }

    @Override public int describeContents() { return 0; }
    public static final Creator<Place> CREATOR = new Creator<Place>() {
        @Override public Place createFromParcel(Parcel in) { return new Place(in); }
        @Override public Place[] newArray(int size) { return new Place[size]; }
    };
}
