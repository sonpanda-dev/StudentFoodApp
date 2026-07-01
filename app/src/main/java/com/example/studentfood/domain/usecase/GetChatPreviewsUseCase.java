package com.example.studentfood.domain.usecase;

import androidx.lifecycle.LiveData;
import com.example.studentfood.domain.model.ChatPreview;
import com.example.studentfood.domain.repository.ChatRepository;
import java.util.List;

public class GetChatPreviewsUseCase {
    private final ChatRepository repository;

    public GetChatPreviewsUseCase(ChatRepository repository) {
        this.repository = repository;
    }

    public LiveData<List<ChatPreview>> execute(String currentUserId) {
        return repository.getChatPreviews(currentUserId);
    }
}
