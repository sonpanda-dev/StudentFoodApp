package com.example.studentfood.feature.home.chatbot

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.studentfood.domain.model.place.AiPlaceRecommendation

@Composable
fun AIChatRoute(
    viewModel: AIChatViewModel,
    onClose: () -> Unit,
    onPlaceClick: (AiPlaceRecommendation) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    AIChatScreen(
        uiState = uiState,
        onSendMessage = viewModel::sendMessage,
        onClearChat = viewModel::clearChat,
        onClose = onClose,
        onPlaceClick = onPlaceClick,
        onRetry = viewModel::retryLastMessage
    )
}
