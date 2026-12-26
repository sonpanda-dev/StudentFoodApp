package com.example.studentfood.data.local;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

import com.example.studentfood.domain.model.auth.SavedAccountData;
import com.example.studentfood.domain.model.user.User;
import com.google.gson.Gson;

import javax.inject.Inject;
import javax.inject.Singleton;

import dagger.hilt.android.qualifiers.ApplicationContext;

/**
 * Local data source for managing user session and saved account data using SharedPreferences.
 */
@Singleton
public class UserLocalDataSource {
    private static final String PREF_NAME = "user_session";
    private static final String KEY_USER_SESSION = "user_session_json";
    private static final String KEY_CURRENT_USER_ID = "current_user_id";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_IS_FIRST_TIME = "is_first_time";
    private static final String KEY_SAVED_ACCOUNT = "saved_account_json";
    private static final String KEY_BIOMETRIC_PREFIX = "biometric_";

    private final SharedPreferences prefs;
    private final Gson gson;

    @Inject
    public UserLocalDataSource(@ApplicationContext Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        this.gson = new Gson();
    }

    // ==================== USER SESSION ====================

    public void saveUserSession(@Nullable User user) {
        if (user == null) {
            clearSession();
            return;
        }
        String json = gson.toJson(user);
        prefs.edit()
                .putString(KEY_USER_SESSION, json)
                .putString(KEY_CURRENT_USER_ID, user.userId)
                .putBoolean(KEY_IS_LOGGED_IN, true)
                .apply();
        syncSavedAccountIfMatches(user);
    }

    @Nullable
    public User getUserSession() {
        String json = prefs.getString(KEY_USER_SESSION, null);
        if (json == null || json.isEmpty()) {
            return null;
        }
        try {
            return gson.fromJson(json, User.class);
        } catch (Exception e) {
            return null;
        }
    }

    @Nullable
    public String getCurrentUserId() {
        return prefs.getString(KEY_CURRENT_USER_ID, null);
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public void clearSession() {
        prefs.edit()
                .remove(KEY_USER_SESSION)
                .remove(KEY_CURRENT_USER_ID)
                .putBoolean(KEY_IS_LOGGED_IN, false)
                .apply();
    }

    // ==================== FIRST TIME LAUNCH ====================

    public boolean isFirstTimeLaunch() {
        return prefs.getBoolean(KEY_IS_FIRST_TIME, true);
    }

    public void setFirstTimeLaunch(boolean isFirstTime) {
        prefs.edit().putBoolean(KEY_IS_FIRST_TIME, isFirstTime).apply();
    }

    // ==================== SAVED ACCOUNT ====================

    @Nullable
    public SavedAccountData getSavedAccount() {
        String json = prefs.getString(KEY_SAVED_ACCOUNT, null);
        if (json == null || json.isEmpty()) {
            return null;
        }
        try {
            SavedAccountData data = gson.fromJson(json, SavedAccountData.class);
            if (data != null && data.userId != null) {
                data.isBiometricEnabled = isBiometricEnabled(data.userId);
            }
            return data;
        } catch (Exception e) {
            return null;
        }
    }

    public void saveSavedAccount(@Nullable SavedAccountData data) {
        if (data == null) {
            clearSavedAccount();
            return;
        }
        String json = gson.toJson(data);
        prefs.edit().putString(KEY_SAVED_ACCOUNT, json).apply();
    }

    public void saveOrUpdateSavedAccountFromUser(@Nullable User user, @Nullable Boolean isGoogleAccount) {
        if (user == null || user.email == null || user.email.trim().isEmpty()) {
            return;
        }
        SavedAccountData existing = getSavedAccount();
        boolean sameAccount = existing != null && (
                (user.userId != null && user.userId.equals(existing.userId))
                        || (existing.email != null && user.email.equalsIgnoreCase(existing.email))
        );

        boolean resolvedGoogle = isGoogleAccount != null
                ? isGoogleAccount
                : (sameAccount && existing.isGoogleAccount());

        SavedAccountData data = new SavedAccountData();
        data.userId = user.userId;
        data.email = user.email.trim();
        data.fullName = user.fullName;
        data.avatarUrl = user.avatarUrl;
        data.role = user.role;
        data.universityName = (user.universityName != null && !user.universityName.trim().isEmpty())
                ? user.universityName
                : user.universityShortName;
        data.setGoogleAccount(resolvedGoogle);
        data.isBiometricEnabled = isBiometricEnabled(user.userId);
        data.savedAt = System.currentTimeMillis();
        saveSavedAccount(data);
    }

    private void syncSavedAccountIfMatches(@Nullable User user) {
        if (user == null || user.email == null || user.email.trim().isEmpty()) {
            return;
        }
        SavedAccountData existing = getSavedAccount();
        if (existing == null) {
            return;
        }
        boolean sameAccount = (user.userId != null && user.userId.equals(existing.userId))
                || (existing.email != null && user.email.equalsIgnoreCase(existing.email));
        if (sameAccount) {
            saveOrUpdateSavedAccountFromUser(user, null);
        }
    }

    public void clearSavedAccount() {
        prefs.edit().remove(KEY_SAVED_ACCOUNT).apply();
    }

    // ==================== BIOMETRIC ====================

    public boolean isBiometricEnabled(@Nullable String userId) {
        if (userId == null) return false;
        return prefs.getBoolean(KEY_BIOMETRIC_PREFIX + userId, false);
    }

    public void setBiometricEnabled(@Nullable String userId, boolean enabled) {
        if (userId == null) return;
        prefs.edit().putBoolean(KEY_BIOMETRIC_PREFIX + userId, enabled).apply();
        SavedAccountData saved = getSavedAccount();
        if (saved != null && userId.equals(saved.userId)) {
            saved.isBiometricEnabled = enabled;
            saveSavedAccount(saved);
        }
    }
}
