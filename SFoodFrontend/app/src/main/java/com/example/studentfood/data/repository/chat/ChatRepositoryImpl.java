package com.example.studentfood.data.repository.chat;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.studentfood.data.remote.datasource.ChatRemoteDataSource;
import com.example.studentfood.domain.model.chat.ChatPreview;
import com.example.studentfood.domain.model.chat.Message;
import com.example.studentfood.domain.repository.chat.ChatRepository;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;

@Singleton
public class ChatRepositoryImpl implements ChatRepository {
    private static final String TAG = "ChatRepositoryImpl";

    private final ChatRemoteDataSource chatRemoteDataSource;

    private final Map<String, MutableLiveData<List<Message>>> liveDataMap = new ConcurrentHashMap<>();

    @Inject
    public ChatRepositoryImpl(ChatRemoteDataSource chatRemoteDataSource) {
        this.chatRemoteDataSource = chatRemoteDataSource;
    }

    @Override
    public Single<List<ChatPreview>> getChatPreviews(String currentUserId) {
        return chatRemoteDataSource.getConversations()
                .map(list -> {
                    List<ChatPreview> previews = new ArrayList<>();
                    if (list != null) {
                        for (Map<String, Object> map : list) {
                            ChatPreview p = new ChatPreview();
                            if (map.get("otherUserId") != null) p.userId = String.valueOf(map.get("otherUserId"));
                            else if (map.get("conversationId") != null) p.userId = String.valueOf(map.get("conversationId"));
                            if (map.get("otherUserName") != null) p.userName = String.valueOf(map.get("otherUserName"));
                            if (map.get("otherUserAvatar") != null) p.userAvatar = String.valueOf(map.get("otherUserAvatar"));
                            if (map.get("lastMessage") != null) p.lastMessage = String.valueOf(map.get("lastMessage"));
                            if (map.get("unreadCount") != null) {
                                try {
                                    p.unreadCount = Double.valueOf(String.valueOf(map.get("unreadCount"))).intValue();
                                } catch (Exception ignored) {}
                            }
                            Object timeObj = map.get("lastMessageTime");
                            if (timeObj instanceof Number) {
                                p.setTimestamp(((Number) timeObj).longValue());
                            } else if (timeObj instanceof String) {
                                try {
                                    p.setTimestamp(Instant.parse((String) timeObj).toEpochMilli());
                                } catch (Exception ignored) {}
                            }
                            previews.add(p);
                        }
                    }
                    return previews;
                })
                .onErrorReturnItem(Collections.emptyList())
                .subscribeOn(Schedulers.io());
    }

    @Override
    public LiveData<List<Message>> getMessages(String conversationId) {
        if (conversationId == null) conversationId = "";
        final String convId = conversationId;

        MutableLiveData<List<Message>> liveData = liveDataMap.computeIfAbsent(convId, k -> {
            MutableLiveData<List<Message>> data = new MutableLiveData<>();
            data.postValue(new ArrayList<>());
            return data;
        });

        fetchBackendMessages(convId, liveData);
        return liveData;
    }

    private void fetchBackendMessages(String conversationId, MutableLiveData<List<Message>> liveData) {
        chatRemoteDataSource.getMessages(conversationId, 0, 100)
                .subscribeOn(Schedulers.io())
                .subscribe(pageResponse -> {
                    if (pageResponse != null && pageResponse.getContent() != null && !pageResponse.getContent().isEmpty()) {
                        List<Message> backendList = new ArrayList<>();
                        for (Map<String, Object> map : pageResponse.getContent()) {
                            Message msg = mapBackendMessage(map);
                            if (msg != null) {
                                backendList.add(msg);
                            }
                        }
                        if (!backendList.isEmpty()) {
                            mergeAndPost(liveData, backendList);
                        }
                    }
                }, error -> Log.w(TAG, "Lỗi lấy tin nhắn từ backend: " + error.getMessage()));
    }

    private Message mapBackendMessage(Map<String, Object> map) {
        if (map == null) return null;
        Message msg = new Message();
        if (map.get("messageId") != null) msg.messageId = String.valueOf(map.get("messageId"));
        if (map.get("conversationId") != null) msg.conversationId = String.valueOf(map.get("conversationId"));
        if (map.get("senderId") != null) msg.senderId = String.valueOf(map.get("senderId"));
        if (map.get("recipientId") != null) msg.recipientId = String.valueOf(map.get("recipientId"));
        if (map.get("content") != null) msg.content = String.valueOf(map.get("content"));
        if (map.get("type") != null) {
            try {
                msg.type = Message.MessageType.valueOf(String.valueOf(map.get("type")));
            } catch (Exception e) {
                msg.type = Message.MessageType.TEXT;
            }
        }
        Object createdObj = map.get("createdAt");
        if (createdObj instanceof Number) {
            msg.createdAt = ((Number) createdObj).longValue();
        } else if (createdObj instanceof String) {
            try {
                msg.createdAt = Instant.parse((String) createdObj).toEpochMilli();
            } catch (Exception ignored) {}
        }
        return msg;
    }

    private void mergeAndPost(MutableLiveData<List<Message>> liveData, List<Message> incoming) {
        if (incoming == null || incoming.isEmpty()) return;
        List<Message> current = liveData.getValue();
        Map<String, Message> messageMap = new LinkedHashMap<>();

        if (current != null) {
            for (Message m : current) {
                if (m.messageId != null) messageMap.put(m.messageId, m);
            }
        }
        for (Message m : incoming) {
            if (m.messageId != null) messageMap.put(m.messageId, m);
        }

        List<Message> merged = new ArrayList<>(messageMap.values());
        Collections.sort(merged, Comparator.comparingLong(m -> m.createdAt));
        liveData.postValue(merged);
    }

    @Override
    public Completable sendMessage(Message message) {
        if (message == null || message.conversationId == null) return Completable.complete();

        Map<String, Object> req = new HashMap<>();
        req.put("content", message.content != null ? message.content : "");
        req.put("type", message.type != null ? message.type.name() : "TEXT");
        if (message.recipientId != null) req.put("recipientId", message.recipientId);

        return chatRemoteDataSource.sendMessage(message.conversationId, req)
                .doOnSuccess(resMap -> {
                    if (resMap != null) {
                        if (resMap.get("messageId") != null) {
                            message.messageId = String.valueOf(resMap.get("messageId"));
                        }
                        Object createdObj = resMap.get("createdAt");
                        if (createdObj instanceof Number) {
                            message.createdAt = ((Number) createdObj).longValue();
                        } else if (createdObj instanceof String) {
                            try {
                                message.createdAt = Instant.parse((String) createdObj).toEpochMilli();
                            } catch (Exception ignored) {}
                        }
                    }
                    MutableLiveData<List<Message>> live = liveDataMap.get(message.conversationId);
                    if (live != null) {
                        mergeAndPost(live, Collections.singletonList(message));
                    }
                })
                .ignoreElement()
                .onErrorComplete()
                .subscribeOn(Schedulers.io());
    }

    @Override
    public String getConversationId(String user1, String user2) {
        if (user1 == null || user2 == null || user1.trim().isEmpty() || user2.trim().isEmpty()) {
            return "";
        }
        return (user1.compareTo(user2) < 0) ? "conv_" + user1 + "_" + user2 : "conv_" + user2 + "_" + user1;
    }
}
