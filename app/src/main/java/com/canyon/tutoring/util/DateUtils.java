/*
 * DateUtils.java
 *
 * Purpose: Date and time formatting, relative time display, and time slot generation
 * Layer:   Util
 * Pattern: Utility
 *
 * User Stories: US-05, US-06, US-08
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.util;

import com.google.firebase.Timestamp;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/**
 * Provides date/time formatting utilities including relative time display,
 * time slot generation, and Firestore Timestamp helpers.
 */
public final class DateUtils {

    /**
     * Creates a new DateUtils instance.
     */
    private DateUtils() {
        // Prevent instantiation
    }

    /**
     * Formats a Firestore Timestamp using the given pattern.
     *
     * @param timestamp the Firestore Timestamp to format
     * @param pattern   a {@link SimpleDateFormat} pattern string
     * @return the formatted date string, or an empty string if timestamp is null
     */
    public static String format(Timestamp timestamp, String pattern) {
        if (timestamp == null) {
            return "";
        }
        SimpleDateFormat sdf = new SimpleDateFormat(pattern, Locale.getDefault());
        return sdf.format(timestamp.toDate());
    }

    /**
     * Returns a human-readable relative time string for the given timestamp.
     * <ul>
     *   <li>Less than 1 minute: "Just now"</li>
     *   <li>Less than 60 minutes: "X min ago"</li>
     *   <li>Less than 24 hours: "Xh ago"</li>
     *   <li>Less than 48 hours: "Yesterday"</li>
     *   <li>Less than 7 days: "Xd ago"</li>
     *   <li>Otherwise: "MMM d" format</li>
     * </ul>
     *
     * @param timestamp the Firestore Timestamp to convert
     * @return the relative time string, or an empty string if timestamp is null
     */
    public static String getRelativeTime(Timestamp timestamp) {
        if (timestamp == null) {
            return "";
        }

        long now = System.currentTimeMillis();
        long then = timestamp.toDate().getTime();
        long diffMillis = now - then;

        long diffMinutes = TimeUnit.MILLISECONDS.toMinutes(diffMillis);
        long diffHours = TimeUnit.MILLISECONDS.toHours(diffMillis);
        long diffDays = TimeUnit.MILLISECONDS.toDays(diffMillis);

        if (diffMinutes < 1) {
            return "Just now";
        } else if (diffMinutes < 60) {
            return diffMinutes + " min ago";
        } else if (diffHours < 24) {
            return diffHours + "h ago";
        } else if (diffHours < 48) {
            return "Yesterday";
        } else if (diffDays < 7) {
            return diffDays + "d ago";
        } else {
            SimpleDateFormat sdf = new SimpleDateFormat("MMM d", Locale.getDefault());
            return sdf.format(timestamp.toDate());
        }
    }

    /**
     * Generates a list of time slot strings in "HH:mm" format between the given hours.
     *
     * @param startHour       the starting hour (0-23)
     * @param endHour         the ending hour (0-23, exclusive)
     * @param intervalMinutes the interval between slots in minutes
     * @return a list of time strings in "HH:mm" format
     */
    public static List<String> generateTimeSlots(int startHour, int endHour, int intervalMinutes) {
        List<String> slots = new ArrayList<>();
        int startMinutes = startHour * 60;
        int endMinutes = endHour * 60;

        for (int m = startMinutes; m < endMinutes; m += intervalMinutes) {
            int hour = m / 60;
            int minute = m % 60;
            slots.add(String.format(Locale.getDefault(), "%02d:%02d", hour, minute));
        }
        return slots;
    }

    /**
     * Returns a list of Calendar objects representing the next N days starting from today.
     *
     * @param days the number of days to generate
     * @return a list of Calendar objects
     */
    public static List<Calendar> getNextDays(int days) {
        List<Calendar> result = new ArrayList<>();
        for (int i = 0; i < days; i++) {
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.DAY_OF_YEAR, i);
            result.add(cal);
        }
        return result;
    }

    /**
     * Returns the lowercase day name for the given calendar date.
     *
     * @param calendar the calendar date
     * @return the lowercase day name (e.g., "monday", "tuesday")
     */
    public static String getDayName(Calendar calendar) {
        if (calendar == null) {
            return "";
        }
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE", Locale.getDefault());
        return sdf.format(calendar.getTime()).toLowerCase(Locale.getDefault());
    }

    /**
     * Combines a Calendar date with a "HH:mm" time string to create a Firestore Timestamp.
     *
     * @param date the Calendar date
     * @param time the time string in "HH:mm" format
     * @return a Firestore Timestamp combining the date and time
     */
    public static Timestamp createTimestamp(Calendar date, String time) {
        if (date == null || time == null) {
            return null;
        }
        String[] parts = time.split(":");
        if (parts.length != 2) {
            return null;
        }

        Calendar combined = (Calendar) date.clone();
        combined.set(Calendar.HOUR_OF_DAY, Integer.parseInt(parts[0]));
        combined.set(Calendar.MINUTE, Integer.parseInt(parts[1]));
        combined.set(Calendar.SECOND, 0);
        combined.set(Calendar.MILLISECOND, 0);

        return new Timestamp(combined.getTime());
    }

    /**
     * Converts a 24-hour time string ("HH:mm") to a 12-hour format ("h:mm a").
     *
     * @param time24 the time string in "HH:mm" format
     * @return the time string in "h:mm a" format, or the original string on parse failure
     */
    public static String formatTime12h(String time24) {
        if (time24 == null || time24.isEmpty()) {
            return "";
        }
        try {
            SimpleDateFormat input = new SimpleDateFormat("HH:mm", Locale.getDefault());
            SimpleDateFormat output = new SimpleDateFormat("h:mm a", Locale.getDefault());
            Date date = input.parse(time24);
            if (date != null) {
                return output.format(date);
            }
        } catch (Exception e) {
            // Fall through to return original
        }
        return time24;
    }
}
