package com.example.studentfood.domain.model.user

import android.os.Parcel
import android.os.Parcelable
import java.io.Serializable

/**
 * Thông tin riêng của Admin, gắn với User qua composition (User.adminProfile).
 * Không kế thừa User để tránh vỡ Parcelable/Serializable.
 */
class AdminProfile : Parcelable, Serializable {
    // ================== GETTERS & SETTERS ==================
    // ================== PERSISTENCE PROPERTIES (DB) ==================
    @JvmField
    var userId: String? = null // Foreign key to User table
    @JvmField
    var staffId: String? = null // Mã nhân viên quản trị
    @JvmField
    var adminLevel: Int = 0 // 1: Moderator, 2: Super Admin

    // Runtime / Join fields
    private var permissions: MutableList<String?>? = ArrayList<String?>()

    constructor()

    fun getPermissions(): MutableList<String?>? {
        return permissions
    }

    fun setPermissions(permissions: MutableList<String?>?) {
        this.permissions = if (permissions != null) permissions else ArrayList<String?>()
    }

    // Parcelable Implementation
    protected constructor(`in`: Parcel) {
        userId = `in`.readString()
        staffId = `in`.readString()
        adminLevel = `in`.readInt()
        permissions = `in`.createStringArrayList()
        if (permissions == null) permissions = ArrayList<String?>()
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeString(userId)
        dest.writeString(staffId)
        dest.writeInt(adminLevel)
        dest.writeStringList(permissions)
    }

    override fun describeContents(): Int {
        return 0
    }

    override fun toString(): String {
        return "AdminProfile{" +
                "userId='" + userId + '\'' +
                ", staffId='" + staffId + '\'' +
                ", adminLevel=" + adminLevel +
                '}'
    }

    companion object {
        val CREATOR: Parcelable.Creator<AdminProfile?> =
            object : Parcelable.Creator<AdminProfile?> {
                override fun createFromParcel(`in`: Parcel): AdminProfile {
                    return AdminProfile(`in`)
                }

                override fun newArray(size: Int): Array<AdminProfile?> {
                    return arrayOfNulls<AdminProfile>(size)
                }
            }
    }
}