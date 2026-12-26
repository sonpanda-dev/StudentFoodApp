package com.example.studentfood.feature.community.comment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.viewModels
import androidx.lifecycle.asFlow
import com.example.studentfood.core.base.BaseBottomSheet
import com.example.studentfood.core.common.InteractionSyncManager
import com.example.studentfood.domain.model.community.Comment
import com.example.studentfood.domain.model.community.Post
import com.example.studentfood.domain.repository.user.UserRepository
import com.example.studentfood.core.ui.theme.StudentTheme
import dagger.hilt.android.AndroidEntryPoint
import java.util.UUID
import javax.inject.Inject

/**
 * BottomSheet bình luận cho bài viết (giữ nguyên `newInstance(post)` cho các màn hình
 * `HomeFragment`, `SavedFragment`, `Community`), phần giao diện đã chuyển hoàn toàn sang Compose.
 */
@AndroidEntryPoint
class CommentBottomSheet : BaseBottomSheet() {

    private val viewModel: CommentViewModel by viewModels()

    @JvmField
    @Inject
    var userRepository: UserRepository? = null

    private var currentPostId: String? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        currentPostId = arguments?.getString("post_id")

        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                StudentTheme {
                    val commentsRaw by remember(viewModel) {
                        viewModel.getCommentsLiveData().asFlow()
                    }.collectAsState(initial = emptyList())
                    val isLoading by remember(viewModel) {
                        viewModel.getIsLoadingLiveData().asFlow()
                    }.collectAsState(initial = false)
                    val isSending by remember(viewModel) {
                        viewModel.getIsSendingLiveData().asFlow()
                    }.collectAsState(initial = false)
                    val commentSent by remember(viewModel) {
                        viewModel.getCommentSentLiveData().asFlow()
                    }.collectAsState(initial = false)
                    val errorMsg by remember(viewModel) {
                        viewModel.getErrorMessageLiveData().asFlow()
                    }.collectAsState(initial = null)

                    var inputText by remember { mutableStateOf("") }
                    var replyingTo by remember { mutableStateOf<Comment?>(null) }
                    val comments = remember(commentsRaw) { commentsRaw?.filterNotNull().orEmpty() }
                    val currentUser = remember { userRepository?.getCurrentUser() }

                    LaunchedEffect(currentPostId) {
                        val postId = currentPostId
                        if (!postId.isNullOrBlank()) {
                            viewModel.loadCommentsByTarget(postId, Comment.TargetType.POST)
                        }
                    }

                    LaunchedEffect(commentSent) {
                        if (commentSent == true) {
                            inputText = ""
                            replyingTo = null
                            currentPostId?.let { postId ->
                                InteractionSyncManager.getInstance()
                                    .emitPostComment(postId, comments.size + 1)
                            }
                            viewModel.consumeCommentSent()
                        }
                    }

                    LaunchedEffect(errorMsg) {
                        if (!errorMsg.isNullOrBlank()) {
                            Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_SHORT).show()
                            viewModel.clearErrorMessage()
                        }
                    }

                    CommentSheetContent(
                        comments = comments,
                        isLoading = isLoading == true,
                        isSending = isSending == true,
                        currentUserAvatar = currentUser?.avatarUrl,
                        inputText = inputText,
                        replyingTo = replyingTo,
                        onInputChange = { inputText = it },
                        onCancelReply = { replyingTo = null },
                        onReplyClick = { replyingTo = it },
                        onLikeClick = { viewModel.toggleLike(it) },
                        onSendClick = {
                            val text = inputText.trim()
                            val postId = currentPostId
                            if (text.isEmpty() || postId.isNullOrBlank()) return@CommentSheetContent

                            val user = userRepository?.getCurrentUser()
                            val uid = user?.userId ?: userRepository?.getCurrentUserId()
                            if (uid.isNullOrBlank()) {
                                Toast.makeText(
                                    requireContext(),
                                    "Vui lòng đăng nhập để bình luận",
                                    Toast.LENGTH_SHORT
                                ).show()
                                return@CommentSheetContent
                            }

                            val newComment = Comment().apply {
                                id = "CMT_${UUID.randomUUID()}"
                                setTargetId(postId)
                                setTargetType(Comment.TargetType.POST.name)
                                userId = uid
                                userName = user?.fullName?.takeIf { it.isNotBlank() } ?: "Người dùng"
                                userAvatar = user?.avatarUrl
                                content = text
                                createdAt = System.currentTimeMillis()
                                replyingTo?.let { parent ->
                                    setParentCommentId(parent.getCommentId())
                                    setReplyToUserId(parent.userId)
                                    setReplyToUserName(parent.userName)
                                }
                            }
                            viewModel.addComment(newComment)
                        }
                    )
                }
            }
        }
    }

    companion object {
        @JvmStatic
        fun newInstance(post: Post): CommentBottomSheet {
            return CommentBottomSheet().apply {
                arguments = Bundle().apply {
                    putString("post_id", post.postId)
                    putString("post_user", post.userName)
                    putInt("comment_count", post.commentCount)
                }
            }
        }
    }
}
