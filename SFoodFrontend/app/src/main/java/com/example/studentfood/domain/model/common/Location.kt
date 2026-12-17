package com.example.studentfood.domain.model.common

import android.os.Parcel
import android.os.Parcelable
import java.io.Serializable

/**
 * Location: Pure domain model (KHÔNG phụ thuộc User/Place)
 */
class Location : Parcelable, Serializable {
    // ================== GETTERS / SETTERS ==================
    // ================== CORE DB FIELDS ==================
    @JvmField
    var locationId: String? = null
    @JvmField
    var latitude: Double = 0.0
    @JvmField
    var longitude: Double = 0.0
    @JvmField
    var address: String? = null
    @JvmField
    var city: String? = null
    @JvmField
    var zipCode: String? = null
    @JvmField
    var updatedAt: Long = 0

    // ================== RUNTIME FIELD ==================
    @JvmField
    var distance: Double = 0.0 // km (không lưu DB)

    // ================== CONSTRUCTOR ==================
    constructor() {
        this.latitude = 0.0
        this.longitude = 0.0
        this.city = "Hà Nội"
    }

    constructor(
        locationId: String?,
        latitude: Double,
        longitude: Double,
        address: String?,
        city: String?,
        zipCode: String?,
        updatedAt: Long
    ) {
        this.locationId = locationId
        this.latitude = latitude
        this.longitude = longitude
        this.address = address
        this.city = city
        this.zipCode = zipCode
        this.updatedAt = updatedAt
    }

    val distanceDisplay: String
        // ================== BUSINESS METHOD ==================
        get() {
            if (distance < 1) {
                return (distance * 1000).toInt().toString() + " m"
            }
            return String.format("%.1f km", distance)
        }

    fun calculateDistanceFrom(lat: Double, lon: Double): Double {
        val results = FloatArray(1)

        android.location.Location.distanceBetween(
            this.latitude,
            this.longitude,
            lat,
            lon,
            results
        )

        this.distance = results[0] / 1000.0
        return this.distance
    }

    override fun toString(): String {
        return address + (if (city != null) ", " + city else "")
    }

    // ================== PARCELABLE ==================
    protected constructor(parcel: Parcel) {
        locationId = parcel.readString()
        latitude = parcel.readDouble()
        longitude = parcel.readDouble()
        address = parcel.readString()
        city = parcel.readString()
        zipCode = parcel.readString()
        updatedAt = parcel.readLong()
        distance = parcel.readDouble()
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeString(locationId)
        dest.writeDouble(latitude)
        dest.writeDouble(longitude)
        dest.writeString(address)
        dest.writeString(city)
        dest.writeString(zipCode)
        dest.writeLong(updatedAt)
        dest.writeDouble(distance)
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object {
        @JvmField
        val CREATOR: Parcelable.Creator<Location> = object : Parcelable.Creator<Location> {
            override fun createFromParcel(parcel: Parcel): Location {
                return Location(parcel)
            }

            override fun newArray(size: Int): Array<Location?> {
                return arrayOfNulls(size)
            }
        }
    }
}