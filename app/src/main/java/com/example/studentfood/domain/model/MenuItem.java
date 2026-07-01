package com.example.studentfood.domain.model;

import android.os.Parcel;
import android.os.Parcelable;
import java.io.Serializable;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Objects;

/**
 * MenuItem: Model đồng bộ với TABLE_MENU_ITEM trong DBHelper.
 */
public class MenuItem implements Parcelable, Serializable {

    // ================== PERSISTENCE PROPERTIES (DB) ==================
    private String itemId;
    private String placeId;
    private String menuCategoryId; 
    private String itemName;
    private String description;
    private double price;
    private double originalPrice; 
    private int soldCount;
    private boolean isAvailable;   
    private boolean isActive;      
    private int sortOrder;         
    private long createdAt;
    private long updatedAt;
    
    // ================== RUNTIME / CACHE FIELDS ==================
    private Image image;           
    private int likes;             
    private boolean isLiked;       
    private float rating;
    private int reviewCount;

    public MenuItem() {
        long now = System.currentTimeMillis();
        this.createdAt = now;
        this.updatedAt = now;
        this.isAvailable = true;
        this.isActive = true;
    }

    // ================== GETTERS & SETTERS ==================

    public String getItemId() { return itemId; }
    public void setItemId(String itemId) { this.itemId = itemId; }

    public String getPlaceId() { return placeId; }
    public void setPlaceId(String placeId) { this.placeId = placeId; }

    public String getMenuCategoryId() { return menuCategoryId; }
    public void setMenuCategoryId(String menuCategoryId) { this.menuCategoryId = menuCategoryId; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public String getName() { return getItemName(); }
    public void setName(String name) { setItemName(name); }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public double getOriginalPrice() { return originalPrice; }
    public void setOriginalPrice(double originalPrice) { this.originalPrice = originalPrice; }

    public int getSoldCount() { return soldCount; }
    public void setSoldCount(int soldCount) { this.soldCount = soldCount; }

    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean available) { isAvailable = available; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }

    public Image getImage() { return image; }
    public void setImage(Image image) { this.image = image; }

    public int getLikes() { return likes; }
    public void setLikes(int likes) { this.likes = likes; }

    public boolean isLiked() { return isLiked; }
    public void setLiked(boolean liked) { isLiked = liked; }

    public float getRating() { return rating; }
    public void setRating(float rating) { this.rating = rating; }

    public int getReviewCount() { return reviewCount; }
    public void setReviewCount(int reviewCount) { this.reviewCount = reviewCount; }

    // ================== HELPER METHODS ==================

    public String getFormattedPrice() {
        if (price <= 0) return "Liên hệ";
        try {
            NumberFormat nf = NumberFormat.getInstance(new Locale("vi", "VN"));
            return nf.format(price) + "đ";
        } catch (Exception e) {
            return (int) price + "đ";
        }
    }

    public String getFormattedRating() {
        return String.format(Locale.getDefault(), "%.1f ⭐ (%d)", rating, reviewCount);
    }

    public String getFormattedLikes() {
        if (likes >= 1000) {
            return String.format(Locale.getDefault(), "%.1fk", likes / 1000.0);
        }
        return String.valueOf(likes);
    }

    public String getFormattedSold() {
        return isAvailable ? "Đang bán" : "Tạm hết";
    }

    public String getPriceAfterDiscount(int discountPercent) {
        double discountedPrice = price * (1 - discountPercent / 100.0);
        NumberFormat nf = NumberFormat.getInstance(new Locale("vi", "VN"));
        return nf.format(discountedPrice) + "đ";
    }

    public String getImageUrl() {
        return (image != null && image.getImageValue() != null) ? image.getImageValue() : "";
    }

    public void setImageUrl(String url) {
        if (url == null || url.isEmpty()) {
            this.image = null;
            return;
        }
        if (this.image == null) {
            this.image = new Image();
        }
        this.image.setImageValue(url);
    }

    public void toggleLike() {
        this.isLiked = !this.isLiked;
        if (this.isLiked) {
            this.likes++;
        } else {
            this.likes = Math.max(0, this.likes - 1);
        }
    }

    public boolean hasDiscount() {
        return originalPrice > price;
    }

    // ================== SYSTEM METHODS ==================

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MenuItem menuItem = (MenuItem) o;
        return Objects.equals(itemId, menuItem.itemId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(itemId);
    }

    // ================== PARCELABLE ==================

    protected MenuItem(Parcel in) {
        itemId = in.readString();
        placeId = in.readString();
        menuCategoryId = in.readString();
        itemName = in.readString();
        description = in.readString();
        price = in.readDouble();
        originalPrice = in.readDouble();
        soldCount = in.readInt();
        isAvailable = in.readByte() != 0;
        isActive = in.readByte() != 0;
        sortOrder = in.readInt();
        createdAt = in.readLong();
        updatedAt = in.readLong();
        image = in.readParcelable(Image.class.getClassLoader());
        likes = in.readInt();
        isLiked = in.readByte() != 0;
        rating = in.readFloat();
        reviewCount = in.readInt();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(itemId);
        dest.writeString(placeId);
        dest.writeString(menuCategoryId);
        dest.writeString(itemName);
        dest.writeString(description);
        dest.writeDouble(price);
        dest.writeDouble(originalPrice);
        dest.writeInt(soldCount);
        dest.writeByte((byte) (isAvailable ? 1 : 0));
        dest.writeByte((byte) (isActive ? 1 : 0));
        dest.writeInt(sortOrder);
        dest.writeLong(createdAt);
        dest.writeLong(updatedAt);
        dest.writeParcelable(image, flags);
        dest.writeInt(likes);
        dest.writeByte((byte) (isLiked ? 1 : 0));
        dest.writeFloat(rating);
        dest.writeInt(reviewCount);
    }

    @Override
    public int describeContents() { return 0; }

    public static final Creator<MenuItem> CREATOR = new Creator<MenuItem>() {
        @Override
        public MenuItem createFromParcel(Parcel in) { return new MenuItem(in); }
        @Override
        public MenuItem[] newArray(int size) { return new MenuItem[size]; }
    };
}
