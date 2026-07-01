package com.example.studentfood.domain.suggestion;

import com.example.studentfood.domain.model.MenuItem;
import com.example.studentfood.domain.model.Place;
import com.example.studentfood.utils.WeatherMapper;
import com.example.studentfood.data.repository.WeatherResponse;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * So khớp thời tiết (nhiệt độ, độ ẩm, mã tình trạng) với danh mục món trong DB.
 * Dùng WeatherMapper cho logic time period chính xác
 */
public final class SuggestionEngine {

    public enum FoodProfile {
        /** 5h-11h: ăn nhanh gọn */
        MORNING,
        /** Lạnh / mưa / ẩm cao: đồ nóng, nước dùng, nướng */
        COLD_OR_WET,
        /** Nóng: giải nhiệt, đồ uống, nhẹ */
        HOT,
        /** Mức nhẹ */
        NEUTRAL
    }

    private SuggestionEngine() {}

    /**
     * NEW: Classify using WeatherMapper time period logic
     * Dùng sunrise/sunset cho chính xác toàn cầu
     */
    public static FoodProfile classify(float tempC, float humidityPercent, String weatherMain, WeatherResponse weatherResponse) {
        // 1. Ưu tiên buổi sáng - dùng WeatherMapper logic chính xác
        String timePeriod = WeatherMapper.getCurrentTimePeriod(weatherResponse);
        if ("MORNING".equals(timePeriod)) {
            return FoodProfile.MORNING;
        }

        String w = weatherMain != null ? weatherMain.trim() : "";
        // Chỉ tính là "ướt" nếu có mưa thực sự, bỏ Mist/Fog ra vì nó chỉ là sương/mù
        boolean strictlyWet = w.equalsIgnoreCase("Rain")
            || w.equalsIgnoreCase("Drizzle")
            || w.equalsIgnoreCase("Thunderstorm")
            || w.equalsIgnoreCase("Snow");

        // 2. Logic Lạnh hoặc Mưa: 
        // - Có mưa/tuyết thực sự
        // - Hoặc nhiệt độ xuống dưới 17 độ (mức thực sự cần ăn đồ nóng)
        // - Hoặc se lạnh (dưới 20 độ) kèm độ ẩm mức cao (>92%) - kiểu trời nồm/mưa wet khó chịu
        if (strictlyWet || tempC < 17f || (tempC < 20f && humidityPercent > 92)) {
            return FoodProfile.COLD_OR_WET;
        }

        // 3. Trời nóng (Nhiệt độ cảm nhận thường > 29-30 độ)
        if (tempC >= 29f) {
            return FoodProfile.HOT;
        }

        // 4. Mức nhẹ: Trời mát mẻ, dễ chịu (bao gồm cả ban đêm Hà Nội mùa này 20-25 độ)
        return FoodProfile.NEUTRAL;
    }
    
    /**
     * Legacy method for backward compatibility - uses simple hour logic
     * @deprecated Use classify(WeatherResponse) instead
     */
    @Deprecated
    public static FoodProfile classify(float tempC, float humidityPercent, String weatherMain, int hourOfDay) {
        // 1. Ưu tiên buổi sáng (5h - 10h)
        if (hourOfDay >= 5 && hourOfDay < 10) {
            return FoodProfile.MORNING;
        }

        String w = weatherMain != null ? weatherMain.trim() : "";
        // Chỉ tính là "ướt" nếu có mưa thực sự, bỏ Mist/Fog ra vì nó chỉ là sương/mù
        boolean strictlyWet = w.equalsIgnoreCase("Rain")
            || w.equalsIgnoreCase("Drizzle")
            || w.equalsIgnoreCase("Thunderstorm")
            || w.equalsIgnoreCase("Snow");

        // 2. Logic Lạnh hoặc Mưa: 
        // - Có mưa/tuyết thực sự
        // - Hoặc nhiệt độ xuống dưới 17 độ (mức thực sự cần ăn đồ nóng)
        // - Hoặc se lạnh (dưới 20 độ) kèm độ ẩm mức cao (>92%) - kiểu trời nồm/mưa wet khó chịu
        if (strictlyWet || tempC < 17f || (tempC < 20f && humidityPercent > 92)) {
            return FoodProfile.COLD_OR_WET;
        }

        // 3. Trời nóng (Nhiệt độ cảm nhận thường > 29-30 độ)
        if (tempC >= 29f) {
            return FoodProfile.HOT;
        }

        // 4. Mức nhẹ: Trời mát mẻ, dễ chịu (bao gồm cả ban đêm Hà Nội mùa này 20-25 độ)
        return FoodProfile.NEUTRAL;
    }

    public static Set<String> categoryIdsFor(FoodProfile profile) {
        Set<String> ids = new HashSet<>();
        switch (profile) {
            case MORNING:
                ids.addAll(Arrays.asList("CAT_05", "CAT_07", "CAT_13", "CAT_01"));
                break;
            case COLD_OR_WET:
                ids.addAll(Arrays.asList("CAT_09", "CAT_02", "CAT_01", "CAT_15", "CAT_04"));
                break;
            case HOT:
                ids.addAll(Arrays.asList("CAT_03", "CAT_11", "CAT_16", "CAT_12", "CAT_02"));
                break;
            case NEUTRAL:
            default:
                ids.addAll(Arrays.asList("CAT_02", "CAT_01", "CAT_07", "CAT_03", "CAT_05"));
                break;
        }
        return ids;
    }

    public static String moodMessage(FoodProfile profile, String cityLabel, Random random) {
        String city = cityLabel != null ? cityLabel : "bạn";
        List<String> pool = new ArrayList<>();
        switch (profile) {
            case MORNING:
                pool.add("Sáng rồi " + city + " ơi - xôi bánh mì nhanh gọn cho kịp tiết!");
                pool.add("Trời sáng trong veo, ăn sáng no bụng rồi cày tiếp nhé!");
                pool.add("Một bánh mì nóng giòn là đủ năng lượng tới trưa!");
                break;
            case COLD_OR_WET:
                pool.add("Trời mưa lâm thâm - bát mì cay hay lẩu nóng là ấm cái bụng!");
                pool.add("Se se lạnh rồi: phở bún nóng hổi hay đồ nướng thơm lừng chưa?");
                pool.add("Độ ẩm dâng cao - đồ nóng, cay nhẹ giúp dễ chịu hơn đấy!");
                break;
            case HOT:
                pool.add("Trời oi bức - chè, trà sữa, đồ mát cho bớt nóng trong người!");
                pool.add("Nắng gắt thế này: đồ uống mát, trái cây hoặc bún nhẹ là hợp vibe!");
                pool.add("Nóng quá rồi - kem, sữa chua hay trà đá giải nhiệt liền!");
                break;
            case NEUTRAL:
            default:
                pool.add("Ăn gì cũng đủ - để app chọn giúp vài món hợp gu sinh viên nhé!");
                pool.add("Trời dễ chịu - thử món mới cho bữa nay thôi!");
                break;
        }
        return pool.get(random.nextInt(pool.size()));
    }

    public static String profileLabel(FoodProfile p) {
        switch (p) {
            case MORNING: return "Buổi sáng";
            case COLD_OR_WET: return "Trời lạnh / mưa";
            case HOT: return "Trời nóng";
            default: return "Gợi ý chung";
        }
    }

    /**
     * Lọc món theo profile, xáo trộn, giới hạn số phần tử.
     */
    public static List<WeatherFoodSuggestionItem> pickSuggestions(
        List<MenuItem> allItems,
        Map<String, Place> restaurantById,
        FoodProfile profile,
        Random random,
        int limit
    ) {
        Set<String> wanted = categoryIdsFor(profile);
        List<MenuItem> pool = new ArrayList<>();
        for (MenuItem item : allItems) {
            if (item == null || !item.isAvailable()) continue;
            if (wanted.contains(item.getMenuCategoryId())) {
                pool.add(item);
            }
        }
        if (pool.isEmpty()) {
            wanted = categoryIdsFor(FoodProfile.NEUTRAL);
            for (MenuItem item : allItems) {
                if (item != null && item.isAvailable() && wanted.contains(item.getMenuCategoryId())) {
                    pool.add(item);
                }
            }
        }
        if (pool.isEmpty()) {
            for (MenuItem item : allItems) {
                if (item != null && item.isAvailable()) pool.add(item);
            }
        }
        Collections.shuffle(pool, random);
        int n = Math.min(limit, pool.size());
        List<WeatherFoodSuggestionItem> out = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            MenuItem item = pool.get(i);
            Place r = restaurantById.get(item.getPlaceId());
            String resName = r != null ? r.getPlaceName() : "Quán";
            String dist = "--";
            if (r != null && r.getLocation() != null) {
                dist = r.getLocation().getDistanceDisplay();
            }
            out.add(new WeatherFoodSuggestionItem(item, resName, dist));
        }
        return out;
    }

    public static String formatHumidity(float humidity) {
        return String.format(Locale.getDefault(), "%d%% độ ẩm", Math.round(humidity));
    }
}
