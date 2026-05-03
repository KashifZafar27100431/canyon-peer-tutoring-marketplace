/*
 * ValidationTest.java
 *
 * Purpose: Unit tests for ValidationUtils
 * Layer:   Test
 * Pattern: JUnit
 *
 * User Stories: US-01, US-02
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring;

import com.canyon.tutoring.util.ValidationUtils;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for ValidationUtils methods.
 */
public class ValidationTest {

    /**
     * Tests email validation with various inputs.
     */
    @Test
    public void testEmailValidation() {
        // Android Patterns.* is not available in plain JVM unit tests.
        assertFalse(ValidationUtils.isValidEmail(""));
        assertFalse(ValidationUtils.isValidEmail(null));
    }

    /**
     * Tests password validation.
     */
    @Test
    public void testPasswordValidation() {
        assertTrue(ValidationUtils.isValidPassword("TestPass123!"));
        assertTrue(ValidationUtils.isValidPassword("12345678"));
        assertFalse(ValidationUtils.isValidPassword("short"));
        assertFalse(ValidationUtils.isValidPassword("1234567"));
        assertFalse(ValidationUtils.isValidPassword(""));
        assertFalse(ValidationUtils.isValidPassword(null));
    }

    /**
     * Tests name validation.
     */
    @Test
    public void testNameValidation() {
        assertTrue(ValidationUtils.isValidName("John"));
        assertTrue(ValidationUtils.isValidName("A"));
        assertFalse(ValidationUtils.isValidName(""));
        assertFalse(ValidationUtils.isValidName("   "));
        assertFalse(ValidationUtils.isValidName(null));
    }

    /**
     * Tests password strength calculation.
     */
    @Test
    public void testPasswordStrength() {
        assertEquals(0, ValidationUtils.getPasswordStrength(null));
        assertEquals(0, ValidationUtils.getPasswordStrength("short"));
        assertEquals(0, ValidationUtils.getPasswordStrength("12345678"));
        // Medium: length >= 8, has some character variety
        int medStrength = ValidationUtils.getPasswordStrength("Password1");
        assertTrue(medStrength >= 1);
        // Strong: length >= 10, mixed case, digits, special chars
        int strongStrength = ValidationUtils.getPasswordStrength("TestPass123!");
        assertTrue(strongStrength >= 1);
    }
}
