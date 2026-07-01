package com.example.studentfood.domain.repository;

import com.example.studentfood.domain.model.Notification;

import java.util.List;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

public interface NotificationRepository {

    Completable insertAll(List<Notification> notifications);

    Single<List<Notification>> getByUser(String userId);

    Single<Integer> getUnreadCount(String userId);

    Single<Integer> countByUser(String userId);

    Completable markAsRead(String notificationId);

    Completable markAllAsRead(String userId);

    Completable deleteById(String notificationId);
}
