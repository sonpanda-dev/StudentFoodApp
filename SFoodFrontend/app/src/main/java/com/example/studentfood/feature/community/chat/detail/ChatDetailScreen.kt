package com.example.studentfood.feature.community.chat.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.studentfood.domain.model.chat.Message
import com.example.studentfood.feature.community.common.CommunityTopBar
import com.example.studentfood.feature.community.friends.chat.ChatBubbleRow
import com.example.studentfood.feature.community.friends.chat.ChatInputBar
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Giao diện stateless cho màn hình Trò chuyện 1-1 (`chat/detail/`).
 */
@Composable
fun ChatDetailScreen(
    partnerName: String,
    currentUserId: String,
    messages: List<Message>,
    inputText: String,
    isSending: Boolean,
    onBack: () -> Unit,
    onInputChange: (String) -> Unit,
    onSendClick: () -> Unit
) {
    val dimens = StudentTheme.dimens
    val listState = rememberLazyListState()
    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    StudentAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .navigationBarsPadding()
        ) {
            CommunityTopBar(
                title = partnerName.takeIf { it.isNotBlank() } ?: "Trò chuyện",
                subtitle = "Đang hoạt động",
                avatarUrl = "",
                onBack = onBack
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(dimens.spacingM),
                verticalArrangement = Arrangement.spacedBy(dimens.spacingS)
            ) {
                items(
                    items = messages,
                    key = { it.messageId ?: "${it.senderId}_${it.createdAt}_${it.hashCode()}" }
                ) { msg ->
                    val isMe = currentUserId.isNotBlank() && msg.senderId == currentUserId
                    ChatBubbleRow(
                        text = msg.content.orEmpty(),
                        timeText = timeFormat.format(Date(msg.createdAt)),
                        isMe = isMe
                    )
                }
            }

            ChatInputBar(
                value = inputText,
                onValueChange = onInputChange,
                isSending = isSending,
                placeholder = "Nhập tin nhắn...",
                onSendClick = onSendClick
            )
        }
    }
}

// ==================== PREVIEWS ====================

@Preview(showBackground = true, showSystemUi = true, name = "Chat Detail - Light")
@Composable
private fun ChatDetailLightPreview() {
    val sample = listOf(
        Message().apply {
            messageId = "1"
            senderId = "u2"
            content = "Chào bạn, quán bún đậu hôm trước bạn review ở đâu nhỉ?"
        },
        Message().apply {
            messageId = "2"
            senderId = "u1"
            content = "Ở ngõ 102 Cầu Giấy đó bạn, ăn trưa tầm 35k là no căng!"
        }
    )
    StudentTheme(darkTheme = false) {
        ChatDetailScreen(
            partnerName = "Minh Anh",
            currentUserId = "u1",
            messages = sample,
            inputText = "",
            isSending = false,
            onBack = {},
            onInputChange = {},
            onSendClick = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Chat Detail - Dark")
@Composable
private fun ChatDetailDarkPreview() {
    StudentTheme(darkTheme = true) {
        ChatDetailScreen(
            partnerName = "Tuấn Kiệt",
            currentUserId = "u1",
            messages = emptyList(),
            inputText = "",
            isSending = false,
            onBack = {},
            onInputChange = {},
            onSendClick = {}
        )
    }
}
