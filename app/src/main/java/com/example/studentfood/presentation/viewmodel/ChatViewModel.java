package com.example.studentfood.presentation.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;
import com.example.studentfood.domain.model.Message;
import com.example.studentfood.domain.usecase.GetMessagesUseCase;
import com.example.studentfood.domain.usecase.SendMessageUseCase;
import java.util.List;

public class ChatViewModel extends ViewModel {
    private final GetMessagesUseCase getMessagesUseCase;
    private final SendMessageUseCase sendMessageUseCase;
    private LiveData<List<Message>> messages;
    private String conversationId;

    public ChatViewModel(GetMessagesUseCase getMessagesUseCase, SendMessageUseCase sendMessageUseCase) {
        this.getMessagesUseCase = getMessagesUseCase;
        this.sendMessageUseCase = sendMessageUseCase;
    }

    public LiveData<List<Message>> getMessages(String currentUserId, String receiverId) {
        if (messages == null) {
            messages = getMessagesUseCase.execute(currentUserId, receiverId);
            conversationId = getMessagesUseCase.getConversationId(currentUserId, receiverId);
        }
        return messages;
    }

    public void sendMessage(String senderId, String receiverId, String content) {
        sendMessageUseCase.execute(senderId, receiverId, content);
    }

    public void sendMockReply(String senderId, String receiverId, String content) {
        sendMessageUseCase.sendReply(senderId, receiverId, content);
    }
    
    public String getConversationId() {
        return conversationId;
    }
}
