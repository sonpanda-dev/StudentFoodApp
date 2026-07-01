package com.example.studentfood.data.local.mapper;

import com.example.studentfood.data.local.entity.RoleEntity;
import com.example.studentfood.domain.model.Role;

public class RoleMapper {

    // ===================== ENTITY -> DOMAIN =====================
    public static Role toDomain(RoleEntity entity) {
        if (entity == null) return null;

        return new Role(
                entity.getRoleId(),
                entity.getRoleName(),
                entity.getDescription()
        );
    }

    // ===================== DOMAIN -> ENTITY =====================
    public static RoleEntity toEntity(Role role) {
        if (role == null) return null;

        return new RoleEntity(
                role.getRoleId(),
                role.getRoleName(),
                role.getDescription()
        );
    }
}