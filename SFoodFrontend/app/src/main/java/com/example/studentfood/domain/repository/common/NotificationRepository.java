package com.example.studentfood.domain.repository.common;

import com.example.studentfood.domain.model.common.Notification;

import java.util.List;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;

public interface NotificationRepository {

    Completable insert(Notification notification);

    Completable createNotification(Notification notification);

    void startRealtimeSync(String userId);

    void stopRealtimeSync();

    Completable insertAll(List<Notification> notifications);

    Observable<List<Notification>> getByUser(String userId);

    Single<Integer> getUnreadCount(String userId);

    Observable<Integer> observeUnreadCount(String userId);

    Single<Integer> countByUser(String userId);

    Completable markAsRead(String notificationId);

    Completable markAllAsRead(String userId);

    Completable deleteById(String notificationId);
}
