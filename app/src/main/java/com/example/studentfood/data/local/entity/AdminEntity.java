package com.example.studentfood.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "admins",
        foreignKeys = @ForeignKey(
                entity = UserEntity.class,
                parentColumns = "userId",
                childColumns = "userId"
        )
)
public class AdminEntity {

    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "userId")
    private String userId;

    @ColumnInfo(name = "staffId")
    private String staffId;

    @ColumnInfo(name = "adminLevel")
    private int adminLevel;

    public AdminEntity() {
    }

    public AdminEntity(
            @NonNull String userId,
            String staffId,
            int adminLevel
    ) {
        this.userId = userId;
        this.staffId = staffId;
        this.adminLevel = adminLevel;
    }

    @NonNull
    public String getUserId() {
        return userId;
    }

    public void setUserId(@NonNull String userId) {
        this.userId = userId;
    }

    public String getStaffId() {
        return staffId;
    }

    public void setStaffId(String staffId) {
        this.staffId = staffId;
    }

    public int getAdminLevel() {
        return adminLevel;
    }

    public void setAdminLevel(int adminLevel) {
        this.adminLevel = adminLevel;
    }
}