/*
 * ParentHomeViewModel.java
 *
 * Purpose: Manages data for the parent home/dashboard screen
 * Layer:   ViewModel
 * Pattern: MVVM
 *
 * User Stories: US-23, US-24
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

import com.canyon.tutoring.model.Session;
import com.canyon.tutoring.model.User;
import com.canyon.tutoring.repository.SessionRepository;
import com.canyon.tutoring.repository.UserRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * ViewModel for the parent home screen, providing linked children
 * data and recent session activity.
 */
public class ParentHomeViewModel extends AndroidViewModel {

    /**
     * Stores the userRepository instance.
     */
    private final UserRepository userRepository;
    /**
     * Stores the sessionRepository instance.
     */
    private final SessionRepository sessionRepository;

    /**
     * Stores the childrenLiveData instance.
     */
    private final MutableLiveData<List<Map<String, Object>>> childrenLiveData = new MutableLiveData<>();
    /**
     * Stores the recentActivityLiveData instance.
     */
    private final MutableLiveData<List<Session>> recentActivityLiveData = new MutableLiveData<>();
    /**
     * Stores the isLoadingLiveData instance.
     */
    private final MutableLiveData<Boolean> isLoadingLiveData = new MutableLiveData<>(false);
    /**
     * Stores the errorLiveData instance.
     */
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();

    /**
     * Constructs a new ParentHomeViewModel.
     *
     * @param app the application context
     */
    public ParentHomeViewModel(@NonNull Application app) {
        super(app);
        userRepository = new UserRepository();
        sessionRepository = new SessionRepository();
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
     * Returns recent session activity across all linked children.
     *
     * @return LiveData containing a list of recent Session objects
     */
    public LiveData<List<Session>> getRecentActivity() {
        return recentActivityLiveData;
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
     * Loads all home screen data for the given parent user ID.
     * Fetches linked children from the users/{parentId}/children subcollection
     * and recent session activity.
     *
     * @param userId the parent user ID
     */
    public void loadHomeData(String userId) {
        isLoadingLiveData.setValue(true);
        errorLiveData.setValue(null);

        userRepository.getChildren(userId,
                children -> {
                    childrenLiveData.postValue(children != null
                            ? children : new ArrayList<>());

                    // Load recent sessions for each child
                    if (children != null && !children.isEmpty()) {
                        List<Session> allActivity = new ArrayList<>();
                        final int[] remaining = {children.size()};

                        for (Map<String, Object> child : children) {
                            String childId = resolveChildId(child);
                            if (!childId.isEmpty()) {
                                sessionRepository.getSessionsByStudent(childId,
                                        sessions -> {
                                            if (sessions != null) {
                                                allActivity.addAll(sessions);
                                            }
                                            remaining[0]--;
                                            if (remaining[0] == 0) {
                                                allActivity.sort((a, b) -> {
                                                    if (b.getScheduledAt() == null) return -1;
                                                    if (a.getScheduledAt() == null) return 1;
                                                    return b.getScheduledAt()
                                                            .compareTo(a.getScheduledAt());
                                                });
                                                recentActivityLiveData.postValue(
                                                        new ArrayList<>(allActivity));
                                                isLoadingLiveData.postValue(false);
                                            }
                                        },
                                        error -> {
                                            remaining[0]--;
                                            if (remaining[0] == 0) {
                                                recentActivityLiveData.postValue(allActivity);
                                                isLoadingLiveData.postValue(false);
                                            }
                                        });
                            } else {
                                remaining[0]--;
                                if (remaining[0] == 0) {
                                    recentActivityLiveData.postValue(allActivity);
                                    isLoadingLiveData.postValue(false);
                                }
                            }
                        }
                    } else {
                        recentActivityLiveData.postValue(new ArrayList<>());
                        isLoadingLiveData.postValue(false);
                    }
                },
                error -> {
                    isLoadingLiveData.postValue(false);
                    errorLiveData.postValue("Failed to load children data.");
                });
    }

    private String resolveChildId(Map<String, Object> child) {
        if (child == null) return "";
        Object childUid = child.get("childUid");
        if (childUid != null && !String.valueOf(childUid).trim().isEmpty()) {
            return String.valueOf(childUid).trim();
        }
        Object uid = child.get("uid");
        return uid != null ? String.valueOf(uid).trim() : "";
    }
}
