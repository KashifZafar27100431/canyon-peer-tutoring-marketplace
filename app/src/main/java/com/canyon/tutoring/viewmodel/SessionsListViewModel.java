/*
 * SessionsListViewModel.java
 *
 * Purpose: Manages session lists with filtering for the student sessions screen
 * Layer:   ViewModel
 * Pattern: MVVM
 *
 * User Stories: US-11, US-12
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
import com.canyon.tutoring.util.SessionReminderScheduler;
import com.canyon.tutoring.util.SingleLiveEvent;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * ViewModel for the student sessions list screen, providing filtered
 * views for upcoming, past, and cancelled sessions.
 */
public class SessionsListViewModel extends AndroidViewModel {

    /**
     * Holds the FILTER ALL value.
     */
    public static final String FILTER_ALL = "all";
    /**
     * Holds the FILTER PENDING value.
     */
    public static final String FILTER_PENDING = "pending";
    /**
     * Holds the FILTER UPCOMING value.
     */
    public static final String FILTER_UPCOMING = "upcoming";
    /**
     * Holds the FILTER COMPLETED value.
     */
    public static final String FILTER_COMPLETED = "completed";
    /**
     * Holds the FILTER CANCELLED value.
     */
    public static final String FILTER_CANCELLED = "cancelled";

    /**
     * Stores the sessionRepository instance.
     */
    private final SessionRepository sessionRepository;

    /**
     * Stores the sessionsLiveData instance.
     */
    private final MutableLiveData<List<Session>> sessionsLiveData = new MutableLiveData<>();
    /**
     * Stores the isLoadingLiveData instance.
     */
    private final MutableLiveData<Boolean> isLoadingLiveData = new MutableLiveData<>(false);
    /**
     * Stores the errorLiveData instance.
     */
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();
    /**
     * Stores the sessionDetailLiveData instance.
     */
    private final MutableLiveData<Session> sessionDetailLiveData = new MutableLiveData<>();
    /**
     * Stores the activeFilterLiveData instance.
     */
    private final MutableLiveData<String> activeFilterLiveData = new MutableLiveData<>(FILTER_ALL);
    /**
     * Stores the actionResultLiveData instance.
     */
    private final SingleLiveEvent<String> actionResultLiveData = new SingleLiveEvent<>();
    /**
     * Stores the allSessionsLiveData instance.
     */
    private final MutableLiveData<List<Session>> allSessionsLiveData = new MutableLiveData<>();

    /**
     * Holds the allSessions value.
     */
    private List<Session> allSessions = new ArrayList<>();
    /**
     * Stores the sessionsListener instance.
     */
    private ListenerRegistration sessionsListener;

    /**
     * Constructs a new SessionsListViewModel.
     *
     * @param app the application context
     */
    public SessionsListViewModel(@NonNull Application app) {
        super(app);
        sessionRepository = new SessionRepository();
    }

    /**
     * Returns the current list of sessions.
     *
     * @return LiveData containing a list of Session objects
     */
    public LiveData<List<Session>> getSessions() {
        return sessionsLiveData;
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
     * Returns the active filter value.
     *
     * @return LiveData with current filter
     */
    public LiveData<String> getActiveFilter() {
        return activeFilterLiveData;
    }

    /**
     * Starts real-time session listening for the given student.
     *
     * @param studentId the student user ID
     */
    public void startListening(String studentId) {
        stopListening();
        isLoadingLiveData.setValue(true);
        errorLiveData.setValue(null);
        sessionsListener = sessionRepository.listenStudentSessions(studentId,
                sessions -> {
                    allSessions = sessions != null ? sessions : new ArrayList<>();
                    allSessionsLiveData.postValue(new ArrayList<>(allSessions));
                    applyCurrentFilter();
                    isLoadingLiveData.postValue(false);
                },
                error -> {
                    isLoadingLiveData.postValue(false);
                    errorLiveData.postValue(error);
                });
    }

    /**
     * Starts role-based real-time listener for student or tutor views.
     *
     * @param userId  current user id
     * @param asTutor true to listen by tutorId, false to listen by studentId
     */
    public void startListening(String userId, boolean asTutor) {
        stopListening();
        isLoadingLiveData.setValue(true);
        errorLiveData.setValue(null);

        SessionRepository.OnSuccessListener<List<Session>> success = sessions -> {
            allSessions = sessions != null ? sessions : new ArrayList<>();
            allSessionsLiveData.postValue(new ArrayList<>(allSessions));
            applyCurrentFilter();
            isLoadingLiveData.postValue(false);
        };

        SessionRepository.OnErrorListener failure = error -> {
            isLoadingLiveData.postValue(false);
            errorLiveData.postValue(error);
        };

        sessionsListener = asTutor
                ? sessionRepository.listenTutorSessions(userId, success, failure)
                : sessionRepository.listenStudentSessions(userId, success, failure);
    }

    /**
     * Stops any active session listener.
     */
    public void stopListening() {
        if (sessionsListener != null) {
            sessionsListener.remove();
            sessionsListener = null;
        }
    }

    /**
     * Sets active filter and re-emits the filtered list.
     *
     * @param filter filter key
     */
    public void setFilter(String filter) {
        String normalized = (filter == null || filter.trim().isEmpty())
                ? FILTER_ALL : filter.trim().toLowerCase();
        activeFilterLiveData.setValue(normalized);
        applyCurrentFilter();
    }

    /**
     * Loads all sessions for the given student ID.
     *
     * @param studentId the student user ID
     */
    public void loadSessions(String studentId) {
        isLoadingLiveData.setValue(true);
        errorLiveData.setValue(null);

        sessionRepository.getSessionsByStudent(studentId,
                sessions -> {
                    allSessions = sessions != null ? sessions : new ArrayList<>();
                    allSessions.sort((a, b) -> {
                        if (b.getScheduledAt() == null) return -1;
                        if (a.getScheduledAt() == null) return 1;
                        return b.getScheduledAt().compareTo(a.getScheduledAt());
                    });
                    applyCurrentFilter();
                    isLoadingLiveData.postValue(false);
                },
                error -> {
                    isLoadingLiveData.postValue(false);
                    errorLiveData.postValue(error);
                });
    }

    /**
     * Returns a filtered list of upcoming sessions (confirmed or pending, in the future).
     *
     * @return list of upcoming Session objects
     */
    public List<Session> getUpcomingSessions() {
        List<Session> upcoming = new ArrayList<>();
        Date now = new Date();
        for (Session session : allSessions) {
            if (session.getScheduledAt() != null
                    && session.getScheduledAt().toDate().after(now)
                    && ("confirmed".equals(session.getStatus())
                    || "pending".equals(session.getStatus()))) {
                upcoming.add(session);
            }
        }
        upcoming.sort((a, b) -> a.getScheduledAt().compareTo(b.getScheduledAt()));
        return upcoming;
    }

    /**
     * Returns a filtered list of past/completed sessions.
     *
     * @return list of past Session objects
     */
    public List<Session> getPastSessions() {
        List<Session> past = new ArrayList<>();
        Date now = new Date();
        for (Session session : allSessions) {
            if ("completed".equals(session.getStatus())
                    || (session.getScheduledAt() != null
                    && session.getScheduledAt().toDate().before(now)
                    && !"cancelled".equals(session.getStatus()))) {
                past.add(session);
            }
        }
        past.sort((a, b) -> {
            if (b.getScheduledAt() == null) return -1;
            if (a.getScheduledAt() == null) return 1;
            return b.getScheduledAt().compareTo(a.getScheduledAt());
        });
        return past;
    }

    /**
     * Returns a filtered list of cancelled sessions.
     *
     * @return list of cancelled Session objects
     */
    public List<Session> getCancelledSessions() {
        List<Session> cancelled = new ArrayList<>();
        for (Session session : allSessions) {
            if ("cancelled".equals(session.getStatus())) {
                cancelled.add(session);
            }
        }
        cancelled.sort((a, b) -> {
            if (b.getScheduledAt() == null) return -1;
            if (a.getScheduledAt() == null) return 1;
            return b.getScheduledAt().compareTo(a.getScheduledAt());
        });
        return cancelled;
    }

    /**
     * Cancels a session by updating its status to cancelled.
     *
     * @param sessionId the session document ID
     * @param userId    the user ID requesting cancellation
     */
    public void cancelSession(String sessionId, String userId) {
        isLoadingLiveData.setValue(true);
        errorLiveData.setValue(null);

        sessionRepository.updateStatus(sessionId, "cancelled",
                aVoid -> {
                    SessionReminderScheduler.cancel(getApplication(), sessionId);
                    loadSessions(userId);
                    actionResultLiveData.postValue("Session cancelled.");
                },
                error -> {
                    isLoadingLiveData.postValue(false);
                    errorLiveData.postValue(error);
                });
    }

    /**
     * Cancels a session without refreshing the list (for detail screen use).
     *
     * @param sessionId the session document ID
     */
    public void cancelSession(String sessionId) {
        isLoadingLiveData.setValue(true);
        errorLiveData.setValue(null);
        sessionRepository.updateStatus(sessionId, "cancelled",
                aVoid -> {
                    isLoadingLiveData.postValue(false);
                    SessionReminderScheduler.cancel(getApplication(), sessionId);
                    actionResultLiveData.postValue("Session cancelled.");
                },
                error -> {
                    isLoadingLiveData.postValue(false);
                    errorLiveData.postValue(error);
                });
    }

    /**
     * Returns one-time action result messages (payment success, etc.).
     *
     * @return SingleLiveEvent containing a result message
     */
    public LiveData<String> getActionResult() {
        return actionResultLiveData;
    }

    /**
     * Returns unfiltered session stream.
     */
    public LiveData<List<Session>> getAllSessions() {
        return allSessionsLiveData;
    }

    /**
     * Alias for loading state LiveData.
     */
    public LiveData<Boolean> getIsLoading() {
        return isLoadingLiveData;
    }

    /**
     * Filters pending sessions from a source list.
     */
    public List<Session> getPendingSessions(List<Session> source) {
        List<Session> result = new ArrayList<>();
        List<Session> data = source != null ? source : new ArrayList<>();
        for (Session session : data) {
            if (session != null && session.isPending()) {
                result.add(session);
            }
        }
        return result;
    }

    /**
     * Filters confirmed and paid sessions sorted by scheduledAt ascending.
     */
    public List<Session> getUpcomingSessions(List<Session> source) {
        List<Session> result = new ArrayList<>();
        List<Session> data = source != null ? source : new ArrayList<>();
        for (Session session : data) {
            if (session != null && session.isConfirmedAndPaid()) {
                result.add(session);
            }
        }
        result.sort((a, b) -> {
            if (a.getScheduledAt() == null && b.getScheduledAt() == null) return 0;
            if (a.getScheduledAt() == null) return 1;
            if (b.getScheduledAt() == null) return -1;
            return a.getScheduledAt().compareTo(b.getScheduledAt());
        });
        return result;
    }

    /**
     * Filters confirmed sessions not yet paid.
     */
    public List<Session> getConfirmedUnpaid(List<Session> source) {
        List<Session> result = new ArrayList<>();
        List<Session> data = source != null ? source : new ArrayList<>();
        for (Session session : data) {
            if (session != null && session.isConfirmed() && !session.isPaid()) {
                result.add(session);
            }
        }
        return result;
    }

    /**
     * Filters completed sessions.
     */
    public List<Session> getCompletedSessions(List<Session> source) {
        List<Session> result = new ArrayList<>();
        List<Session> data = source != null ? source : new ArrayList<>();
        for (Session session : data) {
            if (session != null && session.isCompleted()) {
                result.add(session);
            }
        }
        return result;
    }

    /**
     * Filters cancelled sessions.
     */
    public List<Session> getCancelledSessions(List<Session> source) {
        List<Session> result = new ArrayList<>();
        List<Session> data = source != null ? source : new ArrayList<>();
        for (Session session : data) {
            if (session != null && session.isCancelled()) {
                result.add(session);
            }
        }
        return result;
    }

    /**
     * Alias for tutor pending requests.
     */
    public List<Session> getTutorPendingRequests(List<Session> source) {
        return getPendingSessions(source);
    }

    /**
     * Filters tutor's today confirmed and paid sessions sorted ascending by time.
     */
    public List<Session> getTutorTodaySessions(List<Session> source) {
        List<Session> result = new ArrayList<>();
        List<Session> data = source != null ? source : new ArrayList<>();
        for (Session session : data) {
            if (session != null && session.isConfirmedAndPaid() && session.isToday()) {
                result.add(session);
            }
        }
        result.sort((a, b) -> {
            if (a.getScheduledAt() == null && b.getScheduledAt() == null) return 0;
            if (a.getScheduledAt() == null) return 1;
            if (b.getScheduledAt() == null) return -1;
            return a.getScheduledAt().compareTo(b.getScheduledAt());
        });
        return result;
    }

    /**
     * Accepts a session request.
     */
    public void acceptSession(String sessionId) {
        isLoadingLiveData.setValue(true);
        sessionRepository.acceptSession(sessionId)
                .addOnSuccessListener(v -> {
                    isLoadingLiveData.postValue(false);
                    sessionRepository.getSessionById(sessionId,
                            session -> SessionReminderScheduler.schedule(getApplication(), session),
                            error -> {});
                    actionResultLiveData.postValue("accepted");
                })
                .addOnFailureListener(e -> {
                    isLoadingLiveData.postValue(false);
                    actionResultLiveData.postValue("error:" + e.getMessage());
                });
    }

    /**
     * Declines a session request.
     */
    public void declineSession(String sessionId, String reason) {
        isLoadingLiveData.setValue(true);
        sessionRepository.declineSession(sessionId, reason)
                .addOnSuccessListener(v -> {
                    isLoadingLiveData.postValue(false);
                    SessionReminderScheduler.cancel(getApplication(), sessionId);
                    actionResultLiveData.postValue("declined");
                })
                .addOnFailureListener(e -> {
                    isLoadingLiveData.postValue(false);
                    actionResultLiveData.postValue("error:" + e.getMessage());
                });
    }

    /**
     * Pays for a session from student wallet.
     */
    public void payForSession(Session session, String studentId) {
        if (session == null) return;
        isLoadingLiveData.setValue(true);
        sessionRepository.payForSession(
                        session.getSessionId(),
                        studentId,
                        session.getTutorId(),
                        session.getTotalAmount())
                .addOnSuccessListener(v -> {
                    isLoadingLiveData.postValue(false);
                    SessionReminderScheduler.schedule(getApplication(), session);
                    actionResultLiveData.postValue("paid");
                })
                .addOnFailureListener(e -> {
                    isLoadingLiveData.postValue(false);
                    String msg = e.getMessage();
                    if (msg != null && msg.contains("Insufficient")) {
                        actionResultLiveData.postValue("insufficient_balance");
                    } else {
                        actionResultLiveData.postValue("error:" + msg);
                    }
                });
    }

    /**
     * Cancels a session with optional refund path based on payment status.
     */
    public void cancelSession(Session session, String cancelledBy) {
        if (session == null) return;
        isLoadingLiveData.setValue(true);
        boolean doRefund = session.isPaid();
        double amount = doRefund ? session.getTotalAmount() : 0.0;

        sessionRepository.cancelSession(
                        session.getSessionId(),
                        cancelledBy,
                        "",
                        doRefund,
                        session.getStudentId(),
                        session.getTutorId(),
                        amount)
                .addOnSuccessListener(v -> {
                    isLoadingLiveData.postValue(false);
                    SessionReminderScheduler.cancel(getApplication(), session.getSessionId());
                    actionResultLiveData.postValue(doRefund ? "cancelled_refund" : "cancelled");
                })
                .addOnFailureListener(e -> {
                    isLoadingLiveData.postValue(false);
                    actionResultLiveData.postValue("error:" + e.getMessage());
                });
    }

    /**
     * Marks a session as completed.
     */
    public void completeSession(String sessionId) {
        isLoadingLiveData.setValue(true);
        sessionRepository.completeSession(sessionId)
                .addOnSuccessListener(v -> {
                    isLoadingLiveData.postValue(false);
                    SessionReminderScheduler.cancel(getApplication(), sessionId);
                    actionResultLiveData.postValue("completed");
                })
                .addOnFailureListener(e -> {
                    isLoadingLiveData.postValue(false);
                    actionResultLiveData.postValue("error:" + e.getMessage());
                });
    }

    /**
     * Pays for a confirmed session using the student's wallet balance.
     * On success, refreshes the session detail.
     *
     * @param sessionId the session document ID
     * @param studentId the student user ID
     * @param tutorId   the tutor user ID
     * @param amount    the session cost
     */
    public void payForSession(String sessionId, String studentId, String tutorId, double amount) {
        isLoadingLiveData.setValue(true);
        sessionRepository.payForSession(sessionId, studentId, tutorId, amount,
                aVoid -> {
                    isLoadingLiveData.postValue(false);
                    actionResultLiveData.postValue("Payment successful! Session confirmed.");
                    loadSessionDetail(sessionId);
                    sessionRepository.getSessionById(sessionId,
                            session -> SessionReminderScheduler.schedule(getApplication(), session),
                            error -> {});
                },
                err -> {
                    isLoadingLiveData.postValue(false);
                    errorLiveData.postValue(err);
                });
    }

    /**
     * Returns the session detail for a specific session.
     *
     * @return LiveData containing the Session
     */
    public LiveData<Session> getSessionDetail() {
        return sessionDetailLiveData;
    }

    /**
     * Loads session details by ID.
     *
     * @param sessionId the session document ID
     */
    public void loadSessionDetail(String sessionId) {
        isLoadingLiveData.setValue(true);
        errorLiveData.setValue(null);
        sessionRepository.getSessionById(sessionId,
                session -> {
                    sessionDetailLiveData.postValue(session);
                    isLoadingLiveData.postValue(false);
                },
                error -> {
                    isLoadingLiveData.postValue(false);
                    errorLiveData.postValue(error);
                });
    }

    /**
     * Apply current filter.
     */
    private void applyCurrentFilter() {
        String filter = activeFilterLiveData.getValue();
        if (filter == null || FILTER_ALL.equals(filter)) {
            sessionsLiveData.postValue(new ArrayList<>(allSessions));
            return;
        }

        switch (filter) {
            case FILTER_PENDING:
                sessionsLiveData.postValue(getPendingSessions());
                break;
            case FILTER_UPCOMING:
                sessionsLiveData.postValue(getUpcomingSessions());
                break;
            case FILTER_COMPLETED:
                sessionsLiveData.postValue(getPastSessions());
                break;
            case FILTER_CANCELLED:
                sessionsLiveData.postValue(getCancelledSessions());
                break;
            default:
                sessionsLiveData.postValue(new ArrayList<>(allSessions));
                break;
        }
    }

    /**
     * Returns pending sessions.
     * @return the resulting value
     */
    private List<Session> getPendingSessions() {
        List<Session> pending = new ArrayList<>();
        for (Session session : allSessions) {
            if ("pending".equals(session.getStatus())
                    || ("confirmed".equals(session.getStatus()) && !session.isPaid())) {
                pending.add(session);
            }
        }
        return pending;
    }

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
