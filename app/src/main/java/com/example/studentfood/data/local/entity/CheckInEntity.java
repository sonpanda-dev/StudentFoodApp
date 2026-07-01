package com.example.studentfood.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "checkins",
        foreignKeys = {
                @ForeignKey(
                        entity = UserEntity.class,
                        parentColumns = "userId",
                        childColumns = "userId",
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = PlaceEntity.class,
                        parentColumns = "placeId",
                        childColumns = "placeId",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {
                @Index(value = {"userId", "placeId", "checkinTime"}, unique = true),
                @Index(value = {"userId"}, name = "idx_checkin_user"),
                @Index(value = {"placeId"}, name = "idx_checkin_place"),
                @Index(value = {"placeId", "checkinTime"}, name = "idx_checkin_place_time")
        }
)
public class CheckInEntity {

    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "checkinId")
    private String checkinId;

    @NonNull
    @ColumnInfo(name = "userId")
    private String userId;

    @NonNull
    @ColumnInfo(name = "placeId")
    private String placeId;

    @ColumnInfo(name = "checkinTime")
    private long checkinTime;

    @ColumnInfo(name = "note")
    private String note;

    @ColumnInfo(name = "createdAt")
    private long createdAt;

    public CheckInEntity() {}

    @NonNull
    public String getCheckinId() { return checkinId; }
    public void setCheckinId(@NonNull String checkinId) { this.checkinId = checkinId; }

    @NonNull
    public String getUserId() { return userId; }
    public void setUserId(@NonNull String userId) { this.userId = userId; }

    @NonNull
    public String getPlaceId() { return placeId; }
    public void setPlaceId(@NonNull String placeId) { this.placeId = placeId; }

    public long getCheckinTime() { return checkinTime; }
    public void setCheckinTime(long checkinTime) { this.checkinTime = checkinTime; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
