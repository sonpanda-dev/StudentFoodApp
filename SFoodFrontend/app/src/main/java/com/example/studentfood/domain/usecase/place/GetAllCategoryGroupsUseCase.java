package com.example.studentfood.domain.usecase.place;

import com.example.studentfood.domain.model.place.Category;
import com.example.studentfood.domain.model.place.CategoryGroup;
import com.example.studentfood.domain.model.common.Image;
import com.example.studentfood.domain.repository.common.CategoryRepository;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.inject.Inject;

import io.reactivex.rxjava3.core.Single;

public class GetAllCategoryGroupsUseCase {

    private final CategoryRepository categoryRepository;

    @Inject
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
                case CAFE:
                    cafes.add(category);
                    break;
                case FAST_FOOD:
                    fastFood.add(category);
                    break;
            }
        }

        if (markets.isEmpty()) {
            markets.add(createFallbackCategory("cat_market_1", "Siêu thị & Tiện lợi", "ic_supermarket"));
            markets.add(createFallbackCategory("cat_market_2", "Chợ dân sinh", "ic_supermarket"));
            markets.add(createFallbackCategory("cat_market_3", "Tạp hóa & Bách hóa", "ic_supermarket"));
        }

        List<CategoryGroup> groups = new ArrayList<>();
        groups.add(new CategoryGroup(CategoryGroup.GroupType.ALL, "Tất cả", new ArrayList<>(allCategories)));
        groups.add(new CategoryGroup(CategoryGroup.GroupType.RESTAURANT, "Nhà hàng", restaurants));
        groups.add(new CategoryGroup(CategoryGroup.GroupType.CAFE, "Quán nước", cafes));
        groups.add(new CategoryGroup(CategoryGroup.GroupType.FAST_FOOD, "Đồ ăn nhanh", fastFood));
        groups.add(new CategoryGroup(CategoryGroup.GroupType.MARKET, "Chợ & Siêu thị", markets));
        return groups;
    }

    private Category createFallbackCategory(String id, String name, String iconValue) {
        Category cat = new Category(id, name);
        Image icon = new Image();
        icon.imageId = "img_cat_" + id;
        icon.refId = id;
        icon.refType = Image.RefType.CATEGORY;
        icon.type = Image.ImageType.CATEGORY;
        icon.source = Image.ImageSource.LOCAL;
        icon.setImageValue(iconValue);
        cat.categoryIcon = icon;
        return cat;
    }

    private GroupTarget resolveGroup(Category category) {
        String key = buildSearchKey(category);

        if (containsAny(key, "market", "supermarket", "convenience", "chợ", "siêu thị", "tạp hóa", "bách hóa", "thực phẩm")) {
            return GroupTarget.MARKET;
        }
        if (containsAny(key, "cafe", "coffee", "trà sữa", "nước", "drink", "sinh tố", "cà phê", "trà", "tea")) {
            return GroupTarget.CAFE;
        }
        if (containsAny(key, "fastfood", "fast_food", "ff", "burger", "pizza", "gà rán", "hot dog", "snack", "ăn vặt", "bánh mì")) {
            return GroupTarget.FAST_FOOD;
        }
        return GroupTarget.RESTAURANT;
    }

    private String buildSearchKey(Category category) {
        if (category == null) return "";

        // Đọc giá trị icon từ đối tượng Image (categoryIcon)
        Image iconImage = category.categoryIcon;
        String iconValue = (iconImage != null && iconImage.getImageValue() != null)
                ? iconImage.getImageValue()
                : "";

        String value = safe(category.categoryId) + " "
                + safe(category.categoryName) + " "
                + safe(iconValue);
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
