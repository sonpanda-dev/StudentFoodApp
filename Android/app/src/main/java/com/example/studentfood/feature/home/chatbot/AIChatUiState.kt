package com.example.studentfood.feature.home.chatbot

import com.example.studentfood.domain.model.chat.ChatMessage

data class AIChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val quickPrompts: List<String> = emptyList(),
    val retryText: String? = null
)
