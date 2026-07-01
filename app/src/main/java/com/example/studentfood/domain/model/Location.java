package com.example.studentfood.domain.model;

import android.os.Parcel;
import android.os.Parcelable;
import java.io.Serializable;

/**
 * Location: Pure domain model (KHÔNG phụ thuộc User/Place)
 */
public class Location implements Parcelable, Serializable {

    // ================== CORE DB FIELDS ==================
    private String locationId;
    private double latitude;
    private double longitude;
    private String address;
    private String city;
    private String zipCode;
    private long updatedAt;

    // ================== RUNTIME FIELD ==================
    private double distance; // km (không lưu DB)

    // ================== CONSTRUCTOR ==================
    public Location() {
        this.latitude = 0.0;
        this.longitude = 0.0;
        this.city = "Hà Nội";
    }

    public Location(String locationId,
                    double latitude,
                    double longitude,
                    String address,
                    String city,
                    String zipCode,
                    long updatedAt) {
        this.locationId = locationId;
        this.latitude = latitude;
        this.longitude = longitude;
        this.address = address;
        this.city = city;
        this.zipCode = zipCode;
        this.updatedAt = updatedAt;
    }

    // ================== GETTERS / SETTERS ==================

    public String getLocationId() {
        return locationId;
    }

    public void setLocationId(String locationId) {
        this.locationId = locationId;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getZipCode() {
        return zipCode;
    }

    public void setZipCode(String zipCode) {
        this.zipCode = zipCode;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }

    public double getDistance() {
        return distance;
    }

    public void setDistance(double distance) {
        this.distance = distance;
    }

    // ================== BUSINESS METHOD ==================

    public String getDistanceDisplay() {
        if (distance < 1) {
            return (int) (distance * 1000) + " m";
        }
        return String.format("%.1f km", distance);
    }

    public double calculateDistanceFrom(double lat, double lon) {
        float[] results = new float[1];

        android.location.Location.distanceBetween(
                this.latitude,
                this.longitude,
                lat,
                lon,
                results
        );

        this.distance = results[0] / 1000.0;
        return this.distance;
    }

    @Override
    public String toString() {
        return address + (city != null ? ", " + city : "");
    }

    // ================== PARCELABLE ==================

    protected Location(Parcel in) {
        locationId = in.readString();
        latitude = in.readDouble();
        longitude = in.readDouble();
        address = in.readString();
        city = in.readString();
        zipCode = in.readString();
        updatedAt = in.readLong();
        distance = in.readDouble();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(locationId);
        dest.writeDouble(latitude);
        dest.writeDouble(longitude);
        dest.writeString(address);
        dest.writeString(city);
        dest.writeString(zipCode);
        dest.writeLong(updatedAt);
        dest.writeDouble(distance);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<Location> CREATOR = new Creator<Location>() {
        @Override
        public Location createFromParcel(Parcel in) {
            return new Location(in);
        }

        @Override
        public Location[] newArray(int size) {
            return new Location[size];
        }
    };
}