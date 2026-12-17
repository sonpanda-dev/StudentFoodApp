package com.pandafood.entity;

import com.pandafood.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "user_devices", uniqueConstraints = {
        @UniqueConstraint(name = "uk_device_fcm_token", columnNames = "fcm_token")
}, indexes = {
        @Index(name = "idx_devices_user", columnList = "user_id, is_active")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDevice extends BaseEntity {

    @Id
    @Column(name = "device_id", length = 36)
    private String deviceId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "fcm_token", nullable = false, length = 500)
    private String fcmToken;

    @Column(nullable = false, columnDefinition = "ENUM('ANDROID', 'IOS', 'WEB')")
    @Builder.Default
    private String platform = "ANDROID";

    @Column(name = "device_name", length = 150)
    private String deviceName;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private boolean active = true;

    @Column(name = "last_active_at", nullable = false)
    @Builder.Default
    private Instant lastActiveAt = Instant.now();
}
