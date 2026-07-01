package com.example.studentfood.data.local.relation;

import androidx.room.Embedded;
import androidx.room.Relation;

import com.example.studentfood.data.local.entity.AdminEntity;
import com.example.studentfood.data.local.entity.UserEntity;

public class AdminWithUser {

    @Embedded
    private UserEntity user;

    @Relation(
            parentColumn = "userId",
            entityColumn = "userId"
    )
    private AdminEntity admin;

    public UserEntity getUser() {
        return user;
    }

    public void setUser(UserEntity user) {
        this.user = user;
    }

    public AdminEntity getAdmin() {
        return admin;
    }

    public void setAdmin(AdminEntity admin) {
        this.admin = admin;
    }
}