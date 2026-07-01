package com.example.studentfood.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import static androidx.room.ForeignKey.CASCADE;

@Entity(
        tableName = "users",
        foreignKeys = {
                @ForeignKey(
                        entity = RoleEntity.class,
                        parentColumns = "roleId",
                        childColumns = "roleId",
                        onDelete = CASCADE
                ),
                @ForeignKey(
                        entity = LocationEntity.class,
                        parentColumns = "locationId",
                        childColumns = "locationId",
                        onDelete = CASCADE
                )
        },
        indices = {
                @Index(value = {"username"}, unique = true),
                @Index(value = {"email"}, unique = true),
                @Index(value = {"roleId"}),
                @Index(value = {"locationId"}),
                @Index(value = {"status"}),
                @Index(value = {"createdAt"})
        }
)
public class UserEntity {

    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "userId")
    private String userId;

    @NonNull
    @ColumnInfo(name = "username")
    private String username;

    @NonNull
    @ColumnInfo(name = "password")
    private String password;

    @NonNull
    @ColumnInfo(name = "email")
    private String email;

    @ColumnInfo(name = "fullName")
    private String fullName;

    @ColumnInfo(name = "phone")
    private String phoneNumber;

    @ColumnInfo(name = "roleId")
    private String roleId;

    @ColumnInfo(name = "locationId")
    private String locationId;

    @ColumnInfo(name = "status")
    private int status; // 0 BAN, 1 ACTIVE, 2 PENDING

    @ColumnInfo(name = "createdAt")
    private long createdAt;

    @ColumnInfo(name = "updatedAt")
    private long updatedAt;

    // ================== DEFAULT ==================

    public UserEntity() {
        this.status = 1;
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
    }

    // ================== GETTERS / SETTERS ==================

    @NonNull
    public String getUserId() {
        return userId;
    }

    public void setUserId(@NonNull String userId) {
        this.userId = userId;
    }

    @NonNull
    public String getUsername() {
        return username;
    }

    public void setUsername(@NonNull String username) {
        this.username = username;
    }

    @NonNull
    public String getPassword() {
        return password;
    }

    public void setPassword(@NonNull String password) {
        this.password = password;
    }

    @NonNull
    public String getEmail() {
        return email;
    }

    public void setEmail(@NonNull String email) {
        this.email = email;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    @ColumnInfo(name = "avatar")
    private String avatar;

    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }

    public String getRoleId() {
        return roleId;
    }

    public void setRoleId(String roleId) {
        this.roleId = roleId;
    }

    public String getLocationId() {
        return locationId;
    }

    public void setLocationId(String locationId) {
        this.locationId = locationId;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }
}