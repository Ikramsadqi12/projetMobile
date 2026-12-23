package com.campus.defissportifs.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.campus.defissportifs.model.Role;
import com.campus.defissportifs.model.User;


public class SessionManager {
    private static final String PREF_NAME = "defis_sportifs_session";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_ROLE = "user_role";
    private static final String KEY_FULL_NAME = "user_full_name";
    private static final String KEY_EMAIL = "user_email";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveSession(User user) {
        prefs.edit()
                .putLong(KEY_USER_ID, user.getId())
                .putString(KEY_ROLE, user.getRole().getCode())
                .putString(KEY_FULL_NAME, user.getFullName())
                .putString(KEY_EMAIL, user.getEmail())
                .apply();
    }

    public boolean isLoggedIn() {
        return getUserId() > 0;
    }

    public long getUserId() {
        return prefs.getLong(KEY_USER_ID, -1L);
    }

    public Role getUserRole() {
        return Role.fromCode(prefs.getString(KEY_ROLE, Role.STUDENT.getCode()));
    }

    public String getUserFullName() {
        return prefs.getString(KEY_FULL_NAME, "");
    }

    public String getUserEmail() {
        return prefs.getString(KEY_EMAIL, "");
    }

    public void clearSession() {
        prefs.edit().clear().apply();
    }
}
