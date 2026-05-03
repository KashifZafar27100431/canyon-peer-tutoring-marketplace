/*
 * PrefsHelper.java
 *
 * Purpose: Convenience wrapper for SharedPreferences access
 * Layer:   Util
 * Pattern: Utility
 *
 * User Stories: US-01, US-02
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.util;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Provides simple get/set helpers for the app's SharedPreferences store.
 */
public final class PrefsHelper {

    /** Name of the shared preferences file. */
    /**
     * Holds the PREFS_NAME value.
     */
    public static final String PREFS_NAME = "canyon_prefs";

    /**
     * Holds the KEY_ONBOARDING_COMPLETE value.
     */
    private static final String KEY_ONBOARDING_COMPLETE = "onboarding_complete";
    /**
     * Holds the KEY_LAST_KNOWN_ROLE value.
     */
    private static final String KEY_LAST_KNOWN_ROLE = "last_known_role";

    /**
     * Creates a new PrefsHelper instance.
     */
    private PrefsHelper() {
        // Prevent instantiation
    }

    /**
     * Returns whether the user has completed the onboarding flow.
     *
     * @param context the application or activity context
     * @return true if onboarding has been completed
     */
    public static boolean isOnboardingComplete(Context context) {
        return getPrefs(context).getBoolean(KEY_ONBOARDING_COMPLETE, false);
    }

    /**
     * Sets whether the user has completed the onboarding flow.
     *
     * @param context  the application or activity context
     * @param complete true if onboarding is complete
     */
    public static void setOnboardingComplete(Context context, boolean complete) {
        getPrefs(context).edit().putBoolean(KEY_ONBOARDING_COMPLETE, complete).apply();
    }

    /**
     * Returns the last known role for the current user.
     *
     * @param context the application or activity context
     * @return the role string, or null if not set
     */
    public static String getLastKnownRole(Context context) {
        return getPrefs(context).getString(KEY_LAST_KNOWN_ROLE, null);
    }

    /**
     * Saves the last known role for the current user.
     *
     * @param context the application or activity context
     * @param role    the role string to save
     */
    public static void setLastKnownRole(Context context, String role) {
        getPrefs(context).edit().putString(KEY_LAST_KNOWN_ROLE, role).apply();
    }

    /**
     * Returns the prefs.
     *
     * @param context the context value
     * @return the SharedPreferences value
     */
    private static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }
}
