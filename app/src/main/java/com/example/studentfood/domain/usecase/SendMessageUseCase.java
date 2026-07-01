package com.example.studentfood.domain.usecase;

import com.example.studentfood.domain.model.Message;
import com.example.studentfood.domain.repository.ChatRepository;
import java.util.UUID;

public class SendMessageUseCase {
    private final ChatRepository repository;

    public SendMessageUseCase(ChatRepository repository) {
        this.repository = repository;
    }

    public void execute(String senderId, String receiverId, String content) {
        String conversationId = repository.getConversationId(senderId, receiverId);
        
        Message message = new Message();
        message.setMessageId(UUID.randomUUID().toString());
        message.setConversationId(conversationId);
        message.setSenderId(senderId);
        message.setContent(content);
        message.setCreatedAt(System.currentTimeMillis());
        message.setRead(false);
        message.setType(Message.MessageType.TEXT);
        
        repository.sendMessage(message);
    }

    public void sendReply(String senderId, String receiverId, String content) {
        // Mocking a reply - in a real app this would come from a server or another user
        execute(senderId, receiverId, content);
    }
}
