/*
 * Conversation.java
 *
 * Purpose: Represents a chat conversation between two users
 * Layer:   Model
 * Pattern: POJO for Firestore
 *
 * User Stories: US-09
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.model;

import androidx.annotation.Keep;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.Exclude;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * Conversation model representing a chat document in Firestore.
 */
@Keep
public class Conversation {
    /**
     * Holds the chatId value.
     */
    private String chatId;
    /**
     * Holds the participants value.
     */
    private List<String> participants;
    /**
     * Holds the participantNames value.
     */
    private Map<String, String> participantNames;
    /**
     * Holds the participantPhotos value.
     */
    private Map<String, String> participantPhotos;
    /**
     * Holds the lastMessage value.
     */
    private String lastMessage;
    /**
     * Holds the lastMessageAt value.
     */
    private Timestamp lastMessageAt;
    /**
     * Holds the lastMessageBy value.
     */
    private String lastMessageBy;
    /**
     * Holds the unreadCount value.
     */
    private Map<String, Integer> unreadCount;
    /**
     * Holds the createdAt value.
     */
    private Timestamp createdAt;

    /** No-arg constructor required for Firestore deserialization. */
    /**
     * Creates a new Conversation instance.
     */
    public Conversation() {
        participants = new ArrayList<>();
        participantNames = new HashMap<>();
        participantPhotos = new HashMap<>();
        unreadCount = new HashMap<>();
    }

    /**
     * Returns the name of the other participant.
     * @param currentUserId current user's ID
     * @return other user's name
     */
    @Exclude
    public String getOtherParticipantName(String currentUserId) {
        if (participantNames == null) return "";
        for (Map.Entry<String, String> entry : participantNames.entrySet()) {
            String participantId = entry.getKey();
            if (participantId != null && !participantId.equals(currentUserId)) {
                return entry.getValue() != null ? entry.getValue() : "";
            }
        }
        return "";
    }

    /**
     * Returns the other participant's ID.
     * @param currentUserId current user's ID
     * @return other user's ID
     */
    @Exclude
    public String getOtherParticipantId(String currentUserId) {
        if (participants == null) return "";
        for (String id : participants) {
            if (id != null && !id.equals(currentUserId)) {
                return id;
            }
        }
        return "";
    }

    /**
     * Returns the other participant's photo URL.
     * @param currentUserId current user's ID
     * @return other user's photo URL
     */
    @Exclude
    public String getOtherParticipantPhoto(String currentUserId) {
        if (participantPhotos == null) return null;
        for (Map.Entry<String, String> entry : participantPhotos.entrySet()) {
            String participantId = entry.getKey();
            if (participantId != null && !participantId.equals(currentUserId)) {
                return entry.getValue();
            }
        }
        return null;
    }

    /**
     * Returns unread count for a specific user.
     * @param userId user ID
     * @return unread message count
     */
    @Exclude
    public int getUnreadCountForUser(String userId) {
        if (unreadCount == null || !unreadCount.containsKey(userId)) return 0;
        Integer count = unreadCount.get(userId);
        return count != null ? count : 0;
    }

    /**
     * Returns formatted last message timestamp.
     * @return formatted time string
     */
    @Exclude
    public String getFormattedTime() {
        if (lastMessageAt == null) return "";
        SimpleDateFormat sdf = new SimpleDateFormat("h:mm a", Locale.US);
        return sdf.format(lastMessageAt.toDate());
    }

    @Override
    /**
     * Equals and returns the result.
     *
     * @param o the o value
     * @return the boolean value
     */
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Conversation that = (Conversation) o;
        return chatId != null && chatId.equals(that.chatId);
    }

    @Override
    /**
     * Hash code and returns the result.
     *
     * @return the int value
     */
    public int hashCode() {
        return Objects.hash(chatId);
    }

    /** Returns the conversation's unique ID. */
    public String getChatId() { return chatId; }

    /** Sets the conversation's unique ID. */
    public void setChatId(String chatId) { this.chatId = chatId; }

    /** Returns the list of participant user IDs. */
    public List<String> getParticipants() { return participants; }

    /** Sets the list of participant user IDs. */
    /**
     * Sets participants.
     * @param participants the participants value
     */
    public void setParticipants(List<String> participants) {
        this.participants = participants != null ? participants : new ArrayList<>();
    }

    /** Returns the map of participant IDs to display names. */
    public Map<String, String> getParticipantNames() { return participantNames; }

    /** Sets the map of participant IDs to display names. */
    /**
     * Sets participant names.
     * @param participantNames the participantNames value
     */
    public void setParticipantNames(Map<String, String> participantNames) {
        this.participantNames = participantNames != null ? participantNames : new HashMap<>();
    }

    /** Returns the map of participant IDs to photo URLs. */
    public Map<String, String> getParticipantPhotos() { return participantPhotos; }

    /** Sets the map of participant IDs to photo URLs. */
    /**
     * Sets participant photos.
     * @param participantPhotos the participantPhotos value
     */
    public void setParticipantPhotos(Map<String, String> participantPhotos) {
        this.participantPhotos = participantPhotos != null ? participantPhotos : new HashMap<>();
    }

    /** Returns the last message text. */
    public String getLastMessage() { return lastMessage; }

    /** Sets the last message text. */
    public void setLastMessage(String lastMessage) { this.lastMessage = lastMessage; }

    /** Returns the last message timestamp. */
    public Timestamp getLastMessageAt() { return lastMessageAt; }

    /** Sets the last message timestamp. */
    public void setLastMessageAt(Timestamp lastMessageAt) { this.lastMessageAt = lastMessageAt; }

    /** Returns the ID of the user who sent the last message. */
    public String getLastMessageBy() { return lastMessageBy; }

    /** Sets the ID of the user who sent the last message. */
    public void setLastMessageBy(String lastMessageBy) { this.lastMessageBy = lastMessageBy; }

    /** Returns the map of user IDs to unread message counts. */
    public Map<String, Integer> getUnreadCount() { return unreadCount; }

    /** Sets the map of user IDs to unread message counts. */
    /**
     * Sets unread count.
     * @param unreadCount the unreadCount value
     */
    public void setUnreadCount(Map<String, Integer> unreadCount) {
        this.unreadCount = unreadCount != null ? unreadCount : new HashMap<>();
    }

    /** Returns the conversation creation timestamp. */
    public Timestamp getCreatedAt() { return createdAt; }

    /** Sets the conversation creation timestamp. */
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
