package com.example.studentfood.data.local.mapper;

import com.example.studentfood.data.local.entity.AdminEntity;
import com.example.studentfood.data.local.entity.UserEntity;
import com.example.studentfood.data.local.relation.AdminWithUser;
import com.example.studentfood.domain.model.Admin;
import com.example.studentfood.domain.model.User;

public class AdminMapper {

    // ================= ENTITY -> DOMAIN =================

    public static Admin toDomain(AdminEntity entity) {

        if (entity == null) return null;

        Admin admin = new Admin();

        admin.setUserId(entity.getUserId());
        admin.setStaffId(entity.getStaffId());
        admin.setAdminLevel(entity.getAdminLevel());

        return admin;
    }

    // ================= RELATION -> DOMAIN =================

    public static Admin toDomain(AdminWithUser relation) {

        if (relation == null) return null;

        Admin admin = new Admin();

        UserEntity userEntity = relation.getUser();
        AdminEntity adminEntity = relation.getAdmin();

        if (userEntity != null) {

            admin.setUserId(userEntity.getUserId());
            admin.setUsername(userEntity.getUsername());
            admin.setPassword(userEntity.getPassword());
            admin.setEmail(userEntity.getEmail());
            admin.setFullName(userEntity.getFullName());
            admin.setPhoneNumber(userEntity.getPhoneNumber());
            admin.setRoleId(userEntity.getRoleId());
            admin.setLocationId(userEntity.getLocationId());

            admin.setStatus(
                    User.Status.fromInt(
                            userEntity.getStatus()
                    )
            );

            admin.setCreatedAt(userEntity.getCreatedAt());
            admin.setUpdatedAt(userEntity.getUpdatedAt());
        }

        if (adminEntity != null) {

            admin.setStaffId(
                    adminEntity.getStaffId()
            );

            admin.setAdminLevel(
                    adminEntity.getAdminLevel()
            );
        }

        return admin;
    }

    // ================= DOMAIN -> ENTITY =================

    public static AdminEntity toEntity(Admin admin) {

        if (admin == null) return null;

        AdminEntity entity = new AdminEntity();

        entity.setUserId(admin.getUserId());
        entity.setStaffId(admin.getStaffId());
        entity.setAdminLevel(admin.getAdminLevel());

        return entity;
    }
}