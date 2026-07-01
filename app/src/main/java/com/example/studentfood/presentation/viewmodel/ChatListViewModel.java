package com.example.studentfood.presentation.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;
import com.example.studentfood.domain.model.ChatPreview;
import com.example.studentfood.domain.usecase.GetChatPreviewsUseCase;
import java.util.List;

public class ChatListViewModel extends ViewModel {
    private final GetChatPreviewsUseCase getChatPreviewsUseCase;
    private LiveData<List<ChatPreview>> chatPreviews;

    public ChatListViewModel(GetChatPreviewsUseCase getChatPreviewsUseCase) {
        this.getChatPreviewsUseCase = getChatPreviewsUseCase;
    }

    public LiveData<List<ChatPreview>> getChatPreviews(String currentUserId) {
        if (chatPreviews == null) {
            chatPreviews = getChatPreviewsUseCase.execute(currentUserId);
        }
        return chatPreviews;
    }
}
