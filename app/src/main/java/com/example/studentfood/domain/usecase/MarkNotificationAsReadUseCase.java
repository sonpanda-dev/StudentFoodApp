package com.example.studentfood.domain.usecase;

import com.example.studentfood.domain.repository.NotificationRepository;

import io.reactivex.rxjava3.core.Completable;

public class MarkNotificationAsReadUseCase {

    private final NotificationRepository notificationRepository;

    public MarkNotificationAsReadUseCase(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public Completable execute(String notificationId) {
        return notificationRepository.markAsRead(notificationId);
    }
}
