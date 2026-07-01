package com.example.studentfood.domain.model;

import java.util.List;

public class CategoryGroup {

    public enum GroupType {
        RESTAURANT,
        MARKET,
        VENDING,
        CAFE,
        FAST_FOOD
    }

    private GroupType type;
    private String title;
    private List<Category> categories;

    public CategoryGroup(GroupType type, String title, List<Category> categories) {
        this.type = type;
        this.title = title;
        this.categories = categories;
    }

    public GroupType getType() {
        return type;
    }

    public GroupType getGroupType() {
        return type;
    }

    public String getTitle() {
        return title;
    }

    public String getGroupLabel() {
        return title;
    }

    public List<Category> getCategories() {
        return categories;
    }
}
