/*
 * ValidationUtils.java
 *
 * Purpose: Input validation helpers for forms throughout the app
 * Layer:   Util
 * Pattern: Utility
 *
 * User Stories: US-01, US-02
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.util;

import android.util.Patterns;

/**
 * Provides static methods for validating user input such as emails,
 * passwords, names, and phone numbers.
 */
public final class ValidationUtils {

    /**
     * Creates a new ValidationUtils instance.
     */
    private ValidationUtils() {
        // Prevent instantiation
    }

    /**
     * Checks whether the given string is a valid email address.
     *
     * @param email the email string to validate
     * @return true if the email is non-null, non-empty, and matches the standard email pattern
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches();
    }

    /**
     * Checks whether the given password meets minimum length requirements.
     *
     * @param password the password string to validate
     * @return true if the password is non-null and at least 8 characters long
     */
    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 8;
    }

    /**
     * Checks whether the given name is valid (non-null and not just whitespace).
     *
     * @param name the name string to validate
     * @return true if the name contains at least one non-whitespace character
     */
    public static boolean isValidName(String name) {
        return name != null && !name.trim().isEmpty();
    }

    /**
     * Checks whether the given phone number is valid.
     * Returns true if the value is null or empty (phone is optional).
     *
     * @param phone the phone number string to validate
     * @return true if the phone is null/empty or matches the standard phone pattern
     */
    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return true;
        }
        return Patterns.PHONE.matcher(phone.trim()).matches();
    }

    /**
     * Evaluates password strength on a scale of 0 to 2.
     * <ul>
     *   <li>0 — Weak (fewer than 3 criteria met)</li>
     *   <li>1 — Medium (3 criteria met)</li>
     *   <li>2 — Strong (4 or more criteria met)</li>
     * </ul>
     * Criteria: length >= 8, has uppercase, has lowercase, has digit, has special character.
     *
     * @param password the password to evaluate
     * @return 0 for weak, 1 for medium, 2 for strong
     */
    public static int getPasswordStrength(String password) {
        if (password == null || password.isEmpty()) {
            return 0;
        }

        int criteria = 0;

        if (password.length() >= 8) {
            criteria++;
        }
        if (password.matches(".*[A-Z].*")) {
            criteria++;
        }
        if (password.matches(".*[a-z].*")) {
            criteria++;
        }
        if (password.matches(".*\\d.*")) {
            criteria++;
        }
        if (password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*")) {
            criteria++;
        }

        if (criteria >= 4) {
            return 2;
        } else if (criteria >= 3) {
            return 1;
        } else {
            return 0;
        }
    }
}
