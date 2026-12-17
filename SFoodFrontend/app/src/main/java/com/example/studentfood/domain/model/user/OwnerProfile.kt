package com.example.studentfood.domain.model.user

import android.os.Parcel
import android.os.Parcelable
import java.io.Serializable

/**
 * Thông tin riêng của Owner (chủ quán ăn), gắn với User qua composition
 * (User.ownerProfile). Không kế thừa User để tránh vỡ Parcelable/Serializable.
 */
class OwnerProfile : Parcelable, Serializable {
    // ================== GETTERS & SETTERS ==================
    // ================== PERSISTENCE PROPERTIES (DB) ==================
    @JvmField
    var userId: String? = null // Foreign key to User table
    @JvmField
    var businessLicense: String? = null
    var isVerified: Boolean = false

    // Giữ tương thích với code cũ đang gọi getRestaurantId()/setRestaurantId()
    // Runtime / Cache fields
    var restaurantId: String? = null // Linked via Place table
    var ratingAverage: Float = 0f // From stats

    // Alias cho code Java đang gọi getPlaceId()/setPlaceId()
    fun getPlaceId(): String? = restaurantId
    fun setPlaceId(placeId: String?) { this.restaurantId = placeId }

    constructor()

    // Parcelable Implementation
    protected constructor(`in`: Parcel) {
        userId = `in`.readString()
        businessLicense = `in`.readString()
        this.isVerified = `in`.readByte().toInt() != 0
        this.restaurantId = `in`.readString()
        ratingAverage = `in`.readFloat()
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeString(userId)
        dest.writeString(businessLicense)
        dest.writeByte((if (this.isVerified) 1 else 0).toByte())
        dest.writeString(this.restaurantId)
        dest.writeFloat(ratingAverage)
    }

    override fun describeContents(): Int {
        return 0
    }

    override fun toString(): String {
        return "OwnerProfile{" +
                "userId='" + userId + '\'' +
                ", businessLicense='" + businessLicense + '\'' +
                ", verified=" + this.isVerified +
                ", placeId='" + this.restaurantId + '\'' +
                '}'
    }

    companion object {
        val CREATOR: Parcelable.Creator<OwnerProfile?> =
            object : Parcelable.Creator<OwnerProfile?> {
                override fun createFromParcel(`in`: Parcel): OwnerProfile {
                    return OwnerProfile(`in`)
                }

                override fun newArray(size: Int): Array<OwnerProfile?> {
                    return arrayOfNulls<OwnerProfile>(size)
                }
            }
    }
}
