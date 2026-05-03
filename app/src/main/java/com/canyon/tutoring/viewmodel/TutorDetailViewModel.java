/*
 * TutorDetailViewModel.java
 *
 * Purpose: Manages tutor profile detail and reviews display
 * Layer:   ViewModel
 * Pattern: MVVM
 *
 * User Stories: US-08
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.canyon.tutoring.model.Review;
import com.canyon.tutoring.model.TutorProfile;
import com.canyon.tutoring.repository.ReviewRepository;
import com.canyon.tutoring.repository.TutorRepository;

import java.util.List;

/**
 * ViewModel for the tutor detail screen, providing tutor profile
 * information and associated reviews.
 */
public class TutorDetailViewModel extends AndroidViewModel {

    /**
     * Stores the tutorRepository instance.
     */
    private final TutorRepository tutorRepository;
    /**
     * Stores the reviewRepository instance.
     */
    private final ReviewRepository reviewRepository;

    /**
     * Stores the tutorLiveData instance.
     */
    private final MutableLiveData<TutorProfile> tutorLiveData = new MutableLiveData<>();
    /**
     * Stores the reviewsLiveData instance.
     */
    private final MutableLiveData<List<Review>> reviewsLiveData = new MutableLiveData<>();
    /**
     * Stores the isLoadingLiveData instance.
     */
    private final MutableLiveData<Boolean> isLoadingLiveData = new MutableLiveData<>(false);
    /**
     * Stores the errorLiveData instance.
     */
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();

    /**
     * Constructs a new TutorDetailViewModel.
     *
     * @param app the application context
     */
    public TutorDetailViewModel(@NonNull Application app) {
        super(app);
        tutorRepository = new TutorRepository();
        reviewRepository = new ReviewRepository();
    }

    /**
     * Returns the tutor profile data.
     *
     * @return LiveData containing the TutorProfile object
     */
    public LiveData<TutorProfile> getTutor() {
        return tutorLiveData;
    }

    /**
     * Returns the reviews for the tutor.
     *
     * @return LiveData containing a list of Review objects
     */
    public LiveData<List<Review>> getReviews() {
        return reviewsLiveData;
    }

    /**
     * Returns the loading state.
     *
     * @return LiveData containing true if data is being loaded
     */
    public LiveData<Boolean> isLoading() {
        return isLoadingLiveData;
    }

    /**
     * Returns the latest error message.
     *
     * @return LiveData containing the error message string
     */
    public LiveData<String> getError() {
        return errorLiveData;
    }

    /**
     * Loads the tutor profile for the given tutor ID.
     *
     * @param tutorId the tutor user ID
     */
    public void loadTutor(String tutorId) {
        isLoadingLiveData.setValue(true);
        errorLiveData.setValue(null);

        tutorRepository.getTutorProfile(tutorId,
                tutor -> {
                    tutorLiveData.postValue(tutor);
                    isLoadingLiveData.postValue(false);
                },
                error -> {
                    isLoadingLiveData.postValue(false);
                    errorLiveData.postValue("Failed to load tutor profile.");
                });
    }

    /**
     * Loads reviews for the given tutor ID.
     *
     * @param tutorId the tutor user ID
     */
    public void loadReviews(String tutorId) {
        reviewRepository.getReviewsForTutor(tutorId,
                reviews -> {
                    if (reviews != null) {
                        reviews.sort((a, b) ->
                                b.getCreatedAt().compareTo(a.getCreatedAt()));
                    }
                    reviewsLiveData.postValue(reviews);
                },
                error -> errorLiveData.postValue("Failed to load reviews."));
    }
}
