/*
 * ConversationTest.java
 *
 * Purpose: Unit tests for Conversation model methods
 * Layer:   Test
 * Pattern: JUnit
 *
 * User Stories: US-09
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring;

import com.canyon.tutoring.model.Conversation;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.Exclude;

import org.junit.Test;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for Conversation model methods.
 */
public class ConversationTest {

    @Test
    public void testConstructor_initializesFirestoreCollections() {
        Conversation conversation = new Conversation();

        assertNotNull(conversation.getParticipants());
        assertNotNull(conversation.getParticipantNames());
        assertNotNull(conversation.getParticipantPhotos());
        assertNotNull(conversation.getUnreadCount());
        assertTrue(conversation.getParticipants().isEmpty());
        assertTrue(conversation.getParticipantNames().isEmpty());
        assertTrue(conversation.getParticipantPhotos().isEmpty());
        assertTrue(conversation.getUnreadCount().isEmpty());
        assertEquals("", conversation.getFormattedTime());
        assertEquals(0, conversation.getUnreadCountForUser("student-1"));
    }

    @Test
    public void testFields_roundTripDocumentedFirestoreSchema() {
        Conversation conversation = new Conversation();
        Timestamp lastMessageAt = timestamp(2026, Calendar.MARCH, 17, 16, 45);
        Timestamp createdAt = timestamp(2026, Calendar.MARCH, 10, 9, 0);

        List<String> participants = Arrays.asList("student-1", "tutor-9");
        Map<String, String> participantNames = new LinkedHashMap<>();
        participantNames.put("student-1", "Student One");
        participantNames.put("tutor-9", "Tutor Nine");
        Map<String, String> participantPhotos = new LinkedHashMap<>();
        participantPhotos.put("student-1", "https://cdn.canyon.edu/users/student-1.jpg");
        participantPhotos.put("tutor-9", "https://cdn.canyon.edu/users/tutor-9.jpg");
        Map<String, Integer> unreadCount = new HashMap<>();
        unreadCount.put("student-1", 3);
        unreadCount.put("tutor-9", 0);

        conversation.setChatId("chat-301");
        conversation.setParticipants(participants);
        conversation.setParticipantNames(participantNames);
        conversation.setParticipantPhotos(participantPhotos);
        conversation.setLastMessage("See you tomorrow!");
        conversation.setLastMessageAt(lastMessageAt);
        conversation.setLastMessageBy("tutor-9");
        conversation.setUnreadCount(unreadCount);
        conversation.setCreatedAt(createdAt);

        assertEquals("chat-301", conversation.getChatId());
        assertEquals(participants, conversation.getParticipants());
        assertEquals(participantNames, conversation.getParticipantNames());
        assertEquals(participantPhotos, conversation.getParticipantPhotos());
        assertEquals("See you tomorrow!", conversation.getLastMessage());
        assertEquals(lastMessageAt, conversation.getLastMessageAt());
        assertEquals("tutor-9", conversation.getLastMessageBy());
        assertEquals(unreadCount, conversation.getUnreadCount());
        assertEquals(createdAt, conversation.getCreatedAt());
    }

    @Test
    public void testHelpers_returnOtherParticipantDetailsAndUnreadCount() {
        Conversation conversation = new Conversation();
        conversation.setParticipants(Arrays.asList("student-1", "tutor-9"));

        Map<String, String> participantNames = new LinkedHashMap<>();
        participantNames.put("student-1", "Student One");
        participantNames.put("tutor-9", "Tutor Nine");
        conversation.setParticipantNames(participantNames);

        Map<String, String> participantPhotos = new LinkedHashMap<>();
        participantPhotos.put("student-1", "https://cdn.canyon.edu/users/student-1.jpg");
        participantPhotos.put("tutor-9", "https://cdn.canyon.edu/users/tutor-9.jpg");
        conversation.setParticipantPhotos(participantPhotos);

        Map<String, Integer> unreadCount = new HashMap<>();
        unreadCount.put("student-1", 2);
        unreadCount.put("tutor-9", 0);
        conversation.setUnreadCount(unreadCount);

        assertEquals("Tutor Nine", conversation.getOtherParticipantName("student-1"));
        assertEquals("tutor-9", conversation.getOtherParticipantId("student-1"));
        assertEquals("https://cdn.canyon.edu/users/tutor-9.jpg",
                conversation.getOtherParticipantPhoto("student-1"));
        assertEquals(2, conversation.getUnreadCountForUser("student-1"));
        assertEquals(0, conversation.getUnreadCountForUser("unknown-user"));
    }

    @Test
    public void testHelpers_areNullSafeAndFirestoreExcluded() throws Exception {
        Conversation conversation = new Conversation();
        conversation.setParticipants(null);
        conversation.setParticipantNames(null);
        conversation.setParticipantPhotos(null);
        conversation.setUnreadCount(null);

        assertEquals("", conversation.getOtherParticipantName("student-1"));
        assertEquals("", conversation.getOtherParticipantId("student-1"));
        assertNull(conversation.getOtherParticipantPhoto("student-1"));
        assertEquals(0, conversation.getUnreadCountForUser("student-1"));
        assertEquals("", conversation.getFormattedTime());

        assertTrue(Conversation.class.getMethod("getOtherParticipantName", String.class)
                .isAnnotationPresent(Exclude.class));
        assertTrue(Conversation.class.getMethod("getOtherParticipantId", String.class)
                .isAnnotationPresent(Exclude.class));
        assertTrue(Conversation.class.getMethod("getOtherParticipantPhoto", String.class)
                .isAnnotationPresent(Exclude.class));
        assertTrue(Conversation.class.getMethod("getUnreadCountForUser", String.class)
                .isAnnotationPresent(Exclude.class));
        assertTrue(Conversation.class.getMethod("getFormattedTime")
                .isAnnotationPresent(Exclude.class));
    }

    @Test
    public void testSetters_withNullCollections_keepSafeEmptyCollections() {
        Conversation conversation = new Conversation();

        conversation.setParticipants(null);
        conversation.setParticipantNames(null);
        conversation.setParticipantPhotos(null);
        conversation.setUnreadCount(null);

        assertNotNull(conversation.getParticipants());
        assertNotNull(conversation.getParticipantNames());
        assertNotNull(conversation.getParticipantPhotos());
        assertNotNull(conversation.getUnreadCount());
        assertTrue(conversation.getParticipants().isEmpty());
        assertTrue(conversation.getParticipantNames().isEmpty());
        assertTrue(conversation.getParticipantPhotos().isEmpty());
        assertTrue(conversation.getUnreadCount().isEmpty());
    }

    @Test
    public void testUnreadCount_nullMapValue_returnsZero() {
        Conversation conversation = new Conversation();
        Map<String, Integer> unreadCount = new HashMap<>();
        unreadCount.put("student-1", null);
        conversation.setUnreadCount(unreadCount);

        assertEquals(0, conversation.getUnreadCountForUser("student-1"));
    }

    @Test
    public void testFormattedTime_usesExpectedUsFormat() {
        Timestamp lastMessageAt = timestamp(2026, Calendar.MARCH, 17, 16, 45);
        Conversation conversation = new Conversation();
        conversation.setLastMessageAt(lastMessageAt);

        assertEquals(format(lastMessageAt, "h:mm a"), conversation.getFormattedTime());
    }

    @Test
    public void testFormattedTime_nullLastMessageAt_returnsEmpty() {
        Conversation conversation = new Conversation();
        conversation.setLastMessageAt(null);

        assertEquals("", conversation.getFormattedTime());
    }

    @Test
    public void testEqualityAndHashCode_useChatIdOnly() {
        Conversation first = new Conversation();
        first.setChatId("chat-401");
        first.setLastMessage("Earlier preview");

        Conversation second = new Conversation();
        second.setChatId("chat-401");
        second.setLastMessage("Latest preview");

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void testEquality_nullChatIds_areNotEqual() {
        Conversation first = new Conversation();
        Conversation second = new Conversation();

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
