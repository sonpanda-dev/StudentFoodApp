package com.example.studentfood.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "owners",
        foreignKeys = @ForeignKey(
                entity = UserEntity.class,
                parentColumns = "userId",
                childColumns = "userId"
        )
)
public class OwnerEntity {

    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "userId")
    private String userId;

    @ColumnInfo(name = "businessLicense")
    private String businessLicense;

    @ColumnInfo(name = "isVerified")
    private boolean isVerified;

    public OwnerEntity() {
    }

    public OwnerEntity(
            @NonNull String userId,
            String businessLicense,
            boolean isVerified
    ) {
        this.userId = userId;
        this.businessLicense = businessLicense;
        this.isVerified = isVerified;
    }

    @NonNull
    public String getUserId() {
        return userId;
    }

    public void setUserId(@NonNull String userId) {
        this.userId = userId;
    }

    public String getBusinessLicense() {
        return businessLicense;
    }

    public void setBusinessLicense(String businessLicense) {
        this.businessLicense = businessLicense;
    }

    public boolean isVerified() {
        return isVerified;
    }

    public void setVerified(boolean verified) {
        isVerified = verified;
    }
}