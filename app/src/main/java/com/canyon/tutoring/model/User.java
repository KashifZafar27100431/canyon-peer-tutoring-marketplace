/*
 * User.java
 *
 * Purpose: Represents a user in the Canyon Tutoring system
 * Layer:   Model
 * Pattern: POJO for Firestore
 *
 * User Stories: US-01, US-02
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.model;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.Exclude;

/**
 * User model representing a user document in Firestore.
 */
public class User {
    /**
     * Holds the uid value.
     */
    private String uid;
    /**
     * Holds the email value.
     */
    private String email;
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
     * Holds the primaryRole value.
     */
    private String primaryRole;
    /**
     * Holds the academicYear value for student accounts.
     */
    private String academicYear;
    /**
     * Holds the phone value.
     */
    private String phone;
    /**
     * Holds the fcmToken value.
     */
    private String fcmToken;
    /**
     * Holds the isActive value.
     */
    private boolean isActive;
    /**
     * Holds the walletBalance value.
     */
    private double walletBalance;
    /**
     * Holds the createdAt value.
     */
    private Timestamp createdAt;
    /**
     * Holds the updatedAt value.
     */
    private Timestamp updatedAt;
    /**
     * Holds the lastSeen value.
     */
    private Timestamp lastSeen;

    /** No-arg constructor required for Firestore deserialization. */
    public User() {}

    /**
     * Creates a new User with required fields.
     * @param uid Firebase Auth UID
     * @param email user email
     * @param firstName first name
     * @param lastName last name
     * @param primaryRole user role (student/tutor/parent/admin)
     */
    public User(String uid, String email, String firstName, String lastName, String primaryRole) {
        this.uid = uid;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.displayName = firstName + " " + lastName;
        this.primaryRole = primaryRole;
        this.isActive = true;
        this.createdAt = Timestamp.now();
        this.updatedAt = Timestamp.now();
    }

    /** Returns the user's full display name. */
    @Exclude
    /**
     * Returns the full name.
     *
     * @return the String value
     */
    public String getFullName() {
        if (firstName != null && lastName != null) {
            return firstName + " " + lastName;
        }
        return displayName != null ? displayName : "";
    }

    /** Returns initials for avatar display. */
    @Exclude
    /**
     * Returns the initials.
     *
     * @return the String value
     */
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

    /** Returns the Firebase Auth UID. */
    public String getUid() { return uid; }

    /** Sets the Firebase Auth UID. */
    public void setUid(String uid) { this.uid = uid; }

    /** Returns the user's email address. */
    public String getEmail() { return email; }

    /** Sets the user's email address. */
    public void setEmail(String email) { this.email = email; }

    /** Returns the user's first name. */
    public String getFirstName() { return firstName; }

    /** Sets the user's first name. */
    public void setFirstName(String firstName) { this.firstName = firstName; }

    /** Returns the user's last name. */
    public String getLastName() { return lastName; }

    /** Sets the user's last name. */
    public void setLastName(String lastName) { this.lastName = lastName; }

    /** Returns the user's display name. */
    public String getDisplayName() { return displayName; }

    /** Sets the user's display name. */
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    /** Returns the user's photo URL. */
    public String getPhotoUrl() { return photoUrl; }

    /** Sets the user's photo URL. */
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }

    /** Returns the user's primary role. */
    public String getPrimaryRole() { return primaryRole; }

    /** Sets the user's primary role. */
    public void setPrimaryRole(String primaryRole) { this.primaryRole = primaryRole; }

    /** Returns the student's academic year. */
    public String getAcademicYear() { return academicYear; }

    /** Sets the student's academic year. */
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }

    /** Returns the user's phone number. */
    public String getPhone() { return phone; }

    /** Sets the user's phone number. */
    public void setPhone(String phone) { this.phone = phone; }

    /** Returns the user's FCM token. */
    public String getFcmToken() { return fcmToken; }

    /** Sets the user's FCM token. */
    public void setFcmToken(String fcmToken) { this.fcmToken = fcmToken; }

    /** Returns whether the user account is active. */
    public boolean isActive() { return isActive; }

    /** Sets whether the user account is active. */
    public void setActive(boolean active) { isActive = active; }

    /** Returns the user's wallet balance. */
    public double getWalletBalance() { return walletBalance; }

    /** Sets the user's wallet balance. */
    public void setWalletBalance(double walletBalance) { this.walletBalance = walletBalance; }

    /** Returns the account creation timestamp. */
    public Timestamp getCreatedAt() { return createdAt; }

    /** Sets the account creation timestamp. */
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    /** Returns the last update timestamp. */
    public Timestamp getUpdatedAt() { return updatedAt; }

    /** Sets the last update timestamp. */
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    /** Returns the last seen timestamp. */
    public Timestamp getLastSeen() { return lastSeen; }

    /** Sets the last seen timestamp. */
    public void setLastSeen(Timestamp lastSeen) { this.lastSeen = lastSeen; }
}
