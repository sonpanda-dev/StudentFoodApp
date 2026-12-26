package com.example.studentfood.data.repository.community;

import android.content.Context;
import android.text.TextUtils;
import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.studentfood.core.common.AppSchedulers;
import com.example.studentfood.data.remote.datasource.ChatRemoteDataSource;
import com.example.studentfood.data.remote.datasource.FoodBuddyRemoteDataSource;
import com.example.studentfood.domain.model.community.FoodBuddyRequest;
import com.example.studentfood.domain.model.community.FoodieMeetup;
import com.example.studentfood.domain.model.community.FoodieSquadMember;
import com.example.studentfood.domain.model.chat.Message;
import com.example.studentfood.domain.model.place.Place;
import com.example.studentfood.domain.model.user.User;
import com.example.studentfood.domain.repository.chat.ChatRepository;
import com.example.studentfood.domain.repository.community.FoodieSquadRepository;
import com.example.studentfood.domain.repository.place.PlaceRepository;
import com.example.studentfood.domain.repository.user.UserRepository;
import com.example.studentfood.feature.community.friends.FoodieSquad;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import javax.inject.Inject;
import javax.inject.Singleton;

import dagger.hilt.android.qualifiers.ApplicationContext;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

@Singleton
public class FoodieSquadRepositoryImpl implements FoodieSquadRepository {

    private static final String TAG = "FoodieSquadRepo";

    private final Context context;
    private final UserRepository userRepository;
    private final PlaceRepository placeRepository;
    private final ChatRepository chatRepository;
    private final FoodBuddyRemoteDataSource foodBuddyRemoteDataSource;
    private final ChatRemoteDataSource chatRemoteDataSource;

    private final List<FoodieSquad> squadsCache = new ArrayList<>();
    private final Map<String, List<FoodieMeetup>> meetupsCache = new HashMap<>();
    private final List<FoodBuddyRequest> foodBuddyRequestsCache = new ArrayList<>();
    private final Map<String, MutableLiveData<List<Message>>> squadMessagesLiveMap = new HashMap<>();

    @Inject
    public FoodieSquadRepositoryImpl(
            @ApplicationContext Context context,
            UserRepository userRepository,
            PlaceRepository placeRepository,
            ChatRepository chatRepository,
            FoodBuddyRemoteDataSource foodBuddyRemoteDataSource,
            ChatRemoteDataSource chatRemoteDataSource
    ) {
        this.context = context;
        this.userRepository = userRepository;
        this.placeRepository = placeRepository;
        this.chatRepository = chatRepository;
        this.foodBuddyRemoteDataSource = foodBuddyRemoteDataSource;
        this.chatRemoteDataSource = chatRemoteDataSource;
    }

    // ========================== SQUAD ==========================

    @Override
    public Single<List<FoodieSquad>> getAllSquads() {
        return foodBuddyRemoteDataSource.getSquads(0, 50, null, null)
                .map(pageRes -> {
                    List<FoodieSquad> list = new ArrayList<>();
                    if (pageRes != null && pageRes.getContent() != null) {
                        for (Map<String, Object> map : pageRes.getContent()) {
                            String id = String.valueOf(map.get("squadId"));
                            String name = String.valueOf(map.get("name"));
                            String emoji = map.get("emoji") != null ? String.valueOf(map.get("emoji")) : "🍲";
                            String desc = map.get("description") != null ? String.valueOf(map.get("description")) : "";
                            int count = 0;
                            if (map.get("memberCount") != null) {
                                try { count = ((Number) map.get("memberCount")).intValue(); } catch (Exception ignored) {}
                            }
                            boolean isJoined = Boolean.TRUE.equals(map.get("isJoined"));
                            String cat = map.get("category") != null ? String.valueOf(map.get("category")) : "Ẩm thực";
                            String loc = map.get("location") != null ? String.valueOf(map.get("location")) : "Hà Nội";
                            list.add(new FoodieSquad(id, name, emoji, desc, count, isJoined, cat, loc));
                        }
                    }
                    squadsCache.clear();
                    squadsCache.addAll(list);
                    return list;
                })
                .onErrorResumeNext(err -> {
                    Log.w(TAG, "Lỗi gọi backend squads: " + err.getMessage());
                    return Single.just(new ArrayList<>(squadsCache));
                })
                .subscribeOn(AppSchedulers.io());
    }

    @Override
    public Single<FoodieSquad> getSquadById(String squadId) {
        return Single.fromCallable(() -> {
            for (FoodieSquad squad : squadsCache) {
                if (squad.id.equals(squadId)) {
                    return squad;
                }
            }
            return squadsCache.isEmpty() ? new FoodieSquad("sq_1", "Hội mê đồ nướng Cầu Giấy", "🍢", "Săn buffet nướng giá sinh viên", 48, true) : squadsCache.get(0);
        }).subscribeOn(AppSchedulers.io());
    }

    @Override
    public Single<FoodieSquad> createSquad(String name, String emoji, String description, String category, String location) {
        Map<String, Object> req = new HashMap<>();
        req.put("name", name);
        req.put("emoji", emoji);
        req.put("description", description);
        req.put("category", category);
        req.put("location", location);

        return foodBuddyRemoteDataSource.createSquad(req)
                .map(map -> {
                    String id = map.get("squadId") != null ? String.valueOf(map.get("squadId")) : "sq_" + (squadsCache.size() + 1);
                    FoodieSquad squad = new FoodieSquad(id, name, emoji, description, 1, true,
                            !TextUtils.isEmpty(category) ? category : "Ẩm thực",
                            !TextUtils.isEmpty(location) ? location : "Hà Nội");
                    squadsCache.add(0, squad);
                    meetupsCache.put(id, new ArrayList<>());
                    return squad;
                })
                .onErrorResumeNext(err -> Single.fromCallable(() -> {
                    String newId = "sq_" + (squadsCache.size() + 1);
                    FoodieSquad squad = new FoodieSquad(newId, name, emoji, description, 1, true,
                            !TextUtils.isEmpty(category) ? category : "Ẩm thực",
                            !TextUtils.isEmpty(location) ? location : "Hà Nội");
                    squadsCache.add(0, squad);
                    meetupsCache.put(newId, new ArrayList<>());
                    return squad;
                }))
                .subscribeOn(AppSchedulers.io());
    }

    @Override
    public Single<Boolean> toggleJoinSquad(String squadId, String userId) {
        return foodBuddyRemoteDataSource.joinSquad(squadId)
                .ignoreElement()
                .onErrorComplete()
                .andThen(Single.fromCallable(() -> {
                    for (FoodieSquad squad : squadsCache) {
                        if (squad.id.equals(squadId)) {
                            boolean newState = !squad.isJoined;
                            squad.isJoined = newState;
                            squad.memberCount = squad.memberCount + (newState ? 1 : -1);
                            return newState;
                        }
                    }
                    return true;
                }))
                .subscribeOn(AppSchedulers.io());
    }

    @Override
    public Single<List<FoodieSquadMember>> getSquadMembers(String squadId) {
        return foodBuddyRemoteDataSource.getSquadMembers(squadId)
                .map(list -> {
                    List<FoodieSquadMember> members = new ArrayList<>();
                    if (list != null) {
                        for (Map<String, Object> map : list) {
                            String uid = map.get("userId") != null ? String.valueOf(map.get("userId")) : "";
                            String uname = map.get("userName") != null ? String.valueOf(map.get("userName")) : "Thành viên";
                            String uavatar = map.get("userAvatar") != null ? String.valueOf(map.get("userAvatar")) : "";
                            String uni = map.get("universityName") != null ? String.valueOf(map.get("universityName")) : "";
                            String role = map.get("role") != null ? String.valueOf(map.get("role")) : "Thành viên";
                            int reviews = map.get("reviewCount") instanceof Number ? ((Number) map.get("reviewCount")).intValue() : 0;
                            boolean isLeader = "LEADER".equalsIgnoreCase(role);
                            members.add(new FoodieSquadMember(uid, uname, uavatar, uni, role, reviews, isLeader));
                        }
                    }
                    return members;
                })
                .onErrorResumeNext(err -> Single.just(Collections.<FoodieSquadMember>emptyList()))
                .subscribeOn(AppSchedulers.io());
    }

    @Override
    public Single<List<Place>> getSquadTopPlaces(String squadId) {
        return placeRepository.getTopRated(5);
    }

    // ========================== KÈO ĐI ĂN (MEETUPS) ==========================

    @Override
    public Single<List<FoodieMeetup>> getSquadMeetups(String squadId) {
        return foodBuddyRemoteDataSource.getSquadMeetups(squadId)
                .map(list -> {
                    List<FoodieMeetup> result = new ArrayList<>();
                    if (list != null) {
                        for (Map<String, Object> map : list) {
                            String mid = String.valueOf(map.get("meetupId"));
                            String sqId = map.get("squadId") != null ? String.valueOf(map.get("squadId")) : squadId;
                            String sqName = map.get("squadName") != null ? String.valueOf(map.get("squadName")) : "";
                            String title = map.get("title") != null ? String.valueOf(map.get("title")) : "";
                            String hostId = map.get("hostId") != null ? String.valueOf(map.get("hostId")) : "";
                            String hostName = map.get("hostName") != null ? String.valueOf(map.get("hostName")) : "Chủ kèo";
                            String hostAvatar = map.get("hostAvatar") != null ? String.valueOf(map.get("hostAvatar")) : "";
                            String hostUni = map.get("hostUniversity") != null ? String.valueOf(map.get("hostUniversity")) : "";
                            String pId = map.get("restaurantId") != null ? String.valueOf(map.get("restaurantId")) : "";
                            String pName = map.get("restaurantName") != null ? String.valueOf(map.get("restaurantName")) : "";
                            String pAddr = map.get("restaurantAddress") != null ? String.valueOf(map.get("restaurantAddress")) : "";
                            String time = map.get("meetupTime") != null ? String.valueOf(map.get("meetupTime")) : "";
                            int max = map.get("maxParticipants") instanceof Number ? ((Number) map.get("maxParticipants")).intValue() : 4;
                            FoodieMeetup meetup = new FoodieMeetup(mid, sqId, sqName, title, hostId, hostName, hostAvatar, hostUni, pId, pName, pAddr, time, max);
                            result.add(meetup);
                        }
                    }
                    meetupsCache.put(squadId, result);
                    return result;
                })
                .onErrorResumeNext(err -> Single.just(Collections.<FoodieMeetup>emptyList()))
                .subscribeOn(AppSchedulers.io());
    }

    @Override
    public Single<FoodieMeetup> createMeetup(FoodieMeetup meetup) {
        Map<String, Object> req = new HashMap<>();
        req.put("title", meetup.title);
        req.put("restaurantName", meetup.getRestaurantName());
        req.put("restaurantAddress", meetup.getRestaurantAddress());
        req.put("meetupTime", meetup.getMeetupTime());
        req.put("maxParticipants", meetup.getMaxParticipants());

        return foodBuddyRemoteDataSource.createSquadMeetup(meetup.squadId, req)
                .map(res -> {
                    if (res != null && res.containsKey("meetupId")) {
                        meetup.setMeetupId(String.valueOf(res.get("meetupId")));
                    } else if (meetup.getMeetupId() == null || meetup.getMeetupId().trim().isEmpty()) {
                        meetup.setMeetupId("meetup_" + UUID.randomUUID().toString().substring(0, 8));
                    }
                    meetupsCache.computeIfAbsent(meetup.squadId, k -> new ArrayList<>()).add(0, meetup);
                    return meetup;
                })
                .subscribeOn(AppSchedulers.io());
    }

    @Override
    public Single<FoodieMeetup> toggleJoinMeetup(String meetupId, String userId, String userName, String userAvatar) {
        return foodBuddyRemoteDataSource.joinMeetup(meetupId)
                .ignoreElement()
                .onErrorComplete()
                .andThen(Single.fromCallable(() -> {
                    for (List<FoodieMeetup> list : meetupsCache.values()) {
                        for (FoodieMeetup m : list) {
                            if (m.getMeetupId().equals(meetupId)) {
                                if (m.isJoined()) {
                                    m.removeParticipant(userId);
                                } else {
                                    m.addParticipant(userId, userName, userAvatar);
                                }
                                return m;
                            }
                        }
                    }
                    throw new IllegalArgumentException("Không tìm thấy kèo: " + meetupId);
                }))
                .subscribeOn(AppSchedulers.io());
    }

    // ========================== FOOD BUDDY ==========================

    @Override
    public Single<List<FoodBuddyRequest>> getFoodBuddyRequests(String universityFilter) {
        return foodBuddyRemoteDataSource.getFoodBuddyRequests(0, 50, universityFilter, null)
                .map(pageRes -> {
                    List<FoodBuddyRequest> list = new ArrayList<>();
                    if (pageRes != null && pageRes.getContent() != null) {
                        for (Map<String, Object> map : pageRes.getContent()) {
                            String id = String.valueOf(map.get("requestId"));
                            String uid = map.get("userId") != null ? String.valueOf(map.get("userId")) : "";
                            String uname = map.get("userName") != null ? String.valueOf(map.get("userName")) : "Sinh viên";
                            String uavatar = map.get("userAvatar") != null ? String.valueOf(map.get("userAvatar")) : "";
                            String unameStr = map.get("universityName") != null ? String.valueOf(map.get("universityName")) : "";
                            String meal = map.get("mealType") != null ? String.valueOf(map.get("mealType")) : "LUNCH";
                            String msg = map.get("message") != null ? String.valueOf(map.get("message")) : "";
                            String loc = map.get("location") != null ? String.valueOf(map.get("location")) : "";

                            FoodBuddyRequest fb = new FoodBuddyRequest(id, uid, uname, uavatar, unameStr, meal, msg, loc);
                            if (map.get("status") != null) {
                                fb.setStatus(String.valueOf(map.get("status")));
                            }
                            if (map.get("interestedCount") instanceof Number) {
                                fb.setInterestedCount(((Number) map.get("interestedCount")).intValue());
                            }
                            if (Boolean.TRUE.equals(map.get("interested")) || Boolean.TRUE.equals(map.get("isInterested"))) {
                                fb.isInterested = true;
                            }
                            if (map.get("myInterestStatus") != null && !"null".equals(String.valueOf(map.get("myInterestStatus")))) {
                                fb.myInterestStatus = String.valueOf(map.get("myInterestStatus"));
                            }
                            if (map.get("pendingCount") instanceof Number) {
                                fb.pendingCount = ((Number) map.get("pendingCount")).intValue();
                            }
                            if (map.get("acceptedCount") instanceof Number) {
                                fb.acceptedCount = ((Number) map.get("acceptedCount")).intValue();
                            }
                            if (map.get("tempConversationId") != null && !"null".equals(String.valueOf(map.get("tempConversationId")))) {
                                fb.tempConversationId = String.valueOf(map.get("tempConversationId"));
                            }
                            if (Boolean.TRUE.equals(map.get("canAccessGroupChat"))) {
                                fb.canAccessGroupChat = true;
                            }
                            list.add(fb);
                        }
                    }
                    foodBuddyRequestsCache.clear();
                    foodBuddyRequestsCache.addAll(list);
                    return list;
                })
                .onErrorResumeNext(err -> Single.just(new ArrayList<>(foodBuddyRequestsCache)))
                .subscribeOn(AppSchedulers.io());
    }

    @Override
    public Single<FoodBuddyRequest> createFoodBuddyRequest(FoodBuddyRequest request) {
        Map<String, Object> req = new HashMap<>();
        req.put("mealType", request.mealType);
        req.put("message", request.message);
        req.put("location", request.location);

        return foodBuddyRemoteDataSource.createFoodBuddyRequest(req)
                .map(res -> {
                    if (res != null && res.containsKey("requestId")) {
                        request.id = String.valueOf(res.get("requestId"));
                    } else if (request.id == null || request.id.trim().isEmpty()) {
                        request.id = "fb_" + UUID.randomUUID().toString().substring(0, 8);
                    }
                    request.createdAt = System.currentTimeMillis();
                    foodBuddyRequestsCache.add(0, request);
                    return request;
                })
                .subscribeOn(AppSchedulers.io());
    }

    @Override
    public Single<FoodBuddyRequest> toggleFoodBuddyInterest(String requestId, String userId, String userName) {
        Map<String, Object> req = new HashMap<>();
        req.put("userId", userId);
        req.put("userName", userName);

        return foodBuddyRemoteDataSource.expressInterest(requestId, req)
                .map(res -> {
                    for (FoodBuddyRequest fb : foodBuddyRequestsCache) {
                        if (fb.id.equals(requestId)) {
                            Object interestedObj = res != null ? (res.containsKey("isInterested") ? res.get("isInterested") : res.get("interested")) : null;
                            if (interestedObj instanceof Boolean) {
                                boolean serverInterested = (Boolean) interestedObj;
                                boolean localContains = fb.getInterestedUserIds() != null
                                        && fb.getInterestedUserIds().contains(userId);
                                if (serverInterested != localContains) {
                                    fb.toggleInterest(userId, userName);
                                }
                                fb.isInterested = serverInterested;
                                fb.myInterestStatus = serverInterested ? "PENDING" : null;
                                if (!serverInterested) {
                                    fb.canAccessGroupChat = false;
                                }
                            } else {
                                boolean nowInterested = fb.toggleInterest(userId, userName);
                                fb.isInterested = nowInterested;
                                fb.myInterestStatus = nowInterested ? "PENDING" : null;
                            }
                            Object countObj = res != null ? res.get("interestedCount") : null;
                            if (countObj instanceof Number) {
                                fb.setInterestedCount(((Number) countObj).intValue());
                            }
                            return fb;
                        }
                    }
                    throw new IllegalArgumentException("Không tìm thấy yêu cầu tìm bạn: " + requestId);
                })
                .subscribeOn(AppSchedulers.io());
    }

    // ========================== SQUAD CHAT ==========================

    @Override
    public LiveData<List<Message>> getSquadMessages(String squadId) {
        String conversationId = "squad_" + squadId;
        return squadMessagesLiveMap.computeIfAbsent(conversationId, k -> {
            MutableLiveData<List<Message>> ld = new MutableLiveData<>(new ArrayList<>());
            loadSeedMessagesForSquad(squadId, ld);
            return ld;
        });
    }

    private void loadSeedMessagesForSquad(String squadId, MutableLiveData<List<Message>> liveData) {
        chatRemoteDataSource.getSquadMessages(squadId, 0, 50)
                .map(pageRes -> {
                    List<Message> msgs = new ArrayList<>();
                    if (pageRes != null && pageRes.getContent() != null) {
                        for (Map<String, Object> map : pageRes.getContent()) {
                            Message msg = new Message();
                            msg.messageId = String.valueOf(map.get("messageId"));
                            msg.conversationId = "squad_" + squadId;
                            if (map.get("senderId") != null) msg.senderId = String.valueOf(map.get("senderId"));
                            if (map.get("content") != null) msg.content = String.valueOf(map.get("content"));
                            msg.isRead = true;
                            msgs.add(msg);
                        }
                    }
                    return msgs;
                })
                .observeOn(AppSchedulers.main())
                .subscribe(remoteMsgs -> {
                    liveData.setValue(remoteMsgs != null ? remoteMsgs : new ArrayList<>());
                }, err -> {
                    Log.w(TAG, "Lỗi tải tin nhắn nhóm: " + err.getMessage());
                    if (liveData.getValue() == null) {
                        liveData.setValue(new ArrayList<>());
                    }
                });
    }

    @Override
    public Completable sendSquadMessage(String squadId, String senderId, String senderName, String content) {
        Map<String, Object> req = new HashMap<>();
        req.put("content", content);

        return chatRemoteDataSource.sendSquadMessage(squadId, req)
                .flatMapCompletable(res -> Completable.fromAction(() -> {
                    String convId = "squad_" + squadId;
                    Message message = new Message();
                    String msgId = (res != null && res.get("messageId") != null) ? String.valueOf(res.get("messageId")) : UUID.randomUUID().toString();
                    message.messageId = msgId;
                    message.conversationId = convId;
                    message.senderId = senderId;
                    message.recipientId = convId;
                    message.content = content;

                    long createdAt = System.currentTimeMillis();
                    if (res != null && res.get("createdAt") != null) {
                        Object c = res.get("createdAt");
                        if (c instanceof Number) {
                            createdAt = ((Number) c).longValue();
                        } else if (c instanceof String) {
                            try {
                                createdAt = java.time.Instant.parse((String) c).toEpochMilli();
                            } catch (Exception ignored) {}
                        }
                    }
                    message.createdAt = createdAt;
                    message.isRead = true;
                    message.type = Message.MessageType.TEXT;

                    MutableLiveData<List<Message>> liveData = squadMessagesLiveMap.get(convId);
                    if (liveData != null) {
                        List<Message> current = liveData.getValue();
                        List<Message> updated = current != null ? new ArrayList<>(current) : new ArrayList<>();
                        updated.add(message);
                        liveData.postValue(updated);
                    }
                }))
                .subscribeOn(AppSchedulers.io());
    }
}
