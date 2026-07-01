package com.example.studentfood.presentation.ui.adapter;

public class HomeSection {
    public enum Type {
        HEADER, BANNER, CATEGORY, WEATHER, SPENDING, TABS, CONTENT
    }

    private final Type type;
    private Object data;

    public HomeSection(Type type) {
        this.type = type;
    }

    public HomeSection(Type type, Object data) {
        this.type = type;
        this.data = data;
    }

    public Type getType() { return type; }
    public Object getData() { return data; }
}
