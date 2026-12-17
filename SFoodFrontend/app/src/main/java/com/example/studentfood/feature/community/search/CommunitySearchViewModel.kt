package com.example.studentfood.feature.community.search

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.domain.model.common.SearchHistory
import com.example.studentfood.domain.model.community.Post
import com.example.studentfood.domain.model.user.Follow
import com.example.studentfood.domain.repository.common.SearchHistoryRepository
import com.example.studentfood.domain.repository.community.FoodieSquadRepository
import com.example.studentfood.domain.repository.community.PostRepository
import com.example.studentfood.domain.repository.user.FollowRepository
import com.example.studentfood.domain.repository.user.UserRepository
import com.example.studentfood.feature.community.friends.FoodieSquad
import com.example.studentfood.feature.community.friends.FriendSuggestion
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.UUID
import javax.inject.Inject
import kotlin.math.max

@HiltViewModel
class CommunitySearchViewModel @Inject constructor(
    private val postRepository: PostRepository,
    private val squadRepository: FoodieSquadRepository,
    private val userRepository: UserRepository,
    private val followRepository: FollowRepository,
    private val searchHistoryRepository: SearchHistoryRepository
) : ViewModel() {

    enum class SearchFilter {
        ALL, POSTS, SQUADS, USERS
    }

    private val historyLiveData = MutableLiveData<MutableList<SearchHistory>?>(ArrayList())
    private val postsLiveData = MutableLiveData<MutableList<Post>?>(ArrayList())
    private val squadsLiveData = MutableLiveData<MutableList<FoodieSquad>?>(ArrayList())
    private val usersLiveData = MutableLiveData<MutableList<FriendSuggestion>?>(ArrayList())
    private val currentFilterLiveData = MutableLiveData<SearchFilter?>(SearchFilter.ALL)
    private val isLoadingLiveData = MutableLiveData<Boolean?>(false)
    private val isEmptyLiveData = MutableLiveData<Boolean?>(false)
    private val errorMessageLiveData = MutableLiveData<String?>()

    private var currentUserId = ""
    private var currentQuery = ""
    private var searchRequestId = 0

    init {
        userRepository.getCurrentUser()?.userId?.let { currentUserId = it }
        loadSearchHistory()
    }

    fun getHistoryLiveData(): LiveData<MutableList<SearchHistory>?> = historyLiveData
    fun getPostsLiveData(): LiveData<MutableList<Post>?> = postsLiveData
    fun getSquadsLiveData(): LiveData<MutableList<FoodieSquad>?> = squadsLiveData
    fun getUsersLiveData(): LiveData<MutableList<FriendSuggestion>?> = usersLiveData
    fun getCurrentFilterLiveData(): LiveData<SearchFilter?> = currentFilterLiveData
    fun getIsLoadingLiveData(): LiveData<Boolean?> = isLoadingLiveData
    fun getIsEmptyLiveData(): LiveData<Boolean?> = isEmptyLiveData
    fun getErrorMessageLiveData(): LiveData<String?> = errorMessageLiveData

    fun loadSearchHistory() {
        if (currentUserId.isBlank()) {
            setupFallbackHistory()
            return
        }
        viewModelScope.launch {
            try {
                val history = withContext(Dispatchers.IO) {
                    searchHistoryRepository.getRecentSearches(currentUserId, 12).await()
                }
                val nonNull = history?.filterNotNull()?.toMutableList()
                if (!nonNull.isNullOrEmpty()) {
                    historyLiveData.value = nonNull
                } else {
                    setupFallbackHistory()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                Log.e(TAG, "Error loading search history: ${throwable.message}")
                setupFallbackHistory()
            }
        }
    }

    private fun setupFallbackHistory() {
        historyLiveData.value = arrayListOf(
            createHistoryItem("1", "Buffet lẩu 139k"),
            createHistoryItem("2", "Trà sữa UTC"),
            createHistoryItem("3", "Ăn đêm Bách Khoa"),
            createHistoryItem("4", "Cơm gà Chùa Láng")
        )
    }

    private fun createHistoryItem(id: String, query: String): SearchHistory {
        return SearchHistory().apply {
            setSearchId(id)
            setUserId(currentUserId)
            setQueryText(query)
            setSearchType("COMMUNITY")
            setCreatedAt(System.currentTimeMillis())
        }
    }

    fun saveSearchQuery(query: String?) {
        val trimmed = query?.trim().orEmpty()
        if (trimmed.isEmpty()) return

        val item = SearchHistory().apply {
            setSearchId(UUID.randomUUID().toString())
            setUserId(currentUserId.ifBlank { "guest" })
            setQueryText(trimmed)
            setSearchType("COMMUNITY")
            setCreatedAt(System.currentTimeMillis())
        }

        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    searchHistoryRepository.saveSearchHistory(item).await()
                }
                val updated = historyLiveData.value?.toMutableList() ?: ArrayList()
                updated.removeAll { trimmed.equals(it.queryText, ignoreCase = true) }
                updated.add(0, item)
                historyLiveData.value = if (updated.size > 15) {
                    updated.subList(0, 15).toMutableList()
                } else {
                    updated
                }
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                Log.e(TAG, "Error saving history: ${throwable.message}")
            }
        }
    }

    fun deleteSearchHistoryItem(searchId: String?) {
        if (searchId.isNullOrBlank()) return
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    searchHistoryRepository.deleteById(searchId).await()
                }
                val updated = historyLiveData.value?.toMutableList() ?: return@launch
                updated.removeAll { searchId == it.searchId }
                historyLiveData.value = updated
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                Log.e(TAG, "Error deleting history: ${throwable.message}")
            }
        }
    }

    fun clearAllHistory() {
        if (currentUserId.isNotBlank()) {
            viewModelScope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        searchHistoryRepository.clearAllHistory(currentUserId).await()
                    }
                    historyLiveData.value = ArrayList()
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    historyLiveData.value = ArrayList()
                }
            }
        } else {
            historyLiveData.value = ArrayList()
        }
    }

    fun search(query: String?) {
        val requestId = ++searchRequestId
        currentQuery = query?.trim().orEmpty()

        if (currentQuery.isEmpty()) {
            postsLiveData.value = ArrayList()
            squadsLiveData.value = ArrayList()
            usersLiveData.value = ArrayList()
            isEmptyLiveData.value = false
            isLoadingLiveData.value = false
            loadSearchHistory()
            return
        }

        isLoadingLiveData.value = true
        saveSearchQuery(currentQuery)
        val lowerQuery = currentQuery.lowercase(Locale.getDefault())

        // 1. Bài viết
        viewModelScope.launch {
            try {
                val posts = withContext(Dispatchers.IO) {
                    postRepository.search(currentQuery, 30, 0).await()
                }
                if (requestId != searchRequestId) return@launch
                postsLiveData.value = posts?.filterNotNull()?.toMutableList() ?: ArrayList()
                checkAndUpdateEmptyState()
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                if (requestId != searchRequestId) return@launch
                Log.e(TAG, "Error searching posts: ${throwable.message}")
                postsLiveData.value = ArrayList()
                checkAndUpdateEmptyState()
            }
        }

        // 2. Hội nhóm
        viewModelScope.launch {
            try {
                val allSquads = withContext(Dispatchers.IO) {
                    squadRepository.getAllSquads().await()
                }
                if (requestId != searchRequestId) return@launch
                val matched = ArrayList<FoodieSquad>()
                allSquads?.filterNotNull()?.forEach { s ->
                    val nameMatch = s.name?.lowercase(Locale.getDefault())?.contains(lowerQuery) == true
                    val descMatch = s.description?.lowercase(Locale.getDefault())?.contains(lowerQuery) == true
                    val catMatch = s.category?.lowercase(Locale.getDefault())?.contains(lowerQuery) == true
                    val locMatch = s.location?.lowercase(Locale.getDefault())?.contains(lowerQuery) == true
                    if (nameMatch || descMatch || catMatch || locMatch) {
                        matched.add(s)
                    }
                }
                squadsLiveData.value = matched
                checkAndUpdateEmptyState()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                if (requestId != searchRequestId) return@launch
                squadsLiveData.value = ArrayList()
                checkAndUpdateEmptyState()
            }
        }

        // 3. Sinh viên & Bạn bè
        viewModelScope.launch {
            try {
                val allUsers = withContext(Dispatchers.IO) {
                    userRepository.getAll().await()
                }
                if (requestId != searchRequestId) return@launch
                val matched = ArrayList<FriendSuggestion>()
                allUsers?.filterNotNull()?.forEach { u ->
                    if (u.userId != null && u.userId == currentUserId) return@forEach
                    val name = u.fullName?.takeIf { it.isNotBlank() } ?: u.username.orEmpty()
                    val uni = u.universityShortName?.takeIf { it.isNotBlank() }
                        ?: u.universityName.orEmpty()

                    if (name.lowercase(Locale.getDefault()).contains(lowerQuery) ||
                        uni.lowercase(Locale.getDefault()).contains(lowerQuery)
                    ) {
                        matched.add(
                            FriendSuggestion(
                                u.userId,
                                name,
                                u.avatarUrl,
                                uni.ifBlank { "Sinh viên Hà Nội" },
                                "Thành viên tích cực",
                                15,
                                false,
                                false
                            )
                        )
                    }
                }
                usersLiveData.value = matched
                checkAndUpdateEmptyState()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                if (requestId != searchRequestId) return@launch
                usersLiveData.value = ArrayList()
                checkAndUpdateEmptyState()
            }
        }
    }

    private fun checkAndUpdateEmptyState() {
        isLoadingLiveData.value = false
        val filter = currentFilterLiveData.value ?: SearchFilter.ALL
        val noPosts = postsLiveData.value.isNullOrEmpty()
        val noSquads = squadsLiveData.value.isNullOrEmpty()
        val noUsers = usersLiveData.value.isNullOrEmpty()

        val empty = when (filter) {
            SearchFilter.POSTS -> noPosts
            SearchFilter.SQUADS -> noSquads
            SearchFilter.USERS -> noUsers
            SearchFilter.ALL -> noPosts && noSquads && noUsers
        }
        isEmptyLiveData.value = currentQuery.isNotEmpty() && empty
    }

    fun setFilter(filter: SearchFilter?) {
        currentFilterLiveData.value = filter
        checkAndUpdateEmptyState()
    }

    fun toggleLikePost(postId: String?) {
        if (postId.isNullOrBlank() || currentUserId.isBlank()) return
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    postRepository.toggleLike(postId, currentUserId).await()
                }
                val current = postsLiveData.value ?: return@launch
                for (p in current) {
                    if (p.postId == postId) {
                        val liked = !p.isLiked
                        p.isLiked = liked
                        p.likeCount = max(0, p.likeCount + if (liked) 1 else -1)
                        break
                    }
                }
                postsLiveData.value = ArrayList(current)
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                Log.e(TAG, "Error liking post: ${throwable.message}")
            }
        }
    }

    fun toggleSavePost(post: Post?) {
        if (post == null || currentUserId.isBlank()) return
        val willSave = !post.isSaved
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    if (willSave) {
                        postRepository.savePost(currentUserId, post.postId).await()
                    } else {
                        postRepository.unsavePost(currentUserId, post.postId).await()
                    }
                }
                post.isSaved = willSave
                postsLiveData.value?.let { postsLiveData.value = ArrayList(it) }
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                Log.e(TAG, "Error saving post: ${throwable.message}")
            }
        }
    }

    fun toggleJoinSquad(squad: FoodieSquad?) {
        if (squad == null) return
        viewModelScope.launch {
            try {
                val joined = withContext(Dispatchers.IO) {
                    squadRepository.toggleJoinSquad(squad.id, currentUserId).await()
                }
                val isJoined = joined == true
                squad.isJoined = isJoined
                squad.memberCount = max(1, squad.memberCount + if (isJoined) 1 else -1)
                squadsLiveData.value?.let { squadsLiveData.value = ArrayList(it) }
            } catch (e: CancellationException) {
                throw e
            } catch (throwable: Exception) {
                Log.e(TAG, "Error joining squad: ${throwable.message}")
            }
        }
    }

    fun toggleFollowUser(user: FriendSuggestion?) {
        val targetId = user?.userId
        if (targetId.isNullOrBlank() || currentUserId.isBlank()) return
        val newState = !user.isFollowing
        user.isFollowing = newState

        val follow = Follow().apply {
            followerId = currentUserId
            followingId = targetId
        }

        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    if (newState) {
                        followRepository.follow(follow).await()
                    } else {
                        followRepository.unfollow(follow).await()
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (err: Exception) {
                Log.e(TAG, "Follow toggle error: ${err.message}")
            }
        }
        usersLiveData.value?.let { usersLiveData.value = ArrayList(it) }
    }

    fun clearError() {
        errorMessageLiveData.value = null
    }

    companion object {
        private const val TAG = "CommunitySearchVM"
    }
}
