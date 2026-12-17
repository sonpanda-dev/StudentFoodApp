package com.example.studentfood.feature.community.chat.detail

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.asFlow
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.studentfood.data.remote.fcm.NotificationHelper

/**
 * Stateful Compose Route cho màn hình Trò chuyện 1-1.
 */
@Composable
fun ChatDetailRoute(
    viewModel: ChatDetailViewModel,
    currentUserId: String,
    receiverId: String,
    receiverName: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val messagesLiveData = remember(viewModel, currentUserId, receiverId) {
        if (currentUserId.isNotBlank() && receiverId.isNotBlank()) {
            viewModel.getMessages(currentUserId, receiverId)
        } else null
    }
    val messagesRaw by remember(messagesLiveData) {
        messagesLiveData?.asFlow()
    }?.collectAsState(initial = messagesLiveData?.value) ?: remember { mutableStateOf(emptyList()) }

    val isSending by remember(viewModel) { viewModel.getIsSending().asFlow() }
        .collectAsState(initial = false)
    val messageSent by remember(viewModel) { viewModel.getMessageSent().asFlow() }
        .collectAsState(initial = false)
    val errorMsg by remember(viewModel) { viewModel.getErrorMessage().asFlow() }
        .collectAsState(initial = null)

    var inputText by remember { mutableStateOf("") }

    // Chặn thông báo đẩy trùng khi đang mở đúng phòng chat này
    DisposableEffect(lifecycleOwner, receiverId) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> NotificationHelper.activeChatPartnerId = receiverId
                Lifecycle.Event.ON_PAUSE -> NotificationHelper.activeChatPartnerId = null
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            NotificationHelper.activeChatPartnerId = null
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(messageSent) {
        if (messageSent == true) {
            inputText = ""
            viewModel.consumeMessageSent()
        }
    }

    LaunchedEffect(errorMsg) {
        if (!errorMsg.isNullOrBlank()) {
            Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
            viewModel.clearErrorMessage()
        }
    }

    ChatDetailScreen(
        partnerName = receiverName,
        currentUserId = currentUserId,
        messages = messagesRaw?.filterNotNull().orEmpty(),
        inputText = inputText,
        isSending = isSending == true,
        onBack = onBack,
        onInputChange = { inputText = it },
        onSendClick = {
            val trimmed = inputText.trim()
            if (trimmed.isNotEmpty()) {
                viewModel.sendMessage(currentUserId, receiverId, trimmed)
            }
        }
    )
}
