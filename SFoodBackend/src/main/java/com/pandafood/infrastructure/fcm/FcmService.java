package com.pandafood.infrastructure.fcm;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@Slf4j
public class FcmService {

    public void sendPushNotification(String fcmToken, String title, String body, Map<String, String> data) {
        log.info("Sending FCM push notification to token {}: [{}] {}", fcmToken, title, body);
        // Tích hợp Firebase Admin SDK
    }
}
