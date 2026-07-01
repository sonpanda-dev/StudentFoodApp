package com.example.studentfood.presentation.ui.adapter.restaurant;

import com.example.studentfood.domain.model.Place;

public class RestaurantItem {
    public enum Type {
        SECTION_TITLE,
        HORIZONTAL_LIST,
        VERTICAL_LIST,
        VERTICAL_ITEM,
        SHIMMER_HORIZONTAL,
        SHIMMER_VERTICAL,
        EMPTY_STATE,
        STATS
    }

    public final Type type;
    public final Object data;
    public final String title;

    public RestaurantItem(Type type, Object data) {
        this(type, data, null);
    }

    public RestaurantItem(Type type, Object data, String title) {
        this.type = type;
        this.data = data;
        this.title = title;
    }

    // Static factories for common items
    public static RestaurantItem title(String title) {
        return new RestaurantItem(Type.SECTION_TITLE, title, title);
    }

    public static RestaurantItem stats(Object stats) {
        return new RestaurantItem(Type.STATS, stats);
    }

    public static RestaurantItem place(Place place) {
        return new RestaurantItem(Type.VERTICAL_ITEM, place);
    }

    public static RestaurantItem shimmer() {
        return new RestaurantItem(Type.SHIMMER_VERTICAL, null);
    }

    public static RestaurantItem empty(String message) {
        return new RestaurantItem(Type.EMPTY_STATE, null, message);
    }
}
