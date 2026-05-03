/*
 * MessageTest.java
 *
 * Purpose: Unit tests for Message model methods
 * Layer:   Test
 * Pattern: JUnit
 *
 * User Stories: US-09
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring;

import com.canyon.tutoring.model.Message;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.Exclude;

import org.junit.Test;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for Message model methods.
 */
public class MessageTest {

    @Test
    public void testConstructor_setsFirestoreDefaults() {
        Message message = new Message();

        assertEquals("text", message.getType());
        assertFalse(message.isRead());
        assertEquals("", message.getFormattedTime());
    }

    @Test
    public void testFields_roundTripDocumentedFirestoreSchema() {
        Message message = new Message();
        Timestamp sentAt = timestamp(2026, Calendar.MARCH, 17, 14, 30);

        message.setMessageId("msg-101");
        message.setSenderId("student-1");
        message.setSenderName("Student One");
        message.setContent("Please send the worksheet.");
        message.setType("file");
        message.setImageUrl("https://cdn.canyon.edu/messages/worksheet.png");
        message.setSentAt(sentAt);
        message.setRead(true);

        assertEquals("msg-101", message.getMessageId());
        assertEquals("student-1", message.getSenderId());
        assertEquals("Student One", message.getSenderName());
        assertEquals("Please send the worksheet.", message.getContent());
        assertEquals("file", message.getType());
        assertEquals("https://cdn.canyon.edu/messages/worksheet.png", message.getImageUrl());
        assertEquals(sentAt, message.getSentAt());
        assertTrue(message.isRead());
    }

    @Test
    public void testType_acceptsAllDocumentedValues() {
        List<String> supportedTypes = Arrays.asList("text", "image", "file");
        Message message = new Message();

        for (String type : supportedTypes) {
            message.setType(type);
            assertEquals(type, message.getType());
        }
    }

    @Test
    public void testFormattedTime_usesExpectedUsFormatAndIsFirestoreExcluded() throws Exception {
        Timestamp sentAt = timestamp(2026, Calendar.MARCH, 17, 14, 30);
        Message message = new Message();
        message.setSentAt(sentAt);

        assertEquals(format(sentAt, "h:mm a"), message.getFormattedTime());
        assertTrue(Message.class.getMethod("getFormattedTime").isAnnotationPresent(Exclude.class));
    }

    @Test
    public void testFormattedTime_nullSentAt_returnsEmpty() {
        Message message = new Message();
        message.setSentAt(null);

        assertEquals("", message.getFormattedTime());
    }

    @Test
    public void testEqualityAndHashCode_useMessageIdOnly() {
        Message first = new Message();
        first.setMessageId("msg-202");
        first.setContent("First copy");

        Message second = new Message();
        second.setMessageId("msg-202");
        second.setContent("Different content");

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void testEquality_nullMessageIds_areNotEqual() {
        Message first = new Message();
        Message second = new Message();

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
