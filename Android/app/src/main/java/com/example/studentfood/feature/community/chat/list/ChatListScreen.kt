package com.example.studentfood.feature.community.chat.list

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.studentfood.R
import com.example.studentfood.domain.model.chat.ChatPreview
import com.example.studentfood.feature.community.common.CommunityTopBar
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Giao diện stateless cho màn hình Danh sách Tin nhắn (`chat/list/`).
 */
@Composable
fun ChatListScreen(
    chats: List<ChatPreview>,
    onBack: () -> Unit,
    onChatClick: (ChatPreview) -> Unit
) {
    val dimens = StudentTheme.dimens
    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    StudentAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            CommunityTopBar(title = "Tin nhắn", onBack = onBack)

            if (chats.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(dimens.spacing2xl),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChatBubbleOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(dimens.spacingM))
                    Text(
                        text = "Chưa có cuộc trò chuyện nào",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Hãy kết nối với bạn bè trong cộng đồng hoặc Food Buddy để bắt đầu trò chuyện!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(dimens.spacingM),
                    verticalArrangement = Arrangement.spacedBy(dimens.spacingS)
                ) {
                    items(chats, key = { it.userId ?: it.hashCode() }) { chat ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(dimens.radiusM))
                                .clickable { onChatClick(chat) },
                            shape = RoundedCornerShape(dimens.radiusM),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(dimens.spacingM),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AsyncImage(
                                    model = chat.userAvatar?.takeIf { it.isNotBlank() } ?: R.drawable.ic_user_bg,
                                    contentDescription = chat.userName,
                                    placeholder = painterResource(R.drawable.ic_user_bg),
                                    error = painterResource(R.drawable.ic_user_bg),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                )
                                Spacer(modifier = Modifier.width(dimens.spacingM))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = chat.userName?.takeIf { it.isNotBlank() } ?: "Người dùng",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (chat.lastMessageTimestamp > 0L) {
                                            Text(
                                                text = timeFormat.format(Date(chat.lastMessageTimestamp)),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = chat.lastMessage?.takeIf { it.isNotBlank() } ?: "",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (chat.unreadCount > 0) {
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Surface(
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.primary
                                            ) {
                                                Text(
                                                    text = if (chat.unreadCount > 99) "99+" else chat.unreadCount.toString(),
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = MaterialTheme.colorScheme.onPrimary,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==================== PREVIEWS ====================

@Preview(showBackground = true, showSystemUi = true, name = "Chat List - Light")
@Composable
private fun ChatListLightPreview() {
    StudentTheme(darkTheme = false) {
        ChatListScreen(
            chats = listOf(
                ChatPreview("u1", "Minh Anh", null, "Trưa nay đi ăn bún đậu không bạn?", System.currentTimeMillis(), 2),
                ChatPreview("u2", "Tuấn Kiệt", null, "Ok chốt 12h ở cổng trường nhé!", System.currentTimeMillis() - 3600_000, 0)
            ),
            onBack = {},
            onChatClick = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Chat List - Dark")
@Composable
private fun ChatListDarkPreview() {
    StudentTheme(darkTheme = true) {
        ChatListScreen(
            chats = emptyList(),
            onBack = {},
            onChatClick = {}
        )
    }
}
