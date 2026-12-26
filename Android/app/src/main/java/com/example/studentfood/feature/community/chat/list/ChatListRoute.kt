package com.example.studentfood.feature.community.chat.list

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.asFlow
import com.example.studentfood.domain.model.chat.ChatPreview

/**
 * Stateful Compose Route cho Danh sách Tin nhắn.
 */
@Composable
fun ChatListRoute(
    viewModel: ChatListViewModel,
    currentUserId: String?,
    onBack: () -> Unit,
    onOpenChatDetail: (userId: String, userName: String) -> Unit
) {
    val context = LocalContext.current
    val chatsLiveData = remember(viewModel, currentUserId) {
        if (!currentUserId.isNullOrBlank()) viewModel.getChatPreviews(currentUserId) else null
    }
    val chatsRaw by remember(chatsLiveData) {
        chatsLiveData?.asFlow()
    }?.collectAsState(initial = chatsLiveData?.value) ?: remember { mutableStateOf(emptyList()) }

    val errorMsg by remember(viewModel) { viewModel.getErrorMessage().asFlow() }
        .collectAsState(initial = null)

    LaunchedEffect(errorMsg) {
        if (!errorMsg.isNullOrBlank()) {
            Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
            viewModel.clearErrorMessage()
        }
    }

    ChatListScreen(
        chats = chatsRaw?.filterNotNull().orEmpty(),
        onBack = onBack,
        onChatClick = { chat: ChatPreview ->
            val uid = chat.userId
            if (!uid.isNullOrBlank()) {
                onOpenChatDetail(uid, chat.userName ?: "Trò chuyện")
            }
        }
    )
}
