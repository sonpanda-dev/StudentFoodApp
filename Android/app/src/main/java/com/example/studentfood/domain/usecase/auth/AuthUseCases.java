package com.example.studentfood.domain.usecase.auth;

import com.example.studentfood.data.remote.fcm.FcmTokenManager;
import com.example.studentfood.domain.model.auth.SavedAccountData;
import com.example.studentfood.domain.model.user.User;
import com.example.studentfood.domain.repository.auth.AuthRepository;
import com.example.studentfood.domain.repository.common.NotificationRepository;
import com.example.studentfood.domain.repository.common.UniversityRepository;
import com.example.studentfood.domain.repository.user.UserRepository;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

/**
 * Tập hợp các UseCase xác thực, phiên đăng nhập và tài khoản người dùng.
 */
@Singleton
public class AuthUseCases {

    private final AuthRepository authRepository;
    private final UserRepository userRepository;
    private final UniversityRepository universityRepository;
    private final NotificationRepository notificationRepository;
    private final FcmTokenManager fcmTokenManager;

    @Inject
    public AuthUseCases(
            AuthRepository authRepository,
            UserRepository userRepository,
            UniversityRepository universityRepository,
            NotificationRepository notificationRepository,
            FcmTokenManager fcmTokenManager
    ) {
        this.authRepository = authRepository;
        this.userRepository = userRepository;
        this.universityRepository = universityRepository;
        this.notificationRepository = notificationRepository;
        this.fcmTokenManager = fcmTokenManager;
    }

    public Single<User> loginWithEmailPassword(String email, String password) {
        return authRepository.loginWithEmailPassword(email, password);
    }

    public Completable sendRegisterOtp(String email) {
        return authRepository.sendRegisterOtp(email);
    }

    public Single<String> verifyRegisterOtp(String email, String otp) {
        return authRepository.verifyRegisterOtp(email, otp);
    }

    public Single<User> registerWithEmailPassword(String email, String password) {
        return authRepository.registerWithEmailPassword(email, password);
    }

    public Single<User> registerWithEmailPassword(String email, String password, String verificationToken) {
        return authRepository.registerWithEmailPassword(email, password, verificationToken);
    }

    public Single<User> signInWithGoogle(String idToken) {
        return authRepository.signInWithGoogle(idToken);
    }

    public Completable sendPasswordResetEmail(String email) {
        return authRepository.sendPasswordResetEmail(email);
    }

    public Completable logout() {
        return Completable.fromAction(notificationRepository::stopRealtimeSync)
                .andThen(Completable.fromAction(fcmTokenManager::removeCurrentToken))
                .andThen(authRepository.logout())
                .andThen(Completable.fromAction(userRepository::clearSession));
    }

    public SavedAccountData getSavedAccount() {
        return userRepository.getSavedAccount();
    }

    public User.Role determineRoleForNewUser(String email) {
        return User.Role.STUDENT;
    }

    public Single<User.Role> determineRoleForExistingUser(String userId, String email) {
        return userRepository.fetchAndCacheUserProfile(userId)
                .map(user -> user != null && user.role != null ? user.role : User.Role.STUDENT)
                .onErrorResumeNext(throwable ->
                        userRepository.getFullUserProfile(userId)
                                .map(user -> user != null && user.role != null ? user.role : User.Role.STUDENT)
                                .onErrorReturnItem(User.Role.STUDENT)
                );
    }

    public Single<String> generateUsername(String universityId, String prefix) {
        return universityRepository.incrementUniversityCounter(universityId, prefix)
                .map(newNumber -> prefix + "er" + String.format("%02d", newNumber));
    }

    public Single<User> migrateUserUid(User user, String oldUserId, String newFirebaseUid) {
        if (user == null || oldUserId == null || newFirebaseUid == null) {
            return Single.error(new IllegalArgumentException("Thông tin user/UID không hợp lệ"));
        }
        if (oldUserId.equals(newFirebaseUid)) {
            return Single.just(user);
        }

        return userRepository.deleteUserAndProfileData(oldUserId)
                .andThen(Single.defer(() -> {
                    user.userId = newFirebaseUid;
                    return userRepository.insert(user).andThen(Single.just(user));
                }));
    }
}
