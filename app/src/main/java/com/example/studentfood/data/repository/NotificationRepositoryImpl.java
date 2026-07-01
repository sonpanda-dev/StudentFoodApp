package com.example.studentfood.data.repository;

import com.example.studentfood.data.local.dao.NotificationDao;
import com.example.studentfood.data.local.mapper.NotificationMapper;
import com.example.studentfood.domain.model.Notification;
import com.example.studentfood.domain.repository.NotificationRepository;

import java.util.List;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

public class NotificationRepositoryImpl implements NotificationRepository {

    private final NotificationDao dao;

    public NotificationRepositoryImpl(NotificationDao dao) {
        this.dao = dao;
    }

    @Override
    public Completable insertAll(List<Notification> notifications) {
        return Completable.fromAction(() -> {
            if (notifications == null || notifications.isEmpty()) return;
            dao.insertAll(NotificationMapper.toEntityList(notifications));
        });
    }

    @Override
    public Single<List<Notification>> getByUser(String userId) {
        return Single.fromCallable(() ->
                NotificationMapper.toDomainList(dao.getNotificationsByUser(userId)));
    }

    @Override
    public Single<Integer> getUnreadCount(String userId) {
        return Single.fromCallable(() -> dao.getUnreadCount(userId));
    }

    @Override
    public Single<Integer> countByUser(String userId) {
        return Single.fromCallable(() -> dao.countByUser(userId));
    }

    @Override
    public Completable markAsRead(String notificationId) {
        return Completable.fromAction(() -> dao.markAsRead(notificationId));
    }

    @Override
    public Completable markAllAsRead(String userId) {
        return Completable.fromAction(() -> dao.markAllAsRead(userId));
    }

    @Override
    public Completable deleteById(String notificationId) {
        return Completable.fromAction(() -> dao.deleteById(notificationId));
    }
}
