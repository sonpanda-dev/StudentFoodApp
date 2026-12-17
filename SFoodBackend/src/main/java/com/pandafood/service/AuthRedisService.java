package com.pandafood.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthRedisService {

    private final RedisTemplate<String, Object> redisTemplate;

    // --- 1. OTP Storage & Cooldown ---
    public void saveOtp(String purpose, String email, String hashedOtp, long ttlMinutes) {
        try {
            String key = "otp:" + purpose + ":" + email;
            redisTemplate.opsForHash().put(key, "hash", hashedOtp);
            redisTemplate.opsForHash().put(key, "attempts", 0);
            redisTemplate.expire(key, ttlMinutes, TimeUnit.MINUTES);

            // Đặt cooldown 60 giây
            String cooldownKey = "otp:cooldown:" + purpose + ":" + email;
            redisTemplate.opsForValue().set(cooldownKey, "1", 60, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.warn("Redis khong kha dung khi saveOtp: {}", e.getMessage());
        }
    }

    public boolean isOtpInCooldown(String purpose, String email) {
        try {
            String cooldownKey = "otp:cooldown:" + purpose + ":" + email;
            return Boolean.TRUE.equals(redisTemplate.hasKey(cooldownKey));
        } catch (Exception e) {
            log.warn("Redis khong kha dung khi isOtpInCooldown: {}", e.getMessage());
            return false;
        }
    }

    public Long getCooldownTtl(String purpose, String email) {
        try {
            String cooldownKey = "otp:cooldown:" + purpose + ":" + email;
            Long ttl = redisTemplate.getExpire(cooldownKey, TimeUnit.SECONDS);
            return ttl != null && ttl > 0 ? ttl : 0L;
        } catch (Exception e) {
            log.warn("Redis khong kha dung khi getCooldownTtl: {}", e.getMessage());
            return 0L;
        }
    }

    public String getOtpHashed(String purpose, String email) {
        try {
            String key = "otp:" + purpose + ":" + email;
            Object val = redisTemplate.opsForHash().get(key, "hash");
            return val != null ? val.toString() : null;
        } catch (Exception e) {
            log.warn("Redis khong kha dung khi getOtpHashed: {}", e.getMessage());
            return null;
        }
    }

    public int getOtpFailedAttempts(String purpose, String email) {
        try {
            String key = "otp:" + purpose + ":" + email;
            Object val = redisTemplate.opsForHash().get(key, "attempts");
            return val != null ? Integer.parseInt(val.toString()) : 0;
        } catch (Exception e) {
            log.warn("Redis khong kha dung khi getOtpFailedAttempts: {}", e.getMessage());
            return 0;
        }
    }

    public int incrementOtpFailedAttempts(String purpose, String email) {
        try {
            String key = "otp:" + purpose + ":" + email;
            Long attempts = redisTemplate.opsForHash().increment(key, "attempts", 1);
            return attempts != null ? attempts.intValue() : 1;
        } catch (Exception e) {
            log.warn("Redis khong kha dung khi incrementOtpFailedAttempts: {}", e.getMessage());
            return 1;
        }
    }

    public void deleteOtp(String purpose, String email) {
        try {
            String key = "otp:" + purpose + ":" + email;
            redisTemplate.delete(key);
            redisTemplate.delete("otp:cooldown:" + purpose + ":" + email);
        } catch (Exception e) {
            log.warn("Redis khong kha dung khi deleteOtp: {}", e.getMessage());
        }
    }

    // --- 2. Verification Token (dùng cho đăng ký sau khi verify OTP) ---
    public void saveVerificationToken(String token, String email, long ttlMinutes) {
        try {
            String key = "verify-token:" + token;
            redisTemplate.opsForValue().set(key, email, ttlMinutes, TimeUnit.MINUTES);
        } catch (Exception e) {
            log.warn("Redis khong kha dung khi saveVerificationToken: {}", e.getMessage());
        }
    }

    public String getEmailByVerificationToken(String token) {
        try {
            String key = "verify-token:" + token;
            Object val = redisTemplate.opsForValue().get(key);
            return val != null ? val.toString() : null;
        } catch (Exception e) {
            log.warn("Redis khong kha dung khi getEmailByVerificationToken: {}", e.getMessage());
            return null;
        }
    }

    public void deleteVerificationToken(String token) {
        try {
            String key = "verify-token:" + token;
            redisTemplate.delete(key);
        } catch (Exception e) {
            log.warn("Redis khong kha dung khi deleteVerificationToken: {}", e.getMessage());
        }
    }

    // --- 3. Refresh Token Session Management ---
    public void saveRefreshToken(String userId, String jti, String deviceId, long ttlSeconds) {
        try {
            String key = "refresh:" + userId + ":" + jti;
            redisTemplate.opsForValue().set(key, deviceId != null ? deviceId : "unknown", ttlSeconds, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.warn("Redis khong kha dung khi saveRefreshToken: {}", e.getMessage());
        }
    }

    public boolean hasRefreshToken(String userId, String jti) {
        try {
            String key = "refresh:" + userId + ":" + jti;
            return Boolean.TRUE.equals(redisTemplate.hasKey(key));
        } catch (Exception e) {
            log.warn("Redis khong kha dung khi hasRefreshToken: {}", e.getMessage());
            return true; // Fallback hop le
        }
    }

    public void deleteRefreshToken(String userId, String jti) {
        try {
            String key = "refresh:" + userId + ":" + jti;
            redisTemplate.delete(key);
        } catch (Exception e) {
            log.warn("Redis khong kha dung khi deleteRefreshToken: {}", e.getMessage());
        }
    }

    public int revokeAllUserSessions(String userId) {
        try {
            String pattern = "refresh:" + userId + ":*";
            Set<String> keys = redisTemplate.keys(pattern);
            int count = 0;
            if (keys != null && !keys.isEmpty()) {
                count = keys.size();
                redisTemplate.delete(keys);
            }
            return count;
        } catch (Exception e) {
            log.warn("Redis khong kha dung khi revokeAllUserSessions: {}", e.getMessage());
            return 0;
        }
    }

    // --- 4. Access Token Blacklist & User Revoked Before ---
    public void blacklistAccessToken(String jti, long remainingSeconds) {
        if (remainingSeconds > 0) {
            try {
                String key = "blacklist:access:" + jti;
                redisTemplate.opsForValue().set(key, "revoked", remainingSeconds, TimeUnit.SECONDS);
            } catch (Exception e) {
                log.warn("Redis khong kha dung khi blacklistAccessToken: {}", e.getMessage());
            }
        }
    }

    public boolean isAccessTokenBlacklisted(String jti) {
        try {
            String key = "blacklist:access:" + jti;
            return Boolean.TRUE.equals(redisTemplate.hasKey(key));
        } catch (Exception e) {
            log.warn("Redis khong kha dung khi isAccessTokenBlacklisted: {}", e.getMessage());
            return false;
        }
    }

    public void setUserRevokedBefore(String userId, long epochMilli, long ttlMinutes) {
        try {
            String key = "user-revoked-before:" + userId;
            redisTemplate.opsForValue().set(key, String.valueOf(epochMilli), ttlMinutes, TimeUnit.MINUTES);
        } catch (Exception e) {
            log.warn("Redis khong kha dung khi setUserRevokedBefore: {}", e.getMessage());
        }
    }

    public Long getUserRevokedBefore(String userId) {
        try {
            String key = "user-revoked-before:" + userId;
            Object val = redisTemplate.opsForValue().get(key);
            return val != null ? Long.parseLong(val.toString()) : null;
        } catch (Exception e) {
            log.warn("Redis khong kha dung khi getUserRevokedBefore: {}", e.getMessage());
            return null;
        }
    }

    // --- 5. Login Fail Counter ---
    public int getLoginFailAttempts(String email) {
        try {
            String key = "login-fail:" + email;
            Object val = redisTemplate.opsForValue().get(key);
            return val != null ? Integer.parseInt(val.toString()) : 0;
        } catch (Exception e) {
            log.warn("Redis khong kha dung khi getLoginFailAttempts: {}", e.getMessage());
            return 0;
        }
    }

    public int recordLoginFail(String email) {
        try {
            String key = "login-fail:" + email;
            Long attempts = redisTemplate.opsForValue().increment(key, 1);
            if (attempts != null && attempts == 1) {
                redisTemplate.expire(key, 15, TimeUnit.MINUTES);
            }
            return attempts != null ? attempts.intValue() : 1;
        } catch (Exception e) {
            log.warn("Redis khong kha dung khi recordLoginFail: {}", e.getMessage());
            return 1;
        }
    }

    public void resetLoginFail(String email) {
        try {
            String key = "login-fail:" + email;
            redisTemplate.delete(key);
        } catch (Exception e) {
            log.warn("Redis khong kha dung khi resetLoginFail: {}", e.getMessage());
        }
    }

    // --- 6. Rate Limit Counter ---
    public boolean checkRateLimit(String api, String ip, int maxRequests, long windowSeconds) {
        try {
            String key = "rate-limit:" + api + ":" + ip;
            Long count = redisTemplate.opsForValue().increment(key, 1);
            if (count != null && count == 1) {
                redisTemplate.expire(key, windowSeconds, TimeUnit.SECONDS);
            }
            return count != null && count <= maxRequests;
        } catch (Exception e) {
            log.warn("Redis khong kha dung khi checkRateLimit: {}", e.getMessage());
            return true; // Fail open
        }
    }
}
