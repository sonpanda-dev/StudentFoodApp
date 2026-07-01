package com.example.studentfood.data.local.mapper;

import com.example.studentfood.data.local.entity.PlaceCategoryEntity;

public class PlaceCategoryMapper {

    // DOMAIN thường chỉ cần 2 ID → có thể dùng luôn entity nhẹ này
    public static PlaceCategoryEntity toEntity(String placeId, String categoryId) {
        return new PlaceCategoryEntity(placeId, categoryId);
    }
}