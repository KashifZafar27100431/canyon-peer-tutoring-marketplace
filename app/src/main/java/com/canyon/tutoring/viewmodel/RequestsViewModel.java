/*
 * RequestsViewModel.java
 *
 * Purpose: Manages tutor session requests with accept/decline actions
 * Layer:   ViewModel
 * Pattern: MVVM
 *
 * User Stories: US-17, US-18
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
import com.canyon.tutoring.repository.SessionRepository;
import com.canyon.tutoring.repository.TutorRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * ViewModel for the tutor requests screen, providing pending
 * session requests and accept/decline actions.
 */
public class RequestsViewModel extends AndroidViewModel {

    /**
     * Stores the sessionRepository instance.
     */
    private final SessionRepository sessionRepository;
    /**
     * Stores the tutorRepository instance.
     */
    private final TutorRepository tutorRepository;

    /**
     * Stores the requestsLiveData instance.
     */
    private final MutableLiveData<List<Session>> requestsLiveData = new MutableLiveData<>();
    /**
     * Stores the isLoadingLiveData instance.
     */
    private final MutableLiveData<Boolean> isLoadingLiveData = new MutableLiveData<>(false);
    /**
     * Stores the errorLiveData instance.
     */
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();

    /**
     * Holds the currentTutorId value.
     */
    private String currentTutorId;

    /**
     * Constructs a new RequestsViewModel.
     *
     * @param app the application context
     */
    public RequestsViewModel(@NonNull Application app) {
        super(app);
        sessionRepository = new SessionRepository();
        tutorRepository = new TutorRepository();
    }

    /**
     * Returns the list of session requests.
     *
     * @return LiveData containing a list of Session objects
     */
    public LiveData<List<Session>> getRequests() {
        return requestsLiveData;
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
     * Loads session requests for the tutor identified by their Firebase Auth UID.
     * Looks up the tutorProfile document by userId first, then fetches sessions
     * using the tutorId stored in that profile. This correctly handles the case
     * where the Firestore tutorProfile document ID differs from the Auth UID.
     *
     * @param userId the Firebase Auth UID of the currently signed-in tutor
     */
    public void loadRequests(String userId) {
        isLoadingLiveData.setValue(true);
        errorLiveData.setValue(null);

        tutorRepository.getTutorProfileByUserId(userId,
                profile -> {
                    String tutorId = profile.getTutorId();
                    if (tutorId == null || tutorId.isEmpty()) {
                        tutorId = userId;
                    }
                    this.currentTutorId = tutorId;
                    final String resolvedTutorId = tutorId;
                    sessionRepository.getSessionsForTutor(resolvedTutorId,
                            sessions -> {
                                List<Session> all = sessions != null
                                        ? new ArrayList<>(sessions) : new ArrayList<>();
                                all.sort((a, b) -> {
                                    if (a.getScheduledAt() == null) return 1;
                                    if (b.getScheduledAt() == null) return -1;
                                    return a.getScheduledAt().compareTo(b.getScheduledAt());
                                });
                                requestsLiveData.postValue(all);
                                isLoadingLiveData.postValue(false);
                            },
                            error -> {
                                isLoadingLiveData.postValue(false);
                                errorLiveData.postValue("Failed to load requests.");
                            });
                },
                error -> {
                    // Fallback: try directly with the userId as tutorId
                    this.currentTutorId = userId;
                    sessionRepository.getSessionsForTutor(userId,
                            sessions -> {
                                List<Session> all = sessions != null
                                        ? new ArrayList<>(sessions) : new ArrayList<>();
                                all.sort((a, b) -> {
                                    if (a.getScheduledAt() == null) return 1;
                                    if (b.getScheduledAt() == null) return -1;
                                    return a.getScheduledAt().compareTo(b.getScheduledAt());
                                });
                                requestsLiveData.postValue(all);
                                isLoadingLiveData.postValue(false);
                            },
                            err -> {
                                isLoadingLiveData.postValue(false);
                                errorLiveData.postValue("Failed to load requests.");
                            });
                });
    }

    /**
     * Accepts a session request by updating its status to confirmed.
     *
     * @param sessionId the session document ID
     */
    public void acceptRequest(String sessionId) {
        isLoadingLiveData.setValue(true);
        errorLiveData.setValue(null);

        sessionRepository.updateStatus(sessionId, "confirmed",
                aVoid -> {
                    if (currentTutorId != null) {
                        reloadForTutorId(currentTutorId);
                    } else {
                        isLoadingLiveData.postValue(false);
                    }
                },
                error -> {
                    isLoadingLiveData.postValue(false);
                    errorLiveData.postValue("Failed to accept request.");
                });
    }

    /**
     * Declines a session request by updating its status to cancelled.
     *
     * @param sessionId the session document ID
     */
    public void declineRequest(String sessionId) {
        isLoadingLiveData.setValue(true);
        errorLiveData.setValue(null);

        sessionRepository.updateStatus(sessionId, "cancelled",
                aVoid -> {
                    if (currentTutorId != null) {
                        reloadForTutorId(currentTutorId);
                    } else {
                        isLoadingLiveData.postValue(false);
                    }
                },
                error -> {
                    isLoadingLiveData.postValue(false);
                    errorLiveData.postValue("Failed to decline request.");
                });
    }

    /**
     * Reloads sessions directly for a known resolved tutorId (not a userId lookup).
     * Used after accept/decline when currentTutorId is already the resolved tutorId.
     *
     * @param tutorId the tutorProfile document ID
     */
    private void reloadForTutorId(final String tutorId) {
        sessionRepository.getSessionsForTutor(tutorId,
                sessions -> {
                    List<Session> all = sessions != null
                            ? new ArrayList<>(sessions) : new ArrayList<>();
                    all.sort((a, b) -> {
                        if (a.getScheduledAt() == null) return 1;
                        if (b.getScheduledAt() == null) return -1;
                        return a.getScheduledAt().compareTo(b.getScheduledAt());
                    });
                    requestsLiveData.postValue(all);
                    isLoadingLiveData.postValue(false);
                },
                error -> {
                    isLoadingLiveData.postValue(false);
                    errorLiveData.postValue("Failed to reload requests.");
                });
    }

}
