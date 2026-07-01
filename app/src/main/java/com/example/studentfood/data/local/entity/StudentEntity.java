package com.example.studentfood.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import static androidx.room.ForeignKey.CASCADE;

@Entity(
        tableName = "students",
        foreignKeys = {
                @ForeignKey(
                        entity = UserEntity.class,
                        parentColumns = "userId",
                        childColumns = "userId",
                        onDelete = CASCADE
                )
        },
        indices = {
                @Index(value = {"userId"}, unique = true),
                @Index(value = {"university"}),
                @Index(value = {"rewardPoints"})
        }
)
public class StudentEntity {

    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "userId")
    private String userId; // PK = FK to users table

    @ColumnInfo(name = "university")
    private String university;

    @ColumnInfo(name = "rewardPoints")
    private int rewardPoints;

    // ================== DEFAULT ==================

    public StudentEntity() {
        this.rewardPoints = 0;
    }

    // ================== GETTERS / SETTERS ==================

    @NonNull
    public String getUserId() {
        return userId;
    }

    public void setUserId(@NonNull String userId) {
        this.userId = userId;
    }

    public String getUniversity() {
        return university;
    }

    public void setUniversity(String university) {
        this.university = university;
    }

    public int getRewardPoints() {
        return rewardPoints;
    }

    public void setRewardPoints(int rewardPoints) {
        this.rewardPoints = rewardPoints;
    }
}