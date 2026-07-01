package com.example.studentfood.domain.model;

import android.os.Parcel;
import android.os.Parcelable;
import java.io.Serializable;

public class User implements Parcelable, Serializable {

    public enum Status {
        BANNED(0), ACTIVE(1), PENDING(2);
        private final int value;
        Status(int value) { this.value = value; }
        public int getValue() { return value; }
        public static Status fromInt(int value) {
            for (Status s : Status.values()) {
                if (s.value == value) return s;
            }
            return ACTIVE;
        }
    }

    public enum Role {
        STUDENT, OWNER, ADMIN
    }

    private String userId;
    private String username;
    private String password;
    private String email;
    private String fullName;
    private String phoneNumber;
    private Image avatar;
    private String roleId;
    private String locationId;
    private Status status; 
    private long createdAt;
    private long updatedAt;

    private Role role;
    private Location location;

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public User() {
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
        this.status = Status.ACTIVE;
    }

    // Getters / Setters
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public Image getAvatar() { return avatar; }
    public void setAvatar(Image avatar) { this.avatar = avatar; }

    public String getAvatarUrl() {
        return (avatar != null) ? avatar.getImageValue() : null;
    }

    public void setAvatarUrl(String url) {
        if (url == null) {
            this.avatar = null;
            return;
        }
        if (this.avatar == null) {
            this.avatar = new Image();
            this.avatar.setType(Image.ImageType.AVATAR);
            this.avatar.setSource(Image.ImageSource.URL);
            this.avatar.setRefType(Image.RefType.USER);
        }
        this.avatar.setImageValue(url);
    }
    public String getRoleId() { return roleId; }
    public void setRoleId(String roleId) { this.roleId = roleId; }
    public String getLocationId() { return locationId; }
    public void setLocationId(String locationId) { this.locationId = locationId; }
    
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public int getStatusInt() { return status != null ? status.getValue() : Status.ACTIVE.getValue(); }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }
    public Location getLocation() { return location; }
    public void setLocation(Location location) { this.location = location; }

    // Parcelable Implementation
    protected User(Parcel in) {
        userId = in.readString();
        username = in.readString();
        password = in.readString();
        email = in.readString();
        fullName = in.readString();
        phoneNumber = in.readString();
        avatar = in.readParcelable(Image.class.getClassLoader());
        roleId = in.readString();
        locationId = in.readString();
        status = Status.fromInt(in.readInt());
        createdAt = in.readLong();
        updatedAt = in.readLong();
        location = in.readParcelable(Location.class.getClassLoader());
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(userId);
        dest.writeString(username);
        dest.writeString(password);
        dest.writeString(email);
        dest.writeString(fullName);
        dest.writeString(phoneNumber);
        dest.writeParcelable(avatar, flags);
        dest.writeString(roleId);
        dest.writeString(locationId);
        dest.writeInt(getStatusInt());
        dest.writeLong(createdAt);
        dest.writeLong(updatedAt);
        dest.writeParcelable(location, flags);
    }

    @Override
    public int describeContents() { return 0; }
    public static final Creator<User> CREATOR = new Creator<User>() {
        @Override public User createFromParcel(Parcel in) { return new User(in); }
        @Override public User[] newArray(int size) { return new User[size]; }
    };
}
