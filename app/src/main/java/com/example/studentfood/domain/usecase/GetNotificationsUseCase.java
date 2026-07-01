package com.example.studentfood.domain.usecase;

import com.example.studentfood.domain.model.Notification;
import com.example.studentfood.domain.repository.NotificationRepository;

import java.util.List;

import io.reactivex.rxjava3.core.Single;

public class GetNotificationsUseCase {

    private final NotificationRepository notificationRepository;

    public GetNotificationsUseCase(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public Single<List<Notification>> execute(String userId) {
        return notificationRepository.getByUser(userId);
    }

    public Single<Integer> getUnreadCount(String userId) {
        return notificationRepository.getUnreadCount(userId);
    }
}
