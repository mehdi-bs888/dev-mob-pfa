package com.example.foodscore_bsaila;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;

public class ThemeManager {
    private static final String PREFS_NAME = "theme_prefs";
    private static final String KEY_THEME = "theme";

    public static final int THEME_LIGHT = 0;
    public static final int THEME_DARK = 1;

    private SharedPreferences preferences;

    public ThemeManager(Context context) {
        preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public void setTheme(int theme) {
        preferences.edit().putInt(KEY_THEME, theme).apply();
    }

    public int getTheme() {
        return preferences.getInt(KEY_THEME, THEME_LIGHT);
    }

    public void applyTheme(Activity activity) {
        int theme = getTheme();
        if (theme == THEME_DARK) {
            activity.setTheme(R.style.Theme_FoodScore_bsaila_Dark);
        } else {
            activity.setTheme(R.style.Theme_FoodScore_bsaila_Light);
        }
    }

    public void toggleTheme(Activity activity) {
        int currentTheme = getTheme();
        int newTheme = (currentTheme == THEME_LIGHT) ? THEME_DARK : THEME_LIGHT;
        setTheme(newTheme);
        activity.recreate();
    }
}
