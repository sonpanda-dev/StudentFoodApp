package com.example.studentfood.data.remote.datasource;


import com.example.studentfood.data.mapper.NotificationBackendMapper;
import com.example.studentfood.data.remote.api.NotificationApiService;
import com.example.studentfood.domain.model.common.Notification;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

@Singleton
public class NotificationRemoteDataSource {

    private final NotificationApiService notificationApiService;

    @Inject
    public NotificationRemoteDataSource(NotificationApiService notificationApiService) {
        this.notificationApiService = notificationApiService;
    }

    public Single<List<Notification>> getMyNotifications(int page, int size) {
        return notificationApiService.getMyNotifications(page, size)
                .map(res -> {
                    if (res != null && res.isSuccess() && res.getData() != null) {
                        return NotificationBackendMapper.toDomainList(res.getData().getContent());
                    }
                    return Collections.<Notification>emptyList();
                });
    }

    public Single<Long> getUnreadCount() {
        return notificationApiService.getUnreadCount()
                .map(res -> {
                    if (res != null && res.isSuccess() && res.getData() != null) {
                        Long count = res.getData().get("unreadCount");
                        return count != null ? count : 0L;
                    }
                    return 0L;
                });
    }

    public Completable markAsRead(String notificationId) {
        return notificationApiService.markAsRead(notificationId)
                .onErrorComplete();
    }

    public Completable markAllAsRead() {
        return notificationApiService.markAllAsRead()
                .onErrorComplete();
    }

    public Completable deleteNotification(String notificationId) {
        return notificationApiService.deleteNotification(notificationId)
                .onErrorComplete();
    }

    public Single<Notification> createNotification(Notification notification) {
        Map<String, Object> body = NotificationBackendMapper.toMap(notification);
        return notificationApiService.createNotification(body)
                .map(res -> {
                    if (res != null && res.isSuccess() && res.getData() != null) {
                        return NotificationBackendMapper.toDomain(res.getData());
                    }
                    return notification;
                });
    }
}
