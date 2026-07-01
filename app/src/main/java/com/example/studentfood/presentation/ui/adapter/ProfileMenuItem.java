package com.example.studentfood.presentation.ui.adapter;

public class ProfileMenuItem {
    private final int id;
    private final int iconRes;
    private final String title;
    private final boolean isHighlight;

    public ProfileMenuItem(int id, int iconRes, String title) {
        this(id, iconRes, title, false);
    }

    public ProfileMenuItem(int id, int iconRes, String title, boolean isHighlight) {
        this.id = id;
        this.iconRes = iconRes;
        this.title = title;
        this.isHighlight = isHighlight;
    }

    public int getId() {
        return id;
    }

    public int getIconRes() {
        return iconRes;
    }

    public String getTitle() {
        return title;
    }

    public boolean isHighlight() {
        return isHighlight;
    }
}
