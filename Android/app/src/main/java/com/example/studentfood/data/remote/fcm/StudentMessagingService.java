package com.example.studentfood.data.remote.fcm;

import androidx.annotation.NonNull;

import com.example.studentfood.domain.model.common.Notification;
import com.example.studentfood.domain.model.user.User;
import com.example.studentfood.domain.repository.common.NotificationRepository;
import com.example.studentfood.domain.repository.user.UserRepository;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.util.Map;
import java.util.UUID;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;
import io.reactivex.rxjava3.schedulers.Schedulers;

/**
 * Nhận FCM. Cloud Function gửi tin dạng DATA-ONLY nên onMessageReceived luôn được gọi
 * (app mở, chạy nền hay đã đóng), và ta tự dựng notification -> hành vi giống nhau ở mọi trạng thái.
 */
@AndroidEntryPoint
public class StudentMessagingService extends FirebaseMessagingService {

    @Inject
    NotificationHelper notificationHelper;

    @Inject
    FcmTokenManager fcmTokenManager;

    @Inject
    NotificationRepository notificationRepository;

    @Inject
    UserRepository userRepository;

    @Override
    public void onNewToken(@NonNull String token) {
        super.onNewToken(token);
        fcmTokenManager.saveToken(token);
    }

    @Override
    public void onMessageReceived(RemoteMessage message) {
        super.onMessageReceived(message);
        Map<String, String> data = message.getData();
        if (data.isEmpty()) return;

        String type = data.get("type");
        String title = data.get("title");
        String body = data.get("body");
        String fromUserId = data.get("fromUserId");
        String fromAvatar = data.get("fromAvatar");

        // 1. Hiển thị trên thanh thông báo hệ thống
        notificationHelper.show(type, title, body, fromUserId);

        // 2. Lưu vào Database Local để hiển thị trong "hòm thư"
        saveNotificationToLocal(message.getMessageId(), type, title, body, fromUserId, fromAvatar);
    }

    private void saveNotificationToLocal(String msgId, String type, String title, String body, 
                                         String fromUserId, String fromAvatar) {
        User currentUser = userRepository.getCurrentUser();
        if (currentUser == null) return;

        String id = msgId != null ? msgId : UUID.randomUUID().toString();
        
        Notification n = new Notification();
        n.setNotificationId(id);
        n.setUserId(currentUser.userId);
        n.setTitle(title);
        n.setContent(body);
        n.setTypeFromString(type);
        n.setRefId(fromUserId);
        n.setRefType("USER");
        n.setSendDate(System.currentTimeMillis());
        n.setRead(false);

        if (fromAvatar != null && !fromAvatar.isEmpty()) {
            com.example.studentfood.domain.model.common.Image avatar = new com.example.studentfood.domain.model.common.Image();
            avatar.setImageValue(fromAvatar);
            n.setSenderAvatar(avatar);
        }

        notificationRepository.insert(n)
                .subscribeOn(Schedulers.io())
                .subscribe(
                        () -> android.util.Log.d("StudentMessaging", "Saved notification to local DB"),
                        e -> android.util.Log.e("StudentMessaging", "Failed to save notification", e)
                );
    }
}
