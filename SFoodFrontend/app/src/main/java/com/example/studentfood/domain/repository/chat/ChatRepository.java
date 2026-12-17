package com.example.studentfood.domain.repository.chat;

import androidx.lifecycle.LiveData;

import com.example.studentfood.domain.model.chat.ChatPreview;
import com.example.studentfood.domain.model.chat.Message;

import java.util.List;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

public interface ChatRepository {
    Single<List<ChatPreview>> getChatPreviews(String currentUserId);
    LiveData<List<Message>> getMessages(String conversationId);
    Completable sendMessage(Message message);
    String getConversationId(String user1, String user2);
}
