package com.example.studentfood.feature.community.friends

import android.content.Context
import android.text.TextUtils
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.data.dto.ApiResponse
import com.example.studentfood.data.remote.api.StudentApiService
import com.example.studentfood.data.remote.datasource.FoodBuddyRemoteDataSource
import com.example.studentfood.domain.model.common.Notification
import com.example.studentfood.domain.model.community.FoodBuddyRequest
import com.example.studentfood.domain.model.place.Review
import com.example.studentfood.domain.model.user.Follow
import com.example.studentfood.domain.repository.common.NotificationRepository
import com.example.studentfood.domain.repository.community.FoodieSquadRepository
import com.example.studentfood.domain.repository.place.PlaceRepository
import com.example.studentfood.domain.repository.review.ReviewRepository
import com.example.studentfood.domain.repository.user.FollowRepository
import com.example.studentfood.domain.repository.user.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.UUID
import javax.inject.Inject
import kotlin.math.max
import kotlin.math.min

data class FoodBuddyInterestItem(
    val requestId: String,
    val userId: String,
    val fullName: String,
    val avatarUrl: String?,
    val universityName: String?,
    val status: String // PENDING, ACCEPTED, DECLINED
)

data class FoodBuddyInterestsUiState(
    val requestId: String? = null,
    val items: List<FoodBuddyInterestItem> = emptyList(),
    val isLoading: Boolean = false,
    val isUpdating: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class CommunityFriendsViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context?,
    private val userRepository: UserRepository,
    private val followRepository: FollowRepository,
    private val reviewRepository: ReviewRepository,
    private val placeRepository: PlaceRepository?,
    private val squadRepository: FoodieSquadRepository,
    private val notificationRepository: NotificationRepository,
    private val studentApiService: StudentApiService,
    private val foodBuddyRemoteDataSource: FoodBuddyRemoteDataSource
) : ViewModel() {

    private val _buddyInterestsState = MutableStateFlow(FoodBuddyInterestsUiState())
    val buddyInterestsState: StateFlow<FoodBuddyInterestsUiState> = _buddyInterestsState.asStateFlow()

    private val squadsLiveData =
        MutableLiveData<MutableList<FoodieSquad?>?>(ArrayList<FoodieSquad?>())
    private val foodBuddyRequestsLiveData = MutableLiveData<MutableList<FoodBuddyRequest?>?>(
        ArrayList<FoodBuddyRequest?>()
    )
    private val friendSuggestionsLiveData = MutableLiveData<MutableList<FriendSuggestion?>?>(
        ArrayList<FriendSuggestion?>()
    )
    private val topContributorsLiveData =
        MutableLiveData<MutableList<FriendSuggestion?>?>(ArrayList<FriendSuggestion?>())
    private val friendActivitiesLiveData =
        MutableLiveData<MutableList<FriendActivity?>?>(ArrayList<FriendActivity?>())
    private val isLoadingLiveData = MutableLiveData<Boolean?>(false)

    // Cache gốc để phục vụ tìm kiếm
    private val originalSquads: MutableList<FoodieSquad> = ArrayList<FoodieSquad>()
    private val originalFoodBuddies: MutableList<FoodBuddyRequest> = ArrayList<FoodBuddyRequest>()
    private val originalSuggestions: MutableList<FriendSuggestion> = ArrayList<FriendSuggestion>()
    private val originalContributors: MutableList<FriendSuggestion> = ArrayList<FriendSuggestion>()
    private val originalActivities: MutableList<FriendActivity> = ArrayList<FriendActivity>()

    var currentUserId: String = ""
        private set
    private var currentUserName: String? = "Bạn"
    private var currentUserAvatar = ""
    var currentUserUniversity: String? = "UTC • ĐH Giao Thông Vận Tải"
        private set

    init {
        loadFriendsData()
    }

    fun getSquadsLiveData(): LiveData<MutableList<FoodieSquad?>?> {
        return squadsLiveData
    }

    fun getFoodBuddyRequestsLiveData(): LiveData<MutableList<FoodBuddyRequest?>?> {
        return foodBuddyRequestsLiveData
    }

    fun getFriendSuggestionsLiveData(): LiveData<MutableList<FriendSuggestion?>?> {
        return friendSuggestionsLiveData
    }

    fun getTopContributorsLiveData(): LiveData<MutableList<FriendSuggestion?>?> {
        return topContributorsLiveData
    }

    fun getFriendActivitiesLiveData(): LiveData<MutableList<FriendActivity?>?> {
        return friendActivitiesLiveData
    }

    fun getIsLoadingLiveData(): LiveData<Boolean?> {
        return isLoadingLiveData
    }

    fun loadFriendsData() {
        isLoadingLiveData.setValue(true)

        val currentUser = userRepository.getCurrentUser()
        if (currentUser != null && currentUser.userId != null) {
            currentUserId = currentUser.userId!!
            currentUserName =
                if (!TextUtils.isEmpty(currentUser.fullName)) currentUser.fullName else (if (currentUser.username != null) currentUser.username else "Bạn")
            currentUserAvatar = (if (currentUser.avatarUrl != null) currentUser.avatarUrl else "")!!
            if (!TextUtils.isEmpty(currentUser.universityShortName)) {
                currentUserUniversity = currentUser.universityShortName
            } else if (!TextUtils.isEmpty(currentUser.universityName)) {
                currentUserUniversity = currentUser.universityName
            }
        }

        // 1. Tải Foodie Squads từ Repository
        viewModelScope.launch {
            try {
                val squads = withContext(Dispatchers.IO) {
                    squadRepository.getAllSquads().await()
                }
                originalSquads.clear()
                squads?.filterNotNull()?.let { originalSquads.addAll(it) }
                squadsLiveData.setValue(ArrayList<FoodieSquad?>(originalSquads))
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                Log.e(TAG, "Error loading squads: " + throwable.message)
            }
        }

        // 2. Tải Food Buddy Requests từ Repository
        viewModelScope.launch {
            try {
                val requests = withContext(Dispatchers.IO) {
                    squadRepository.getFoodBuddyRequests("").await()
                }
                originalFoodBuddies.clear()
                requests?.filterNotNull()?.let { originalFoodBuddies.addAll(it) }
                foodBuddyRequestsLiveData.setValue(
                    ArrayList<FoodBuddyRequest?>(originalFoodBuddies)
                )
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                Log.e(TAG, "Error loading food buddies: " + throwable.message)
            }
        }

        // 3. Tải danh sách sinh viên thực tế từ Backend Leaderboard cho Gợi ý kết bạn & Top Reviewer
        viewModelScope.launch {
            try {
                val apiResponse = withContext(Dispatchers.IO) {
                    studentApiService.getLeaderboard(20).await()
                }
                val students: MutableList<MutableMap<String?, Any?>> =
                    apiResponse?.getData() ?: mutableListOf()
                setupSuggestionsFromStudents(students)
                loadActivities()
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                Log.e(TAG, "Error loading students from leaderboard: " + throwable.message)
                setupSuggestionsFromStudents(mutableListOf())
                loadActivities()
            }
        }
    }

    private fun setupSuggestionsFromStudents(students: MutableList<MutableMap<String?, Any?>>?) {
        originalSuggestions.clear()
        originalContributors.clear()

        val samplePreferences = arrayOf<String>(
            "🍜 Mê lẩu & đồ nướng",
            "🧋 Nghiện trà sữa & chè",
            "🍗 Team gà rán & ăn vặt",
            "🥗 Thích Eat Clean & Healthy",
            "☕ Săn quán cafe chill",
            "🥘 Chuyên review cơm sinh viên"
        )

        var index = 0
        if (students != null && !students.isEmpty()) {
            for (s in students) {
                val uid = if (s.get("userId") != null) s.get("userId").toString() else ""
                if (!TextUtils.isEmpty(currentUserId) && currentUserId == uid) {
                    continue
                }
                val name =
                    if (s.get("fullName") != null) s.get("fullName").toString() else "Sinh viên"
                val avatar = if (s.get("avatarUrl") != null) s.get("avatarUrl").toString() else ""
                val uni =
                    if (s.get("universityName") != null) s.get("universityName").toString() else
                        (if (s.get("universityId") != null) s.get("universityId").toString()
                            .uppercase(
                                Locale.getDefault()
                            ) else "Sinh viên")
                var reviews = 0
                if (s.get("totalReviews") is Number) {
                    reviews = (s.get("totalReviews") as Number).toInt()
                }
                var points = 0
                if (s.get("rewardPoints") is Number) {
                    points = (s.get("rewardPoints") as Number).toInt()
                }

                var pref = samplePreferences[index % samplePreferences.size]
                if (points > 0) {
                    pref = "🏆 " + points + " Điểm thưởng"
                }

                val suggestion = FriendSuggestion(
                    uid,
                    name,
                    avatar,
                    uni,
                    pref,
                    reviews,
                    false,
                    index < 3 && reviews > 0
                )

                if (index < 3 && reviews > 0) {
                    originalContributors.add(suggestion)
                } else {
                    originalSuggestions.add(suggestion)
                }
                index++
            }
        }

        friendSuggestionsLiveData.setValue(ArrayList<FriendSuggestion?>(originalSuggestions))
        topContributorsLiveData.setValue(ArrayList<FriendSuggestion?>(originalContributors))
    }

    private fun loadActivities() {
        viewModelScope.launch {
            try {
                val reviews = withContext(Dispatchers.IO) {
                    reviewRepository.getNewest().await()
                }
                isLoadingLiveData.setValue(false)
                setupActivitiesFromReviews(reviews)
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                Log.e(TAG, "Error loading reviews: " + throwable.message)
                isLoadingLiveData.setValue(false)
                setupActivitiesFromReviews(mutableListOf())
            }
        }
    }

    private fun setupActivitiesFromReviews(reviews: MutableList<Review>?) {
        originalActivities.clear()

        if (reviews != null && !reviews.isEmpty()) {
            for (i in 0..<min(reviews.size, 10)) {
                val r = reviews.get(i)
                val user =
                    if (!TextUtils.isEmpty(r.getAuthorName())) r.getAuthorName() else "Bạn bè"
                val action =
                    "vừa đánh giá " + (if (r.rating > 0) (r.rating.toString() + "★") else "quán ăn")
                val placeName =
                    if (!TextUtils.isEmpty(r.placeName)) r.placeName else "Quán ăn sinh viên"
                val placeAddress =
                    if (!TextUtils.isEmpty(r.placeAddress)) r.placeAddress else "Khu vực trường đại học"
                val comment =
                    if (!TextUtils.isEmpty(r.reviewText)) r.reviewText else "Món ăn ngon miệng, giá thành hợp lý cho sinh viên!"
                val image =
                    if (r.imageUrls != null && !r.imageUrls.isEmpty()) r.imageUrls.get(0) else ""

                val timeDiff = System.currentTimeMillis() - r.timestamp
                var timeAgo = "Vừa xong"
                if (timeDiff > 0) {
                    val minutes = timeDiff / (60 * 1000)
                    if (minutes < 60) {
                        timeAgo = max(1, minutes).toString() + " phút trước"
                    } else {
                        val hours = minutes / 60
                        if (hours < 24) {
                            timeAgo = hours.toString() + " giờ trước"
                        } else {
                            timeAgo = (hours / 24).toString() + " ngày trước"
                        }
                    }
                }

                val activity = FriendActivity(
                    if (r.reviewId != null) r.reviewId else ("act_" + i),
                    if (r.userId != null) r.userId else ("u_" + i),
                    user,
                    r.getAuthorAvatar(),
                    action,
                    r.targetId,
                    placeName,
                    placeAddress,
                    image,
                    r.rating,
                    comment,
                    timeAgo,
                    r.likeCount,
                    r.isLiked
                )
                originalActivities.add(activity)
            }
        }

        friendActivitiesLiveData.setValue(ArrayList<FriendActivity?>(originalActivities))
    }

    fun searchFriends(query: String?) {
        if (TextUtils.isEmpty(query)) {
            squadsLiveData.setValue(ArrayList<FoodieSquad?>(originalSquads))
            foodBuddyRequestsLiveData.setValue(ArrayList<FoodBuddyRequest?>(originalFoodBuddies))
            friendSuggestionsLiveData.setValue(ArrayList<FriendSuggestion?>(originalSuggestions))
            topContributorsLiveData.setValue(ArrayList<FriendSuggestion?>(originalContributors))
            friendActivitiesLiveData.setValue(ArrayList<FriendActivity?>(originalActivities))
            return
        }

        val lowerQuery = query!!.lowercase(Locale.getDefault()).trim { it <= ' ' }

        // Lọc Hội nhóm
        val filteredSquads: MutableList<FoodieSquad?> = ArrayList<FoodieSquad?>()
        for (squad in originalSquads) {
            if (squad.name!!.lowercase(Locale.getDefault()).contains(lowerQuery)
                || squad.description!!.lowercase(Locale.getDefault()).contains(lowerQuery)
                || (squad.category != null && squad.category!!.lowercase(Locale.getDefault())
                    .contains(lowerQuery))
            ) {
                filteredSquads.add(squad)
            }
        }
        squadsLiveData.setValue(filteredSquads)

        // Lọc Food Buddy
        val filteredBuddies: MutableList<FoodBuddyRequest?> = ArrayList<FoodBuddyRequest?>()
        for (fb in originalFoodBuddies) {
            if (fb.message!!.lowercase(Locale.getDefault()).contains(lowerQuery)
                || fb.userName!!.lowercase(Locale.getDefault()).contains(lowerQuery)
                || fb.location!!.lowercase(Locale.getDefault()).contains(lowerQuery)
                || fb.universityName!!.lowercase(Locale.getDefault()).contains(lowerQuery)
            ) {
                filteredBuddies.add(fb)
            }
        }
        foodBuddyRequestsLiveData.setValue(filteredBuddies)

        // Lọc Gợi ý kết bạn
        val filteredSuggestions: MutableList<FriendSuggestion?> = ArrayList<FriendSuggestion?>()
        for (fs in originalSuggestions) {
            if (fs.name!!.lowercase(Locale.getDefault()).contains(lowerQuery)
                || fs.university!!.lowercase(Locale.getDefault()).contains(lowerQuery)
                || fs.foodPreference!!.lowercase(Locale.getDefault()).contains(lowerQuery)
            ) {
                filteredSuggestions.add(fs)
            }
        }
        friendSuggestionsLiveData.setValue(filteredSuggestions)

        // Lọc Reviewer nổi bật
        val filteredContributors: MutableList<FriendSuggestion?> = ArrayList<FriendSuggestion?>()
        for (fc in originalContributors) {
            if (fc.name!!.lowercase(Locale.getDefault()).contains(lowerQuery)
                || fc.university!!.lowercase(Locale.getDefault()).contains(lowerQuery)
            ) {
                filteredContributors.add(fc)
            }
        }
        topContributorsLiveData.setValue(filteredContributors)

        // Lọc Hoạt động
        val filteredActs: MutableList<FriendActivity?> = ArrayList<FriendActivity?>()
        for (fa in originalActivities) {
            if (fa.userName!!.lowercase(Locale.getDefault()).contains(lowerQuery)
                || fa.placeName!!.lowercase(Locale.getDefault()).contains(lowerQuery)
                || fa.comment!!.lowercase(Locale.getDefault()).contains(lowerQuery)
            ) {
                filteredActs.add(fa)
            }
        }
        friendActivitiesLiveData.setValue(filteredActs)
    }

    fun toggleJoinSquad(squad: FoodieSquad?) {
        if (squad == null) return
        viewModelScope.launch {
            try {
                val joined = withContext(Dispatchers.IO) {
                    squadRepository.toggleJoinSquad(squad.id, currentUserId).await()
                }
                squad.isJoined = joined!!
                squad.memberCount = max(1, squad.memberCount + (if (joined) 1 else -1))
                squadsLiveData.setValue(ArrayList<FoodieSquad?>(originalSquads))
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                Log.e(TAG, "Error joining squad: " + throwable.message)
            }
        }
    }

    fun createSquad(name: String?, emoji: String?, description: String?) {
        viewModelScope.launch {
            try {
                val newSquad = withContext(Dispatchers.IO) {
                    squadRepository.createSquad(name, emoji, description, "Ẩm thực", "Hà Nội").await()
                }
                originalSquads.add(0, newSquad!!)
                squadsLiveData.setValue(ArrayList<FoodieSquad?>(originalSquads))
                if (!TextUtils.isEmpty(currentUserId)) {
                    val notif = Notification(
                        UUID.randomUUID().toString(),
                        currentUserId,
                        "Tạo hội ăn uống thành công 🎉",
                        "Hội " + emoji + " " + name + " đã sẵn sàng đón thành viên mới!",
                        Notification.NotificationType.GROUP,
                        newSquad.id,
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
                        Log.e(TAG, "Error creating notification: " + err.message)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                Log.e(TAG, "Error creating squad: " + throwable.message)
            }
        }
    }

    fun createFoodBuddyRequest(mealType: String?, message: String?, location: String?) {
        val newRequest = FoodBuddyRequest(
            "", currentUserId, currentUserName, currentUserAvatar,
            currentUserUniversity, mealType, message, location
        )

        viewModelScope.launch {
            try {
                val created = withContext(Dispatchers.IO) {
                    squadRepository.createFoodBuddyRequest(newRequest).await()
                }
                originalFoodBuddies.add(0, created!!)
                foodBuddyRequestsLiveData.setValue(
                    ArrayList<FoodBuddyRequest?>(originalFoodBuddies)
                )
                if (!TextUtils.isEmpty(currentUserId)) {
                    val notif = Notification(
                        UUID.randomUUID().toString(),
                        currentUserId,
                        "Đã phát tín hiệu tìm cạ ăn uống 🍜",
                        "Lời mời '" + message + "' đã được gửi tới sinh viên quanh trường!",
                        Notification.NotificationType.FRIEND,
                        created.id,
                        false,
                        System.currentTimeMillis()
                    )
                    notif.setRefType("FRIEND")
                    try {
                        withContext(Dispatchers.IO) {
                            notificationRepository.createNotification(notif).await()
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (err: Exception) {
                        Log.e(TAG, "Error creating notification: " + err.message)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                Log.e(TAG, "Error creating food buddy: " + throwable.message)
            }
        }
    }

    fun toggleFoodBuddyInterest(request: FoodBuddyRequest?, onResult: ((String) -> Unit)? = null) {
        if (request == null || request.id.isNullOrBlank()) return
        viewModelScope.launch {
            try {
                val updated = withContext(Dispatchers.IO) {
                    squadRepository.toggleFoodBuddyInterest(request.id, currentUserId, currentUserName).await()
                }
                refreshFoodBuddiesOnly()
                val interested = updated?.isInterested == true
                onResult?.invoke(
                    if (interested) "Đã gửi yêu cầu xin đi cùng! Chờ chủ kèo duyệt nhé."
                    else "Đã hủy yêu cầu tham gia kèo."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                Log.e(TAG, "Error updating food buddy: " + throwable.message)
                onResult?.invoke("Không thể cập nhật yêu cầu: ${throwable.message ?: "Lỗi mạng"}")
            }
        }
    }

    fun refreshFoodBuddiesOnly() {
        viewModelScope.launch {
            try {
                val requests = withContext(Dispatchers.IO) {
                    squadRepository.getFoodBuddyRequests("").await()
                }
                originalFoodBuddies.clear()
                requests?.filterNotNull()?.let { originalFoodBuddies.addAll(it) }
                foodBuddyRequestsLiveData.setValue(ArrayList<FoodBuddyRequest?>(originalFoodBuddies))
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                Log.e(TAG, "Error refreshing food buddies: " + throwable.message)
            }
        }
    }

    fun loadBuddyInterests(requestId: String) {
        _buddyInterestsState.update {
            it.copy(requestId = requestId, isLoading = true, error = null)
        }
        viewModelScope.launch {
            try {
                val rows = withContext(Dispatchers.IO) {
                    foodBuddyRemoteDataSource.getInterests(requestId).await()
                }
                val items = rows.mapNotNull { m ->
                    val uid = m["userId"]?.toString()?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                    FoodBuddyInterestItem(
                        requestId = requestId,
                        userId = uid,
                        fullName = m["fullName"]?.toString()?.takeIf { it.isNotBlank() } ?: "Sinh viên",
                        avatarUrl = m["avatarUrl"]?.toString()?.takeIf { it.isNotBlank() && it != "null" },
                        universityName = m["universityName"]?.toString()?.takeIf { it.isNotBlank() && it != "null" },
                        status = m["status"]?.toString()?.uppercase(Locale.ROOT) ?: "PENDING"
                    )
                }
                _buddyInterestsState.update {
                    it.copy(requestId = requestId, items = items, isLoading = false, error = null)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (err: Exception) {
                _buddyInterestsState.update {
                    it.copy(isLoading = false, error = "Không tải được danh sách xin đi cùng: ${err.message}")
                }
            }
        }
    }

    fun respondToBuddyInterest(
        requestId: String,
        targetUserId: String,
        status: String,
        onDone: (Boolean, String) -> Unit
    ) {
        _buddyInterestsState.update { it.copy(isUpdating = true) }
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    foodBuddyRemoteDataSource.respondToInterest(requestId, targetUserId, status).await()
                }
                _buddyInterestsState.update { it.copy(isUpdating = false) }
                loadBuddyInterests(requestId)
                refreshFoodBuddiesOnly()
                val msg = if ("ACCEPTED".equals(status, true)) {
                    "Đã duyệt bạn đi cùng và mở phòng chat nhóm tạm thời!"
                } else {
                    "Đã từ chối yêu cầu tham gia."
                }
                onDone(true, msg)
            } catch (e: CancellationException) {
                throw e
            } catch (err: Exception) {
                _buddyInterestsState.update { it.copy(isUpdating = false) }
                onDone(false, "Thao tác thất bại: ${err.message}")
            }
        }
    }

    fun updateBuddyStatus(
        requestId: String,
        status: String,
        onDone: (Boolean, String) -> Unit
    ) {
        _buddyInterestsState.update { it.copy(isUpdating = true) }
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    foodBuddyRemoteDataSource.updateFoodBuddyStatus(requestId, status).await()
                }
                _buddyInterestsState.update { it.copy(isUpdating = false) }
                refreshFoodBuddiesOnly()
                val msg = when (status.uppercase(Locale.ROOT)) {
                    "MATCHED" -> "Đã chốt kèo! Mọi người có thể tiếp tục chat trong nhóm tạm thời."
                    "EXPIRED" -> "Đã đóng kèo và kết thúc hội thoại tạm thời."
                    else -> "Đã mở lại kèo tìm bạn đi ăn."
                }
                onDone(true, msg)
            } catch (e: CancellationException) {
                throw e
            } catch (err: Exception) {
                _buddyInterestsState.update { it.copy(isUpdating = false) }
                onDone(false, "Cập nhật trạng thái thất bại: ${err.message}")
            }
        }
    }

    fun toggleFollowUser(user: FriendSuggestion?) {
        if (user == null) return
        val newState = !user.isFollowing
        user.isFollowing = newState

        if (!TextUtils.isEmpty(currentUserId) && !TextUtils.isEmpty(user.userId)) {
            val follow = Follow()
            follow.followerId = currentUserId
            follow.followingId = user.userId

            if (newState) {
                viewModelScope.launch {
                    try {
                        withContext(Dispatchers.IO) {
                            followRepository.follow(follow).await()
                        }
                        if (!TextUtils.isEmpty(user.userId) && user.userId != currentUserId) {
                            val notif = Notification(
                                UUID.randomUUID().toString(),
                                user.userId,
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

        friendSuggestionsLiveData.setValue(ArrayList<FriendSuggestion?>(if (friendSuggestionsLiveData.getValue() != null) friendSuggestionsLiveData.getValue() else originalSuggestions))
        topContributorsLiveData.setValue(ArrayList<FriendSuggestion?>(if (topContributorsLiveData.getValue() != null) topContributorsLiveData.getValue() else originalContributors))
    }

    fun toggleLikeActivity(activity: FriendActivity?) {
        if (activity == null) return
        val newLiked = !activity.isLiked
        activity.isLiked = newLiked
        activity.likeCount = activity.likeCount + (if (newLiked) 1 else -1)

        friendActivitiesLiveData.setValue(ArrayList<FriendActivity?>(if (friendActivitiesLiveData.getValue() != null) friendActivitiesLiveData.getValue() else originalActivities))
    }

    companion object {
        private const val TAG = "CommunityFriendsVM"
    }
}
