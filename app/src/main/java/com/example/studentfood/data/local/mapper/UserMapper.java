package com.example.studentfood.data.local.mapper;

import com.example.studentfood.data.local.entity.UserEntity;
import com.example.studentfood.data.local.relation.OwnerWithUser;
import com.example.studentfood.domain.model.Owner;
import com.example.studentfood.domain.model.User;

public class UserMapper {

    // ================= ENTITY -> DOMAIN =================
    public static User toDomain(UserEntity entity) {
        if (entity == null) return null;

        User user = new User();

        user.setUserId(entity.getUserId());
        user.setUsername(entity.getUsername());
        user.setPassword(entity.getPassword());
        user.setEmail(entity.getEmail());
        user.setFullName(entity.getFullName());
        user.setPhoneNumber(entity.getPhoneNumber());

        user.setRoleId(entity.getRoleId());
        user.setLocationId(entity.getLocationId());

        // status mapping (int -> enum)
        user.setStatus(User.Status.fromInt(entity.getStatus()));

        user.setCreatedAt(entity.getCreatedAt());
        user.setUpdatedAt(entity.getUpdatedAt());

        // NOTE: avatar + location sẽ attach ở Repository (không làm trong Mapper)
        return user;
    }

    public static Owner toOwnerDomain(OwnerWithUser relation) {
        if (relation == null || relation.getUser() == null) return null;

        User user = toDomain(relation.getUser());
        Owner owner = new Owner();

        // Copy fields from user
        owner.setUserId(user.getUserId());
        owner.setUsername(user.getUsername());
        owner.setEmail(user.getEmail());
        owner.setFullName(user.getFullName());
        owner.setPhoneNumber(user.getPhoneNumber());
        owner.setAvatar(user.getAvatar());
        owner.setRoleId(user.getRoleId());
        owner.setStatus(user.getStatus());
        owner.setCreatedAt(user.getCreatedAt());
        owner.setUpdatedAt(user.getUpdatedAt());

        // Add owner specific fields
        if (relation.getOwner() != null) {
            owner.setBusinessLicense(relation.getOwner().getBusinessLicense());
            owner.setVerified(relation.getOwner().isVerified());
        }

        return owner;
    }

    // ================= DOMAIN -> ENTITY =================
    public static UserEntity toEntity(User model) {
        if (model == null) return null;

        UserEntity entity = new UserEntity();

        entity.setUserId(model.getUserId());
        entity.setUsername(model.getUsername());
        entity.setPassword(model.getPassword());
        entity.setEmail(model.getEmail());
        entity.setFullName(model.getFullName());
        entity.setPhoneNumber(model.getPhoneNumber());

        entity.setRoleId(model.getRoleId());
        entity.setLocationId(model.getLocationId());

        // enum -> int
        entity.setStatus(model.getStatusInt());

        entity.setCreatedAt(model.getCreatedAt());
        entity.setUpdatedAt(model.getUpdatedAt());

        return entity;
    }
}
