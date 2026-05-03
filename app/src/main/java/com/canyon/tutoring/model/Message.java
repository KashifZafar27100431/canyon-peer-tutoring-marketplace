/*
 * Message.java
 *
 * Purpose: Represents a chat message between users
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
import java.util.Locale;
import java.util.Objects;

/**
 * Message model representing a message document in Firestore.
 */
@Keep
public class Message {
    /**
     * Holds the messageId value.
     */
    private String messageId;
    /**
     * Holds the senderId value.
     */
    private String senderId;
    /**
     * Holds the senderName value.
     */
    private String senderName;
    /**
     * Holds the content value.
     */
    private String content;
    /**
     * Holds the type value.
     */
    private String type;
    /**
     * Holds the imageUrl value.
     */
    private String imageUrl;
    /**
     * Holds the sentAt value.
     */
    private Timestamp sentAt;
    /**
     * Holds the isRead value.
     */
    private boolean isRead;

    /** No-arg constructor required for Firestore deserialization. */
    /**
     * Creates a new Message instance.
     */
    public Message() {
        this.type = "text";
    }

    /**
     * Returns formatted sent time.
     * @return time string like "2:30 PM"
     */
    @Exclude
    public String getFormattedTime() {
        if (sentAt == null) return "";
        SimpleDateFormat sdf = new SimpleDateFormat("h:mm a", Locale.US);
        return sdf.format(sentAt.toDate());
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
        Message message = (Message) o;
        return messageId != null && messageId.equals(message.messageId);
    }

    @Override
    /**
     * Hash code and returns the result.
     *
     * @return the int value
     */
    public int hashCode() {
        return Objects.hash(messageId);
    }

    /** Returns the message's unique ID. */
    public String getMessageId() { return messageId; }

    /** Sets the message's unique ID. */
    public void setMessageId(String messageId) { this.messageId = messageId; }

    /** Returns the sender's user ID. */
    public String getSenderId() { return senderId; }

    /** Sets the sender's user ID. */
    public void setSenderId(String senderId) { this.senderId = senderId; }

    /** Returns the sender's display name. */
    public String getSenderName() { return senderName; }

    /** Sets the sender's display name. */
    public void setSenderName(String senderName) { this.senderName = senderName; }

    /** Returns the message content text. */
    public String getContent() { return content; }

    /** Sets the message content text. */
    public void setContent(String content) { this.content = content; }

    /** Returns the message type (text/image). */
    public String getType() { return type; }

    /** Sets the message type. */
    public void setType(String type) { this.type = type; }

    /** Returns the image URL for image messages. */
    public String getImageUrl() { return imageUrl; }

    /** Sets the image URL for image messages. */
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    /** Returns the sent timestamp. */
    public Timestamp getSentAt() { return sentAt; }

    /** Sets the sent timestamp. */
    public void setSentAt(Timestamp sentAt) { this.sentAt = sentAt; }

    /** Returns whether the message has been read. */
    public boolean isRead() { return isRead; }

    /** Sets whether the message has been read. */
    public void setRead(boolean read) { isRead = read; }
}
