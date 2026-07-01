package com.example.studentfood.data.remote.mapper;

import android.util.Log;
import com.example.studentfood.data.remote.dto.OverpassElement;
import com.example.studentfood.domain.model.Location;
import com.example.studentfood.domain.model.Place;
import com.google.gson.Gson;
import java.util.Map;

/**
 * OverpassMapper: Chịu trách nhiệm chuyển đổi DTO từ Overpass API sang Domain Model.
 * Đã được chỉnh sửa để khớp hoàn toàn với cấu trúc model Place và Location.
 */
public class OverpassMapper {

    private static final String TAG = "OverpassMapper";
    private static final Gson gson = new Gson();

    public static Place fromOverpassElement(OverpassElement element) {
        if (element == null) return null;

        try {
            Place place = new Place();
            String osmId = "osm_" + element.getId();
            place.setPlaceId(osmId);
            
            Map<String, String> tags = element.getTags();
            place.setOsmTags(tags);
            if (tags != null) {
                place.setOsmTagsJson(gson.toJson(tags));
            }

            // 1. Resolve Name
            place.setPlaceName(resolvePlaceName(tags));

            // 2. Map Location
            Location loc = new Location();
            loc.setLocationId(osmId);
            
            Double lat = element.getLat();
            Double lon = element.getLon();
            
            // Nếu lat/lon null, kiểm tra center (thường có đối với way/relation)
            if (lat == null && element.getCenter() != null) {
                lat = element.getCenter().getLat();
                lon = element.getCenter().getLon();
            }

            if (lat == null || lon == null) {
                Log.w(TAG, "Element missing coordinates: " + element.getId());
                return null;
            }

            loc.setLatitude(lat);
            loc.setLongitude(lon);
            loc.setAddress(resolveAddress(tags));
            
            place.setLat(lat);
            place.setLon(lon);
            place.setLocation(loc);
            place.setLocationId(osmId);

            // 3. Map Type (Khớp với Place.PlaceType enum)
            place.setType(mapOSMType(tags));

            // 4. Map Extra Data
            if (tags != null) {
                place.setCuisine(tags.get("cuisine"));
                place.setPhone(tags.getOrDefault("phone", tags.get("contact:phone")));
                place.setOpeningHours(tags.get("opening_hours"));
                place.setWebsite(tags.getOrDefault("website", tags.get("contact:website")));
                
                // Sử dụng statusNote cho thông tin bổ sung nếu cần
                if (tags.containsKey("price_level")) {
                    place.setStatusNote("Mức giá: " + tags.get("price_level"));
                }
            }

            place.setSource(Place.Source.OSM);
            place.setActive(true);
            
            return place;
        } catch (Exception e) {
            Log.e(TAG, "Error mapping element: " + element.getId(), e);
            return null;
        }
    }

    private static String resolvePlaceName(Map<String, String> tags) {
        if (tags == null) return "Địa điểm không tên";

        // Thứ tự ưu tiên lấy tên
        if (isValid(tags.get("name"))) return tags.get("name");
        if (isValid(tags.get("name:vi"))) return tags.get("name:vi");
        if (isValid(tags.get("name:en"))) return tags.get("name:en");
        if (isValid(tags.get("brand"))) return tags.get("brand");
        if (isValid(tags.get("operator"))) return tags.get("operator");

        String shop = tags.get("shop");
        if (isValid(shop)) return formatShop(shop);

        String amenity = tags.get("amenity");
        if (isValid(amenity)) return formatAmenity(amenity);
        
        return "Địa điểm gần đây";
    }

    private static String resolveAddress(Map<String, String> tags) {
        if (tags == null) return "Địa chỉ đang cập nhật";
        
        if (isValid(tags.get("addr:full"))) return tags.get("addr:full");
        
        StringBuilder sb = new StringBuilder();
        String houseNumber = tags.get("addr:housenumber");
        String street = tags.get("addr:street");
        
        if (isValid(houseNumber)) sb.append(houseNumber).append(" ");
        if (isValid(street)) sb.append(street);
        
        String result = sb.toString().trim();
        return isValid(result) ? result : "Địa chỉ đang cập nhật";
    }

    private static boolean isValid(String s) {
        return s != null && !s.trim().isEmpty();
    }

    private static String formatAmenity(String amenity) {
        switch (amenity) {
            case "restaurant": return "Nhà hàng";
            case "cafe": return "Quán cà phê";
            case "fast_food": return "Đồ ăn nhanh";
            case "food_court": return "Khu ẩm thực";
            default: return "Địa điểm ăn uống";
        }
    }

    private static String formatShop(String shop) {
        switch (shop) {
            case "supermarket": return "Siêu thị";
            case "convenience": return "Cửa hàng tiện lợi";
            case "bakery": return "Tiệm bánh";
            default: return "Cửa hàng";
        }
    }

    private static Place.PlaceType mapOSMType(Map<String, String> tags) {
        if (tags == null) return Place.PlaceType.UNKNOWN;

        String amenity = safeLower(tags.get("amenity"));
        String shop = safeLower(tags.get("shop"));
        String cuisine = safeLower(tags.get("cuisine"));

        // 1. Máy bán hàng tự động
        if ("vending_machine".equals(amenity)) return Place.PlaceType.VENDING;

        // 2. Siêu thị & Cửa hàng
        if ("supermarket".equals(shop)) return Place.PlaceType.SUPERMARKET;
        if ("convenience".equals(shop)) return Place.PlaceType.CONVENIENCE;
        if ("bakery".equals(shop) || "marketplace".equals(amenity)) return Place.PlaceType.MARKET;

        // 3. Cafe & Đồ uống
        if ("cafe".equals(amenity) || cuisineMatches(cuisine, "coffee|tea|bubble_tea|milk_tea")) {
            return Place.PlaceType.CAFE;
        }

        // 4. Đồ ăn nhanh
        if ("fast_food".equals(amenity) || cuisineMatches(cuisine, "burger|pizza|sandwich")) {
            return Place.PlaceType.FAST_FOOD;
        }

        // 5. Nhà hàng (Mặc định cho các loại hình ăn uống khác)
        if ("restaurant".equals(amenity) || "food_court".equals(amenity) || !cuisine.isEmpty()) {
            return Place.PlaceType.RESTAURANT;
        }

        return Place.PlaceType.UNKNOWN;
    }

    private static String safeLower(String val) { return val == null ? "" : val.toLowerCase(); }

    private static boolean cuisineMatches(String cuisine, String regex) {
        if (cuisine == null) return false;
        String lower = cuisine.toLowerCase();
        for (String part : regex.split("\\|")) {
            if (lower.contains(part)) return true;
        }
        return false;
    }
}
