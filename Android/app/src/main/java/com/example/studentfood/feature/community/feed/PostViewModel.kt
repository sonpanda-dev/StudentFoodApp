package com.example.studentfood.feature.community.feed

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.domain.model.community.Post
import com.example.studentfood.domain.model.user.User
import com.example.studentfood.domain.repository.common.FavoriteRepository
import com.example.studentfood.domain.repository.community.PostRepository
import com.example.studentfood.domain.repository.user.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.asFlow
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.math.max

/**
 * PostViewModel - ViewModel quản lý bài viết cộng đồng (Hilt).
 */
@HiltViewModel
class PostViewModel @Inject constructor(
    private val postRepository: PostRepository?,
    private val userRepository: UserRepository,
    private val favoriteRepository: FavoriteRepository
) : ViewModel() {

    private var avatarJob: Job? = null

    private val postsLiveData = MutableLiveData<MutableList<Post?>?>(ArrayList())
    private val selectedPostLiveData = MutableLiveData<Post?>()
    private val postToEditLiveData = MutableLiveData<Post?>()
    private val errorMessageLiveData = MutableLiveData<String?>()
    private val isLoadingLiveData = MutableLiveData<Boolean?>(false)
    private val actionMessageLiveData = MutableLiveData<String?>()
    private val currentUserAvatarLiveData = MutableLiveData<String?>("")

    private var searchRequestId = 0

    init {
        observeCurrentUserAvatar()
        loadAllPosts()
    }

    fun getCurrentUserAvatarLiveData(): LiveData<String?> = currentUserAvatarLiveData

    fun observeCurrentUserAvatar() {
        avatarJob?.cancel()
        val userId = userRepository.getCurrentUserId()
        if (!userId.isNullOrBlank()) {
            userRepository.getCurrentUser()?.avatarUrl?.let {
                currentUserAvatarLiveData.value = it
            }
            avatarJob = viewModelScope.launch {
                try {
                    userRepository.observeUserAvatar(userId)
                        .asFlow()
                        .flowOn(Dispatchers.IO)
                        .collect { avatar ->
                            currentUserAvatarLiveData.value = avatar ?: ""
                        }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w(TAG, "Lỗi observe avatar: ${e.message}")
                }
            }
        } else {
            currentUserAvatarLiveData.value = ""
        }
    }

    @JvmOverloads
    fun loadAllPosts(showLoading: Boolean = true) {
        if (showLoading) {
            isLoadingLiveData.value = true
        }
        viewModelScope.launch {
            try {
                val posts = withContext(Dispatchers.IO) {
                    postRepository!!.getHomeFeed(100, 0).await()
                }
                val nonNull = posts?.filterNotNull()?.toMutableList() ?: ArrayList()
                publishPosts(nonNull)
                isLoadingLiveData.value = false
                Log.d(TAG, "Loaded ${nonNull.size} community posts")
            } catch (e: CancellationException) {
                throw e
            } catch (error: Exception) {
                Log.e(TAG, "Error loading posts: ${error.message}")
                if (postsLiveData.value.isNullOrEmpty()) {
                    postsLiveData.value = ArrayList()
                }
                errorMessageLiveData.value = "Không tải được bài viết cộng đồng"
                isLoadingLiveData.value = false
            }
        }
    }

    fun loadCurrentUserPosts() {
        val user = userRepository.getCurrentUser()
        val uid = user?.userId
        if (uid.isNullOrBlank()) {
            postsLiveData.value = ArrayList()
            errorMessageLiveData.value = "Bạn cần đăng nhập để xem bài viết của mình"
            return
        }
        isLoadingLiveData.value = true
        viewModelScope.launch {
            try {
                val posts = withContext(Dispatchers.IO) {
                    postRepository!!.getPostsByUser(uid).await()
                }
                publishPosts(posts?.filterNotNull()?.toMutableList() ?: ArrayList())
                isLoadingLiveData.value = false
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                postsLiveData.value = ArrayList()
                errorMessageLiveData.value = "Không thể tải bài viết của bạn"
                isLoadingLiveData.value = false
            }
        }
    }

    fun loadPostsByLocation(location: String?) {
        if (location.isNullOrBlank()) {
            loadAllPosts()
            return
        }
        isLoadingLiveData.value = true
        viewModelScope.launch {
            try {
                val posts = withContext(Dispatchers.IO) {
                    postRepository!!.getPostsByLocation(location, 100, 0).await()
                }
                publishPosts(posts?.filterNotNull()?.toMutableList() ?: ArrayList())
                isLoadingLiveData.value = false
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                postsLiveData.value = ArrayList()
                errorMessageLiveData.value = "Lỗi tải bài viết theo địa điểm"
                isLoadingLiveData.value = false
            }
        }
    }

    fun loadPostsByTime() {
        isLoadingLiveData.value = true
        viewModelScope.launch {
            try {
                val posts = withContext(Dispatchers.IO) {
                    postRepository!!.getPostsSortedByTime().await()
                }
                publishPosts(posts?.filterNotNull()?.toMutableList() ?: ArrayList())
                isLoadingLiveData.value = false
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                postsLiveData.value = ArrayList()
                errorMessageLiveData.value = "Lỗi tải bài viết theo thời gian"
                isLoadingLiveData.value = false
            }
        }
    }

    fun loadPostsByUser(userId: String?) {
        isLoadingLiveData.value = true
        viewModelScope.launch {
            try {
                val posts = withContext(Dispatchers.IO) {
                    postRepository!!.getPostsByUser(userId).await()
                }
                publishPosts(posts?.filterNotNull()?.toMutableList() ?: ArrayList())
                isLoadingLiveData.value = false
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                postsLiveData.value = ArrayList()
                errorMessageLiveData.value = "Lỗi tải bài viết của người dùng"
                isLoadingLiveData.value = false
            }
        }
    }

    fun loadPostById(postId: String?) {
        isLoadingLiveData.value = true
        viewModelScope.launch {
            try {
                val post = withContext(Dispatchers.IO) {
                    postRepository!!.getPostById(postId).await()
                }
                selectedPostLiveData.value = post
                isLoadingLiveData.value = false
            } catch (e: CancellationException) {
                throw e
            } catch (error: Exception) {
                errorMessageLiveData.value = "Lỗi tải bài viết: ${error.message}"
                isLoadingLiveData.value = false
            }
        }
    }

    fun ensurePostInList(postId: String?) {
        if (postId.isNullOrBlank() || postRepository == null) return
        val current = postsLiveData.value
        if (current != null && current.any { it != null && (postId == it.postId || postId == it.id) }) {
            return
        }
        viewModelScope.launch {
            try {
                val post = withContext(Dispatchers.IO) {
                    postRepository.getPostById(postId).await()
                }
                if (post != null) {
                    post.isSaved = true
                    val updated: MutableList<Post?> = ArrayList(postsLiveData.value ?: emptyList())
                    updated.add(0, post)
                    postsLiveData.value = updated
                }
            } catch (e: CancellationException) {
                throw e
            } catch (error: Exception) {
                Log.e(TAG, "Error ensuring post in list: $postId", error)
            }
        }
    }

    fun searchPosts(keyword: String?) {
        val requestId = ++searchRequestId
        val query = keyword?.trim().orEmpty()
        if (query.isEmpty()) {
            postsLiveData.value = ArrayList()
            isLoadingLiveData.value = false
            return
        }
        isLoadingLiveData.value = true
        viewModelScope.launch {
            try {
                val posts = withContext(Dispatchers.IO) {
                    postRepository!!.search(query, 40, 0).await()
                }
                if (requestId != searchRequestId) return@launch
                publishPosts(posts?.filterNotNull()?.toMutableList() ?: ArrayList())
                isLoadingLiveData.value = false
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (requestId != searchRequestId) return@launch
                postsLiveData.value = ArrayList()
                errorMessageLiveData.value = "Không thể tìm bài viết lúc này"
                isLoadingLiveData.value = false
            }
        }
    }

    private fun publishPosts(posts: MutableList<Post>) {
        val user = userRepository.getCurrentUser()
        val uid = user?.userId
        if (uid.isNullOrBlank()) {
            postsLiveData.value = ArrayList<Post?>(posts)
            return
        }
        viewModelScope.launch {
            try {
                val favorites = withContext(Dispatchers.IO) {
                    favoriteRepository.getFavoritesByUserId(uid).await()
                }
                val savedIds = HashSet<String?>()
                favorites?.filterNotNull()?.forEach { fav ->
                    if ("POST" == fav.getTargetTypeString() || "VIDEO" == fav.getTargetTypeString()) {
                        savedIds.add(fav.getTargetId())
                    }
                }
                for (post in posts) {
                    post.isSaved = savedIds.contains(post.postId)
                }
                postsLiveData.value = ArrayList<Post?>(posts)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                postsLiveData.value = ArrayList<Post?>(posts)
            }
        }
    }

    fun toggleSavePost(post: Post?) {
        val pid = post?.postId ?: return
        val uid = userRepository.getCurrentUser()?.userId
        if (uid.isNullOrBlank()) {
            actionMessageLiveData.value = "Bạn cần đăng nhập để lưu bài viết"
            return
        }
        val type = if (post.hasVideo()) "VIDEO" else "POST"
        viewModelScope.launch {
            try {
                val isSaved = withContext(Dispatchers.IO) {
                    favoriteRepository.toggleFavorite(uid, pid, type).await()
                }
                val saved = isSaved == true
                post.isSaved = saved
                postsLiveData.value?.let { postsLiveData.value = ArrayList(it) }
                actionMessageLiveData.value = if (saved) "Đã lưu bài viết" else "Đã bỏ lưu bài viết"
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                actionMessageLiveData.value = "Không thể lưu bài viết"
            }
        }
    }

    fun toggleLikePost(postId: String?) {
        val uid = userRepository.getCurrentUser()?.userId
        if (uid.isNullOrBlank()) {
            errorMessageLiveData.value = "Bạn cần đăng nhập để thích bài viết"
            return
        }
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    postRepository!!.toggleLike(postId, uid).await()
                }
                val current = postsLiveData.value
                if (current != null) {
                    for (p in current) {
                        if (p != null && p.postId == postId) {
                            p.isLiked = !p.isLiked
                            p.likeCount = max(0, p.likeCount + if (p.isLiked) 1 else -1)
                            break
                        }
                    }
                    postsLiveData.value = ArrayList(current)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (error: Exception) {
                errorMessageLiveData.value = "Lỗi thích bài viết: ${error.message}"
            }
        }
    }

    fun sharePost(postId: String?, newCount: Int) {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    postRepository!!.updateShareCount(postId, newCount).await()
                }
                val current = postsLiveData.value
                if (current != null) {
                    for (p in current) {
                        if (p != null && p.postId == postId) {
                            p.shareCount = newCount
                            break
                        }
                    }
                    postsLiveData.value = ArrayList(current)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (error: Exception) {
                errorMessageLiveData.value = "Lỗi chia sẻ bài viết: ${error.message}"
            }
        }
    }

    fun deletePost(postId: String?) {
        if (postId.isNullOrBlank() || postRepository == null) return
        isLoadingLiveData.value = true
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    postRepository.deletePost(postId).await()
                }
                isLoadingLiveData.value = false
                actionMessageLiveData.value = "Đã xóa bài viết"
                val current = postsLiveData.value
                if (current != null) {
                    val updated: MutableList<Post?> = ArrayList()
                    for (p in current) {
                        if (p != null && postId != p.postId) updated.add(p)
                    }
                    postsLiveData.value = updated
                }
            } catch (e: CancellationException) {
                throw e
            } catch (error: Exception) {
                isLoadingLiveData.value = false
                errorMessageLiveData.value = "Lỗi xóa bài viết: ${error.message}"
            }
        }
    }

    fun getPostsLiveData(): LiveData<MutableList<Post?>?> = postsLiveData
    fun getSelectedPostLiveData(): LiveData<Post?> = selectedPostLiveData
    fun getPostToEditLiveData(): LiveData<Post?> = postToEditLiveData
    fun setPostToEdit(post: Post?) { postToEditLiveData.value = post }
    fun getErrorMessageLiveData(): LiveData<String?> = errorMessageLiveData
    fun getIsLoadingLiveData(): LiveData<Boolean?> = isLoadingLiveData
    fun getActionMessageLiveData(): LiveData<String?> = actionMessageLiveData
    fun clearActionMessage() { actionMessageLiveData.value = null }
    fun clearError() { errorMessageLiveData.value = null }

    val currentUserId: String?
        get() = userRepository.getCurrentUser()?.userId

    val currentUser: User?
        get() = userRepository.getCurrentUser()

    companion object {
        private const val TAG = "PostViewModel"
    }
}
