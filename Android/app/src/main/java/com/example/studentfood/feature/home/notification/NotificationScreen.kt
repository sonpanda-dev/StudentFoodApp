package com.example.studentfood.feature.home.notification

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.studentfood.R
import com.example.studentfood.domain.model.common.Notification
import com.example.studentfood.domain.model.common.Notification.NotificationType
import com.example.studentfood.feature.home.common.components.HomePlaceVerticalShimmer
import com.example.studentfood.feature.home.common.components.HomeTopBar
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationScreen(
    uiState: NotificationUiState,
    onBack: () -> Unit,
    onNotificationClick: (Notification) -> Unit,
    onDeleteNotification: (Notification) -> Unit
) {
    val dimens = StudentTheme.dimens
    var pendingDelete by remember { mutableStateOf<Notification?>(null) }

    StudentAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            HomeTopBar(
                title = stringResource(R.string.title_notifications),
                onBack = onBack,
                trailingContent = {
                    if (uiState.unreadCount > 0) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            modifier = Modifier.padding(end = dimens.spacingS)
                        ) {
                            Text(
                                text = "${uiState.unreadCount} mới",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            )

            when {
                uiState.isLoading -> {
                    HomePlaceVerticalShimmer(
                        count = 5,
                        modifier = Modifier.padding(top = dimens.spacingM)
                    )
                }

                uiState.isEmpty -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(dimens.spacingXl)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                                modifier = Modifier.size(72.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.NotificationsNone,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(dimens.spacingM))
                            Text(
                                text = "Chưa có thông báo nào",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(dimens.spacingXs))
                            Text(
                                text = "Các cập nhật về đánh giá, tin nhắn và ưu đãi mới sẽ hiển thị tại đây.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = PaddingValues(
                            horizontal = dimens.spacingL,
                            vertical = dimens.spacingS
                        ),
                        verticalArrangement = Arrangement.spacedBy(dimens.spacingS)
                    ) {
                        items(
                            items = uiState.notifications,
                            key = { it.getNotificationId() ?: "${it.sendDate}_${it.title}" }
                        ) { notification ->
                            val dismissState = rememberSwipeToDismissBoxState(
                                confirmValueChange = { value ->
                                    if (value == SwipeToDismissBoxValue.EndToStart) {
                                        onDeleteNotification(notification)
                                        true
                                    } else {
                                        false
                                    }
                                }
                            )

                            SwipeToDismissBox(
                                state = dismissState,
                                enableDismissFromStartToEnd = false,
                                backgroundContent = {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(RoundedCornerShape(dimens.radiusL))
                                            .background(MaterialTheme.colorScheme.errorContainer)
                                            .padding(horizontal = dimens.spacingXl),
                                        contentAlignment = Alignment.CenterEnd
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Xóa thông báo",
                                            tint = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                    }
                                }
                            ) {
                                NotificationCard(
                                    notification = notification,
                                    onClick = { onNotificationClick(notification) },
                                    onLongClick = { pendingDelete = notification }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(stringResource(R.string.delete_notification_title)) },
            text = { Text(stringResource(R.string.delete_notification_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingDelete = null
                        onDeleteNotification(target)
                    }
                ) {
                    Text(
                        text = stringResource(R.string.remove),
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NotificationCard(
    notification: Notification,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val dimens = StudentTheme.dimens
    val isUnread = !notification.isRead()
    val icon = remember(notification.type) { notificationIconFor(notification.type) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(dimens.radiusL))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        shape = RoundedCornerShape(dimens.radiusL),
        color = if (isUnread) {
            MaterialTheme.colorScheme.surface
        } else {
            MaterialTheme.colorScheme.surface.copy(alpha = 0.86f)
        },
        border = BorderStroke(
            width = dimens.borderWidthS,
            color = if (isUnread) {
                MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        ),
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimens.spacingM),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = if (isUnread) {
                    MaterialTheme.colorScheme.tertiaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                },
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isUnread) {
                            MaterialTheme.colorScheme.onTertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(dimens.spacingM))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = notification.getTitle().orEmpty().ifBlank { "Thông báo" },
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = if (isUnread) FontWeight.Bold else FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (isUnread) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.tertiary)
                        )
                    }
                }

                if (!notification.getContent().isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = notification.getContent().orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                val timeAgo = notification.getTimeAgo()
                if (timeAgo.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = timeAgo,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
                    )
                }
            }

            Spacer(modifier = Modifier.width(dimens.spacingXs))

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

internal fun notificationIconFor(type: NotificationType?): ImageVector = when (type) {
    NotificationType.CHAT -> Icons.AutoMirrored.Rounded.Chat
    NotificationType.FRIEND, NotificationType.FOLLOW -> Icons.Rounded.PersonAdd
    NotificationType.GROUP -> Icons.Rounded.Groups
    NotificationType.PLACE -> Icons.Rounded.Restaurant
    NotificationType.REVIEW, NotificationType.POST, NotificationType.COMMENT -> Icons.Rounded.RateReview
    NotificationType.LIKE, NotificationType.MENTION -> Icons.Rounded.ThumbUp
    else -> Icons.Rounded.NotificationsNone
}

// ==================== PREVIEWS ====================

private fun previewNotificationState() = NotificationUiState(
    isLoading = false,
    unreadCount = 2,
    notifications = listOf(
        Notification(
            "n1",
            "u1",
            "Đánh giá được yêu thích",
            "Minh Anh vừa thích bài đánh giá Bún Đậu Phố Cổ của bạn.",
            NotificationType.REVIEW,
            "r1",
            false,
            System.currentTimeMillis() - 10 * 60 * 1000L
        ),
        Notification(
            "n2",
            "u1",
            "Tin nhắn mới từ Hoàng Nam",
            "Chiều nay đi ăn cơm tấm gần trường không bạn ơi?",
            NotificationType.CHAT,
            "u2",
            false,
            System.currentTimeMillis() - 2 * 60 * 60 * 1000L
        ),
        Notification(
            "n3",
            "u1",
            "Chào mừng đến với StudentFood",
            "Khám phá hàng trăm quán ngon giá sinh viên quanh trường ngay hôm nay!",
            NotificationType.SYSTEM,
            null,
            true,
            System.currentTimeMillis() - 26 * 60 * 60 * 1000L
        )
    )
)

@Preview(showBackground = true, showSystemUi = true, name = "Notification - Light")
@Composable
private fun NotificationLightPreview() {
    StudentTheme(darkTheme = false) {
        NotificationScreen(
            uiState = previewNotificationState(),
            onBack = {},
            onNotificationClick = {},
            onDeleteNotification = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Notification - Dark")
@Composable
private fun NotificationDarkPreview() {
    StudentTheme(darkTheme = true) {
        NotificationScreen(
            uiState = previewNotificationState(),
            onBack = {},
            onNotificationClick = {},
            onDeleteNotification = {}
        )
    }
}
