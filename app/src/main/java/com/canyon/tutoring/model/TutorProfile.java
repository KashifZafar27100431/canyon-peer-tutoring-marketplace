/*
 * TutorProfile.java
 *
 * Purpose: Represents a tutor's profile with skills, rates, and availability
 * Layer:   Model
 * Pattern: POJO for Firestore
 *
 * User Stories: US-03, US-04
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.model;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.Exclude;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * TutorProfile model representing a tutor profile document in Firestore.
 */
public class TutorProfile {
    /**
     * Holds the tutorId value.
     */
    private String tutorId;
    /**
     * Holds the userId value.
     */
    private String userId;
    /**
     * Holds the firstName value.
     */
    private String firstName;
    /**
     * Holds the lastName value.
     */
    private String lastName;
    /**
     * Holds the displayName value.
     */
    private String displayName;
    /**
     * Holds the photoUrl value.
     */
    private String photoUrl;
    /**
     * Holds the bio value.
     */
    private String bio;
    /**
     * Holds the subjects value.
     */
    private List<String> subjects;
    /**
     * Holds the hourlyRate value.
     */
    private double hourlyRate;
    /**
     * Holds the averageRating value.
     */
    private double averageRating;
    /**
     * Holds the totalReviews value.
     */
    private int totalReviews;
    /**
     * Holds the totalSessions value.
     */
    private int totalSessions;
    /**
     * Holds the isVerified value.
     */
    private boolean isVerified;
    /**
     * Holds the isAvailable value.
     */
    private boolean isAvailable;
    /**
     * Holds the education value.
     */
    private String education;
    /**
     * Holds the experience value.
     */
    private String experience;
    /**
     * Holds the languages value.
     */
    private List<String> languages;
    /**
     * Holds the availability value.
     */
    private Map<String, List<String>> availability;
    /**
     * Holds one-off blocked slots keyed by yyyy-MM-dd.
     */
    private Map<String, List<String>> availabilityExceptions;
    /**
     * Holds the totalEarnings value.
     */
    private double totalEarnings;
    /**
     * Holds the responseTimeMinutes value.
     */
    private int responseTimeMinutes;
    /**
     * Holds the createdAt value.
     */
    private Timestamp createdAt;
    /**
     * Holds the updatedAt value.
     */
    private Timestamp updatedAt;

    /** No-arg constructor required for Firestore deserialization. */
    /**
     * Creates a new TutorProfile instance.
     */
    public TutorProfile() {
        subjects = new ArrayList<>();
        languages = new ArrayList<>();
        availability = new HashMap<>();
        availabilityExceptions = new HashMap<>();
    }

    /**
     * Returns the tutor's full display name.
     * @return full name string
     */
    @Exclude
    public String getFullName() {
        if (firstName != null && lastName != null) {
            return firstName + " " + lastName;
        }
        return displayName != null ? displayName : "";
    }

    /**
     * Returns initials for avatar display.
     * @return uppercase initials
     */
    @Exclude
    public String getInitials() {
        StringBuilder sb = new StringBuilder();
        if (firstName != null && !firstName.isEmpty()) {
            sb.append(firstName.charAt(0));
        }
        if (lastName != null && !lastName.isEmpty()) {
            sb.append(lastName.charAt(0));
        }
        return sb.toString().toUpperCase();
    }

    /**
     * Returns subjects as a comma-separated string.
     * @return formatted subjects string
     */
    @Exclude
    public String getSubjectsString() {
        if (subjects == null || subjects.isEmpty()) return "";
        return String.join(", ", subjects);
    }

    /**
     * Returns formatted hourly rate string.
     * @return rate formatted as "$XX/hr"
     */
    @Exclude
    public String getFormattedRate() {
        return String.format("$%.0f/hr", hourlyRate);
    }

    /** Returns the tutor's unique ID. */
    public String getTutorId() { return tutorId; }

    /** Sets the tutor's unique ID. */
    public void setTutorId(String tutorId) { this.tutorId = tutorId; }

    /** Returns the associated user ID. */
    public String getUserId() { return userId; }

    /** Sets the associated user ID. */
    public void setUserId(String userId) { this.userId = userId; }

    /** Returns the tutor's first name. */
    public String getFirstName() { return firstName; }

    /** Sets the tutor's first name. */
    public void setFirstName(String firstName) { this.firstName = firstName; }

    /** Returns the tutor's last name. */
    public String getLastName() { return lastName; }

    /** Sets the tutor's last name. */
    public void setLastName(String lastName) { this.lastName = lastName; }

    /** Returns the tutor's display name. */
    public String getDisplayName() { return displayName; }

    /** Sets the tutor's display name. */
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    /** Returns the tutor's photo URL. */
    public String getPhotoUrl() { return photoUrl; }

    /** Sets the tutor's photo URL. */
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }

    /** Returns the tutor's biography. */
    public String getBio() { return bio; }

    /** Sets the tutor's biography. */
    public void setBio(String bio) { this.bio = bio; }

    /** Returns the list of subjects the tutor teaches. */
    public List<String> getSubjects() { return subjects; }

    /** Sets the list of subjects the tutor teaches. */
    public void setSubjects(List<String> subjects) { this.subjects = subjects; }

    /** Returns the tutor's hourly rate. */
    public double getHourlyRate() { return hourlyRate; }

    /** Sets the tutor's hourly rate. */
    public void setHourlyRate(double hourlyRate) { this.hourlyRate = hourlyRate; }

    /** Returns the tutor's average rating. */
    public double getAverageRating() { return averageRating; }

    /** Sets the tutor's average rating. */
    public void setAverageRating(double averageRating) { this.averageRating = averageRating; }

    /** Returns the total number of reviews. */
    public int getTotalReviews() { return totalReviews; }

    /** Sets the total number of reviews. */
    public void setTotalReviews(int totalReviews) { this.totalReviews = totalReviews; }

    /** Returns the total number of completed sessions. */
    public int getTotalSessions() { return totalSessions; }

    /** Sets the total number of completed sessions. */
    public void setTotalSessions(int totalSessions) { this.totalSessions = totalSessions; }

    /** Returns whether the tutor is verified. */
    public boolean isVerified() { return isVerified; }

    /** Sets whether the tutor is verified. */
    public void setVerified(boolean verified) { isVerified = verified; }

    /** Returns whether the tutor is currently available. */
    public boolean isAvailable() { return isAvailable; }

    /** Sets whether the tutor is currently available. */
    public void setAvailable(boolean available) { isAvailable = available; }

    /** Returns the tutor's education background. */
    public String getEducation() { return education; }

    /** Sets the tutor's education background. */
    public void setEducation(String education) { this.education = education; }

    /** Returns the tutor's experience description. */
    public String getExperience() { return experience; }

    /** Sets the tutor's experience description. */
    public void setExperience(String experience) { this.experience = experience; }

    /** Returns the list of languages the tutor speaks. */
    public List<String> getLanguages() { return languages; }

    /** Sets the list of languages the tutor speaks. */
    public void setLanguages(List<String> languages) { this.languages = languages; }

    /** Returns the tutor's availability schedule. */
    public Map<String, List<String>> getAvailability() { return availability; }

    /** Sets the tutor's availability schedule. */
    public void setAvailability(Map<String, List<String>> availability) { this.availability = availability; }

    /** Returns date-specific blocked availability slots. */
    public Map<String, List<String>> getAvailabilityExceptions() { return availabilityExceptions; }

    /** Sets date-specific blocked availability slots. */
    public void setAvailabilityExceptions(Map<String, List<String>> availabilityExceptions) {
        this.availabilityExceptions = availabilityExceptions;
    }

    /** Returns the tutor's total earnings. */
    public double getTotalEarnings() { return totalEarnings; }

    /** Sets the tutor's total earnings. */
    public void setTotalEarnings(double totalEarnings) { this.totalEarnings = totalEarnings; }

    /** Returns the tutor's average response time in minutes. */
    public int getResponseTimeMinutes() { return responseTimeMinutes; }

    /** Sets the tutor's average response time in minutes. */
    public void setResponseTimeMinutes(int responseTimeMinutes) { this.responseTimeMinutes = responseTimeMinutes; }

    /** Returns the profile creation timestamp. */
    public Timestamp getCreatedAt() { return createdAt; }

    /** Sets the profile creation timestamp. */
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    /** Returns the last update timestamp. */
    public Timestamp getUpdatedAt() { return updatedAt; }

    /** Sets the last update timestamp. */
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }
}
