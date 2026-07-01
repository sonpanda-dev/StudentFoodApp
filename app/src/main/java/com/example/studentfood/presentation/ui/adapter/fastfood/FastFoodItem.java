package com.example.studentfood.presentation.ui.adapter.fastfood;

import com.example.studentfood.domain.model.Place;

public class FastFoodItem {
    public enum Type { STATS, TITLE, SHIMMER, ITEM, EMPTY }

    public final Type type;
    public Object data;

    public FastFoodItem(Type type) { this.type = type; }
    public FastFoodItem(Type type, Object data) { this.type = type; this.data = data; }

    public static FastFoodItem stats(int count) { return new FastFoodItem(Type.STATS, count); }
    public static FastFoodItem title(String text) { return new FastFoodItem(Type.TITLE, text); }
    public static FastFoodItem shimmer() { return new FastFoodItem(Type.SHIMMER); }
    public static FastFoodItem item(Place place) { return new FastFoodItem(Type.ITEM, place); }
    public static FastFoodItem empty() { return new FastFoodItem(Type.EMPTY); }
}