package com.plusgram.app.patriot;

import android.content.Context;
import android.content.SharedPreferences;

import org.telegram.messenger.ApplicationLoader;

/**
 * Хранилище настроек «Патриот мода» (шуточная редакция Plusgram Россия Победа).
 */
public final class PatriotConfig {

    private static final String PREFS = "patriot_config";
    private static final String KEY_ENABLED = "enabled";
    private static final String KEY_DISCLAIMER = "disclaimer_accepted";
    private static final String KEY_GREETING = "greeting_enabled";

    private PatriotConfig() {
    }

    private static SharedPreferences prefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static boolean isEnabled() {
        return prefs().getBoolean(KEY_ENABLED, false);
    }

    public static void setEnabled(boolean value) {
        prefs().edit().putBoolean(KEY_ENABLED, value).apply();
    }

    public static boolean isDisclaimerAccepted() {
        return prefs().getBoolean(KEY_DISCLAIMER, false);
    }

    public static void setDisclaimerAccepted(boolean value) {
        prefs().edit().putBoolean(KEY_DISCLAIMER, value).apply();
    }

    public static boolean isGreetingEnabled() {
        return prefs().getBoolean(KEY_GREETING, true);
    }

    public static void setGreetingEnabled(boolean value) {
        prefs().edit().putBoolean(KEY_GREETING, value).apply();
    }
}
