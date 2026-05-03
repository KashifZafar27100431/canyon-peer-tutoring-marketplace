/*
 * CurrencyUtils.java
 *
 * Purpose: Currency formatting and session cost calculation utilities
 * Layer:   Util
 * Pattern: Utility
 *
 * User Stories: US-07, US-09
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.util;

import java.util.Locale;

/**
 * Provides currency formatting and cost calculation helpers.
 */
public final class CurrencyUtils {

    /**
     * Creates a new CurrencyUtils instance.
     */
    private CurrencyUtils() {
        // Prevent instantiation
    }

    /**
     * Formats a monetary amount as a dollar string (e.g., "$45.00").
     *
     * @param amount the monetary amount to format
     * @return the formatted currency string
     */
    public static String formatCurrency(double amount) {
        return String.format(Locale.US, "$%.2f", amount);
    }

    /**
     * Formats a monetary amount with a leading sign indicator.
     *
     * @param amount   the monetary amount to format
     * @param isCredit true for a credit ("+$100.00"), false for a debit ("-$45.00")
     * @return the formatted signed currency string
     */
    public static String formatWithSign(double amount, boolean isCredit) {
        String sign = isCredit ? "+" : "-";
        return String.format(Locale.US, "%s$%.2f", sign, Math.abs(amount));
    }

    /**
     * Calculates the total cost for a tutoring session.
     *
     * @param hourlyRate      the tutor's hourly rate in dollars
     * @param durationMinutes the session duration in minutes
     * @return the total session cost
     */
    public static double calculateSessionCost(double hourlyRate, int durationMinutes) {
        return hourlyRate * (durationMinutes / 60.0);
    }
}
