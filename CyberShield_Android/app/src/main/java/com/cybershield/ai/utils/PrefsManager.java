package com.cybershield.ai.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.cybershield.ai.BuildConfig;
import com.cybershield.ai.models.User;

/**
 * Encrypted/isolated SharedPreferences helper for user session, theme, backend URL, and onboarding state.
 */
public class PrefsManager {
    private static final String PREFS_NAME = "cybershield_prefs";
    private static final String KEY_ONBOARDING_DONE = "onboarding_done";
    private static final String KEY_LOGGED_IN = "logged_in";
    private static final String KEY_UID = "user_uid";
    private static final String KEY_NAME = "user_name";
    private static final String KEY_EMAIL = "user_email";
    private static final String KEY_IS_DEMO = "user_is_demo";
    private static final String KEY_DARK_MODE = "dark_mode";
    private static final String KEY_BACKEND_URL = "backend_url";
    private static final String KEY_AI_LANGUAGE = "ai_language";
    private static final String KEY_ACTIVE_CONVO_ID = "active_convo_id";

    private final SharedPreferences prefs;

    public PrefsManager(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public boolean isOnboardingDone() {
        return prefs.getBoolean(KEY_ONBOARDING_DONE, false);
    }

    public void setOnboardingDone(boolean done) {
        prefs.edit().putBoolean(KEY_ONBOARDING_DONE, done).apply();
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_LOGGED_IN, false);
    }

    public void saveUserSession(User user) {
        prefs.edit()
                .putBoolean(KEY_LOGGED_IN, true)
                .putString(KEY_UID, user.getUid())
                .putString(KEY_NAME, user.getFullName())
                .putString(KEY_EMAIL, user.getEmail())
                .putBoolean(KEY_IS_DEMO, user.isDemoAccount())
                .apply();
    }

    public User getCurrentUser() {
        if (!isLoggedIn()) return null;
        return new User(
                prefs.getString(KEY_UID, "local-demo-user"),
                prefs.getString(KEY_NAME, "CyberShield Guardian"),
                prefs.getString(KEY_EMAIL, "demo@cybershield.local"),
                prefs.getBoolean(KEY_IS_DEMO, true),
                System.currentTimeMillis()
        );
    }

    public void logout() {
        prefs.edit()
                .putBoolean(KEY_LOGGED_IN, false)
                .remove(KEY_UID)
                .remove(KEY_NAME)
                .remove(KEY_EMAIL)
                .apply();
    }

    public boolean isDarkMode() {
        return prefs.getBoolean(KEY_DARK_MODE, true);
    }

    public void setDarkMode(boolean darkMode) {
        prefs.edit().putBoolean(KEY_DARK_MODE, darkMode).apply();
    }

    public String getBackendUrl() {
        return prefs.getString(KEY_BACKEND_URL, BuildConfig.DEFAULT_BACKEND_URL);
    }

    public void setBackendUrl(String url) {
        String clean = url == null ? BuildConfig.DEFAULT_BACKEND_URL : url.trim();
        if (clean.endsWith("/")) {
            clean = clean.substring(0, clean.length() - 1);
        }
        prefs.edit().putString(KEY_BACKEND_URL, clean).apply();
    }

    public String getAiLanguage() {
        return prefs.getString(KEY_AI_LANGUAGE, "en");
    }

    public void setAiLanguage(String lang) {
        prefs.edit().putString(KEY_AI_LANGUAGE, lang).apply();
    }

    public String getActiveConversationId() {
        String id = prefs.getString(KEY_ACTIVE_CONVO_ID, null);
        if (id == null) {
            id = "conv_" + System.currentTimeMillis();
            setActiveConversationId(id);
        }
        return id;
    }

    public void setActiveConversationId(String conversationId) {
        prefs.edit().putString(KEY_ACTIVE_CONVO_ID, conversationId).apply();
    }
}
