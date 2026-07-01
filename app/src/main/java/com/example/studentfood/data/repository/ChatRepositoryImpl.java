package com.example.studentfood.data.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.example.studentfood.data.local.dao.ConversationDao;
import com.example.studentfood.data.local.dao.ConversationMemberDao;
import com.example.studentfood.data.local.dao.MessageDao;
import com.example.studentfood.data.local.dao.UserDao;
import com.example.studentfood.data.local.entity.ConversationMemberEntity;
import com.example.studentfood.data.local.entity.MessageEntity;
import com.example.studentfood.data.local.entity.UserEntity;
import com.example.studentfood.data.local.mapper.MessageMapper;
import com.example.studentfood.domain.model.ChatPreview;
import com.example.studentfood.domain.model.Message;
import com.example.studentfood.domain.repository.ChatRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ChatRepositoryImpl implements ChatRepository {

    private final MessageDao messageDao;
    private final ConversationDao conversationDao;
    private final ConversationMemberDao memberDao;
    private final UserDao userDao;
    private final ExecutorService executorService;

    public ChatRepositoryImpl(MessageDao messageDao, ConversationDao conversationDao, ConversationMemberDao memberDao, UserDao userDao) {
        this.messageDao = messageDao;
        this.conversationDao = conversationDao;
        this.memberDao = memberDao;
        this.userDao = userDao;
        this.executorService = Executors.newSingleThreadExecutor();
    }

    @Override
    public LiveData<List<ChatPreview>> getChatPreviews(String currentUserId) {
        MutableLiveData<List<ChatPreview>> liveData = new MutableLiveData<>();
        executorService.execute(() -> {
            List<ChatPreview> previews = new ArrayList<>();
            List<ConversationMemberEntity> userConvs = memberDao.getConversationsByUser(currentUserId);
            
            for (ConversationMemberEntity member : userConvs) {
                String convId = member.getConversationId();
                
                // Get other member(s)
                List<ConversationMemberEntity> allMembers = memberDao.getMembersByConversation(convId);
                String otherUserId = null;
                for (ConversationMemberEntity m : allMembers) {
                    if (!m.getUserId().equals(currentUserId)) {
                        otherUserId = m.getUserId();
                        break;
                    }
                }
                
                if (otherUserId == null) continue;
                
                UserEntity otherUser = userDao.getById(otherUserId);
                // Get latest message
                List<MessageEntity> messages = messageDao.getByConversationWithPagination(convId, 1, 0);
                MessageEntity lastMsg = (messages != null && !messages.isEmpty()) ? messages.get(0) : null;
                
                int unreadCount = messageDao.getUnreadCount(convId, currentUserId);
                
                ChatPreview preview = new ChatPreview();
                preview.setUserId(otherUserId);
                preview.setUserName(otherUser != null ? otherUser.getFullName() : "Người dùng");
                preview.setUserAvatar(otherUser != null ? otherUser.getAvatar() : "");
                preview.setLastMessage(lastMsg != null ? lastMsg.getContent() : "");
                preview.setTimestamp(lastMsg != null ? lastMsg.getCreatedAt() : member.getJoinedAt());
                preview.setUnreadCount(unreadCount);
                
                previews.add(preview);
            }
            
            // Sort by timestamp descending
            previews.sort((a, b) -> Long.compare(b.getLastMessageTimestamp(), a.getLastMessageTimestamp()));
            liveData.postValue(previews);
        });
        
        return liveData;
    }

    @Override
    public LiveData<List<Message>> getMessages(String conversationId) {
        return Transformations.map(messageDao.getByConversationId(conversationId), entities -> {
            List<Message> domainMessages = new ArrayList<>();
            for (MessageEntity entity : entities) {
                domainMessages.add(MessageMapper.toDomain(entity));
            }
            return domainMessages;
        });
    }

    @Override
    public void sendMessage(Message message) {
        executorService.execute(() -> {
            messageDao.insert(MessageMapper.toEntity(message));
            // Update conversation timestamp
            conversationDao.updateTimestamp(message.getConversationId(), message.getCreatedAt());
        });
    }

    @Override
    public String getConversationId(String user1, String user2) {
        List<String> ids = new ArrayList<>();
        ids.add(user1);
        ids.add(user2);
        Collections.sort(ids);
        return "conv_" + ids.get(0) + "_" + ids.get(1);
    }
}
