package com.example.studentfood.domain.usecase;

import androidx.lifecycle.LiveData;
import com.example.studentfood.domain.model.Message;
import com.example.studentfood.domain.repository.ChatRepository;
import java.util.List;

public class GetMessagesUseCase {
    private final ChatRepository repository;

    public GetMessagesUseCase(ChatRepository repository) {
        this.repository = repository;
    }

    public LiveData<List<Message>> execute(String user1, String user2) {
        String conversationId = repository.getConversationId(user1, user2);
        return repository.getMessages(conversationId);
    }

    public String getConversationId(String user1, String user2) {
        return repository.getConversationId(user1, user2);
    }
}
