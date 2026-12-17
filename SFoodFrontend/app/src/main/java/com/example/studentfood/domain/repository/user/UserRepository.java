package com.example.studentfood.domain.repository.user;

import androidx.lifecycle.LiveData;

import com.example.studentfood.domain.model.user.OwnerProfile;
import com.example.studentfood.domain.model.user.AdminActiveUser;
import com.example.studentfood.domain.model.user.User;

import java.util.List;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;

public interface UserRepository {

    // ============================================================
    // CREATE / INSERT
    // ============================================================

    Completable insert(User user);

    Completable insertAll(List<User> users);

    // ============================================================
    // READ / QUERY
    // ============================================================

    Single<User> getById(String userId);

    Single<User> getFullUserProfile(String userId);

    /**
     * Kéo dữ liệu tươi mới từ Firestore về -> Cập nhật Local DB (Room & Session) -> Trả về User
     */
    Single<User> fetchAndCacheUserProfile(String userId);

    Single<User> getByEmail(String email);

    Single<User> getByUsername(String username);

    Single<Boolean> isUsernameTaken(String username, String currentUserId);

    Completable registerUsername(String username, String userId);

    Single<List<User>> getAll();

    Single<Integer> countUsersByUniversity(String universityId);

    Single<List<AdminActiveUser>> getActiveUsersForAdmin();

    Completable recordLastAccess(String userId);

    Single<OwnerProfile> getOwner(String userId);

    // ============================================================
    // UPDATE
    // ============================================================

    Completable update(User user);

    /**
     * Cập nhật thông tin profile cá nhân và đồng bộ hai chiều (Room + Firestore).
     */
    Single<Boolean> updateProfile(User user);

    Completable updateStatus(String userId, User.Status status);

    Completable updateRole(String userId, User.Role role);

    Completable syncUpdateRole(String userId, User.Role role);

    // ============================================================
    // DELETE
    // ============================================================

    Completable delete(User user);

    /**
     * Xóa user cùng toàn bộ profile con (Student/Owner/Admin profile) gắn với user đó.
     */
    Completable deleteUserAndProfileData(String userId);

    // ============================================================
    // REACTIVE OBSERVERS (RXJAVA 3)
    // ============================================================

    Observable<String> observeUserAvatar(String userId);
    Observable<User> observeUser(String userId);

    // ============================================================
    // SESSION MANAGEMENT
    // ============================================================

    void saveUserSession(User user);

    User getCurrentUser();

    String getCurrentUserId();

    void clearSession();

    boolean isLoggedIn();

    boolean isFirstTimeLaunch();

    void setFirstTimeLaunch(boolean isFirstTime);

    // ============================================================
    // SAVED ACCOUNT (cho màn hình LoginFragmentSaved)
    // ============================================================

    com.example.studentfood.domain.model.auth.SavedAccountData getSavedAccount();

    void saveSavedAccount(com.example.studentfood.domain.model.auth.SavedAccountData data);

    void clearSavedAccount();

    // ============================================================
    // BIOMETRIC (Sinh trắc học vân tay)
    // ============================================================

    boolean isBiometricEnabled(String userId);

    void setBiometricEnabled(String userId, boolean enabled);
}
