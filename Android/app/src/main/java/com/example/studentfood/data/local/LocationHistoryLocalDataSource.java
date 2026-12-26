package com.example.studentfood.data.local;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.example.studentfood.domain.model.common.LocationHistory;
import java.util.ArrayList;
import java.util.List;

/**
 * Local data source for managing location search history using SharedPreferences.
 */
public class LocationHistoryLocalDataSource {
    private static final String PREF_NAME = "location_history";
    private static final String KEY_HISTORY = "history";
    private static final int MAX_SIZE = 10;
    private static final String ENTRY_SEPARATOR = "|";
    private static final String FIELD_SEPARATOR = ";";

    private final SharedPreferences prefs;

    public LocationHistoryLocalDataSource(@NonNull Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveLocation(@Nullable String address, double latitude, double longitude) {
        if (address == null) return;
        String finalAddress = address.trim();
        if (finalAddress.isEmpty()) return;
        if (finalAddress.equalsIgnoreCase("Đang lấy địa chỉ...") || finalAddress.equalsIgnoreCase("Vị trí hiện tại")) return;

        String entry = buildEntry(finalAddress, latitude, longitude);
        List<String> history = getHistoryEntries();

        removeByAddress(history, finalAddress);
        history.add(0, entry);

        if (history.size() > MAX_SIZE) {
            history = new ArrayList<>(history.subList(0, MAX_SIZE));
        }

        saveList(history);
    }

    @NonNull
    public List<String> getHistoryAddresses() {
        List<String> entries = getHistoryEntries();
        List<String> addresses = new ArrayList<>();
        for (String entry : entries) {
            LocationHistory parsed = parseEntry(entry);
            if (parsed != null && !parsed.address.isEmpty()) {
                addresses.add(parsed.address);
            }
        }
        return addresses;
    }

    @Nullable
    public LocationHistory getLocation(@Nullable String address) {
        if (address == null) return null;
        String searchAddress = address.trim();
        if (searchAddress.isEmpty()) return null;

        List<String> entries = getHistoryEntries();
        for (String entry : entries) {
            LocationHistory parsed = parseEntry(entry);
            if (parsed != null && parsed.address.equalsIgnoreCase(searchAddress)) {
                return parsed;
            }
        }
        return null;
    }

    public void removeLocation(@Nullable String address) {
        if (address == null) return;
        String target = address.trim();
        if (target.isEmpty()) return;

        List<String> history = getHistoryEntries();
        boolean removed = history.removeIf(entry -> {
            LocationHistory parsed = parseEntry(entry);
            return parsed != null && parsed.address.equalsIgnoreCase(target);
        });

        if (removed) {
            saveList(history);
        }
    }

    public void clearHistory() {
        prefs.edit().remove(KEY_HISTORY).apply();
    }

    public int getHistorySize() {
        return getHistoryEntries().size();
    }

    @NonNull
    private List<String> getHistoryEntries() {
        String data = prefs.getString(KEY_HISTORY, "");
        if (data == null || data.trim().isEmpty()) return new ArrayList<>();

        String[] entries = data.split("\\" + ENTRY_SEPARATOR);
        List<String> result = new ArrayList<>();
        for (String entry : entries) {
            if (entry == null || entry.trim().isEmpty()) continue;
            if (parseEntry(entry) != null) {
                result.add(entry);
            }
        }
        return result;
    }

    private void saveList(@NonNull List<String> list) {
        if (list.isEmpty()) {
            clearHistory();
            return;
        }
        String data = String.join(ENTRY_SEPARATOR, list);
        prefs.edit().putString(KEY_HISTORY, data).apply();
    }

    @NonNull
    private String buildEntry(@NonNull String address, double latitude, double longitude) {
        String safeAddress = address.replace(ENTRY_SEPARATOR, " ").replace(FIELD_SEPARATOR, ",");
        return safeAddress + FIELD_SEPARATOR + latitude + FIELD_SEPARATOR + longitude;
    }

    @Nullable
    private LocationHistory parseEntry(@Nullable String entry) {
        if (entry == null || entry.trim().isEmpty()) return null;
        String[] parts = entry.split(FIELD_SEPARATOR);
        if (parts.length != 3) return null;

        String address = parts[0].trim();
        if (address.isEmpty()) return null;

        try {
            double latitude = Double.parseDouble(parts[1]);
            double longitude = Double.parseDouble(parts[2]);
            return new LocationHistory(address, latitude, longitude);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void removeByAddress(@NonNull List<String> history, @NonNull String address) {
        history.removeIf(entry -> {
            LocationHistory parsed = parseEntry(entry);
            return parsed != null && parsed.address.equalsIgnoreCase(address);
        });
    }
}
