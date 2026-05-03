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
import com.canyon.tutoring.util.AdvisorAnalyticsUtils;
import com.canyon.tutoring.util.SingleLiveEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AdvisorViewModel extends AndroidViewModel {
    private final AdvisorRepository advisorRepository;
    private final MutableLiveData<List<User>> studentsLiveData = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<Session>> sessionsLiveData = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Map<String, Integer>> subjectsLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<TutorProfile>> tutorsLiveData = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Double> hoursLiveData = new MutableLiveData<>(0.0);
    private final MutableLiveData<Integer> completedLiveData = new MutableLiveData<>(0);
    private final MutableLiveData<Integer> upcomingLiveData = new MutableLiveData<>(0);
    private final MutableLiveData<Boolean> loadingLiveData = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();
    private final SingleLiveEvent<String> actionLiveData = new SingleLiveEvent<>();

    public AdvisorViewModel(@NonNull Application application) {
        super(application);
        advisorRepository = new AdvisorRepository();
    }

    public LiveData<List<User>> getStudents() { return studentsLiveData; }
    public LiveData<List<Session>> getSessions() { return sessionsLiveData; }
    public LiveData<Map<String, Integer>> getSubjects() { return subjectsLiveData; }
    public LiveData<List<TutorProfile>> getTutors() { return tutorsLiveData; }
    public LiveData<Double> getHours() { return hoursLiveData; }
    public LiveData<Integer> getCompleted() { return completedLiveData; }
    public LiveData<Integer> getUpcoming() { return upcomingLiveData; }
    public LiveData<Boolean> isLoading() { return loadingLiveData; }
    public LiveData<String> getError() { return errorLiveData; }
    public LiveData<String> getAction() { return actionLiveData; }

    public void loadAssignedStudents(String advisorId) {
        loadingLiveData.setValue(true);
        errorLiveData.setValue(null);
        advisorRepository.getAssignedStudents(advisorId,
                students -> {
                    studentsLiveData.postValue(students != null ? students : new ArrayList<>());
                    loadingLiveData.postValue(false);
                },
                error -> {
                    loadingLiveData.postValue(false);
                    errorLiveData.postValue(error);
                });
    }

    public void loadStudentActivity(String studentId) {
        loadingLiveData.setValue(true);
        errorLiveData.setValue(null);
        advisorRepository.getStudentSessions(studentId,
                sessions -> {
                    List<Session> safeSessions = sessions != null ? sessions : new ArrayList<>();
                    sessionsLiveData.postValue(safeSessions);
                    subjectsLiveData.postValue(AdvisorAnalyticsUtils.countSubjects(safeSessions));
                    hoursLiveData.postValue(AdvisorAnalyticsUtils.totalTutoringHours(safeSessions));
                    completedLiveData.postValue(AdvisorAnalyticsUtils.countCompletedSessions(safeSessions));
                    upcomingLiveData.postValue(AdvisorAnalyticsUtils.countUpcomingSessions(safeSessions));
                    loadingLiveData.postValue(false);
                },
                error -> {
                    loadingLiveData.postValue(false);
                    errorLiveData.postValue(error);
                });
    }

    public void loadTutors(String subject) {
        loadingLiveData.setValue(true);
        advisorRepository.getRecommendedTutorsForSubject(subject,
                tutors -> {
                    tutorsLiveData.postValue(tutors != null ? tutors : new ArrayList<>());
                    loadingLiveData.postValue(false);
                },
                error -> {
                    loadingLiveData.postValue(false);
                    errorLiveData.postValue(error);
                });
    }

    public void recommendTutor(String advisorId, String studentId, TutorProfile tutor, String subject, String note) {
        advisorRepository.recommendTutor(advisorId, studentId, tutor, subject, note,
                unused -> actionLiveData.postValue("Advisor recommendation sent."),
                errorLiveData::postValue);
    }

    public void requestStudentLink(String advisorId, String studentEmail) {
        advisorRepository.createAdvisorLinkRequest(advisorId, studentEmail,
                unused -> actionLiveData.postValue("Advisor link request sent."),
                errorLiveData::postValue);
    }
}
