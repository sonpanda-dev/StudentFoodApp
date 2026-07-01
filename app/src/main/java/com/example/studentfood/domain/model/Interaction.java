package com.example.studentfood.domain.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Model Interaction: Lưu vết các tương tác của người dùng với các thực thể khác.
 * Đã được chuẩn hóa toàn bộ thuộc tính sang dạng Enum chuẩn.
 */
public class Interaction implements Serializable {

    // ================== ENUMS DEFINITION ==================

    public enum RefType {
        PLACE, POST, REVIEW, COMMENT;

        public static RefType fromString(String value) {
            try {
                return RefType.valueOf(value.toUpperCase());
            } catch (Exception e) {
                return POST; // Giá trị fallback mặc định an toàn
            }
        }
    }

    public enum InteractionType {
        LIKE(0), DISLIKE(1), SHARE(2), VIEW(3), SAVE(4);

        private final int value;
        InteractionType(int value) { this.value = value; }
        public int getValue() { return value; }

        public static InteractionType fromInt(int value) {
            for (InteractionType type : values()) {
                if (type.value == value) return type;
            }
            return VIEW; // Mặc định nếu không khớp
        }

        public static InteractionType fromString(String value) {
            try {
                return InteractionType.valueOf(value.toUpperCase());
            } catch (Exception e) {
                return VIEW;
            }
        }
    }

    // ================== PERSISTENCE PROPERTIES (DB) ==================
    private String interactionId;
    private String userId;
    private String refId;          // ID của đối tượng được tương tác (PostId, PlaceId...)
    private RefType refType;       // Loại đối tượng sử dụng Enum
    private InteractionType interactionType; // Loại tương tác sử dụng Enum
    private long createdAt;
    private long updatedAt;

    public Interaction() {
        long now = System.currentTimeMillis();
        this.createdAt = now;
        this.updatedAt = now;
        this.refType = RefType.POST;
        this.interactionType = InteractionType.VIEW;
    }

    // ================== GETTERS & SETTERS ==================

    public String getInteractionId() { return interactionId; }
    public void setInteractionId(String interactionId) { this.interactionId = interactionId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getRefId() { return refId; }
    public void setRefId(String refId) { this.refId = refId; }

    public RefType getRefType() { return refType; }
    public void setRefType(RefType refType) { this.refType = refType; }

    public InteractionType getInteractionType() { return interactionType; }
    public void setInteractionType(InteractionType interactionType) { this.interactionType = interactionType; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }

    // ================== DB & ROOM HELPERS ==================

    /**
     * Trả về chuỗi String của RefType để lưu vào Database.
     */
    public String getRefTypeName() {
        return refType != null ? refType.name() : RefType.POST.name();
    }

    /**
     * Trả về giá trị số (int) của InteractionType để lưu vào Database tối ưu dung lượng.
     */
    public int getInteractionTypeValue() {
        return interactionType != null ? interactionType.getValue() : InteractionType.VIEW.getValue();
    }

    // ================== UTILS ==================

    public boolean isLike() { return interactionType == InteractionType.LIKE; }
    public boolean isShare() { return interactionType == InteractionType.SHARE; }
    public boolean isView() { return interactionType == InteractionType.VIEW; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Interaction)) return false;
        Interaction that = (Interaction) o;
        return Objects.equals(interactionId, that.interactionId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(interactionId);
    }

    @Override
    public String toString() {
        return "Interaction{" +
                "id='" + interactionId + '\'' +
                ", type=" + interactionType +
                ", target=" + refType +
                '}';
    }
}