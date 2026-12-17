package com.example.studentfood.feature.community.friends.detail

import android.text.TextUtils
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.domain.model.common.Notification
import com.example.studentfood.domain.model.community.FoodieMeetup
import com.example.studentfood.domain.model.community.FoodieSquadMember
import com.example.studentfood.domain.model.place.Place
import com.example.studentfood.domain.model.user.Follow
import com.example.studentfood.domain.repository.common.NotificationRepository
import com.example.studentfood.domain.repository.community.FoodieSquadRepository
import com.example.studentfood.domain.repository.user.FollowRepository
import com.example.studentfood.domain.repository.user.UserRepository
import com.example.studentfood.feature.community.friends.FoodieSquad
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject
import kotlin.math.max

@HiltViewModel
class FoodieSquadDetailViewModel @Inject constructor(
    private val squadRepository: FoodieSquadRepository,
    userRepository: UserRepository,
    followRepository: FollowRepository,
    notificationRepository: NotificationRepository
) : ViewModel() {
    private val userRepository: UserRepository?
    private val followRepository: FollowRepository
    private val notificationRepository: NotificationRepository

    private val squadLiveData = MutableLiveData<FoodieSquad?>()
    private val meetupsLiveData =
        MutableLiveData<MutableList<FoodieMeetup>?>(ArrayList())
    private val topPlacesLiveData = MutableLiveData<MutableList<Place?>?>(ArrayList<Place?>())
    private val membersLiveData =
        MutableLiveData<MutableList<FoodieSquadMember?>?>(ArrayList<FoodieSquadMember?>())
    private val isLoadingLiveData = MutableLiveData<Boolean?>(false)

    private var currentSquadId = ""
    var currentUserId: String = ""
        private set
    private var currentUserName: String? = ""
    private var currentUserAvatar = ""
    private var currentUserUniversity: String? = ""

    init {
        this.userRepository = userRepository
        this.followRepository = followRepository
        this.notificationRepository = notificationRepository

        val user = userRepository.getCurrentUser()
        if (user != null) {
            currentUserId = (if (user.userId != null) user.userId else "")!!
            currentUserName =
                if (!TextUtils.isEmpty(user.fullName)) user.fullName else (if (user.username != null) user.username else "Bạn")
            currentUserAvatar = (if (user.avatarUrl != null) user.avatarUrl else "")!!
            currentUserUniversity = if (!TextUtils.isEmpty(user.universityShortName))
                user.universityShortName
            else
                (if (!TextUtils.isEmpty(user.universityName)) user.universityName else "Sinh viên")
        }
    }

    fun getSquadLiveData(): LiveData<FoodieSquad?> {
        return squadLiveData
    }

    fun getMeetupsLiveData(): LiveData<MutableList<FoodieMeetup>?> {
        return meetupsLiveData
    }

    fun getTopPlacesLiveData(): LiveData<MutableList<Place?>?> {
        return topPlacesLiveData
    }

    fun getMembersLiveData(): LiveData<MutableList<FoodieSquadMember?>?> {
        return membersLiveData
    }

    fun getIsLoadingLiveData(): LiveData<Boolean?> {
        return isLoadingLiveData
    }

    fun loadSquad(squadId: String) {
        if (TextUtils.isEmpty(squadId)) return
        currentSquadId = squadId
        isLoadingLiveData.setValue(true)

        // 1. Tải thông tin Squad
        viewModelScope.launch {
            try {
                val squad = withContext(Dispatchers.IO) {
                    squadRepository.getSquadById(squadId).await()
                }
                squadLiveData.setValue(squad)
                loadMeetups(squadId)
                loadTopPlaces(squadId)
                loadMembers(squadId)
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                Log.e(TAG, "Error loading squad: " + throwable.message)
                isLoadingLiveData.setValue(false)
            }
        }
    }

    fun refresh() {
        if (!TextUtils.isEmpty(currentSquadId)) {
            loadSquad(currentSquadId)
        }
    }

    private fun loadMeetups(squadId: String?) {
        viewModelScope.launch {
            try {
                val meetups = withContext(Dispatchers.IO) {
                    squadRepository.getSquadMeetups(squadId).await()
                }
                isLoadingLiveData.setValue(false)
                meetupsLiveData.setValue(meetups?.filterNotNull()?.toMutableList() ?: ArrayList())
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                Log.e(TAG, "Error loading meetups: " + throwable.message)
                isLoadingLiveData.setValue(false)
            }
        }
    }

    private fun loadTopPlaces(squadId: String?) {
        viewModelScope.launch {
            try {
                val value = withContext(Dispatchers.IO) {
                    squadRepository.getSquadTopPlaces(squadId).await()
                }
                topPlacesLiveData.setValue(value)
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                Log.e(TAG, "Error loading places: " + throwable.message)
            }
        }
    }

    private fun loadMembers(squadId: String?) {
        viewModelScope.launch {
            try {
                val value = withContext(Dispatchers.IO) {
                    squadRepository.getSquadMembers(squadId).await()
                }
                membersLiveData.setValue(value)
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                Log.e(TAG, "Error loading members: " + throwable.message)
            }
        }
    }

    fun toggleJoinSquad() {
        val current = squadLiveData.getValue()
        if (current == null) return

        viewModelScope.launch {
            try {
                val joined = withContext(Dispatchers.IO) {
                    squadRepository.toggleJoinSquad(current.id, currentUserId).await()
                }
                current.isJoined = joined!!
                current.memberCount = max(1, current.memberCount + (if (joined) 1 else -1))
                squadLiveData.setValue(current)
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                Log.e(TAG, "Error joining squad: " + throwable.message)
            }
        }
    }

    fun toggleJoinMeetup(meetup: FoodieMeetup?) {
        if (meetup == null) return
        viewModelScope.launch {
            try {
                val updatedMeetup = withContext(Dispatchers.IO) {
                    squadRepository.toggleJoinMeetup(
                        meetup.getId(),
                        currentUserId,
                        currentUserName,
                        currentUserAvatar
                    ).await()
                }
                val list = meetupsLiveData.getValue()
                if (list != null) {
                    val updatedList = ArrayList<FoodieMeetup>()
                    for (m in list) {
                        if (updatedMeetup != null && m.getId() == updatedMeetup.getId()) {
                            updatedList.add(updatedMeetup)
                        } else {
                            updatedList.add(m)
                        }
                    }
                    meetupsLiveData.setValue(updatedList)
                }
                if (!TextUtils.isEmpty(meetup.creatorId) && meetup.creatorId != currentUserId) {
                    val notif = Notification(
                        UUID.randomUUID().toString(),
                        meetup.creatorId,
                        "Có bạn tham gia kèo đi ăn! 🍜",
                        currentUserName + " đã tham gia kèo '" + meetup.title + "' của bạn.",
                        Notification.NotificationType.GROUP,
                        meetup.getId(),
                        false,
                        System.currentTimeMillis()
                    )
                    notif.setRefType("GROUP")
                    try {
                        withContext(Dispatchers.IO) {
                            notificationRepository.createNotification(notif).await()
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (err: Exception) {
                        Log.e(TAG, "Error creating meetup notification: " + err.message)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                Log.e(TAG, "Error joining meetup: " + throwable.message)
            }
        }
    }

    fun createMeetup(title: String?, place: String?, time: String?, targetMembers: Int) {
        val current = squadLiveData.getValue()
        val squadName = if (current != null) current.name else "Hội nhóm ẩm thực"

        val newMeetup = FoodieMeetup(
            "", currentSquadId, squadName, title,
            currentUserId, currentUserName, currentUserAvatar, currentUserUniversity,
            "", place, "", time, targetMembers
        )

        viewModelScope.launch {
            try {
                val created = withContext(Dispatchers.IO) {
                    squadRepository.createMeetup(newMeetup).await()
                }
                val list = meetupsLiveData.getValue()
                val updated = if (list != null) ArrayList(list) else ArrayList()
                if (created != null) updated.add(0, created)
                meetupsLiveData.setValue(updated)
                if (!TextUtils.isEmpty(currentUserId)) {
                    val notif = Notification(
                        UUID.randomUUID().toString(),
                        currentUserId,
                        "Lên kèo đi ăn thành công 🗓️",
                        "Kèo '" + title + "' tại " + place + " đã được chia sẻ tới các thành viên hội!",
                        Notification.NotificationType.GROUP,
                        created!!.getId(),
                        false,
                        System.currentTimeMillis()
                    )
                    notif.setRefType("GROUP")
                    try {
                        withContext(Dispatchers.IO) {
                            notificationRepository.createNotification(notif).await()
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (err: Exception) {
                        Log.e(TAG, "Error creating meetup notification: " + err.message)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                Log.e(TAG, "Error creating meetup: " + throwable.message)
            }
        }
    }

    fun toggleFollowMember(member: FoodieSquadMember?) {
        if (member == null) return
        val newState = !member.isFollowing
        member.isFollowing = newState

        if (!TextUtils.isEmpty(currentUserId) && !TextUtils.isEmpty(member.userId)) {
            val follow = Follow()
            follow.followerId = currentUserId
            follow.followingId = member.userId

            if (newState) {
                viewModelScope.launch {
                    try {
                        withContext(Dispatchers.IO) {
                            followRepository.follow(follow).await()
                        }
                        if (!TextUtils.isEmpty(member.userId) && member.userId != currentUserId) {
                            val notif = Notification(
                                UUID.randomUUID().toString(),
                                member.userId,
                                "Bạn có người theo dõi mới 👋",
                                currentUserName + " đã bắt đầu theo dõi bạn.",
                                Notification.NotificationType.FRIEND,
                                currentUserId,
                                false,
                                System.currentTimeMillis()
                            )
                            notif.setRefType("FRIEND")
                            notif.setActionType("OPEN_PROFILE")
                            try {
                                withContext(Dispatchers.IO) {
                                    notificationRepository.createNotification(notif).await()
                                }
                            } catch (e: CancellationException) {
                                throw e
                            } catch (err: Exception) {
                                Log.e(TAG, "Error creating follow notification: " + err.message)
                            }
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (err: Exception) {
                        Log.e(TAG, "Follow error: " + err.message)
                    }
                }
            } else {
                viewModelScope.launch {
                    try {
                        withContext(Dispatchers.IO) {
                            followRepository.unfollow(follow).await()
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (err: Exception) {
                        Log.e(TAG, "Unfollow error: " + err.message)
                    }
                }
            }
        }

        val currentMembers = membersLiveData.getValue()
        if (currentMembers != null) {
            membersLiveData.setValue(ArrayList<FoodieSquadMember?>(currentMembers))
        }
    }

    companion object {
        private const val TAG = "SquadDetailVM"
    }
}
