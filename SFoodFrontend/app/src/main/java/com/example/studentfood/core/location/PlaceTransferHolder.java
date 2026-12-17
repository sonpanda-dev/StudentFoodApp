package com.example.studentfood.core.location;

import androidx.annotation.Nullable;

import com.example.studentfood.domain.model.place.Place;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Lớp trung gian lưu trữ đối tượng Place trong bộ nhớ RAM khi chuyển đổi màn hình (Fragment Navigation),
 * đảm bảo dữ liệu của quán không bao giờ bị mất hoặc bị lỗi rỗng (null) ngay cả khi Bundle/Parcelable
 * gặp trục trặc trên các phiên bản Android khác nhau.
 */
public final class PlaceTransferHolder {

    private static volatile Place currentSelectedPlace;
    private static final Map<String, Place> placeCache = new ConcurrentHashMap<>();

    private PlaceTransferHolder() {}

    public static void setPlace(@Nullable Place place) {
        currentSelectedPlace = place;
        if (place != null && place.placeId != null) {
            placeCache.put(place.placeId, place);
        }
    }

    @Nullable
    public static Place getPlace() {
        return currentSelectedPlace;
    }

    @Nullable
    public static Place getPlaceById(@Nullable String placeId) {
        if (placeId == null) return currentSelectedPlace;
        Place p = placeCache.get(placeId);
        return p != null ? p : currentSelectedPlace;
    }

    public static void cachePlaces(@Nullable Iterable<Place> places) {
        if (places == null) return;
        for (Place p : places) {
            if (p != null && p.placeId != null) {
                placeCache.put(p.placeId, p);
            }
        }
    }

    public static void clear() {
        currentSelectedPlace = null;
    }
}
