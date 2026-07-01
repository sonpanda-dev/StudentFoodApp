package com.example.studentfood.data.manager;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class LocationHistoryManager {

    private static final String PREF_NAME = "location_history";
    private static final String KEY_HISTORY = "history";
    private static final int MAX_SIZE = 10;

    private static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static void saveLocation(Context context, String address, double lat, double lng) {
        if (address == null) return;
        String finalAddress = address.trim();
        if (finalAddress.isEmpty() || finalAddress.equals("Đang lấy địa chỉ...")) return;

        // Lưu địa chỉ kèm tọa độ: "Địa chỉ|lat|lng"
        String entry = finalAddress + ";" + lat + ";" + lng;

        List<String> list = getHistoryEntries(context);
        
        // Tránh trùng dựa trên tên địa chỉ
        list.removeIf(item -> item.startsWith(finalAddress + ";"));

        list.add(0, entry);
        if (list.size() > MAX_SIZE) {
            list = list.subList(0, MAX_SIZE);
        }
        saveList(context, list);
    }

    public static List<String> getHistory(Context context) {
        List<String> entries = getHistoryEntries(context);
        List<String> addresses = new ArrayList<>();
        for (String entry : entries) {
            addresses.add(entry.split(";")[0]);
        }
        return addresses;
    }

    public static String getRawEntry(Context context, String address) {
        if (address == null) return null;
        String searchAddr = address.trim();
        List<String> entries = getHistoryEntries(context);
        for (String entry : entries) {
            String[] parts = entry.split(";");
            if (parts.length > 0 && parts[0].trim().equalsIgnoreCase(searchAddr)) {
                return entry;
            }
        }
        return null;
    }

    private static List<String> getHistoryEntries(Context context) {
        String data = getPrefs(context).getString(KEY_HISTORY, "");
        if (data == null || data.trim().isEmpty()) return new ArrayList<>();
        return new ArrayList<>(Arrays.asList(data.split("\\|")));
    }

    private static void saveList(Context context, List<String> list) {

        String data = String.join("|", list);

        getPrefs(context)
                .edit()
                .putString(KEY_HISTORY, data)
                .apply();
    }

    // 🔥 BONUS: clear history
    public static void clearHistory(Context context) {
        getPrefs(context)
                .edit()
                .remove(KEY_HISTORY)
                .apply();
    }
}