package com.example.studentfood.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "places",
        foreignKeys = {
                @ForeignKey(
                        entity = LocationEntity.class,
                        parentColumns = "locationId",
                        childColumns = "locationId",
                        onDelete = ForeignKey.SET_NULL // Nếu khu vực bị xóa, quán ăn vẫn giữ lại, cột locationId về NULL
                ),
                @ForeignKey(
                        entity = OwnerEntity.class,
                        parentColumns = "userId",
                        childColumns = "ownerId",
                        onDelete = ForeignKey.SET_NULL // Nếu tài khoản chủ bị xóa, quán ăn vẫn tồn tại dữ liệu cộng đồng
                )
        },
        indices = {
                // 1. Lấy quán ăn theo khu vực địa lý (Hiển thị danh sách quanh trường học)
                @Index(value = {"locationId"}, name = "idx_place_location"),

                // 2. Lấy danh sách quán ăn thuộc quyền quản lý của một chủ quán (Màn hình quản lý của Owner)
                @Index(value = {"ownerId"}, name = "idx_place_owner"),

                // 3. Lọc nhanh trạng thái hoạt động của quán (Đang mở cửa / Đã đóng cửa ẩn)
                @Index(value = {"isActive"}, name = "idx_place_active"),

                // 4. Lọc theo thể loại quán ăn (Restaurant, Cafe, Street Food...)
                @Index(value = {"placeType"}, name = "idx_place_type"),

                // 5. Lọc quán ăn theo phong cách ẩm thực (Việt Nam, Hàn Quốc, Nhật Bản...)
                @Index(value = {"cuisine"}, name = "idx_place_cuisine"),

                // 6. Sắp xếp danh sách theo số sao đánh giá cao nhất (Top Rated)
                @Index(value = {"rating"}, name = "idx_place_rating"),

                // 7. Sắp xếp danh sách theo số lượng review (Popular / Thịnh hành)
                @Index(value = {"totalReviews"}, name = "idx_place_reviews"),

                // 8. Index phức hợp siêu quan trọng: Tải danh sách quán đang hoạt động có đánh giá cao nhất lên màn hình chính (Home Feed)
                @Index(value = {"isActive", "rating"}, name = "idx_place_active_rating"),

                // 9. Index phức hợp nâng cao: Phục vụ bộ lọc tìm kiếm nhanh trên bản đồ (Tìm quán Cafe / Quán ăn vặt tại một khu vực cụ thể)
                @Index(value = {"locationId", "placeType"}, name = "idx_place_location_type")
        }
)
public class PlaceEntity {

    @PrimaryKey
    @NonNull
    private String placeId;

    private String locationId;
    private String ownerId;

    private String placeName;
    private String description;

    private float rating;
    private int totalReviews;

    private String placeType;
    private String source;

    private String cuisine;
    private String statusNote;

    private String phone;
    private String email;
    private String website;
    private Double lat;
    private Double lon;

    private String openingHours;

    private long openTimeMillis;
    private long closeTimeMillis;

    private boolean isPartner;
    private String osmTagsJson;

    private boolean isActive;

    private long createdAt;
    private long updatedAt;

    public PlaceEntity() {}

    // getters setters

    @NonNull public String getPlaceId() { return placeId; }
    public void setPlaceId(@NonNull String placeId) { this.placeId = placeId; }

    public String getLocationId() { return locationId; }
    public void setLocationId(String locationId) { this.locationId = locationId; }

    public String getOwnerId() { return ownerId; }
    public void setOwnerId(String ownerId) { this.ownerId = ownerId; }

    public String getPlaceName() { return placeName; }
    public void setPlaceName(String placeName) { this.placeName = placeName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public float getRating() { return rating; }
    public void setRating(float rating) { this.rating = rating; }

    public int getTotalReviews() { return totalReviews; }
    public void setTotalReviews(int totalReviews) { this.totalReviews = totalReviews; }

    public Double getLat() {
        return lat;
    }

    public void setLat(Double lat) {
        this.lat = lat;
    }

    public Double getLon() {
        return lon;
    }

    public void setLon(Double lon) {
        this.lon = lon;
    }

    public String getPlaceType() { return placeType; }
    public void setPlaceType(String placeType) { this.placeType = placeType; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public String getCuisine() { return cuisine; }
    public void setCuisine(String cuisine) { this.cuisine = cuisine; }

    public String getStatusNote() { return statusNote; }
    public void setStatusNote(String statusNote) { this.statusNote = statusNote; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }

    public String getOpeningHours() { return openingHours; }
    public void setOpeningHours(String openingHours) { this.openingHours = openingHours; }

    public long getOpenTimeMillis() { return openTimeMillis; }
    public void setOpenTimeMillis(long openTimeMillis) { this.openTimeMillis = openTimeMillis; }

    public long getCloseTimeMillis() { return closeTimeMillis; }
    public void setCloseTimeMillis(long closeTimeMillis) { this.closeTimeMillis = closeTimeMillis; }

    public boolean isPartner() { return isPartner; }
    public void setPartner(boolean partner) { isPartner = partner; }

    public String getOsmTagsJson() { return osmTagsJson; }
    public void setOsmTagsJson(String osmTagsJson) { this.osmTagsJson = osmTagsJson; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }
}