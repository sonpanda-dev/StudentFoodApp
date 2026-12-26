package com.example.studentfood.feature.place.place_detail.review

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
import com.example.studentfood.data.remote.datasource.ReviewRemoteDataSource
import com.example.studentfood.domain.model.community.Comment
import com.example.studentfood.domain.model.place.Review
import com.example.studentfood.domain.model.user.User
import com.example.studentfood.domain.repository.user.UserRepository
import com.example.studentfood.feature.community.comment.CommentSheetContent
import com.example.studentfood.feature.community.comment.CommentViewModel
import com.example.studentfood.core.ui.theme.StudentTheme
import dagger.hilt.android.AndroidEntryPoint
import io.reactivex.rxjava3.disposables.CompositeDisposable
import io.reactivex.rxjava3.schedulers.Schedulers
import javax.inject.Inject

/**
 * BottomSheet bình luận cho Reviews (giữ nguyên `newInstance(review)` cho `HomeFragment`, `ReviewFragment`...),
 * phần giao diện đã chuyển hoàn toàn sang Compose bằng cách tái sử dụng [CommentSheetContent].
 */
@AndroidEntryPoint
class ReviewCommentBottomSheet : BaseBottomSheet() {

    private val commentViewModel: CommentViewModel by viewModels()

    @JvmField
    @Inject
    var userRepository: UserRepository? = null

    @JvmField
    @Inject
    var reviewRemoteDataSource: ReviewRemoteDataSource? = null

    private val disposables = CompositeDisposable()
    private var currentReviewId: String? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        currentReviewId = arguments?.getString(ARG_REVIEW_ID, "") ?: ""

        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                StudentTheme {
                    val commentsRaw by remember(commentViewModel) {
                        commentViewModel.getCommentsLiveData().asFlow()
                    }.collectAsState(initial = emptyList())
                    val isLoading by remember(commentViewModel) {
                        commentViewModel.getIsLoadingLiveData().asFlow()
                    }.collectAsState(initial = false)
                    val isSending by remember(commentViewModel) {
                        commentViewModel.getIsSendingLiveData().asFlow()
                    }.collectAsState(initial = false)
                    val commentSent by remember(commentViewModel) {
                        commentViewModel.getCommentSentLiveData().asFlow()
                    }.collectAsState(initial = false)
                    val errorMsg by remember(commentViewModel) {
                        commentViewModel.getErrorMessageLiveData().asFlow()
                    }.collectAsState(initial = null)

                    var inputText by remember { mutableStateOf("") }
                    var replyingTo by remember { mutableStateOf<Comment?>(null) }
                    val comments = remember(commentsRaw) { commentsRaw?.filterNotNull().orEmpty() }
                    val currentUser = remember { userRepository?.getCurrentUser() }

                    LaunchedEffect(currentReviewId) {
                        val revId = currentReviewId
                        if (!revId.isNullOrBlank()) {
                            commentViewModel.loadCommentsByTarget(revId, Comment.TargetType.REVIEW)
                        }
                    }

                    LaunchedEffect(commentSent) {
                        if (commentSent == true) {
                            inputText = ""
                            replyingTo = null
                            commentViewModel.consumeCommentSent()
                        }
                    }

                    LaunchedEffect(errorMsg) {
                        if (!errorMsg.isNullOrBlank()) {
                            Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_SHORT).show()
                            commentViewModel.clearErrorMessage()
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
                        onReplyClick = { target ->
                            if (target.getDepth() >= Comment.MAX_COMMENT_LEVELS - 1) {
                                Toast.makeText(
                                    requireContext(),
                                    "Chỉ hỗ trợ tối đa 3 cấp bình luận",
                                    Toast.LENGTH_SHORT
                                ).show()
                            } else {
                                replyingTo = target
                            }
                        },
                        onLikeClick = { commentViewModel.toggleLike(it) },
                        onSendClick = {
                            val text = inputText.trim()
                            val revId = currentReviewId
                            if (text.isEmpty() || revId.isNullOrBlank()) return@CommentSheetContent

                            if (replyingTo != null &&
                                replyingTo!!.getDepth() >= Comment.MAX_COMMENT_LEVELS - 1
                            ) {
                                Toast.makeText(
                                    requireContext(),
                                    "Chỉ hỗ trợ tối đa 3 cấp bình luận",
                                    Toast.LENGTH_SHORT
                                ).show()
                                return@CommentSheetContent
                            }

                            val user = userRepository?.getCurrentUser()
                            val isOwner = user != null && user.role == User.Role.OWNER
                            val now = System.currentTimeMillis()
                            val wasReplying = replyingTo != null

                            val newComment = Comment().apply {
                                setCommentId("CMT_$now")
                                setTargetId(revId)
                                setTargetType(Comment.TargetType.REVIEW.name)
                                userId = user?.userId.orEmpty()
                                content = text
                                setTimestamp(now)
                                userName = user?.fullName?.takeIf { it.isNotBlank() } ?: "Bạn"
                                userAvatar = user?.avatarUrl.orEmpty()
                                replyingTo?.let { parent ->
                                    setParentCommentId(parent.getCommentId())
                                    setReplyToUserId(parent.userName)
                                    setReplyToUserName(parent.userName)
                                }
                            }

                            commentViewModel.addComment(newComment)

                            if (isOwner && reviewRemoteDataSource != null) {
                                disposables.add(
                                    reviewRemoteDataSource!!.replyReview(revId, text)
                                        .subscribeOn(Schedulers.io())
                                        .subscribe({}, {})
                                )
                            }

                            // Notify parent fragment & InteractionSyncManager
                            val res = Bundle().apply {
                                putString("review_id", revId)
                                if (isOwner) {
                                    putString("owner_reply", text)
                                }
                            }
                            parentFragmentManager.setFragmentResult("KEY_REVIEW_COMMENT_ADDED", res)
                            InteractionSyncManager.getInstance()
                                .emitReviewComment(revId, comments.size + 1)

                            inputText = ""
                            replyingTo = null
                            Toast.makeText(
                                requireContext(),
                                if (wasReplying) "Đã phản hồi!" else "Đã bình luận!",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    )
                }
            }
        }
    }

    override fun onDestroyView() {
        disposables.clear()
        super.onDestroyView()
    }

    companion object {
        private const val ARG_REVIEW_ID = "review_id"
        private const val ARG_REVIEW_USER = "review_user"

        @JvmStatic
        fun newInstance(review: Review): ReviewCommentBottomSheet {
            return ReviewCommentBottomSheet().apply {
                arguments = Bundle().apply {
                    putString(ARG_REVIEW_ID, review.getReviewId())
                    putString(ARG_REVIEW_USER, review.authorName)
                }
            }
        }
    }
}
