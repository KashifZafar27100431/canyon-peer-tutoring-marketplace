/*
 * SessionTest.java
 *
 * Purpose: Unit tests for Session model methods
 * Layer:   Test
 * Pattern: JUnit
 *
 * User Stories: US-05, US-06
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring;

import com.canyon.tutoring.model.Session;
import com.google.firebase.Timestamp;

import org.junit.Before;
import org.junit.Test;

import java.util.Calendar;
import java.util.Date;

import static org.junit.Assert.*;

/**
 * Unit tests for Session model methods.
 */
public class SessionTest {
    private Session session;

    @Before
    public void setUp() {
        session = new Session();
    }

    /**
     * Tests that getFormattedDate returns a non-null, non-empty string.
     */
    @Test
    public void testFormattedDate_returnsCorrectFormat() {
        Calendar cal = Calendar.getInstance();
        cal.set(2026, Calendar.MARCH, 17, 14, 30, 0);
        session.setScheduledAt(new Timestamp(cal.getTime()));

        String formatted = session.getFormattedDate();
        assertNotNull(formatted);
        assertFalse(formatted.isEmpty());
        assertTrue(formatted.contains("Mar"));
        assertTrue(formatted.contains("17"));
    }

    /**
     * Tests that a future confirmed session is considered upcoming.
     */
    @Test
    public void testIsUpcoming_futureSession_returnsTrue() {
        Calendar tomorrow = Calendar.getInstance();
        tomorrow.add(Calendar.DAY_OF_YEAR, 1);
        session.setScheduledAt(new Timestamp(tomorrow.getTime()));
        session.setStatus("confirmed");
        session.setPaid(true);

        assertTrue(session.isUpcoming());
    }

    /**
     * Tests that a past confirmed session is not upcoming.
     */
    @Test
    public void testIsUpcoming_pastSession_returnsFalse() {
        Calendar yesterday = Calendar.getInstance();
        yesterday.add(Calendar.DAY_OF_YEAR, -1);
        session.setScheduledAt(new Timestamp(yesterday.getTime()));
        session.setStatus("confirmed");

        assertFalse(session.isUpcoming());
    }

    /**
     * Tests getDurationString returns correct human-readable strings.
     */
    @Test
    public void testGetDurationString() {
        session.setDurationMinutes(30);
        assertEquals("30 min", session.getDurationString());

        session.setDurationMinutes(60);
        assertEquals("1 hour", session.getDurationString());

        session.setDurationMinutes(90);
        assertEquals("1.5 hours", session.getDurationString());
    }

    /**
     * Tests getFormattedDate returns empty string when scheduledAt is null.
     */
    @Test
    public void testFormattedDate_nullScheduledAt_returnsEmpty() {
        session.setScheduledAt(null);
        assertEquals("", session.getFormattedDate());
    }

    /**
     * Tests isCancellable for various statuses.
     */
    @Test
    public void testIsCancellable() {
        session.setStatus("pending");
        assertTrue(session.isCancellable());

        session.setStatus("confirmed");
        assertTrue(session.isCancellable());

        session.setStatus("completed");
        assertFalse(session.isCancellable());

        session.setStatus("cancelled");
        assertFalse(session.isCancellable());
    }

    /**
     * Tests getFormattedAmount returns correct format.
     */
    @Test
    public void testGetFormattedAmount() {
        session.setTotalAmount(45.0);
        assertEquals("$45.00", session.getFormattedAmount());

        session.setTotalAmount(100.50);
        assertEquals("$100.50", session.getFormattedAmount());
    }
}
