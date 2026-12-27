package com.example.forumapp.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.forumapp.models.User;

public class SessionManager {

    private static final String PREF_NAME = "ForumAppSession";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_DISPLAY_NAME = "display_name";
    private static final String KEY_ROLE = "role";
    private static final String KEY_AVATAR_COLOR = "avatar_color";
    private static final String KEY_DARK_MODE = "dark_mode";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void createLoginSession(User user) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putLong(KEY_USER_ID, user.getId());
        editor.putString(KEY_USERNAME, user.getUsername());
        editor.putString(KEY_DISPLAY_NAME, user.getDisplayName());
        editor.putString(KEY_ROLE, user.getRole());
        editor.putInt(KEY_AVATAR_COLOR, user.getAvatarColor());
        editor.apply();
    }

    public void updateUserInfo(User user) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_DISPLAY_NAME, user.getDisplayName());
        editor.putInt(KEY_AVATAR_COLOR, user.getAvatarColor());
        editor.apply();
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false) && prefs.getLong(KEY_USER_ID, -1) != -1;
    }

    public long getUserId() {
        return prefs.getLong(KEY_USER_ID, -1);
    }

    public String getUsername() {
        return prefs.getString(KEY_USERNAME, "");
    }

    public String getDisplayName() {
        return prefs.getString(KEY_DISPLAY_NAME, "Пользователь");
    }

    public String getRole() {
        return prefs.getString(KEY_ROLE, "user");
    }

    public boolean isAdmin() {
        return "admin".equalsIgnoreCase(getRole());
    }

    public int getAvatarColor() {
        return prefs.getInt(KEY_AVATAR_COLOR, 0xFF3F51B5);
    }

    public void logout() {
        boolean isDark = isDarkMode();
        SharedPreferences.Editor editor = prefs.edit();
        editor.clear();
        editor.putBoolean(KEY_DARK_MODE, isDark);
        editor.apply();
    }

    public void setDarkMode(boolean enabled) {
        prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply();
    }

    public boolean isDarkMode() {
        return prefs.getBoolean(KEY_DARK_MODE, false);
    }
}