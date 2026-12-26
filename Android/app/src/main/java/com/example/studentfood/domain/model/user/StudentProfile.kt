package com.example.studentfood.domain.model.user

import android.os.Parcel
import android.os.Parcelable
import java.io.Serializable

/**
 * Thông tin riêng của Student, gắn với User qua composition (User.studentProfile).
 * Không kế thừa User để tránh vỡ Parcelable/Serializable và để 1 user
 * có thể mang nhiều profile khác nhau trong tương lai nếu cần.
 */
class StudentProfile : Parcelable, Serializable {
    // ================== GETTERS & SETTERS ==================
    // ================== PERSISTENCE PROPERTIES (DB) ==================
    @JvmField
    var userId: String? = null // Foreign key to User table
    @JvmField
    var university: String? = null
    @JvmField
    var rewardPoints: Int = 0
    @JvmField
    var totalReviews: Int = 0

    // Relationship IDs (join tables)
    private var favoriteShopIds: MutableList<String?>? = ArrayList<String?>()
    private var searchHistory: MutableList<String?>? = ArrayList<String?>()

    constructor()

    fun getFavoriteShopIds(): MutableList<String?>? {
        return favoriteShopIds
    }

    fun setFavoriteShopIds(favoriteShopIds: MutableList<String?>?) {
        this.favoriteShopIds =
            if (favoriteShopIds != null) favoriteShopIds else ArrayList<String?>()
    }

    fun getSearchHistory(): MutableList<String?>? {
        return searchHistory
    }

    fun setSearchHistory(searchHistory: MutableList<String?>?) {
        this.searchHistory = if (searchHistory != null) searchHistory else ArrayList<String?>()
    }

    // Parcelable Implementation
    protected constructor(`in`: Parcel) {
        userId = `in`.readString()
        university = `in`.readString()
        rewardPoints = `in`.readInt()
        totalReviews = `in`.readInt()
        favoriteShopIds = `in`.createStringArrayList()
        searchHistory = `in`.createStringArrayList()
        if (favoriteShopIds == null) favoriteShopIds = ArrayList<String?>()
        if (searchHistory == null) searchHistory = ArrayList<String?>()
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeString(userId)
        dest.writeString(university)
        dest.writeInt(rewardPoints)
        dest.writeInt(totalReviews)
        dest.writeStringList(favoriteShopIds)
        dest.writeStringList(searchHistory)
    }

    override fun describeContents(): Int {
        return 0
    }

    override fun toString(): String {
        return "StudentProfile{" +
                "userId='" + userId + '\'' +
                ", university='" + university + '\'' +
                ", rewardPoints=" + rewardPoints +
                '}'
    }

    companion object {
        val CREATOR: Parcelable.Creator<StudentProfile?> =
            object : Parcelable.Creator<StudentProfile?> {
                override fun createFromParcel(`in`: Parcel): StudentProfile {
                    return StudentProfile(`in`)
                }

                override fun newArray(size: Int): Array<StudentProfile?> {
                    return arrayOfNulls<StudentProfile>(size)
                }
            }
    }
}
