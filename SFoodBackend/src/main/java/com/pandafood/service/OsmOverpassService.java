package com.pandafood.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pandafood.dto.osm.OverpassElement;
import com.pandafood.dto.osm.OverpassResponse;
import com.pandafood.dto.restaurant.RestaurantDetailResponse;
import com.pandafood.dto.restaurant.RestaurantSummaryResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class OsmOverpassService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String[] OVERPASS_MIRRORS = {
            "https://ovp.dresel.systems/api-as/interpreter",
            "https://lz4.overpass-api.de/api/interpreter",
            "https://z.overpass-api.de/api/interpreter",
            "https://overpass-api.de/api/interpreter",
            "https://overpass.kumi.systems/api/interpreter",
            "https://overpass.private.coffee/api/interpreter"
    };

    private static final int MAX_FETCH_RADIUS_METERS = 3000;
    private static final int MAX_ELEMENTS = 300;
    private static final long REDIS_CACHE_HOURS = 2;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    /**
     * Lấy danh sách địa điểm ẩm thực từ OpenStreetMap quanh tọa độ GPS.
     * Có Redis caching theo lưới tọa độ ~100m, thời gian sống 2 tiếng.
     */
    public List<RestaurantSummaryResponse> getNearbyOsmPlaces(double lat, double lng, double radiusMeters) {
        int radius = (int) Math.min(Math.max(radiusMeters, 100), MAX_FETCH_RADIUS_METERS);

        // 1. Kiểm tra cache Redis trước (v2 đã lọc chỉ giữ quán phù hợp sinh viên)
        String cacheKey = String.format(Locale.US, "osm:student:v2:%.3f:%.3f:%d", lat, lng, radius);
        try {
            Object cachedJson = redisTemplate.opsForValue().get(cacheKey);
            if (cachedJson != null) {
                log.info("OSM Cache Hit: lấy dữ liệu từ Redis cho key {}", cacheKey);
                return objectMapper.readValue(cachedJson.toString(), new TypeReference<List<RestaurantSummaryResponse>>() {});
            }
        } catch (Exception e) {
            log.warn("Lỗi đọc cache Redis OSM: {}", e.getMessage());
        }

        // 2. Cache miss -> Gọi Overpass API với fallback mirrors
        String query = buildOverpassQuery(lat, lng, radius);
        OverpassResponse overpassResponse = executeOverpassQueryWithFallback(query);

        if (overpassResponse == null || overpassResponse.getElements() == null || overpassResponse.getElements().isEmpty()) {
            log.info("Không có dữ liệu Overpass hoặc tất cả mirror phản hồi rỗng cho tọa độ ({}, {})", lat, lng);
            return Collections.emptyList();
        }

        // 3. Xử lý, lọc và ánh xạ dữ liệu OSM thành RestaurantSummaryResponse
        List<RestaurantSummaryResponse> places = processAndMapElements(overpassResponse.getElements(), lat, lng);

        // 4. Lưu kết quả vào Redis
        try {
            String jsonToCache = objectMapper.writeValueAsString(places);
            redisTemplate.opsForValue().set(cacheKey, jsonToCache, REDIS_CACHE_HOURS, TimeUnit.HOURS);
            log.info("Đã lưu {} địa điểm OSM vào Redis cache với key: {}", places.size(), cacheKey);
        } catch (Exception e) {
            log.warn("Không thể lưu cache Redis OSM: {}", e.getMessage());
        }

        return places;
    }

    /**
     * Lấy chi tiết một địa điểm OSM theo ID (vd: "osm_12345678")
     */
    public RestaurantDetailResponse getOsmPlaceDetail(String placeId) {
        if (placeId == null || !placeId.startsWith("osm_")) {
            return null;
        }

        String rawId = placeId.substring(4);
        // Thử tìm trong Redis trước
        String singleCacheKey = "osm:detail:" + placeId;
        try {
            Object cached = redisTemplate.opsForValue().get(singleCacheKey);
            if (cached != null) {
                return objectMapper.readValue(cached.toString(), RestaurantDetailResponse.class);
            }
        } catch (Exception ignored) {}

        // Truy vấn Overpass cho element cụ thể
        String query = String.format(Locale.US,
                "[out:json][timeout:15]; (node(%s); way(%s);); out center body tags;",
                rawId, rawId);

        OverpassResponse res = executeOverpassQueryWithFallback(query);
        if (res == null || res.getElements() == null || res.getElements().isEmpty()) {
            return null;
        }

        OverpassElement element = res.getElements().get(0);
        Map<String, String> tags = element.getTags();
        if (tags == null) return null;

        String name = mapName(tags);
        if (name == null) name = "Địa điểm OSM #" + rawId;

        Double elLat = element.getEffectiveLat();
        Double elLon = element.getEffectiveLon();

        String address = buildAddress(tags);
        String phone = mapPhone(tags);
        String website = mapWebsite(tags);
        String cuisine = mapCuisine(tags);
        String type = resolveType(tags);
        String openingHours = tags.get("opening_hours");
        boolean isOpen = parseIsOpen(openingHours);

        List<String> amenities = new ArrayList<>();
        String wifi = mapWifi(tags);
        if (wifi != null && !"Không".equalsIgnoreCase(wifi)) {
            amenities.add("Wi-Fi: " + wifi);
        }
        if ("yes".equalsIgnoreCase(tags.get("delivery"))) {
            amenities.add("Giao hàng tận nơi");
        }
        if ("yes".equalsIgnoreCase(tags.get("takeaway"))) {
            amenities.add("Bán mang đi");
        }
        if ("yes".equalsIgnoreCase(tags.get("air_conditioning"))) {
            amenities.add("Máy lạnh / Điều hòa");
        }

        RestaurantDetailResponse detail = RestaurantDetailResponse.builder()
                .placeId(placeId)
                .name(name)
                .address(address != null ? address : "Chưa cập nhật địa chỉ")
                .phoneNumber(phone)
                .website(website)
                .latitude(elLat != null ? BigDecimal.valueOf(elLat).setScale(6, RoundingMode.HALF_UP) : BigDecimal.ZERO)
                .longitude(elLon != null ? BigDecimal.valueOf(elLon).setScale(6, RoundingMode.HALF_UP) : BigDecimal.ZERO)
                .ratingAverage(BigDecimal.valueOf(4.0))
                .reviewCount(0)
                .priceMin(BigDecimal.ZERO)
                .priceMax(BigDecimal.ZERO)
                .openingHours(openingHours != null ? openingHours : "08:00 - 22:00")
                .isOpenNow(isOpen)
                .type(type)
                .cuisine(cuisine != null ? cuisine : "Ẩm thực chung")
                .description(buildDescription(tags))
                .amenities(amenities)
                .photos(Collections.emptyList())
                .isFavorited(false)
                .activePromotions(Collections.emptyList())
                .featuredMenuItems(Collections.emptyList())
                .build();

        try {
            redisTemplate.opsForValue().set(singleCacheKey, objectMapper.writeValueAsString(detail), 12, TimeUnit.HOURS);
        } catch (Exception ignored) {}

        return detail;
    }

    // ==========================================
    // OVERPASS QUERY & FALLBACK EXECUTION
    // ==========================================

    private String buildOverpassQuery(double lat, double lng, int radiusMeters) {
        String around = String.format(Locale.US, "(around:%d,%.6f,%.6f)", radiusMeters, lat, lng);
        return "[out:json][timeout:20];\n"
                + "(\n"
                + "  node[\"amenity\"~\"^(restaurant|cafe|fast_food|food_court|ice_cream)$\"]" + around + ";\n"
                + "  way[\"amenity\"~\"^(restaurant|cafe|fast_food|food_court|ice_cream)$\"]" + around + ";\n"
                + "  node[\"shop\"=\"bakery\"]" + around + ";\n"
                + "  way[\"shop\"=\"bakery\"]" + around + ";\n"
                + ");\n"
                + "out center qt " + MAX_ELEMENTS + ";";
    }

    private OverpassResponse executeOverpassQueryWithFallback(String query) {
        for (String mirrorUrl : OVERPASS_MIRRORS) {
            try {
                log.info("Thực thi Overpass QL trên mirror: {}", mirrorUrl);
                String formBody = "data=" + URLEncoder.encode(query, StandardCharsets.UTF_8);

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(mirrorUrl))
                        .header("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
                        .header("User-Agent", "PandaFoodApp/1.0 (contact@pandafood.vn)")
                        .header("Referer", "https://pandafood.vn/")
                        .header("Accept", "*/*")
                        .POST(HttpRequest.BodyPublishers.ofString(formBody, StandardCharsets.UTF_8))
                        .timeout(Duration.ofSeconds(12))
                        .build();

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

                if (response.statusCode() == 200 && response.body() != null && response.body().contains("\"elements\"")) {
                    return objectMapper.readValue(response.body(), OverpassResponse.class);
                } else {
                    log.warn("Mirror {} trả về HTTP status {}", mirrorUrl, response.statusCode());
                }
            } catch (Exception e) {
                log.warn("Lỗi khi kết nối mirror {}: {}", mirrorUrl, e.getMessage());
            }
        }
        log.error("Tất cả mirror Overpass đều thất bại!");
        return null;
    }

    // ==========================================
    // PARSING & MAPPING LOGIC
    // ==========================================

    private List<RestaurantSummaryResponse> processAndMapElements(List<OverpassElement> elements, double originLat, double originLng) {
        Map<String, RestaurantSummaryResponse> deduplicated = new LinkedHashMap<>();

        for (OverpassElement el : elements) {
            Map<String, String> tags = el.getTags();
            if (tags == null) continue;

            String name = mapName(tags);
            if (name == null || name.trim().length() < 2 || "Địa điểm OSM".equalsIgnoreCase(name.trim())) {
                continue;
            }
            if (!isStudentFriendlyOsmPlace(name, tags)) {
                continue;
            }

            Double elLat = el.getEffectiveLat();
            Double elLon = el.getEffectiveLon();
            if (elLat == null || elLon == null || (elLat == 0.0 && elLon == 0.0)) {
                continue;
            }

            String placeId = "osm_" + el.getId();
            double distanceKm = haversineDistance(originLat, originLng, elLat, elLon);
            String address = buildAddress(tags);
            String type = resolveType(name, tags);
            String cuisine = mapCuisine(tags);
            String openingHours = tags.get("opening_hours");
            boolean isOpen = parseIsOpen(openingHours);

            RestaurantSummaryResponse summary = RestaurantSummaryResponse.builder()
                    .placeId(placeId)
                    .name(name.trim())
                    .address(address != null ? address : "Chưa cập nhật địa chỉ")
                    .latitude(BigDecimal.valueOf(elLat).setScale(6, RoundingMode.HALF_UP))
                    .longitude(BigDecimal.valueOf(elLon).setScale(6, RoundingMode.HALF_UP))
                    .distanceKm(Math.round(distanceKm * 100.0) / 100.0)
                    .type(type)
                    .spotType("STREET_FOOD".equals(type) ? "STREET_STALL" : "FIXED_SHOP")
                    .cuisine(cuisine != null ? cuisine : "Ẩm thực sinh viên")
                    .priceMin(BigDecimal.ZERO)
                    .priceMax(BigDecimal.ZERO)
                    .rating(BigDecimal.valueOf(4.0))
                    .totalReviews(0)
                    .coverPhotoUrl(null)
                    .isOpenNow(isOpen)
                    .openingHours(openingHours != null ? openingHours : "08:00 - 22:00")
                    .isVerified(false)
                    .isPartner(false)
                    .build();

            // Deduplication key: tên thường + tọa độ làm tròn
            String dedupeKey = name.trim().toLowerCase(Locale.ROOT) + "|"
                    + Math.round(elLat * 2000) + "|"
                    + Math.round(elLon * 2000);

            deduplicated.putIfAbsent(dedupeKey, summary);
        }

        List<RestaurantSummaryResponse> result = new ArrayList<>(deduplicated.values());
        result.sort(Comparator.comparingDouble(s -> s.getDistanceKm() != null ? s.getDistanceKm() : 0.0));
        return result;
    }

    private String mapName(Map<String, String> tags) {
        if (tags == null) return null;
        String[] keys = {"name", "name:vi", "name:en", "official_name", "alt_name", "brand", "operator"};
        for (String k : keys) {
            String val = tags.get(k);
            if (val != null && !val.trim().isEmpty()) {
                return val.trim();
            }
        }
        return null;
    }

    private static final List<String> NON_STUDENT_KEYWORDS = List.of(
            "hotel", "resort", "lounge", "skybar", "sky bar", "rooftop", "wine", "steakhouse",
            "steak house", "fine dining", "omakase", "karaoke", "beer club", "nightclub",
            "casino", "shisha", "cigar", "tiệc cưới", "trung tâm hội nghị", "convention",
            "grand palace", "luxury", "vip club", "winmart", "vinmart", "circle k", "gs25",
            "ministop", "7-eleven", "familymart", "siêu thị", "bách hóa", "tạp hóa", "b's mart",
            "co.opmart", "big c", "lotte mart", "aeon", "mega market", "pub ", " bar"
    );

    private static final List<String> STREET_FOOD_KEYWORDS = List.of(
            "vỉa hè", "bánh mì", "xôi", "trà đá", "trà chanh", "nem chua", "ốc ", " chè",
            "chè ", "bánh tráng", "bún đậu", "ăn vặt", "bánh cuốn", "tào phớ", "trứng vịt lộn",
            "cháo sườn", "xiên bẩn", "xiên que", "bánh giò", "bánh rán", "nộm ", "chân gà",
            "bánh bèo", "bánh xèo", "gỏi cuốn", "cơm bình dân", "cơm bụi"
    );

    private boolean isStudentFriendlyOsmPlace(String name, Map<String, String> tags) {
        if (name == null || tags == null) return false;
        String lowerName = name.toLowerCase(Locale.ROOT).trim();
        String amenity = tags.getOrDefault("amenity", "").toLowerCase(Locale.ROOT);
        String shop = tags.getOrDefault("shop", "").toLowerCase(Locale.ROOT);
        String tourism = tags.getOrDefault("tourism", "").toLowerCase(Locale.ROOT);
        String cuisine = tags.getOrDefault("cuisine", "").toLowerCase(Locale.ROOT);

        // Loại bỏ khách sạn, bar, pub, siêu thị, tạp hóa, chợ tổng hợp
        if (!tourism.isEmpty() || tags.containsKey("stars")) return false;
        if (Set.of("bar", "pub", "nightclub", "biergarten", "casino", "marketplace").contains(amenity)) return false;
        if (Set.of("supermarket", "convenience", "market", "grocery", "greengrocer", "department_store", "mall").contains(shop)) return false;
        if (cuisine.contains("fine_dining") || cuisine.contains("steak_house") || cuisine.contains("omakase") || cuisine.contains("wine")) {
            return false;
        }
        // Loại bỏ từ khóa quán sang trọng / không phù hợp túi tiền sinh viên
        for (String banned : NON_STUDENT_KEYWORDS) {
            if (lowerName.contains(banned)) return false;
        }
        return true;
    }

    private String resolveType(Map<String, String> tags) {
        return resolveType(mapName(tags), tags);
    }

    private String resolveType(String name, Map<String, String> tags) {
        String lowerName = name != null ? name.toLowerCase(Locale.ROOT) : "";
        for (String kw : STREET_FOOD_KEYWORDS) {
            if (lowerName.contains(kw)) return "STREET_FOOD";
        }

        String amenity = tags.getOrDefault("amenity", "");
        String shop = tags.getOrDefault("shop", "");
        String cuisine = tags.getOrDefault("cuisine", "").toLowerCase();

        if (cuisine.contains("coffee") || cuisine.contains("bubble_tea")) return "CAFE";
        if (cuisine.contains("street_food")) return "STREET_FOOD";

        if (!amenity.isEmpty()) {
            switch (amenity) {
                case "cafe":
                case "ice_cream": return "CAFE";
                case "fast_food": return "FAST_FOOD";
                case "food_court": return "CANTEEN";
                case "restaurant": return "RESTAURANT";
            }
        }

        if ("bakery".equals(shop)) {
            return "BAKERY";
        }

        return "RESTAURANT";
    }

    private String mapCuisine(Map<String, String> tags) {
        String cuisine = tags.get("cuisine");
        if (cuisine == null || cuisine.trim().isEmpty()) return null;

        String[] parts = cuisine.split(";");
        List<String> list = new ArrayList<>();
        for (String p : parts) {
            String trimmed = p.trim().toLowerCase();
            String mapped = translateCuisine(trimmed);
            if (mapped != null && !list.contains(mapped)) {
                list.add(mapped);
            }
        }
        return list.isEmpty() ? null : String.join(" + ", list);
    }

    private String translateCuisine(String c) {
        switch (c) {
            case "vietnamese": return "Món Việt";
            case "japanese":
            case "sushi": return "Ẩm thực Nhật";
            case "korean": return "Ẩm thực Hàn";
            case "chinese": return "Ẩm thực Trung Hoa";
            case "thai": return "Ẩm thực Thái";
            case "italian": return "Ẩm thực Ý";
            case "pizza": return "Pizza";
            case "burger": return "Burger";
            case "american": return "Ẩm thực Mỹ";
            case "coffee_shop": return "Cà phê";
            case "bubble_tea": return "Trà sữa";
            case "tea": return "Trà";
            case "ice_cream": return "Kem";
            case "bakery":
            case "cake": return "Bánh ngọt";
            case "sandwich": return "Bánh mì";
            case "fried_chicken":
            case "chicken": return "Gà rán";
            case "noodle": return "Mì / Phở";
            case "bbq":
            case "grill": return "Nướng / BBQ";
            case "seafood": return "Hải sản";
            case "vegetarian": return "Món chay";
            default:
                return c.substring(0, 1).toUpperCase() + c.substring(1).toLowerCase();
        }
    }

    private String buildAddress(Map<String, String> tags) {
        List<String> parts = new ArrayList<>();
        String house = tags.get("addr:housenumber");
        if (house == null) house = tags.get("housenumber");
        String street = tags.get("addr:street");
        if (street == null) street = tags.get("street");
        String subdistrict = tags.get("addr:subdistrict");
        String district = tags.get("addr:district");
        String city = tags.get("addr:city");
        if (city == null) city = tags.get("addr:town");

        if (house != null && !house.trim().isEmpty()) {
            parts.add(house.trim());
        }
        if (street != null && !street.trim().isEmpty()) {
            if (!parts.isEmpty()) {
                parts.set(parts.size() - 1, parts.get(parts.size() - 1) + " " + street.trim());
            } else {
                parts.add(street.trim());
            }
        }
        if (subdistrict != null && !subdistrict.trim().isEmpty()) {
            parts.add(subdistrict.trim());
        }
        if (district != null && !district.trim().isEmpty()) {
            String d = district.trim();
            if (!d.toLowerCase().contains("quận") && !d.toLowerCase().contains("huyện") && !d.toLowerCase().contains("thị xã")) {
                d = "Quận " + d;
            }
            parts.add(d);
        }
        if (city != null && !city.trim().isEmpty()) {
            String c = city.trim();
            if ((c.toLowerCase().contains("hồ chí minh") || c.toLowerCase().contains("hà nội") || c.toLowerCase().contains("hanoi"))
                    && !c.toLowerCase().contains("tp.") && !c.toLowerCase().contains("thành phố")) {
                c = "TP. " + c;
            }
            parts.add(c);
        }

        return parts.isEmpty() ? null : String.join(", ", parts);
    }

    private String mapPhone(Map<String, String> tags) {
        String p = tags.get("phone");
        if (p == null) p = tags.get("contact:phone");
        return p != null ? p.trim() : null;
    }

    private String mapWebsite(Map<String, String> tags) {
        String w = tags.get("website");
        if (w == null) w = tags.get("contact:website");
        return w != null ? w.trim() : null;
    }

    private String mapWifi(Map<String, String> tags) {
        String wifi = tags.get("wifi");
        if (wifi == null) wifi = tags.get("internet_access");
        if (wifi == null) return null;
        switch (wifi.toLowerCase()) {
            case "free":
            case "yes": return "Miễn phí";
            case "customers": return "Dành cho khách";
            case "no": return "Không";
            default: return wifi;
        }
    }

    private String buildDescription(Map<String, String> tags) {
        List<String> list = new ArrayList<>();
        if (tags.containsKey("description")) list.add(tags.get("description"));
        if (tags.containsKey("brand")) list.add("Thương hiệu: " + tags.get("brand"));
        if (tags.containsKey("operator")) list.add("Vận hành: " + tags.get("operator"));
        return list.isEmpty() ? null : String.join("\n", list);
    }

    private boolean parseIsOpen(String openingHours) {
        if (openingHours == null || openingHours.trim().isEmpty()) {
            LocalTime now = LocalTime.now();
            return now.isAfter(LocalTime.of(7, 30)) && now.isBefore(LocalTime.of(22, 30));
        }
        String h = openingHours.toLowerCase().trim();
        if (h.contains("24/7") || h.contains("00:00-24:00")) return true;

        try {
            // Match pattern like 08:00-22:00
            for (String part : h.split(";|,| ")) {
                if (part.matches("\\d{1,2}:\\d{2}-\\d{1,2}:\\d{2}")) {
                    String[] times = part.split("-");
                    LocalTime start = LocalTime.parse(times[0].trim());
                    LocalTime end = LocalTime.parse(times[1].trim());
                    LocalTime now = LocalTime.now();
                    if (end.isAfter(start)) {
                        return now.isAfter(start) && now.isBefore(end);
                    } else {
                        // qua đêm
                        return now.isAfter(start) || now.isBefore(end);
                    }
                }
            }
        } catch (Exception ignored) {}

        LocalTime now = LocalTime.now();
        return now.isAfter(LocalTime.of(7, 30)) && now.isBefore(LocalTime.of(22, 30));
    }

    private double haversineDistance(double lat1, double lon1, double lat2, double lon2) {
        final double R = 6371.0; // Bán kính trái đất tính bằng km
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }
}
