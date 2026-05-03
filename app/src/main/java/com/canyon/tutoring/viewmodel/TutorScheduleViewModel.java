/*
 * TutorScheduleViewModel.java
 *
 * Purpose: Manages tutor weekly schedule and availability
 * Layer:   ViewModel
 * Pattern: MVVM
 *
 * User Stories: US-19, US-20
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

import com.canyon.tutoring.R;
import com.canyon.tutoring.model.Session;
import com.canyon.tutoring.repository.SessionRepository;
import com.canyon.tutoring.repository.TutorRepository;
import com.canyon.tutoring.util.SessionReminderScheduler;
import com.canyon.tutoring.util.SingleLiveEvent;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Map;

/**
 * ViewModel for the tutor schedule screen, providing weekly session
 * data and availability management.
 */
public class TutorScheduleViewModel extends AndroidViewModel {

    /**
     * Stores the sessionRepository instance.
     */
    private final SessionRepository sessionRepository;
    /**
     * Stores the tutorRepository instance.
     */
    private final TutorRepository tutorRepository;

    /**
     * Stores the scheduleLiveData instance.
     */
    private final MutableLiveData<List<Session>> scheduleLiveData = new MutableLiveData<>();
    /**
     * Stores the currentWeekStartLiveData instance.
     */
    private final MutableLiveData<Calendar> currentWeekStartLiveData = new MutableLiveData<>();
    /**
     * Stores the isLoadingLiveData instance.
     */
    private final MutableLiveData<Boolean> isLoadingLiveData = new MutableLiveData<>(false);
    /**
     * Stores the errorLiveData instance.
     */
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();
    /**
     * Stores the actionResultLiveData instance.
     */
    private final SingleLiveEvent<String> actionResultLiveData = new SingleLiveEvent<>();

    /**
     * Holds the currentTutorId value.
     */
    private String currentTutorId;

    /**
     * Constructs a new TutorScheduleViewModel.
     *
     * @param app the application context
     */
    public TutorScheduleViewModel(@NonNull Application app) {
        super(app);
        sessionRepository = new SessionRepository();
        tutorRepository = new TutorRepository();

        // Initialize to the start of the current week
        Calendar weekStart = Calendar.getInstance();
        weekStart.set(Calendar.DAY_OF_WEEK, weekStart.getFirstDayOfWeek());
        weekStart.set(Calendar.HOUR_OF_DAY, 0);
        weekStart.set(Calendar.MINUTE, 0);
        weekStart.set(Calendar.SECOND, 0);
        weekStart.set(Calendar.MILLISECOND, 0);
        currentWeekStartLiveData.setValue(weekStart);
    }

    /**
     * Returns the scheduled sessions for the current week.
     *
     * @return LiveData containing a list of Session objects
     */
    public LiveData<List<Session>> getSchedule() {
        return scheduleLiveData;
    }

    /**
     * Returns the start date of the currently displayed week.
     *
     * @return LiveData containing the Calendar representing the week start
     */
    public LiveData<Calendar> getCurrentWeekStart() {
        return currentWeekStartLiveData;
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
     * Returns single-fire action result messages (e.g., session marked complete).
     *
     * @return SingleLiveEvent containing a result message
     */
    public LiveData<String> getActionResult() {
        return actionResultLiveData;
    }

    /**
     * Loads the schedule for the given tutor, filtered to the current week.
     *
     * @param tutorId the tutor user ID
     */
    public void loadSchedule(String tutorId) {
        currentTutorId = tutorId;
        isLoadingLiveData.setValue(true);
        errorLiveData.setValue(null);

        sessionRepository.getSessionsByTutor(tutorId,
                sessions -> {
                    Calendar weekStart = currentWeekStartLiveData.getValue();
                    if (weekStart == null) {
                        scheduleLiveData.postValue(new ArrayList<>());
                        isLoadingLiveData.postValue(false);
                        return;
                    }

                    Calendar weekEnd = (Calendar) weekStart.clone();
                    weekEnd.add(Calendar.DAY_OF_WEEK, 7);

                    List<Session> weekSessions = new ArrayList<>();
                    if (sessions != null) {
                        for (Session session : sessions) {
                            if (session.getScheduledAt() != null
                                    && !"cancelled".equals(session.getStatus())
                                    && !session.getScheduledAt().toDate().before(weekStart.getTime())
                                    && session.getScheduledAt().toDate().before(weekEnd.getTime())) {
                                weekSessions.add(session);
                            }
                        }
                        weekSessions.sort((a, b) ->
                                a.getScheduledAt().compareTo(b.getScheduledAt()));
                    }

                    scheduleLiveData.postValue(weekSessions);
                    isLoadingLiveData.postValue(false);
                },
                error -> {
                    isLoadingLiveData.postValue(false);
                    errorLiveData.postValue(getApplication().getString(
                            R.string.error_load_schedule_failed));
                });
    }

    /**
     * Advances the schedule view to the next week.
     */
    public void nextWeek() {
        Calendar current = currentWeekStartLiveData.getValue();
        if (current != null) {
            Calendar next = (Calendar) current.clone();
            next.add(Calendar.WEEK_OF_YEAR, 1);
            currentWeekStartLiveData.setValue(next);
        }
    }

    /**
     * Moves the schedule view to the previous week.
     */
    public void previousWeek() {
        Calendar current = currentWeekStartLiveData.getValue();
        if (current != null) {
            Calendar prev = (Calendar) current.clone();
            prev.add(Calendar.WEEK_OF_YEAR, -1);
            currentWeekStartLiveData.setValue(prev);
        }
    }

    /**
     * Marks a session as completed and refreshes the schedule.
     *
     * @param sessionId the session document ID to mark completed
     */
    public void completeSession(String sessionId) {
        sessionRepository.completeSession(sessionId,
                aVoid -> {
                    SessionReminderScheduler.cancel(getApplication(), sessionId);
                    actionResultLiveData.postValue(getApplication().getString(
                            R.string.session_marked_complete_success));
                    if (currentTutorId != null) {
                        loadSchedule(currentTutorId);
                    }
                },
                error -> errorLiveData.postValue(error));
    }

    /**
     * Saves the tutor's availability settings.
     *
     * @param tutorId      the tutor user ID
     * @param availability a map of day-to-time-slot availability data
     */
    public void saveAvailability(String tutorId, Map<String, Object> availability) {
        isLoadingLiveData.setValue(true);
        errorLiveData.setValue(null);

        tutorRepository.updateAvailability(tutorId, availability,
                aVoid -> isLoadingLiveData.postValue(false),
                error -> {
                    isLoadingLiveData.postValue(false);
                    errorLiveData.postValue(getApplication().getString(
                            R.string.error_save_availability_failed));
                });
    }
}
