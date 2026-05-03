/*
 * BaseRepository.java
 *
 * Purpose: Abstract base class providing shared Firestore/Auth access and error mapping
 * Layer:   Repository
 * Pattern: Repository
 *
 * User Stories: US-01 through US-20
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.repository;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import com.canyon.tutoring.repository.BaseRepository.OnErrorListener;
import com.canyon.tutoring.repository.BaseRepository.OnSuccessListener;

/**
 * Base repository providing common Firebase instances and error mapping.
 * All repository classes should extend this.
 */
public abstract class BaseRepository {

    /** Firestore database instance. */
    /**
     * Holds the db value.
     */
    protected final FirebaseFirestore db;

    /** Firebase Auth instance. */
    /**
     * Holds the auth value.
     */
    protected final FirebaseAuth auth;

    /**
     * Initializes the shared Firebase instances.
     */
    protected BaseRepository() {
        this.db = FirebaseFirestore.getInstance();
        this.auth = FirebaseAuth.getInstance();
    }

    /**
     * Initializes the repository with explicit Firebase dependencies.
     * Used by focused unit tests so repository behavior can be verified
     * without a live Firebase backend.
     */
    protected BaseRepository(FirebaseFirestore db, FirebaseAuth auth) {
        this.db = db;
        this.auth = auth;
    }

    /**
     * Returns the current authenticated user's UID.
     *
     * @return the UID string, or null if no user is signed in
     */
    public String getCurrentUserId() {
        FirebaseUser user = auth.getCurrentUser();
        return user != null ? user.getUid() : null;
    }

    /**
     * Maps a Firebase exception to a user-friendly error message.
     * Raw Firebase error details are never exposed to the user.
     *
     * @param e the exception to map
     * @return a friendly error message string
     */
    protected String mapError(Exception e) {
        if (e == null) {
            return "An unexpected error occurred.";
        }
        String m = e.getMessage();
        if (m == null) {
            return "An unexpected error occurred.";
        }
        if (m.contains("FAILED_PRECONDITION") || m.contains("requires an index")) {
            return "Service temporarily unavailable. Please try again.";
        }
        if (m.contains("PERMISSION_DENIED")) {
            return "You don't have permission for this action.";
        }
        if (m.contains("NOT_FOUND")) {
            return "The requested item was not found.";
        }
        if (m.contains("UNAVAILABLE")) {
            return "No internet connection. Please check your network.";
        }
        if (m.contains("UNAUTHENTICATED")) {
            return "Please sign in to continue.";
        }
        if (m.contains("already-in-use")) {
            return "An account with this email already exists.";
        }
        if (m.contains("wrong-password") || m.contains("invalid-credential")) {
            return "Incorrect email or password.";
        }
        if (m.contains("user-not-found")) {
            return "No account found with this email.";
        }
        if (m.contains("too-many-requests")) {
            return "Too many attempts. Please try again later.";
        }
        if (m.contains("network-request-failed")) {
            return "No internet connection.";
        }
        return "Something went wrong. Please try again.";
    }

    /**
     * Callback for successful operations.
     *
     * @param <T> the result type
     */
    public interface OnSuccessListener<T> {
        /**
         * Called when the operation succeeds.
         *
         * @param result the result of the operation
         */
        void onSuccess(T result);
    }

    /**
     * Callback for failed operations.
     */
    public interface OnErrorListener {
        /**
         * Called when the operation fails.
         *
         * @param error a user-friendly error message
         */
        void onError(String error);
    }
}
