package com.pandafood.service;

import com.pandafood.common.AppException;
import com.pandafood.common.ErrorCode;
import com.pandafood.entity.User;
import com.pandafood.entity.UserDevice;
import com.pandafood.repository.UserDeviceRepository;
import com.pandafood.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
public class UserDeviceService {

    private final UserDeviceRepository userDeviceRepository;
    private final UserRepository userRepository;

    @Transactional
    public Map<String, Object> registerOrDeactivateToken(String userId, String fcmToken, String platform, String deviceName) {
        if (fcmToken == null || fcmToken.trim().isEmpty()) {
            deactivateAllForUser(userId);
            return Map.of("userId", userId, "active", false);
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        String trimmedToken = fcmToken.trim();
        String safePlatform = (platform != null && !platform.isBlank()) ? platform.trim().toUpperCase() : "ANDROID";
        Instant now = Instant.now();

        UserDevice device = userDeviceRepository.findByFcmToken(trimmedToken)
                .orElseGet(() -> UserDevice.builder()
                        .deviceId(UUID.randomUUID().toString())
                        .fcmToken(trimmedToken)
                        .build());

        device.setUser(user);
        device.setPlatform(safePlatform);
        if (deviceName != null && !deviceName.isBlank()) {
            device.setDeviceName(deviceName.trim());
        }
        device.setActive(true);
        device.setLastActiveAt(now);

        UserDevice saved = userDeviceRepository.save(device);
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("deviceId", saved.getDeviceId());
        res.put("userId", userId);
        res.put("platform", saved.getPlatform());
        res.put("active", saved.isActive());
        return res;
    }

    @Transactional
    public void deactivateToken(String userId, String fcmToken) {
        if (fcmToken == null || fcmToken.isBlank()) {
            deactivateAllForUser(userId);
            return;
        }
        userDeviceRepository.findByFcmToken(fcmToken.trim()).ifPresent(d -> {
            if (d.getUser() != null && d.getUser().getUserId().equals(userId)) {
                d.setActive(false);
                userDeviceRepository.save(d);
            }
        });
    }

    @Transactional
    public void deactivateAllForUser(String userId) {
        List<UserDevice> devices = userDeviceRepository.findByUserUserIdAndActiveTrue(userId);
        for (UserDevice d : devices) {
            d.setActive(false);
        }
        if (!devices.isEmpty()) {
            userDeviceRepository.saveAll(devices);
        }
    }
}
