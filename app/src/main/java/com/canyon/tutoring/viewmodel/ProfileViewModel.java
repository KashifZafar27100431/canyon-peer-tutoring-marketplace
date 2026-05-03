/*
 * ProfileViewModel.java
 *
 * Purpose: Manages user profile viewing, editing, and sign-out
 * Layer:   ViewModel
 * Pattern: MVVM
 *
 * User Stories: US-37, US-38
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

import com.canyon.tutoring.model.User;
import com.canyon.tutoring.repository.TutorRepository;
import com.canyon.tutoring.repository.UserRepository;
import com.canyon.tutoring.util.SingleLiveEvent;

import com.google.firebase.auth.FirebaseAuth;

import java.util.List;

/**
 * ViewModel for the profile screen, providing user data loading,
 * profile saving, and sign-out functionality.
 */
public class ProfileViewModel extends AndroidViewModel {

    /**
     * Stores the userRepository instance.
     */
    private final UserRepository userRepository;
    /**
     * Stores the tutorRepository instance.
     */
    private final TutorRepository tutorRepository;
    /**
     * Stores the firebaseAuth instance.
     */
    private final FirebaseAuth firebaseAuth;

    /**
     * Stores the userLiveData instance.
     */
    private final MutableLiveData<User> userLiveData = new MutableLiveData<>();
    /**
     * Stores the saveResultLiveData instance.
     */
    private final SingleLiveEvent<Boolean> saveResultLiveData = new SingleLiveEvent<>();
    /**
     * Stores the saveResultEventLiveData instance.
     */
    private final SingleLiveEvent<String> saveResultEventLiveData = new SingleLiveEvent<>();
    /**
     * Stores the signOutResultLiveData instance.
     */
    private final SingleLiveEvent<Boolean> signOutResultLiveData = new SingleLiveEvent<>();
    /**
     * Stores the isLoadingLiveData instance.
     */
    private final MutableLiveData<Boolean> isLoadingLiveData = new MutableLiveData<>(false);
    /**
     * Stores the errorLiveData instance.
     */
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();
    /**
     * Stores the subjectsSavedLiveData instance.
     */
    private final MutableLiveData<Boolean> subjectsSavedLiveData = new MutableLiveData<>();

    /**
     * Constructs a new ProfileViewModel.
     *
     * @param app the application context
     */
    public ProfileViewModel(@NonNull Application app) {
        super(app);
        userRepository = new UserRepository();
        tutorRepository = new TutorRepository();
        firebaseAuth = FirebaseAuth.getInstance();
    }

    /**
     * Returns the user profile data.
     *
     * @return LiveData containing the User object
     */
    public LiveData<User> getUser() {
        return userLiveData;
    }

    /**
     * Returns the save operation result.
     *
     * @return LiveData containing true if save was successful
     */
    public LiveData<Boolean> getSaveResult() {
        return saveResultLiveData;
    }

    /**
     * Returns one-shot save result payload (success/error message).
     */
    public LiveData<String> getSaveResultEvent() {
        return saveResultEventLiveData;
    }

    /**
     * Returns sign-out completion event.
     *
     * @return SingleLiveEvent containing true when sign-out is done
     */
    public LiveData<Boolean> getSignOutResult() {
        return signOutResultLiveData;
    }

    /**
     * Returns the loading state.
     *
     * @return LiveData containing true if a request is in progress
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
     * Returns the subjects saved state.
     *
     * @return LiveData containing true if subjects were saved successfully
     */
    public LiveData<Boolean> getSubjectsSaved() {
        return subjectsSavedLiveData;
    }

    /**
     * Loads the user profile for the given user ID.
     *
     * @param userId the user ID
     */
    public void loadProfile(String userId) {
        isLoadingLiveData.setValue(true);
        errorLiveData.setValue(null);

        userRepository.getUserById(userId,
                user -> {
                    userLiveData.postValue(user);
                    isLoadingLiveData.postValue(false);
                },
                error -> {
                    isLoadingLiveData.postValue(false);
                    errorLiveData.postValue(error);
                });
    }

    /**
     * Saves updated user profile data to Firestore.
     * For tutor accounts, also syncs firstName, lastName, and displayName
     * to the tutorProfiles/{uid} document so the Find Tutor screen stays current.
     *
     * @param user the User object with updated fields
     */
    public void saveProfile(User user) {
        if (user == null || user.getUid() == null || user.getUid().trim().isEmpty()) {
            saveResultLiveData.setValue(false);
            saveResultEventLiveData.setValue("error:invalid_user");
            errorLiveData.setValue("An unexpected error occurred.");
            return;
        }

        isLoadingLiveData.setValue(true);
        errorLiveData.setValue(null);

        userRepository.updateUser(user,
                aVoid -> {
                    userLiveData.postValue(user);
                    isLoadingLiveData.postValue(false);
                    if ("tutor".equals(user.getPrimaryRole()) && user.getUid() != null) {
                        tutorRepository.updateTutorProfileBasicInfo(
                                user.getUid(),
                                user.getFirstName() != null ? user.getFirstName() : "",
                                user.getLastName() != null ? user.getLastName() : "",
                                ignored -> {
                                    saveResultLiveData.postValue(true);
                                    saveResultEventLiveData.postValue("success");
                                },
                                err -> {
                                    saveResultLiveData.postValue(false);
                                    saveResultEventLiveData.postValue("error:" + err);
                                    errorLiveData.postValue(err);
                                });
                    } else {
                        saveResultLiveData.postValue(true);
                        saveResultEventLiveData.postValue("success");
                    }
                },
                error -> {
                    isLoadingLiveData.postValue(false);
                    saveResultLiveData.postValue(false);
                    saveResultEventLiveData.postValue("error:" + error);
                    errorLiveData.postValue(error);
                });
    }

    /**
     * Saves tutor subjects to tutorProfiles/{uid}.
     *
     * @param uid tutor uid
     * @param subjects selected subjects
     */
    public void updateTutorSubjects(String uid, List<String> subjects) {
        isLoadingLiveData.setValue(true);
        tutorRepository.updateTutorSubjects(uid, subjects,
                result -> {
                    isLoadingLiveData.postValue(false);
                    subjectsSavedLiveData.postValue(true);
                },
                error -> {
                    isLoadingLiveData.postValue(false);
                    errorLiveData.postValue(error);
                    subjectsSavedLiveData.postValue(false);
                });
    }

    /**
     * Signs out the current user from Firebase Authentication.
     */
    public void signOut() {
        firebaseAuth.signOut();
        userLiveData.setValue(null);
        subjectsSavedLiveData.setValue(false);
        errorLiveData.setValue(null);
        signOutResultLiveData.setValue(true);
    }
}
