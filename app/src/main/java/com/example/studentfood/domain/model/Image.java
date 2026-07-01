package com.example.studentfood.domain.model;

import android.os.Parcel;
import android.os.Parcelable;
import java.io.Serializable;
import java.util.Objects;

/**
 * Model Image: Quản lý hình ảnh tập trung cho toàn bộ hệ thống.
 * Đã chuẩn hóa thành Pure POJO và cập nhật đầy đủ thực thể hệ thống.
 */
public class Image implements Parcelable, Serializable {

    public enum ImageType {
        NORMAL(0),
        AVATAR(1),
        BANNER(2),
        DESCRIPTION(3),
        CATEGORY(4),
        MENU_ITEM(5),
        ITEM(6),
        PLACE(7),
        COMMENT(8),
        VIDEO(9),
        COVER(10),           // Ảnh bìa Group/Profile
        CHAT_ATTACHMENT(11), // Ảnh gửi trong Tin nhắn
        PROOF(12),           // Ảnh bằng chứng Duyệt quán/Report
        RECEIPT(13);         // Ảnh hóa đơn bữa ăn

        private final int value;
        ImageType(int value) { this.value = value; }
        public int getValue() { return value; }
        public static ImageType fromInt(int value) {
            for (ImageType type : values()) { if (type.value == value) return type; }
            return NORMAL;
        }
    }

    public enum ImageSource {
        LOCAL(0), URL(1);
        private final int value;
        ImageSource(int value) { this.value = value; }
        public int getValue() { return value; }
        public static ImageSource fromInt(int value) { return value == 0 ? LOCAL : URL; }
    }

    public enum RefType {
        USER,
        RESTAURANT,
        CATEGORY,
        MENU_ITEM,
        REVIEW,
        COMMENT,
        POST,
        PLACE,
        ITEM,
        COMMUNITY_GROUP, // Ảnh hội nhóm
        MESSAGE,         // Ảnh tin nhắn chat
        PROMOTION,       // Ảnh voucher/khuyến mãi
        MEAL_RECEIPT,    // Ảnh hóa đơn chi tiêu
        PLACE_CLAIM,     // Ảnh chứng minh chủ quán
        CHECKIN,         // Ảnh check-in tại quán
        REPORT;          // Ảnh bằng chứng report

        public static RefType fromString(String value) {
            try { return RefType.valueOf(value); } catch (Exception e) { return PLACE; }
        }
    }

    // ================== PERSISTENCE PROPERTIES (DB) ==================
    private String imageId;
    private String refId;
    private RefType refType;
    private String imageValue; // URL hoặc Tên file cục bộ
    private ImageType type;
    private ImageSource source;
    private int sortOrder;
    private boolean isPrimary;
    private int isActive; // 1: Active, 0: Inactive
    private long createdAt;
    private long updatedAt;

    public Image() {}

    // ================== GETTERS & SETTERS ==================

    public String getImageId() { return imageId; }
    public void setImageId(String imageId) { this.imageId = imageId; }

    public String getRefId() { return refId; }
    public void setRefId(String refId) { this.refId = refId; }

    public RefType getRefType() { return refType; }
    public void setRefType(RefType refType) { this.refType = refType; }

    public String getImageValue() { return imageValue; }
    public void setImageValue(String imageValue) { this.imageValue = imageValue; }

    // Alias for backward compatibility
    public String getUrl() { return imageValue; }
    public void setUrl(String url) { this.imageValue = url; }

    public ImageType getType() { return type; }
    public void setType(ImageType type) { this.type = type; }

    public ImageSource getSource() { return source; }
    public void setSource(ImageSource source) { this.source = source; }

    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }

    public boolean isPrimary() { return isPrimary; }
    public void setPrimary(boolean primary) { isPrimary = primary; }

    public int getIsActive() { return isActive; }
    public void setIsActive(int isActive) { this.isActive = isActive; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }

    // ================== HELPERS ==================
    public boolean isAvatar() { return type == ImageType.AVATAR; }
    public boolean isBanner() { return type == ImageType.BANNER; }
    public boolean isCover() { return type == ImageType.COVER; }
    public boolean isVideo() { return type == ImageType.VIDEO; }
    public boolean isUrl() { return source == ImageSource.URL; }
    public boolean isLocal() { return source == ImageSource.LOCAL; }

    public int getDrawableResId(android.content.Context context) {
        if (imageValue == null || imageValue.isEmpty()) return 0;
        return context.getResources().getIdentifier(imageValue, "drawable", context.getPackageName());
    }

    // DB Support helpers (Keep for DAO)
    public int getTypeValue() { return type != null ? type.getValue() : 0; }
    public void setTypeFromInt(int value) { this.type = ImageType.fromInt(value); }
    public int getSourceValue() { return source != null ? source.getValue() : 0; }
    public void setSourceFromInt(int value) { this.source = ImageSource.fromInt(value); }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Image)) return false;
        Image image = (Object) o instanceof Image ? (Image) o : null;
        return image != null && Objects.equals(imageId, image.imageId);
    }

    @Override
    public int hashCode() { return Objects.hash(imageId); }

    // ================== PARCELABLE IMPLEMENTATION ==================
    protected Image(Parcel in) {
        imageId = in.readString();
        refId = in.readString();
        String refTypeName = in.readString();
        refType = refTypeName != null ? RefType.fromString(refTypeName) : RefType.PLACE;
        imageValue = in.readString();
        type = ImageType.fromInt(in.readInt());
        source = ImageSource.fromInt(in.readInt());
        sortOrder = in.readInt();
        isPrimary = in.readByte() != 0;
        isActive = in.readInt();
        createdAt = in.readLong();
        updatedAt = in.readLong();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(imageId);
        dest.writeString(refId);
        dest.writeString(refType != null ? refType.name() : null);
        dest.writeString(imageValue);
        dest.writeInt(getTypeValue());
        dest.writeInt(getSourceValue());
        dest.writeInt(sortOrder);
        dest.writeByte((byte) (isPrimary ? 1 : 0));
        dest.writeInt(isActive);
        dest.writeLong(createdAt);
        dest.writeLong(updatedAt);
    }

    @Override
    public int describeContents() { return 0; }

    public static final Creator<Image> CREATOR = new Creator<Image>() {
        @Override
        public Image createFromParcel(Parcel in) { return new Image(in); }
        @Override
        public Image[] newArray(int size) { return new Image[size]; }
    };
}