package com.example.studentfood.feature.community.friends.chat

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material3.AssistChip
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.studentfood.domain.model.chat.Message
import com.example.studentfood.feature.community.common.CommunityTopBar
import com.example.studentfood.core.ui.theme.StudentAmbientBackground
import com.example.studentfood.core.ui.theme.StudentTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val SQUAD_QUICK_PROMPTS = listOf(
    "🔥 Rủ kèo lẩu nướng",
    "📍 Rủ ăn trưa quanh UTC",
    "🧋 Trà sữa giảm giá 30%"
)

/**
 * Giao diện stateless cho màn hình Chat Hội Nhóm (`friends/chat/`).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SquadChatScreen(
    squadName: String,
    squadEmoji: String,
    memberCount: Int,
    currentUserId: String,
    messages: List<Message>,
    inputText: String,
    isSending: Boolean,
    onBack: () -> Unit,
    onInputChange: (String) -> Unit,
    onQuickPromptClick: (String) -> Unit,
    onSendClick: () -> Unit
) {
    val dimens = StudentTheme.dimens
    val listState = rememberLazyListState()
    val timeFormatter = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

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
                title = "$squadEmoji $squadName",
                subtitle = "$memberCount thành viên • Đang hoạt động",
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
                    val isMe = !currentUserId.isBlank() && msg.senderId == currentUserId
                    ChatBubbleRow(
                        text = msg.content.orEmpty(),
                        timeText = timeFormatter.format(Date(msg.createdAt)),
                        isMe = isMe
                    )
                }
            }

            // Gợi ý nhanh
            LazyRow(
                contentPadding = PaddingValues(horizontal = dimens.spacingM, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(dimens.spacingS)
            ) {
                items(SQUAD_QUICK_PROMPTS) { prompt ->
                    AssistChip(
                        onClick = { onQuickPromptClick(prompt) },
                        label = { Text(prompt, style = MaterialTheme.typography.labelSmall) },
                        shape = CircleShape
                    )
                }
            }

            // Thanh nhập tin nhắn 42dp
            ChatInputBar(
                value = inputText,
                onValueChange = onInputChange,
                isSending = isSending,
                placeholder = "Nhắn tin vào hội nhóm...",
                onSendClick = onSendClick
            )
        }
    }
}

@Composable
internal fun ChatBubbleRow(
    text: String,
    timeText: String,
    isMe: Boolean
) {
    val dimens = StudentTheme.dimens
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = if (isMe) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 280.dp),
            shape = RoundedCornerShape(
                topStart = dimens.radiusL,
                topEnd = dimens.radiusL,
                bottomStart = if (isMe) dimens.radiusL else 4.dp,
                bottomEnd = if (isMe) 4.dp else dimens.radiusL
            ),
            color = if (isMe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
            border = if (isMe) null else BorderStroke(dimens.borderWidthS, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isMe) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = timeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isMe) {
                        MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ChatInputBar(
    value: String,
    onValueChange: (String) -> Unit,
    isSending: Boolean,
    placeholder: String,
    onSendClick: () -> Unit
) {
    val dimens = StudentTheme.dimens
    val interactionSource = remember { MutableInteractionSource() }
    val colors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = dimens.spacingM, vertical = dimens.spacingS),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = !isSending,
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { if (value.isNotBlank()) onSendClick() }),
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
                value = value,
                innerTextField = inner,
                enabled = !isSending,
                singleLine = true,
                visualTransformation = VisualTransformation.None,
                interactionSource = interactionSource,
                placeholder = {
                    Text(
                        text = placeholder,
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
            enabled = !isSending && value.isNotBlank(),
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
                    contentDescription = "Gửi tin nhắn",
                    tint = if (value.isNotBlank()) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    }
                )
            }
        }
    }
}

// ==================== PREVIEWS ====================

@Preview(showBackground = true, showSystemUi = true, name = "Squad Chat - Light")
@Composable
private fun SquadChatLightPreview() {
    val sample = listOf(
        Message().apply {
            messageId = "1"
            senderId = "u2"
            content = "Tối nay ai đi ăn lẩu nướng 139k không cả nhà?"
        },
        Message().apply {
            messageId = "2"
            senderId = "u1"
            content = "Cho mình 1 slot nhé! 19h có mặt luôn."
        }
    )
    StudentTheme(darkTheme = false) {
        SquadChatScreen(
            squadName = "Team Buffet Lẩu 139k",
            squadEmoji = "🍢",
            memberCount = 48,
            currentUserId = "u1",
            messages = sample,
            inputText = "",
            isSending = false,
            onBack = {},
            onInputChange = {},
            onQuickPromptClick = {},
            onSendClick = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Squad Chat - Dark")
@Composable
private fun SquadChatDarkPreview() {
    StudentTheme(darkTheme = true) {
        SquadChatScreen(
            squadName = "Team Trà Sữa UTC",
            squadEmoji = "🧋",
            memberCount = 24,
            currentUserId = "u1",
            messages = emptyList(),
            inputText = "",
            isSending = false,
            onBack = {},
            onInputChange = {},
            onQuickPromptClick = {},
            onSendClick = {}
        )
    }
}
