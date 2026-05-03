/*
 * SessionRequest.java
 *
 * Purpose: Represents a session request from a student to a tutor
 * Layer:   Model
 * Pattern: POJO for Firestore
 *
 * User Stories: US-05, US-06
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.model;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.Exclude;

import java.text.SimpleDateFormat;
import java.util.Locale;
import java.util.Objects;

/**
 * SessionRequest model representing a session request document in Firestore.
 */
public class SessionRequest {
    /**
     * Holds the requestId value.
     */
    private String requestId;
    /**
     * Holds the studentId value.
     */
    private String studentId;
    /**
     * Holds the studentName value.
     */
    private String studentName;
    /**
     * Holds the studentPhotoUrl value.
     */
    private String studentPhotoUrl;
    /**
     * Holds the tutorId value.
     */
    private String tutorId;
    /**
     * Holds the tutorName value.
     */
    private String tutorName;
    /**
     * Holds the subject value.
     */
    private String subject;
    /**
     * Holds the message value.
     */
    private String message;
    /**
     * Holds the proposedAt value.
     */
    private Timestamp proposedAt;
    /**
     * Holds the durationMinutes value.
     */
    private int durationMinutes;
    /**
     * Holds the offeredRate value.
     */
    private double offeredRate;
    /**
     * Holds the status value.
     */
    private String status;
    /**
     * Holds the declineReason value.
     */
    private String declineReason;
    /**
     * Holds the createdAt value.
     */
    private Timestamp createdAt;
    /**
     * Holds the updatedAt value.
     */
    private Timestamp updatedAt;

    /** No-arg constructor required for Firestore deserialization. */
    public SessionRequest() {}

    /**
     * Returns the formatted proposed date string.
     * @return formatted date like "Mon, Mar 17"
     */
    @Exclude
    public String getFormattedDate() {
        if (proposedAt == null) return "";
        SimpleDateFormat sdf = new SimpleDateFormat("EEE, MMM d", Locale.US);
        return sdf.format(proposedAt.toDate());
    }

    /**
     * Returns the formatted proposed time string.
     * @return formatted time like "2:30 PM"
     */
    @Exclude
    public String getFormattedTime() {
        if (proposedAt == null) return "";
        SimpleDateFormat sdf = new SimpleDateFormat("h:mm a", Locale.US);
        return sdf.format(proposedAt.toDate());
    }

    /**
     * Returns the formatted proposed date and time.
     * @return combined date and time string
     */
    @Exclude
    public String getFormattedDateTime() {
        return getFormattedDate() + " at " + getFormattedTime();
    }

    /**
     * Returns the formatted offered rate.
     * @return rate formatted as "$XX/hr"
     */
    @Exclude
    public String getFormattedRate() {
        return String.format(Locale.US, "$%.0f/hr", offeredRate);
    }

    /**
     * Checks if the request is still pending.
     * @return true if pending
     */
    @Exclude
    public boolean isPending() {
        return "pending".equals(status);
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
        SessionRequest that = (SessionRequest) o;
        return Objects.equals(requestId, that.requestId);
    }

    @Override
    /**
     * Hash code and returns the result.
     *
     * @return the int value
     */
    public int hashCode() {
        return Objects.hash(requestId);
    }

    /** Returns the request's unique ID. */
    public String getRequestId() { return requestId; }

    /** Sets the request's unique ID. */
    public void setRequestId(String requestId) { this.requestId = requestId; }

    /** Returns the student's user ID. */
    public String getStudentId() { return studentId; }

    /** Sets the student's user ID. */
    public void setStudentId(String studentId) { this.studentId = studentId; }

    /** Returns the student's display name. */
    public String getStudentName() { return studentName; }

    /** Sets the student's display name. */
    public void setStudentName(String studentName) { this.studentName = studentName; }

    /** Returns the student's photo URL. */
    public String getStudentPhotoUrl() { return studentPhotoUrl; }

    /** Sets the student's photo URL. */
    public void setStudentPhotoUrl(String studentPhotoUrl) { this.studentPhotoUrl = studentPhotoUrl; }

    /** Returns the tutor's user ID. */
    public String getTutorId() { return tutorId; }

    /** Sets the tutor's user ID. */
    public void setTutorId(String tutorId) { this.tutorId = tutorId; }

    /** Returns the tutor's display name. */
    public String getTutorName() { return tutorName; }

    /** Sets the tutor's display name. */
    public void setTutorName(String tutorName) { this.tutorName = tutorName; }

    /** Returns the requested subject. */
    public String getSubject() { return subject; }

    /** Sets the requested subject. */
    public void setSubject(String subject) { this.subject = subject; }

    /** Returns the student's message to the tutor. */
    public String getMessage() { return message; }

    /** Sets the student's message to the tutor. */
    public void setMessage(String message) { this.message = message; }

    /** Returns the proposed date and time. */
    public Timestamp getProposedAt() { return proposedAt; }

    /** Sets the proposed date and time. */
    public void setProposedAt(Timestamp proposedAt) { this.proposedAt = proposedAt; }

    /** Returns the requested duration in minutes. */
    public int getDurationMinutes() { return durationMinutes; }

    /** Sets the requested duration in minutes. */
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }

    /** Returns the offered hourly rate. */
    public double getOfferedRate() { return offeredRate; }

    /** Sets the offered hourly rate. */
    public void setOfferedRate(double offeredRate) { this.offeredRate = offeredRate; }

    /** Returns the request status. */
    public String getStatus() { return status; }

    /** Sets the request status. */
    public void setStatus(String status) { this.status = status; }

    /** Returns the decline reason, if applicable. */
    public String getDeclineReason() { return declineReason; }

    /** Sets the decline reason. */
    public void setDeclineReason(String declineReason) { this.declineReason = declineReason; }

    /** Returns the request creation timestamp. */
    public Timestamp getCreatedAt() { return createdAt; }

    /** Sets the request creation timestamp. */
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    /** Returns the last update timestamp. */
    public Timestamp getUpdatedAt() { return updatedAt; }

    /** Sets the last update timestamp. */
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }
}
