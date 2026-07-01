package com.example.studentfood.domain.usecase;

import com.example.studentfood.domain.model.Category;
import com.example.studentfood.domain.model.CategoryGroup;
import com.example.studentfood.domain.repository.CategoryRepository;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import io.reactivex.rxjava3.core.Single;

public class GetAllCategoryGroupsUseCase {

    private final CategoryRepository categoryRepository;

    public GetAllCategoryGroupsUseCase(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public Single<List<CategoryGroup>> execute() {
        return categoryRepository.getActive()
                .map(this::buildGroups);
    }

    private List<CategoryGroup> buildGroups(List<Category> allCategories) {
        List<Category> restaurants = new ArrayList<>();
        List<Category> markets = new ArrayList<>();
        List<Category> vending = new ArrayList<>();
        List<Category> cafes = new ArrayList<>();
        List<Category> fastFood = new ArrayList<>();

        for (Category category : allCategories) {
            GroupTarget target = resolveGroup(category);
            switch (target) {
                case RESTAURANT:
                    restaurants.add(category);
                    break;
                case MARKET:
                    markets.add(category);
                    break;
                case VENDING:
                    vending.add(category);
                    break;
                case CAFE:
                    cafes.add(category);
                    break;
                case FAST_FOOD:
                    fastFood.add(category);
                    break;
            }
        }

        List<CategoryGroup> groups = new ArrayList<>();
        groups.add(new CategoryGroup(CategoryGroup.GroupType.RESTAURANT, "Nha hang", restaurants));
        groups.add(new CategoryGroup(CategoryGroup.GroupType.MARKET, "Cho & Sieu thi", markets));
        groups.add(new CategoryGroup(CategoryGroup.GroupType.VENDING, "May ban hang", vending));
        groups.add(new CategoryGroup(CategoryGroup.GroupType.CAFE, "Quan nuoc", cafes));
        groups.add(new CategoryGroup(CategoryGroup.GroupType.FAST_FOOD, "Do an nhanh", fastFood));
        return groups;
    }

    private GroupTarget resolveGroup(Category category) {
        String key = buildSearchKey(category);

        if (containsAny(key, "vending", "may ban hang", "ban hang tu dong")) {
            return GroupTarget.VENDING;
        }
        if (containsAny(key, "market", "supermarket", "convenience", "cho", "sieu thi", "tap hoa")) {
            return GroupTarget.MARKET;
        }
        if (containsAny(key, "cafe", "coffee", "tra sua", "nuoc", "drink", "sinh to", "ca phe")) {
            return GroupTarget.CAFE;
        }
        if (containsAny(key, "fastfood", "fast_food", "ff", "burger", "pizza", "ga ran", "hot dog")) {
            return GroupTarget.FAST_FOOD;
        }
        return GroupTarget.RESTAURANT;
    }

    private String buildSearchKey(Category category) {
        if (category == null) return "";
        String value = safe(category.getCategoryId()) + " "
                + safe(category.getCategoryName()) + " "
                + safe(category.getIcon()) + " "
                + safe(category.getIconUrl());
        return normalize(value);
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private boolean containsAny(String source, String... keywords) {
        for (String keyword : keywords) {
            if (source.contains(normalize(keyword))) return true;
        }
        return false;
    }

    private String normalize(String value) {
        String normalized = Normalizer.normalize(value, Normalizer.Form.NFD);
        return normalized
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .replace("đ", "d")
                .replace("Đ", "D")
                .toLowerCase(Locale.ROOT)
                .trim();
    }

    private enum GroupTarget {
        RESTAURANT,
        MARKET,
        VENDING,
        CAFE,
        FAST_FOOD
    }
}
