package com.example.studentfood.feature.community.comment

import android.text.TextUtils
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.data.repository.community.CommentRepositoryImpl
import com.example.studentfood.data.repository.community.PostRepositoryImpl
import com.example.studentfood.domain.model.common.Image
import com.example.studentfood.domain.model.common.Notification
import com.example.studentfood.domain.model.community.Comment
import com.example.studentfood.domain.model.community.Comment.TargetType.Companion.fromString
import com.example.studentfood.domain.repository.common.NotificationRepository
import com.example.studentfood.domain.repository.review.ReviewRepository
import com.example.studentfood.domain.repository.user.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class CommentViewModel @Inject constructor(
    private val commentRepository: CommentRepositoryImpl,
    private val postRepository: PostRepositoryImpl,
    private val reviewRepository: ReviewRepository,
    private val notificationRepository: NotificationRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val commentsLiveData = MutableLiveData<MutableList<Comment?>?>(ArrayList<Comment?>())
    private val topLevelCommentsLiveData =
        MutableLiveData<MutableList<Comment?>?>(ArrayList<Comment?>())
    private val isLoadingLiveData = MutableLiveData<Boolean?>(false)
    private val errorMessageLiveData = MutableLiveData<String?>()
    private val commentSentLiveData = MutableLiveData<Boolean?>(false)
    private val isSendingLiveData = MutableLiveData<Boolean?>(false)

    fun loadCommentsByTarget(targetId: String?, targetType: Comment.TargetType) {
        isLoadingLiveData.setValue(true)
        val typeStr = targetType.name

        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    val comments = commentRepository.getByTarget(targetId, typeStr).await()
                    val nonNullComments: MutableList<Comment?> = comments?.toMutableList() ?: ArrayList()
                    commentsLiveData.postValue(nonNullComments)
                    val rootComments: MutableList<Comment?> = ArrayList()
                    for (comment in nonNullComments) {
                        if (comment != null && comment.getParentCommentId().isNullOrEmpty()) {
                            rootComments.add(comment)
                        }
                    }
                    topLevelCommentsLiveData.postValue(rootComments)
                    if (targetType == Comment.TargetType.POST) {
                        postRepository.updateCommentCount(targetId, nonNullComments.size).await()
                    }
                }
                isLoadingLiveData.setValue(false)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Error loading comments", e)
                errorMessageLiveData.setValue("Lỗi tải bình luận")
                isLoadingLiveData.setValue(false)
            }
        }
    }

    fun addComment(comment: Comment) {
        isSendingLiveData.setValue(true)
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    commentRepository.insert(comment).await()
                }
                isSendingLiveData.setValue(false)
                commentSentLiveData.setValue(true)
                loadCommentsByTarget(
                    comment.getTargetId(),
                    fromString(comment.getTargetType())
                )
                notifyPostAuthorOnNewComment(comment)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Error adding comment", e)
                isSendingLiveData.setValue(false)
                errorMessageLiveData.setValue("Lỗi thêm bình luận")
            }
        }
    }

    fun updateComment(comment: Comment) {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    commentRepository.update(comment).await()
                }
                loadCommentsByTarget(
                    comment.getTargetId(),
                    fromString(comment.getTargetType())
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Error updating comment", e)
                errorMessageLiveData.setValue("Lỗi cập nhật bình luận")
            }
        }
    }

    fun deleteComment(commentId: String?) {
        viewModelScope.launch {
            try {
                val comment = withContext(Dispatchers.IO) {
                    val target = commentRepository.getById(commentId).await()
                    commentRepository.hardDelete(commentId).await()
                    target
                }
                loadCommentsByTarget(
                    comment!!.getTargetId(),
                    fromString(comment.getTargetType())
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Error deleting comment", e)
                errorMessageLiveData.setValue("Lỗi xóa bình luận")
            }
        }
    }

    fun toggleLike(comment: Comment?) {
        if (comment == null) return

        val currentUser = userRepository.getCurrentUser()
        if (currentUser == null || currentUser.userId == null || currentUser.userId!!.trim { it <= ' ' }
                .isEmpty()) {
            errorMessageLiveData.setValue("Bạn cần đăng nhập để thích bình luận")
            return
        }

        val userId = currentUser.userId
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    commentRepository.toggleLike(comment.getCommentId(), userId).await()
                }
                loadCommentsByTarget(
                    comment.getTargetId(), fromString(comment.getTargetType())
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Error toggling comment like", e)
                errorMessageLiveData.setValue("Không thể thích bình luận lúc này")
            }
        }
    }

    // Getters for LiveData
    fun getCommentsLiveData(): LiveData<MutableList<Comment?>?> {
        return commentsLiveData
    }

    fun getTopLevelCommentsLiveData(): LiveData<MutableList<Comment?>?> {
        return topLevelCommentsLiveData
    }

    fun getIsLoadingLiveData(): LiveData<Boolean?> {
        return isLoadingLiveData
    }

    fun getErrorMessageLiveData(): LiveData<String?> {
        return errorMessageLiveData
    }

    fun getCommentSentLiveData(): LiveData<Boolean?> {
        return commentSentLiveData
    }

    fun getIsSendingLiveData(): LiveData<Boolean?> {
        return isSendingLiveData
    }

    fun consumeCommentSent() {
        commentSentLiveData.setValue(false)
    }

    fun clearErrorMessage() {
        errorMessageLiveData.setValue(null)
    }

    private fun notifyPostAuthorOnNewComment(comment: Comment?) {
        if (comment == null || comment.getTargetId() == null) return
        val type = comment.getTargetType()
        val commenterName = if (!TextUtils.isEmpty(comment.userName))
            comment.userName
        else
            "Một người dùng"
        val rawSnippet = comment.content
        val snippet = if (rawSnippet != null && rawSnippet.length > 50) rawSnippet.substring(
            0,
            47
        ) + "..." else (if (rawSnippet != null) rawSnippet else "")

        if ("REVIEW".equals(type, ignoreCase = true)) {
            viewModelScope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        val review = reviewRepository.getById(comment.getTargetId()).await()
                        if (review != null && review.userId != null && (review.userId != comment.userId)) {
                            val noti = Notification(
                                UUID.randomUUID().toString(),
                                review.userId,
                                "Bình luận đánh giá 💬",
                                commenterName + " đã bình luận về bài đánh giá của bạn: \"" + snippet + "\"",
                                Notification.NotificationType.REVIEW
                            )
                            noti.setRefId(review.targetId)
                            noti.setRefType("PLACE")
                            noti.setActionType("OPEN_PLACE")
                            if (comment.userAvatar != null) {
                                val avatar = Image()
                                avatar.setImageValue(comment.userAvatar)
                                noti.setSenderAvatar(avatar)
                            }
                            notificationRepository.createNotification(noti).await()
                        }
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                }
            }
        } else {
            viewModelScope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        val post = postRepository.getPostById(comment.getTargetId()).await()
                        if (post != null && post.userId != null && (post.userId != comment.userId)) {
                            val noti = Notification(
                                UUID.randomUUID().toString(),
                                post.userId,
                                "Bình luận mới 💬",
                                commenterName + " đã bình luận về bài viết của bạn: \"" + snippet + "\"",
                                Notification.NotificationType.POST
                            )
                            noti.setRefId(post.postId)
                            noti.setRefType("POST")
                            noti.setActionType("OPEN_POST")
                            if (comment.userAvatar != null) {
                                val avatar = Image()
                                avatar.setImageValue(comment.userAvatar)
                                noti.setSenderAvatar(avatar)
                            }
                            notificationRepository.createNotification(noti).await()
                        }
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                }
            }
        }
    }

    companion object {
        private const val TAG = "CommentViewModel"
    }
}
