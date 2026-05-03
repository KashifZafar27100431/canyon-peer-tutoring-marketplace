/*
 * AdminVerificationViewModel.java
 *
 * Purpose: Manages tutor verification queue for admin review
 * Layer:   ViewModel
 * Pattern: MVVM
 *
 * User Stories: US-31, US-32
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

import com.canyon.tutoring.model.TutorProfile;
import com.canyon.tutoring.repository.TutorRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * ViewModel for the admin tutor verification screen, providing
 * unverified tutors and verify/reject actions.
 */
public class AdminVerificationViewModel extends AndroidViewModel {

    /**
     * Stores the tutorRepository instance.
     */
    private final TutorRepository tutorRepository;

    private final MutableLiveData<List<TutorProfile>> unverifiedTutorsLiveData =
            new MutableLiveData<>();
    /**
     * Stores the isLoadingLiveData instance.
     */
    private final MutableLiveData<Boolean> isLoadingLiveData = new MutableLiveData<>(false);
    /**
     * Stores the errorLiveData instance.
     */
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();

    /**
     * Constructs a new AdminVerificationViewModel.
     *
     * @param app the application context
     */
    public AdminVerificationViewModel(@NonNull Application app) {
        super(app);
        tutorRepository = new TutorRepository();
    }

    /**
     * Returns the list of unverified tutor profiles.
     *
     * @return LiveData containing a list of unverified TutorProfile objects
     */
    public LiveData<List<TutorProfile>> getUnverifiedTutors() {
        return unverifiedTutorsLiveData;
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
     * Loads all unverified tutor profiles from the repository.
     */
    public void loadUnverifiedTutors() {
        isLoadingLiveData.setValue(true);
        errorLiveData.setValue(null);

        tutorRepository.getUnverifiedTutors(
                tutors -> {
                    unverifiedTutorsLiveData.postValue(
                            tutors != null ? tutors : new ArrayList<>());
                    isLoadingLiveData.postValue(false);
                },
                error -> {
                    isLoadingLiveData.postValue(false);
                    errorLiveData.postValue("Failed to load unverified tutors.");
                });
    }

    /**
     * Verifies a tutor by updating their verified status to true.
     *
     * @param tutorId the tutor user ID to verify
     */
    public void verifyTutor(String tutorId) {
        isLoadingLiveData.setValue(true);
        errorLiveData.setValue(null);

        tutorRepository.updateVerificationStatus(tutorId, true,
                aVoid -> loadUnverifiedTutors(),
                error -> {
                    isLoadingLiveData.postValue(false);
                    errorLiveData.postValue("Failed to verify tutor.");
                });
    }

    /**
     * Rejects a tutor verification request by keeping their status as unverified.
     *
     * @param tutorId the tutor user ID to reject
     */
    public void rejectTutor(String tutorId) {
        isLoadingLiveData.setValue(true);
        errorLiveData.setValue(null);

        tutorRepository.updateVerificationStatus(tutorId, false,
                aVoid -> loadUnverifiedTutors(),
                error -> {
                    isLoadingLiveData.postValue(false);
                    errorLiveData.postValue("Failed to reject tutor.");
                });
    }
}
