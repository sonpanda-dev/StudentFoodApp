package com.example.studentfood.core.common;

public class Constants {
    // OSM Place constants
    public static final String EXTRA_PLACE_NAME     = "place_name";
    public static final String EXTRA_PLACE_TYPE     = "place_type";
    public static final String EXTRA_PLACE_LAT      = "place_lat";
    public static final String EXTRA_PLACE_LNG      = "place_lng";
    public static final String EXTRA_PLACE_DISTANCE = "place_distance";
    public static final String EXTRA_PLACE_ADDRESS  = "place_address";
    public static final String EXTRA_PLACE_PHONE    = "place_phone";
    public static final String EXTRA_PLACE_HOURS    = "place_hours";
    public static final String EXTRA_PLACE_WEBSITE  = "place_website";
    public static final String EXTRA_PLACE_BRAND    = "place_brand";
    public static final String EXTRA_PLACE_ID       = "place_id";
    public static final String EXTRA_PLACE_IMAGES   = "place_images";
    public static final String EXTRA_PLACE          = "extra_place";
    public static final String EXTRA_USER_LAT       = "user_lat";
    public static final String EXTRA_USER_LNG       = "user_lng";



    // StudentFood Spring Boot Backend API
    // 127.0.0.1 connects via adb reverse tcp:8888 tcp:8888 (tự fallback sang 10.0.2.2 / IP LAN trong NetworkModule)
    public static final String BACKEND_BASE_URL = "http://127.0.0.1:8888/";

    // Data type detection
    public static final String DATA_TYPE = "data_type";
    public static final String TYPE_RESTAURANT = "restaurant";
    public static final String TYPE_OSM_PLACE = "osm_place";
}
