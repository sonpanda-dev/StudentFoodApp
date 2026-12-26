package com.example.studentfood.domain.model.user

import android.os.Parcel
import android.os.Parcelable
import java.util.Locale
import java.util.Objects

class University : Parcelable {
    // ================== GETTERS / SETTERS ==================
    @JvmField
    var id: String? = null
    @JvmField
    var name: String? = null
    @JvmField
    var shortName: String? = null
    @JvmField
    var province: String? = null
    @JvmField
    var logoUrl: String? = null
    @JvmField
    var latitude: Double? = null
    @JvmField
    var longitude: Double? = null
    @JvmField
    var address: String? = null
    @JvmField
    var website: String? = null
    @JvmField
    var aliases: MutableList<String?>?
    @JvmField
    var searchKeywords: MutableList<String?>?
    var isActive: Boolean

    fun setAliases(aliases: MutableList<String?>?) { this.aliases = aliases }
    fun setSearchKeywords(searchKeywords: MutableList<String?>?) { this.searchKeywords = searchKeywords }

    constructor() {
        this.aliases = ArrayList<String?>()
        this.searchKeywords = ArrayList<String?>()
        this.isActive = true
    }

    constructor(id: String?, name: String?, shortName: String?, province: String?) : this() {
        this.id = id
        this.name = name
        this.shortName = shortName
        this.province = province
    }

    constructor(
        id: String?, name: String?, shortName: String?, province: String?,
        latitude: Double?, longitude: Double?, address: String?
    ) : this(id, name, shortName, province) {
        this.latitude = latitude
        this.longitude = longitude
        this.address = address
    }

    fun hasCoordinates(): Boolean {
        return latitude != null && longitude != null && (latitude != 0.0 || longitude != 0.0)
    }

    // ================== PARCELABLE ==================
    protected constructor(`in`: Parcel) {
        id = `in`.readString()
        name = `in`.readString()
        shortName = `in`.readString()
        province = `in`.readString()
        logoUrl = `in`.readString()
        if (`in`.readByte().toInt() == 0) {
            latitude = null
        } else {
            latitude = `in`.readDouble()
        }
        if (`in`.readByte().toInt() == 0) {
            longitude = null
        } else {
            longitude = `in`.readDouble()
        }
        address = `in`.readString()
        website = `in`.readString()
        aliases = `in`.createStringArrayList()
        searchKeywords = `in`.createStringArrayList()
        this.isActive = `in`.readByte().toInt() != 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeString(id)
        dest.writeString(name)
        dest.writeString(shortName)
        dest.writeString(province)
        dest.writeString(logoUrl)
        if (latitude == null) {
            dest.writeByte(0.toByte())
        } else {
            dest.writeByte(1.toByte())
            dest.writeDouble(latitude!!)
        }
        if (longitude == null) {
            dest.writeByte(0.toByte())
        } else {
            dest.writeByte(1.toByte())
            dest.writeDouble(longitude!!)
        }
        dest.writeString(address)
        dest.writeString(website)
        dest.writeStringList(aliases)
        dest.writeStringList(searchKeywords)
        dest.writeByte((if (this.isActive) 1 else 0).toByte())
    }

    override fun describeContents(): Int {
        return 0
    }

    // ================== EQUALS & HASHCODE ==================
    override fun equals(o: Any?): Boolean {
        if (this === o) return true
        if (o !is University) return false
        val that = o
        if (id != null && that.id != null && !id!!.trim { it <= ' ' }
                .isEmpty() && !that.id!!.trim { it <= ' ' }.isEmpty()) {
            return id!!.trim { it <= ' ' }.equals(that.id!!.trim { it <= ' ' }, ignoreCase = true)
        }
        if (shortName != null && that.shortName != null && !shortName!!.trim { it <= ' ' }
                .isEmpty()) {
            return shortName!!.trim { it <= ' ' }
                .equals(that.shortName!!.trim { it <= ' ' }, ignoreCase = true)
        }
        return name != null && name.equals(that.name, ignoreCase = true)
    }

    override fun hashCode(): Int {
        if (id != null && !id!!.trim { it <= ' ' }.isEmpty()) {
            return id!!.trim { it <= ' ' }.lowercase(Locale.getDefault()).hashCode()
        }
        if (shortName != null && !shortName!!.trim { it <= ' ' }.isEmpty()) {
            return shortName!!.trim { it <= ' ' }.lowercase(Locale.getDefault()).hashCode()
        }
        return Objects.hash(name)
    }

    // ================== HELPER METHODS ==================
    /**
     * Kiểm tra xem từ khóa tìm kiếm có khớp với trường này không
     * Hỗ trợ tìm kiếm không dấu, không phân biệt hoa thường
     */
    fun matchesSearch(query: String?): Boolean {
        if (query == null || query.trim { it <= ' ' }.isEmpty()) {
            return true
        }

        val normalizedQuery = normalizeText(query)

        // Kiểm tra tên đầy đủ
        if (normalizeText(name).contains(normalizedQuery)) {
            return true
        }

        // Kiểm tra tên viết tắt
        if (shortName != null && normalizeText(shortName).contains(normalizedQuery)) {
            return true
        }

        // Kiểm tra aliases
        if (aliases != null) {
            for (alias in aliases) {
                if (normalizeText(alias).contains(normalizedQuery)) {
                    return true
                }
            }
        }

        // Kiểm tra search keywords
        if (searchKeywords != null) {
            for (keyword in searchKeywords) {
                if (normalizeText(keyword).contains(normalizedQuery)) {
                    return true
                }
            }
        }

        // Kiểm tra tỉnh thành
        if (province != null && normalizeText(province).contains(normalizedQuery)) {
            return true
        }

        // Kiểm tra địa chỉ
        if (address != null && normalizeText(address).contains(normalizedQuery)) {
            return true
        }

        return false
    }

    /**
     * Chuẩn hóa văn bản: chuyển sang chữ thường, bỏ dấu
     */
    private fun normalizeText(text: String?): String {
        if (text == null) return ""

        val normalized = text.lowercase(Locale.getDefault())
            .replace("[àáạảãâầấậẩẫăằắặẳẵ]".toRegex(), "a")
            .replace("[èéẹẻẽêềếệểễ]".toRegex(), "e")
            .replace("[ìíịỉĩ]".toRegex(), "i")
            .replace("[òóọỏõôồốộổỗơờớợởỡ]".toRegex(), "o")
            .replace("[ùúụủũưừứựửữ]".toRegex(), "u")
            .replace("[ỳýỵỷỹ]".toRegex(), "y")
            .replace("đ".toRegex(), "d")
            .replace("\\s+".toRegex(), "")
            .trim { it <= ' ' }

        return normalized
    }

    companion object {
        val CREATOR: Parcelable.Creator<University?> = object : Parcelable.Creator<University?> {
            override fun createFromParcel(`in`: Parcel): University {
                return University(`in`)
            }

            override fun newArray(size: Int): Array<University?> {
                return arrayOfNulls<University>(size)
            }
        }
    }
}
