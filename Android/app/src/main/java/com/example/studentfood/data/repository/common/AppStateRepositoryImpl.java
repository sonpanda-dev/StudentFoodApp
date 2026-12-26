package com.example.studentfood.data.repository.common;

import com.example.studentfood.domain.repository.common.AppStateRepository;

import android.content.Context;
import android.content.SharedPreferences;
import javax.inject.Inject;
import javax.inject.Singleton;
import dagger.hilt.android.qualifiers.ApplicationContext;

@Singleton
public class AppStateRepositoryImpl implements com.example.studentfood.domain.repository.common.AppStateRepository {
    private static final String PREF_NAME = "app_state_prefs";
    private static final String KEY_AUTH_TOKEN = "auth_token";
    private static final String KEY_REFRESH_TOKEN = "refresh_token";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";

    private final SharedPreferences prefs;

    @Inject
    public AppStateRepositoryImpl(@ApplicationContext Context context) {
        this.prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    @Override
    public void saveAuthToken(String token) {
        prefs.edit().putString(KEY_AUTH_TOKEN, token).apply();
    }

    @Override
    public String getAuthToken() {
        return prefs.getString(KEY_AUTH_TOKEN, null);
    }

    @Override
    public void saveRefreshToken(String token) {
        prefs.edit().putString(KEY_REFRESH_TOKEN, token).apply();
    }

    @Override
    public String getRefreshToken() {
        return prefs.getString(KEY_REFRESH_TOKEN, null);
    }

    @Override
    public void setLoggedIn(boolean isLoggedIn) {
        prefs.edit().putBoolean(KEY_IS_LOGGED_IN, isLoggedIn).apply();
    }

    @Override
    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    @Override
    public void clearSession() {
        prefs.edit().clear().apply();
    }

    @Override
    public void clearAuthSessionKeepRefreshToken() {
        prefs.edit()
                .remove(KEY_AUTH_TOKEN)
                .putBoolean(KEY_IS_LOGGED_IN, false)
                .apply();
    }
}
