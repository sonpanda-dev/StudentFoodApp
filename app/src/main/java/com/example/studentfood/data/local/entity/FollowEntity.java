package com.example.studentfood.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;

@Entity(
        tableName = "follows",
        primaryKeys = {"followerId", "followingId"},
        foreignKeys = {
                @ForeignKey(
                        entity = UserEntity.class,
                        parentColumns = "userId",
                        childColumns = "followerId",
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = UserEntity.class,
                        parentColumns = "userId",
                        childColumns = "followingId",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {
                @Index(value = {"followingId"}, name = "idx_follow_following")
        }
)
public class FollowEntity {

    @NonNull
    @ColumnInfo(name = "followerId")
    private String followerId;

    @NonNull
    @ColumnInfo(name = "followingId")
    private String followingId;

    @ColumnInfo(name = "createdAt")
    private long createdAt;

    public FollowEntity() {}

    @NonNull
    public String getFollowerId() { return followerId; }
    public void setFollowerId(@NonNull String followerId) { this.followerId = followerId; }

    @NonNull
    public String getFollowingId() { return followingId; }
    public void setFollowingId(@NonNull String followingId) { this.followingId = followingId; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
