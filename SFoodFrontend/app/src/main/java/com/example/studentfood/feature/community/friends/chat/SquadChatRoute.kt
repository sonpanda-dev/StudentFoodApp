package com.example.studentfood.feature.community.friends.chat

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.asFlow

/**
 * Stateful Compose Route cho màn hình Chat Hội Nhóm.
 */
@Composable
fun SquadChatRoute(
    viewModel: SquadChatViewModel,
    squadId: String,
    squadName: String,
    squadEmoji: String,
    memberCount: Int,
    onBack: () -> Unit
) {
    val messagesLiveData = remember(viewModel, squadId) {
        viewModel.getMessagesLiveData(squadId)
    }
    val messagesRaw by remember(messagesLiveData) {
        messagesLiveData?.asFlow()
    }?.collectAsState(initial = messagesLiveData?.value) ?: remember { mutableStateOf(emptyList()) }

    val isSending by remember(viewModel) { viewModel.getIsSending().asFlow() }
        .collectAsState(initial = false)

    var inputText by remember { mutableStateOf("") }

    SquadChatScreen(
        squadName = squadName,
        squadEmoji = squadEmoji,
        memberCount = memberCount,
        currentUserId = viewModel.currentUserId,
        messages = messagesRaw?.filterNotNull().orEmpty(),
        inputText = inputText,
        isSending = isSending == true,
        onBack = onBack,
        onInputChange = { inputText = it },
        onQuickPromptClick = { prompt -> inputText = prompt },
        onSendClick = {
            val trimmed = inputText.trim()
            if (trimmed.isNotEmpty()) {
                viewModel.sendMessage(trimmed)
                inputText = ""
            }
        }
    )
}
