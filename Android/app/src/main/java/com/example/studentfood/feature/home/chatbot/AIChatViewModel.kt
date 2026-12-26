package com.example.studentfood.feature.home.chatbot

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.domain.model.chat.ChatMessage
import com.example.studentfood.domain.model.common.AiResponse
import com.example.studentfood.domain.repository.common.GeminiRepository
import com.example.studentfood.domain.repository.user.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class AIChatViewModel @Inject constructor(
    private val geminiRepository: GeminiRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(welcomeState())
    val uiState: StateFlow<AIChatUiState> = _uiState.asStateFlow()

    private var userPreferences: String? = null
    private var quickPromptsJob: Job? = null
    private var historyJob: Job? = null
    private var sendMessageJob: Job? = null

    init {
        userPreferences = buildStudentContext()
        loadChatHistory()
        loadQuickPrompts()
    }

    /**
     * Xây dựng ngữ cảnh sinh viên (tên, trường) để Gemini cá nhân hóa gợi ý.
     * Trả null khi chưa đăng nhập hoặc chưa có thông tin — không bịa dữ liệu.
     */
    private fun buildStudentContext(): String? {
        val user = userRepository.getCurrentUser() ?: return null
        val parts = mutableListOf<String>()
        user.fullName?.takeIf { it.isNotBlank() }?.let { parts.add("Tên: $it") }
        val uni = user.universityShortName?.takeIf { it.isNotBlank() }
            ?: user.universityName?.takeIf { it.isNotBlank() }
        uni?.let { parts.add("Trường: $it") }
        return if (parts.isEmpty()) null else parts.joinToString(", ")
    }

    private fun loadQuickPrompts() {
        quickPromptsJob?.cancel()
        quickPromptsJob = viewModelScope.launch {
            try {
                val prompts = withContext(Dispatchers.IO) {
                    geminiRepository.getQuickPrompts().await()
                }
                val valid = prompts.orEmpty()
                    .mapNotNull { it?.trim()?.takeIf(String::isNotEmpty) }
                if (valid.isNotEmpty()) {
                    _uiState.update { it.copy(quickPrompts = valid) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                /* giữ fallback UI */
            }
        }
    }

    private fun loadChatHistory() {
        historyJob?.cancel()
        historyJob = viewModelScope.launch {
            try {
                val history = withContext(Dispatchers.IO) {
                    geminiRepository.getChatHistory(null).await()
                }
                val valid = history.orEmpty().filterNotNull()
                if (valid.isNotEmpty()) {
                    _uiState.update {
                        it.copy(
                            messages = listOf(ChatMessage.ai(WELCOME_TEXT)) + valid,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Ignore history load errors
            }
        }
    }

    fun setUserPreferences(preferences: String?) {
        this.userPreferences = preferences
    }

    fun sendMessage(rawText: String?) {
        val current = _uiState.value
        val text = rawText?.trim().orEmpty()
        if (current.isLoading || text.isEmpty()) return

        val withUser = current.messages + ChatMessage.user(text)
        _uiState.value = AIChatUiState(
            messages = withUser,
            isLoading = true,
            errorMessage = null,
            quickPrompts = current.quickPrompts,
            retryText = text
        )

        val requestList = ArrayList<ChatMessage?>(withUser)
        sendMessageJob?.cancel()
        sendMessageJob = viewModelScope.launch {
            try {
                val reply = withContext(Dispatchers.IO) {
                    require(
                        requestList.isNotEmpty() &&
                            requestList.last()?.messageType == ChatMessage.MessageType.USER
                    ) { "Conversation phải kết thúc bằng tin nhắn của user." }
                    geminiRepository.generateResponse(requestList, userPreferences).await()
                }
                val aiMsg = convertToChatMessage(reply)
                _uiState.value = AIChatUiState(
                    messages = withUser + aiMsg,
                    isLoading = false,
                    errorMessage = null
                )
            } catch (e: CancellationException) {
                throw e
            } catch (error: Exception) {
                _uiState.value = AIChatUiState(
                    messages = withUser,
                    isLoading = false,
                    errorMessage = error.message ?: "Đã xảy ra lỗi khi kết nối trợ lý AI",
                    quickPrompts = current.quickPrompts,
                    retryText = text
                )
            }
        }
    }

    private fun convertToChatMessage(aiResponse: AiResponse?): ChatMessage {
        if (aiResponse == null) return ChatMessage.ai("")
        return if (aiResponse.hasRecommendations()) {
            ChatMessage.placeRecommendation(aiResponse.message, aiResponse.recommendations)
        } else {
            ChatMessage.ai(aiResponse.message)
        }
    }

    fun retryLastMessage() {
        val retry = _uiState.value.retryText ?: return
        // Bỏ tin nhắn user lỗi cuối cùng khỏi list trước khi gửi lại
        val msgs = _uiState.value.messages.toMutableList()
        if (msgs.isNotEmpty() && msgs.last().messageType == ChatMessage.MessageType.USER) {
            msgs.removeAt(msgs.size - 1)
        }
        _uiState.update { it.copy(messages = msgs, errorMessage = null, retryText = null) }
        sendMessage(retry)
    }

    fun clearChat() {
        quickPromptsJob?.cancel()
        historyJob?.cancel()
        sendMessageJob?.cancel()
        _uiState.value = welcomeState()
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    geminiRepository.clearChatHistory().await()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Ignore clear history errors
            }
        }
    }

    companion object {
        private val WELCOME_TEXT = "Xin chào! Mình là trợ lý AI của StudentFood.\n\n" +
            "Mình có thể giúp bạn:\n" +
            "• Gợi ý quán theo ngân sách (VD: \"Tôi có 30K, ăn gì gần trường?\")\n" +
            "• Tìm quán mở cửa sau 22h, quán ăn vặt, quán có ưu đãi SV\n" +
            "• Gợi ý món theo thời tiết, theo nhóm bạn\n" +
            "• So sánh các quán ăn với nhau\n\n" +
            "Bạn đang muốn ăn gì hôm nay?"

        private fun welcomeState() = AIChatUiState(
            messages = listOf(ChatMessage.ai(WELCOME_TEXT)),
            isLoading = false,
            errorMessage = null
        )
    }
}
