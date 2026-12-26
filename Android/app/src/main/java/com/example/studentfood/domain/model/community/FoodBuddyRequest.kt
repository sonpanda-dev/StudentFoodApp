package com.example.studentfood.domain.model.community

import java.io.Serializable

class FoodBuddyRequest() : Serializable {
    @JvmField
    var id: String? = null
    @JvmField
    var userId: String? = null
    @JvmField
    var userName: String? = null
    @JvmField
    var userAvatar: String? = null
    @JvmField
    var universityName: String? = null
    @JvmField
    var mealType: String? = null // "LUNCH", "DINNER", "SNACK", "COFFEE"
    @JvmField
    var message: String? = null
    @JvmField
    var location: String? = null
    var status: String? = "FINDING" // "FINDING", "MATCHED", "EXPIRED"
    @JvmField
    var createdAt: Long
    private var interestedUserIds: MutableList<String?>? = ArrayList<String?>()
    private var interestedUserNames: MutableList<String?> = ArrayList<String?>()
    var interestedCount: Int = 0
        get() {
            if (field > 0) return field
            return if (interestedUserIds != null) interestedUserIds!!.size else 0
        }
    @JvmField
    var isInterested: Boolean = false
    @JvmField
    var myInterestStatus: String? = null // "PENDING", "ACCEPTED", "DECLINED", or null
    @JvmField
    var pendingCount: Int = 0
    @JvmField
    var acceptedCount: Int = 0
    @JvmField
    var tempConversationId: String? = null
    @JvmField
    var canAccessGroupChat: Boolean = false

    init {
        this.createdAt = System.currentTimeMillis()
    }

    constructor(
        id: String?, userId: String?, userName: String?, userAvatar: String?,
        universityName: String?, mealType: String?, message: String?, location: String?
    ) : this() {
        this.id = id
        this.userId = userId
        this.userName = userName
        this.userAvatar = userAvatar
        this.universityName = universityName
        this.mealType = mealType
        this.message = message
        this.location = location
    }

    fun getInterestedUserIds(): MutableList<String?>? {
        return interestedUserIds
    }

    fun setInterestedUserIds(interestedUserIds: MutableList<String?>?) {
        this.interestedUserIds =
            if (interestedUserIds != null) interestedUserIds else ArrayList<String?>()
    }

    fun getInterestedUserNames(): MutableList<String?> {
        return interestedUserNames
    }

    fun setInterestedUserNames(interestedUserNames: MutableList<String?>?) {
        this.interestedUserNames =
            if (interestedUserNames != null) interestedUserNames else ArrayList<String?>()
    }

    fun isInterestedByUser(currentUserId: String?): Boolean {
        if (isInterested) return true
        return currentUserId != null && interestedUserIds != null && interestedUserIds!!.contains(
            currentUserId
        )
    }

    fun toggleInterest(currentUserId: String?, currentUserName: String?): Boolean {
        if (currentUserId == null) return false
        if (interestedUserIds!!.contains(currentUserId)) {
            val idx = interestedUserIds!!.indexOf(currentUserId)
            interestedUserIds!!.removeAt(idx)
            if (idx < interestedUserNames.size) interestedUserNames.removeAt(idx)
            return false
        } else {
            interestedUserIds!!.add(currentUserId)
            interestedUserNames.add(if (currentUserName != null) currentUserName else "Bạn")
            return true
        }
    }
}
