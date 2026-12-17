package com.example.studentfood.feature.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.domain.model.common.Notification
import com.example.studentfood.domain.model.community.Post
import com.example.studentfood.domain.model.user.Follow
import com.example.studentfood.domain.model.user.User
import com.example.studentfood.domain.repository.common.NotificationRepository
import com.example.studentfood.domain.repository.community.PostRepository
import com.example.studentfood.domain.repository.user.FollowRepository
import com.example.studentfood.domain.repository.user.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext

@HiltViewModel
class PublicUserProfileViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val followRepository: FollowRepository,
    private val postRepository: PostRepository,
    private val notificationRepository: NotificationRepository
) : ViewModel() {
    private val user = MutableLiveData<User?>()
    private val error = MutableLiveData<String?>()
    private val userPosts = MutableLiveData<MutableList<Post?>?>()
    private val isRequestSent = MutableLiveData<Boolean?>(false)

    fun getUser(): LiveData<User?> {
        return user
    }

    fun getError(): LiveData<String?> {
        return error
    }

    fun getUserPosts(): LiveData<MutableList<Post?>?> {
        return userPosts
    }

    fun getIsFriend(currentUserId: String?, targetUserId: String?): LiveData<Boolean?>? {
        return followRepository.isFollowing(currentUserId, targetUserId)
    }

    fun getIsRequestSent(): LiveData<Boolean?> {
        return isRequestSent
    }

    fun load(userId: String?) {
        if (userId == null || userId.trim { it <= ' ' }.isEmpty()) {
            error.setValue("Không tìm thấy mã người dùng")
            return
        }

        // 1. Tải hồ sơ người dùng
        viewModelScope.launch {
            try {
                val value = withContext(Dispatchers.IO) {
                    userRepository.fetchAndCacheUserProfile(userId).await()
                }
                user.setValue(value)
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                error.setValue("Không thể tải hồ sơ: " + throwable.message)
            }
        }

        // 2. Tải bài viết nếu là bạn bè hoặc admin (Logic ở Fragment sẽ check)
        loadUserPosts(userId)
    }

    private fun loadUserPosts(userId: String?) {
        viewModelScope.launch {
            try {
                val value = withContext(Dispatchers.IO) {
                    postRepository.getPostsByUser(userId).await()
                }
                userPosts.setValue(value?.toMutableList())
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                userPosts.setValue(mutableListOf<Post?>())
            }
        }
    }

    fun sendFriendRequest() {
        val targetUser = user.getValue()
        val currentUserId = userRepository.getCurrentUserId()
        val currentUser = userRepository.getCurrentUser()

        if (targetUser == null || currentUserId == null || currentUser == null) return

        // Giả lập gửi yêu cầu kết bạn bằng cách follow và gửi notification
        val follow = Follow()
        follow.followerId = currentUserId
        follow.followingId = targetUser.userId

        val notification = Notification()
        notification.setUserId(targetUser.userId)
        notification.setTitle("Lời mời kết bạn")
        notification.setContent(currentUser.fullName + " đã gửi cho bạn một lời mời kết bạn.")
        notification.setType(Notification.NotificationType.SYSTEM)
        notification.setRefId(currentUserId)
        notification.setRefType("USER")

        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    followRepository.follow(follow).await()
                    notificationRepository.insertAll(mutableListOf<Notification?>(notification)).await()
                }
                isRequestSent.setValue(true)
                ToastNotification("Đã gửi yêu cầu kết bạn")
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                error.setValue("Lỗi khi gửi yêu cầu: " + throwable.message)
            }
        }
    }

    private val toastMessage = MutableLiveData<String?>()

    fun getToastMessage(): LiveData<String?> {
        return toastMessage
    }

    private fun ToastNotification(message: String?) {
        toastMessage.setValue(message)
    }
}
