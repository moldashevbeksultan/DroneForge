package com.example.droneforge.utils;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

public final class ThemeManager {

    public static final String PREFERENCES_NAME = "DroneForgePrefs";
    public static final String DARK_MODE_KEY = "darkMode";

    private ThemeManager() {
    }

    public static boolean isDarkMode(Context context) {
        return context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
                .getBoolean(DARK_MODE_KEY, false);
    }

    public static void setDarkMode(Context context, boolean enabled) {
        SharedPreferences preferences = context.getSharedPreferences(
                PREFERENCES_NAME, Context.MODE_PRIVATE);
        preferences.edit().putBoolean(DARK_MODE_KEY, enabled).apply();
        applyMode(enabled);
    }

    public static void applySavedMode(Context context) {
        applyMode(isDarkMode(context));
    }

    private static void applyMode(boolean darkMode) {
        AppCompatDelegate.setDefaultNightMode(darkMode
                ? AppCompatDelegate.MODE_NIGHT_YES
                : AppCompatDelegate.MODE_NIGHT_NO);
    }
}
