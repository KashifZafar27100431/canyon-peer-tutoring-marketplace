/*
 * AdminDashboardViewModel.java
 *
 * Purpose: Manages admin dashboard statistics and demo data seeding
 * Layer:   ViewModel
 * Pattern: MVVM
 *
 * User Stories: US-27, US-28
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
import com.canyon.tutoring.repository.UserRepository;
import com.canyon.tutoring.util.DataSeeder;

import java.util.ArrayList;
import java.util.List;

/**
 * ViewModel for the admin dashboard screen, providing platform
 * statistics and demo data seeding functionality.
 */
public class AdminDashboardViewModel extends AndroidViewModel {

    /**
     * Stores the userRepository instance.
     */
    private final UserRepository userRepository;
    /**
     * Stores the sessionRepository instance.
     */
    private final SessionRepository sessionRepository;
    /**
     * Stores the tutorRepository instance.
     */
    private final TutorRepository tutorRepository;

    /**
     * Stores the totalUsersLiveData instance.
     */
    private final MutableLiveData<Integer> totalUsersLiveData = new MutableLiveData<>(0);
    /**
     * Stores the activeSessionsLiveData instance.
     */
    private final MutableLiveData<Integer> activeSessionsLiveData = new MutableLiveData<>(0);
    /**
     * Stores the pendingVerificationsLiveData instance.
     */
    private final MutableLiveData<Integer> pendingVerificationsLiveData = new MutableLiveData<>(0);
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
     * Constructs a new AdminDashboardViewModel.
     *
     * @param app the application context
     */
    public AdminDashboardViewModel(@NonNull Application app) {
        super(app);
        userRepository = new UserRepository();
        sessionRepository = new SessionRepository();
        tutorRepository = new TutorRepository();
    }

    /**
     * Returns the total number of registered users.
     *
     * @return LiveData containing the user count
     */
    public LiveData<Integer> getTotalUsers() {
        return totalUsersLiveData;
    }

    /**
     * Returns the number of active sessions.
     *
     * @return LiveData containing the active session count
     */
    public LiveData<Integer> getActiveSessions() {
        return activeSessionsLiveData;
    }

    /**
     * Returns the number of pending tutor verifications.
     *
     * @return LiveData containing the pending verification count
     */
    public LiveData<Integer> getPendingVerifications() {
        return pendingVerificationsLiveData;
    }

    /**
     * Returns recent platform activity.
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
     * Loads all dashboard statistics including total users,
     * active sessions, and pending verifications.
     */
    public void loadDashboard() {
        isLoadingLiveData.setValue(true);
        errorLiveData.setValue(null);

        // Load total users
        userRepository.getAllUsers(
                users -> {
                    totalUsersLiveData.postValue(users != null ? users.size() : 0);
                },
                error -> errorLiveData.postValue("Failed to load user count."));

        // Load sessions for active count and recent activity
        sessionRepository.getAllSessions(
                sessions -> {
                    int activeCount = 0;
                    List<Session> recent = new ArrayList<>();

                    if (sessions != null) {
                        for (Session session : sessions) {
                            if ("confirmed".equals(session.getStatus())
                                    || "active".equals(session.getStatus())) {
                                activeCount++;
                            }
                        }

                        sessions.sort((a, b) -> {
                            if (b.getScheduledAt() == null) return -1;
                            if (a.getScheduledAt() == null) return 1;
                            return b.getScheduledAt().compareTo(a.getScheduledAt());
                        });

                        int limit = Math.min(sessions.size(), 10);
                        recent = sessions.subList(0, limit);
                    }

                    activeSessionsLiveData.postValue(activeCount);
                    recentActivityLiveData.postValue(recent);
                    isLoadingLiveData.postValue(false);
                },
                error -> {
                    isLoadingLiveData.postValue(false);
                    errorLiveData.postValue("Failed to load session data.");
                });

        // Load pending verifications
        tutorRepository.getUnverifiedTutors(
                tutors -> pendingVerificationsLiveData.postValue(
                        tutors != null ? tutors.size() : 0),
                error -> errorLiveData.postValue("Failed to load verification count."));
    }

    /**
     * Seeds demo data into Firestore using the DataSeeder utility.
     *
     * @param listener callback for seed completion
     */
    public void seedDemoData(DataSeeder.OnCompleteListener listener) {
        isLoadingLiveData.setValue(true);
        errorLiveData.setValue(null);

        DataSeeder.seedAll((success, message) -> {
            isLoadingLiveData.postValue(false);
            if (listener != null) {
                listener.onComplete(success, message);
            }
            if (!success) {
                errorLiveData.postValue("Failed to seed demo data.");
            }
        });
    }
}
