package com.example.studentfood.feature.community.friends.chat

import android.text.TextUtils
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentfood.domain.model.chat.Message
import com.example.studentfood.domain.repository.community.FoodieSquadRepository
import com.example.studentfood.domain.repository.user.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class SquadChatViewModel @Inject constructor(
    private val squadRepository: FoodieSquadRepository,
    userRepository: UserRepository
) : ViewModel() {
    private val userRepository: UserRepository?

    private var messagesLiveData: LiveData<MutableList<Message?>?>? = null
    private val isSending = MutableLiveData<Boolean?>(false)
    private var currentSquadId: String? = ""
    var currentUserId: String = ""
        private set
    var currentUserName: String? = ""
        private set

    init {
        this.userRepository = userRepository

        val user = userRepository.getCurrentUser()
        if (user != null) {
            currentUserId = (if (user.userId != null) user.userId else "")!!
            currentUserName =
                if (!TextUtils.isEmpty(user.fullName)) user.fullName else (if (user.username != null) user.username else "Bạn")
        }
    }

    fun getMessagesLiveData(squadId: String): LiveData<MutableList<Message?>?>? {
        if (messagesLiveData == null || squadId != currentSquadId) {
            currentSquadId = squadId
            messagesLiveData = squadRepository.getSquadMessages(squadId)
        }
        return messagesLiveData
    }

    fun getIsSending(): LiveData<Boolean?> {
        return isSending
    }

    fun sendMessage(content: String?) {
        if (TextUtils.isEmpty(content) || TextUtils.isEmpty(currentSquadId)) return

        isSending.setValue(true)
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    squadRepository.sendSquadMessage(
                        currentSquadId,
                        currentUserId,
                        currentUserName,
                        content!!.trim { it <= ' ' }
                    ).await()
                }
                isSending.setValue(false)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Error sending message: " + e.message)
                isSending.setValue(false)
            }
        }
    }

    companion object {
        private const val TAG = "SquadChatVM"
    }
}
