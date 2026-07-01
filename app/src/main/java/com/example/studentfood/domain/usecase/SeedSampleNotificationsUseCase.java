package com.example.studentfood.domain.usecase;

import com.example.studentfood.domain.model.Notification;
import com.example.studentfood.domain.repository.NotificationRepository;

import java.util.Arrays;
import java.util.List;

import io.reactivex.rxjava3.core.Completable;

public class SeedSampleNotificationsUseCase {

    private final NotificationRepository notificationRepository;

    public SeedSampleNotificationsUseCase(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public Completable execute(String userId) {
        return notificationRepository.countByUser(userId)
                .flatMapCompletable(count -> {
                    if (count > 0) {
                        return Completable.complete();
                    }
                    return notificationRepository.insertAll(buildSampleNotifications(userId));
                });
    }

    private List<Notification> buildSampleNotifications(String userId) {
        return Arrays.asList(
                new Notification("N1", userId, "Đơn hàng hoàn tất",
                        "Đơn hàng cơm tấm của bạn đã giao thành công.",
                        Notification.NotificationType.ORDER),
                new Notification("N2", userId, "Ưu đãi 50%",
                        "Nhập mã MLEM50 để được giảm nửa giá cho đơn hàng tiếp theo.",
                        Notification.NotificationType.PROMO),
                new Notification("N3", userId, "Cập nhật ứng dụng",
                        "StudentFood phiên bản 2.0 đã sẵn sàng với nhiều tính năng mới.",
                        Notification.NotificationType.SYSTEM)
        );
    }
}
