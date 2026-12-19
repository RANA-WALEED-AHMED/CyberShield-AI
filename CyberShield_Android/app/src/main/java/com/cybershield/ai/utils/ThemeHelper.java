package com.cybershield.ai.utils;

import androidx.appcompat.app.AppCompatDelegate;

/**
 * Applies user-selected Dark (default futuristic navy/charcoal) or Light theme.
 */
public final class ThemeHelper {
    private ThemeHelper() {}

    public static void applyTheme(boolean darkMode) {
        AppCompatDelegate.setDefaultNightMode(
                darkMode ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );
    }
}
