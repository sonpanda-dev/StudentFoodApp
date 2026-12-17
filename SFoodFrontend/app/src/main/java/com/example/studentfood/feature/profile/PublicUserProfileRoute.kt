package com.example.studentfood.feature.profile

import android.content.Intent
import android.widget.Toast
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.asFlow
import com.example.studentfood.domain.model.community.Post
import com.example.studentfood.domain.model.user.FriendStatus
import com.example.studentfood.domain.model.user.User
import com.example.studentfood.feature.admin.users.UserActivityStatus
import com.example.studentfood.feature.community.common.PostCardModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PublicUserProfileRoute(
    viewModel: PublicProfileSocialViewModel,
    userId: String?,
    reviewCount: Int,
    onNavigateBack: () -> Unit,
    onNavigateToChat: (userId: String, userName: String) -> Unit,
    onOpenCommentSheet: (Post) -> Unit,
    onOpenImageFull: (String) -> Unit,
    onOpenVideoPlayer: (String) -> Unit
) {
    val context = LocalContext.current

    LaunchedEffect(userId) {
        if (!userId.isNullOrBlank()) {
            viewModel.init(userId)
        }
    }

    val profileUser by remember(viewModel) { viewModel.getProfileUser().asFlow() }
        .collectAsState(initial = viewModel.getProfileUser().value)
    val mode by remember(viewModel) { viewModel.getMode().asFlow() }
        .collectAsState(initial = PublicProfileSocialViewModel.Mode.UNKNOWN)
    val friendStatus by remember(viewModel) { viewModel.getFriendStatus().asFlow() }
        .collectAsState(initial = FriendStatus.NONE)
    val postsRaw by remember(viewModel) { viewModel.getPosts().asFlow() }
        .collectAsState(initial = emptyList())
    val postsLoading by remember(viewModel) { viewModel.getPostsLoading().asFlow() }
        .collectAsState(initial = false)
    val toastMsg by remember(viewModel) { viewModel.getToastMessage().asFlow() }
        .collectAsState(initial = null)
    val errorMsg by remember(viewModel) { viewModel.getError().asFlow() }
        .collectAsState(initial = null)

    var showRemoveFriendConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(toastMsg) {
        if (!toastMsg.isNullOrBlank()) {
            Toast.makeText(context, toastMsg, Toast.LENGTH_SHORT).show()
            viewModel.clearMessages()
        }
    }
    LaunchedEffect(errorMsg) {
        if (!errorMsg.isNullOrBlank()) {
            Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
            viewModel.clearMessages()
        }
    }

    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }

    val postModels = remember(postsRaw) {
        postsRaw?.filterNotNull()?.map { PostCardModel(it) }.orEmpty()
    }

    val activityStatus = remember(profileUser?.lastAccessAt) {
        UserActivityStatus.from(profileUser?.lastAccessAt ?: 0L)
    }

    val roleLabel = when (profileUser?.role) {
        User.Role.ADMIN -> "Quản trị viên"
        User.Role.OWNER -> "Chủ quán"
        else -> "Sinh viên"
    }

    val joinedText = remember(profileUser?.createdAt) {
        val ts = profileUser?.createdAt ?: 0L
        if (ts > 0L) dateFormat.format(Date(ts)) else "Chưa cập nhật"
    }

    val uiState = PublicUserProfileUiState(
        fullName = profileUser?.fullName?.takeIf { it.isNotBlank() }
            ?: profileUser?.username?.takeIf { it.isNotBlank() }
            ?: "Người dùng",
        username = profileUser?.username.orEmpty(),
        avatarUrl = profileUser?.avatarUrl,
        roleLabel = roleLabel,
        bio = profileUser?.bio,
        email = profileUser?.email.orEmpty(),
        reviewCount = reviewCount,
        joinedAtText = joinedText,
        lastAccessText = activityStatus.label,
        activityType = activityStatus.type,
        mode = mode ?: PublicProfileSocialViewModel.Mode.UNKNOWN,
        friendStatus = friendStatus ?: FriendStatus.NONE,
        posts = postModels,
        isPostsLoading = postsLoading == true
    )

    PublicUserProfileScreen(
        uiState = uiState,
        onBackClick = onNavigateBack,
        onSendMessageClick = {
            val targetId = profileUser?.userId ?: userId ?: return@PublicUserProfileScreen
            onNavigateToChat(targetId, uiState.fullName)
        },
        onFriendActionClick = {
            when (uiState.friendStatus) {
                FriendStatus.NONE -> viewModel.sendRequest()
                FriendStatus.REQUEST_RECEIVED -> viewModel.acceptRequest()
                FriendStatus.REQUEST_SENT, FriendStatus.FRIENDS -> {
                    showRemoveFriendConfirm = true
                }
            }
        },
        onPostCommentClick = { model -> onOpenCommentSheet(model.post) },
        onPostShareClick = { model ->
            val post = model.post
            val text = buildString {
                if (!post.displayTitle.isNullOrBlank()) append(post.displayTitle).append("\n")
                if (!post.content.isNullOrBlank()) append(post.content)
            }.ifBlank { "Bài viết từ ${uiState.fullName}" }
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            context.startActivity(Intent.createChooser(intent, "Chia sẻ bài viết"))
        },
        onPostImageClick = onOpenImageFull,
        onPostVideoClick = onOpenVideoPlayer
    )

    if (showRemoveFriendConfirm) {
        val isFriends = uiState.friendStatus == FriendStatus.FRIENDS
        AlertDialog(
            onDismissRequest = { showRemoveFriendConfirm = false },
            title = { Text(if (isFriends) "Hủy kết bạn?" else "Hủy lời mời kết bạn?") },
            text = {
                Text(
                    if (isFriends) {
                        "Bạn có chắc chắn muốn hủy kết bạn với ${uiState.fullName} không?"
                    } else {
                        "Bạn muốn thu hồi lời mời kết bạn đã gửi tới ${uiState.fullName}?"
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRemoveFriendConfirm = false
                        viewModel.removeRelation()
                    }
                ) {
                    Text(if (isFriends) "Hủy kết bạn" else "Thu hồi")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRemoveFriendConfirm = false }) {
                    Text("Đóng")
                }
            }
        )
    }
}
