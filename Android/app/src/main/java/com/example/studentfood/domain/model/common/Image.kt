package com.example.studentfood.domain.model.common

import android.content.Context
import android.os.Parcel
import android.os.Parcelable
import java.io.Serializable
import java.util.Objects

/**
 * Model Image: Quản lý hình ảnh tập trung cho toàn bộ hệ thống.
 * Đã chuẩn hóa thành Pure POJO và cập nhật đầy đủ thực thể hệ thống.
 */
class Image : Parcelable, Serializable {
    enum class ImageType(val value: Int) {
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
        COVER(10),  // Ảnh bìa Group/Profile
        CHAT_ATTACHMENT(11),  // Ảnh gửi trong Tin nhắn
        PROOF(12),  // Ảnh bằng chứng Duyệt quán/Report
        RECEIPT(13); // Ảnh hóa đơn bữa ăn

        companion object {
            fun fromInt(value: Int): ImageType {
                for (type in entries) {
                    if (type.value == value) return type
                }
                return ImageType.NORMAL
            }
        }
    }

    enum class ImageSource(val value: Int) {
        LOCAL(0), URL(1);

        companion object {
            fun fromInt(value: Int): ImageSource {
                return if (value == 0) ImageSource.LOCAL else ImageSource.URL
            }
        }
    }

    enum class RefType {
        USER,
        RESTAURANT,
        CATEGORY,
        MENU_ITEM,
        REVIEW,
        COMMENT,
        POST,
        PLACE,
        ITEM,
        COMMUNITY_GROUP,  // Ảnh hội nhóm
        MESSAGE,  // Ảnh tin nhắn chat
        PROMOTION,  // Ảnh voucher/khuyến mãi
        MEAL_RECEIPT,  // Ảnh hóa đơn chi tiêu
        PLACE_CLAIM,  // Ảnh chứng minh chủ quán
        CHECKIN,  // Ảnh check-in tại quán
        REPORT; // Ảnh bằng chứng report

        companion object {
            @JvmStatic
            fun fromString(value: String?): RefType {
                try {
                    return RefType.valueOf(value!!)
                } catch (e: Exception) {
                    return RefType.PLACE
                }
            }
        }
    }

    // ================== GETTERS & SETTERS ==================
    // ================== PERSISTENCE PROPERTIES (DB) ==================
    @JvmField var imageId: String? = null
    @JvmField var refId: String? = null
    @JvmField var refType: RefType? = null

    // Alias for backward compatibility
    var url: String? = null // URL hoặc Tên file cục bộ
    @JvmField var type: ImageType? = null
    @JvmField var source: ImageSource? = null
    @JvmField var sortOrder: Int = 0
    @JvmField var isPrimary: Boolean = false
    @JvmField var isActive: Int = 0 // 1: Active, 0: Inactive
    @JvmField var createdAt: Long = 0
    @JvmField var updatedAt: Long = 0

    constructor()

    constructor(url: String?) {
        this.url = url
    }

    // Alias tương thích với Java: imageValue <-> url
    fun getImageValue(): String? {
        return url
    }

    fun setImageValue(imageValue: String?) {
        this.url = imageValue
    }

    val isAvatar: Boolean
        // ================== HELPERS ==================
        get() = type == ImageType.AVATAR
    val isBanner: Boolean
        get() = type == ImageType.BANNER
    val isCover: Boolean
        get() = type == ImageType.COVER
    val isVideo: Boolean
        get() = type == ImageType.VIDEO

    fun isUrl(): Boolean {
        return source == ImageSource.URL
    }

    val isLocal: Boolean
        get() = source == ImageSource.LOCAL

    fun getDrawableResId(context: Context): Int {
        if (this.url == null || url!!.isEmpty()) return 0
        return context.getResources().getIdentifier(this.url, "drawable", context.getPackageName())
    }

    // ================== GLIDE HELPER ==================
    fun getImageSourceForGlide(context: Context): Any? {
        if (this.url == null || url!!.trim { it <= ' ' }.isEmpty()) return null
        val value = url!!.trim { it <= ' ' }

        if (value.startsWith("http://") || value.startsWith("https://") || value.startsWith("android.resource://")) {
            return value
        }

        val resId = getDrawableResId(context)
        if (resId != 0) {
            return resId
        }

        return value
    }

    val typeValue: Int
        // DB Support helpers (Keep for DAO)
        get() = if (type != null) type!!.value else 0

    fun setTypeFromInt(value: Int) {
        this.type = ImageType.Companion.fromInt(value)
    }

    val sourceValue: Int
        get() = if (source != null) source!!.value else 0

    fun setSourceFromInt(value: Int) {
        this.source = ImageSource.Companion.fromInt(value)
    }

    override fun equals(o: Any?): Boolean {
        if (this === o) return true
        if (o !is Image) return false
        val image: Image =
            (if (o as kotlin.Any is com.example.studentfood.domain.model.common.Image) o as com.example.studentfood.domain.model.common.Image else null)!!
        return image != null && imageId == image.imageId
    }

    override fun hashCode(): Int {
        return Objects.hash(imageId)
    }

    // ================== PARCELABLE IMPLEMENTATION ==================
    protected constructor(`in`: Parcel) {
        imageId = `in`.readString()
        refId = `in`.readString()
        val refTypeName = `in`.readString()
        refType =
            if (refTypeName != null) RefType.Companion.fromString(refTypeName) else RefType.PLACE
        this.url = `in`.readString()
        type = ImageType.Companion.fromInt(`in`.readInt())
        source = ImageSource.Companion.fromInt(`in`.readInt())
        sortOrder = `in`.readInt()
        isPrimary = `in`.readByte().toInt() != 0
        isActive = `in`.readInt()
        createdAt = `in`.readLong()
        updatedAt = `in`.readLong()
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeString(imageId)
        dest.writeString(refId)
        dest.writeString(if (refType != null) refType!!.name else null)
        dest.writeString(this.url)
        dest.writeInt(this.typeValue)
        dest.writeInt(this.sourceValue)
        dest.writeInt(sortOrder)
        dest.writeByte((if (isPrimary) 1 else 0).toByte())
        dest.writeInt(isActive)
        dest.writeLong(createdAt)
        dest.writeLong(updatedAt)
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object {
        @JvmField
        val CREATOR: Parcelable.Creator<Image?> = object : Parcelable.Creator<Image?> {
            override fun createFromParcel(`in`: Parcel): Image {
                return Image(`in`)
            }

            override fun newArray(size: Int): Array<Image?> {
                return arrayOfNulls<Image>(size)
            }
        }
    }
}