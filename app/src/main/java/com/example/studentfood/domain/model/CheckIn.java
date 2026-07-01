package com.example.studentfood.domain.model;

import java.io.Serializable;

public class CheckIn implements Serializable {
    private String checkinId;
    private String userId;
    private String placeId;
    private long checkinTime;
    private String note;
    private long createdAt;

    public CheckIn() {
        long now = System.currentTimeMillis();
        this.checkinTime = now;
        this.createdAt = now;
    }

    public String getCheckinId() { return checkinId; }
    public void setCheckinId(String checkinId) { this.checkinId = checkinId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getPlaceId() { return placeId; }
    public void setPlaceId(String placeId) { this.placeId = placeId; }

    public long getCheckinTime() { return checkinTime; }
    public void setCheckinTime(long checkinTime) { this.checkinTime = checkinTime; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
