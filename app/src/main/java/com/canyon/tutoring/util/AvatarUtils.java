/*
 * AvatarUtils.java
 *
 * Purpose: Avatar color selection and initials-based avatar setup
 * Layer:   Util
 * Pattern: Utility
 *
 * User Stories: US-03, US-04, US-10
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.util;

import android.content.res.ColorStateList;
import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.canyon.tutoring.R;

/**
 * Provides utilities for generating and displaying initials-based avatars
 * with consistent hash-based color assignment.
 */
public final class AvatarUtils {

    /** Array of avatar background color resource IDs. */
    public static final int[] AVATAR_COLORS = {
            R.color.avatarColor1,
            R.color.avatarColor2,
            R.color.avatarColor3,
            R.color.avatarColor4,
            R.color.avatarColor5,
            R.color.avatarColor6,
            R.color.avatarColor7,
            R.color.avatarColor8
    };

        /** Array of raw avatar background colors as ARGB ints. */
        private static final int[] AVATAR_RAW_COLORS = {
            0xFF5C6BC0,
            0xFF26A69A,
            0xFFEF5350,
            0xFF42A5F5,
            0xFFAB47BC,
            0xFFFF7043,
            0xFF66BB6A,
            0xFFEC407A
        };

    /**
     * Creates a new AvatarUtils instance.
     */
    private AvatarUtils() {
        // Prevent instantiation
    }

    /**
     * Returns a color resource ID for an avatar based on the hash of the given name.
     * The same name will always produce the same color.
     *
     * @param name the name to hash for color selection
     * @return a color resource ID from the AVATAR_COLORS array
     */
    public static int getAvatarColorRes(String name) {
        if (name == null || name.isEmpty()) {
            return AVATAR_COLORS[0];
        }
        int index = Math.abs(name.hashCode()) % AVATAR_COLORS.length;
        return AVATAR_COLORS[index];
    }

    /**
     * Returns a raw ARGB color int for an avatar based on the hash of the given name.
     * The same name will always produce the same color.
     *
     * @param name the name to hash for color selection
     * @return a raw ARGB color int
     */
    public static int getAvatarColor(String name) {
        if (name == null || name.isEmpty()) {
            return AVATAR_RAW_COLORS[0];
        }
        return AVATAR_RAW_COLORS[Math.abs(name.hashCode()) % AVATAR_RAW_COLORS.length];
    }

    /**
     * Derives initials from a full name (up to two characters).
     *
     * @param fullName the full name to extract initials from
     * @return one or two uppercase initial characters, or "?" if name is null/empty
     */
    public static String getInitials(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            return "?";
        }
        String[] parts = fullName.trim().split("\\s+");
        if (parts.length == 1) {
            return String.valueOf(parts[0].charAt(0)).toUpperCase();
        }
        return (String.valueOf(parts[0].charAt(0)) + String.valueOf(parts[parts.length - 1].charAt(0))).toUpperCase();
    }

    /**
     * Derives initials from first and last names.
     *
     * @param firstName first name
     * @param lastName last name
     * @return one or two uppercase initials
     */
    public static String getInitials(String firstName, String lastName) {
        String first = firstName != null ? firstName.trim() : "";
        String last = lastName != null ? lastName.trim() : "";
        if (first.isEmpty() && last.isEmpty()) {
            return "?";
        }
        if (last.isEmpty()) {
            return String.valueOf(first.charAt(0)).toUpperCase();
        }
        if (first.isEmpty()) {
            return String.valueOf(last.charAt(0)).toUpperCase();
        }
        return (String.valueOf(first.charAt(0)) + last.charAt(0)).toUpperCase();
    }

    /**
     * Returns initials from a full name.
     *
     * @param fullName full name
     * @return initials from first and last parts of the name
     */
    public static String getInitialsFromFullName(String fullName) {
        return getInitials(fullName);
    }

    /**
     * Applies avatar content and background color on a FrameLayout/TextView pair.
     *
     * @param container container with circular background
     * @param initialsView initials text view
     * @param firstName first name
     * @param lastName last name
     */
    public static void applyAvatar(FrameLayout container, TextView initialsView,
                                   String firstName, String lastName) {
        if (container == null || initialsView == null) {
            return;
        }
        String initials = getInitials(firstName, lastName);
        String seedName = firstName != null ? firstName : (lastName != null ? lastName : "");
        int color = getAvatarColor(seedName);
        initialsView.setText(initials.isEmpty() ? "?" : initials);
        if (container.getBackground() instanceof GradientDrawable) {
            ((GradientDrawable) container.getBackground()).setColor(color);
        } else {
            container.setBackgroundTintList(ColorStateList.valueOf(color));
        }
    }

    /**
     * Applies avatar content and background color from a full display name.
     *
     * @param container container with circular background
     * @param initialsView initials text view
     * @param fullName full display name
     */
    public static void applyAvatarFromName(FrameLayout container,
                                           TextView initialsView,
                                           String fullName) {
        if (container == null || initialsView == null) {
            return;
        }
        String initials = getInitialsFromFullName(fullName);
        int color = getAvatarColor(fullName);
        initialsView.setText(initials.isEmpty() ? "?" : initials);
        if (container.getBackground() instanceof GradientDrawable) {
            ((GradientDrawable) container.getBackground()).setColor(color);
        } else {
            container.setBackgroundTintList(ColorStateList.valueOf(color));
        }
    }

    /**
     * Applies avatar for a TextView with a circular background.
     *
     * @param textView avatar text view
     * @param name display name seed
     */
    public static void applyAvatarToTextView(TextView textView, String name) {
        if (textView == null) {
            return;
        }
        String initials = getInitialsFromFullName(name);
        int color = getAvatarColor(name);
        textView.setText(initials.isEmpty() ? "?" : initials);
        if (textView.getBackground() instanceof GradientDrawable) {
            ((GradientDrawable) textView.getBackground()).setColor(color);
        } else if (textView.getBackground() != null) {
            textView.getBackground().setTint(color);
        } else {
            GradientDrawable drawable = new GradientDrawable();
            drawable.setShape(GradientDrawable.OVAL);
            drawable.setColor(color);
            textView.setBackground(drawable);
        }
    }

    /**
     * Sets up a TextView as a circular initials avatar with a hash-based background color.
     *
     * @param context  the context for resolving color resources
     * @param textView the TextView to configure as an avatar
     * @param name     the full name used to determine the background color
     * @param initials the initials text to display
     */
    public static void setupAvatar(Context context, TextView textView, String name, String initials) {
        if (context == null || textView == null) {
            return;
        }

        textView.setText(initials != null ? initials : "");

        int colorRes = getAvatarColorRes(name);
        int color = ContextCompat.getColor(context, colorRes);

        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.OVAL);
        drawable.setColor(color);

        textView.setBackground(drawable);
    }
}
