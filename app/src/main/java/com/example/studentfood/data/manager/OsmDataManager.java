package com.example.studentfood.data.manager;

import android.util.Log;

import com.example.studentfood.domain.model.Place;

import java.util.ArrayList;
import java.util.List;

/**
 * Singleton manager to share OSM data between ViewModels
 * Store OSM Places in memory (not Restaurant anymore)
 */
public class OsmDataManager {

    private static final String TAG = "OsmDataManager";
    private static OsmDataManager instance;

    // Store all OSM places in memory
    private final List<Place> osmPlaces = new ArrayList<>();

    private OsmDataManager() {
        // Private constructor for singleton
    }

    public static synchronized OsmDataManager getInstance() {
        if (instance == null) {
            instance = new OsmDataManager();
        }
        return instance;
    }

    /**
     * Update OSM places list - called by HybridRestaurantViewModel
     */
    public void updateOsmPlaces(List<Place> places) {
        if (places == null) return;

        synchronized (osmPlaces) {
            osmPlaces.clear();

            for (Place p : places) {
                // chỉ giữ OSM data
                if (p.getSource() == Place.Source.OSM) {
                    osmPlaces.add(p);
                }
            }

            Log.d(TAG, "Updated OSM places list: " + osmPlaces.size());
        }
    }

    public void updateOsmRestaurants(List<Place> places) {
        updateOsmPlaces(places);
    }

    /**
     * Find OSM place by ID
     */
    public Place findPlaceById(String placeId) {
        if (placeId == null || placeId.isEmpty()) return null;

        synchronized (osmPlaces) {
            for (Place place : osmPlaces) {
                if (placeId.equals(place.getPlaceId())) {
                    Log.d(TAG, "Found OSM place: " + placeId + " - " + place.getPlaceName());
                    return place;
                }
            }
        }

        Log.d(TAG, "OSM place not found: " + placeId);
        return null;
    }

    /**
     * Get all OSM places
     */
    public List<Place> getAllOsmPlaces() {
        synchronized (osmPlaces) {
            return new ArrayList<>(osmPlaces);
        }
    }

    /**
     * Clear memory
     */
    public void clear() {
        synchronized (osmPlaces) {
            osmPlaces.clear();
            Log.d(TAG, "Cleared all OSM places");
        }
    }
}