/*
 * TutorHomeViewModel.java
 *
 * Purpose: Manages data for the tutor home/dashboard screen
 * Layer:   ViewModel
 * Pattern: MVVM
 *
 * User Stories: US-15, US-16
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
import com.canyon.tutoring.model.Transaction;
import com.canyon.tutoring.model.User;
import com.canyon.tutoring.repository.SessionRepository;
import com.canyon.tutoring.repository.TutorRepository;
import com.canyon.tutoring.repository.UserRepository;
import com.canyon.tutoring.util.FirestoreConstants;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * ViewModel for the tutor home screen, providing user data,
 * pending requests, today's schedule, and summary statistics.
 */
public class TutorHomeViewModel extends AndroidViewModel {

    /**
     * Stores the sessionRepository instance.
     */
    private final SessionRepository sessionRepository;
    /**
     * Stores the userRepository instance.
     */
    private final UserRepository userRepository;
    /**
     * Stores the tutorRepository instance.
     */
    private final TutorRepository tutorRepository;

    /**
     * Stores the userLiveData instance.
     */
    private final MutableLiveData<User> userLiveData = new MutableLiveData<>();
    /**
     * Stores the tutorProfileLiveData instance.
     */
    private final MutableLiveData<TutorProfile> tutorProfileLiveData = new MutableLiveData<>();
    /**
     * Stores the pendingRequestsLiveData instance.
     */
    private final MutableLiveData<List<Session>> pendingRequestsLiveData = new MutableLiveData<>();
    /**
     * Stores the todayScheduleLiveData instance.
     */
    private final MutableLiveData<List<Session>> todayScheduleLiveData = new MutableLiveData<>();
    /**
     * Stores the statsLiveData instance.
     */
    private final MutableLiveData<Map<String, Object>> statsLiveData = new MutableLiveData<>();
    /**
     * Stores the totalEarningsLiveData instance.
     */
    private final MutableLiveData<Double> totalEarningsLiveData = new MutableLiveData<>(0.0);
    /**
     * Stores the monthlyEarningsLiveData instance.
     */
    private final MutableLiveData<Double> monthlyEarningsLiveData = new MutableLiveData<>(0.0);
    /**
     * Stores the walletBalanceLiveData instance.
     */
    private final MutableLiveData<Double> walletBalanceLiveData = new MutableLiveData<>(0.0);
    /**
     * Stores the pendingCountLiveData instance.
     */
    private final MutableLiveData<Integer> pendingCountLiveData = new MutableLiveData<>(0);
    /**
     * Stores the activeStudentCountLiveData instance.
     */
    private final MutableLiveData<Integer> activeStudentCountLiveData = new MutableLiveData<>(0);
    /**
     * Stores the completionRateLiveData instance.
     */
    private final MutableLiveData<Double> completionRateLiveData = new MutableLiveData<>(0.0);
    /**
     * Stores the ratingLiveData instance.
     */
    private final MutableLiveData<Double> ratingLiveData = new MutableLiveData<>(0.0);
    /**
     * Stores the isLoadingLiveData instance.
     */
    private final MutableLiveData<Boolean> isLoadingLiveData = new MutableLiveData<>(false);
    /**
     * Stores the errorLiveData instance.
     */
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();

    /**
     * Stores the sessionsListener instance.
     */
    private ListenerRegistration sessionsListener;
    /**
     * Stores the walletListener instance.
     */
    private ListenerRegistration walletListener;

    /**
     * Constructs a new TutorHomeViewModel.
     *
     * @param app the application context
     */
    public TutorHomeViewModel(@NonNull Application app) {
        super(app);
        sessionRepository = new SessionRepository();
        userRepository = new UserRepository();
        tutorRepository = new TutorRepository();
    }

    /**
     * Loads all home screen data using the current Firebase user's UID.
     */
    public void load() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            loadDashboard(user.getUid());
        }
    }

    /**
     * Loads tutor dashboard aggregates and starts listeners.
     *
     * @param tutorId tutor user ID
     */
    public void loadDashboard(String tutorId) {
        startListening(tutorId);
        loadMonthlyEarnings(tutorId);
    }

    /**
     * Starts real-time dashboard listening for the given tutor ID.
     *
     * @param tutorId tutor user ID
     */
    public void startListening(String tutorId) {
        stopListening();
        isLoadingLiveData.setValue(true);
        errorLiveData.setValue(null);

        loadStaticProfileData(tutorId);
        startWalletListener(tutorId);

        sessionsListener = sessionRepository.listenTutorSessions(tutorId,
                sessions -> {
                    publishDashboardFromSessions(sessions);
                    isLoadingLiveData.postValue(false);
                },
                error -> {
                    isLoadingLiveData.postValue(false);
                    errorLiveData.postValue(error);
                });
    }

    /**
     * Loads all home screen data for the given tutor user ID.
     *
     * @param userId the tutor user ID
     */
    public void loadHomeData(String userId) {
        loadDashboard(userId);
    }

    /**
     * Stops active dashboard listeners.
     */
    public void stopListening() {
        if (sessionsListener != null) {
            sessionsListener.remove();
            sessionsListener = null;
        }
        if (walletListener != null) {
            walletListener.remove();
            walletListener = null;
        }
    }

    /**
     * Accepts a session request by updating its status to confirmed.
     *
     * @param sessionId the session document ID
     */
    public void acceptRequest(String sessionId) {
        sessionRepository.updateStatus(sessionId, "confirmed",
                aVoid -> {
                },
                error -> errorLiveData.postValue("Failed to accept request."));
    }

    /**
     * Declines a session request by updating its status to cancelled.
     *
     * @param sessionId the session document ID
     */
    public void declineRequest(String sessionId) {
        sessionRepository.updateStatus(sessionId, "cancelled",
                aVoid -> {
                },
                error -> errorLiveData.postValue("Failed to decline request."));
    }

    /**
     * Performs load static profile data.
     * @param userId the userId value
     */
    private void loadStaticProfileData(String userId) {
        userRepository.getUserById(userId,
                userLiveData::postValue,
                errorLiveData::postValue);

        tutorRepository.getTutorProfileByUserId(userId,
                profile -> {
                    tutorProfileLiveData.postValue(profile);
                    if (profile != null) {
                        ratingLiveData.postValue(profile.getAverageRating());
                    }
                },
                error -> {
                });
    }

    /**
     * Performs start wallet listener.
     * @param tutorId the tutorId value
     */
    private void startWalletListener(String tutorId) {
        walletListener = sessionRepository.listenWalletBalance(tutorId,
                (DocumentSnapshot snapshot, com.google.firebase.firestore.FirebaseFirestoreException error) -> {
                    if (snapshot != null && snapshot.exists()) {
                        Double balance = snapshot.getDouble("walletBalance");
                        walletBalanceLiveData.postValue(balance != null ? balance : 0.0);
                    }
                });
    }

    /**
     * Performs load monthly earnings.
     * @param tutorId the tutorId value
     */
    private void loadMonthlyEarnings(String tutorId) {
        sessionRepository.getTransactions(tutorId,
                list -> {
                    Calendar now = Calendar.getInstance();
                    int month = now.get(Calendar.MONTH);
                    int year = now.get(Calendar.YEAR);
                    double total = 0.0;
                    if (list != null) {
                        for (Transaction transaction : list) {
                            if (transaction != null && transaction.isAvailableEarning()
                                    && transaction.getCreatedAt() != null) {
                                Calendar c = Calendar.getInstance();
                                c.setTime(transaction.getCreatedAt().toDate());
                                if (c.get(Calendar.MONTH) == month && c.get(Calendar.YEAR) == year) {
                                    total += transaction.getAmount();
                                }
                            }
                        }
                    }
                    monthlyEarningsLiveData.postValue(total);
                },
                e -> {
                });
    }

    /**
     * Performs publish dashboard from sessions.
     * @param sessions the sessions value
     */
    private void publishDashboardFromSessions(List<Session> sessions) {
        List<Session> pending = new ArrayList<>();
        List<Session> upcomingSessions = new ArrayList<>();
        Date now = new Date();

        int completedCount = 0;
        int cancelledCount = 0;
        double totalEarnings = 0.0;
        Set<String> studentIds = new HashSet<>();

        List<Session> safeSessions = sessions != null ? sessions : new ArrayList<>();
        for (Session session : safeSessions) {
            if (session == null) continue;

            String status = session.getStatus();
            if ("pending".equals(status)) {
                pending.add(session);
            }

            if (session.getScheduledAt() != null) {
                Date scheduledAt = session.getScheduledAt().toDate();
                if (scheduledAt.after(now)
                        && ("confirmed".equals(status) || "pending".equals(status))) {
                    upcomingSessions.add(session);
                }
            }

            if ("completed".equals(status)) {
                completedCount++;
                String paymentStatus = session.getPaymentStatus();
                if (session.isPaid()
                        && (FirestoreConstants.PAYMENT_RELEASED.equals(paymentStatus)
                        || "paid".equals(paymentStatus))) {
                    totalEarnings += session.getTotalAmount();
                }
            }
            if ("cancelled".equals(status)) {
                cancelledCount++;
            }

            if (session.getStudentId() != null && !"cancelled".equals(status)) {
                studentIds.add(session.getStudentId());
            }
        }

        pending.sort((a, b) -> {
            if (a.getScheduledAt() == null) return 1;
            if (b.getScheduledAt() == null) return -1;
            return a.getScheduledAt().compareTo(b.getScheduledAt());
        });

        upcomingSessions.sort((a, b) -> {
            if (a.getScheduledAt() == null) return 1;
            if (b.getScheduledAt() == null) return -1;
            return a.getScheduledAt().compareTo(b.getScheduledAt());
        });

        List<Session> latestUpcomingSession = new ArrayList<>();
        if (!upcomingSessions.isEmpty()) {
            latestUpcomingSession.add(upcomingSessions.get(0));
        }

        int totalFinishedOrCancelled = completedCount + cancelledCount;
        double completionRate = totalFinishedOrCancelled > 0
                ? (completedCount * 100.0 / totalFinishedOrCancelled)
                : 0.0;

        pendingRequestsLiveData.postValue(pending);
        pendingCountLiveData.postValue(pending.size());
        todayScheduleLiveData.postValue(latestUpcomingSession);
        totalEarningsLiveData.postValue(totalEarnings);
        activeStudentCountLiveData.postValue(studentIds.size());
        completionRateLiveData.postValue(completionRate);

        Map<String, Object> stats = new HashMap<>();
        stats.put("pendingCount", pending.size());
        stats.put("upcomingCount", upcomingSessions.size());
        stats.put("completedCount", completedCount);
        stats.put("totalEarnings", totalEarnings);
        stats.put("activeStudents", studentIds.size());
        stats.put("completionRate", completionRate);
        statsLiveData.postValue(stats);
    }

    /** Returns current user profile data. */
    public LiveData<User> getUser() { return userLiveData; }

    /** Returns tutor profile data. */
    public LiveData<TutorProfile> getTutorProfile() { return tutorProfileLiveData; }

    /** Returns pending request sessions. */
    public LiveData<List<Session>> getPendingRequests() { return pendingRequestsLiveData; }

    /** Returns today's session list. */
    public LiveData<List<Session>> getTodaySchedule() { return todayScheduleLiveData; }

    /** Alias for today's sessions. */
    public LiveData<List<Session>> getTodaySessions() { return todayScheduleLiveData; }

    /** Returns summary stats map. */
    public LiveData<Map<String, Object>> getStats() { return statsLiveData; }

    /** Returns total earnings value. */
    public LiveData<Double> getTotalEarnings() { return totalEarningsLiveData; }

    /** Returns monthly earnings value. */
    public LiveData<Double> getMonthlyEarnings() { return monthlyEarningsLiveData; }

    /** Returns wallet balance value. */
    public LiveData<Double> getWalletBalance() { return walletBalanceLiveData; }

    /** Returns pending count. */
    public LiveData<Integer> getPendingCount() { return pendingCountLiveData; }

    /** Returns active student count. */
    public LiveData<Integer> getActiveStudentCount() { return activeStudentCountLiveData; }

    /** Returns completion rate percentage. */
    public LiveData<Double> getCompletionRate() { return completionRateLiveData; }

    /** Returns average rating. */
    public LiveData<Double> getRating() { return ratingLiveData; }

    /** Returns loading state. */
    public LiveData<Boolean> isLoading() { return isLoadingLiveData; }

    /** Returns latest error message. */
    public LiveData<String> getError() { return errorLiveData; }

    /** {@inheritDoc} */
    @Override
    /**
     * On cleared.
     */
    protected void onCleared() {
        super.onCleared();
        stopListening();
    }
}
