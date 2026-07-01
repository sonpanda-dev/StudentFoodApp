package com.example.studentfood.data.local.mapper;

import com.example.studentfood.data.local.entity.OwnerEntity;
import com.example.studentfood.data.local.entity.UserEntity;
import com.example.studentfood.data.local.relation.OwnerWithUser;
import com.example.studentfood.domain.model.Owner;
import com.example.studentfood.domain.model.User;

public class OwnerMapper {

    public static Owner toDomain(OwnerEntity entity) {

        if (entity == null) return null;

        Owner owner = new Owner();

        owner.setUserId(entity.getUserId());
        owner.setBusinessLicense(entity.getBusinessLicense());
        owner.setVerified(entity.isVerified());

        return owner;
    }

    public static Owner toDomain(OwnerWithUser relation) {

        if (relation == null) return null;

        Owner owner = new Owner();

        UserEntity userEntity = relation.getUser();
        OwnerEntity ownerEntity = relation.getOwner();

        if (userEntity != null) {

            owner.setUserId(userEntity.getUserId());
            owner.setUsername(userEntity.getUsername());
            owner.setPassword(userEntity.getPassword());
            owner.setEmail(userEntity.getEmail());
            owner.setFullName(userEntity.getFullName());
            owner.setPhoneNumber(userEntity.getPhoneNumber());
            owner.setRoleId(userEntity.getRoleId());
            owner.setLocationId(userEntity.getLocationId());
            owner.setStatus(User.Status.fromInt(userEntity.getStatus()));
            owner.setCreatedAt(userEntity.getCreatedAt());
            owner.setUpdatedAt(userEntity.getUpdatedAt());
        }

        if (ownerEntity != null) {

            owner.setBusinessLicense(
                    ownerEntity.getBusinessLicense()
            );

            owner.setVerified(
                    ownerEntity.isVerified()
            );
        }

        return owner;
    }

    public static OwnerEntity toEntity(Owner owner) {

        if (owner == null) return null;

        OwnerEntity entity = new OwnerEntity();

        entity.setUserId(owner.getUserId());
        entity.setBusinessLicense(
                owner.getBusinessLicense()
        );
        entity.setVerified(
                owner.isVerified()
        );

        return entity;
    }
}