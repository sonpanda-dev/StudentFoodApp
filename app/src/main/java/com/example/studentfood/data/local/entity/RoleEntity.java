package com.example.studentfood.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "roles",
        indices = {
                @Index(value = {"roleName"}, unique = true)
        }
)
public class RoleEntity {

    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "roleId")
    private String roleId;

    @NonNull
    @ColumnInfo(name = "roleName")
    private String roleName;

    @ColumnInfo(name = "description")
    private String description;

    public RoleEntity() {
    }

    public RoleEntity(@NonNull String roleId,
                      @NonNull String roleName,
                      String description) {
        this.roleId = roleId;
        this.roleName = roleName;
        this.description = description;
    }

    @NonNull
    public String getRoleId() {
        return roleId;
    }

    public void setRoleId(@NonNull String roleId) {
        this.roleId = roleId;
    }

    @NonNull
    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(@NonNull String roleName) {
        this.roleName = roleName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}