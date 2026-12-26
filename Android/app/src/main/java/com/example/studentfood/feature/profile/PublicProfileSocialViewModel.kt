package com.example.studentfood.feature.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.domain.model.community.Post
import com.example.studentfood.domain.model.user.FriendStatus
import com.example.studentfood.domain.model.user.User
import com.example.studentfood.domain.repository.community.PostRepository
import com.example.studentfood.domain.repository.user.FriendRepository
import com.example.studentfood.domain.repository.user.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.asFlow
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext

/**
 * Quyết định hồ sơ này hiển thị theo vai trò người xem và quan hệ bạn bè:
 * - ADMIN : hiện cardInfoForAdmin + bài đăng, không có nút kết bạn/nhắn tin
 * - SELF  : xem hồ sơ của chính mình -> hiện thông tin + bài đăng, không có nút kết bạn/nhắn tin
 * - OTHER : hiện nút Nhắn tin / Kết bạn; là bạn bè thì hiện bài đăng, chưa thì hiện empty state
 */
@HiltViewModel
class PublicProfileSocialViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val friendRepository: FriendRepository,
    private val postRepository: PostRepository
) : ViewModel() {

    enum class Mode {
        UNKNOWN, ADMIN, SELF, OTHER
    }

    private val profileUser = MutableLiveData<User?>()
    private val mode = MutableLiveData<Mode?>(Mode.UNKNOWN)
    private val friendStatus = MutableLiveData<FriendStatus?>()
    private val posts = MutableLiveData<MutableList<Post?>?>(ArrayList())
    private val postsLoading = MutableLiveData<Boolean?>(false)
    private val error = MutableLiveData<String?>()
    private val toastMessage = MutableLiveData<String?>()

    private var me: User? = null
    private var profileUserId: String? = null
    private var initialized = false
    private var postsLoaded = false

    fun init(profileUserId: String?) {
        if (initialized || profileUserId.isNullOrBlank()) return
        initialized = true
        this.profileUserId = profileUserId
        this.me = userRepository.getCurrentUser()

        viewModelScope.launch {
            try {
                val value = withContext(Dispatchers.IO) {
                    userRepository.fetchAndCacheUserProfile(profileUserId).await()
                }
                profileUser.value = value
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error.value = "Không thể tải hồ sơ: ${e.message.orEmpty()}"
            }
        }

        val currentMe = me
        if (currentMe == null || currentMe.userId == null) {
            mode.value = Mode.UNKNOWN
            return
        }

        if (currentMe.role == User.Role.ADMIN) {
            mode.value = Mode.ADMIN
            loadPosts()
            return
        }

        if (profileUserId == currentMe.userId) {
            mode.value = Mode.SELF
            loadPosts()
            return
        }

        mode.value = Mode.OTHER
        viewModelScope.launch {
            try {
                friendRepository.observeStatus(currentMe.userId, profileUserId)
                    .asFlow()
                    .flowOn(Dispatchers.IO)
                    .collect { status ->
                        friendStatus.value = status
                        if (status == FriendStatus.FRIENDS) {
                            if (!postsLoaded) loadPosts()
                        } else {
                            postsLoaded = false
                            posts.value = ArrayList()
                        }
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                error.value = "Không thể tải trạng thái bạn bè"
            }
        }
    }

    private fun loadPosts() {
        postsLoaded = true
        postsLoading.value = true
        viewModelScope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    postRepository.getPostsByUser(profileUserId).await()
                }
                posts.value = result?.mapTo(ArrayList()) { it } ?: ArrayList()
                postsLoading.value = false
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                postsLoaded = false
                postsLoading.value = false
                error.value = "Không thể tải bài viết"
            }
        }
    }

    fun sendRequest() {
        val currentMe = me
        if (currentMe == null) {
            error.value = "Lỗi: Không tìm thấy thông tin phiên đăng nhập"
            return
        }
        if (profileUserId == null) {
            error.value = "Lỗi: Không xác định được người dùng mục tiêu"
            return
        }
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    friendRepository.sendRequest(currentMe, profileUserId).await()
                }
                toastMessage.value = "Đã gửi yêu cầu kết bạn"
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error.value = "Không thể gửi lời mời kết bạn: ${e.message.orEmpty()}"
            }
        }
    }

    fun acceptRequest() {
        val currentMe = me ?: return
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    friendRepository.acceptRequest(currentMe, profileUserId).await()
                }
                toastMessage.value = "Đã chấp nhận lời mời"
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error.value = "Không thể chấp nhận lời mời: ${e.message.orEmpty()}"
            }
        }
    }

    fun removeRelation() {
        val currentMe = me ?: return
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    friendRepository.removeRelation(currentMe.userId, profileUserId).await()
                }
                toastMessage.value = "Đã cập nhật quan hệ"
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                error.value = "Không thể cập nhật quan hệ bạn bè"
            }
        }
    }

    fun getProfileUser(): LiveData<User?> = profileUser
    fun getMode(): LiveData<Mode?> = mode
    fun getFriendStatus(): LiveData<FriendStatus?> = friendStatus
    fun getPosts(): LiveData<MutableList<Post?>?> = posts
    fun getPostsLoading(): LiveData<Boolean?> = postsLoading
    fun getError(): LiveData<String?> = error
    fun getToastMessage(): LiveData<String?> = toastMessage

    fun clearMessages() {
        toastMessage.value = null
        error.value = null
    }
}
