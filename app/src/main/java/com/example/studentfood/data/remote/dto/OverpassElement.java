package com.example.studentfood.data.remote.dto;

import com.google.gson.annotations.SerializedName;
import java.util.Map;

public class OverpassElement {

    @SerializedName("type")
    private String type; // node, way, relation

    @SerializedName("id")
    private long id;

    @SerializedName("lat")
    private Double lat;

    @SerializedName("lon")
    private Double lon;

    @SerializedName("tags")
    private Map<String, String> tags;

    @SerializedName("bounds")
    private OverpassBounds bounds;

    @SerializedName("center")
    private OverpassCenter center;

    // =========================
    // RAW GETTERS ONLY
    // =========================

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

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

    public Map<String, String> getTags() {
        return tags;
    }

    public void setTags(Map<String, String> tags) {
        this.tags = tags;
    }

    public OverpassBounds getBounds() {
        return bounds;
    }

    public void setBounds(OverpassBounds bounds) {
        this.bounds = bounds;
    }

    public OverpassCenter getCenter() {
        return center;
    }

    public void setCenter(OverpassCenter center) {
        this.center = center;
    }

    // =========================
    // INNER CLASS ONLY (NO LOGIC)
    // =========================

    public static class OverpassCenter {

        @SerializedName("lat")
        private double lat;

        @SerializedName("lon")
        private double lon;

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
    }

    public static class OverpassBounds {

        @SerializedName("minlat")
        private double minlat;

        @SerializedName("minlon")
        private double minlon;

        @SerializedName("maxlat")
        private double maxlat;

        @SerializedName("maxlon")
        private double maxlon;

        public double getMinlat() {
            return minlat;
        }

        public void setMinlat(double minlat) {
            this.minlat = minlat;
        }

        public double getMinlon() {
            return minlon;
        }

        public void setMinlon(double minlon) {
            this.minlon = minlon;
        }

        public double getMaxlat() {
            return maxlat;
        }

        public void setMaxlat(double maxlat) {
            this.maxlat = maxlat;
        }

        public double getMaxlon() {
            return maxlon;
        }

        public void setMaxlon(double maxlon) {
            this.maxlon = maxlon;
        }

        public double getCenterLat() {
            return (minlat + maxlat) / 2;
        }

        public double getCenterLon() {
            return (minlon + maxlon) / 2;
        }
    }
}