/*
 * StudentHomeViewModel.java
 *
 * Purpose: Manages data for the student home/dashboard screen
 * Layer:   ViewModel
 * Pattern: MVVM
 *
 * User Stories: US-04, US-05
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
import com.canyon.tutoring.model.TutorProfile;
import com.canyon.tutoring.model.User;
import com.canyon.tutoring.repository.AdvisorRepository;
import com.canyon.tutoring.repository.SessionRepository;
import com.canyon.tutoring.repository.TutorRepository;
import com.canyon.tutoring.repository.UserRepository;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ViewModel for the student home screen, providing user data,
 * upcoming sessions, and recommended tutors.
 */
public class StudentHomeViewModel extends AndroidViewModel {

    /**
     * Stores the userRepository instance.
     */
    private final UserRepository userRepository;
    /**
     * Stores the tutorRepository instance.
     */
    private final TutorRepository tutorRepository;
    /**
     * Stores the sessionRepository instance.
     */
    private final SessionRepository sessionRepository;
    private final AdvisorRepository advisorRepository;

    /**
     * Stores the userLiveData instance.
     */
    private final MutableLiveData<User> userLiveData = new MutableLiveData<>();
    /**
     * Stores the upcomingSessionsLiveData instance.
     */
    private final MutableLiveData<List<Session>> upcomingSessionsLiveData = new MutableLiveData<>();
    /**
     * Stores the recommendedTutorsLiveData instance.
     */
    private final MutableLiveData<List<TutorProfile>> recommendedTutorsLiveData = new MutableLiveData<>();
    /**
     * Stores the isLoadingLiveData instance.
     */
    private final MutableLiveData<Boolean> isLoadingLiveData = new MutableLiveData<>(false);
    /**
     * Stores the errorLiveData instance.
     */
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();

    /**
     * Constructs a new StudentHomeViewModel.
     *
     * @param app the application context
     */
    public StudentHomeViewModel(@NonNull Application app) {
        super(app);
        userRepository = new UserRepository();
        tutorRepository = new TutorRepository();
        sessionRepository = new SessionRepository();
        advisorRepository = new AdvisorRepository();
    }

    /**
     * Returns the current user data.
     *
     * @return LiveData containing the User object
     */
    public LiveData<User> getUser() {
        return userLiveData;
    }

    /**
     * Returns upcoming sessions for the student.
     *
     * @return LiveData containing a list of upcoming Session objects
     */
    public LiveData<List<Session>> getUpcomingSessions() {
        return upcomingSessionsLiveData;
    }

    /**
     * Returns recommended tutors for the student.
     *
     * @return LiveData containing a list of TutorProfile objects
     */
    public LiveData<List<TutorProfile>> getRecommendedTutors() {
        return recommendedTutorsLiveData;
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
     * Loads all home screen data for the given student user ID.
     * Fetches user profile, upcoming sessions, and recommended tutors in parallel.
     *
     * @param userId the student user ID
     */
    public void loadHomeData(String userId) {
        isLoadingLiveData.setValue(true);
        errorLiveData.setValue(null);

        // Fetch user profile
        userRepository.getUser(userId,
                user -> userLiveData.postValue(user),
                error -> errorLiveData.postValue("Failed to load profile."));

        // Fetch upcoming sessions (confirmed or pending, in the future)
        sessionRepository.getSessionsByStudent(userId,
                sessions -> {
                    Date now = new Date();
                    List<Session> upcoming = new ArrayList<>();
                    if (sessions != null) {
                        for (Session session : sessions) {
                            if (session.getScheduledAt() != null
                                    && session.getScheduledAt().toDate().after(now)
                                    && ("confirmed".equals(session.getStatus())
                                    || "pending".equals(session.getStatus()))) {
                                upcoming.add(session);
                            }
                        }
                        upcoming.sort((a, b) ->
                                a.getScheduledAt().compareTo(b.getScheduledAt()));
                    }
                    upcomingSessionsLiveData.postValue(upcoming);
                    isLoadingLiveData.postValue(false);
                },
                error -> {
                    isLoadingLiveData.postValue(false);
                    errorLiveData.postValue("Failed to load sessions.");
                });

        // Fetch advisor recommendations only.
        advisorRepository.getRecommendedTutorIdsForStudent(userId,
                advisorTutorIds -> tutorRepository.getAllTutors(
                        tutors -> recommendedTutorsLiveData.postValue(
                                buildAdvisorRecommendations(advisorTutorIds, tutors)),
                        error -> errorLiveData.postValue("Failed to load recommended tutors.")),
                error -> {
                    recommendedTutorsLiveData.postValue(new ArrayList<>());
                    errorLiveData.postValue("Failed to load recommended tutors.");
                });
    }

    private List<TutorProfile> buildAdvisorRecommendations(List<String> advisorTutorIds,
                                                           List<TutorProfile> tutors) {
        if (tutors == null || tutors.isEmpty()) {
            return new ArrayList<>();
        }

        Map<String, TutorProfile> byTutorId = new HashMap<>();
        for (TutorProfile tutor : tutors) {
            if (tutor == null) continue;
            if (tutor.getTutorId() != null && !tutor.getTutorId().trim().isEmpty()) {
                byTutorId.put(tutor.getTutorId(), tutor);
            }
            if (tutor.getUserId() != null && !tutor.getUserId().trim().isEmpty()) {
                byTutorId.putIfAbsent(tutor.getUserId(), tutor);
            }
        }

        List<TutorProfile> advisorOnly = new ArrayList<>();
        if (advisorTutorIds != null) {
            for (String tutorId : advisorTutorIds) {
                TutorProfile tutor = byTutorId.get(tutorId);
                if (tutor != null && !advisorOnly.contains(tutor)) {
                    advisorOnly.add(tutor);
                }
            }
        }

        int limit = Math.min(advisorOnly.size(), 5);
        return new ArrayList<>(advisorOnly.subList(0, limit));
    }
}
