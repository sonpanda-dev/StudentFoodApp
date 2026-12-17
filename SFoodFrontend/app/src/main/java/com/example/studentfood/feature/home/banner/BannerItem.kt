package com.example.studentfood.feature.home.banner

import android.content.Context
import android.os.Parcel
import android.os.Parcelable
import com.example.studentfood.domain.model.common.Image
import com.example.studentfood.domain.model.common.Weather
import java.io.Serializable
import java.util.Objects
import kotlin.math.abs

/**
 * UI Model đại diện cho một Item Banner trên màn hình Home.
 * Hỗ trợ chuyển đổi từ domain model Image, tương thích tốt với Glide và DiffUtil.
 * Đồng thời hỗ trợ hiển thị Banner Thời tiết (TYPE_WEATHER).
 */
class BannerItem : Parcelable, Serializable {
    // ================== GETTERS & SETTERS ==================
    @JvmField
    var itemType: Int = TYPE_IMAGE
    @JvmField
    var weatherData: Weather? = null

    @JvmField
    var id: String? = null
    var imageUrl: String? = null // URL mạng (nếu source == URL)
    var imageResId: Int? = null // Resource ID local (nếu source == LOCAL dạng R.drawable.xxx)
    var imageValue: String? = null // Tên file/drawable local hoặc raw URL
    var targetUrl: String? = null // Đường dẫn điều hướng khi click banner (Deeplink/Web)
    @JvmField
    var title: String? = null // Tiêu đề banner (nếu có)
    @JvmField
    var sortOrder: Int = 0

    constructor()

    constructor(id: String?, imageUrl: String?) {
        this.id = id
        this.imageUrl = imageUrl
    }

    constructor(id: String?, imageResId: Int?) {
        this.id = id
        this.imageResId = imageResId
    }

    constructor(id: String?, imageUrl: String?, targetUrl: String?) {
        this.id = id
        this.imageUrl = imageUrl
        this.targetUrl = targetUrl
    }

    val isWeather: Boolean
        get() = itemType == TYPE_WEATHER

    val isGreeting: Boolean
        get() = itemType == TYPE_GREETING

    // ================== HELPER METHODS FOR GLIDE ==================
    /**
     * Lấy nguồn ảnh động cho Glide (trả về URL, Resource ID integer, hoặc String name)
     */
    fun getImageSource(context: Context?): Any? {
        val rawUrl = imageUrl?.trim()
        if (!rawUrl.isNullOrEmpty()) {
            if (context != null && !rawUrl.startsWith("http://", true) && !rawUrl.startsWith("https://", true)
                && !rawUrl.startsWith("content://", true) && !rawUrl.startsWith("file://", true) && !rawUrl.startsWith("/")
            ) {
                val resId = context.resources.getIdentifier(rawUrl, "drawable", context.packageName)
                if (resId != 0) return resId
            }
            return rawUrl
        }
        if (imageResId != null && imageResId != 0) {
            return imageResId
        }
        if (imageValue != null && !imageValue!!.isEmpty() && context != null) {
            val resId = context.getResources()
                .getIdentifier(imageValue, "drawable", context.getPackageName())
            return if (resId != 0) resId else imageValue
        }
        return null
    }

    // ================== EQUALS & HASHCODE (Cho DiffUtil) ==================
    override fun equals(o: Any?): Boolean {
        if (this === o) return true
        if (o == null || javaClass != o.javaClass) return false
        val that = o as BannerItem
        if (itemType != that.itemType) return false
        if (itemType == TYPE_WEATHER) {
            if (weatherData == null && that.weatherData == null) return true
            if (weatherData == null || that.weatherData == null) return false
            return abs(weatherData!!.temperature - that.weatherData!!.temperature) < 0.1 && weatherData!!.cityName == that.weatherData!!.cityName
                    && weatherData!!.condition == that.weatherData!!.condition
        }
        return sortOrder == that.sortOrder &&
                id == that.id &&
                imageUrl == that.imageUrl &&
                imageResId == that.imageResId &&
                imageValue == that.imageValue &&
                targetUrl == that.targetUrl &&
                title == that.title
    }

    override fun hashCode(): Int {
        return Objects.hash(
            itemType,
            id,
            imageUrl,
            imageResId,
            imageValue,
            targetUrl,
            title,
            sortOrder
        )
    }

    // ================== PARCELABLE IMPLEMENTATION ==================
    protected constructor(`in`: Parcel) {
        itemType = `in`.readInt()
        id = `in`.readString()
        imageUrl = `in`.readString()
        if (`in`.readByte().toInt() == 0) {
            imageResId = null
        } else {
            imageResId = `in`.readInt()
        }
        imageValue = `in`.readString()
        targetUrl = `in`.readString()
        title = `in`.readString()
        sortOrder = `in`.readInt()
        try {
            weatherData = `in`.readSerializable() as Weather?
        } catch (ignored: Exception) {
        }
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeInt(itemType)
        dest.writeString(id)
        dest.writeString(imageUrl)
        if (imageResId == null) {
            dest.writeByte(0.toByte())
        } else {
            dest.writeByte(1.toByte())
            dest.writeInt(imageResId!!)
        }
        dest.writeString(imageValue)
        dest.writeString(targetUrl)
        dest.writeString(title)
        dest.writeInt(sortOrder)
        try {
            dest.writeSerializable(weatherData)
        } catch (ignored: Exception) {
        }
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object {
        const val TYPE_IMAGE: Int = 0
        const val TYPE_WEATHER: Int = 1
        const val TYPE_GREETING: Int = 2

        /**
         * Factory method tạo Banner lời chào cá nhân hóa sinh viên cho màn hình Home
         */
        @JvmStatic
        fun createGreetingItem(): BannerItem {
            val item = BannerItem()
            item.id = "BANNER_GREETING"
            item.itemType = TYPE_GREETING
            item.title = "Lời chào sinh viên"
            item.sortOrder = -2
            return item
        }

        /**
         * Factory method tạo Banner thời tiết động cho màn hình Home
         */
        @JvmStatic
        fun createWeatherItem(weather: Weather?): BannerItem? {
            if (weather == null) return null
            val item = BannerItem()
            item.id = "BANNER_WEATHER"
            item.itemType = TYPE_WEATHER
            item.weatherData = weather
            item.title = "Thời tiết & Gợi ý món ăn"
            item.sortOrder = -1 // Luôn ưu tiên hiển thị đầu tiên
            return item
        }

        /**
         * Factory method biến đổi từ Domain Model Image sang UI BannerItem
         */
        fun fromImage(image: Image?): BannerItem? {
            if (image == null) return null

            val item = BannerItem()
            item.id = if (image.imageId != null) image.imageId else image.refId
            item.itemType = TYPE_IMAGE
            item.imageValue = image.getImageValue()
            item.sortOrder = image.sortOrder

            if (image.isUrl()) {
                item.imageUrl = image.getImageValue()
            }

            return item
        }

        val CREATOR: Parcelable.Creator<BannerItem?> = object : Parcelable.Creator<BannerItem?> {
            override fun createFromParcel(`in`: Parcel): BannerItem {
                return BannerItem(`in`)
            }

            override fun newArray(size: Int): Array<BannerItem?> {
                return arrayOfNulls<BannerItem>(size)
            }
        }
    }
}