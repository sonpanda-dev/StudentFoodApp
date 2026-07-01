package com.example.studentfood.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "search_history",
        foreignKeys = {
                @ForeignKey(
                        entity = UserEntity.class,
                        parentColumns = "userId",
                        childColumns = "user_id",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {
                @Index(value = {"user_id"}),
                @Index(value = {"created_at"}),
                @Index(value = {"user_id", "created_at"}),
                @Index(value = {"ref_type"}),
                @Index(value = {"query"})
        }
)
public class SearchHistoryEntity {

    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "search_id")
    private String searchId;

    @ColumnInfo(name = "user_id")
    private String userId;

    @ColumnInfo(name = "ref_id")
    private String refId;

    /**
     * PLACE
     * POST
     * MENU_ITEM
     */
    @ColumnInfo(name = "ref_type")
    private String refType;

    @ColumnInfo(name = "query")
    private String queryText;

    @ColumnInfo(name = "search_type")
    private String searchType;

    @ColumnInfo(name = "created_at")
    private long createdAt;

    public SearchHistoryEntity() {
    }

    public SearchHistoryEntity(
            @NonNull String searchId,
            String userId,
            String refId,
            String refType,
            String queryText,
            String searchType,
            long createdAt
    ) {
        this.searchId = searchId;
        this.userId = userId;
        this.refId = refId;
        this.refType = refType;
        this.queryText = queryText;
        this.searchType = searchType;
        this.createdAt = createdAt;
    }

    public String getSearchId() {
        return searchId;
    }

    public void setSearchId(String searchId) {
        this.searchId = searchId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getRefId() {
        return refId;
    }

    public void setRefId(String refId) {
        this.refId = refId;
    }

    public String getRefType() {
        return refType;
    }

    public void setRefType(String refType) {
        this.refType = refType;
    }

    public String getQueryText() {
        return queryText;
    }

    public void setQueryText(String queryText) {
        this.queryText = queryText;
    }

    public String getSearchType() {
        return searchType;
    }

    public void setSearchType(String searchType) {
        this.searchType = searchType;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}