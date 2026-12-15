package com.foo.mal2017_ass_2.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREF_NAME = "RoomlyUserSession";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_EMAIL = "userEmail";
    private static final String KEY_NAME = "userName";
    private static final String KEY_CONTACT = "userContact";
    private static final String KEY_ROLE = "userRole";
    private static final String KEY_PASSWORD = "userPassword";

    private final SharedPreferences prefs;
    private final SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    public void createLoginSession(String userId, String email, String name, String contact, String role) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putString(KEY_USER_ID, userId);
        editor.putString(KEY_EMAIL, email);
        editor.putString(KEY_NAME, name);
        editor.putString(KEY_CONTACT, contact);
        editor.putString(KEY_ROLE, role);
        editor.apply();
    }

    public void createLoginSession(String email, String name, String role) {
        createLoginSession("1", email, name, "0123456789", role);
    }

    public void setUserPassword(String password) {
        editor.putString(KEY_PASSWORD, password);
        editor.apply();
    }

    public boolean isLoggedIn() { return prefs.getBoolean(KEY_IS_LOGGED_IN, false); }
    public String getUserId() { return prefs.getString(KEY_USER_ID, "1"); }
    public String getUserEmail() { return prefs.getString(KEY_EMAIL, ""); }
    public String getUserName() { return prefs.getString(KEY_NAME, ""); }
    public String getUserContact() { return prefs.getString(KEY_CONTACT, ""); }
    public String getUserRole() { return prefs.getString(KEY_ROLE, "Employee"); }
    public String getUserPassword() { return prefs.getString(KEY_PASSWORD, "123456"); }

    public void logout() {
        editor.clear();
        editor.apply();
    }
}