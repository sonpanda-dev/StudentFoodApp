package com.example.studentfood.data.dto;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Tiện ích đọc dữ liệu an toàn từ {@code Map<String, Object>} trả về bởi Retrofit/Gson.
 */
public final class DtoMapUtils {

    private DtoMapUtils() {}

    @Nullable
    public static String str(@Nullable Map<String, Object> map, @NonNull String key) {
        if (map == null) return null;
        Object val = map.get(key);
        if (val == null) return null;
        String s = String.valueOf(val);
        return "null".equalsIgnoreCase(s) ? null : s;
    }

    @NonNull
    public static String strOrEmpty(@Nullable Map<String, Object> map, @NonNull String key) {
        String s = str(map, key);
        return s != null ? s : "";
    }

    @Nullable
    public static Integer intObj(@Nullable Map<String, Object> map, @NonNull String key) {
        if (map == null) return null;
        Object val = map.get(key);
        if (val instanceof Number) return ((Number) val).intValue();
        if (val instanceof String) {
            try { return (int) Double.parseDouble(((String) val).trim()); } catch (Exception ignored) {}
        }
        return null;
    }

    public static int intVal(@Nullable Map<String, Object> map, @NonNull String key, int defaultValue) {
        Integer v = intObj(map, key);
        return v != null ? v : defaultValue;
    }

    @Nullable
    public static Long longObj(@Nullable Map<String, Object> map, @NonNull String key) {
        if (map == null) return null;
        Object val = map.get(key);
        if (val instanceof Number) return ((Number) val).longValue();
        if (val instanceof String) {
            try { return (long) Double.parseDouble(((String) val).trim()); } catch (Exception ignored) {}
        }
        return null;
    }

    public static long longVal(@Nullable Map<String, Object> map, @NonNull String key, long defaultValue) {
        Long v = longObj(map, key);
        return v != null ? v : defaultValue;
    }

    @Nullable
    public static Double dblObj(@Nullable Map<String, Object> map, @NonNull String key) {
        if (map == null) return null;
        Object val = map.get(key);
        if (val instanceof Number) return ((Number) val).doubleValue();
        if (val instanceof String) {
            try { return Double.parseDouble(((String) val).trim()); } catch (Exception ignored) {}
        }
        return null;
    }

    public static double dblVal(@Nullable Map<String, Object> map, @NonNull String key, double defaultValue) {
        Double v = dblObj(map, key);
        return v != null ? v : defaultValue;
    }

    public static float floatVal(@Nullable Map<String, Object> map, @NonNull String key, float defaultValue) {
        Double v = dblObj(map, key);
        return v != null ? v.floatValue() : defaultValue;
    }

    @Nullable
    public static Boolean boolObj(@Nullable Map<String, Object> map, @NonNull String key) {
        if (map == null) return null;
        Object val = map.get(key);
        if (val instanceof Boolean) return (Boolean) val;
        if (val instanceof String) {
            String s = ((String) val).trim();
            if ("true".equalsIgnoreCase(s)) return true;
            if ("false".equalsIgnoreCase(s)) return false;
        }
        return null;
    }

    public static boolean boolVal(@Nullable Map<String, Object> map, @NonNull String key, boolean defaultValue) {
        Boolean v = boolObj(map, key);
        return v != null ? v : defaultValue;
    }

    @NonNull
    public static List<String> strList(@Nullable Map<String, Object> map, @NonNull String key) {
        List<String> result = new ArrayList<>();
        if (map == null) return result;
        Object val = map.get(key);
        if (val instanceof List<?>) {
            for (Object item : (List<?>) val) {
                if (item != null) {
                    String s = String.valueOf(item);
                    if (!"null".equalsIgnoreCase(s)) result.add(s);
                }
            }
        }
        return result;
    }

    @Nullable
    @SuppressWarnings("unchecked")
    public static Map<String, Object> subMap(@Nullable Map<String, Object> map, @NonNull String key) {
        if (map == null) return null;
        Object val = map.get(key);
        if (val instanceof Map<?, ?>) {
            return (Map<String, Object>) val;
        }
        return null;
    }

    @NonNull
    @SuppressWarnings("unchecked")
    public static List<Map<String, Object>> mapList(@Nullable Map<String, Object> map, @NonNull String key) {
        List<Map<String, Object>> result = new ArrayList<>();
        if (map == null) return result;
        Object val = map.get(key);
        if (val instanceof List<?>) {
            for (Object item : (List<?>) val) {
                if (item instanceof Map<?, ?>) {
                    result.add((Map<String, Object>) item);
                }
            }
        }
        return result;
    }
}
