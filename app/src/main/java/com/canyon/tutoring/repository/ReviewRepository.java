/*
 * ReviewRepository.java
 *
 * Purpose: Manages review CRUD operations and tutor rating recalculation
 * Layer:   Repository
 * Pattern: Repository
 *
 * User Stories: US-07
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.repository;

import com.canyon.tutoring.model.Review;
import com.canyon.tutoring.util.FirestoreConstants;
import com.google.firebase.Timestamp;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Repository for review operations including adding reviews and
 * automatically recalculating tutor average ratings.
 */
public class ReviewRepository extends BaseRepository {

    /**
     * Creates a new ReviewRepository instance.
     */
    public ReviewRepository() {
        super();
    }

    /**
     * Fetches all reviews for a given tutor, sorted by createdAt descending in Java.
     *
     * @param tutorId the tutor's UID
     * @param success callback invoked with the sorted list of reviews
     * @param error   callback invoked with a friendly error message on failure
     */
    public void getReviewsForTutor(String tutorId,
                                   OnSuccessListener<List<Review>> success,
                                   OnErrorListener error) {
        db.collection(FirestoreConstants.REVIEWS)
                .whereEqualTo(FirestoreConstants.FIELD_TUTOR_ID, tutorId)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<Review> reviews = snapshot.toObjects(Review.class);
                    reviews.sort((a, b) -> {
                        Timestamp ta = a.getCreatedAt();
                        Timestamp tb = b.getCreatedAt();
                        if (tb == null && ta == null) return 0;
                        if (tb == null) return -1;
                        if (ta == null) return 1;
                        return tb.compareTo(ta);
                    });
                    success.onSuccess(reviews);
                })
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    /**
     * Adds a review and recalculates the tutor's average rating using a rolling average formula.
     * The tutor profile's averageRating and totalReviews fields are updated atomically.
     *
     * @param review  the Review object to add
     * @param success callback invoked on success
     * @param error   callback invoked with a friendly error message on failure
     */
    public void addReview(Review review,
                          OnSuccessListener<Void> success,
                          OnErrorListener error) {
        if (review == null || review.getTutorId() == null) {
            error.onError("An unexpected error occurred.");
            return;
        }

        review.setCreatedAt(Timestamp.now());

        db.collection(FirestoreConstants.REVIEWS)
                .add(review)
                .addOnSuccessListener(docRef -> recalculateTutorRating(review.getTutorId(), success, error))
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    private void recalculateTutorRating(String tutorId,
                                        OnSuccessListener<Void> success,
                                        OnErrorListener error) {
        db.collection(FirestoreConstants.REVIEWS)
                .whereEqualTo(FirestoreConstants.FIELD_TUTOR_ID, tutorId)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<Review> allReviews = snapshot.toObjects(Review.class);
                    int totalReviews = allReviews.size();

                    double sum = 0;
                    for (Review r : allReviews) {
                        sum += r.getRating();
                    }
                    double averageRating = totalReviews > 0 ? sum / totalReviews : 0;

                    Map<String, Object> updates = new HashMap<>();
                    updates.put(FirestoreConstants.FIELD_AVERAGE_RATING, averageRating);
                    updates.put(FirestoreConstants.FIELD_TOTAL_REVIEWS, totalReviews);
                    updates.put(FirestoreConstants.FIELD_UPDATED_AT, Timestamp.now());

                    db.collection(FirestoreConstants.TUTOR_PROFILES)
                            .document(tutorId)
                            .update(updates)
                            .addOnSuccessListener(success::onSuccess)
                            .addOnFailureListener(e -> error.onError(mapError(e)));
                })
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }
}
