/*
 * AuthRepository.java
 *
 * Purpose: Handles Firebase Authentication and user registration
 * Layer:   Repository
 * Pattern: Repository
 *
 * User Stories: US-01, US-02
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.repository;

import com.canyon.tutoring.util.FirestoreConstants;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseUser;

import java.util.HashMap;
import java.util.Map;

/**
 * Repository handling all authentication operations including sign-in,
 * registration, password reset, and tutor profile creation.
 */
public class AuthRepository extends BaseRepository {

    /**
     * Creates a new AuthRepository instance.
     */
    public AuthRepository() {
        super();
    }

    /**
     * Signs in a user with email and password.
     *
     * @param email    the user's email address
     * @param password the user's password
     * @param success  callback invoked with the FirebaseUser on success
     * @param error    callback invoked with a friendly error message on failure
     */
    public void signIn(String email, String password,
                       OnSuccessListener<FirebaseUser> success,
                       OnErrorListener error) {
        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    FirebaseUser user = result.getUser();
                    if (user != null) {
                        success.onSuccess(user);
                    } else {
                        error.onError("An unexpected error occurred.");
                    }
                })
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    /**
     * Registers a new user with Firebase Auth and creates a corresponding
     * user document in Firestore.
     *
     * @param email     the user's email address
     * @param password  the user's password
     * @param firstName the user's first name
     * @param lastName  the user's last name
     * @param role      the user's primary role
     * @param success   callback invoked with the FirebaseUser on success
     * @param error     callback invoked with a friendly error message on failure
     */
    public void register(String email, String password, String firstName,
                         String lastName, String role,
                         OnSuccessListener<FirebaseUser> success,
                         OnErrorListener error) {
        if (AdvisorRepository.ROLE_ADVISOR.equalsIgnoreCase(role)
                && !AdvisorRepository.isValidAdvisorEmail(email)) {
            error.onError("Academic advisor email must end with @lums.edu.pk.");
            return;
        }

        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    FirebaseUser user = result.getUser();
                    if (user == null) {
                        error.onError("An unexpected error occurred.");
                        return;
                    }

                    Map<String, Object> userData = new HashMap<>();
                    userData.put(FirestoreConstants.FIELD_UID, user.getUid());
                    userData.put(FirestoreConstants.FIELD_EMAIL, email);
                    userData.put(FirestoreConstants.FIELD_FIRST_NAME, firstName);
                    userData.put(FirestoreConstants.FIELD_LAST_NAME, lastName);
                    userData.put(FirestoreConstants.FIELD_DISPLAY_NAME, firstName + " " + lastName);
                    userData.put(FirestoreConstants.FIELD_PRIMARY_ROLE, role);
                    userData.put(FirestoreConstants.FIELD_IS_ACTIVE, true);
                    userData.put("walletBalance", 0.0);
                    userData.put(FirestoreConstants.FIELD_PHOTO_URL, null);
                    userData.put(FirestoreConstants.FIELD_CREATED_AT, Timestamp.now());
                    userData.put(FirestoreConstants.FIELD_UPDATED_AT, Timestamp.now());

                    db.collection(FirestoreConstants.USERS)
                            .document(user.getUid())
                            .set(userData)
                            .addOnSuccessListener(aVoid -> success.onSuccess(user))
                            .addOnFailureListener(e -> error.onError(mapError(e)));
                })
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    /**
     * Signs out the current user.
     */
    public void signOut() {
        auth.signOut();
    }

    /**
     * Sends a password reset email to the specified address.
     *
     * @param email   the email address to send the reset link to
     * @param success callback invoked on success
     * @param error   callback invoked with a friendly error message on failure
     */
    public void resetPassword(String email,
                              OnSuccessListener<Void> success,
                              OnErrorListener error) {
        auth.sendPasswordResetEmail(email)
                .addOnSuccessListener(success::onSuccess)
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    /**
     * Returns the currently authenticated FirebaseUser.
     *
     * @return the current FirebaseUser, or null if not signed in
     */
    public FirebaseUser getCurrentUser() {
        return auth.getCurrentUser();
    }

    /**
     * Creates a tutor profile document in Firestore.
     *
     * @param userId  the user's UID to use as the document ID
     * @param data    the tutor profile data map
     * @param success callback invoked on success
     * @param error   callback invoked with a friendly error message on failure
     */
    public void createTutorProfile(String userId, Map<String, Object> data,
                                   OnSuccessListener<Void> success,
                                   OnErrorListener error) {
        db.collection(FirestoreConstants.TUTOR_PROFILES)
                .document(userId)
                .set(data)
                .addOnSuccessListener(success::onSuccess)
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }
}
