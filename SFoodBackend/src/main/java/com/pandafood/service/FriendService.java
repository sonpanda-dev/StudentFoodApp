package com.pandafood.service;

import com.pandafood.common.BusinessException;
import com.pandafood.common.ErrorCode;
import com.pandafood.entity.Friend;
import com.pandafood.entity.Notification;
import com.pandafood.entity.User;
import com.pandafood.repository.FriendRepository;
import com.pandafood.repository.NotificationRepository;
import com.pandafood.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
public class FriendService {

    private final FriendRepository friendRepository;
    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getFriends(String userId) {
        return friendRepository.findAcceptedFriends(userId).stream()
                .map(f -> toFriendMap(f, userId))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getPendingRequests(String userId) {
        return friendRepository.findByFriendIdAndStatusOrderByCreatedAtDesc(userId, "PENDING").stream()
                .map(f -> toFriendMap(f, userId))
                .toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getStatus(String myUserId, String otherUserId) {
        Optional<Friend> rel = friendRepository.findRelation(myUserId, otherUserId);
        if (rel.isEmpty()) {
            return Map.of("status", "NONE", "friendStatus", "NONE");
        }
        Friend f = rel.get();
        String uiStatus;
        if ("ACCEPTED".equalsIgnoreCase(f.getStatus())) {
            uiStatus = "FRIENDS";
        } else if ("BLOCKED".equalsIgnoreCase(f.getStatus())) {
            uiStatus = "BLOCKED";
        } else if (f.getUserId().equals(myUserId)) {
            uiStatus = "REQUEST_SENT";
        } else {
            uiStatus = "REQUEST_RECEIVED";
        }
        return Map.of("status", uiStatus, "friendStatus", uiStatus, "rawStatus", f.getStatus());
    }

    @Transactional
    public Map<String, Object> sendRequest(String myUserId, String targetUserId) {
        if (targetUserId == null || targetUserId.isBlank() || myUserId.equals(targetUserId)) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Không thể kết bạn với chính mình.");
        }
        User me = userRepository.findById(myUserId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        User target = userRepository.findById(targetUserId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        Optional<Friend> existing = friendRepository.findRelation(myUserId, targetUserId);
        if (existing.isPresent()) {
            Friend rel = existing.get();
            // Nếu đối phương đã gửi trước đó thì tự động chấp nhận luôn
            if ("PENDING".equalsIgnoreCase(rel.getStatus()) && rel.getUserId().equals(targetUserId)) {
                rel.setStatus("ACCEPTED");
                rel.setEstablishedAt(Instant.now());
                friendRepository.save(rel);
                return Map.of("status", "FRIENDS");
            }
            return getStatus(myUserId, targetUserId);
        }

        Friend f = Friend.builder()
                .userId(myUserId)
                .friendId(targetUserId)
                .status("PENDING")
                .build();
        friendRepository.save(f);

        notificationRepository.save(Notification.builder()
                .notificationId(UUID.randomUUID().toString())
                .user(target)
                .title("Lời mời kết bạn mới")
                .content((me.getFullName() != null ? me.getFullName() : "Một sinh viên") + " đã gửi lời mời kết bạn cho bạn.")
                .type("FRIEND")
                .refId(myUserId)
                .refType("USER")
                .actionType("FRIEND_REQUEST")
                .read(false)
                .sendDate(Instant.now())
                .build());

        return Map.of("status", "REQUEST_SENT");
    }

    @Transactional
    public Map<String, Object> acceptRequest(String myUserId, String requesterId) {
        Friend rel = friendRepository.findRelation(myUserId, requesterId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TARGET_NOT_FOUND, "Không tìm thấy lời mời kết bạn."));
        rel.setStatus("ACCEPTED");
        rel.setEstablishedAt(Instant.now());
        friendRepository.save(rel);

        User me = userRepository.findById(myUserId).orElse(null);
        userRepository.findById(requesterId).ifPresent(requester ->
                notificationRepository.save(Notification.builder()
                        .notificationId(UUID.randomUUID().toString())
                        .user(requester)
                        .title("Đã trở thành bạn bè")
                        .content((me != null && me.getFullName() != null ? me.getFullName() : "Người dùng") + " đã chấp nhận lời mời kết bạn.")
                        .type("FRIEND")
                        .refId(myUserId)
                        .refType("USER")
                        .actionType("FRIEND_ACCEPTED")
                        .read(false)
                        .sendDate(Instant.now())
                        .build())
        );

        return toFriendMap(rel, myUserId);
    }

    @Transactional
    public void removeRelation(String myUserId, String otherUserId) {
        friendRepository.findRelation(myUserId, otherUserId).ifPresent(friendRepository::delete);
    }

    private Map<String, Object> toFriendMap(Friend f, String myUserId) {
        boolean iAmUser = myUserId.equals(f.getUserId());
        String otherId = iAmUser ? f.getFriendId() : f.getUserId();
        User other = iAmUser ? f.getFriendUser() : f.getUser();
        if (other == null) {
            other = userRepository.findById(otherId).orElse(null);
        }

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("userId", myUserId);
        map.put("friendId", otherId);
        map.put("friendName", other != null ? other.getFullName() : "Bạn bè");
        map.put("friendAvatarUrl", other != null ? other.getAvatarUrl() : null);
        map.put("status", f.getStatus());
        map.put("establishedAt", f.getEstablishedAt() != null ? f.getEstablishedAt().toEpochMilli() : System.currentTimeMillis());
        return map;
    }
}
