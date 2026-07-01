package com.example.studentfood.presentation.ui.adapter.vending;

import com.example.studentfood.domain.model.Place;

public class VendingItem {
    public enum Type {
        STATS,
        TITLE,
        SHIMMER,
        ITEM,
        EMPTY
    }

    public final Type type;
    public final Object data;

    public VendingItem(Type type, Object data) {
        this.type = type;
        this.data = data;
    }
}
