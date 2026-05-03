/*
 * ParentViewModel.java
 *
 * Purpose: Manages parent's linked children list and child management
 * Layer:   ViewModel
 * Pattern: MVVM
 *
 * User Stories: US-25, US-26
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

import com.canyon.tutoring.repository.UserRepository;
import com.canyon.tutoring.util.SingleLiveEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * ViewModel for the parent children management screen, providing
 * linked children data and add child functionality.
 */
public class ParentViewModel extends AndroidViewModel {

    /**
     * Stores the userRepository instance.
     */
    private final UserRepository userRepository;

    private final MutableLiveData<List<Map<String, Object>>> childrenLiveData =
            new MutableLiveData<>();
    /**
     * Stores the isLoadingLiveData instance.
     */
    private final MutableLiveData<Boolean> isLoadingLiveData = new MutableLiveData<>(false);
    /**
     * Stores the errorLiveData instance.
     */
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();
    private final SingleLiveEvent<String> actionLiveData = new SingleLiveEvent<>();

    /**
     * Constructs a new ParentViewModel.
     *
     * @param app the application context
     */
    public ParentViewModel(@NonNull Application app) {
        super(app);
        userRepository = new UserRepository();
    }

    /**
     * Returns the list of linked children.
     *
     * @return LiveData containing a list of child data maps
     */
    public LiveData<List<Map<String, Object>>> getChildren() {
        return childrenLiveData;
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
     * Returns one-shot action messages.
     */
    public LiveData<String> getAction() {
        return actionLiveData;
    }

    /**
     * Loads all linked children for the given parent ID from the
     * users/{parentId}/children Firestore subcollection.
     *
     * @param parentId the parent user ID
     */
    public void loadChildren(String parentId) {
        isLoadingLiveData.setValue(true);
        errorLiveData.setValue(null);

        userRepository.getChildren(parentId,
                children -> {
                    childrenLiveData.postValue(children != null
                            ? children : new ArrayList<>());
                    isLoadingLiveData.postValue(false);
                },
                error -> {
                    isLoadingLiveData.postValue(false);
                    errorLiveData.postValue("Failed to load children.");
                });
    }

    /**
     * Adds a child to the parent's linked children subcollection.
     *
     * @param parentId the parent user ID
     * @param child    a map containing the child data (uid, firstName, lastName, email)
     */
    public void addChild(String parentId, Map<String, Object> child) {
        isLoadingLiveData.setValue(true);
        errorLiveData.setValue(null);
        String email = child != null ? (String) child.get("email") : null;
        userRepository.createParentLinkRequest(parentId, email,
                aVoid -> {
                    isLoadingLiveData.postValue(false);
                    actionLiveData.postValue("Parent link request sent for student approval.");
                    loadChildren(parentId);
                },
                err -> {
                    isLoadingLiveData.postValue(false);
                    errorLiveData.postValue(err != null ? err : "Failed to send parent link request.");
                });
    }
}
