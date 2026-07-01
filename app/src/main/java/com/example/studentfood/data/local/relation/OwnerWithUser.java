package com.example.studentfood.data.local.relation;

import androidx.room.Embedded;
import androidx.room.Relation;

import com.example.studentfood.data.local.entity.OwnerEntity;
import com.example.studentfood.data.local.entity.UserEntity;

public class OwnerWithUser {

    @Embedded
    private UserEntity user;

    @Relation(
            parentColumn = "userId",
            entityColumn = "userId"
    )
    private OwnerEntity owner;

    public UserEntity getUser() {
        return user;
    }

    public void setUser(UserEntity user) {
        this.user = user;
    }

    public OwnerEntity getOwner() {
        return owner;
    }

    public void setOwner(OwnerEntity owner) {
        this.owner = owner;
    }
}