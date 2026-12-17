package com.example.studentfood.data.repository.auth;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.example.studentfood.data.dto.DtoMapUtils;
import com.example.studentfood.data.local.UserLocalDataSource;
import com.example.studentfood.data.mapper.UserBackendMapper;
import com.example.studentfood.data.remote.datasource.AuthRemoteDataSource;
import com.example.studentfood.data.remote.datasource.UserRemoteDataSource;
import com.example.studentfood.domain.model.user.User;
import com.example.studentfood.domain.repository.auth.AuthRepository;
import com.example.studentfood.domain.repository.common.AppStateRepository;

import java.util.Map;

import javax.inject.Inject;
import javax.inject.Singleton;

import dagger.hilt.android.qualifiers.ApplicationContext;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;

@Singleton
public class AuthRepositoryImpl implements AuthRepository {

    private static final String TAG = "AuthRepositoryImpl";

    private final AuthRemoteDataSource authRemoteDataSource;
    private final UserRemoteDataSource userRemoteDataSource;
    private final AppStateRepository appStateRepository;
    private final UserLocalDataSource userLocalDataSource;
    private final SharedPreferences sharedPreferences;
    private final dagger.Lazy<com.example.studentfood.domain.repository.common.NotificationRepository> notificationRepositoryProvider;

    @Inject
    public AuthRepositoryImpl(
            AuthRemoteDataSource authRemoteDataSource,
            UserRemoteDataSource userRemoteDataSource,
            AppStateRepository appStateRepository,
            UserLocalDataSource userLocalDataSource,
            @ApplicationContext Context context,
            dagger.Lazy<com.example.studentfood.domain.repository.common.NotificationRepository> notificationRepositoryProvider
    ) {
        this.authRemoteDataSource = authRemoteDataSource;
        this.userRemoteDataSource = userRemoteDataSource;
        this.appStateRepository = appStateRepository;
        this.userLocalDataSource = userLocalDataSource;
        this.sharedPreferences = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE);
        this.notificationRepositoryProvider = notificationRepositoryProvider;
    }

    @Override
    public Single<User> getCurrentUser(boolean forceRefresh) {
        String token = appStateRepository.getAuthToken();
        if (token == null || token.trim().isEmpty()) {
            return Single.error(new IllegalStateException("Chưa đăng nhập"));
        }

        User cachedUser = userLocalDataSource.getUserSession();

        if (!forceRefresh && cachedUser != null) {
            return Single.just(cachedUser);
        }

        // Gọi Backend lấy thông tin mới nhất
        return authRemoteDataSource.getCurrentUser()
                .map(UserBackendMapper::toDomain)
                .flatMap(user -> saveToLocal(user).toSingleDefault(user))
                .onErrorResumeNext(throwable -> {
                    Log.w(TAG, "Không thể lấy hồ sơ mới từ backend, sử dụng session local: " + throwable.getMessage());
                    if (cachedUser != null) {
                        return Single.just(cachedUser);
                    }
                    return Single.error(throwable);
                })
                .subscribeOn(Schedulers.io());
    }

    private Completable saveToLocal(User user) {
        if (user == null) return Completable.complete();

        return Completable.fromAction(() -> {
            if (user.role == User.Role.STUDENT && user.studentProfile != null) {
                user.studentProfile.userId = user.userId;
            } else if (user.role == User.Role.OWNER && user.ownerProfile != null) {
                user.ownerProfile.userId = user.userId;
            }
            userLocalDataSource.saveUserSession(user);
        });
    }

    @Override
    public Single<User> loginWithEmailPassword(String email, String password) {
        return authRemoteDataSource.login(email, password)
                .flatMap(authResponse -> handleAuthResponseSuccess(authResponse, false, false))
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Completable sendRegisterOtp(String email) {
        return authRemoteDataSource.sendOtp(email)
                .ignoreElement()
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Single<String> verifyRegisterOtp(String email, String otp) {
        return authRemoteDataSource.verifyOtp(email, otp)
                .flatMap(data -> {
                    Object tokenObj = data != null ? data.get("verificationToken") : null;
                    String token = tokenObj != null ? tokenObj.toString().trim() : "";
                    if (token.isEmpty()) {
                        return Single.error(new Exception("Không nhận được mã xác thực từ máy chủ."));
                    }
                    return Single.just(token);
                })
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Single<User> registerWithEmailPassword(String email, String password) {
        return registerWithEmailPassword(email, password, null);
    }

    @Override
    public Single<User> registerWithEmailPassword(String email, String password, String verificationToken) {
        String rawPrefix = (email != null && email.contains("@")) ? email.split("@")[0] : "";
        String sanitized = rawPrefix.replaceAll("[^a-zA-Z0-9_]", "");
        if (sanitized.isEmpty()) {
            sanitized = "user";
        }
        if (sanitized.length() > 24) {
            sanitized = sanitized.substring(0, 24);
        }
        int suffix = 1000 + new java.util.Random().nextInt(9000);
        String uniqueUsername = sanitized + "_" + suffix;
        String fullName = !rawPrefix.trim().isEmpty() ? rawPrefix.trim() : "Sinh viên";

        return authRemoteDataSource.register(email, password, fullName, uniqueUsername, "STUDENT", verificationToken)
                .flatMap(registerResp -> {
                    String accessToken = DtoMapUtils.str(registerResp, "accessToken");
                    if (accessToken != null && !accessToken.trim().isEmpty()) {
                        return handleAuthResponseSuccess(registerResp, true, false);
                    }
                    // Backend /api/v1/auth/register trả RegisterResponse không kèm JWT token,
                    // tự động đăng nhập ngay sau khi tạo tài khoản để nhận accessToken & refreshToken.
                    return authRemoteDataSource.login(email, password)
                            .flatMap(loginResp -> handleAuthResponseSuccess(loginResp, true, false));
                })
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Single<User> signInWithGoogle(String idToken) {
        return authRemoteDataSource.googleLogin(idToken)
                .flatMap(authResponse -> {
                    boolean isNew = DtoMapUtils.boolVal(authResponse, "isNewUser", false);
                    return handleAuthResponseSuccess(authResponse, isNew, true);
                })
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Completable sendPasswordResetEmail(String email) {
        return authRemoteDataSource.forgotPassword(email)
                .ignoreElement()
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Single<User> refreshSession() {
        String refreshToken = appStateRepository.getRefreshToken();
        if (refreshToken == null || refreshToken.trim().isEmpty()) {
            return Single.error(new IllegalStateException("Phiên đăng nhập đã hết hạn. Vui lòng xác thực lại."));
        }
        return authRemoteDataSource.refreshToken(refreshToken.trim())
                .flatMap(authResponse -> {
                    String accessToken = DtoMapUtils.str(authResponse, "accessToken");
                    if (authResponse == null || accessToken == null) {
                        return Single.error(new Exception("Không thể làm mới phiên đăng nhập."));
                    }
                    appStateRepository.saveAuthToken(accessToken);
                    String newRefreshToken = DtoMapUtils.str(authResponse, "refreshToken");
                    if (newRefreshToken != null && !newRefreshToken.trim().isEmpty()) {
                        appStateRepository.saveRefreshToken(newRefreshToken);
                    }
                    appStateRepository.setLoggedIn(true);
                    return getCurrentUser(true);
                })
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Completable logout() {
        User currentUser = userLocalDataSource.getUserSession();
        boolean keepRefreshTokenForBiometric = currentUser != null
                && currentUser.userId != null
                && userLocalDataSource.isBiometricEnabled(currentUser.userId);
        String refreshTokenToRevoke = keepRefreshTokenForBiometric
                ? null
                : appStateRepository.getRefreshToken();

        return authRemoteDataSource.logout(refreshTokenToRevoke)
                .andThen(Completable.fromAction(() -> {
                    if (currentUser != null) {
                        userLocalDataSource.saveOrUpdateSavedAccountFromUser(currentUser, null);
                    }
                    userLocalDataSource.clearSession();
                    if (keepRefreshTokenForBiometric) {
                        appStateRepository.clearAuthSessionKeepRefreshToken();
                    } else {
                        appStateRepository.clearSession();
                    }
                    sharedPreferences.edit().remove("selected_role").apply();
                }))
                .subscribeOn(Schedulers.io());
    }

    private Single<User> handleAuthResponseSuccess(
            Map<String, Object> authResponse,
            boolean isNewRegistration,
            boolean isGoogleLogin
    ) {
        String accessToken = DtoMapUtils.str(authResponse, "accessToken");
        if (authResponse == null || accessToken == null) {
            return Single.error(new Exception("Xác thực backend thất bại: Phản hồi trống"));
        }

        // 1. Lưu JWT Tokens
        appStateRepository.saveAuthToken(accessToken);
        String refreshToken = DtoMapUtils.str(authResponse, "refreshToken");
        if (refreshToken != null) {
            appStateRepository.saveRefreshToken(refreshToken);
        }
        appStateRepository.setLoggedIn(true);

        // 2. Chuyển đổi thông tin User
        User user;
        Map<String, Object> userMap = DtoMapUtils.subMap(authResponse, "user");
        if (userMap != null) {
            user = UserBackendMapper.toDomain(userMap);
        } else {
            user = new User();
            user.role = User.Role.STUDENT;
            user.status = User.Status.ACTIVE;
        }

        long now = System.currentTimeMillis();
        if (user.createdAt <= 0) {
            user.createdAt = now;
        }
        user.updatedAt = now;

        // 3. Đồng bộ dữ liệu xuống Session SharedPreferences
        Completable welcomeNotiCompletable = isNewRegistration
                ? notificationRepositoryProvider.get().createNotification(new com.example.studentfood.domain.model.common.Notification(
                java.util.UUID.randomUUID().toString(),
                user.userId,
                "Chào mừng bạn đến với StudentFood! 🐼",
                "Khám phá ngay các quán ăn ngon, bổ, rẻ xung quanh trường đại học của bạn nhé!",
                com.example.studentfood.domain.model.common.Notification.NotificationType.SYSTEM
        )).onErrorComplete()
                : Completable.complete();

        return saveToLocal(user)
                .andThen(welcomeNotiCompletable)
                .doOnComplete(() -> {
                    userLocalDataSource.saveUserSession(user);
                    userLocalDataSource.saveOrUpdateSavedAccountFromUser(user, isGoogleLogin);
                })
                .toSingleDefault(user);
    }
}
