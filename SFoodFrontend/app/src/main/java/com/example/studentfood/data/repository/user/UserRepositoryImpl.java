package com.example.studentfood.data.repository.user;

import android.util.Log;

import com.example.studentfood.data.local.UserLocalDataSource;
import com.example.studentfood.data.remote.datasource.UniversityRemoteDataSource;
import com.example.studentfood.data.remote.datasource.UserRemoteDataSource;
import com.example.studentfood.domain.model.auth.SavedAccountData;
import com.example.studentfood.domain.model.user.AdminActiveUser;
import com.example.studentfood.domain.model.user.OwnerProfile;
import com.example.studentfood.domain.model.user.User;
import com.example.studentfood.domain.repository.user.UserRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentHashMap;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;
import io.reactivex.rxjava3.subjects.BehaviorSubject;

@Singleton
public class UserRepositoryImpl implements UserRepository {

    private static final String TAG = "UserRepositoryImpl";

    private final UserRemoteDataSource userRemoteDataSource;
    private final UniversityRemoteDataSource universityRemoteDataSource;
    private final UserLocalDataSource localDataSource;

    private final Map<String, User> userCache = new ConcurrentHashMap<>();
    private final Map<String, BehaviorSubject<User>> userSubjects = new ConcurrentHashMap<>();

    @Inject
    public UserRepositoryImpl(
            UserRemoteDataSource userRemoteDataSource,
            UniversityRemoteDataSource universityRemoteDataSource,
            UserLocalDataSource localDataSource
    ) {
        this.userRemoteDataSource = userRemoteDataSource;
        this.universityRemoteDataSource = universityRemoteDataSource;
        this.localDataSource = localDataSource;
    }

    private void cacheUser(User user) {
        if (user == null || user.userId == null) return;
        if (user.role == User.Role.STUDENT && user.studentProfile != null && user.studentProfile.userId == null) {
            user.studentProfile.userId = user.userId;
        } else if (user.role == User.Role.OWNER && user.ownerProfile != null && user.ownerProfile.userId == null) {
            user.ownerProfile.userId = user.userId;
        }
        userCache.put(user.userId, user);
        BehaviorSubject<User> subject = userSubjects.get(user.userId);
        if (subject != null) {
            subject.onNext(user);
        }
    }

    private User findCachedOrSessionUser(String userId) {
        if (userId == null) return null;
        User cached = userCache.get(userId);
        if (cached != null) return cached;

        User sessionUser = localDataSource.getUserSession();
        if (sessionUser != null && userId.equals(sessionUser.userId)) {
            userCache.put(userId, sessionUser);
            return sessionUser;
        }
        return null;
    }

    // ============================================================
    // CREATE / INSERT
    // ============================================================

    @Override
    public Completable insert(User user) {
        return Completable.fromAction(() -> cacheUser(user))
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Completable insertAll(List<User> users) {
        return Completable.fromAction(() -> {
            if (users != null) {
                for (User user : users) {
                    cacheUser(user);
                }
            }
        }).subscribeOn(Schedulers.io());
    }

    // ============================================================
    // READ / QUERY
    // ============================================================

    @Override
    public Single<User> getById(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            return Single.error(new IllegalArgumentException("userId is empty"));
        }
        User cached = findCachedOrSessionUser(userId);
        if (cached != null) {
            return Single.just(cached);
        }
        return userRemoteDataSource.getUser(userId)
                .doOnSuccess(this::cacheUser)
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Single<User> getFullUserProfile(String userId) {
        return getById(userId);
    }

    @Override
    public Single<User> fetchAndCacheUserProfile(String userId) {
        return userRemoteDataSource.getUser(userId)
                .doOnSuccess(networkUser -> {
                    cacheUser(networkUser);
                    String currentId = localDataSource.getCurrentUserId();
                    if (currentId != null && currentId.equals(userId)) {
                        localDataSource.saveUserSession(networkUser);
                    }
                })
                .onErrorResumeNext(throwable -> {
                    User cached = findCachedOrSessionUser(userId);
                    if (cached != null) {
                        return Single.just(cached);
                    }
                    return Single.error(throwable);
                })
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Single<User> getByEmail(String email) {
        return Single.fromCallable(() -> {
            if (email != null) {
                for (User user : userCache.values()) {
                    if (email.equalsIgnoreCase(user.email)) {
                        return user;
                    }
                }
                User sessionUser = localDataSource.getUserSession();
                if (sessionUser != null && email.equalsIgnoreCase(sessionUser.email)) {
                    cacheUser(sessionUser);
                    return sessionUser;
                }
            }
            throw new NoSuchElementException("User not found for email: " + email);
        }).subscribeOn(Schedulers.io());
    }

    @Override
    public Single<User> getByUsername(String username) {
        return Single.fromCallable(() -> {
            if (username != null) {
                for (User user : userCache.values()) {
                    if (username.equalsIgnoreCase(user.username)) {
                        return user;
                    }
                }
                User sessionUser = localDataSource.getUserSession();
                if (sessionUser != null && username.equalsIgnoreCase(sessionUser.username)) {
                    cacheUser(sessionUser);
                    return sessionUser;
                }
            }
            throw new NoSuchElementException("User not found for username: " + username);
        }).subscribeOn(Schedulers.io());
    }

    @Override
    public Single<Boolean> isUsernameTaken(String username, String currentUserId) {
        return Single.fromCallable(() -> {
            if (username == null) return false;
            for (User user : userCache.values()) {
                if (username.equalsIgnoreCase(user.username)
                        && (currentUserId == null || !currentUserId.equals(user.userId))) {
                    return true;
                }
            }
            return false;
        }).subscribeOn(Schedulers.io());
    }

    @Override
    public Completable registerUsername(String username, String userId) {
        return Completable.complete();
    }

    @Override
    public Single<List<User>> getAll() {
        return Single.fromCallable(() -> (List<User>) new ArrayList<>(userCache.values()))
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Single<Integer> countUsersByUniversity(String universityId) {
        if (universityId == null || universityId.trim().isEmpty()) {
            return Single.just(1);
        }
        String trimmedId = universityId.trim();
        return universityRemoteDataSource.getUniversityMemberCount(trimmedId)
                .map(count -> Math.max(count, 1))
                .onErrorReturn(err -> {
                    Log.w(TAG, "Không lấy được memberCount từ backend: " + err.getMessage());
                    return 1;
                })
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Single<List<AdminActiveUser>> getActiveUsersForAdmin() {
        return Single.just(new ArrayList<>());
    }

    @Override
    public Completable recordLastAccess(String userId) {
        return Completable.complete();
    }

    // ============================================================
    // UPDATE
    // ============================================================

    @Override
    public Completable update(User user) {
        return Completable.fromAction(() -> {
            cacheUser(user);
            if (user != null && user.userId != null) {
                String currentId = localDataSource.getCurrentUserId();
                if (user.userId.equals(currentId)) {
                    localDataSource.saveUserSession(user);
                }
            }
        }).subscribeOn(Schedulers.io());
    }

    @Override
    public Single<Boolean> updateProfile(User user) {
        Map<String, Object> req = new HashMap<>();
        if (user.fullName != null) req.put("fullName", user.fullName);
        if (user.avatarUrl != null) req.put("avatarUrl", user.avatarUrl);
        if (user.bio != null) req.put("bio", user.bio);
        if (user.gender != null) req.put("gender", user.gender);
        if (user.getUniversityId() != null) req.put("universityId", user.getUniversityId());
        if (user.birthDate > 0) {
            try {
                java.time.LocalDate ld = java.time.Instant.ofEpochMilli(user.birthDate)
                        .atZone(java.time.ZoneId.systemDefault())
                        .toLocalDate();
                req.put("birthDate", ld.toString());
            } catch (Exception ignored) {}
        }

        return Completable.fromAction(() -> {
                    cacheUser(user);
                    localDataSource.saveUserSession(user);
                })
                .andThen(userRemoteDataSource.updateUser(user.userId, req)
                        .map(remoteUser -> {
                            if (remoteUser != null) {
                                if (remoteUser.studentProfile == null && user.studentProfile != null) {
                                    remoteUser.studentProfile = user.studentProfile;
                                }
                                if (remoteUser.ownerProfile == null && user.ownerProfile != null) {
                                    remoteUser.ownerProfile = user.ownerProfile;
                                }
                                if (user.isUniversitySelected()) {
                                    remoteUser.setUniversitySelected(true);
                                }
                                cacheUser(remoteUser);
                                localDataSource.saveUserSession(remoteUser);
                            }
                            return true;
                        }))
                .onErrorReturn(error -> {
                    Log.e(TAG, "Lỗi cập nhật hồ sơ backend: " + error.getMessage(), error);
                    return false;
                })
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Completable updateStatus(String userId, User.Status status) {
        return Completable.fromAction(() -> {
            User cached = findCachedOrSessionUser(userId);
            if (cached != null) {
                cached.status = status != null ? status : User.Status.ACTIVE;
                cacheUser(cached);
                if (userId != null && userId.equals(localDataSource.getCurrentUserId())) {
                    localDataSource.saveUserSession(cached);
                }
            }
        }).subscribeOn(Schedulers.io());
    }

    @Override
    public Completable updateRole(String userId, User.Role role) {
        return Completable.fromAction(() -> {
            User cached = findCachedOrSessionUser(userId);
            if (cached != null) {
                cached.role = role != null ? role : User.Role.STUDENT;
                cacheUser(cached);
                if (userId != null && userId.equals(localDataSource.getCurrentUserId())) {
                    localDataSource.saveUserSession(cached);
                }
            }
        }).subscribeOn(Schedulers.io());
    }

    @Override
    public Completable syncUpdateRole(String userId, User.Role role) {
        return updateRole(userId, role);
    }

    // ============================================================
    // DELETE
    // ============================================================

    @Override
    public Completable delete(User user) {
        return Completable.fromAction(() -> {
            if (user != null && user.userId != null) {
                userCache.remove(user.userId);
                userSubjects.remove(user.userId);
            }
        }).subscribeOn(Schedulers.io());
    }

    @Override
    public Completable deleteUserAndProfileData(String userId) {
        return Completable.fromAction(() -> {
            if (userId != null) {
                userCache.remove(userId);
                userSubjects.remove(userId);
            }
        }).subscribeOn(Schedulers.io());
    }

    // ============================================================
    // OWNER
    // ============================================================

    @Override
    public Single<OwnerProfile> getOwner(String userId) {
        return getFullUserProfile(userId)
                .map(user -> {
                    if (user.ownerProfile != null) {
                        return user.ownerProfile;
                    }
                    OwnerProfile op = new OwnerProfile();
                    op.userId = user.userId != null ? user.userId : userId;
                    return op;
                })
                .subscribeOn(Schedulers.io());
    }

    // ============================================================
    // OBSERVABLE & LIVE DATA (BRIDGED)
    // ============================================================

    @Override
    public Observable<String> observeUserAvatar(String userId) {
        return observeUser(userId)
                .map(user -> user.avatarUrl != null ? user.avatarUrl : "")
                .distinctUntilChanged()
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Observable<User> observeUser(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            return Observable.empty();
        }
        BehaviorSubject<User> subject = userSubjects.computeIfAbsent(userId, k -> BehaviorSubject.create());
        if (subject.getValue() == null) {
            User cached = findCachedOrSessionUser(userId);
            if (cached != null) {
                subject.onNext(cached);
            } else {
                userRemoteDataSource.getUser(userId)
                        .subscribeOn(Schedulers.io())
                        .subscribe(this::cacheUser, err -> {});
            }
        }
        return subject.subscribeOn(Schedulers.io());
    }

    // ============================================================
    // SESSION MANAGEMENT
    // ============================================================

    @Override
    public void saveUserSession(User user) {
        localDataSource.saveUserSession(user);
        cacheUser(user);
    }

    @Override
    public User getCurrentUser() {
        return localDataSource.getUserSession();
    }

    @Override
    public String getCurrentUserId() {
        return localDataSource.getCurrentUserId();
    }

    @Override
    public void clearSession() {
        localDataSource.clearSession();
        userCache.clear();
        userSubjects.clear();
    }

    @Override
    public boolean isLoggedIn() {
        return localDataSource.isLoggedIn();
    }

    @Override
    public boolean isFirstTimeLaunch() {
        return localDataSource.isFirstTimeLaunch();
    }

    @Override
    public void setFirstTimeLaunch(boolean isFirstTime) {
        localDataSource.setFirstTimeLaunch(isFirstTime);
    }

    @Override
    public SavedAccountData getSavedAccount() {
        return localDataSource.getSavedAccount();
    }

    @Override
    public void saveSavedAccount(SavedAccountData data) {
        localDataSource.saveSavedAccount(data);
    }

    @Override
    public void clearSavedAccount() {
        localDataSource.clearSavedAccount();
    }

    // ============================================================
    // BIOMETRIC (Sinh trắc học vân tay)
    // ============================================================

    @Override
    public boolean isBiometricEnabled(String userId) {
        return localDataSource.isBiometricEnabled(userId);
    }

    @Override
    public void setBiometricEnabled(String userId, boolean enabled) {
        localDataSource.setBiometricEnabled(userId, enabled);
    }
}
