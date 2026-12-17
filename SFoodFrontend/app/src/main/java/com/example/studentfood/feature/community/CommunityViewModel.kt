package com.example.studentfood.feature.community

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.domain.model.community.Post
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
import java.util.Locale
import javax.inject.Inject
import kotlin.math.abs

@HiltViewModel
class CommunityViewModel @Inject constructor(// Interfaces Dependencies
    private val postRepository: PostRepository,
    private val userRepository: UserRepository
) : ViewModel() {
    private var avatarJob: Job? = null

    private val postsLiveData = MutableLiveData<MutableList<Post?>?>(ArrayList<Post?>())
    private val videosLiveData = MutableLiveData<MutableList<Post?>?>(ArrayList<Post?>())
    private val isLoading = MutableLiveData<Boolean?>(false)
    private val isLoggedIn = MutableLiveData<Boolean?>(false)
    private val userAvatar = MutableLiveData<String?>(null)
    private val searchQuery = MutableLiveData<String?>("")
    private val isSearchVisible = MutableLiveData<Boolean?>(false)
    private val targetVideoPostId = MutableLiveData<String?>(null)

    // UI State LiveData
    private val isHeaderVisible = MutableLiveData<Boolean?>(true)
    private val currentTabPosition = MutableLiveData<Int?>(0)
    private val headerHeight = MutableLiveData<Int?>(0)

    // Danh sách gốc để filter
    private val allPosts: MutableList<Post> = ArrayList<Post>()
    var currentLocation: String = "" // "" = tất cả
        private set
    private val locationFilter = MutableLiveData<String?>("")

    // Scroll state
    private var scrollAccumulated = 0
    private val scrollThreshold = 40f // Ngưỡng cuộn mặc định (dp)
    var isHeaderVisibleState: Boolean = true
        private set

    init {
        checkLoginStatus()
        observeCurrentUserAvatar()
    }

    // ===================== LOGIN STATUS & AVATAR =====================
    fun checkLoginStatus() {
        val user = userRepository.getCurrentUser()
        isLoggedIn.postValue(user != null)
    }

    fun refreshLoginStatus() {
        checkLoginStatus()
        observeCurrentUserAvatar()
    }

    /**
     * Lắng nghe Avatar người dùng Reactive từ Room thông qua UserRepository.observeUserAvatar()
     */
    private fun observeCurrentUserAvatar() {
        avatarJob?.cancel()
        val currentUser = userRepository.getCurrentUser()
        if (currentUser != null && currentUser.userId != null) {
            avatarJob = viewModelScope.launch {
                try {
                    userRepository.observeUserAvatar(currentUser.userId)
                        .asFlow()
                        .flowOn(Dispatchers.IO)
                        .collect { value ->
                            userAvatar.setValue(value)
                        }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e(TAG, "Lỗi observe avatar: " + e.message)
                }
            }
        } else {
            userAvatar.setValue(null)
        }
    }

    val userAvatarLiveData: LiveData<String?>
        get() = userAvatar

    // ===================== LOAD DATA =====================
    fun loadPosts() {
        isLoading.setValue(true)
        viewModelScope.launch {
            try {
                val dbPosts = withContext(Dispatchers.IO) {
                    postRepository.getHomeFeed(100, 0).await()
                }
                Log.d(TAG, "Loaded " + dbPosts!!.size + " posts")
                allPosts.clear()
                dbPosts.filterNotNull().let { allPosts.addAll(it) }
                applyLocationFilter()
                isLoading.setValue(false)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "loadPosts error: " + e.message)
                isLoading.setValue(false)
            }
        }
    }

    fun loadVideos() {
        viewModelScope.launch {
            try {
                val posts = withContext(Dispatchers.IO) {
                    postRepository.getHomeFeed(100, 0).await()
                }
                val videos: MutableList<Post?> = ArrayList<Post?>()
                for (post in posts!!) {
                    if (post.videoUrl != null && !post.videoUrl!!.trim { it <= ' ' }
                            .isEmpty()) {
                        videos.add(post)
                    }
                }
                videosLiveData.setValue(videos)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "loadVideos error", e)
            }
        }
    }

    // ===================== FILTER & SEARCH =====================
    fun filterByLocation(location: String?) {
        this.currentLocation = if (location == null) "" else location
        locationFilter.setValue(this.currentLocation)
        applyLocationFilter()
    }

    val locationFilterLiveData: LiveData<String?>
        get() = locationFilter

    fun searchPosts(query: String?) {
        searchQuery.setValue(if (query != null) query else "")

        if (query == null || query.trim { it <= ' ' }.isEmpty()) {
            applyLocationFilter()
            return
        }
        val lower = query.trim { it <= ' ' }.lowercase(Locale.getDefault())
        val result: MutableList<Post?> = ArrayList<Post?>()
        for (p in allPosts) {
            if ((p.content != null && p.content!!.lowercase(Locale.getDefault()).contains(lower))
                || (p.userName != null && p.userName!!.lowercase(Locale.getDefault())
                    .contains(lower))
            ) {
                result.add(p)
            }
        }
        postsLiveData.setValue(result)
    }

    private fun applyLocationFilter() {
        val filtered: MutableList<Post?> = ArrayList<Post?>()
        for (p in allPosts) {
            if (currentLocation.isEmpty()) {
                filtered.add(p)
            } else {
                val loc = p.location
                if (loc != null && loc.contains(currentLocation)) {
                    filtered.add(p)
                }
            }
        }
        postsLiveData.setValue(filtered)
    }

    // ===================== POST ACTIONS =====================
    fun addPost(post: Post?) {
        if (post == null) return
        allPosts.add(0, post)
        applyLocationFilter()
    }

    fun toggleLike(post: Post?) {
        if (post == null) return
        post.toggleLike()
        val current = postsLiveData.getValue()
        if (current != null) postsLiveData.setValue(ArrayList<Post?>(current))

        // Đồng bộ hành động like xuống Repository
        val user = userRepository.getCurrentUser()
        if (user != null && user.userId != null) {
            viewModelScope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        postRepository.toggleLike(post.postId, user.userId).await()
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e(TAG, "Lỗi like bài viết: ", e)
                }
            }
        }
    }

    fun toggleShare(post: Post?) {
        if (post == null) return
        post.toggleShare()
        val current = postsLiveData.getValue()
        if (current != null) postsLiveData.setValue(ArrayList<Post?>(current))
    }

    // ===================== UI STATE MANAGEMENT =====================
    fun onScrolled(dy: Int) {
        if (dy > 0) { // Scrolling down
            if (scrollAccumulated < 0) scrollAccumulated = 0
            scrollAccumulated += dy
            if (scrollAccumulated > scrollThreshold && isHeaderVisibleState) {
                isHeaderVisibleState = false
                isHeaderVisible.setValue(false)
                scrollAccumulated = 0
            }
        } else if (dy < 0) { // Scrolling up
            if (scrollAccumulated > 0) scrollAccumulated = 0
            scrollAccumulated += abs(dy)
            if (scrollAccumulated > scrollThreshold && !isHeaderVisibleState) {
                isHeaderVisibleState = true
                isHeaderVisible.setValue(true)
                scrollAccumulated = 0
            }
        }
    }

    fun showHeader() {
        if (!isHeaderVisibleState) {
            isHeaderVisibleState = true
            isHeaderVisible.setValue(true)
            scrollAccumulated = 0
        }
    }

    fun hideHeader() {
        if (isHeaderVisibleState) {
            isHeaderVisibleState = false
            isHeaderVisible.setValue(false)
            scrollAccumulated = 0
        }
    }

    fun resetHeader() {
        isHeaderVisibleState = true
        isHeaderVisible.setValue(true)
        scrollAccumulated = 0
    }

    fun setHeaderHeight(height: Int) {
        headerHeight.setValue(height)
    }

    fun onTabSelected(position: Int) {
        currentTabPosition.setValue(position)
    }

    // ===================== GETTERS =====================
    fun getPostsLiveData(): LiveData<MutableList<Post?>?> {
        return postsLiveData
    }

    fun getVideosLiveData(): LiveData<MutableList<Post?>?> {
        return videosLiveData
    }

    fun getIsLoading(): LiveData<Boolean?> {
        return isLoading
    }

    fun getIsLoggedIn(): LiveData<Boolean?> {
        return isLoggedIn
    }

    fun getSearchQuery(): LiveData<String?> {
        return searchQuery
    }

    fun getIsSearchVisible(): LiveData<Boolean?> {
        return isSearchVisible
    }

    fun getIsHeaderVisible(): LiveData<Boolean?> {
        return isHeaderVisible
    }

    fun getCurrentTabPosition(): LiveData<Int?> {
        return currentTabPosition
    }

    fun getHeaderHeight(): LiveData<Int?> {
        return headerHeight
    }

    fun setSearchVisible(visible: Boolean) {
        isSearchVisible.setValue(visible)
    }

    fun getTargetVideoPostId(): LiveData<String?> {
        return targetVideoPostId
    }

    fun openVideoFromPost(postId: String?) {
        targetVideoPostId.setValue(postId)
    }

    fun clearTargetVideoPostId() {
        targetVideoPostId.setValue(null)
    }

    companion object {
        private const val TAG = "CommunityVM"
    }
}
