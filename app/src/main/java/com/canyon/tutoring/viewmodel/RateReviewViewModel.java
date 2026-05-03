/*
 * RateReviewViewModel.java
 *
 * Purpose: Handles student rating and review submission for completed sessions
 * Layer:   ViewModel
 * Pattern: MVVM
 *
 * User Stories: US-09, US-15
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
import com.canyon.tutoring.repository.SessionRepository;

/**
 * ViewModel for the student Rate &amp; Review screen.
 */
public class RateReviewViewModel extends AndroidViewModel {

    /**
     * Stores the sessionRepository instance.
     */
    private final SessionRepository sessionRepository;
    /**
     * Stores the isLoadingLiveData instance.
     */
    private final MutableLiveData<Boolean> isLoadingLiveData = new MutableLiveData<>(false);
    /**
     * Stores the errorLiveData instance.
     */
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();
    /**
     * Stores the submitSuccessLiveData instance.
     */
    private final MutableLiveData<Boolean> submitSuccessLiveData = new MutableLiveData<>();

    /**
     * Creates a new RateReviewViewModel instance.
     *
     * @param app the application context
     */
    public RateReviewViewModel(@NonNull Application app) {
        super(app);
        sessionRepository = new SessionRepository();
    }

    /**
     * Returns the loading state.
     *
     * @return LiveData indicating whether submit is in progress
     */
    public LiveData<Boolean> isLoading() {
        return isLoadingLiveData;
    }

    /**
     * Returns the latest user-friendly error message.
     *
     * @return LiveData containing error text
     */
    public LiveData<String> getError() {
        return errorLiveData;
    }

    /**
     * Returns whether submission succeeded.
     *
     * @return LiveData containing submission result
     */
    public LiveData<Boolean> getSubmitSuccess() {
        return submitSuccessLiveData;
    }

    /**
     * Submits a review via repository.
     *
     * @param review populated review model
     */
    public void submitReview(@NonNull Review review) {
        isLoadingLiveData.setValue(true);
        errorLiveData.setValue(null);

        sessionRepository.createReview(review,
                aVoid -> {
                    isLoadingLiveData.postValue(false);
                    submitSuccessLiveData.postValue(true);
                },
                error -> {
                    isLoadingLiveData.postValue(false);
                    errorLiveData.postValue("Something went wrong. Please try again.");
                    submitSuccessLiveData.postValue(false);
                });
    }
}
