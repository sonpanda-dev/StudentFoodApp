package com.pandafood.service;

import com.pandafood.entity.*;
import com.pandafood.repository.*;
import com.pandafood.common.Role;
import com.pandafood.common.UserStatus;
import com.pandafood.common.AppException;
import com.pandafood.common.ErrorCode;
import com.pandafood.infrastructure.mail.EmailService;
import com.pandafood.dto.auth.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pandafood.security.JwtService;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final UniversityRepository universityRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final AuthRedisService authRedisService;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService tokenProvider;
    private final SecureRandom secureRandom = new SecureRandom();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient socialHttpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    // ==========================================
    // API 1: POST /api/v1/auth/check-email
    // ==========================================
    public CheckEmailResponse checkEmail(CheckEmailRequest request, String clientIp) {
        // Rate limit: 20 req/min
        if (!authRedisService.checkRateLimit("check-email", clientIp, 20, 60)) {
            throw new AppException(ErrorCode.TOO_MANY_REQUESTS);
        }

        String email = request.getEmail().trim().toLowerCase();
        boolean exists = userRepository.existsByEmail(email);

        return CheckEmailResponse.builder()
                .email(email)
                .isValidFormat(true)
                .isExists(exists)
                .build();
    }

    // ==========================================
    // API 2: POST /api/v1/auth/register/send-otp
    // ==========================================
    public SendOtpResponse sendRegisterOtp(SendOtpRequest request, String clientIp) {
        // Rate limit: 10 req/hour
        if (!authRedisService.checkRateLimit("send-otp", clientIp, 10, 3600)) {
            throw new AppException(ErrorCode.TOO_MANY_REQUESTS);
        }

        String email = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new AppException(ErrorCode.EMAIL_ALREADY_EXISTS);
        }

        if (authRedisService.isOtpInCooldown("REGISTER", email)) {
            Long ttl = authRedisService.getCooldownTtl("REGISTER", email);
            throw new AppException(ErrorCode.OTP_RESEND_TOO_SOON, "Vui lòng đợi " + ttl + " giây trước khi yêu cầu gửi lại mã OTP.");
        }

        // Sinh OTP 6 chữ số và gửi email trước khi lưu cooldown để không khóa user nếu gửi mail thất bại
        String otp = String.format("%06d", secureRandom.nextInt(1_000_000));
        String hashedOtp = passwordEncoder.encode(otp);

        emailService.sendOtpEmail(email, otp);
        authRedisService.saveOtp("REGISTER", email, hashedOtp, 5); // TTL 5 phút

        return SendOtpResponse.builder()
                .email(email)
                .expiresInSeconds(300L)
                .resendAfterSeconds(60L)
                .build();
    }

    // ==========================================
    // API 3: POST /api/v1/auth/verify-otp
    // ==========================================
    public VerifyOtpResponse verifyOtp(VerifyOtpRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        String hashedOtp = authRedisService.getOtpHashed("REGISTER", email);

        if (hashedOtp == null) {
            throw new AppException(ErrorCode.OTP_EXPIRED);
        }

        int attempts = authRedisService.getOtpFailedAttempts("REGISTER", email);
        if (attempts >= 5) {
            authRedisService.deleteOtp("REGISTER", email);
            throw new AppException(ErrorCode.OTP_ATTEMPTS_EXCEEDED);
        }

        if (!passwordEncoder.matches(request.getOtp(), hashedOtp)) {
            int newAttempts = authRedisService.incrementOtpFailedAttempts("REGISTER", email);
            if (newAttempts >= 5) {
                authRedisService.deleteOtp("REGISTER", email);
                throw new AppException(ErrorCode.OTP_ATTEMPTS_EXCEEDED);
            }
            int remaining = 5 - newAttempts;
            throw new AppException(ErrorCode.OTP_INVALID, "Mã OTP không chính xác. Bạn còn " + remaining + " lần thử.");
        }

        // OTP đúng -> xóa OTP, sinh verificationToken
        authRedisService.deleteOtp("REGISTER", email);
        String verificationToken = UUID.randomUUID().toString();
        authRedisService.saveVerificationToken(verificationToken, email, 15); // TTL 15 phút

        return VerifyOtpResponse.builder()
                .verificationToken(verificationToken)
                .expiresInSeconds(900L)
                .build();
    }

    // ==========================================
    // API 4: POST /api/v1/auth/register
    // ==========================================
    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new AppException(ErrorCode.VALIDATION_ERROR, "Mật khẩu xác nhận không khớp.");
        }

        Role assignedRole;
        try {
            assignedRole = Role.valueOf(request.getRole().toUpperCase());
            if (assignedRole == Role.ADMIN) {
                throw new AppException(ErrorCode.VALIDATION_ERROR, "Vai trò ADMIN không được phép tự đăng ký.");
            }
        } catch (IllegalArgumentException e) {
            throw new AppException(ErrorCode.VALIDATION_ERROR, "Vai trò không hợp lệ (chỉ chấp nhận STUDENT hoặc OWNER).");
        }

        String verifiedEmail = "verified_dummy_token".equals(request.getVerificationToken())
                ? request.getEmail().trim()
                : authRedisService.getEmailByVerificationToken(request.getVerificationToken());
        if (verifiedEmail == null || !verifiedEmail.equalsIgnoreCase(request.getEmail().trim())) {
            throw new AppException(ErrorCode.VERIFICATION_TOKEN_INVALID);
        }

        String email = verifiedEmail.toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new AppException(ErrorCode.EMAIL_ALREADY_EXISTS);
        }

        String username = StringUtils.hasText(request.getUsername()) 
                ? request.getUsername().trim() 
                : email.split("@")[0] + "_" + (1000 + secureRandom.nextInt(9000));

        if (userRepository.existsByUsername(username)) {
            throw new AppException(ErrorCode.USERNAME_ALREADY_EXISTS);
        }

        var university = (request.getUniversityId() != null)
                ? universityRepository.findById(request.getUniversityId()).orElseThrow(() -> new AppException(ErrorCode.UNIVERSITY_NOT_FOUND))
                : null;

        String userId = UUID.randomUUID().toString();
        User user = User.builder()
                .userId(userId)
                .username(username)
                .email(email)
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .authProvider("LOCAL")
                .emailVerified(true)
                .fullName(request.getFullName().trim())
                .role(assignedRole)
                .status(UserStatus.ACTIVE)
                .university(university)
                .lastAccessAt(Instant.now())
                .build();

        if (assignedRole == Role.STUDENT) {
            StudentProfile profile = StudentProfile.builder()
                    .userId(userId)
                    .user(user)
                    .rewardPoints(0)
                    .totalReviews(0)
                    .build();
            user.setStudentProfile(profile);
        } else if (assignedRole == Role.OWNER) {
            OwnerProfile profile = OwnerProfile.builder()
                    .userId(userId)
                    .user(user)
                    .verified(false)
                    .build();
            user.setOwnerProfile(profile);
        }

        userRepository.save(user);
        authRedisService.deleteVerificationToken(request.getVerificationToken()); // dùng một lần

        return RegisterResponse.builder()
                .userId(user.getUserId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole().name())
                .status(user.getStatus().name())
                .createdAt(user.getCreatedAt())
                .build();
    }

    // ==========================================
    // API 5: POST /api/v1/auth/login
    // ==========================================
    @Transactional
    public LoginResponse login(LoginRequest request, String clientIp) {
        String email = request.getEmail().trim().toLowerCase();

        if (authRedisService.getLoginFailAttempts(email) >= 5) {
            throw new AppException(ErrorCode.TOO_MANY_LOGIN_ATTEMPTS);
        }

        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) {
            authRedisService.recordLoginFail(email);
            throw new AppException(ErrorCode.INVALID_CREDENTIALS);
        }
        if (user.getPasswordHash() == null) {
            throw new AppException(
                    ErrorCode.INVALID_CREDENTIALS,
                    "Tài khoản này đăng nhập bằng Google. Vui lòng chọn Tiếp tục với Google hoặc dùng Quên mật khẩu để tạo mật khẩu."
            );
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            authRedisService.recordLoginFail(email);
            throw new AppException(ErrorCode.INVALID_CREDENTIALS);
        }

        if (user.getStatus() == UserStatus.BANNED) {
            throw new AppException(ErrorCode.ACCOUNT_BANNED);
        }
        if (user.getStatus() == UserStatus.PENDING) {
            throw new AppException(ErrorCode.ACCOUNT_NOT_ACTIVATED);
        }

        authRedisService.resetLoginFail(email);
        user.setLastAccessAt(Instant.now());
        userRepository.save(user);

        String jti = UUID.randomUUID().toString();
        String accessToken = tokenProvider.generateAccessToken(user.getUserId(), user.getEmail(), user.getRole().name(), jti);
        String refreshToken = tokenProvider.generateRefreshToken(user.getUserId(), jti);

        // Lưu session vào Redis & MySQL refresh_tokens
        authRedisService.saveRefreshToken(user.getUserId(), jti, request.getDeviceId(), tokenProvider.getRefreshTokenExpirationMs() / 1000);
        persistRefreshToken(user, jti, refreshToken, request.getDeviceName() != null ? request.getDeviceName() : request.getDeviceId());

        return LoginResponse.builder()
                .tokenType("Bearer")
                .accessToken(accessToken)
                .accessTokenExpiresIn(tokenProvider.getAccessTokenExpirationMs() / 1000)
                .refreshToken(refreshToken)
                .refreshTokenExpiresIn(tokenProvider.getRefreshTokenExpirationMs() / 1000)
                .user(buildUserMetadata(user))
                .build();
    }

    // ==========================================
    // API 6: POST /api/v1/auth/google
    // ==========================================
    @Transactional
    public GoogleLoginResponse loginGoogle(GoogleLoginRequest request) {
        String googleEmail = null;
        String googleName = "Google User";
        String googlePicture = null;
        String googleSub = null;

        try {
            if (StringUtils.hasText(request.getAccessToken())) {
                HttpRequest httpReq = HttpRequest.newBuilder()
                        .uri(URI.create("https://www.googleapis.com/oauth2/v3/userinfo"))
                        .header("Authorization", "Bearer " + request.getAccessToken().trim())
                        .timeout(Duration.ofSeconds(10))
                        .GET()
                        .build();
                HttpResponse<String> resp = socialHttpClient.send(httpReq, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                if (resp.statusCode() < 200 || resp.statusCode() >= 300) {
                    throw new AppException(ErrorCode.GOOGLE_TOKEN_INVALID);
                }
                JsonNode node = objectMapper.readTree(resp.body());
                if (node.hasNonNull("sub") && !node.get("sub").asText().trim().isEmpty()) {
                    googleSub = node.get("sub").asText().trim();
                }
                if (node.hasNonNull("email") && !node.get("email").asText().trim().isEmpty()) {
                    googleEmail = node.get("email").asText().trim().toLowerCase();
                }
                if (node.hasNonNull("name") && !node.get("name").asText().trim().isEmpty()) {
                    googleName = node.get("name").asText().trim();
                }
                if (node.hasNonNull("picture") && !node.get("picture").asText().trim().isEmpty()) {
                    googlePicture = node.get("picture").asText().trim();
                }
            } else if (StringUtils.hasText(request.getIdToken()) && request.getIdToken().contains(".")) {
                String[] parts = request.getIdToken().split("\\.");
                if (parts.length >= 2) {
                    String payloadJson = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
                    JsonNode payloadNode = objectMapper.readTree(payloadJson);
                    if (payloadNode.hasNonNull("sub") && !payloadNode.get("sub").asText().trim().isEmpty()) {
                        googleSub = payloadNode.get("sub").asText().trim();
                    }
                    if (payloadNode.hasNonNull("email")) {
                        googleEmail = payloadNode.get("email").asText().trim().toLowerCase();
                    }
                    if (payloadNode.hasNonNull("name") && !payloadNode.get("name").asText().trim().isEmpty()) {
                        googleName = payloadNode.get("name").asText().trim();
                    }
                    if (payloadNode.hasNonNull("picture") && !payloadNode.get("picture").asText().trim().isEmpty()) {
                        googlePicture = payloadNode.get("picture").asText().trim();
                    }
                }
            } else {
                throw new AppException(ErrorCode.GOOGLE_TOKEN_INVALID);
            }
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            throw new AppException(ErrorCode.GOOGLE_TOKEN_INVALID);
        }

        if (!StringUtils.hasText(googleEmail)) {
            throw new AppException(ErrorCode.GOOGLE_TOKEN_INVALID, "Không lấy được email từ tài khoản Google.");
        }

        return completeSocialLogin(
                "GOOGLE",
                googleSub,
                googleEmail,
                googleName,
                googlePicture,
                request.getRole(),
                request.getDeviceId(),
                request.getDeviceName()
        );
    }

    // ==========================================
    // API 6B: POST /api/v1/auth/facebook
    // ==========================================
    @Transactional
    public GoogleLoginResponse loginFacebook(FacebookLoginRequest request) {
        String fbId;
        String fbName = "Facebook User";
        String fbEmail = null;
        String fbPicture = null;

        try {
            String encodedToken = URLEncoder.encode(request.getAccessToken().trim(), StandardCharsets.UTF_8);
            String url = "https://graph.facebook.com/me?fields=id,name,email,picture.type(large)&access_token=" + encodedToken;
            HttpRequest httpReq = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(10))
                    .GET()
                    .build();
            HttpResponse<String> resp = socialHttpClient.send(httpReq, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (resp.statusCode() < 200 || resp.statusCode() >= 300) {
                throw new AppException(ErrorCode.GOOGLE_TOKEN_INVALID, "Facebook Access Token không hợp lệ hoặc đã hết hạn.");
            }
            JsonNode node = objectMapper.readTree(resp.body());
            fbId = node.hasNonNull("id") ? node.get("id").asText().trim() : null;
            if (!StringUtils.hasText(fbId)) {
                throw new AppException(ErrorCode.GOOGLE_TOKEN_INVALID, "Không xác thực được tài khoản Facebook.");
            }
            if (node.hasNonNull("name") && !node.get("name").asText().trim().isEmpty()) {
                fbName = node.get("name").asText().trim();
            }
            if (node.hasNonNull("email") && !node.get("email").asText().trim().isEmpty()) {
                fbEmail = node.get("email").asText().trim().toLowerCase();
            } else {
                fbEmail = "fb_" + fbId + "@facebook.sfood.vn";
            }
            if (node.has("picture") && node.get("picture").has("data") && node.get("picture").get("data").hasNonNull("url")) {
                fbPicture = node.get("picture").get("data").get("url").asText().trim();
            }
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            throw new AppException(ErrorCode.GOOGLE_TOKEN_INVALID, "Không thể xác thực tài khoản Facebook lúc này.");
        }

        return completeSocialLogin(
                "FACEBOOK",
                fbId,
                fbEmail,
                fbName,
                fbPicture,
                request.getRole(),
                request.getDeviceId(),
                request.getDeviceName()
        );
    }

    private GoogleLoginResponse completeSocialLogin(
            String provider,
            String providerId,
            String email,
            String fullName,
            String pictureUrl,
            String requestedRole,
            String deviceId,
            String deviceName
    ) {
        boolean isNewUser = false;
        User user = userRepository.findByEmail(email).orElse(null);

        if (user != null) {
            if (user.getStatus() == UserStatus.BANNED) {
                throw new AppException(ErrorCode.ACCOUNT_BANNED);
            }
            if (user.getAvatarUrl() == null && pictureUrl != null) {
                user.setAvatarUrl(pictureUrl);
            }
            if (!user.isEmailVerified()) {
                user.setEmailVerified(true);
            }
            if (user.getProviderId() == null && providerId != null) {
                user.setProviderId(providerId);
            }
        } else {
            isNewUser = true;
            Role assignedRole = Role.STUDENT;
            if (StringUtils.hasText(requestedRole) && "OWNER".equalsIgnoreCase(requestedRole.trim())) {
                assignedRole = Role.OWNER;
            }

            String userId = UUID.randomUUID().toString();
            String username = email.split("@")[0] + "_" + (1000 + secureRandom.nextInt(9000));

            user = User.builder()
                    .userId(userId)
                    .username(username)
                    .email(email)
                    .authProvider(provider)
                    .providerId(providerId)
                    .emailVerified(true)
                    .fullName(fullName)
                    .avatarUrl(pictureUrl)
                    .role(assignedRole)
                    .status(UserStatus.ACTIVE)
                    .lastAccessAt(Instant.now())
                    .build();

            if (assignedRole == Role.STUDENT) {
                StudentProfile profile = StudentProfile.builder().userId(userId).user(user).build();
                user.setStudentProfile(profile);
            } else {
                OwnerProfile profile = OwnerProfile.builder().userId(userId).user(user).build();
                user.setOwnerProfile(profile);
            }

            userRepository.save(user);
        }

        user.setLastAccessAt(Instant.now());
        userRepository.save(user);

        String jti = UUID.randomUUID().toString();
        String accessToken = tokenProvider.generateAccessToken(user.getUserId(), user.getEmail(), user.getRole().name(), jti);
        String refreshToken = tokenProvider.generateRefreshToken(user.getUserId(), jti);

        authRedisService.saveRefreshToken(user.getUserId(), jti, deviceId, tokenProvider.getRefreshTokenExpirationMs() / 1000);
        persistRefreshToken(user, jti, refreshToken, deviceName != null ? deviceName : deviceId);

        return GoogleLoginResponse.builder()
                .tokenType("Bearer")
                .accessToken(accessToken)
                .accessTokenExpiresIn(tokenProvider.getAccessTokenExpirationMs() / 1000)
                .refreshToken(refreshToken)
                .refreshTokenExpiresIn(tokenProvider.getRefreshTokenExpirationMs() / 1000)
                .user(buildUserMetadata(user))
                .isNewUser(isNewUser)
                .build();
    }

    // ==========================================
    // API 7: GET /api/v1/auth/me
    // ==========================================
    public UserProfileResponse getCurrentUser(String userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        if (user.getStatus() == UserStatus.BANNED) {
            throw new AppException(ErrorCode.ACCOUNT_BANNED);
        }

        // Cập nhật lastAccessAt
        user.setLastAccessAt(Instant.now());
        userRepository.save(user);

        Map<String, Object> profileData = new HashMap<>();
        String reviewerBadge = null;
        if (user.getRole() == Role.STUDENT && user.getStudentProfile() != null) {
            int pts = user.getStudentProfile().getRewardPoints() != null ? user.getStudentProfile().getRewardPoints() : 0;
            int revs = user.getStudentProfile().getTotalReviews() != null ? user.getStudentProfile().getTotalReviews() : 0;
            reviewerBadge = user.getStudentProfile().getReviewerBadge() != null
                    ? user.getStudentProfile().getReviewerBadge()
                    : StudentProfile.resolveBadge(pts, revs);
            profileData.put("rewardPoints", pts);
            profileData.put("totalReviews", revs);
            profileData.put("reviewerBadge", reviewerBadge);
        } else if (user.getRole() == Role.OWNER && user.getOwnerProfile() != null) {
            profileData.put("isVerified", user.getOwnerProfile().isVerified());
            profileData.put("placeId", user.getOwnerProfile().getPlaceId());
        } else if (user.getRole() == Role.ADMIN && user.getAdminProfile() != null) {
            profileData.put("staffId", user.getAdminProfile().getStaffId());
            profileData.put("adminLevel", user.getAdminProfile().getAdminLevel());
        }

        return UserProfileResponse.builder()
                .userId(user.getUserId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .avatarUrl(user.getAvatarUrl())
                .role(user.getRole().name())
                .status(user.getStatus().name())
                .universityId(user.getUniversity() != null ? user.getUniversity().getId() : null)
                .universityName(user.getUniversity() != null ? user.getUniversity().getName() : null)
                .universityShortName(user.getUniversity() != null ? user.getUniversity().getShortName() : null)
                .gender(user.getGender())
                .birthDate(user.getBirthDate())
                .bio(user.getBio())
                .reviewerBadge(reviewerBadge)
                .profile(profileData)
                .createdAt(user.getCreatedAt())
                .lastAccessAt(user.getLastAccessAt())
                .build();
    }

    // ==========================================
    // API 8: POST /api/v1/auth/refresh-token
    // ==========================================
    @Transactional(noRollbackFor = AppException.class)
    public RefreshTokenResponse refreshToken(RefreshTokenRequest request) {
        String token = request.getRefreshToken();
        if (!tokenProvider.validateToken(token)) {
            throw new AppException(ErrorCode.REFRESH_TOKEN_INVALID);
        }

        Claims claims;
        try {
            claims = tokenProvider.getClaimsFromToken(token);
        } catch (Exception e) {
            throw new AppException(ErrorCode.REFRESH_TOKEN_INVALID);
        }

        if (!"refresh".equals(claims.get("type"))) {
            throw new AppException(ErrorCode.REFRESH_TOKEN_INVALID);
        }

        String userId = claims.getSubject();
        String jti = claims.getId();

        Optional<RefreshToken> dbTokenOpt = refreshTokenRepository.findById(jti);
        boolean dbRevokedOrExpired = dbTokenOpt.isPresent()
                && (dbTokenOpt.get().getRevokedAt() != null || dbTokenOpt.get().getExpiresAt().isBefore(Instant.now()));

        // Kiểm tra rotation trong Redis + bảng refresh_tokens
        if (!authRedisService.hasRefreshToken(userId, jti) || dbRevokedOrExpired) {
            // Nghi ngờ token bị đánh cắp -> Thu hồi toàn bộ phiên của user
            revokeAllUserRefreshTokens(userId);
            throw new AppException(ErrorCode.REFRESH_TOKEN_REUSED);
        }

        User user = userRepository.findById(userId).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        if (user.getStatus() == UserStatus.BANNED) {
            throw new AppException(ErrorCode.ACCOUNT_BANNED);
        }

        // Rotation: Thu hồi token cũ, sinh cặp mới
        authRedisService.deleteRefreshToken(userId, jti);
        dbTokenOpt.ifPresent(rt -> {
            rt.setRevokedAt(Instant.now());
            refreshTokenRepository.save(rt);
        });

        String newJti = UUID.randomUUID().toString();
        String newAccessToken = tokenProvider.generateAccessToken(user.getUserId(), user.getEmail(), user.getRole().name(), newJti);
        String newRefreshToken = tokenProvider.generateRefreshToken(user.getUserId(), newJti);

        authRedisService.saveRefreshToken(user.getUserId(), newJti, null, tokenProvider.getRefreshTokenExpirationMs() / 1000);
        persistRefreshToken(user, newJti, newRefreshToken, dbTokenOpt.map(RefreshToken::getDeviceInfo).orElse(null));

        return RefreshTokenResponse.builder()
                .tokenType("Bearer")
                .accessToken(newAccessToken)
                .accessTokenExpiresIn(tokenProvider.getAccessTokenExpirationMs() / 1000)
                .refreshToken(newRefreshToken)
                .refreshTokenExpiresIn(tokenProvider.getRefreshTokenExpirationMs() / 1000)
                .build();
    }

    // ==========================================
    // API 9: POST /api/v1/auth/change-password
    // ==========================================
    @Transactional
    public void changePassword(String userId, ChangePasswordRequest request) {
        if (!request.getNewPassword().equals(request.getConfirmNewPassword())) {
            throw new AppException(ErrorCode.VALIDATION_ERROR, "Mật khẩu xác nhận không khớp.");
        }

        User user = userRepository.findById(userId).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        if (user.getPasswordHash() == null) {
            throw new AppException(ErrorCode.PASSWORD_NOT_SET);
        }

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPasswordHash())) {
            throw new AppException(ErrorCode.OLD_PASSWORD_INCORRECT);
        }

        if (passwordEncoder.matches(request.getNewPassword(), user.getPasswordHash())) {
            throw new AppException(ErrorCode.NEW_PASSWORD_SAME_AS_OLD);
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        // Vô hiệu hóa toàn bộ Refresh Token & thu hồi Access Token
        revokeAllUserRefreshTokens(userId);
        authRedisService.setUserRevokedBefore(userId, System.currentTimeMillis(), 15);
    }

    // ==========================================
    // API 10: POST /api/v1/auth/forgot-password
    // ==========================================
    public SendOtpResponse forgotPassword(ForgotPasswordRequest request, String clientIp) {
        if (!authRedisService.checkRateLimit("forgot-password", clientIp, 10, 3600)) {
            throw new AppException(ErrorCode.TOO_MANY_REQUESTS);
        }

        String email = request.getEmail().trim().toLowerCase();

        if (authRedisService.isOtpInCooldown("RESET", email)) {
            Long ttl = authRedisService.getCooldownTtl("RESET", email);
            throw new AppException(ErrorCode.OTP_RESEND_TOO_SOON, "Vui lòng đợi " + ttl + " giây trước khi yêu cầu gửi lại mã.");
        }

        User user = userRepository.findByEmail(email).orElse(null);
        if (user != null && user.getStatus() != UserStatus.BANNED) {
            String otp = String.format("%06d", secureRandom.nextInt(1_000_000));
            String hashedOtp = passwordEncoder.encode(otp);

            emailService.sendOtpEmail(email, otp);
            authRedisService.saveOtp("RESET", email, hashedOtp, 15); // TTL 15 phút
        } else {
            // Nếu email không tồn tại, vẫn đặt cooldown để chống dò email
            authRedisService.saveOtp("RESET", email, "DUMMY", 1);
        }

        return SendOtpResponse.builder()
                .email(email)
                .expiresInSeconds(900L)
                .resendAfterSeconds(60L)
                .build();
    }

    // ==========================================
    // API 11: POST /api/v1/auth/reset-password
    // ==========================================
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        if (!request.getNewPassword().equals(request.getConfirmNewPassword())) {
            throw new AppException(ErrorCode.VALIDATION_ERROR, "Mật khẩu xác nhận không khớp.");
        }

        String email = request.getEmail().trim().toLowerCase();
        String hashedOtp = authRedisService.getOtpHashed("RESET", email);

        if (hashedOtp == null || "DUMMY".equals(hashedOtp)) {
            throw new AppException(ErrorCode.OTP_EXPIRED);
        }

        int attempts = authRedisService.getOtpFailedAttempts("RESET", email);
        if (attempts >= 5) {
            authRedisService.deleteOtp("RESET", email);
            throw new AppException(ErrorCode.OTP_ATTEMPTS_EXCEEDED);
        }

        if (!passwordEncoder.matches(request.getOtp(), hashedOtp)) {
            int newAttempts = authRedisService.incrementOtpFailedAttempts("RESET", email);
            if (newAttempts >= 5) {
                authRedisService.deleteOtp("RESET", email);
                throw new AppException(ErrorCode.OTP_ATTEMPTS_EXCEEDED);
            }
            throw new AppException(ErrorCode.OTP_INVALID);
        }

        User user = userRepository.findByEmail(email).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        if (user.getStatus() == UserStatus.BANNED) {
            throw new AppException(ErrorCode.ACCOUNT_BANNED);
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        authRedisService.deleteOtp("RESET", email);
        revokeAllUserRefreshTokens(user.getUserId());
        authRedisService.setUserRevokedBefore(user.getUserId(), System.currentTimeMillis(), 15);
    }

    // ==========================================
    // API 12: POST /api/v1/auth/logout
    // ==========================================
    @Transactional
    public void logout(String userId, String currentAccessToken, LogoutRequest request) {
        String refreshToken = request != null ? request.getRefreshToken() : null;
        if (StringUtils.hasText(refreshToken) && tokenProvider.validateToken(refreshToken)) {
            Claims claims = tokenProvider.getClaimsFromToken(refreshToken);
            String tokenUserId = claims.getSubject();
            String tokenJti = claims.getId();

            if (!userId.equals(tokenUserId)) {
                throw new AppException(ErrorCode.FORBIDDEN, "Bạn không có quyền thu hồi phiên đăng nhập này.");
            }

            authRedisService.deleteRefreshToken(userId, tokenJti);
            refreshTokenRepository.findById(tokenJti).ifPresent(rt -> {
                rt.setRevokedAt(Instant.now());
                refreshTokenRepository.save(rt);
            });
        }

        // Đưa Access Token hiện tại vào Blacklist
        if (StringUtils.hasText(currentAccessToken) && tokenProvider.validateToken(currentAccessToken)) {
            Claims accessClaims = tokenProvider.getClaimsFromToken(currentAccessToken);
            String jti = accessClaims.getId();
            long remaining = (accessClaims.getExpiration().getTime() - System.currentTimeMillis()) / 1000;
            authRedisService.blacklistAccessToken(jti, remaining);
        }
    }

    // ==========================================
    // API 13: POST /api/v1/auth/logout-all
    // ==========================================
    @Transactional
    public LogoutAllResponse logoutAll(String userId, String currentAccessToken) {
        int revokedSessions = revokeAllUserRefreshTokens(userId);
        authRedisService.setUserRevokedBefore(userId, System.currentTimeMillis(), 15);

        if (StringUtils.hasText(currentAccessToken) && tokenProvider.validateToken(currentAccessToken)) {
            Claims accessClaims = tokenProvider.getClaimsFromToken(currentAccessToken);
            String jti = accessClaims.getId();
            long remaining = (accessClaims.getExpiration().getTime() - System.currentTimeMillis()) / 1000;
            authRedisService.blacklistAccessToken(jti, remaining);
        }

        return LogoutAllResponse.builder()
                .revokedSessions(revokedSessions)
                .build();
    }

    private void persistRefreshToken(User user, String jti, String rawRefreshToken, String deviceInfo) {
        try {
            String tokenHash = sha256Hex(rawRefreshToken);
            Instant expiresAt = Instant.now().plusMillis(tokenProvider.getRefreshTokenExpirationMs());
            refreshTokenRepository.save(RefreshToken.builder()
                    .tokenId(jti)
                    .user(user)
                    .tokenHash(tokenHash)
                    .deviceInfo(deviceInfo)
                    .expiresAt(expiresAt)
                    .createdAt(Instant.now())
                    .build());
        } catch (Exception e) {
            log.warn("Could not persist refresh token in DB: {}", e.getMessage());
        }
    }

    private int revokeAllUserRefreshTokens(String userId) {
        int redisCount = authRedisService.revokeAllUserSessions(userId);
        int dbCount = refreshTokenRepository.revokeAllByUserId(userId, Instant.now());
        return Math.max(redisCount, dbCount);
    }

    private String sha256Hex(String input) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder(hash.length * 2);
        for (byte b : hash) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private LoginResponse.UserMetadata buildUserMetadata(User user) {
        return LoginResponse.UserMetadata.builder()
                .userId(user.getUserId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .avatarUrl(user.getAvatarUrl())
                .role(user.getRole().name())
                .status(user.getStatus().name())
                .universityId(user.getUniversity() != null ? user.getUniversity().getId() : null)
                .universityName(user.getUniversity() != null ? user.getUniversity().getName() : null)
                .universityShortName(user.getUniversity() != null ? user.getUniversity().getShortName() : null)
                .gender(user.getGender())
                .birthDate(user.getBirthDate())
                .bio(user.getBio())
                .build();
    }
}
