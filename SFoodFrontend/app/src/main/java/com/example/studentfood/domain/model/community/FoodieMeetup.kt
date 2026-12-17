package com.example.studentfood.domain.model.community

import java.io.Serializable

class FoodieMeetup() : Serializable {
    var meetupId: String? = null
    @JvmField
    var squadId: String? = null
    var squadName: String? = null
    @JvmField
    var title: String? = null
    @JvmField
    var creatorId: String? = null
    @JvmField
    var creatorName: String? = null
    @JvmField
    var creatorAvatar: String? = null
    @JvmField
    var creatorUniversity: String? = null
    @JvmField
    var placeId: String? = null
    var restaurantName: String? = null
    var restaurantAddress: String? = null
    var meetupTime: String? = null
    var maxParticipants: Int = 0
    private var participantIds: MutableList<String?>? = ArrayList<String?>()
    private var participantNames: MutableList<String?> = ArrayList<String?>()
    private var participantAvatars: MutableList<String?> = ArrayList<String?>()
    var status: String? = "OPEN" // "OPEN", "FULL", "COMPLETED"
    var createdAt: Long

    init {
        this.createdAt = System.currentTimeMillis()
    }

    constructor(
        id: String?,
        squadId: String?,
        squadName: String?,
        title: String?,
        creatorId: String?,
        creatorName: String?,
        creatorAvatar: String?,
        creatorUniversity: String?,
        placeId: String?,
        placeName: String?,
        placeAddress: String?,
        dateTime: String?,
        targetMembers: Int
    ) : this() {
        this.meetupId = id
        this.squadId = squadId
        this.squadName = squadName
        this.title = title
        this.creatorId = creatorId
        this.creatorName = creatorName
        this.creatorAvatar = creatorAvatar
        this.creatorUniversity = creatorUniversity
        this.placeId = placeId
        this.restaurantName = placeName
        this.restaurantAddress = placeAddress
        this.meetupTime = dateTime
        this.maxParticipants = targetMembers

        if (creatorId != null) {
            this.participantIds!!.add(creatorId)
            this.participantNames.add(if (creatorName != null) creatorName else "Bạn")
            this.participantAvatars.add(if (creatorAvatar != null) creatorAvatar else "")
        }
    }

    fun getId(): String? {
        return meetupId
    }

    fun getPlaceName(): String? {
        return restaurantName
    }

    fun getPlaceAddress(): String? {
        return restaurantAddress
    }

    fun getDateTime(): String? {
        return meetupTime
    }

    fun getTargetMembers(): Int {
        return maxParticipants
    }

    val isJoined: Boolean
        get() = !participantIds!!.isEmpty()

    fun addParticipant(userId: String?, userName: String?, userAvatar: String?) {
        join(userId, userName, userAvatar)
    }

    fun removeParticipant(userId: String?) {
        leave(userId)
    }

    fun getParticipantIds(): MutableList<String?>? {
        return participantIds
    }

    fun setParticipantIds(participantIds: MutableList<String?>?) {
        this.participantIds = if (participantIds != null) participantIds else ArrayList<String?>()
    }

    fun getParticipantNames(): MutableList<String?> {
        return participantNames
    }

    fun setParticipantNames(participantNames: MutableList<String?>?) {
        this.participantNames =
            if (participantNames != null) participantNames else ArrayList<String?>()
    }

    fun getParticipantAvatars(): MutableList<String?> {
        return participantAvatars
    }

    fun setParticipantAvatars(participantAvatars: MutableList<String?>?) {
        this.participantAvatars =
            if (participantAvatars != null) participantAvatars else ArrayList<String?>()
    }

    val currentMemberCount: Int
        get() = if (participantIds != null) participantIds!!.size else 0

    val isFull: Boolean
        get() = this.currentMemberCount >= this.maxParticipants

    fun isJoinedByUser(userId: String?): Boolean {
        return userId != null && participantIds != null && participantIds!!.contains(userId)
    }

    fun join(userId: String?, userName: String?, userAvatar: String?): Boolean {
        if (userId == null) return false
        if (participantIds!!.contains(userId)) return false
        if (this.isFull) return false
        participantIds!!.add(userId)
        participantNames.add(if (userName != null) userName else "Bạn")
        participantAvatars.add(if (userAvatar != null) userAvatar else "")
        if (this.isFull) {
            status = "FULL"
        }
        return true
    }

    fun leave(userId: String?): Boolean {
        if (userId == null) return false
        val idx = participantIds!!.indexOf(userId)
        if (idx >= 0) {
            participantIds!!.removeAt(idx)
            if (idx < participantNames.size) participantNames.removeAt(idx)
            if (idx < participantAvatars.size) participantAvatars.removeAt(idx)
            status = "OPEN"
            return true
        }
        return false
    }
}
