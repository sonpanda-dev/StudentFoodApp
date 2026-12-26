package com.example.studentfood.feature.community.comment

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.domain.model.community.Comment
import com.example.studentfood.domain.repository.community.CommentRepository
import com.example.studentfood.domain.repository.user.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class MyCommentsViewModel @Inject constructor(
    private val commentRepository: CommentRepository,
    private val userRepository: UserRepository
) : ViewModel() {
    private var loadCommentsJob: Job? = null

    private val commentsLiveData = MutableLiveData<MutableList<Comment?>?>(ArrayList<Comment?>())
    private val isLoadingLiveData = MutableLiveData<Boolean?>(false)
    private val errorMessageLiveData = MutableLiveData<String?>()

    fun getCommentsLiveData(): LiveData<MutableList<Comment?>?> {
        return commentsLiveData
    }

    fun getIsLoadingLiveData(): LiveData<Boolean?> {
        return isLoadingLiveData
    }

    fun getErrorMessageLiveData(): LiveData<String?> {
        return errorMessageLiveData
    }

    fun loadMyComments() {
        val user = userRepository.getCurrentUser()
        val userId = if (user != null) user.userId else ""

        if (userId!!.isEmpty()) {
            commentsLiveData.setValue(ArrayList<Comment?>())
            return
        }

        isLoadingLiveData.setValue(true)

        loadCommentsJob?.cancel()
        loadCommentsJob = viewModelScope.launch {
            try {
                val comments = withContext(Dispatchers.IO) {
                    commentRepository.getByUser(userId, 100, 0).await()
                }
                isLoadingLiveData.setValue(false)
                commentsLiveData.setValue(comments?.let { ArrayList<Comment?>(it) })
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                isLoadingLiveData.setValue(false)
                errorMessageLiveData.setValue("Lỗi tải bình luận: " + e.message)
            }
        }
    }
}
