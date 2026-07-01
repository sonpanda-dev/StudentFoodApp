package com.example.studentfood.domain.model;

import java.util.Map;

/**
 * RAW DATA FROM OVERPASS API
 */
public class PlaceOSM {

    private String osmId;
    private String type; // node | way | relation

    private double lat;
    private double lon;

    private Double centerLat;
    private Double centerLon;

    private String name;

    // OSM tags (KHÔNG ENUM)
    private String amenity;
    private String shop;
    private String tourism;
    private String cuisine;

    private String phone;
    private String website;
    private String openingHours;

    // Address
    private String houseNumber;
    private String street;
    private String city;
    private String district;
    private String country;

    private String rawTagsJson;

    public PlaceOSM(String osmId, String type, double lat, double lon, Double centerLat, Double centerLon, String name, String amenity, String shop, String tourism, String cuisine, String phone, String website, String openingHours, String houseNumber, String street, String city, String district, String country, String rawTagsJson) {
        this.osmId = osmId;
        this.type = type;
        this.lat = lat;
        this.lon = lon;
        this.centerLat = centerLat;
        this.centerLon = centerLon;
        this.name = name;
        this.amenity = amenity;
        this.shop = shop;
        this.tourism = tourism;
        this.cuisine = cuisine;
        this.phone = phone;
        this.website = website;
        this.openingHours = openingHours;
        this.houseNumber = houseNumber;
        this.street = street;
        this.city = city;
        this.district = district;
        this.country = country;
        this.rawTagsJson = rawTagsJson;
    }

    public String getOsmId() {
        return osmId;
    }

    public void setOsmId(String osmId) {
        this.osmId = osmId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public double getLat() {
        return lat;
    }

    public void setLat(double lat) {
        this.lat = lat;
    }

    public double getLon() {
        return lon;
    }

    public void setLon(double lon) {
        this.lon = lon;
    }

    public Double getCenterLat() {
        return centerLat;
    }

    public void setCenterLat(Double centerLat) {
        this.centerLat = centerLat;
    }

    public Double getCenterLon() {
        return centerLon;
    }

    public void setCenterLon(Double centerLon) {
        this.centerLon = centerLon;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAmenity() {
        return amenity;
    }

    public void setAmenity(String amenity) {
        this.amenity = amenity;
    }

    public String getShop() {
        return shop;
    }

    public void setShop(String shop) {
        this.shop = shop;
    }

    public String getTourism() {
        return tourism;
    }

    public void setTourism(String tourism) {
        this.tourism = tourism;
    }

    public String getCuisine() {
        return cuisine;
    }

    public void setCuisine(String cuisine) {
        this.cuisine = cuisine;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getWebsite() {
        return website;
    }

    public void setWebsite(String website) {
        this.website = website;
    }

    public String getOpeningHours() {
        return openingHours;
    }

    public void setOpeningHours(String openingHours) {
        this.openingHours = openingHours;
    }

    public String getHouseNumber() {
        return houseNumber;
    }

    public void setHouseNumber(String houseNumber) {
        this.houseNumber = houseNumber;
    }

    public String getStreet() {
        return street;
    }

    public void setStreet(String street) {
        this.street = street;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getRawTagsJson() {
        return rawTagsJson;
    }

    public void setRawTagsJson(String rawTagsJson) {
        this.rawTagsJson = rawTagsJson;
    }
}