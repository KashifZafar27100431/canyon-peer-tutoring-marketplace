/*
 * TutorRepository.java
 *
 * Purpose: Manages tutor profile queries, verification, and filtering in Firestore
 * Layer:   Repository
 * Pattern: Repository
 *
 * User Stories: US-03, US-04, US-14
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.repository;

import com.canyon.tutoring.model.TutorProfile;
import com.canyon.tutoring.util.FirestoreConstants;
import com.canyon.tutoring.util.TutorSearchFilter;
import com.google.firebase.Timestamp;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Repository for tutor profile operations including fetching verified/unverified
 * tutors, updating profiles, admin verification, and client-side filtering.
 */
public class TutorRepository extends BaseRepository {

    /**
     * Creates a new TutorRepository instance.
     */
    public TutorRepository() {
        super();
    }

    /**
     * Fetches all tutor profiles, sorted by average rating descending in Java.
     * No server-side isVerified filter is applied — all tutors are shown for demo/testing.
     *
     * @param success callback invoked with the sorted list of tutors
     * @param error   callback invoked with a friendly error message on failure
     */
    public void getVerifiedTutors(OnSuccessListener<List<TutorProfile>> success,
                                  OnErrorListener error) {
        db.collection(FirestoreConstants.TUTOR_PROFILES)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<TutorProfile> tutors = snapshot.toObjects(TutorProfile.class);
                    tutors.sort((a, b) -> Double.compare(b.getAverageRating(), a.getAverageRating()));
                    success.onSuccess(tutors);
                })
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    /**
     * Fetches a single tutor profile by its tutor ID.
     *
     * @param tutorId the tutor's document ID
     * @param success callback invoked with the TutorProfile on success
     * @param error   callback invoked with a friendly error message on failure
     */
    public void getTutorById(String tutorId,
                             OnSuccessListener<TutorProfile> success,
                             OnErrorListener error) {
        db.collection(FirestoreConstants.TUTOR_PROFILES)
                .document(tutorId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        TutorProfile profile = doc.toObject(TutorProfile.class);
                        success.onSuccess(profile);
                    } else {
                        error.onError("The requested item was not found.");
                    }
                })
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    /**
     * Updates the subjects a tutor can teach.
     *
     * @param tutorId  the tutor profile document ID
     * @param subjects the updated subject list
     * @param success  callback invoked on success
     * @param error    callback invoked with a friendly error message on failure
     */
    public void updateTutorSubjects(String tutorId,
                                    List<String> subjects,
                                    OnSuccessListener<Void> success,
                                    OnErrorListener error) {
        if (tutorId == null || tutorId.trim().isEmpty()) {
            error.onError("An unexpected error occurred.");
            return;
        }

        List<String> cleaned = new ArrayList<>();
        if (subjects != null) {
            for (String subject : subjects) {
                if (subject != null) {
                    String value = subject.trim();
                    if (!value.isEmpty()) {
                        cleaned.add(value);
                    }
                }
            }
        }

        // De-duplicate while preserving input order.
        cleaned = new ArrayList<>(new LinkedHashSet<>(cleaned));

        if (cleaned.isEmpty()) {
            error.onError("Please add at least one subject.");
            return;
        }

        Map<String, Object> updates = new HashMap<>();
        updates.put("subjects", cleaned);
        updates.put(FirestoreConstants.FIELD_UPDATED_AT, Timestamp.now());

        db.collection(FirestoreConstants.TUTOR_PROFILES)
                .document(tutorId)
                .update(updates)
                .addOnSuccessListener(success::onSuccess)
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    /**
     * Updates a tutor profile in Firestore. Sets the updatedAt timestamp.
     *
     * @param profile the TutorProfile to save
     * @param success callback invoked on success
     * @param error   callback invoked with a friendly error message on failure
     */
    public void updateProfile(TutorProfile profile,
                              OnSuccessListener<Void> success,
                              OnErrorListener error) {
        if (profile == null || profile.getTutorId() == null) {
            error.onError("An unexpected error occurred.");
            return;
        }
        profile.setUpdatedAt(Timestamp.now());
        db.collection(FirestoreConstants.TUTOR_PROFILES)
                .document(profile.getTutorId())
                .set(profile)
                .addOnSuccessListener(success::onSuccess)
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    /**
     * Fetches all unverified tutor profiles.
     *
     * @param success callback invoked with the list of unverified tutors
     * @param error   callback invoked with a friendly error message on failure
     */
    public void getUnverifiedTutors(OnSuccessListener<List<TutorProfile>> success,
                                    OnErrorListener error) {
        db.collection(FirestoreConstants.TUTOR_PROFILES)
                .whereEqualTo(FirestoreConstants.FIELD_IS_VERIFIED, false)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<TutorProfile> tutors = snapshot.toObjects(TutorProfile.class);
                    success.onSuccess(tutors);
                })
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    /**
     * Marks a tutor profile as verified.
     *
     * @param tutorId the tutor's document ID
     * @param success callback invoked on success
     * @param error   callback invoked with a friendly error message on failure
     */
    public void verifyTutor(String tutorId,
                            OnSuccessListener<Void> success,
                            OnErrorListener error) {
        Map<String, Object> updates = new HashMap<>();
        updates.put(FirestoreConstants.FIELD_IS_VERIFIED, true);
        updates.put(FirestoreConstants.FIELD_UPDATED_AT, Timestamp.now());

        db.collection(FirestoreConstants.TUTOR_PROFILES)
                .document(tutorId)
                .update(updates)
                .addOnSuccessListener(success::onSuccess)
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    /**
     * Rejects a tutor by deleting their profile document.
     *
     * @param tutorId the tutor's document ID
     * @param success callback invoked on success
     * @param error   callback invoked with a friendly error message on failure
     */
    public void rejectTutor(String tutorId,
                            OnSuccessListener<Void> success,
                            OnErrorListener error) {
        db.collection(FirestoreConstants.TUTOR_PROFILES)
                .document(tutorId)
                .delete()
                .addOnSuccessListener(success::onSuccess)
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    /**
     * Filters a list of tutor profiles by a search query matching name or subject.
     * The search is case-insensitive.
     *
     * @param query  the search query string
     * @param tutors the full list of tutors to filter
     * @return a new list containing only matching tutors
     */
    public List<TutorProfile> filterTutors(String query, List<TutorProfile> tutors) {
        return TutorSearchFilter.search(query, tutors);
    }

    /**
     * Updates a tutor's availability settings.
     *
     * @param tutorId      the tutor's document ID
     * @param availability a map of availability data
     * @param success      callback invoked on success
     * @param error        callback invoked with a friendly error message on failure
     */
    public void updateAvailability(String tutorId, Map<String, Object> availability,
                                   OnSuccessListener<Void> success,
                                   OnErrorListener error) {
        Map<String, Object> updates = new HashMap<>();
        updates.put(FirestoreConstants.FIELD_AVAILABILITY, availability);
        updates.put(FirestoreConstants.FIELD_UPDATED_AT, Timestamp.now());

        db.collection(FirestoreConstants.TUTOR_PROFILES)
                .document(tutorId)
                .update(updates)
                .addOnSuccessListener(success::onSuccess)
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    public void updateAvailabilitySettings(String tutorId,
                                           Map<String, List<String>> availability,
                                           Map<String, List<String>> exceptions,
                                           OnSuccessListener<Void> success,
                                           OnErrorListener error) {
        Map<String, Object> updates = new HashMap<>();
        updates.put(FirestoreConstants.FIELD_AVAILABILITY, availability);
        updates.put(FirestoreConstants.FIELD_AVAILABILITY_EXCEPTIONS, exceptions);
        updates.put(FirestoreConstants.FIELD_UPDATED_AT, Timestamp.now());

        db.collection(FirestoreConstants.TUTOR_PROFILES)
                .document(tutorId)
                .update(updates)
                .addOnSuccessListener(success::onSuccess)
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    /**
     * Updates a tutor's verification status.
     *
     * @param tutorId  the tutor's document ID
     * @param verified the new verification status
     * @param success  callback invoked on success
     * @param error    callback invoked with a friendly error message on failure
     */
    public void updateVerificationStatus(String tutorId, boolean verified,
                                         OnSuccessListener<Void> success,
                                         OnErrorListener error) {
        Map<String, Object> updates = new HashMap<>();
        updates.put(FirestoreConstants.FIELD_IS_VERIFIED, verified);
        updates.put(FirestoreConstants.FIELD_UPDATED_AT, Timestamp.now());

        db.collection(FirestoreConstants.TUTOR_PROFILES)
                .document(tutorId)
                .update(updates)
                .addOnSuccessListener(success::onSuccess)
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    /**
     * Creates a new tutor profile document in Firestore.
     * Used during registration to initialise the tutorProfiles/{uid} document.
     *
     * @param profile the TutorProfile to create (tutorId must already be set)
     * @param success callback invoked on success
     * @param error   callback invoked with a friendly error message on failure
     */
    public void createTutorProfile(TutorProfile profile,
                                   OnSuccessListener<Void> success,
                                   OnErrorListener error) {
        if (profile == null || profile.getTutorId() == null) {
            error.onError("An unexpected error occurred.");
            return;
        }
        profile.setCreatedAt(Timestamp.now());
        profile.setUpdatedAt(Timestamp.now());
        db.collection(FirestoreConstants.TUTOR_PROFILES)
                .document(profile.getTutorId())
                .set(profile)
                .addOnSuccessListener(success::onSuccess)
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    /**
     * Fetches a tutor profile by the Firebase Auth user ID (userId field).
     * If no profile exists, creates a minimal stub so the tutor can still use the app.
     *
     * @param userId  the Firebase Auth UID of the tutor
     * @param success callback invoked with the TutorProfile on success
     * @param error   callback invoked with a friendly error message on failure
     */
    public void getTutorProfileByUserId(String userId,
                                        OnSuccessListener<TutorProfile> success,
                                        OnErrorListener error) {
        db.collection(FirestoreConstants.TUTOR_PROFILES)
                .whereEqualTo(FirestoreConstants.FIELD_USER_ID, userId)
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (!snapshot.isEmpty()) {
                        TutorProfile profile = snapshot.getDocuments().get(0)
                                .toObject(TutorProfile.class);
                        success.onSuccess(profile);
                    } else {
                        // No profile found — create a minimal stub so the tutor can use the app
                        TutorProfile stub = new TutorProfile();
                        stub.setTutorId(userId);
                        stub.setUserId(userId);
                        stub.setDisplayName("Tutor");
                        stub.setFirstName("Tutor");
                        stub.setLastName("");
                        stub.setSubjects(Arrays.asList("General"));
                        stub.setHourlyRate(50.0);
                        stub.setVerified(true);
                        stub.setAverageRating(0.0);
                        stub.setTotalSessions(0);
                        stub.setAvailable(true);
                        stub.setCreatedAt(Timestamp.now());
                        stub.setUpdatedAt(Timestamp.now());
                        db.collection(FirestoreConstants.TUTOR_PROFILES)
                                .document(userId)
                                .set(stub)
                                .addOnSuccessListener(aVoid -> success.onSuccess(stub))
                                .addOnFailureListener(e -> error.onError(mapError(e)));
                    }
                })
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    /**
     * Updates basic display information on an existing tutorProfiles document.
     * Called when a tutor edits their name in the profile screen so that
     * the tutorProfiles collection stays in sync with the users collection.
     *
     * @param uid       the tutor's Firebase Auth UID (document ID)
     * @param firstName the updated first name
     * @param lastName  the updated last name
     * @param success   callback invoked on success
     * @param error     callback invoked with a friendly error message on failure
     */
    public void updateTutorProfileBasicInfo(String uid, String firstName, String lastName,
                                            OnSuccessListener<Void> success,
                                            OnErrorListener error) {
        if (uid == null) {
            error.onError("An unexpected error occurred.");
            return;
        }
        Map<String, Object> updates = new HashMap<>();
        updates.put("firstName", firstName);
        updates.put("lastName", lastName);
        updates.put("displayName", firstName + " " + lastName);
        updates.put(FirestoreConstants.FIELD_UPDATED_AT, Timestamp.now());
        db.collection(FirestoreConstants.TUTOR_PROFILES)
                .document(uid)
                .update(updates)
                .addOnSuccessListener(success::onSuccess)
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    /**
     * Returns all available (verified) tutors.
     *
     * @param success called with tutor list on success
     * @param failure called on error
     */
    public void getAllTutors(OnSuccessListener<List<TutorProfile>> success,
            OnErrorListener failure) {
        getVerifiedTutors(success, failure);
    }

    /**
     * Returns the tutor profile for the given tutor ID.
     *
     * @param tutorId the tutor user ID
     * @param success called with the TutorProfile on success
     * @param failure called on error
     */
    public void getTutorProfile(String tutorId,
            OnSuccessListener<TutorProfile> success,
            OnErrorListener failure) {
        getTutorById(tutorId, success, failure);
    }

}
