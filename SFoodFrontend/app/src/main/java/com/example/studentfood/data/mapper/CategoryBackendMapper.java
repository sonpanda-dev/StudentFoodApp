package com.example.studentfood.data.mapper;

import com.example.studentfood.data.dto.DtoMapUtils;
import com.example.studentfood.domain.model.place.Category;
import com.example.studentfood.domain.model.common.Image;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class CategoryBackendMapper {

    public static Category toDomain(Map<String, Object> dto) {
        if (dto == null) return null;

        String categoryId = DtoMapUtils.str(dto, "categoryId");
        String name = DtoMapUtils.str(dto, "name");
        Category cat = new Category(categoryId, name);

        Integer displayOrder = DtoMapUtils.intObj(dto, "displayOrder");
        if (displayOrder == null) displayOrder = DtoMapUtils.intObj(dto, "sortOrder");
        cat.sortOrder = displayOrder != null ? displayOrder : 0;

        String iconUrl = DtoMapUtils.str(dto, "iconUrl");
        if (iconUrl == null || iconUrl.isEmpty()) iconUrl = DtoMapUtils.str(dto, "icon");
        if (iconUrl != null && !iconUrl.isEmpty()) {
            Image icon = new Image();
            icon.imageId = "img_cat_" + categoryId;
            icon.refId = categoryId;
            icon.refType = Image.RefType.CATEGORY;
            icon.type = Image.ImageType.CATEGORY;
            icon.setImageValue(iconUrl);
            icon.source = iconUrl.startsWith("http") ? Image.ImageSource.URL : Image.ImageSource.LOCAL;
            cat.categoryIcon = icon;
        }

        List<Map<String, Object>> subMaps = DtoMapUtils.mapList(dto, "subCategories");
        if (!subMaps.isEmpty()) {
            List<Category.SubCategory> subs = new ArrayList<>();
            for (Map<String, Object> s : subMaps) {
                String subId = DtoMapUtils.str(s, "id");
                String subName = DtoMapUtils.str(s, "name");
                if (subId != null && subName != null) {
                    subs.add(new Category.SubCategory(subId, subName));
                }
            }
            cat.setSubCategories(subs);
        }

        return cat;
    }

    public static List<Category> toDomainList(List<Map<String, Object>> dtos) {
        List<Category> list = new ArrayList<>();
        if (dtos == null) return list;
        for (Map<String, Object> dto : dtos) {
            if (dto == null) continue;
            Boolean active = DtoMapUtils.boolObj(dto, "active");
            if (active == null || Boolean.TRUE.equals(active)) {
                Category c = toDomain(dto);
                if (c != null) list.add(c);
            }
        }
        Collections.sort(list, (c1, c2) -> Integer.compare(c1.sortOrder, c2.sortOrder));
        return list;
    }
}
