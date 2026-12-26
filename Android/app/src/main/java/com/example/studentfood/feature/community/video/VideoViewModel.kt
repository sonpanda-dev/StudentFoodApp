package com.example.studentfood.feature.community.video

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.domain.model.common.Favorite
import com.example.studentfood.domain.model.community.Post
import com.example.studentfood.domain.model.user.Follow
import com.example.studentfood.domain.repository.common.FavoriteRepository
import com.example.studentfood.domain.repository.community.PostRepository
import com.example.studentfood.domain.repository.user.FollowRepository
import com.example.studentfood.domain.repository.user.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.math.max
import kotlin.math.min

/**
 * VideoViewModel - ViewModel cho Video Feed chuẩn MVVM & Hilt Dependency Injection.
 * Tích hợp đầy đủ tính năng: Like, Save (Lưu), Share, Comment và Follow.
 */
@HiltViewModel
class VideoViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val followRepository: FollowRepository,
    private val favoriteRepository: FavoriteRepository,
    private val postRepository: PostRepository
) : ViewModel() {

    private var followingObserver: Observer<MutableList<Follow>?>? = null

    // LiveData quản lý UI state
    private val videosLiveData = MutableLiveData<MutableList<Post?>?>(ArrayList<Post?>())
    private val isLoading = MutableLiveData<Boolean?>(false)
    private val errorMessage = MutableLiveData<String?>()
    private val successMessage = MutableLiveData<String?>()

    init {
        observeFollowingUsers()

        loadVideos()
    }

    fun ensureVideoInList(postId: String?) {
        if (postId == null || postId.trim { it <= ' ' }.isEmpty() || postRepository == null) return
        val current = videosLiveData.getValue()
        if (current != null) {
            for (p in current) {
                if (p != null && (postId == p.postId || postId == p.id)) return
            }
        }
        viewModelScope.launch {
            try {
                val post = withContext(Dispatchers.IO) {
                    postRepository.getPostById(postId).await()
                }
                if (post != null && post.videoUrl != null && !post.videoUrl!!.isEmpty()) {
                    post.isSaved = true
                    val updated: MutableList<Post?> =
                        ArrayList<Post?>(if (videosLiveData.getValue() != null) videosLiveData.getValue() else ArrayList<Post?>())
                    updated.add(0, post)
                    videosLiveData.setValue(updated)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (error: Exception) {
                Log.e(TAG, "Error ensuring video in list: " + postId, error)
            }
        }
    }

    private fun observeFollowingUsers() {
        val user = userRepository.getCurrentUser()
        if (user == null || user.userId == null) return
        followingObserver = Observer { follows: MutableList<Follow>? ->
            val ids: MutableSet<String?> = HashSet<String?>()
            if (follows != null) for (follow in follows) ids.add(follow.followingId)
            val current = videosLiveData.getValue()
            if (current != null) {
                for (post in current) {
                    if (post != null) post.isFollowing = ids.contains(post.userId)
                }
                videosLiveData.setValue(ArrayList<Post?>(current))
            }
        }
        followRepository.getFollowingList(user.userId).observeForever(followingObserver!!)
    }

    fun toggleFollow(post: Post?) {
        val user = userRepository.getCurrentUser()
        if (user == null || post == null || post.userId == null) {
            errorMessage.setValue("Bạn cần đăng nhập để theo dõi người dùng")
            return
        }
        if (user.userId == post.userId) return
        val follow = Follow()
        follow.followerId = user.userId
        follow.followingId = post.userId
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    if (post.isFollowing) {
                        followRepository.unfollow(follow).await()
                    } else {
                        followRepository.follow(follow).await()
                    }
                }
                post.isFollowing = !post.isFollowing
                val current = videosLiveData.getValue()
                if (current != null) videosLiveData.setValue(ArrayList<Post?>(current))
            } catch (e: CancellationException) {
                throw e
            } catch (error: Exception) {
                errorMessage.setValue("Không thể cập nhật theo dõi")
            }
        }
    }

    // ===================== LOAD DATA =====================
    fun loadVideos() {
        isLoading.setValue(true)
        val user = userRepository.getCurrentUser()
        val userId = if (user != null) user.userId else null

        viewModelScope.launch {
            try {
                val videos = withContext(Dispatchers.IO) {
                    val posts = postRepository.getHomeFeed(100, 0).await()
                    val list: MutableList<Post?> = ArrayList()
                    for (post in posts.orEmpty()) {
                        if (post != null && !post.videoUrl.isNullOrEmpty()) {
                            list.add(post)
                        }
                    }

                    if (userId != null && list.isNotEmpty()) {
                        try {
                            val favorites = favoriteRepository.getFavoritesByUserId(userId).await()
                            val savedIds = HashSet<String?>()
                            favorites?.filterNotNull()?.forEach { f ->
                                if ("VIDEO" == f.getTargetTypeString() || "POST" == f.getTargetTypeString()) {
                                    savedIds.add(f.getTargetId())
                                }
                            }
                            list.filterNotNull().forEach { v ->
                                v.isSaved = savedIds.contains(v.postId)
                            }
                        } catch (e: CancellationException) {
                            throw e
                        } catch (_: Exception) {
                            // Preserve videos list if favorites fetch fails
                        }
                    }
                    list
                }
                videosLiveData.setValue(videos)
                isLoading.setValue(false)
                Log.d(TAG, "Loaded ${videos.size} community videos")
            } catch (e: CancellationException) {
                throw e
            } catch (error: Exception) {
                Log.e(TAG, "Error loading videos: ${error.message}")
                errorMessage.setValue("Không thể tải video")
                isLoading.setValue(false)
                videosLiveData.setValue(ArrayList())
            }
        }
    }

    // ===================== LIKE / SAVE / SHARE =====================
    @JvmOverloads
    fun addVideo(post: Post?, atIndex: Int = 0) {
        if (post == null || post.videoUrl == null || post.videoUrl!!.isEmpty()) return
        val current = videosLiveData.getValue()
        val updated: MutableList<Post?> = ArrayList<Post?>()
        if (current != null) {
            for (p in current) {
                if (p != null && p.postId != post.postId) {
                    updated.add(p)
                }
            }
        }
        val targetIndex = max(0, min(atIndex, updated.size))
        updated.add(targetIndex, post)
        videosLiveData.setValue(updated)
    }

    fun toggleLike(postId: String?) {
        val user = userRepository.getCurrentUser()
        if (user == null || user.userId == null) {
            errorMessage.setValue("Bạn cần đăng nhập để thích video")
            return
        }
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    postRepository.toggleLike(postId, user.userId).await()
                }
                Log.d(TAG, "Toggled like for video: " + postId)
            } catch (e: CancellationException) {
                throw e
            } catch (error: Exception) {
                Log.e(TAG, "Error toggling like: " + error.message)
                errorMessage.setValue("Lỗi thích video")
            }
        }
    }

    fun toggleSave(post: Post?) {
        if (post == null || post.postId == null) return
        val user = userRepository.getCurrentUser()
        if (user == null || user.userId == null) {
            errorMessage.setValue("Bạn cần đăng nhập để lưu video")
            return
        }

        val type = "VIDEO"
        viewModelScope.launch {
            try {
                val isSaved = withContext(Dispatchers.IO) {
                    favoriteRepository.toggleFavorite(user.userId, post.postId, type).await()
                }
                post.isSaved = isSaved!!
                successMessage.setValue(if (isSaved) "Đã lưu video" else "Đã bỏ lưu video")
                Log.d(
                    TAG,
                    "Toggled save for video: " + post.postId + ", isSaved=" + isSaved
                )
            } catch (e: CancellationException) {
                throw e
            } catch (error: Exception) {
                Log.e(TAG, "Error toggling save: " + error.message, error)
                errorMessage.setValue("Không thể lưu video")
            }
        }
    }

    fun share(postId: String?, newCount: Int) {
        viewModelScope.launch {
            try {
                val success = withContext(Dispatchers.IO) {
                    postRepository.updateShareCount(postId, newCount).await()
                }
                if (success == true) {
                    Log.d(TAG, "Shared video: " + postId + ", newCount=" + newCount)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (error: Exception) {
                Log.e(TAG, "Error sharing video: " + error.message)
                errorMessage.setValue("Lỗi chia sẻ video")
            }
        }
    }

    // ===================== GETTERS =====================
    fun getVideosLiveData(): LiveData<MutableList<Post?>?> {
        return videosLiveData
    }

    fun getIsLoading(): LiveData<Boolean?> {
        return isLoading
    }

    fun getErrorMessage(): LiveData<String?> {
        return errorMessage
    }

    fun getSuccessMessage(): LiveData<String?> {
        return successMessage
    }

    fun clearMessages() {
        errorMessage.setValue(null)
        successMessage.setValue(null)
    }

    override fun onCleared() {
        super.onCleared()
        val user = userRepository.getCurrentUser()
        if (user != null && followingObserver != null) {
            followRepository.getFollowingList(user.userId).removeObserver(followingObserver!!)
        }
    }

    companion object {
        private const val TAG = "VideoViewModel"
    }
}
