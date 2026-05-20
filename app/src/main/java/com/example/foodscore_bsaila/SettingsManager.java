package com.example.foodscore_bsaila;

import android.content.Context;
import android.content.SharedPreferences;

public class SettingsManager {
    private static final String PREFS_NAME = "settings_prefs";
    private static final String KEY_RADIUS = "search_radius";
    private static final String KEY_AI_SERVER_URL = "ai_server_url";
    private static final String DEFAULT_AI_URL = "http://192.168.11.100:8000/"; // Default for Android emulator

    private SharedPreferences preferences;

    public SettingsManager(Context context) {
        preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public void setSearchRadius(int radiusKm) {
        preferences.edit().putInt(KEY_RADIUS, radiusKm).apply();
    }

    public int getSearchRadius() {
        int radius = preferences.getInt(KEY_RADIUS, 5);
        return Math.max(1, radius);
    }

    public void setAiServerUrl(String url) {
        if (url != null && !url.isEmpty() && !url.endsWith("/")) {
            url += "/";
        }
        preferences.edit().putString(KEY_AI_SERVER_URL, url).apply();
    }

    public String getAiServerUrl() {
        return preferences.getString(KEY_AI_SERVER_URL, DEFAULT_AI_URL);
    }
}
