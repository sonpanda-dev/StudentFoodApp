package com.example.studentfood.feature.community.chat.detail

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.domain.model.chat.Message
import com.example.studentfood.domain.repository.chat.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class ChatDetailViewModel @Inject constructor(
    private val chatRepository: ChatRepository
) : ViewModel() {
    private var messages: LiveData<MutableList<Message?>?>? = null
    private val isSending = MutableLiveData<Boolean?>(false)
    private val messageSent = MutableLiveData<Boolean?>(false)
    private val errorMessage = MutableLiveData<String?>()
    var conversationId: String? = null
        private set

    fun getMessages(
        currentUserId: String?,
        receiverId: String?
    ): LiveData<MutableList<Message?>?>? {
        if (messages == null) {
            val convId = chatRepository.getConversationId(currentUserId, receiverId)
            conversationId = convId
            messages = chatRepository.getMessages(convId)
        }
        return messages
    }

    fun sendMessage(senderId: String?, receiverId: String?, content: String?) {
        if (senderId == null || receiverId == null || senderId.trim { it <= ' ' }
                .isEmpty() || receiverId.trim { it <= ' ' }.isEmpty()) {
            errorMessage.setValue("Không xác định được người gửi hoặc người nhận")
            return
        }
        if (content == null || content.trim { it <= ' ' }.isEmpty()) return
        isSending.setValue(true)
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    val convId = chatRepository.getConversationId(senderId, receiverId)
                    val message = Message()
                    message.messageId = UUID.randomUUID().toString()
                    message.conversationId = convId
                    message.senderId = senderId
                    message.recipientId = receiverId
                    message.content = content
                    message.createdAt = System.currentTimeMillis()
                    message.isRead = false
                    message.type = Message.MessageType.TEXT
                    chatRepository.sendMessage(message).await()
                }
                isSending.setValue(false)
                messageSent.setValue(true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                isSending.setValue(false)
                errorMessage.setValue("Không gửi được tin nhắn. Vui lòng thử lại.")
            }
        }
    }

    fun getIsSending(): LiveData<Boolean?> {
        return isSending
    }

    fun getMessageSent(): LiveData<Boolean?> {
        return messageSent
    }

    fun getErrorMessage(): LiveData<String?> {
        return errorMessage
    }

    fun consumeMessageSent() {
        messageSent.setValue(false)
    }

    fun clearErrorMessage() {
        errorMessage.setValue(null)
    }
}
