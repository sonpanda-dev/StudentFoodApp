package com.example.studentfood.feature.admin.community

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.studentfood.domain.model.community.Post
import com.example.studentfood.feature.admin.common.AdminConfirmDialog
import com.example.studentfood.feature.admin.common.AdminReasonDialog

private val HIDE_CONTENT_REASONS = listOf(
    "Spam hoặc quảng cáo trái phép",
    "Ngôn từ không phù hợp / xúc phạm",
    "Nội dung sai sự thật hoặc gây hiểu nhầm",
    "Không liên quan đến ẩm thực sinh viên"
)

private val SQUAD_SUSPEND_REASONS = listOf(
    "Hoạt động spam hoặc quảng cáo sai quy định",
    "Nội dung thảo luận vi phạm tiêu chuẩn cộng đồng",
    "Nhóm không còn hoạt động / trùng lặp"
)

private val REPORT_REJECT_REASONS = listOf(
    "Nội dung không vi phạm tiêu chuẩn cộng đồng",
    "Không đủ bằng chứng xác thực vi phạm",
    "Báo cáo trùng lặp với yêu cầu đã xử lý"
)

private data class CommunityReportResolutionOption(
    val code: String,
    val label: String,
    val hint: String
)

private val COMMUNITY_RESOLUTION_OPTIONS = listOf(
    CommunityReportResolutionOption(
        code = "CONTENT_HIDDEN",
        label = "Ẩn nội dung vi phạm",
        hint = "Tự động ẩn bài viết / bình luận / đánh giá bị báo cáo"
    ),
    CommunityReportResolutionOption(
        code = "USER_WARNED",
        label = "Cảnh cáo người đăng",
        hint = "Giữ nội dung và ghi nhận cảnh cáo tài khoản vi phạm"
    ),
    CommunityReportResolutionOption(
        code = "INFO_IGNORED",
        label = "Ghi nhận đã xử lý",
        hint = "Đóng báo cáo kèm ghi chú kiểm duyệt"
    )
)

@Composable
fun AdminCommunityRoute(
    viewModel: AdminCommunityViewModel,
    onPendingReportsChanged: (Int) -> Unit = {},
    onOpenUserProfile: (userId: String) -> Unit,
    onOpenPlaceDetail: (placeId: String) -> Unit,
    onOpenImageFull: (imageUrl: String) -> Unit,
    onOpenVideoPlayer: (videoUrl: String) -> Unit,
    onOpenPostComment: (Post) -> Unit,
    onOpenSquadDetail: (squadId: String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val uiState by viewModel.uiState.collectAsState()

    var hidingPost by remember { mutableStateOf<AdminCommunityPostItem?>(null) }
    var restoringPost by remember { mutableStateOf<AdminCommunityPostItem?>(null) }
    var deletingPost by remember { mutableStateOf<AdminCommunityPostItem?>(null) }

    var hidingComment by remember { mutableStateOf<AdminCommunityCommentItem?>(null) }
    var restoringComment by remember { mutableStateOf<AdminCommunityCommentItem?>(null) }

    var suspendingSquad by remember { mutableStateOf<AdminCommunitySquadItem?>(null) }
    var activatingSquad by remember { mutableStateOf<AdminCommunitySquadItem?>(null) }

    var deletingBuddy by remember { mutableStateOf<AdminCommunityFoodBuddyItem?>(null) }

    var resolvingReport by remember { mutableStateOf<AdminCommunityReportItem?>(null) }
    var rejectingReport by remember { mutableStateOf<AdminCommunityReportItem?>(null) }

    LaunchedEffect(uiState.overview.pendingCommunityReports) {
        onPendingReportsChanged(uiState.overview.pendingCommunityReports)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadOverview()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(uiState.toastMessage) {
        val msg = uiState.toastMessage
        if (!msg.isNullOrBlank()) {
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.consumeToast()
        }
    }

    AdminCommunityScreen(
        uiState = uiState,
        onRefreshAll = { viewModel.refreshAll(isRefresh = true) },
        onSelectTab = viewModel::selectTab,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onSelectPostStatus = viewModel::selectPostStatusFilter,
        onSelectPostMedia = viewModel::selectPostMediaFilter,
        onSelectCommentStatus = viewModel::selectCommentStatusFilter,
        onSelectCommentTarget = viewModel::selectCommentTargetFilter,
        onSelectSquadStatus = viewModel::selectSquadStatusFilter,
        onSelectBuddyStatus = viewModel::selectBuddyStatusFilter,
        onSelectReportStatus = viewModel::selectReportStatusFilter,
        onSelectReportTarget = viewModel::selectReportTargetFilter,
        onOpenUserProfile = onOpenUserProfile,
        onOpenPlaceDetail = onOpenPlaceDetail,
        onOpenImageFull = onOpenImageFull,
        onOpenVideoPlayer = onOpenVideoPlayer,
        onOpenPostComments = { post ->
            val domainPost = Post().apply {
                postId = post.postId
                userId = post.userId
                userName = post.authorName
                userAvatar = post.authorAvatar
                content = post.content
                commentCount = post.commentCount
            }
            onOpenPostComment(domainPost)
        },
        onHidePost = { hidingPost = it },
        onRestorePost = { restoringPost = it },
        onDeletePost = { deletingPost = it },
        onHideComment = { hidingComment = it },
        onRestoreComment = { restoringComment = it },
        onOpenSquadDetail = { onOpenSquadDetail(it.squadId) },
        onSuspendSquad = { suspendingSquad = it },
        onActivateSquad = { activatingSquad = it },
        onCloseBuddy = { buddy ->
            viewModel.updateFoodBuddyStatus(buddy, "EXPIRED", "Đóng tin bởi quản trị viên")
        },
        onReopenBuddy = { buddy ->
            viewModel.updateFoodBuddyStatus(buddy, "FINDING", "Mở lại bởi quản trị viên")
        },
        onDeleteBuddy = { deletingBuddy = it },
        onResolveReport = { resolvingReport = it },
        onRejectReport = { rejectingReport = it }
    )

    // Dialogs
    hidingPost?.let { post ->
        AdminReasonDialog(
            title = "Ẩn bài viết vi phạm",
            message = "Bài viết của \"${post.authorName}\" sẽ bị ẩn khỏi bảng tin cộng đồng và gửi thông báo tới tác giả.",
            placeholder = "Nhập lý do ẩn bài viết...",
            confirmText = "Ẩn bài viết",
            quickReasons = HIDE_CONTENT_REASONS,
            onConfirm = { reason ->
                hidingPost = null
                viewModel.togglePostVisibility(post, active = false, reason = reason)
            },
            onDismiss = { hidingPost = null }
        )
    }

    restoringPost?.let { post ->
        AdminConfirmDialog(
            title = "Khôi phục bài viết",
            message = "Hiển thị lại bài viết của \"${post.authorName}\" trên bảng tin cộng đồng?",
            confirmText = "Khôi phục",
            onConfirm = {
                restoringPost = null
                viewModel.togglePostVisibility(post, active = true)
            },
            onDismiss = { restoringPost = null }
        )
    }

    deletingPost?.let { post ->
        AdminConfirmDialog(
            title = "Xóa vĩnh viễn bài viết",
            message = "Thao tác này sẽ xóa hoàn toàn bài viết của \"${post.authorName}\" cùng toàn bộ bình luận liên quan và không thể hoàn tác.",
            confirmText = "Xóa vĩnh viễn",
            isDestructive = true,
            onConfirm = {
                deletingPost = null
                viewModel.deletePostPermanently(post)
            },
            onDismiss = { deletingPost = null }
        )
    }

    hidingComment?.let { comment ->
        AdminReasonDialog(
            title = "Ẩn bình luận vi phạm",
            message = "Bình luận của \"${comment.authorName}\" sẽ bị ẩn khỏi hệ thống và gửi thông báo tới tác giả.",
            placeholder = "Nhập lý do ẩn bình luận...",
            confirmText = "Ẩn bình luận",
            quickReasons = HIDE_CONTENT_REASONS,
            onConfirm = { reason ->
                hidingComment = null
                viewModel.toggleCommentVisibility(comment, deleted = true, reason = reason)
            },
            onDismiss = { hidingComment = null }
        )
    }

    restoringComment?.let { comment ->
        AdminConfirmDialog(
            title = "Khôi phục bình luận",
            message = "Hiển thị lại bình luận của \"${comment.authorName}\"?",
            confirmText = "Khôi phục",
            onConfirm = {
                restoringComment = null
                viewModel.toggleCommentVisibility(comment, deleted = false)
            },
            onDismiss = { restoringComment = null }
        )
    }

    suspendingSquad?.let { squad ->
        AdminReasonDialog(
            title = "Tạm khóa hội nhóm",
            message = "Hội nhóm \"${squad.name}\" (${squad.memberCount} thành viên) sẽ bị ẩn khỏi danh sách cộng đồng.",
            placeholder = "Nhập lý do tạm khóa hội nhóm...",
            confirmText = "Tạm khóa",
            quickReasons = SQUAD_SUSPEND_REASONS,
            onConfirm = { reason ->
                suspendingSquad = null
                viewModel.toggleSquadStatus(squad, active = false, reason = reason)
            },
            onDismiss = { suspendingSquad = null }
        )
    }

    activatingSquad?.let { squad ->
        AdminConfirmDialog(
            title = "Kích hoạt lại hội nhóm",
            message = "Cho phép hội nhóm \"${squad.name}\" hoạt động trở lại trên cộng đồng?",
            confirmText = "Kích hoạt",
            onConfirm = {
                activatingSquad = null
                viewModel.toggleSquadStatus(squad, active = true)
            },
            onDismiss = { activatingSquad = null }
        )
    }

    deletingBuddy?.let { buddy ->
        AdminConfirmDialog(
            title = "Xóa tin tìm bạn ăn",
            message = "Xóa vĩnh viễn tin tìm bạn ăn của \"${buddy.authorName}\"?",
            confirmText = "Xóa tin",
            isDestructive = true,
            onConfirm = {
                deletingBuddy = null
                viewModel.deleteFoodBuddy(buddy)
            },
            onDismiss = { deletingBuddy = null }
        )
    }

    resolvingReport?.let { report ->
        ResolveCommunityReportDialog(
            report = report,
            onConfirm = { actionCode, note ->
                resolvingReport = null
                viewModel.resolveCommunityReport(report, "RESOLVED", actionCode, note)
            },
            onDismiss = { resolvingReport = null }
        )
    }

    rejectingReport?.let { report ->
        AdminReasonDialog(
            title = "Bác bỏ báo cáo #${report.reportId}",
            message = "Nhập lý do bác bỏ báo cáo nội dung cộng đồng này:",
            placeholder = "Nhập lý do bác bỏ...",
            confirmText = "Bác bỏ",
            quickReasons = REPORT_REJECT_REASONS,
            onConfirm = { reason ->
                rejectingReport = null
                viewModel.resolveCommunityReport(report, "REJECTED", "INFO_IGNORED", reason)
            },
            onDismiss = { rejectingReport = null }
        )
    }
}

@Composable
private fun ResolveCommunityReportDialog(
    report: AdminCommunityReportItem,
    onConfirm: (actionCode: String, adminNote: String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedAction by remember { mutableStateOf(COMMUNITY_RESOLUTION_OPTIONS.first().code) }
    var note by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Xử lý báo cáo #${report.reportId}",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Chọn biện pháp kiểm duyệt:",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                )
                COMMUNITY_RESOLUTION_OPTIONS.forEach { opt ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { selectedAction = opt.code }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedAction == opt.code,
                            onClick = { selectedAction = opt.code }
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Column {
                            Text(
                                text = opt.label,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold)
                            )
                            Text(
                                text = opt.hint,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = note,
                    onValueChange = {
                        note = it
                        if (it.isNotBlank()) showError = false
                    },
                    placeholder = { Text("Nhập ghi chú kiểm duyệt...", style = MaterialTheme.typography.bodySmall) },
                    isError = showError,
                    supportingText = if (showError) {
                        { Text("Vui lòng nhập ghi chú xử lý") }
                    } else null,
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = note.trim()
                    if (trimmed.isEmpty()) {
                        showError = true
                    } else {
                        onConfirm(selectedAction, trimmed)
                    }
                },
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Xác nhận")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}
