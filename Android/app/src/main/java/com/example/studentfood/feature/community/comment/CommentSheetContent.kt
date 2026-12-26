package com.example.studentfood.feature.community.comment

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.studentfood.R
import com.example.studentfood.domain.model.community.Comment
import com.example.studentfood.feature.community.common.formatRelativeTime
import com.example.studentfood.core.ui.theme.StudentTheme

/**
 * Giao diện Compose cho BottomSheet bình luận đa cấp (tối đa [Comment.MAX_COMMENT_LEVELS] tầng).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentSheetContent(
    comments: List<Comment>,
    isLoading: Boolean,
    isSending: Boolean,
    currentUserAvatar: String?,
    inputText: String,
    replyingTo: Comment?,
    onInputChange: (String) -> Unit,
    onCancelReply: () -> Unit,
    onReplyClick: (Comment) -> Unit,
    onLikeClick: (Comment) -> Unit,
    onSendClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = StudentTheme.dimens
    val flattened = remember(comments) {
        CommentThreadFormatter.flatten(comments.toMutableList()).filterNotNull()
    }
    var expandedParents by remember { mutableStateOf(setOf<String>()) }

    // Lọc các bình luận hiển thị theo trạng thái mở rộng trả lời
    val visibleComments = remember(flattened, expandedParents) {
        val visible = mutableListOf<Comment>()
        val hiddenParentIds = mutableSetOf<String>()
        for (c in flattened) {
            val depth = c.getDepth()
            val parentId = c.getParentCommentId()
            if (depth == 0) {
                visible.add(c)
                val id = c.getCommentId()
                if (id != null && !expandedParents.contains(id)) {
                    hiddenParentIds.add(id)
                }
            } else {
                if (parentId != null && hiddenParentIds.contains(parentId)) {
                    c.getCommentId()?.let { hiddenParentIds.add(it) }
                } else {
                    visible.add(c)
                    val id = c.getCommentId()
                    if (id != null && !expandedParents.contains(id)) {
                        hiddenParentIds.add(id)
                    }
                }
            }
        }
        visible
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .imePadding()
            .navigationBarsPadding()
    ) {
        // Drag handle
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .width(36.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )
        }

        // Tiêu đề
        Text(
            text = "Bình luận (${comments.size})",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = dimens.spacingS)
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

        // Danh sách bình luận
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 240.dp, max = 440.dp)
        ) {
            when {
                isLoading && comments.isEmpty() -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                visibleComments.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(dimens.spacing2xl),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChatBubbleOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(dimens.spacingS))
                        Text(
                            text = "Chưa có bình luận nào",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Hãy là người đầu tiên chia sẻ suy nghĩ của bạn!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            horizontal = dimens.spacingL,
                            vertical = dimens.spacingS
                        ),
                        verticalArrangement = Arrangement.spacedBy(dimens.spacingM)
                    ) {
                        items(
                            items = visibleComments,
                            key = { it.getCommentId() ?: it.hashCode() }
                        ) { comment ->
                            val id = comment.getCommentId()
                            val isExpanded = id != null && expandedParents.contains(id)
                            CommentRowItem(
                                comment = comment,
                                isRepliesExpanded = isExpanded,
                                onToggleReplies = {
                                    if (id != null) {
                                        expandedParents = if (isExpanded) {
                                            expandedParents - id
                                        } else {
                                            expandedParents + id
                                        }
                                    }
                                },
                                onReplyClick = { onReplyClick(comment) },
                                onLikeClick = { onLikeClick(comment) }
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

        // Banner đang trả lời
        if (replyingTo != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                    .padding(horizontal = dimens.spacingL, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Đang phản hồi ${replyingTo.userName ?: "người dùng"}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onCancelReply,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Hủy trả lời",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // Thanh nhập bình luận gọn 42dp
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimens.spacingM, vertical = dimens.spacingS),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = currentUserAvatar?.takeIf { it.isNotBlank() } ?: R.drawable.ic_user_bg,
                contentDescription = null,
                placeholder = painterResource(R.drawable.ic_user_bg),
                error = painterResource(R.drawable.ic_user_bg),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
            Spacer(modifier = Modifier.width(dimens.spacingS))

            val interactionSource = remember { MutableInteractionSource() }
            val hint = if (replyingTo != null) {
                "Phản hồi ${replyingTo.userName ?: ""}..."
            } else {
                "Viết bình luận..."
            }
            val colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
            )

            BasicTextField(
                value = inputText,
                onValueChange = onInputChange,
                enabled = !isSending,
                singleLine = true,
                interactionSource = interactionSource,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurface
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
            ) { inner ->
                OutlinedTextFieldDefaults.DecorationBox(
                    value = inputText,
                    innerTextField = inner,
                    enabled = !isSending,
                    singleLine = true,
                    visualTransformation = VisualTransformation.None,
                    interactionSource = interactionSource,
                    placeholder = {
                        Text(
                            text = hint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    colors = colors,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    container = {
                        OutlinedTextFieldDefaults.Container(
                            enabled = !isSending,
                            isError = false,
                            interactionSource = interactionSource,
                            colors = colors,
                            shape = CircleShape
                        )
                    }
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            IconButton(
                onClick = onSendClick,
                enabled = !isSending && inputText.isNotBlank(),
                modifier = Modifier.size(40.dp)
            ) {
                if (isSending) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Gửi bình luận",
                        tint = if (inputText.isNotBlank()) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CommentRowItem(
    comment: Comment,
    isRepliesExpanded: Boolean,
    onToggleReplies: () -> Unit,
    onReplyClick: () -> Unit,
    onLikeClick: () -> Unit
) {
    val dimens = StudentTheme.dimens
    val indentDp = (comment.getDepth().coerceIn(0, Comment.MAX_COMMENT_LEVELS - 1) * 20).dp
    val replyCount = comment.getReplyCount()
    val images = comment.getImageUrls()?.filter { it.isNotBlank() }.orEmpty()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = indentDp),
        verticalAlignment = Alignment.Top
    ) {
        AsyncImage(
            model = comment.userAvatar?.takeIf { it.isNotBlank() } ?: R.drawable.ic_user_bg,
            contentDescription = comment.userName,
            placeholder = painterResource(R.drawable.ic_user_bg),
            error = painterResource(R.drawable.ic_user_bg),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(if (comment.getDepth() == 0) 34.dp else 28.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        )

        Spacer(modifier = Modifier.width(dimens.spacingS))

        Column(modifier = Modifier.weight(1f)) {
            Surface(
                shape = RoundedCornerShape(dimens.radiusM),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Text(
                        text = comment.userName?.takeIf { it.isNotBlank() } ?: "Người dùng",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    val replyPrefix = comment.getReplyToUserName()?.takeIf { it.isNotBlank() }
                    val displayContent = if (replyPrefix != null && comment.getDepth() > 0) {
                        "@$replyPrefix ${comment.content.orEmpty()}"
                    } else {
                        comment.content.orEmpty()
                    }
                    Text(
                        text = displayContent,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (images.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(images) { url ->
                        AsyncImage(
                            model = url,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(76.dp)
                                .clip(RoundedCornerShape(dimens.radiusS))
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.padding(top = 4.dp, start = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = formatRelativeTime(comment.getTimestamp()),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (comment.getDepth() < Comment.MAX_COMMENT_LEVELS - 1) {
                    Text(
                        text = "Trả lời",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.clickable(onClick = onReplyClick)
                    )
                }

                Row(
                    modifier = Modifier.clickable(onClick = onLikeClick),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (comment.isLiked()) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Thích bình luận",
                        tint = if (comment.isLiked()) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(14.dp)
                    )
                    if (comment.getLikeCount() > 0) {
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = comment.getLikeCount().toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (replyCount > 0) {
                Text(
                    text = if (isRepliesExpanded) "Ẩn câu trả lời" else "Xem $replyCount câu trả lời",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .padding(top = 6.dp, start = 4.dp)
                        .clickable(onClick = onToggleReplies)
                )
            }
        }
    }
}

// ==================== PREVIEWS ====================

@Preview(showBackground = true, name = "Comment Sheet - Light")
@Composable
private fun CommentSheetLightPreview() {
    val sample = listOf(
        Comment().apply {
            id = "c1"
            userName = "Lan Hương"
            content = "Quán này mình ăn suốt, nước chấm ngon xỉu!"
            createdAt = System.currentTimeMillis() - 600_000L
            setLikeCount(5)
            setLiked(true)
        },
        Comment().apply {
            id = "c2"
            userName = "Hoàng Nam"
            content = "Cho mình xin địa chỉ cụ thể với bạn ơi"
            setParentCommentId("c1")
            setReplyToUserName("Lan Hương")
            createdAt = System.currentTimeMillis() - 300_000L
        }
    )
    StudentTheme(darkTheme = false) {
        Surface(color = StudentTheme.colors.bottomSheet) {
            CommentSheetContent(
                comments = sample,
                isLoading = false,
                isSending = false,
                currentUserAvatar = null,
                inputText = "",
                replyingTo = null,
                onInputChange = {},
                onCancelReply = {},
                onReplyClick = {},
                onLikeClick = {},
                onSendClick = {}
            )
        }
    }
}

@Preview(showBackground = true, name = "Comment Sheet - Dark")
@Composable
private fun CommentSheetDarkPreview() {
    StudentTheme(darkTheme = true) {
        Surface(color = StudentTheme.colors.bottomSheet) {
            CommentSheetContent(
                comments = emptyList(),
                isLoading = false,
                isSending = false,
                currentUserAvatar = null,
                inputText = "",
                replyingTo = null,
                onInputChange = {},
                onCancelReply = {},
                onReplyClick = {},
                onLikeClick = {},
                onSendClick = {}
            )
        }
    }
}
