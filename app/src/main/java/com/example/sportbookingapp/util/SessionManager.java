package com.example.sportbookingapp.util;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveToken(String token) {
        prefs.edit().putString(Constants.TOKEN_KEY, token).apply();
    }

    public String getToken() {
        return prefs.getString(Constants.TOKEN_KEY, null);
    }

    public void clearSession() {
        prefs.edit().clear().apply();
    }
}