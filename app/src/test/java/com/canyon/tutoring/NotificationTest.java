/*
 * NotificationTest.java
 *
 * Purpose: Unit tests for Notification model methods
 * Layer:   Test
 * Pattern: JUnit
 *
 * User Stories: US-10
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring;

import com.canyon.tutoring.model.Notification;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.Exclude;

import org.junit.Test;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for Notification model methods.
 */
public class NotificationTest {

    @Test
    public void testConstructor_initializesFirestoreDefaults() {
        Notification notification = new Notification();

        assertNotNull(notification.getData());
        assertTrue(notification.getData().isEmpty());
        assertFalse(notification.isRead());
        assertEquals("", notification.getFormattedDate());
    }

    @Test
    public void testFields_roundTripDocumentedFirestoreSchema() {
        Notification notification = new Notification();
        Timestamp createdAt = timestamp(2026, Calendar.MARCH, 17, 18, 15);

        Map<String, String> data = new HashMap<>();
        data.put("chatId", "chat-301");
        data.put("sessionId", "session-88");

        notification.setNotificationId("notif-501");
        notification.setUserId("student-1");
        notification.setTitle("New message");
        notification.setBody("Tutor Nine sent you a new message.");
        notification.setType("message");
        notification.setData(data);
        notification.setRead(true);
        notification.setCreatedAt(createdAt);

        assertEquals("notif-501", notification.getNotificationId());
        assertEquals("student-1", notification.getUserId());
        assertEquals("New message", notification.getTitle());
        assertEquals("Tutor Nine sent you a new message.", notification.getBody());
        assertEquals("message", notification.getType());
        assertEquals(data, notification.getData());
        assertTrue(notification.isRead());
        assertEquals(createdAt, notification.getCreatedAt());
    }

    @Test
    public void testType_acceptsAllDocumentedValues() {
        List<String> supportedTypes = Arrays.asList(
                "session_request",
                "session_confirmed",
                "session_cancelled",
                "message",
                "review",
                "payment"
        );
        Notification notification = new Notification();

        for (String type : supportedTypes) {
            notification.setType(type);
            assertEquals(type, notification.getType());
        }
    }

    @Test
    public void testSetData_null_resetsToEmptyMap() {
        Notification notification = new Notification();
        notification.setData(null);

        assertNotNull(notification.getData());
        assertTrue(notification.getData().isEmpty());
    }

    @Test
    public void testFormattedDate_usesExpectedUsFormatAndIsFirestoreExcluded()
            throws Exception {
        Timestamp createdAt = timestamp(2026, Calendar.MARCH, 17, 18, 15);
        Notification notification = new Notification();
        notification.setCreatedAt(createdAt);

        assertEquals(format(createdAt, "MMM d, h:mm a"), notification.getFormattedDate());
        assertTrue(Notification.class.getMethod("getFormattedDate")
                .isAnnotationPresent(Exclude.class));
    }

    @Test
    public void testFormattedDate_nullCreatedAt_returnsEmpty() {
        Notification notification = new Notification();
        notification.setCreatedAt(null);

        assertEquals("", notification.getFormattedDate());
    }

    @Test
    public void testEqualityAndHashCode_useNotificationIdOnly() {
        Notification first = new Notification();
        first.setNotificationId("notif-601");
        first.setTitle("Session confirmed");

        Notification second = new Notification();
        second.setNotificationId("notif-601");
        second.setTitle("Payment received");

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void testEquality_nullNotificationIds_areNotEqual() {
        Notification first = new Notification();
        Notification second = new Notification();

        assertFalse(first.equals(second));
    }

    private Timestamp timestamp(int year, int month, int dayOfMonth, int hourOfDay, int minute) {
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"), Locale.US);
        calendar.set(year, month, dayOfMonth, hourOfDay, minute, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return new Timestamp(calendar.getTime());
    }

    private String format(Timestamp timestamp, String pattern) {
        SimpleDateFormat formatter = new SimpleDateFormat(pattern, Locale.US);
        return formatter.format(timestamp.toDate());
    }
}
