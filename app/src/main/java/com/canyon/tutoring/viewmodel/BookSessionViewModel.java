/*
 * BookSessionViewModel.java
 *
 * Purpose: Manages the multi-step session booking flow
 * Layer:   ViewModel
 * Pattern: MVVM
 *
 * User Stories: US-09, US-10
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
import com.canyon.tutoring.repository.SessionRepository;
import com.canyon.tutoring.repository.TutorRepository;
import com.canyon.tutoring.repository.UserRepository;
import com.canyon.tutoring.util.SingleLiveEvent;
import com.canyon.tutoring.util.TutorAvailabilityPlanner;

import com.google.firebase.Timestamp;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * ViewModel for the book session screen, managing the multi-step
 * booking flow including date, time, subject, and duration selection.
 */
public class BookSessionViewModel extends AndroidViewModel {

    /**
     * Stores the sessionRepository instance.
     */
    private final SessionRepository sessionRepository;
    /**
     * Stores the tutorRepository instance.
     */
    private final TutorRepository tutorRepository;
    /**
     * Stores the userRepository instance.
     */
    private final UserRepository userRepository;

    /**
     * Stores the currentStepLiveData instance.
     */
    private final MutableLiveData<Integer> currentStepLiveData = new MutableLiveData<>(0);
    /**
     * Stores the selectedDateLiveData instance.
     */
    private final MutableLiveData<Calendar> selectedDateLiveData = new MutableLiveData<>();
    /**
     * Stores the selectedTimeLiveData instance.
     */
    private final MutableLiveData<String> selectedTimeLiveData = new MutableLiveData<>();
    /**
     * Stores currently bookable time slots for the selected date and duration.
     */
    private final MutableLiveData<List<String>> availableTimeSlotsLiveData =
            new MutableLiveData<>(new ArrayList<>());
    /**
     * Stores the selectedSubjectLiveData instance.
     */
    private final MutableLiveData<String> selectedSubjectLiveData = new MutableLiveData<>();
    /**
     * Stores the selectedDurationLiveData instance.
     */
    private final MutableLiveData<Integer> selectedDurationLiveData = new MutableLiveData<>(60);
    /**
     * Stores the tutorLiveData instance.
     */
    private final MutableLiveData<TutorProfile> tutorLiveData = new MutableLiveData<>();
    /**
     * Stores the bookingResultLiveData instance.
     */
    private final SingleLiveEvent<Boolean> bookingResultLiveData = new SingleLiveEvent<>();
    /**
     * Stores the bookingResultEventLiveData instance.
     */
    private final SingleLiveEvent<String> bookingResultEventLiveData = new SingleLiveEvent<>();
    /**
     * Stores the isLoadingLiveData instance.
     */
    private final MutableLiveData<Boolean> isLoadingLiveData = new MutableLiveData<>(false);
    /**
     * Stores the errorLiveData instance.
     */
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();
    /**
     * Holds the notesValue value.
     */
    private String notesValue = "";
    /**
     * Holds the resolvedStudentName value.
     */
    private String resolvedStudentName = "";

    /**
     * Constructs a new BookSessionViewModel.
     *
     * @param app the application context
     */
    public BookSessionViewModel(@NonNull Application app) {
        super(app);
        sessionRepository = new SessionRepository();
        tutorRepository = new TutorRepository();
        userRepository = new UserRepository();
    }

    /**
     * Pre-loads the student's display name from Firestore so it is available
     * when {@link #confirmBooking} is called. Falls back to the Firebase Auth
     * display name if the Firestore fetch fails.
     *
     * @param studentId       the student's Firebase UID
     * @param authDisplayName the name from {@code FirebaseUser.getDisplayName()}, may be null
     */
    public void loadStudentInfo(String studentId, String authDisplayName) {
        userRepository.getUserById(studentId,
                user -> {
                    if (user != null) {
                        String name = user.getFullName();
                        if (name == null || name.trim().isEmpty()) name = user.getDisplayName();
                        if (name == null || name.trim().isEmpty()) name = authDisplayName;
                        resolvedStudentName = name != null ? name.trim() : "";
                    } else {
                        resolvedStudentName = authDisplayName != null ? authDisplayName : "";
                    }
                },
                error -> resolvedStudentName = authDisplayName != null ? authDisplayName : "");
    }

    /**
     * Returns the current booking step index.
     *
     * @return LiveData containing the step index
     */
    public LiveData<Integer> getCurrentStep() {
        return currentStepLiveData;
    }

    /**
     * Returns the selected date for the session.
     *
     * @return LiveData containing the selected Calendar date
     */
    public LiveData<Calendar> getSelectedDate() {
        return selectedDateLiveData;
    }

    /**
     * Returns the selected time for the session.
     *
     * @return LiveData containing the selected time string
     */
    public LiveData<String> getSelectedTime() {
        return selectedTimeLiveData;
    }

    public LiveData<List<String>> getAvailableTimeSlots() {
        return availableTimeSlotsLiveData;
    }

    /**
     * Returns the selected subject for the session.
     *
     * @return LiveData containing the subject string
     */
    public LiveData<String> getSelectedSubject() {
        return selectedSubjectLiveData;
    }

    /**
     * Returns the selected duration in minutes.
     *
     * @return LiveData containing the duration in minutes
     */
    public LiveData<Integer> getSelectedDuration() {
        return selectedDurationLiveData;
    }

    /**
     * Returns the tutor profile for the session being booked.
     *
     * @return LiveData containing the TutorProfile object
     */
    public LiveData<TutorProfile> getTutor() {
        return tutorLiveData;
    }

    /**
     * Returns the booking result status.
     *
     * @return LiveData containing true if booking was successful
     */
    public LiveData<Boolean> getBookingResult() {
        return bookingResultLiveData;
    }

    /**
     * Returns one-shot booking result payload for richer UI handling.
     *
     * @return result in form success:<sessionId> or error:<message>
     */
    public LiveData<String> getBookingResultEvent() {
        return bookingResultEventLiveData;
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
     * Loads the tutor profile for the session being booked.
     *
     * @param tutorId the tutor user ID
     */
    public void loadTutor(String tutorId) {
        isLoadingLiveData.setValue(true);
        errorLiveData.setValue(null);

        tutorRepository.getTutorById(tutorId,
                tutor -> {
                    tutorLiveData.postValue(tutor);
                    isLoadingLiveData.postValue(false);
                    loadAvailableSlots();
                },
                error -> {
                    isLoadingLiveData.postValue(false);
                    errorLiveData.postValue("Failed to load tutor information.");
                });
    }

    /**
     * Sets the selected date for the session.
     *
     * @param date the Calendar date
     */
    public void setDate(Calendar date) {
        selectedDateLiveData.setValue(date);
        selectedTimeLiveData.setValue(null);
        loadAvailableSlots();
    }

    /**
     * Sets the selected time for the session.
     *
     * @param time the time string (e.g., "10:00 AM")
     */
    public void setTime(String time) {
        selectedTimeLiveData.setValue(time);
    }

    /**
     * Sets the selected subject for the session.
     *
     * @param subject the subject string
     */
    public void setSubject(String subject) {
        selectedSubjectLiveData.setValue(subject);
    }

    /**
     * Sets the selected duration in minutes.
     *
     * @param duration the duration in minutes
     */
    public void setDuration(int duration) {
        selectedDurationLiveData.setValue(duration);
        loadAvailableSlots();
    }

    /** Returns the selected date value. */
    /**
     * Returns selected date value.
     * @return the resulting value
     */
    public Calendar getSelectedDateValue() {
        return selectedDateLiveData.getValue();
    }

    /** Returns the selected time value. */
    /**
     * Returns selected time value.
     * @return the resulting value
     */
    public String getSelectedTimeValue() {
        return selectedTimeLiveData.getValue();
    }

    /** Returns selected duration in minutes. */
    /**
     * Returns selected duration value.
     * @return the resulting value
     */
    public int getSelectedDurationValue() {
        Integer duration = selectedDurationLiveData.getValue();
        return duration != null ? duration : 60;
    }

    /** Returns computed total cost based on current tutor and duration. */
    /**
     * Performs calculate total.
     * @return the resulting value
     */
    public double calculateTotal() {
        TutorProfile tutor = tutorLiveData.getValue();
        if (tutor == null) return 0.0;
        return tutor.getHourlyRate() * (getSelectedDurationValue() / 60.0);
    }

    /**
     * Sets the session notes.
     *
     * @param notes the notes text
     */
    public void setNotes(String notes) {
        this.notesValue = notes != null ? notes : "";
    }

    public void loadAvailableSlots() {
        TutorProfile tutor = tutorLiveData.getValue();
        Calendar date = selectedDateLiveData.getValue();
        if (tutor == null || date == null) {
            availableTimeSlotsLiveData.postValue(new ArrayList<>());
            return;
        }
        String tutorId = tutor.getTutorId();
        if (tutorId == null || tutorId.trim().isEmpty()) {
            tutorId = tutor.getUserId();
        }
        if (tutorId == null || tutorId.trim().isEmpty()) {
            availableTimeSlotsLiveData.postValue(new ArrayList<>());
            return;
        }
        int duration = getSelectedDurationValue();
        sessionRepository.getSessionsByTutor(tutorId,
                sessions -> {
                    List<String> slots = TutorAvailabilityPlanner.openSlotsForDate(
                            date, tutor, sessions, duration);
                    String selected = selectedTimeLiveData.getValue();
                    if (selected != null && !slots.contains(selected)) {
                        selectedTimeLiveData.postValue(null);
                    }
                    availableTimeSlotsLiveData.postValue(slots);
                },
                error -> availableTimeSlotsLiveData.postValue(new ArrayList<>()));
    }

    /**
     * Advances to the next booking step.
     */
    public void nextStep() {
        Integer current = currentStepLiveData.getValue();
        if (current != null) {
            currentStepLiveData.setValue(current + 1);
        }
    }

    /**
     * Goes back to the previous booking step.
     */
    public void previousStep() {
        Integer current = currentStepLiveData.getValue();
        if (current != null && current > 0) {
            currentStepLiveData.setValue(current - 1);
        }
    }

    /**
     * Confirms the booking by creating a new session with pending status.
     * Calculates the total cost based on the tutor hourly rate and selected duration.
     *
     * @param studentId   the student user ID
     * @param studentName the student display name
     */
    // public void confirmBooking(String studentId, String studentName) {
    //     isLoadingLiveData.setValue(true);
    //     errorLiveData.setValue(null);

    //     TutorProfile tutor = tutorLiveData.getValue();
    //     Calendar date = selectedDateLiveData.getValue();
    //     String time = selectedTimeLiveData.getValue();
    //     String subject = selectedSubjectLiveData.getValue();
    //     Integer duration = selectedDurationLiveData.getValue();

    //     if (tutor == null || date == null || time == null || subject == null) {
    //         isLoadingLiveData.setValue(false);
    //         errorLiveData.setValue("Please complete all booking details.");
    //         return;
    //     }

    //     int durationMinutes = (duration != null) ? duration : 60;
    //     double hourlyRate = tutor.getHourlyRate();
    //     double totalCost = (hourlyRate * durationMinutes) / 60.0;

    //     Session session = new Session();
    //     session.setStudentId(studentId);
    //     session.setStudentName(studentName);
    //     session.setTutorId(tutor.getTutorId());
    //     session.setTutorName(tutor.getDisplayName());
    //     session.setSubject(subject);
    //     session.setScheduledAt(new Timestamp(date.getTime()));
    //     session.setStatus("pending");
    //     session.setHourlyRate(hourlyRate);
    //     session.setTotalAmount(totalCost);
    //     session.setDurationMinutes(durationMinutes);
    //     session.setNotes(notesValue);
    //     session.setCreatedAt(Timestamp.now());

    //     sessionRepository.createSession(session,
    //             result -> {
    //                 isLoadingLiveData.postValue(false);
    //                 bookingResultLiveData.postValue(true);
    //             },
    //             error -> {
    //                 isLoadingLiveData.postValue(false);
    //                 errorLiveData.postValue("Failed to book session. Please try again.");
    //                 bookingResultLiveData.postValue(false);
    //             });
    // }

    /**
     * Confirm booking.
     *
     * @param studentId the studentId value
     * @param studentName the studentName value
     */
    public void confirmBooking(String studentId, String studentName) {
        isLoadingLiveData.setValue(true);
        errorLiveData.setValue(null);

        TutorProfile tutor = tutorLiveData.getValue();
        if (tutor == null) {
            isLoadingLiveData.postValue(false);
            errorLiveData.postValue("Failed to load tutor information.");
            return;
        }

        String tutorId = tutor.getTutorId();
        if (tutorId == null || tutorId.trim().isEmpty()) tutorId = tutor.getUserId();

        String tutorName = tutor.getDisplayName();
        if (tutorName == null || tutorName.trim().isEmpty()) tutorName = tutor.getFullName();

        Calendar date = selectedDateLiveData.getValue();
        String time = selectedTimeLiveData.getValue();
        String subject = selectedSubjectLiveData.getValue();
        Integer duration = selectedDurationLiveData.getValue();

        if (date == null || time == null || subject == null) {
            isLoadingLiveData.setValue(false);
            errorLiveData.setValue("Please complete all booking details.");
            return;
        }

        // Merge selected time string into the date Calendar
        Calendar scheduledCal = (Calendar) date.clone();
        try {
            Date parsedTime = new SimpleDateFormat("h:mm a", Locale.US).parse(time);
            if (parsedTime != null) {
                Calendar timeCal = Calendar.getInstance();
                timeCal.setTime(parsedTime);
                scheduledCal.set(Calendar.HOUR_OF_DAY, timeCal.get(Calendar.HOUR_OF_DAY));
                scheduledCal.set(Calendar.MINUTE, timeCal.get(Calendar.MINUTE));
                scheduledCal.set(Calendar.SECOND, 0);
                scheduledCal.set(Calendar.MILLISECOND, 0);
            }
        } catch (ParseException ignored) { /* keep midnight if parse fails */ }

        int durationMinutes = (duration != null) ? duration : 60;
        double hourlyRate = tutor.getHourlyRate();
        double totalCost = (hourlyRate * durationMinutes) / 60.0;

        // Prefer the Firestore-resolved name; fall back to the passed name or uid
        String finalStudentName = resolvedStudentName != null && !resolvedStudentName.isEmpty()
                ? resolvedStudentName
                : (studentName != null && !studentName.isEmpty() ? studentName : "Student");

        Session session = new Session();
        session.setStudentId(studentId != null ? studentId : "");
        session.setStudentName(finalStudentName);
        session.setTutorId(tutorId != null ? tutorId : "");
        session.setTutorName(tutorName != null ? tutorName : "");
        session.setTutorPhotoUrl(tutor.getPhotoUrl());

        session.setSubject(subject);
        session.setScheduledAt(new Timestamp(scheduledCal.getTime()));
        session.setStatus("pending");
        session.setHourlyRate(hourlyRate);
        session.setTotalAmount(totalCost);
        session.setDurationMinutes(durationMinutes);
        session.setNotes(notesValue);
        session.setCreatedAt(Timestamp.now());
        session.setUpdatedAt(Timestamp.now());

        sessionRepository.createSession(session,
                result -> {
                    isLoadingLiveData.postValue(false);
                    bookingResultLiveData.postValue(true);
                    bookingResultEventLiveData.postValue("success:" + result);
                },
                error -> {
                    isLoadingLiveData.postValue(false);
                    errorLiveData.postValue(error != null && !error.trim().isEmpty()
                            ? error : "Failed to book session. Please try again.");
                    bookingResultLiveData.postValue(false);
                    bookingResultEventLiveData.postValue("error:" + error);
                });
    }

    /**
     * Confirms a booking using first and last name components.
     */
    public void confirmBooking(String studentId, String studentFirstName, String studentLastName) {
        String fullName = ((studentFirstName != null ? studentFirstName : "") + " "
                + (studentLastName != null ? studentLastName : "")).trim();
        confirmBooking(studentId, fullName);
    }
}
