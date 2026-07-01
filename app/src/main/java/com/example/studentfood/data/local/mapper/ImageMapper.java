package com.example.studentfood.data.local.mapper;

import com.example.studentfood.data.local.entity.ImageEntity;
import com.example.studentfood.domain.model.Image;

public class ImageMapper {

    // ================= ENTITY -> DOMAIN =================
    public static Image toDomain(ImageEntity entity) {
        if (entity == null) return null;

        Image image = new Image();

        image.setImageId(entity.getImageId());
        image.setRefId(entity.getRefId());

        // Enum safe mapping
        try {
            image.setRefType(Image.RefType.fromString(entity.getRefType()));
        } catch (Exception e) {
            image.setRefType(Image.RefType.PLACE);
        }

        image.setImageValue(entity.getImageValue());

        // TYPE (String -> Enum)
        if (entity.getType() != null) {
            try {
                image.setType(Image.ImageType.valueOf(entity.getType()));
            } catch (Exception e) {
                image.setType(Image.ImageType.NORMAL);
            }
        } else {
            image.setType(Image.ImageType.NORMAL);
        }

        // SOURCE (String -> Enum)
        if (entity.getSource() != null) {
            try {
                image.setSource(Image.ImageSource.valueOf(entity.getSource()));
            } catch (Exception e) {
                image.setSource(Image.ImageSource.URL);
            }
        } else {
            image.setSource(Image.ImageSource.URL);
        }

        image.setSortOrder(entity.getSortOrder());
        image.setPrimary(entity.isPrimary());
        image.setIsActive(entity.getIsActive());
        image.setCreatedAt(entity.getCreatedAt());
        image.setUpdatedAt(entity.getUpdatedAt());

        return image;
    }

    // ================= DOMAIN -> ENTITY =================
    public static ImageEntity toEntity(Image model) {
        if (model == null) return null;

        ImageEntity entity = new ImageEntity();

        entity.setImageId(model.getImageId());
        entity.setRefId(model.getRefId());

        // Enum -> String (SAFE)
        entity.setRefType(
                model.getRefType() != null
                        ? model.getRefType().name()
                        : Image.RefType.PLACE.name()
        );

        entity.setImageValue(model.getImageValue());

        // TYPE enum -> string
        entity.setType(
                model.getType() != null
                        ? model.getType().name()
                        : Image.ImageType.NORMAL.name()
        );

        // SOURCE enum -> string
        entity.setSource(
                model.getSource() != null
                        ? model.getSource().name()
                        : Image.ImageSource.URL.name()
        );

        entity.setSortOrder(model.getSortOrder());
        entity.setPrimary(model.isPrimary());
        entity.setIsActive(model.getIsActive());
        entity.setCreatedAt(model.getCreatedAt());
        entity.setUpdatedAt(model.getUpdatedAt());

        return entity;
    }
}