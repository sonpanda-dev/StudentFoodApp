package com.example.studentfood.domain.model.user

import android.os.Build
import android.os.Parcel
import android.os.Parcelable
import java.util.Locale
import java.util.Objects

class User : Parcelable {
    enum class Status(@JvmField val value: Int) {
        BANNED(0), ACTIVE(1), PENDING(2);

        companion object {
            @JvmStatic
            fun fromInt(value: Int): Status {
                for (s in entries) {
                    if (s.value == value) return s
                }
                return Status.ACTIVE
            }
        }
    }

    enum class Role {
        STUDENT, OWNER, ADMIN;

        companion object {
            @JvmStatic
            fun fromString(role: String?): Role {
                if (role == null) return Role.STUDENT
                try {
                    return valueOf(role.uppercase(Locale.getDefault()))
                } catch (e: IllegalArgumentException) {
                    return Role.STUDENT
                }
            }
        }
    }

    // ================== GETTERS / SETTERS ==================
    @JvmField
    var userId: String? = null
    @JvmField
    var username: String? = null
    @JvmField
    var email: String? = null
    @JvmField
    var fullName: String? = null
    @JvmField
    var avatarUrl: String? = null
    @JvmField
    var bio: String? = null
    @JvmField
    var gender: String? = null
    @JvmField
    var birthDate: Long = 0
    @JvmField
    var locationId: String? = null
    @JvmField
    var status: Status?
    @JvmField
    var role: Role?
    @JvmField
    var createdAt: Long
    @JvmField
    var updatedAt: Long
    @JvmField
    var lastAccessAt: Long = 0

    // University-related fields
    private var universityId: String? = null
    @JvmField
    var universityName: String? = null
    @JvmField
    var universityShortName: String? = null
    private var universitySelected = false

    // Phụ trợ (Optional Composition)
    @JvmField
    var studentProfile: StudentProfile? = null
    @JvmField
    var ownerProfile: OwnerProfile? = null
    var adminProfile: AdminProfile? = null

    constructor() {
        this.createdAt = System.currentTimeMillis()
        this.updatedAt = System.currentTimeMillis()
        this.status = Status.ACTIVE
        this.role = Role.STUDENT
    }

    constructor(
        userId: String?,
        email: String?,
        fullName: String?,
        role: Role?,
        avatarUrl: String?
    ) : this() {
        this.userId = userId
        this.email = email
        this.fullName = fullName
        this.role = role
        this.avatarUrl = avatarUrl
    }

    fun getUniversityId(): String? {
        if (universityId != null && !universityId!!.trim { it <= ' ' }.isEmpty()) {
            return universityId
        }
        if (universityShortName != null && !universityShortName!!.trim { it <= ' ' }.isEmpty()) {
            return universityShortName!!.lowercase(Locale.getDefault())
        }
        return universityId
    }

    fun setUniversityId(universityId: String?) {
        this.universityId = universityId
    }

    fun isUniversitySelected(): Boolean {
        return universitySelected
                || (universityId != null && !universityId!!.trim { it <= ' ' }.isEmpty())
                || (universityShortName != null && !universityShortName!!.trim { it <= ' ' }
            .isEmpty())
    }

    fun setUniversitySelected(universitySelected: Boolean) {
        this.universitySelected = universitySelected
    }

    fun requireStudentProfile(): StudentProfile {
        if (studentProfile == null) {
            studentProfile = StudentProfile()
            studentProfile!!.userId = this.userId
        }
        return studentProfile!!
    }

    fun requireOwnerProfile(): OwnerProfile {
        if (ownerProfile == null) {
            ownerProfile = OwnerProfile()
            if (this.userId != null) {
                ownerProfile!!.userId = this.userId
            }
        }
        return ownerProfile!!
    }

    // ================== PARCELABLE ==================
    protected constructor(`in`: Parcel) {
        userId = `in`.readString()
        username = `in`.readString()
        email = `in`.readString()
        fullName = `in`.readString()
        avatarUrl = `in`.readString()
        bio = `in`.readString()
        gender = `in`.readString()
        birthDate = `in`.readLong()
        locationId = `in`.readString()
        status = Status.Companion.fromInt(`in`.readInt())

        val roleOrdinal = `in`.readInt()
        role =
            if (roleOrdinal >= 0 && roleOrdinal < Role.entries.size) Role.entries[roleOrdinal] else Role.STUDENT

        createdAt = `in`.readLong()
        updatedAt = `in`.readLong()
        lastAccessAt = `in`.readLong()

        universityId = `in`.readString()
        universityName = `in`.readString()
        universityShortName = `in`.readString()
        universitySelected = `in`.readByte().toInt() != 0

        studentProfile = readParcelableCompat<StudentProfile>(`in`, StudentProfile::class.java)
        ownerProfile = readParcelableCompat<OwnerProfile>(`in`, OwnerProfile::class.java)
        adminProfile = readParcelableCompat<AdminProfile>(`in`, AdminProfile::class.java)
    }

    private fun <T : Parcelable> readParcelableCompat(`in`: Parcel, clazz: Class<T>): T? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return `in`.readParcelable<T?>(clazz.getClassLoader(), clazz)
        } else {
            return `in`.readParcelable<T?>(clazz.getClassLoader())
        }
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeString(userId)
        dest.writeString(username)
        dest.writeString(email)
        dest.writeString(fullName)
        dest.writeString(avatarUrl)
        dest.writeString(bio)
        dest.writeString(gender)
        dest.writeLong(birthDate)
        dest.writeString(locationId)
        dest.writeInt(if (status != null) status!!.value else Status.ACTIVE.value)
        dest.writeInt(if (role != null) role!!.ordinal else -1)
        dest.writeLong(createdAt)
        dest.writeLong(updatedAt)
        dest.writeLong(lastAccessAt)

        dest.writeString(universityId)
        dest.writeString(universityName)
        dest.writeString(universityShortName)
        dest.writeByte((if (universitySelected) 1 else 0).toByte())

        dest.writeParcelable(studentProfile, flags)
        dest.writeParcelable(ownerProfile, flags)
        dest.writeParcelable(adminProfile, flags)
    }

    override fun describeContents(): Int {
        return 0
    }

    override fun equals(o: Any?): Boolean {
        if (this === o) return true
        if (o !is User) return false
        val user = o
        return userId == user.userId
    }

    override fun hashCode(): Int {
        return Objects.hash(userId)
    }

    companion object {
        val CREATOR: Parcelable.Creator<User?> = object : Parcelable.Creator<User?> {
            override fun createFromParcel(`in`: Parcel): User {
                return User(`in`)
            }

            override fun newArray(size: Int): Array<User?> {
                return arrayOfNulls<User>(size)
            }
        }
    }
}
