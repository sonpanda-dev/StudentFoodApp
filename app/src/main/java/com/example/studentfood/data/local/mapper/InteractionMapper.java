package com.example.studentfood.data.local.mapper;

import com.example.studentfood.data.local.entity.InteractionEntity;
import com.example.studentfood.domain.model.Interaction;

public class InteractionMapper {

    // ========================== ENTITY -> DOMAIN ==========================
    public static Interaction toDomain(InteractionEntity entity) {
        if (entity == null) return null;

        Interaction interaction = new Interaction();

        interaction.setInteractionId(entity.getInteractionId());
        interaction.setUserId(entity.getUserId());
        interaction.setRefId(entity.getRefId());

        // Enum mapping
        interaction.setRefType(
                Interaction.RefType.fromString(entity.getRefType())
        );

        interaction.setInteractionType(
                Interaction.InteractionType.fromString(entity.getInteractionType())
        );

        interaction.setCreatedAt(entity.getCreatedAt());
        interaction.setUpdatedAt(entity.getUpdatedAt());

        return interaction;
    }

    // ========================== DOMAIN -> ENTITY ==========================
    public static InteractionEntity toEntity(Interaction interaction) {
        if (interaction == null) return null;

        InteractionEntity entity = new InteractionEntity();

        entity.setInteractionId(interaction.getInteractionId());
        entity.setUserId(interaction.getUserId());
        entity.setRefId(interaction.getRefId());

        // Enum -> String for DB
        entity.setRefType(
                interaction.getRefType() != null
                        ? interaction.getRefType().name()
                        : Interaction.RefType.POST.name()
        );

        entity.setInteractionType(
                interaction.getInteractionType() != null
                        ? interaction.getInteractionType().name()
                        : Interaction.InteractionType.VIEW.name()
        );

        entity.setCreatedAt(interaction.getCreatedAt());
        entity.setUpdatedAt(System.currentTimeMillis());

        return entity;
    }

    // ========================== SAFE HELPERS ==========================

    public static String toRefTypeString(Interaction.RefType type) {
        return type != null ? type.name() : Interaction.RefType.POST.name();
    }

    public static String toInteractionTypeString(Interaction.InteractionType type) {
        return type != null ? type.name() : Interaction.InteractionType.VIEW.name();
    }

    public static Interaction.RefType toRefType(String value) {
        return Interaction.RefType.fromString(value);
    }

    public static Interaction.InteractionType toInteractionType(String value) {
        return Interaction.InteractionType.fromString(value);
    }
}