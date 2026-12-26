package com.example.studentfood.domain.model.place

import android.os.Parcel
import android.os.Parcelable
import com.example.studentfood.domain.model.common.Image
import java.io.Serializable
import java.util.Locale
import java.util.Objects

class Place : Parcelable, Serializable {
    enum class PlaceType(displayName: String) {
        RESTAURANT("Nhà hàng"),
        CAFE("Cà phê / Đồ uống"),
        STREET_FOOD("Ăn vặt / Vỉa hè"),
        CANTEEN("Căng tin"),
        BAKERY("Tiệm bánh"),
        FAST_FOOD("Đồ ăn nhanh"),
        MARKET("Chợ & Siêu thị"),
        SUPERMARKET("Siêu thị"),
        CONVENIENCE("Cửa hàng tiện lợi"),
        VENDING("Máy bán tự động"),
        UNKNOWN("Khác");

        @JvmField
        val displayName: String?

        init {
            this.displayName = displayName
        }

        companion object {
            @JvmStatic
            fun fromString(type: String?): PlaceType {
                if (type == null || type.trim { it <= ' ' }.isEmpty()) return PlaceType.UNKNOWN
                val normalized = type.trim { it <= ' ' }.uppercase(Locale.getDefault())

                return when (normalized) {
                    "RES", "RESTAURANT", "EATERY" -> PlaceType.RESTAURANT
                    "CAFE", "DRINK", "COFFEE", "TEA" -> PlaceType.CAFE
                    "STREET_FOOD", "STREETFOOD", "SNACK" -> PlaceType.STREET_FOOD
                    "CANTEEN", "FOOD_COURT" -> PlaceType.CANTEEN
                    "BAKERY", "CAKE" -> PlaceType.BAKERY
                    "FAST_FOOD", "FASTFOOD", "BURGER", "PIZZA" -> PlaceType.FAST_FOOD
                    "MARKET", "MARKETPLACE", "MARKET_PLACE", "GROCERY", "GREENGROCER", "CHỢ & SIÊU THỊ", "CHỢ VÀ SIÊU THỊ", "CHO & SIEU THI", "CHO VA SIEU THI" -> PlaceType.MARKET
                    "SUPERMARKET", "SUPER_MARKET", "MALL" -> PlaceType.SUPERMARKET
                    "CONVENIENCE", "CONVENIENCE_STORE", "KIOSK" -> PlaceType.CONVENIENCE
                    "VENDING", "VENDING_MACHINE" -> PlaceType.VENDING
                    else -> {
                        try {
                            valueOf(normalized)
                        } catch (e: IllegalArgumentException) {
                            PlaceType.UNKNOWN
                        }
                    }
                }
            }
        }
    }

    enum class VerificationStatus {
        PENDING, APPROVED, REJECTED, HIDDEN
    }

    // ================== GETTERS / SETTERS ==================
    // ================== CORE ATTRIBUTES ==================
    @JvmField
    var placeId: String? = null
    @JvmField
    var locationId: String? = null
    @JvmField
    var ownerId: String? = null
    @JvmField
    var name: String? = null
    @JvmField
    var address: String? = null
    @JvmField
    var lat: Double? = null
    @JvmField
    var lon: Double? = null

    // ================== CATEGORIES (MỚI BỔ SUNG) ==================
    @JvmField
    var categoryIds: MutableList<String?>? = ArrayList<String?>()
    @JvmField
    var categoryNames: MutableList<String?>? = ArrayList<String?>()

    // ================== REVIEW & DETAILS ==================
    @JvmField
    var type: PlaceType? = null
    @JvmField
    var cuisine: String? = null
    @JvmField
    var rating: Float = 0f
    @JvmField
    var totalReviews: Int = 0
    @JvmField
    var checkInCount: Int = 0
    @JvmField
    var description: String? = null
    @JvmField
    var amenities: MutableList<String?>? = ArrayList<String?>()
    @JvmField
    var minPrice: Float = 0f
    @JvmField
    var maxPrice: Float = 0f

    // ================== CONTACT & TIME ==================
    @JvmField
    var phone: String? = null
    @JvmField
    var website: String? = null
    @JvmField
    var openingHours: String? = null
    @JvmField
    var openTime: String? = null
    @JvmField
    var closeTime: String? = null
    @JvmField
    var is24h: Boolean = false
    @JvmField
    var statusNote: String? = null

    // ================== STUDENT DISCOVERY META ==================
    @JvmField
    var groupFriendly: Boolean = false
    @JvmField
    var studyFriendly: Boolean = false
    @JvmField
    var activeDealId: String? = null
    @JvmField
    var activeDealTitle: String? = null
    @JvmField
    var activeDealDiscountType: String? = null
    @JvmField
    var activeDealDiscountValue: Double = 0.0
    @JvmField
    var activeDealEndDate: String? = null

    // ================== STREET FOOD & LIVE STATUS ==================
    @JvmField
    var spotType: String? = "FIXED_SHOP" // FIXED_SHOP, STREET_STALL, MOBILE_CART
    @JvmField
    var landmarkHint: String? = null
    @JvmField
    var timeSlots: MutableList<String?>? = ArrayList<String?>()
    @JvmField
    var liveStatus: String? = null // SELLING_NOW, SOLD_OUT, CLOSED_TODAY
    @JvmField
    var liveStatusUpdatedAt: String? = null
    @JvmField
    var liveStatusReporterName: String? = null

    // ================== STATUS ==================
    @JvmField
    var isActive: Boolean
    @JvmField
    var isPartner: Boolean = false
    @JvmField
    var verificationStatus: VerificationStatus? = null
    @JvmField
    var createdAt: Long = 0
    @JvmField
    var updatedAt: Long = 0

    // ================== IMAGES ==================
    @JvmField
    var images: MutableList<Image?>? = ArrayList<Image?>()

    constructor() {
        this.isActive = true
        this.type = PlaceType.RESTAURANT
        this.verificationStatus = VerificationStatus.APPROVED
    }

    constructor(other: Place?) : this() {
        if (other == null) return
        this.placeId = other.placeId
        this.locationId = other.locationId
        this.ownerId = other.ownerId
        this.name = other.name
        this.address = other.address
        this.lat = other.lat
        this.lon = other.lon
        this.categoryIds =
            if (other.categoryIds != null) ArrayList<String?>(other.categoryIds) else ArrayList<String?>()
        this.categoryNames =
            if (other.categoryNames != null) ArrayList<String?>(other.categoryNames) else ArrayList<String?>()
        this.type = other.type
        this.cuisine = other.cuisine
        this.rating = other.rating
        this.totalReviews = other.totalReviews
        this.checkInCount = other.checkInCount
        this.description = other.description
        this.amenities =
            if (other.amenities != null) ArrayList<String?>(other.amenities) else ArrayList<String?>()
        this.minPrice = other.minPrice
        this.maxPrice = other.maxPrice
        this.phone = other.phone
        this.website = other.website
        this.openingHours = other.openingHours
        this.openTime = other.openTime
        this.closeTime = other.closeTime
        this.is24h = other.is24h
        this.statusNote = other.statusNote
        this.groupFriendly = other.groupFriendly
        this.studyFriendly = other.studyFriendly
        this.activeDealId = other.activeDealId
        this.activeDealTitle = other.activeDealTitle
        this.activeDealDiscountType = other.activeDealDiscountType
        this.activeDealDiscountValue = other.activeDealDiscountValue
        this.activeDealEndDate = other.activeDealEndDate
        this.spotType = other.spotType
        this.landmarkHint = other.landmarkHint
        this.timeSlots =
            if (other.timeSlots != null) ArrayList<String?>(other.timeSlots) else ArrayList<String?>()
        this.liveStatus = other.liveStatus
        this.liveStatusUpdatedAt = other.liveStatusUpdatedAt
        this.liveStatusReporterName = other.liveStatusReporterName
        this.isActive = other.isActive
        this.isPartner = other.isPartner
        this.verificationStatus = other.verificationStatus
        this.createdAt = other.createdAt
        this.updatedAt = other.updatedAt
        this.images =
            if (other.images != null) ArrayList<Image?>(other.images) else ArrayList<Image?>()
    }

    // Java-friendly setters (@JvmField properties have no generated accessors)
    fun setCategoryIds(categoryIds: MutableList<String?>?) { this.categoryIds = categoryIds }
    fun setCategoryNames(categoryNames: MutableList<String?>?) { this.categoryNames = categoryNames }
    fun setAmenities(amenities: MutableList<String?>?) { this.amenities = amenities }
    fun setTimeSlots(timeSlots: MutableList<String?>?) { this.timeSlots = timeSlots }
    fun setImages(images: MutableList<Image?>?) { this.images = images }
    fun getImages(): MutableList<Image?>? = images

    val isStreetSpot: Boolean
        get() = type == PlaceType.STREET_FOOD ||
            spotType.equals("STREET_STALL", ignoreCase = true) ||
            spotType.equals("MOBILE_CART", ignoreCase = true)

    fun spotTypeLabel(): String? = when (spotType?.uppercase(Locale.ROOT)) {
        "MOBILE_CART" -> "Xe đẩy theo giờ"
        "STREET_STALL" -> "Quán vỉa hè"
        else -> if (type == PlaceType.STREET_FOOD) "Quán vỉa hè" else null
    }

    fun timeSlotsDisplayText(): String? {
        val slots = timeSlots?.filterNotNull()?.filter { it.isNotBlank() }.orEmpty()
        if (slots.isEmpty()) return null
        return slots.joinToString(" • ") { slot ->
            when (slot.uppercase(Locale.ROOT)) {
                "MORNING" -> "Sáng"
                "LUNCH" -> "Trưa"
                "AFTERNOON" -> "Chiều"
                "EVENING" -> "Tối"
                "LATE_NIGHT" -> "Đêm"
                else -> slot
            }
        }
    }

    val isApproved: Boolean
        // ================== BUSINESS HELPER ==================
        get() = verificationStatus == VerificationStatus.APPROVED

    val hasActiveDeal: Boolean
        get() = !activeDealId.isNullOrBlank() || !activeDealTitle.isNullOrBlank()

    fun activeDealBadgeText(): String? {
        if (!hasActiveDeal) return null
        val type = activeDealDiscountType?.uppercase(Locale.ROOT)
        val value = activeDealDiscountValue
        return when {
            type == "PERCENT" && value > 0.0 -> "-${value.toInt()}% SV"
            (type == "FIXED" || type == "FIXED_AMOUNT") && value >= 1000.0 -> "-${(value / 1000.0).toInt()}K SV"
            (type == "FIXED" || type == "FIXED_AMOUNT") && value > 0.0 -> "-${value.toInt()}đ"
            !activeDealTitle.isNullOrBlank() -> activeDealTitle!!.trim().take(18)
            else -> "Ưu đãi SV"
        }
    }

    val primaryImageUrl: String?
        get() {
            if (images != null && !images!!.isEmpty() && images!!.get(0) != null) {
                val url = images!!.get(0)!!.url
                return if (url != null && !url.isEmpty()) url else images!!.get(0)!!.getImageValue()
            }
            return null
        }

    var imageUrls: MutableList<String?>?
        get() {
            val urls: MutableList<String?> =
                ArrayList<String?>()
            if (images != null) {
                for (img in images) {
                    if (img != null) {
                        val url = if (img.url != null && !img.url!!.isEmpty())
                            img.url
                        else
                            img.getImageValue()
                        if (url != null && !url.trim { it <= ' ' }.isEmpty()) {
                            urls.add(url.trim { it <= ' ' })
                        }
                    }
                }
            }
            return urls
        }
        set(imageUrls) {
            if (this.images == null) {
                this.images =
                    ArrayList<Image?>()
            } else {
                this.images!!.clear()
            }

            if (imageUrls != null) {
                for (url in imageUrls) {
                    if (url != null && !url.trim { it <= ' ' }.isEmpty()) {
                        val image =
                            Image()
                        val trimmed = url.trim { it <= ' ' }
                        image.setImageValue(trimmed)
                        image.url = trimmed
                        image.source = if (trimmed.startsWith("http"))
                            Image.ImageSource.URL
                        else
                            Image.ImageSource.LOCAL
                        this.images!!.add(image)
                    }
                }
            }
        }

    // ================== PARCELABLE ==================
    protected constructor(`in`: Parcel) {
        placeId = `in`.readString()
        locationId = `in`.readString()
        ownerId = `in`.readString()
        name = `in`.readString()
        address = `in`.readString()
        if (`in`.readByte().toInt() == 0) lat = null else lat = `in`.readDouble()
        if (`in`.readByte().toInt() == 0) lon = null else lon = `in`.readDouble()
        categoryIds = `in`.createStringArrayList()
        categoryNames = `in`.createStringArrayList()
        val typeStr = `in`.readString()
        try {
            type = if (typeStr != null) PlaceType.valueOf(typeStr) else null
        } catch (e: Exception) {
            type = null
        }
        cuisine = `in`.readString()
        rating = `in`.readFloat()
        totalReviews = `in`.readInt()
        checkInCount = `in`.readInt()
        description = `in`.readString()
        amenities = `in`.createStringArrayList()
        minPrice = `in`.readFloat()
        maxPrice = `in`.readFloat()
        phone = `in`.readString()
        website = `in`.readString()
        openingHours = `in`.readString()
        statusNote = `in`.readString()
        isActive = `in`.readByte().toInt() != 0
        isPartner = `in`.readByte().toInt() != 0
        val verStr = `in`.readString()
        try {
            verificationStatus = if (verStr != null) VerificationStatus.valueOf(verStr) else null
        } catch (e: Exception) {
            verificationStatus = null
        }
        createdAt = `in`.readLong()
        updatedAt = `in`.readLong()
        images = `in`.createTypedArrayList<Image?>(Image.CREATOR)
        openTime = `in`.readString()
        closeTime = `in`.readString()
        is24h = `in`.readByte().toInt() != 0
        groupFriendly = `in`.readByte().toInt() != 0
        studyFriendly = `in`.readByte().toInt() != 0
        activeDealId = `in`.readString()
        activeDealTitle = `in`.readString()
        activeDealDiscountType = `in`.readString()
        activeDealDiscountValue = `in`.readDouble()
        activeDealEndDate = `in`.readString()
        spotType = `in`.readString()
        landmarkHint = `in`.readString()
        timeSlots = `in`.createStringArrayList()
        liveStatus = `in`.readString()
        liveStatusUpdatedAt = `in`.readString()
        liveStatusReporterName = `in`.readString()
    }

    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeString(placeId)
        dest.writeString(locationId)
        dest.writeString(ownerId)
        dest.writeString(name)
        dest.writeString(address)
        if (lat == null) dest.writeByte(0.toByte()) else {
            dest.writeByte(1.toByte())
            dest.writeDouble(lat!!)
        }
        if (lon == null) dest.writeByte(0.toByte()) else {
            dest.writeByte(1.toByte())
            dest.writeDouble(lon!!)
        }
        dest.writeStringList(categoryIds)
        dest.writeStringList(categoryNames)
        dest.writeString(if (type != null) type!!.name else null)
        dest.writeString(cuisine)
        dest.writeFloat(rating)
        dest.writeInt(totalReviews)
        dest.writeInt(checkInCount)
        dest.writeString(description)
        dest.writeStringList(amenities)
        dest.writeFloat(minPrice)
        dest.writeFloat(maxPrice)
        dest.writeString(phone)
        dest.writeString(website)
        dest.writeString(openingHours)
        dest.writeString(statusNote)
        dest.writeByte((if (isActive) 1 else 0).toByte())
        dest.writeByte((if (isPartner) 1 else 0).toByte())
        dest.writeString(if (verificationStatus != null) verificationStatus!!.name else null)
        dest.writeLong(createdAt)
        dest.writeLong(updatedAt)
        dest.writeTypedList<Image?>(images)
        dest.writeString(openTime)
        dest.writeString(closeTime)
        dest.writeByte((if (is24h) 1 else 0).toByte())
        dest.writeByte((if (groupFriendly) 1 else 0).toByte())
        dest.writeByte((if (studyFriendly) 1 else 0).toByte())
        dest.writeString(activeDealId)
        dest.writeString(activeDealTitle)
        dest.writeString(activeDealDiscountType)
        dest.writeDouble(activeDealDiscountValue)
        dest.writeString(activeDealEndDate)
        dest.writeString(spotType)
        dest.writeString(landmarkHint)
        dest.writeStringList(timeSlots)
        dest.writeString(liveStatus)
        dest.writeString(liveStatusUpdatedAt)
        dest.writeString(liveStatusReporterName)
    }

    override fun equals(o: Any?): Boolean {
        if (this === o) return true
        if (o !is Place) return false
        val place = o
        return placeId == place.placeId
    }

    override fun hashCode(): Int {
        return Objects.hash(placeId)
    }

    companion object {
        val CREATOR: Parcelable.Creator<Place?> = object : Parcelable.Creator<Place?> {
            override fun createFromParcel(`in`: Parcel): Place {
                return Place(`in`)
            }

            override fun newArray(size: Int): Array<Place?> {
                return arrayOfNulls<Place>(size)
            }
        }
    }
}