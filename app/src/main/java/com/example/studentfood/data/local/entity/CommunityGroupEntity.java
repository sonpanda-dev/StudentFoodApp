package com.example.studentfood.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "community_groups",
        foreignKeys = {
                @ForeignKey(
                        entity = UserEntity.class,
                        parentColumns = "userId",
                        childColumns = "userId",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {
                @Index(value = {"userId"}, name = "idx_group_owner"),
                @Index(value = {"groupName"}, name = "idx_group_name"),
                @Index(value = {"category"}, name = "idx_group_category")
        }
)
public class CommunityGroupEntity {

    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "groupId")
    private String groupId;

    @NonNull
    @ColumnInfo(name = "userId")
    private String userId;

    @ColumnInfo(name = "groupName")
    private String groupName;

    @ColumnInfo(name = "description")
    private String description;

    @ColumnInfo(name = "coverImageUrl")
    private String coverImageUrl;

    @ColumnInfo(name = "isActive")
    private boolean isActive;

    @ColumnInfo(name = "memberCount")
    private int memberCount;

    @ColumnInfo(name = "postCount")
    private int postCount;

    @ColumnInfo(name = "category")
    private String category;

    @ColumnInfo(name = "createdAt")
    private long createdAt;

    @ColumnInfo(name = "updatedAt")
    private long updatedAt;

    public CommunityGroupEntity() {}

    @NonNull
    public String getGroupId() { return groupId; }
    public void setGroupId(@NonNull String groupId) { this.groupId = groupId; }

    @NonNull
    public String getUserId() { return userId; }
    public void setUserId(@NonNull String userId) { this.userId = userId; }

    public String getGroupName() { return groupName; }
    public void setGroupName(String groupName) { this.groupName = groupName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCoverImageUrl() { return coverImageUrl; }
    public void setCoverImageUrl(String coverImageUrl) { this.coverImageUrl = coverImageUrl; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public int getMemberCount() { return memberCount; }
    public void setMemberCount(int memberCount) { this.memberCount = memberCount; }

    public int getPostCount() { return postCount; }
    public void setPostCount(int postCount) { this.postCount = postCount; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }
}
