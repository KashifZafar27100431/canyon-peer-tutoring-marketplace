/*
 * FormatUtils.java
 *
 * Purpose: Shared formatting helpers for money, dates, times, greetings and durations
 * Layer:   Util
 * Pattern: Utility
 *
 * User Stories: US-03, US-05, US-11
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.util;

import com.google.firebase.Timestamp;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/**
 * Common format helpers used by student and tutor screens.
 */
public final class FormatUtils {

    /**
     * Creates a new FormatUtils instance.
     */
    private FormatUtils() {
        // Utility class
    }

    /**
     * Formats a currency amount using local locale with USD symbol style.
     *
     * @param amount amount to format
     * @return formatted currency
     */
    public static String formatMoney(double amount) {
        return String.format(Locale.getDefault(), "$%.2f", amount);
    }

    /**
     * Formats a relative "time ago" label from a Firestore timestamp.
     *
     * @param timestamp source timestamp
     * @return relative time label
     */
    public static String formatTimeAgo(Timestamp timestamp) {
        if (timestamp == null) {
            return "";
        }
        long milliseconds = System.currentTimeMillis() - timestamp.toDate().getTime();
        long minutes = milliseconds / 60000L;
        if (minutes < 1) {
            return "Just now";
        }
        if (minutes < 60) {
            return minutes + "m ago";
        }
        long hours = minutes / 60L;
        if (hours < 24) {
            return hours + "h ago";
        }
        if (hours < 48) {
            return "Yesterday";
        }
        return (hours / 24L) + "d ago";
    }

    /**
     * Formats a timestamp as full date.
     *
     * @param timestamp source timestamp
     * @return formatted date
     */
    public static String formatDate(Timestamp timestamp) {
        if (timestamp == null) {
            return "";
        }
        return new SimpleDateFormat("EEE, MMM d, yyyy", Locale.getDefault())
                .format(timestamp.toDate());
    }

    /**
     * Formats a timestamp as short date.
     *
     * @param timestamp source timestamp
     * @return short date
     */
    public static String formatShortDate(Timestamp timestamp) {
        if (timestamp == null) {
            return "";
        }
        return new SimpleDateFormat("EEE, MMM d", Locale.getDefault())
                .format(timestamp.toDate());
    }

    /**
     * Formats a timestamp as time.
     *
     * @param timestamp source timestamp
     * @return formatted time
     */
    public static String formatTime(Timestamp timestamp) {
        if (timestamp == null) {
            return "";
        }
        return new SimpleDateFormat("h:mm a", Locale.getDefault())
                .format(timestamp.toDate());
    }

    /**
     * Formats a timestamp as month and year.
     *
     * @param timestamp source timestamp
     * @return month-year text
     */
    public static String formatMonthYear(Timestamp timestamp) {
        if (timestamp == null) {
            return "";
        }
        return new SimpleDateFormat("MMMM yyyy", Locale.getDefault())
                .format(timestamp.toDate());
    }

    /**
     * Computes greeting text based on local time.
     *
     * @return greeting string
     */
    public static String getGreeting() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hour < 12) {
            return "Good morning";
        }
        if (hour < 17) {
            return "Good afternoon";
        }
        return "Good evening";
    }

    /**
     * Formats duration in minutes to hr/min representation.
     *
     * @param minutes total duration
     * @return formatted duration label
     */
    public static String formatDuration(int minutes) {
        if (minutes < 60) {
            return minutes + " min";
        }
        int hours = minutes / 60;
        int remainderMinutes = minutes % 60;
        return remainderMinutes == 0
                ? hours + " hr"
                : hours + " hr " + remainderMinutes + " min";
    }
}
