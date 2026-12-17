package com.pandafood.service;

import com.pandafood.common.AppException;
import com.pandafood.common.ErrorCode;
import com.pandafood.common.PageResponse;
import com.pandafood.dto.notification.NotificationCreateRequest;
import com.pandafood.dto.notification.NotificationResponse;
import com.pandafood.entity.Notification;
import com.pandafood.entity.User;
import com.pandafood.entity.UserDevice;
import com.pandafood.infrastructure.fcm.FcmService;
import com.pandafood.repository.NotificationRepository;
import com.pandafood.repository.UserDeviceRepository;
import com.pandafood.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final UserDeviceRepository userDeviceRepository;
    private final FcmService fcmService;

    @Transactional(readOnly = true)
    public PageResponse<NotificationResponse> getUserNotifications(String userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Notification> notificationPage = notificationRepository.findByUserUserIdOrderByCreatedAtDesc(userId, pageable);
        List<NotificationResponse> content = notificationPage.getContent().stream()
                .map(this::mapToResponse)
                .toList();

        return PageResponse.<NotificationResponse>builder()
                .content(content)
                .page(notificationPage.getNumber())
                .size(notificationPage.getSize())
                .totalElements(notificationPage.getTotalElements())
                .totalPages(notificationPage.getTotalPages())
                .last(notificationPage.isLast())
                .build();
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(String userId) {
        return notificationRepository.countByUserUserIdAndReadFalse(userId);
    }

    @Transactional
    public NotificationResponse markAsRead(String notificationId, String userId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new AppException(ErrorCode.NOTIFICATION_NOT_FOUND));

        if (!notification.getUser().getUserId().equals(userId)) {
            throw new AppException(ErrorCode.FORBIDDEN);
        }

        notification.setRead(true);
        Notification updated = notificationRepository.save(notification);
        return mapToResponse(updated);
    }

    @Transactional
    public void markAllAsRead(String userId) {
        List<Notification> unread = notificationRepository.findByUserUserIdAndReadFalse(userId);
        for (Notification n : unread) {
            n.setRead(true);
        }
        notificationRepository.saveAll(unread);
    }

    @Transactional
    public void deleteNotification(String notificationId, String userId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new AppException(ErrorCode.NOTIFICATION_NOT_FOUND));

        if (!notification.getUser().getUserId().equals(userId)) {
            throw new AppException(ErrorCode.FORBIDDEN);
        }

        notificationRepository.delete(notification);
    }

    @Transactional
    public NotificationResponse createNotification(NotificationCreateRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        Notification notification = Notification.builder()
                .notificationId(UUID.randomUUID().toString())
                .user(user)
                .senderId(request.getSenderId())
                .title(request.getTitle())
                .content(request.getContent())
                .type(request.getType() != null ? request.getType() : "SYSTEM")
                .refId(request.getRefId())
                .refType(request.getRefType())
                .actionType(request.getActionType())
                .read(false)
                .sendDate(Instant.now())
                .createdAt(Instant.now())
                .build();

        Notification saved = notificationRepository.save(notification);
        log.info("Created notification {} for user {}", saved.getNotificationId(), user.getUserId());
        try {
            List<UserDevice> devices = userDeviceRepository.findByUserUserIdAndActiveTrue(user.getUserId());
            for (UserDevice device : devices) {
                fcmService.sendPushNotification(
                        device.getFcmToken(),
                        saved.getTitle(),
                        saved.getContent(),
                        Map.of(
                                "notificationId", saved.getNotificationId(),
                                "type", saved.getType() != null ? saved.getType() : "SYSTEM",
                                "refId", saved.getRefId() != null ? saved.getRefId() : ""
                        )
                );
            }
        } catch (Exception e) {
            log.warn("Could not dispatch FCM push for notification {}: {}", saved.getNotificationId(), e.getMessage());
        }
        return mapToResponse(saved);
    }

    private NotificationResponse mapToResponse(Notification n) {
        String avatarUrl = null;
        if (n.getSenderId() != null && !n.getSenderId().isBlank()) {
            avatarUrl = userRepository.findById(n.getSenderId())
                    .map(User::getAvatarUrl)
                    .orElse(null);
        }
        if (avatarUrl == null && n.getUser() != null) {
            avatarUrl = n.getUser().getAvatarUrl();
        }
        return NotificationResponse.builder()
                .notificationId(n.getNotificationId())
                .userId(n.getUser() != null ? n.getUser().getUserId() : null)
                .senderId(n.getSenderId())
                .title(n.getTitle())
                .content(n.getContent())
                .type(n.getType())
                .refId(n.getRefId())
                .refType(n.getRefType())
                .actionType(n.getActionType())
                .read(n.isRead())
                .sendDate(n.getSendDate())
                .createdAt(n.getCreatedAt())
                .avatarUrl(avatarUrl)
                .build();
    }
}
