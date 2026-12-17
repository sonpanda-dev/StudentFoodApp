package com.pandafood.infrastructure.osm;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class OverpassClient {

    public String queryNearbyPlaces(double latitude, double longitude, double radiusMeters) {
        log.info("Querying OpenStreetMap Overpass API around lat: {}, lng: {} with radius: {}m", latitude, longitude, radiusMeters);
        // Tích hợp Overpass QL query: node["amenity"~"restaurant|cafe|fast_food"](around:radius, lat, lng)
        return "{}";
    }
}
