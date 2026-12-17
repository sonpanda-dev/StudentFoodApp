package com.example.studentfood.data.repository.user;

import com.example.studentfood.data.remote.api.FriendApiService;
import com.example.studentfood.domain.model.user.Friend;
import com.example.studentfood.domain.model.user.FriendStatus;
import com.example.studentfood.domain.model.user.User;
import com.example.studentfood.domain.repository.user.FriendRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.schedulers.Schedulers;
import io.reactivex.rxjava3.subjects.BehaviorSubject;

@Singleton
public class FriendRepositoryImpl implements FriendRepository {

    private final FriendApiService friendApiService;
    private final Map<String, BehaviorSubject<FriendStatus>> statusSubjects = new ConcurrentHashMap<>();
    private final Map<String, BehaviorSubject<List<Friend>>> friendsSubjects = new ConcurrentHashMap<>();

    @Inject
    public FriendRepositoryImpl(FriendApiService friendApiService) {
        this.friendApiService = friendApiService;
    }

    @Override
    public Observable<List<Friend>> getFriends(String myUserId) {
        String key = myUserId != null ? myUserId : "";
        BehaviorSubject<List<Friend>> subject = friendsSubjects.computeIfAbsent(
                key,
                k -> BehaviorSubject.createDefault(Collections.emptyList())
        );

        if (myUserId != null && !myUserId.isEmpty()) {
            friendApiService.getFriends()
                    .subscribeOn(Schedulers.io())
                    .subscribe(res -> {
                        if (res != null && res.isSuccess() && res.getData() != null) {
                            List<Friend> friends = new ArrayList<>();
                            for (Map<String, Object> m : res.getData()) {
                                String fId = m.get("friendId") != null ? String.valueOf(m.get("friendId")) : "";
                                String fName = m.get("friendName") != null ? String.valueOf(m.get("friendName")) : "Bạn bè";
                                String fAvatar = m.get("friendAvatarUrl") != null ? String.valueOf(m.get("friendAvatarUrl")) : null;
                                long establishedAt = (m.get("establishedAt") instanceof Number)
                                        ? ((Number) m.get("establishedAt")).longValue()
                                        : System.currentTimeMillis();
                                friends.add(new Friend(fId, fName, fAvatar, establishedAt));
                            }
                            subject.onNext(friends);
                        }
                    }, err -> {});
        }
        return subject.subscribeOn(Schedulers.io());
    }

    @Override
    public Observable<FriendStatus> observeStatus(String myUserId, String otherUserId) {
        String pairKey = pairKey(myUserId, otherUserId);
        BehaviorSubject<FriendStatus> subject = statusSubjects.computeIfAbsent(
                pairKey,
                k -> BehaviorSubject.createDefault(FriendStatus.NONE)
        );

        if (myUserId != null && !myUserId.isEmpty() && otherUserId != null && !otherUserId.isEmpty()) {
            friendApiService.getStatus(otherUserId)
                    .subscribeOn(Schedulers.io())
                    .subscribe(res -> {
                        if (res != null && res.isSuccess() && res.getData() != null) {
                            String st = String.valueOf(res.getData().get("friendStatus"));
                            try {
                                FriendStatus fs = FriendStatus.valueOf(st);
                                subject.onNext(fs);
                            } catch (Exception ignored) {}
                        }
                    }, err -> {});
        }

        return subject.subscribeOn(Schedulers.io());
    }

    @Override
    public Completable sendRequest(User me, String toUserId) {
        return friendApiService.sendRequest(toUserId)
                .ignoreElement()
                .onErrorComplete()
                .andThen(Completable.fromAction(() -> {
                    String myId = me != null ? me.userId : "";
                    String pairKey = pairKey(myId, toUserId);
                    BehaviorSubject<FriendStatus> subject = statusSubjects.computeIfAbsent(
                            pairKey,
                            k -> BehaviorSubject.createDefault(FriendStatus.NONE)
                    );
                    subject.onNext(FriendStatus.REQUEST_SENT);
                }))
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Completable acceptRequest(User me, String requesterId) {
        return friendApiService.acceptRequest(requesterId)
                .ignoreElement()
                .onErrorComplete()
                .andThen(Completable.fromAction(() -> {
                    String myId = me != null ? me.userId : "";
                    String pairKey = pairKey(myId, requesterId);
                    BehaviorSubject<FriendStatus> subject = statusSubjects.computeIfAbsent(
                            pairKey,
                            k -> BehaviorSubject.createDefault(FriendStatus.NONE)
                    );
                    subject.onNext(FriendStatus.FRIENDS);

                    BehaviorSubject<List<Friend>> friendsSubject = friendsSubjects.get(myId);
                    if (friendsSubject != null && requesterId != null) {
                        List<Friend> current = friendsSubject.getValue();
                        List<Friend> updated = current != null ? new ArrayList<>(current) : new ArrayList<>();
                        Friend newFriend = new Friend(requesterId, "Bạn bè", null, System.currentTimeMillis());
                        if (!updated.contains(newFriend)) {
                            updated.add(newFriend);
                            friendsSubject.onNext(updated);
                        }
                    }
                }))
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Completable removeRelation(String myUserId, String otherUserId) {
        return friendApiService.removeRelation(otherUserId)
                .onErrorComplete()
                .doOnComplete(() -> {
                    String pairKey = pairKey(myUserId, otherUserId);
                    BehaviorSubject<FriendStatus> subject = statusSubjects.computeIfAbsent(
                            pairKey,
                            k -> BehaviorSubject.createDefault(FriendStatus.NONE)
                    );
                    subject.onNext(FriendStatus.NONE);

                    if (myUserId != null && otherUserId != null) {
                        BehaviorSubject<List<Friend>> friendsSubject = friendsSubjects.get(myUserId);
                        if (friendsSubject != null && friendsSubject.getValue() != null) {
                            List<Friend> updated = new ArrayList<>();
                            for (Friend f : friendsSubject.getValue()) {
                                if (!otherUserId.equals(f.userId)) {
                                    updated.add(f);
                                }
                            }
                            friendsSubject.onNext(updated);
                        }
                    }
                })
                .subscribeOn(Schedulers.io());
    }

    private String pairKey(String u1, String u2) {
        if (u1 == null) u1 = "";
        if (u2 == null) u2 = "";
        return (u1.compareTo(u2) < 0) ? u1 + "_" + u2 : u2 + "_" + u1;
    }
}
