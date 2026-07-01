package com.example.studentfood.presentation.ui.adapter.cafe;

import com.example.studentfood.domain.model.Place;

public class CafeItem {
    public enum Type { STATS, TITLE, SHIMMER, PLACE, EMPTY }

    public final Type type;
    public Object data;

    public CafeItem(Type type) { this.type = type; }
    public CafeItem(Type type, Object data) { this.type = type; this.data = data; }

    public static CafeItem stats(int count) { return new CafeItem(Type.STATS, count); }
    public static CafeItem title(String text) { return new CafeItem(Type.TITLE, text); }
    public static CafeItem shimmer() { return new CafeItem(Type.SHIMMER); }
    public static CafeItem place(Place place) { return new CafeItem(Type.PLACE, place); }
    public static CafeItem empty() { return new CafeItem(Type.EMPTY); }
}