package com.example.studentfood.feature.community.chat.list

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.domain.model.chat.ChatPreview
import com.example.studentfood.domain.repository.chat.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class ChatListViewModel @Inject constructor(private val chatRepository: ChatRepository) :
    ViewModel() {
    private val chatPreviews = MutableLiveData<MutableList<ChatPreview?>?>()
    private val errorMessage = MutableLiveData<String?>()
    private var loaded = false

    fun getChatPreviews(currentUserId: String?): LiveData<MutableList<ChatPreview?>?> {
        if (!loaded) {
            loaded = true
            viewModelScope.launch {
                try {
                    val value = withContext(Dispatchers.IO) {
                        chatRepository.getChatPreviews(currentUserId).await()
                    }
                    chatPreviews.setValue(value?.let { ArrayList<ChatPreview?>(it) })
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    chatPreviews.setValue(ArrayList<ChatPreview?>())
                    errorMessage.setValue("Không thể tải tin nhắn lúc này")
                }
            }
        }
        return chatPreviews
    }

    fun getErrorMessage(): LiveData<String?> {
        return errorMessage
    }

    fun clearErrorMessage() {
        errorMessage.setValue(null)
    }
}
