package com.example.studentfood.domain.repository;

import androidx.lifecycle.LiveData;
import com.example.studentfood.domain.model.ChatPreview;
import com.example.studentfood.domain.model.Message;
import java.util.List;

public interface ChatRepository {
    LiveData<List<ChatPreview>> getChatPreviews(String currentUserId);
    LiveData<List<Message>> getMessages(String conversationId);
    void sendMessage(Message message);
    String getConversationId(String user1, String user2);
}
