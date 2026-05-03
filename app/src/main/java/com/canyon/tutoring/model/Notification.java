/*
 * Notification.java
 *
 * Purpose: Represents an in-app notification
 * Layer:   Model
 * Pattern: POJO for Firestore
 *
 * User Stories: US-10
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.model;

import androidx.annotation.Keep;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.Exclude;

import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * Notification model representing a notification document in Firestore.
 */
@Keep
public class Notification {
    /**
     * Holds the notificationId value.
     */
    private String notificationId;
    /**
     * Holds the userId value.
     */
    private String userId;
    /**
     * Holds the title value.
     */
    private String title;
    /**
     * Holds the body value.
     */
    private String body;
    /**
     * Holds the type value.
     */
    private String type;
    /**
     * Holds the data value.
     */
    private Map<String, String> data;
    /**
     * Holds the isRead value.
     */
    private boolean isRead;
    /**
     * Holds the createdAt value.
     */
    private Timestamp createdAt;

    /** No-arg constructor required for Firestore deserialization. */
    /**
     * Creates a new Notification instance.
     */
    public Notification() {
        data = new HashMap<>();
    }

    /**
     * Returns formatted creation date.
     * @return date string like "Mar 17, 2:30 PM"
     */
    @Exclude
    public String getFormattedDate() {
        if (createdAt == null) return "";
        SimpleDateFormat sdf = new SimpleDateFormat("MMM d, h:mm a", Locale.US);
        return sdf.format(createdAt.toDate());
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
        Notification that = (Notification) o;
        return notificationId != null && notificationId.equals(that.notificationId);
    }

    @Override
    /**
     * Hash code and returns the result.
     *
     * @return the int value
     */
    public int hashCode() {
        return Objects.hash(notificationId);
    }

    /** Returns the notification's unique ID. */
    public String getNotificationId() { return notificationId; }

    /** Sets the notification's unique ID. */
    public void setNotificationId(String notificationId) { this.notificationId = notificationId; }

    /** Returns the target user's ID. */
    public String getUserId() { return userId; }

    /** Sets the target user's ID. */
    public void setUserId(String userId) { this.userId = userId; }

    /** Returns the notification title. */
    public String getTitle() { return title; }

    /** Sets the notification title. */
    public void setTitle(String title) { this.title = title; }

    /** Returns the notification body text. */
    public String getBody() { return body; }

    /** Sets the notification body text. */
    public void setBody(String body) { this.body = body; }

    /** Returns the notification type. */
    public String getType() { return type; }

    /** Sets the notification type. */
    public void setType(String type) { this.type = type; }

    /** Returns the notification data payload. */
    public Map<String, String> getData() { return data; }

    /** Sets the notification data payload. */
    /**
     * Sets data.
     * @param data the data value
     */
    public void setData(Map<String, String> data) {
        this.data = data != null ? data : new HashMap<>();
    }

    /** Returns whether the notification has been read. */
    public boolean isRead() { return isRead; }

    /** Sets whether the notification has been read. */
    public void setRead(boolean read) { isRead = read; }

    /** Returns the notification creation timestamp. */
    public Timestamp getCreatedAt() { return createdAt; }

    /** Sets the notification creation timestamp. */
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
