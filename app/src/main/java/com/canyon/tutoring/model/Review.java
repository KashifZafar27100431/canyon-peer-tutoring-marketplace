/*
 * Review.java
 *
 * Purpose: Represents a review/rating for a tutoring session
 * Layer:   Model
 * Pattern: POJO for Firestore
 *
 * User Stories: US-07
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
 * Review model representing a review document in Firestore.
 */
public class Review {
    /**
     * Holds the reviewId value.
     */
    private String reviewId;
    /**
     * Holds the sessionId value.
     */
    private String sessionId;
    /**
     * Holds the tutorId value.
     */
    private String tutorId;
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
     * Holds the rating value.
     */
    private int rating;
    /**
     * Holds the comment value.
     */
    private String comment;
    /**
     * Holds the createdAt value.
     */
    private Timestamp createdAt;

    /** No-arg constructor required for Firestore deserialization. */
    public Review() {}

    /**
     * Returns formatted creation date.
     * @return date string like "Mar 17, 2026"
     */
    @Exclude
    public String getFormattedDate() {
        if (createdAt == null) return "";
        SimpleDateFormat sdf = new SimpleDateFormat("MMM d, yyyy", Locale.US);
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
        Review review = (Review) o;
        return Objects.equals(reviewId, review.reviewId);
    }

    @Override
    /**
     * Hash code and returns the result.
     *
     * @return the int value
     */
    public int hashCode() {
        return Objects.hash(reviewId);
    }

    /** Returns the review's unique ID. */
    public String getReviewId() { return reviewId; }

    /** Sets the review's unique ID. */
    public void setReviewId(String reviewId) { this.reviewId = reviewId; }

    /** Returns the associated session ID. */
    public String getSessionId() { return sessionId; }

    /** Sets the associated session ID. */
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }

    /** Returns the reviewed tutor's ID. */
    public String getTutorId() { return tutorId; }

    /** Sets the reviewed tutor's ID. */
    public void setTutorId(String tutorId) { this.tutorId = tutorId; }

    /** Returns the reviewing student's ID. */
    public String getStudentId() { return studentId; }

    /** Sets the reviewing student's ID. */
    public void setStudentId(String studentId) { this.studentId = studentId; }

    /** Returns the student's display name. */
    public String getStudentName() { return studentName; }

    /** Sets the student's display name. */
    public void setStudentName(String studentName) { this.studentName = studentName; }

    /** Returns the student's photo URL. */
    public String getStudentPhotoUrl() { return studentPhotoUrl; }

    /** Sets the student's photo URL. */
    public void setStudentPhotoUrl(String studentPhotoUrl) { this.studentPhotoUrl = studentPhotoUrl; }

    /** Returns the rating value (1-5). */
    public int getRating() { return rating; }

    /** Sets the rating value (1-5). */
    public void setRating(int rating) { this.rating = rating; }

    /** Returns the review comment text. */
    public String getComment() { return comment; }

    /** Sets the review comment text. */
    public void setComment(String comment) { this.comment = comment; }

    /** Returns the review creation timestamp. */
    public Timestamp getCreatedAt() { return createdAt; }

    /** Sets the review creation timestamp. */
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
