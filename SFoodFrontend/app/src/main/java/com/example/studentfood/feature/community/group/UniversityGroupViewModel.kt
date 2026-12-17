package com.example.studentfood.feature.community.group

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.domain.model.community.Post
import com.example.studentfood.domain.model.user.University
import com.example.studentfood.domain.model.user.User
import com.example.studentfood.domain.repository.common.UniversityRepository
import com.example.studentfood.domain.repository.community.PostRepository
import com.example.studentfood.domain.repository.user.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.asFlow
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.math.max

@HiltViewModel
class UniversityGroupViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val universityRepository: UniversityRepository,
    private val postRepository: PostRepository
) : ViewModel() {

    private val hasUniversityLiveData = MutableLiveData<Boolean?>(false)
    private val currentUserLiveData = MutableLiveData<User?>()
    private val universityLiveData = MutableLiveData<University?>()
    private val postsLiveData = MutableLiveData<MutableList<Post>?>(ArrayList())
    private val memberCountLiveData = MutableLiveData<Int?>(1)
    private val postCountLiveData = MutableLiveData<Int?>(0)
    private val isLoadingLiveData = MutableLiveData<Boolean?>(false)
    private val errorMessageLiveData = MutableLiveData<String?>()
    private val actionMessageLiveData = MutableLiveData<String?>()

    init {
        loadUniversityGroup()
        observeCurrentUserChanges()
    }

    private fun observeCurrentUserChanges() {
        val userId = userRepository.getCurrentUserId()
        if (userId != null && !userId.trim { it <= ' ' }.isEmpty()) {
            viewModelScope.launch {
                try {
                    userRepository.observeUser(userId)
                        .asFlow()
                        .flowOn(Dispatchers.IO)
                        .collect { updatedUser ->
                            if (updatedUser != null) {
                                currentUserLiveData.setValue(updatedUser)
                            }
                        }
                } catch (e: CancellationException) {
                    throw e
                } catch (throwable: Exception) {
                    Log.w(TAG, "Lỗi observe user: " + throwable.message)
                }
            }
        }
    }

    fun getHasUniversityLiveData(): LiveData<Boolean?> {
        return hasUniversityLiveData
    }

    fun getCurrentUserLiveData(): LiveData<User?> {
        return currentUserLiveData
    }

    fun getUniversityLiveData(): LiveData<University?> {
        return universityLiveData
    }

    fun getPostsLiveData(): LiveData<MutableList<Post>?> {
        return postsLiveData
    }

    fun getMemberCountLiveData(): LiveData<Int?> {
        return memberCountLiveData
    }

    fun getPostCountLiveData(): LiveData<Int?> {
        return postCountLiveData
    }

    fun getIsLoadingLiveData(): LiveData<Boolean?> {
        return isLoadingLiveData
    }

    fun getErrorMessageLiveData(): LiveData<String?> {
        return errorMessageLiveData
    }

    fun getActionMessageLiveData(): LiveData<String?> {
        return actionMessageLiveData
    }

    fun clearMessages() {
        errorMessageLiveData.setValue(null)
        actionMessageLiveData.setValue(null)
    }

    fun loadUniversityGroup() {
        isLoadingLiveData.setValue(true)
        val user = userRepository.getCurrentUser()
        currentUserLiveData.setValue(user)

        if (user == null || user.userId == null || user.userId!!.trim { it <= ' ' }.isEmpty()) {
            hasUniversityLiveData.setValue(false)
            isLoadingLiveData.setValue(false)
            return
        }

        val uniId = user.getUniversityId()
        if (uniId != null && !uniId.trim { it <= ' ' }.isEmpty()) {
            bindUniversity(user, uniId)
        } else {
            // Thử kéo profile mới nhất từ Firestore về trong trường hợp chưa có trong cache
            viewModelScope.launch {
                try {
                    val updatedUser = withContext(Dispatchers.IO) {
                        userRepository.fetchAndCacheUserProfile(user.userId).await()
                    }
                    currentUserLiveData.setValue(updatedUser)
                    if (updatedUser != null && updatedUser.getUniversityId() != null && !updatedUser.getUniversityId()!!
                            .trim { it <= ' ' }.isEmpty()
                    ) {
                        bindUniversity(updatedUser, updatedUser.getUniversityId())
                    } else {
                        hasUniversityLiveData.setValue(false)
                        isLoadingLiveData.setValue(false)
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (error: Exception) {
                    Log.e(TAG, "Lỗi fetch user profile: ", error)
                    hasUniversityLiveData.setValue(false)
                    isLoadingLiveData.setValue(false)
                }
            }
        }
    }

    private fun bindUniversity(user: User, universityId: String?) {
        hasUniversityLiveData.setValue(true)

        // 1. Tải thông tin chi tiết trường đại học
        viewModelScope.launch {
            try {
                val university = withContext(Dispatchers.IO) {
                    universityRepository.getUniversityById(universityId).await()
                }
                universityLiveData.setValue(university)
            } catch (e: CancellationException) {
                throw e
            } catch (error: Exception) {
                Log.w(
                    TAG,
                    "Không tải được university model chi tiết, tạo model dự phòng: " + error.message
                )
                val fallback = University()
                fallback.id = universityId
                fallback.name =
                    if (user.universityName != null) user.universityName else "Trường của bạn"
                fallback.shortName =
                    if (user.universityShortName != null) user.universityShortName else ""
                universityLiveData.setValue(fallback)
            }
        }

        // 2. Đếm số lượng sinh viên cùng trường trên Firestore
        countUniversityMembers(universityId)

        // 3. Tải danh sách bài viết thuộc nhóm trường
        loadUniversityPosts(universityId)
    }

    fun countUniversityMembers(universityId: String?) {
        if (universityId == null || universityId.isEmpty()) return
        viewModelScope.launch {
            try {
                val count = withContext(Dispatchers.IO) {
                    userRepository.countUsersByUniversity(universityId).await()
                }
                memberCountLiveData.setValue(max(count!!, 1))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Lỗi đếm số lượng sinh viên trường: " + e.message)
                memberCountLiveData.setValue(1)
            }
        }
    }

    fun loadUniversityPosts() {
        val user = currentUserLiveData.getValue()
        if (user != null && user.getUniversityId() != null && !user.getUniversityId()!!
                .trim { it <= ' ' }.isEmpty()
        ) {
            loadUniversityPosts(user.getUniversityId())
        } else {
            isLoadingLiveData.setValue(false)
        }
    }

    private fun loadUniversityPosts(universityId: String?) {
        isLoadingLiveData.setValue(true)
        viewModelScope.launch {
            try {
                val posts = withContext(Dispatchers.IO) {
                    postRepository.getPostsByUniversity(universityId, 50, 0).await()
                }
                val nonNullPosts = posts?.filterNotNull()?.toMutableList() ?: ArrayList()
                postsLiveData.setValue(nonNullPosts)
                postCountLiveData.setValue(nonNullPosts.size)
                isLoadingLiveData.setValue(false)
            } catch (e: CancellationException) {
                throw e
            } catch (error: Exception) {
                Log.e(TAG, "Lỗi tải bài viết nhóm trường", error)
                errorMessageLiveData.setValue("Không thể tải bài viết nhóm trường")
                isLoadingLiveData.setValue(false)
            }
        }
    }

    fun toggleLikePost(postId: String?) {
        val user = currentUserLiveData.getValue()
        if (user == null || user.userId == null) {
            errorMessageLiveData.setValue("Bạn cần đăng nhập để thích bài viết")
            return
        }

        // Cập nhật optimistic trên UI
        val currentList = postsLiveData.getValue()
        if (currentList != null) {
            for (p in currentList) {
                if (postId != null && postId == p.postId) {
                    p.toggleLike()
                    break
                }
            }
            postsLiveData.setValue(ArrayList(currentList))
        }

        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    postRepository.toggleLike(postId, user.userId).await()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (error: Exception) {
                Log.e(TAG, "Lỗi thích bài viết: ", error)
                loadUniversityPosts()
            }
        }
    }

    fun toggleSavePost(post: Post?) {
        if (post == null) return
        val user = currentUserLiveData.getValue()
        if (user == null || user.userId == null) {
            errorMessageLiveData.setValue("Bạn cần đăng nhập để lưu bài viết")
            return
        }

        val willSave = !post.isSaved
        post.isSaved = willSave
        actionMessageLiveData.setValue(if (willSave) "Đã lưu bài viết vào bộ sưu tập" else "Đã bỏ lưu bài viết")

        val currentList = postsLiveData.getValue()
        if (currentList != null) {
            postsLiveData.setValue(ArrayList(currentList))
        }

        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    if (willSave) {
                        postRepository.savePost(user.userId, post.postId).await()
                    } else {
                        postRepository.unsavePost(user.userId, post.postId).await()
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (error: Exception) {
                Log.e(TAG, "Lỗi lưu bài viết: ", error)
            }
        }
    }

    fun sharePost(postId: String?, newCount: Int) {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    postRepository.updateShareCount(postId, newCount).await()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (error: Exception) {
                Log.e(TAG, "Lỗi share post: ", error)
            }
        }
    }

    companion object {
        private const val TAG = "UniversityGroupVM"
    }
}
