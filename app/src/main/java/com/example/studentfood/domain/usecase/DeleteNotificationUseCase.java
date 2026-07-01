package com.example.studentfood.domain.usecase;

import com.example.studentfood.domain.repository.NotificationRepository;

import io.reactivex.rxjava3.core.Completable;

public class DeleteNotificationUseCase {

    private final NotificationRepository notificationRepository;

    public DeleteNotificationUseCase(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public Completable execute(String notificationId) {
        return notificationRepository.deleteById(notificationId);
    }
}
