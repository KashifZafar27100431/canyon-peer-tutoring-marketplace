/*
 * NetworkUtils.java
 *
 * Purpose: Network connectivity checking utility
 * Layer:   Util
 * Pattern: Utility
 *
 * User Stories: US-01 through US-20
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.util;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;

/**
 * Provides network connectivity checking functionality.
 */
public final class NetworkUtils {

    /**
     * Creates a new NetworkUtils instance.
     */
    private NetworkUtils() {
        // Prevent instantiation
    }

    /**
     * Checks whether the device currently has an active network connection.
     *
     * @param context the application or activity context
     * @return true if the device has an active internet connection, false otherwise
     */
    public static boolean isNetworkAvailable(Context context) {
        if (context == null) {
            return false;
        }

        ConnectivityManager cm = (ConnectivityManager)
                context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) {
            return false;
        }

        Network activeNetwork = cm.getActiveNetwork();
        if (activeNetwork == null) {
            return false;
        }

        NetworkCapabilities capabilities = cm.getNetworkCapabilities(activeNetwork);
        if (capabilities == null) {
            return false;
        }

        return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                || capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
                || capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET);
    }
}
