/*
 * SessionRepository.java
 *
 * Purpose: Manages tutoring session CRUD operations in Firestore
 * Layer:   Repository
 * Pattern: Repository
 *
 * User Stories: US-05, US-06, US-08
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.repository;

import com.canyon.tutoring.model.Notification;
import com.canyon.tutoring.model.PayoutRequest;
import com.canyon.tutoring.model.Receipt;
import com.canyon.tutoring.model.Review;
import com.canyon.tutoring.model.Session;
import com.canyon.tutoring.model.Transaction;
import com.canyon.tutoring.util.FirestoreConstants;
import com.google.firebase.Timestamp;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Repository for tutoring session operations including creation,
 * status updates, cancellation, and retrieval for students and tutors.
 */
public class SessionRepository extends BaseRepository {
    private final NotificationRepository notificationRepository;
    private final ReceiptRepository receiptRepository;

    /**
     * Creates a new SessionRepository instance.
     */
    public SessionRepository() {
        super();
        notificationRepository = new NotificationRepository();
        receiptRepository = new ReceiptRepository();
    }

    SessionRepository(FirebaseFirestore db,
                      FirebaseAuth auth,
                      NotificationRepository notificationRepository,
                      ReceiptRepository receiptRepository) {
        super(db, auth);
        this.notificationRepository = notificationRepository;
        this.receiptRepository = receiptRepository;
    }

    /**
     * Fetches all sessions for a given student, sorted by scheduledAt descending in Java.
     *
     * @param studentId the student's UID
     * @param success   callback invoked with the sorted list of sessions
     * @param error     callback invoked with a friendly error message on failure
     */
    public void getSessionsForStudent(String studentId,
                                      OnSuccessListener<List<Session>> success,
                                      OnErrorListener error) {
        db.collection(FirestoreConstants.SESSIONS)
                .whereEqualTo(FirestoreConstants.FIELD_STUDENT_ID, studentId)
                .get()
                .addOnSuccessListener(snapshot -> success.onSuccess(toSortedSessions(snapshot)))
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    /**
     * Fetches student sessions using Google Play services callbacks.
     */
    public void getStudentSessions(String studentId,
                                   com.google.android.gms.tasks.OnSuccessListener<List<Session>> onSuccess,
                                   OnFailureListener onFailure) {
        db.collection(FirestoreConstants.SESSIONS)
                .whereEqualTo(FirestoreConstants.FIELD_STUDENT_ID, studentId)
                .get()
                .addOnSuccessListener(snapshot -> onSuccess.onSuccess(toSortedSessions(snapshot)))
                .addOnFailureListener(onFailure);
    }

    /**
     * Fetches all sessions for a given tutor, sorted by scheduledAt descending in Java.
     *
     * @param tutorId the tutor's UID
     * @param success callback invoked with the sorted list of sessions
     * @param error   callback invoked with a friendly error message on failure
     */
    public void getSessionsForTutor(String tutorId,
                                    OnSuccessListener<List<Session>> success,
                                    OnErrorListener error) {
        db.collection(FirestoreConstants.SESSIONS)
                .whereEqualTo(FirestoreConstants.FIELD_TUTOR_ID, tutorId)
                .get()
                .addOnSuccessListener(snapshot -> success.onSuccess(toSortedSessions(snapshot)))
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    /**
     * Fetches tutor sessions using Google Play services callbacks.
     */
    public void getTutorSessions(String tutorId,
                                 com.google.android.gms.tasks.OnSuccessListener<List<Session>> onSuccess,
                                 OnFailureListener onFailure) {
        db.collection(FirestoreConstants.SESSIONS)
                .whereEqualTo(FirestoreConstants.FIELD_TUTOR_ID, tutorId)
                .get()
                .addOnSuccessListener(snapshot -> onSuccess.onSuccess(toSortedSessions(snapshot)))
                .addOnFailureListener(onFailure);
    }

    /**
     * Subscribes to real-time session updates for a student.
     *
     * @param studentId the student user ID
     * @param success callback with updated sorted sessions
     * @param error callback with friendly error
     * @return listener registration for removal
     */
    public ListenerRegistration listenStudentSessions(String studentId,
                                                      OnSuccessListener<List<Session>> success,
                                                      OnErrorListener error) {
        return db.collection(FirestoreConstants.SESSIONS)
                .whereEqualTo(FirestoreConstants.FIELD_STUDENT_ID, studentId)
                .addSnapshotListener((snapshot, e) -> {
                    if (e != null) {
                        error.onError(mapError(e));
                        return;
                    }
                    if (snapshot == null) {
                        success.onSuccess(new ArrayList<>());
                        return;
                    }
                    success.onSuccess(toSortedSessions(snapshot));
                });
    }

    /**
     * Subscribes to student sessions with raw QuerySnapshot listener.
     */
    public ListenerRegistration listenStudentSessions(String studentId,
                                                      EventListener<QuerySnapshot> listener) {
        return db.collection(FirestoreConstants.SESSIONS)
                .whereEqualTo(FirestoreConstants.FIELD_STUDENT_ID, studentId)
                .addSnapshotListener(listener);
    }

    /**
     * Subscribes to real-time session updates for a tutor.
     *
     * @param tutorId the tutor user ID
     * @param success callback with updated sorted sessions
     * @param error callback with friendly error
     * @return listener registration for removal
     */
    public ListenerRegistration listenTutorSessions(String tutorId,
                                                    OnSuccessListener<List<Session>> success,
                                                    OnErrorListener error) {
        return db.collection(FirestoreConstants.SESSIONS)
                .whereEqualTo(FirestoreConstants.FIELD_TUTOR_ID, tutorId)
                .addSnapshotListener((snapshot, e) -> {
                    if (e != null) {
                        error.onError(mapError(e));
                        return;
                    }
                    if (snapshot == null) {
                        success.onSuccess(new ArrayList<>());
                        return;
                    }
                    success.onSuccess(toSortedSessions(snapshot));
                });
    }

    /**
     * Subscribes to tutor sessions with raw QuerySnapshot listener.
     */
    public ListenerRegistration listenTutorSessions(String tutorId,
                                                    EventListener<QuerySnapshot> listener) {
        return db.collection(FirestoreConstants.SESSIONS)
                .whereEqualTo(FirestoreConstants.FIELD_TUTOR_ID, tutorId)
                .addSnapshotListener(listener);
    }

    /**
     * Subscribes to pending requests for a tutor.
     */
    public ListenerRegistration listenTutorPending(String tutorId,
                                                   EventListener<QuerySnapshot> listener) {
        return db.collection(FirestoreConstants.SESSIONS)
                .whereEqualTo(FirestoreConstants.FIELD_TUTOR_ID, tutorId)
                .whereEqualTo(FirestoreConstants.FIELD_STATUS, FirestoreConstants.STATUS_PENDING)
                .addSnapshotListener(listener);
    }

    /**
     * Task-based create session API.
     */
    public Task<DocumentReference> createSession(Session session) {
        if (session == null) {
            return Tasks.forException(new IllegalArgumentException("Session is required."));
        }
        prepareSessionForCreate(session);
        DocumentReference sessionRef = db.collection(FirestoreConstants.SESSIONS).document();
        session.setSessionId(sessionRef.getId());

        return db.runTransaction(transaction -> {
            List<DocumentReference> locks = slotLockRefs(session);
            if (locks.isEmpty()) {
                throw new FirebaseFirestoreException(
                        "Session time is required.",
                        FirebaseFirestoreException.Code.INVALID_ARGUMENT);
            }
            for (DocumentReference lockRef : locks) {
                DocumentSnapshot lock = transaction.get(lockRef);
                if (lock.exists()) {
                    throw new FirebaseFirestoreException(
                            "This tutor is already booked at that time.",
                            FirebaseFirestoreException.Code.ALREADY_EXISTS);
                }
            }
            transaction.set(sessionRef, session);
            for (DocumentReference lockRef : locks) {
                transaction.set(lockRef, buildSlotLock(session, lockRef.getId()));
            }
            return sessionRef;
        }).addOnSuccessListener(ref -> createBookingNotification(session));
    }

    /**
     * Creates a new session document in Firestore. The auto-generated document ID
     * is written back to the sessionId field.
     *
     * @param session the Session object to create
     * @param success callback invoked with the new session's document ID
     * @param error   callback invoked with a friendly error message on failure
     */
    public void createSession(Session session,
                              OnSuccessListener<String> success,
                              OnErrorListener error) {
        if (session == null) {
            error.onError("An unexpected error occurred.");
            return;
        }

        if (session.getCreatedAt() == null) {
            session.setCreatedAt(Timestamp.now());
        }
        session.setUpdatedAt(Timestamp.now());
        if (session.getStatus() == null || session.getStatus().trim().isEmpty()) {
            session.setStatus(FirestoreConstants.STATUS_PENDING);
        }

        prepareSessionForCreate(session);
        createSession(session)
                .addOnSuccessListener(docRef -> success.onSuccess(docRef.getId()))
                .addOnFailureListener(e -> {
                    String message = e.getMessage();
                    if (message != null && message.contains("already booked")) {
                        error.onError("This tutor is already booked at that time. Please choose another slot.");
                    } else {
                        error.onError(mapError(e));
                    }
                });
    }

    /**
     * Accepts a pending session by setting status to confirmed.
     */
    public Task<Void> acceptSession(String sessionId) {
        DocumentReference sessionRef = db.collection(FirestoreConstants.SESSIONS).document(sessionId);
        return sessionRef.get().continueWithTask(fetchTask -> {
            if (!fetchTask.isSuccessful()) {
                Exception error = fetchTask.getException();
                if (error != null) throw error;
                throw new IllegalStateException("Failed to load session.");
            }
            DocumentSnapshot snapshot = fetchTask.getResult();
            if (snapshot == null || !snapshot.exists()) {
                throw new IllegalStateException("Session not found.");
            }
            Session session = snapshot.toObject(Session.class);
            if (session != null && (session.getSessionId() == null || session.getSessionId().trim().isEmpty())) {
                session.setSessionId(snapshot.getId());
            }
            return sessionRef.update(
                            FirestoreConstants.FIELD_STATUS, FirestoreConstants.STATUS_CONFIRMED,
                            FirestoreConstants.FIELD_UPDATED_AT, Timestamp.now())
                    .continueWithTask(updateTask -> {
                        if (!updateTask.isSuccessful()) {
                            Exception error = updateTask.getException();
                            if (error != null) throw error;
                            throw new IllegalStateException("Failed to accept session.");
                        }
                        if (session != null) {
                            createSessionAcceptedNotification(session);
                        }
                        return Tasks.forResult(null);
                    });
        });
    }

    /**
     * Declines a session and stores cancellation metadata.
     */
    public Task<Void> declineSession(String sessionId, String reason) {
        DocumentReference sessionRef = db.collection(FirestoreConstants.SESSIONS).document(sessionId);
        return sessionRef.get().continueWithTask(fetchTask -> {
            if (!fetchTask.isSuccessful()) {
                Exception error = fetchTask.getException();
                if (error != null) throw error;
                throw new IllegalStateException("Failed to load session.");
            }
            DocumentSnapshot snapshot = fetchTask.getResult();
            if (snapshot == null || !snapshot.exists()) {
                throw new IllegalStateException("Session not found.");
            }
            Session session = snapshot.toObject(Session.class);
            if (session != null && (session.getSessionId() == null || session.getSessionId().trim().isEmpty())) {
                session.setSessionId(snapshot.getId());
            }
            Map<String, Object> updates = new HashMap<>();
            updates.put(FirestoreConstants.FIELD_STATUS, FirestoreConstants.STATUS_CANCELLED);
            updates.put("cancelledBy", "tutor");
            updates.put("cancelReason", reason != null ? reason : "");
            updates.put("cancellationReason", reason != null ? reason : "");
            updates.put(FirestoreConstants.FIELD_UPDATED_AT, Timestamp.now());
            return sessionRef.update(updates).continueWithTask(updateTask -> {
                if (!updateTask.isSuccessful()) {
                    Exception error = updateTask.getException();
                    if (error != null) throw error;
                    throw new IllegalStateException("Failed to decline session.");
                }
                if (session != null) {
                    createSessionCancelledNotification(session, "tutor", reason);
                    releaseSessionSlotLocks(session);
                }
                return Tasks.forResult(null);
            });
        });
    }

    // /**
    //  * Updates the status of a session.
    //  *
    //  * @param sessionId the session's document ID
    //  * @param status    the new status value
    //  * @param success   callback invoked on success
    //  * @param error     callback invoked with a friendly error message on failure
    //  */
    // public void updateStatus(String sessionId, String status,
    //                          OnSuccessListener<Void> success,
    //                          OnErrorListener error) {
    //     Map<String, Object> updates = new HashMap<>();
    //     updates.put(FirestoreConstants.FIELD_STATUS, status);
    //     updates.put(FirestoreConstants.FIELD_UPDATED_AT, Timestamp.now());

    //     db.collection(FirestoreConstants.SESSIONS)
    //             .document(sessionId)
    //             .update(updates)
    //             .addOnSuccessListener(success::onSuccess)
    //             .addOnFailureListener(e -> error.onError(mapError(e)));
    // }

    /**
     * Updates the status of a session.
     * Rules:
     * 1) cancelled/completed are terminal
     * 2) pending -> confirmed|cancelled
     * 3) confirmed -> active|cancelled
     * 4) active -> completed|cancelled
     *
     * @param sessionId the session document id
     * @param status new target status
     * @param success callback invoked on success
     * @param error callback invoked on friendly error
     */
    public void updateStatus(String sessionId, String status,
                            OnSuccessListener<Void> success,
                            OnErrorListener error) {
        if (sessionId == null || sessionId.trim().isEmpty() || status == null || status.trim().isEmpty()) {
            error.onError("An unexpected error occurred.");
            return;
        }

        db.collection(FirestoreConstants.SESSIONS)
                .document(sessionId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (!doc.exists()) {
                        error.onError("The requested item was not found.");
                        return;
                    }

                    Session existing = doc.toObject(Session.class);
                    if (existing != null
                            && (existing.getSessionId() == null || existing.getSessionId().trim().isEmpty())) {
                        existing.setSessionId(doc.getId());
                    }
                    String current = existing != null ? existing.getStatus() : null;
                    String target = status.trim();

                    if ("cancelled".equals(current) || "completed".equals(current)) {
                        error.onError("This session can no longer be updated.");
                        return;
                    }

                    if (target.equals(current)) {
                        success.onSuccess(null);
                        return;
                    }

                    boolean allowed = false;
                    if ("pending".equals(current)) {
                        allowed = "confirmed".equals(target) || "cancelled".equals(target);
                    } else if ("confirmed".equals(current)) {
                        allowed = "active".equals(target) || "cancelled".equals(target);
                    } else if ("active".equals(current)) {
                        allowed = "completed".equals(target) || "cancelled".equals(target);
                    }

                    if (!allowed) {
                        error.onError("This status change is not allowed.");
                        return;
                    }

                    if (FirestoreConstants.STATUS_COMPLETED.equals(target)) {
                        completeSession(sessionId, success, error);
                        return;
                    }

                    Map<String, Object> updates = new HashMap<>();
                    updates.put(FirestoreConstants.FIELD_STATUS, target);
                    updates.put(FirestoreConstants.FIELD_UPDATED_AT, Timestamp.now());

                    db.collection(FirestoreConstants.SESSIONS)
                            .document(sessionId)
                            .update(updates)
                            .addOnSuccessListener(v -> {
                                if ("confirmed".equals(target)) {
                                    createSessionAcceptedNotification(existing);
                                } else if ("cancelled".equals(target)) {
                                    String cancelledBy = inferCancelledBy(existing);
                                    createSessionCancelledNotification(existing, cancelledBy, "");
                                    releaseSessionSlotLocks(existing);
                                }
                                success.onSuccess(v);
                            })
                            .addOnFailureListener(e -> error.onError(mapError(e)));
                })
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    /**
     * Cancels a session by setting its status to cancelled and recording who cancelled it.
     *
     * @param sessionId   the session's document ID
     * @param cancelledBy the UID of the user who cancelled
     * @param reason      the cancellation reason
     * @param success     callback invoked on success
     * @param error       callback invoked with a friendly error message on failure
     */
    public void cancelSession(String sessionId, String cancelledBy, String reason,
                              OnSuccessListener<Void> success,
                              OnErrorListener error) {
        DocumentReference sessionRef = db.collection(FirestoreConstants.SESSIONS).document(sessionId);
        sessionRef.get()
                .addOnSuccessListener(doc -> {
                    Session session = doc.toObject(Session.class);
                    if (session != null && (session.getSessionId() == null || session.getSessionId().trim().isEmpty())) {
                        session.setSessionId(doc.getId());
                    }
                    Map<String, Object> updates = new HashMap<>();
                    updates.put(FirestoreConstants.FIELD_STATUS, FirestoreConstants.STATUS_CANCELLED);
                    updates.put("cancelledBy", cancelledBy);
                    updates.put("cancelReason", reason);
                    updates.put("cancellationReason", reason);
                    updates.put(FirestoreConstants.FIELD_UPDATED_AT, Timestamp.now());

                    sessionRef.update(updates)
                            .addOnSuccessListener(v -> {
                                if (session != null) {
                                    createSessionCancelledNotification(session, cancelledBy, reason);
                                    releaseSessionSlotLocks(session);
                                }
                                success.onSuccess(v);
                            })
                            .addOnFailureListener(e -> error.onError(mapError(e)));
                })
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    /**
     * Fetches all sessions from Firestore.
     *
     * @param success callback invoked with the list of all sessions
     * @param error   callback invoked with a friendly error message on failure
     */
    public void getAllSessions(OnSuccessListener<List<Session>> success,
                               OnErrorListener error) {
        db.collection(FirestoreConstants.SESSIONS)
                .get()
                .addOnSuccessListener(snapshot -> success.onSuccess(toSortedSessions(snapshot)))
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    /**
     * Updates the status of a session. Alias for {@link #updateStatus(String, String, OnSuccessListener, OnErrorListener)}.
     *
     * @param sessionId the session's document ID
     * @param status    the new status value
     * @param success   callback invoked on success
     * @param error     callback invoked with a friendly error message on failure
     */
    public void updateSessionStatus(String sessionId, String status,
                                    OnSuccessListener<Void> success,
                                    OnErrorListener error) {
        updateStatus(sessionId, status, success, error);
    }

    /**
     * Alias for getSessionsForStudent for ViewModel compatibility.
     *
     * @param studentId the student's UID
     * @param success   callback invoked with the list of sessions
     * @param error     callback invoked with a friendly error message on failure
     */
    public void getSessionsByStudent(String studentId,
                                     OnSuccessListener<List<Session>> success,
                                     OnErrorListener error) {
        getSessionsForStudent(studentId, success, error);
    }

    /**
     * Alias for getSessionsForTutor for ViewModel compatibility.
     *
     * @param tutorId the tutor's UID
     * @param success callback invoked with the list of sessions
     * @param error   callback invoked with a friendly error message on failure
     */
    public void getSessionsByTutor(String tutorId,
                                   OnSuccessListener<List<Session>> success,
                                   OnErrorListener error) {
        getSessionsForTutor(tutorId, success, error);
    }

    /**
     * Fetches a single session by its document ID.
     *
     * @param sessionId the session's document ID
     * @param success   callback invoked with the Session on success
     * @param error     callback invoked with a friendly error message on failure
     */
    public void getSessionById(String sessionId,
                               OnSuccessListener<Session> success,
                               OnErrorListener error) {
        db.collection(FirestoreConstants.SESSIONS)
                .document(sessionId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        Session session = doc.toObject(Session.class);
                        if (session != null) {
                            if (session.getSessionId() == null || session.getSessionId().trim().isEmpty()) {
                                session.setSessionId(doc.getId());
                            }
                            normalizeSessionNames(session);
                        }
                        success.onSuccess(session);
                    } else {
                        error.onError("The requested item was not found.");
                    }
                })
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    /**
     * Atomically pays for a session by deducting from the student's wallet
     * and holding the funds until the tutor marks the session completed.
     *
     * @param sessionId the session document ID
     * @param studentId the student user ID
     * @param tutorId   the tutor user ID
     * @param amount    the payment amount
     * @param onSuccess callback invoked on success
     * @param onError   callback invoked with a friendly error on failure
     */
    public void payForSession(String sessionId, String studentId, String tutorId,
                              double amount,
                              OnSuccessListener<Void> onSuccess,
                              OnErrorListener onError) {
        DocumentReference studentRef = db.collection(FirestoreConstants.USERS).document(studentId);
        DocumentReference sessionRef = db.collection(FirestoreConstants.SESSIONS).document(sessionId);

        db.runTransaction(transaction -> {
            DocumentSnapshot studentDoc = transaction.get(studentRef);
            DocumentSnapshot sessionDoc = transaction.get(sessionRef);

            if (!sessionDoc.exists()) {
                throw new FirebaseFirestoreException(
                        "Session not found",
                        FirebaseFirestoreException.Code.NOT_FOUND);
            }

            Boolean alreadyPaid = sessionDoc.getBoolean(FirestoreConstants.FIELD_IS_PAID);
            if (Boolean.TRUE.equals(alreadyPaid)) {
                throw new FirebaseFirestoreException(
                        "Session already paid",
                        FirebaseFirestoreException.Code.ALREADY_EXISTS);
            }

            Double studentBalance = studentDoc.getDouble("walletBalance");
            if (studentBalance == null) studentBalance = 0.0;

            if (studentBalance < amount) {
                throw new FirebaseFirestoreException(
                        "Insufficient balance",
                        FirebaseFirestoreException.Code.ABORTED);
            }

            transaction.update(studentRef, "walletBalance", studentBalance - amount);

            Map<String, Object> sessionUpdates = new HashMap<>();
            sessionUpdates.put(FirestoreConstants.FIELD_IS_PAID, true);
            sessionUpdates.put(FirestoreConstants.FIELD_PAID_AT, Timestamp.now());
            sessionUpdates.put(FirestoreConstants.FIELD_PAYMENT_STATUS, FirestoreConstants.PAYMENT_HELD);
            sessionUpdates.put(FirestoreConstants.FIELD_STATUS, FirestoreConstants.STATUS_CONFIRMED);
            sessionUpdates.put(FirestoreConstants.FIELD_UPDATED_AT, Timestamp.now());
            transaction.update(sessionRef, sessionUpdates);

            return (Void) null;
        }).addOnSuccessListener(unused -> {
            createTransactionRecord(studentId, FirestoreConstants.TX_SESSION_PAYMENT,
                    amount, "Session payment held until completion", sessionId);
            createTransactionRecord(tutorId, FirestoreConstants.TX_SESSION_EARNING_PENDING,
                    amount, "Pending session earnings", sessionId, FirestoreConstants.STATUS_PENDING, null);
            onSuccess.onSuccess(null);
        }).addOnFailureListener(e -> {
            String msg = e.getMessage();
            if (msg != null && msg.contains("Insufficient")) {
                onError.onError("Insufficient wallet balance. Please top up your wallet.");
            } else {
                onError.onError(mapError(e));
            }
        });
    }

    /**
     * Task-based payment API for ViewModels needing chained listeners.
     */
    public Task<Void> payForSession(String sessionId, String studentId, String tutorId, double amount) {
        DocumentReference studentRef = db.collection(FirestoreConstants.USERS).document(studentId);
        DocumentReference sessionRef = db.collection(FirestoreConstants.SESSIONS).document(sessionId);

        return db.runTransaction(transaction -> {
            DocumentSnapshot studentDoc = transaction.get(studentRef);
            DocumentSnapshot sessionDoc = transaction.get(sessionRef);
            if (!sessionDoc.exists()) {
                throw new FirebaseFirestoreException("Session not found", FirebaseFirestoreException.Code.NOT_FOUND);
            }
            Boolean alreadyPaid = sessionDoc.getBoolean(FirestoreConstants.FIELD_IS_PAID);
            if (Boolean.TRUE.equals(alreadyPaid)) {
                throw new FirebaseFirestoreException("Session already paid", FirebaseFirestoreException.Code.ALREADY_EXISTS);
            }
            Double studentBalance = studentDoc.getDouble("walletBalance");
            double studentBal = studentBalance != null ? studentBalance : 0.0;
            if (studentBal < amount) {
                throw new FirebaseFirestoreException("Insufficient balance", FirebaseFirestoreException.Code.ABORTED);
            }

            transaction.update(studentRef, "walletBalance", studentBal - amount);

            Map<String, Object> updates = new HashMap<>();
            updates.put(FirestoreConstants.FIELD_IS_PAID, true);
            updates.put(FirestoreConstants.FIELD_PAID_AT, FieldValue.serverTimestamp());
            updates.put(FirestoreConstants.FIELD_PAYMENT_STATUS, FirestoreConstants.PAYMENT_HELD);
            updates.put(FirestoreConstants.FIELD_STATUS, FirestoreConstants.STATUS_CONFIRMED);
            updates.put(FirestoreConstants.FIELD_UPDATED_AT, FieldValue.serverTimestamp());
            transaction.update(sessionRef, updates);
            return (Void) null;
        }).addOnSuccessListener(v -> {
            createTransactionRecord(studentId, FirestoreConstants.TX_SESSION_PAYMENT,
                    amount, "Session payment held until completion", sessionId);
            createTransactionRecord(tutorId, FirestoreConstants.TX_SESSION_EARNING_PENDING,
                    amount, "Pending session earnings", sessionId, FirestoreConstants.STATUS_PENDING, null);
        });
    }

    /**
     * Atomically adds funds to the user's wallet balance and records a deposit transaction.
     *
     * @param userId    the user ID
     * @param amount    the amount to add
     * @param onSuccess callback invoked on success
     * @param onError   callback invoked with a friendly error on failure
     */
    public void topUpWallet(String userId, double amount,
                            OnSuccessListener<Void> onSuccess,
                            OnErrorListener onError) {
        if (userId == null || userId.trim().isEmpty() || amount <= 0) {
            onError.onError("An unexpected error occurred.");
            return;
        }

        DocumentReference userRef = db.collection(FirestoreConstants.USERS).document(userId);

        db.runTransaction(transaction -> {
            DocumentSnapshot userDoc = transaction.get(userRef);
            Double balance = userDoc.getDouble("walletBalance");
            if (balance == null) balance = 0.0;
            transaction.update(userRef, "walletBalance", balance + amount);
            return null;
        }).addOnSuccessListener(unused -> {
            createTransactionRecord(userId, FirestoreConstants.TX_DEPOSIT,
                    amount, "Wallet top up", null);
            onSuccess.onSuccess(null);
        }).addOnFailureListener(e -> onError.onError(mapError(e)));
    }

    /**
     * Task-based wallet top-up API.
     */
    public Task<Void> topUpWallet(String userId, double amount) {
        DocumentReference userRef = db.collection(FirestoreConstants.USERS).document(userId);
        return db.runTransaction(transaction -> {
            DocumentSnapshot userDoc = transaction.get(userRef);
            Double balance = userDoc.getDouble("walletBalance");
            double current = balance != null ? balance : 0.0;
            transaction.update(userRef, "walletBalance", current + amount);
            return (Void) null;
        }).addOnSuccessListener(v -> createTransactionRecord(userId,
                FirestoreConstants.TX_DEPOSIT, amount, "Wallet top-up", null));
    }

    /**
     * Requests a simulated wallet payout and records payout history.
     *
     * @param userId  tutor user id
     * @param amount  payout amount
     * @return task completion
     */
    public Task<Void> requestPayout(String userId, double amount) {
        return requestPayout(userId, amount, "Saved payout method");
    }

    public Task<Void> requestPayout(String userId, double amount, String payoutMethodLabel) {
        DocumentReference userRef = db.collection(FirestoreConstants.USERS).document(userId);
        DocumentReference payoutRef = db.collection(FirestoreConstants.PAYOUT_REQUESTS).document();
        final double[] payoutAmount = new double[]{0.0};
        return db.runTransaction(transaction -> {
            DocumentSnapshot userDoc = transaction.get(userRef);
            Double balance = userDoc.getDouble("walletBalance");
            double current = balance != null ? balance : 0.0;
            if (current <= 0 || amount <= 0) {
                throw new FirebaseFirestoreException("No balance available", FirebaseFirestoreException.Code.ABORTED);
            }
            double payout = Math.min(current, amount);
            payoutAmount[0] = payout;
            transaction.update(userRef, "walletBalance", Math.max(0.0, current - payout));
            Map<String, Object> request = new HashMap<>();
            request.put(FirestoreConstants.FIELD_PAYOUT_REQUEST_ID, payoutRef.getId());
            request.put(FirestoreConstants.FIELD_TUTOR_ID, userId);
            request.put(FirestoreConstants.FIELD_AMOUNT, payout);
            request.put(FirestoreConstants.FIELD_STATUS, FirestoreConstants.STATUS_PAID);
            request.put(FirestoreConstants.FIELD_PAYOUT_METHOD_LABEL,
                    payoutMethodLabel != null ? payoutMethodLabel : "Saved payout method");
            request.put(FirestoreConstants.FIELD_PROVIDER_PAYOUT_ID,
                    "SIM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            request.put(FirestoreConstants.FIELD_REQUESTED_AT, Timestamp.now());
            request.put(FirestoreConstants.FIELD_PROCESSED_AT, Timestamp.now());
            request.put(FirestoreConstants.FIELD_CREATED_AT, Timestamp.now());
            request.put(FirestoreConstants.FIELD_UPDATED_AT, Timestamp.now());
            transaction.set(payoutRef, request);
            return (Void) null;
        }).addOnSuccessListener(v -> createTransactionRecord(userId,
                FirestoreConstants.TX_WITHDRAWAL_COMPLETED,
                payoutAmount[0],
                "Simulated payout completed",
                null,
                FirestoreConstants.STATUS_COMPLETED,
                payoutRef.getId()));
    }

    public void getPayoutRequests(String tutorId,
                                  OnSuccessListener<List<PayoutRequest>> onSuccess,
                                  OnErrorListener onError) {
        db.collection(FirestoreConstants.PAYOUT_REQUESTS)
                .whereEqualTo(FirestoreConstants.FIELD_TUTOR_ID, tutorId)
                .get()
                .addOnSuccessListener(snapshot -> onSuccess.onSuccess(toSortedPayoutRequests(snapshot)))
                .addOnFailureListener(e -> onError.onError(mapError(e)));
    }

    /**
     * Returns wallet transactions for a user sorted by most recent first.
     *
     * @param userId user ID
     * @param onSuccess success callback
     * @param onError error callback
     */
    public void getWalletTransactions(String userId,
                                      OnSuccessListener<List<Transaction>> onSuccess,
                                      OnErrorListener onError) {
        db.collection(FirestoreConstants.TRANSACTIONS)
                .whereEqualTo(FirestoreConstants.FIELD_USER_ID, userId)
                .get()
                .addOnSuccessListener(snapshot -> onSuccess.onSuccess(toSortedTransactions(snapshot)))
                .addOnFailureListener(e -> onError.onError(mapError(e)));
    }

    /**
     * Fetches wallet transactions using Google Play services callbacks.
     */
    public void getTransactions(String userId,
                                com.google.android.gms.tasks.OnSuccessListener<List<Transaction>> onSuccess,
                                OnFailureListener onFailure) {
        db.collection(FirestoreConstants.TRANSACTIONS)
                .whereEqualTo(FirestoreConstants.FIELD_USER_ID, userId)
                .get()
                .addOnSuccessListener(snapshot -> onSuccess.onSuccess(toSortedTransactions(snapshot)))
                .addOnFailureListener(onFailure);
    }

    /**
     * Listens to wallet transactions for a user in real time.
     *
     * @param userId user ID
     * @param onSuccess success callback
     * @param onError error callback
     * @return listener registration
     */
    public ListenerRegistration listenWalletTransactions(String userId,
                                                         OnSuccessListener<List<Transaction>> onSuccess,
                                                         OnErrorListener onError) {
        return db.collection(FirestoreConstants.TRANSACTIONS)
                .whereEqualTo(FirestoreConstants.FIELD_USER_ID, userId)
                .addSnapshotListener((snapshot, e) -> {
                    if (e != null) {
                        onError.onError(mapError(e));
                        return;
                    }
                    if (snapshot == null) {
                        onSuccess.onSuccess(new ArrayList<>());
                        return;
                    }
                    onSuccess.onSuccess(toSortedTransactions(snapshot));
                });
    }

    /**
     * Listens to a user's wallet balance in real time.
     *
     * @param userId user ID
     * @param onSuccess success callback
     * @param onError error callback
     * @return listener registration
     */
    public ListenerRegistration listenWalletBalance(String userId,
                                                    OnSuccessListener<Double> onSuccess,
                                                    OnErrorListener onError) {
        return db.collection(FirestoreConstants.USERS)
                .document(userId)
                .addSnapshotListener((snapshot, e) -> {
                    if (e != null) {
                        onError.onError(mapError(e));
                        return;
                    }
                    if (snapshot == null || !snapshot.exists()) {
                        onSuccess.onSuccess(0.0);
                        return;
                    }
                    Double balance = snapshot.getDouble("walletBalance");
                    onSuccess.onSuccess(balance != null ? balance : 0.0);
                });
    }

    /**
     * Listens to wallet document snapshots directly.
     */
    public ListenerRegistration listenWalletBalance(String userId,
                                                    EventListener<DocumentSnapshot> listener) {
        return db.collection(FirestoreConstants.USERS)
                .document(userId)
                .addSnapshotListener(listener);
    }

    /**
     * Task-based cancel API with optional wallet refund flow.
     */
    public Task<Void> cancelSession(String sessionId,
                                    String cancelledBy,
                                    String reason,
                                    boolean doRefund,
                                    String studentId,
                                    String tutorId,
                                    double amount) {
        if (doRefund && amount > 0 && studentId != null && tutorId != null) {
            DocumentReference studentRef = db.collection(FirestoreConstants.USERS).document(studentId);
            DocumentReference sessionRef = db.collection(FirestoreConstants.SESSIONS).document(sessionId);
            return db.runTransaction(transaction -> {
                DocumentSnapshot studentDoc = transaction.get(studentRef);
                DocumentSnapshot sessionDoc = transaction.get(sessionRef);
                if (!sessionDoc.exists()) {
                    throw new FirebaseFirestoreException("Session not found", FirebaseFirestoreException.Code.NOT_FOUND);
                }
                double sb = studentDoc.getDouble("walletBalance") != null ? studentDoc.getDouble("walletBalance") : 0.0;
                transaction.update(studentRef, "walletBalance", sb + amount);
                return (Void) null;
            }).addOnSuccessListener(v -> {
                createTransactionRecord(studentId, FirestoreConstants.TX_REFUND,
                        amount, "Refund - cancelled session", sessionId);
                markPendingEarningStatus(tutorId, sessionId, FirestoreConstants.STATUS_CANCELLED);
                updateSessionCancelled(sessionId, cancelledBy, reason, true);
            });
        }
        return updateSessionCancelled(sessionId, cancelledBy, reason, false);
    }

    /**
     * Update session cancelled and returns the result.
     *
     * @param sessionId the sessionId value
     * @param cancelledBy the cancelledBy value
     * @param reason the reason value
     * @return the Task<Void> value
     */
    private Task<Void> updateSessionCancelled(String sessionId, String cancelledBy, String reason) {
        return updateSessionCancelled(sessionId, cancelledBy, reason, false);
    }

    private Task<Void> updateSessionCancelled(String sessionId,
                                              String cancelledBy,
                                              String reason,
                                              boolean refunded) {
        DocumentReference sessionRef = db.collection(FirestoreConstants.SESSIONS).document(sessionId);
        return sessionRef.get().continueWithTask(fetchTask -> {
            if (!fetchTask.isSuccessful()) {
                Exception error = fetchTask.getException();
                if (error != null) throw error;
                throw new IllegalStateException("Failed to load session.");
            }
            DocumentSnapshot snapshot = fetchTask.getResult();
            if (snapshot == null || !snapshot.exists()) {
                throw new IllegalStateException("Session not found.");
            }
            Session session = snapshot.toObject(Session.class);
            if (session != null && (session.getSessionId() == null || session.getSessionId().trim().isEmpty())) {
                session.setSessionId(snapshot.getId());
            }
            Map<String, Object> updates = new HashMap<>();
            updates.put(FirestoreConstants.FIELD_STATUS, FirestoreConstants.STATUS_CANCELLED);
            updates.put("cancelledBy", cancelledBy);
            updates.put("cancelReason", reason != null ? reason : "");
            updates.put("cancellationReason", reason != null ? reason : "");
            if (refunded) {
                updates.put(FirestoreConstants.FIELD_IS_PAID, false);
                updates.put(FirestoreConstants.FIELD_PAYMENT_STATUS, FirestoreConstants.PAYMENT_REFUNDED);
            }
            updates.put(FirestoreConstants.FIELD_UPDATED_AT, FieldValue.serverTimestamp());
            return sessionRef.update(updates).continueWithTask(updateTask -> {
                if (!updateTask.isSuccessful()) {
                    Exception error = updateTask.getException();
                    if (error != null) throw error;
                    throw new IllegalStateException("Failed to cancel session.");
                }
                if (session != null) {
                    createSessionCancelledNotification(session, cancelledBy, reason);
                    releaseSessionSlotLocks(session);
                }
                return Tasks.forResult(null);
            });
        });
    }

    /**
     * Task-based complete session API.
     */
    public Task<Void> completeSession(String sessionId) {
        return completeSessionAndReleasePayment(sessionId)
                .addOnSuccessListener(session -> {
                    if (session != null && session.isPaid()) {
                        markPendingEarningStatus(session.getTutorId(), session.getSessionId(),
                                FirestoreConstants.STATUS_COMPLETED);
                        createTransactionRecord(session.getTutorId(),
                                FirestoreConstants.TX_SESSION_EARNING_AVAILABLE,
                                session.getTotalAmount(),
                                "Session earnings released",
                                session.getSessionId());
                    }
                })
                .continueWith(task -> {
                    if (!task.isSuccessful()) {
                        Exception error = task.getException();
                        if (error != null) throw error;
                        throw new IllegalStateException("Failed to complete session.");
                    }
                    return null;
                });
    }

    /**
     * Marks review completion on a session.
     */
    public Task<Void> markReviewed(String sessionId) {
        return db.collection(FirestoreConstants.SESSIONS)
                .document(sessionId)
                .update("hasStudentReview", true);
    }

    /**
     * Task-based review creation from map payload.
     */
    public Task<DocumentReference> createReview(Map<String, Object> review) {
        return db.collection(FirestoreConstants.REVIEWS).add(review);
    }

    /**
     * Recomputes tutor average rating and updates tutor profile.
     */
    public void updateTutorRating(String tutorId) {
        db.collection(FirestoreConstants.REVIEWS)
                .whereEqualTo(FirestoreConstants.FIELD_TUTOR_ID, tutorId)
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.isEmpty()) return;
                    double sum = 0;
                    int count = 0;
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        Long rating = doc.getLong(FirestoreConstants.FIELD_RATING);
                        if (rating != null) {
                            sum += rating;
                            count++;
                        }
                    }
                    if (count > 0) {
                        double avg = sum / count;
                        db.collection(FirestoreConstants.TUTOR_PROFILES)
                                .document(tutorId)
                                .update(FirestoreConstants.FIELD_AVERAGE_RATING, avg);
                    }
                });
    }

    /**
     * Cancels a paid session and refunds the student by atomically reversing wallet balances.
     *
     * @param sessionId   the session document ID
     * @param cancelledBy the UID of the cancelling user
     * @param reason      the cancellation reason
     * @param shouldRefund true to refund the student (session was paid)
     * @param studentId   the student user ID
     * @param tutorId     the tutor user ID
     * @param amount      the refund amount
     * @param onSuccess   callback invoked on success
     * @param onError     callback invoked with a friendly error on failure
     */
    public void cancelAndRefund(String sessionId, String cancelledBy, String reason,
                                boolean shouldRefund, String studentId, String tutorId,
                                double amount,
                                OnSuccessListener<Void> onSuccess,
                                OnErrorListener onError) {
        if (!shouldRefund) {
            cancelSession(sessionId, cancelledBy, reason, onSuccess, onError);
            return;
        }

        DocumentReference studentRef = db.collection(FirestoreConstants.USERS).document(studentId);
        DocumentReference sessionRef = db.collection(FirestoreConstants.SESSIONS).document(sessionId);

        db.runTransaction(transaction -> {
            DocumentSnapshot studentDoc = transaction.get(studentRef);
            DocumentSnapshot sessionDoc = transaction.get(sessionRef);

            if (!sessionDoc.exists()) {
                throw new FirebaseFirestoreException(
                        "Session not found",
                        FirebaseFirestoreException.Code.NOT_FOUND);
            }

            Double studentBalance = studentDoc.getDouble("walletBalance");
            if (studentBalance == null) studentBalance = 0.0;

            transaction.update(studentRef, "walletBalance", studentBalance + amount);

            Map<String, Object> updates = new HashMap<>();
            updates.put(FirestoreConstants.FIELD_STATUS, FirestoreConstants.STATUS_CANCELLED);
            updates.put("cancelledBy", cancelledBy);
            updates.put("cancelReason", reason);
            updates.put("cancellationReason", reason);
            updates.put(FirestoreConstants.FIELD_IS_PAID, false);
            updates.put(FirestoreConstants.FIELD_PAYMENT_STATUS, FirestoreConstants.PAYMENT_REFUNDED);
            updates.put(FirestoreConstants.FIELD_UPDATED_AT, Timestamp.now());
            transaction.update(sessionRef, updates);

            return null;
        }).addOnSuccessListener(unused -> {
            createTransactionRecord(studentId, FirestoreConstants.TX_REFUND,
                    amount, "Session refund", sessionId);
            markPendingEarningStatus(tutorId, sessionId, FirestoreConstants.STATUS_CANCELLED);
            getSessionById(sessionId, session -> {
                if (session != null) {
                    createSessionCancelledNotification(session, cancelledBy, reason);
                    releaseSessionSlotLocks(session);
                }
            }, err -> {});
            onSuccess.onSuccess(null);
        }).addOnFailureListener(e -> onError.onError(mapError(e)));
    }

    /**
     * Creates a review document, marks session review fields, then updates tutor rating.
     *
     * @param review review to persist
     * @param onSuccess success callback
     * @param onError error callback
     */
    public void createReview(Review review,
                             OnSuccessListener<Void> onSuccess,
                             OnErrorListener onError) {
        if (review == null
                || review.getTutorId() == null
                || review.getSessionId() == null
                || review.getSessionId().trim().isEmpty()) {
            onError.onError("An unexpected error occurred.");
            return;
        }

        review.setCreatedAt(review.getCreatedAt() != null ? review.getCreatedAt() : Timestamp.now());

        db.collection(FirestoreConstants.REVIEWS)
                .add(review)
                .addOnSuccessListener(ref -> {
                    Map<String, Object> sessionUpdates = new HashMap<>();
                    sessionUpdates.put("studentRating", (double) review.getRating());
                    sessionUpdates.put("studentReview", review.getComment() != null ? review.getComment() : "");
                    sessionUpdates.put("hasStudentReview", true);
                    sessionUpdates.put("reviewedAt", Timestamp.now());
                    sessionUpdates.put(FirestoreConstants.FIELD_UPDATED_AT, Timestamp.now());

                    db.collection(FirestoreConstants.SESSIONS)
                            .document(review.getSessionId())
                            .update(sessionUpdates)
                            .addOnSuccessListener(unused -> updateTutorRating(review.getTutorId(), onSuccess, onError))
                            .addOnFailureListener(e -> onError.onError(mapError(e)));
                })
                .addOnFailureListener(e -> onError.onError(mapError(e)));
    }

    /**
     * Recalculates and updates tutor rating metrics from all tutor reviews.
     *
     * @param tutorId tutor ID
     * @param onSuccess success callback
     * @param onError error callback
     */
    public void updateTutorRating(String tutorId,
                                  OnSuccessListener<Void> onSuccess,
                                  OnErrorListener onError) {
        db.collection(FirestoreConstants.REVIEWS)
                .whereEqualTo(FirestoreConstants.FIELD_TUTOR_ID, tutorId)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<Review> reviews = snapshot.toObjects(Review.class);
                    int totalReviews = reviews != null ? reviews.size() : 0;
                    double sum = 0.0;
                    if (reviews != null) {
                        for (Review item : reviews) {
                            sum += item.getRating();
                        }
                    }

                    double avgRating = totalReviews > 0 ? sum / totalReviews : 0.0;
                    Map<String, Object> updates = new HashMap<>();
                    updates.put(FirestoreConstants.FIELD_AVERAGE_RATING, avgRating);
                    updates.put(FirestoreConstants.FIELD_TOTAL_REVIEWS, totalReviews);
                    updates.put(FirestoreConstants.FIELD_UPDATED_AT, Timestamp.now());

                    db.collection(FirestoreConstants.TUTOR_PROFILES)
                            .document(tutorId)
                            .update(updates)
                            .addOnSuccessListener(onSuccess::onSuccess)
                            .addOnFailureListener(e -> onError.onError(mapError(e)));
                })
                .addOnFailureListener(e -> onError.onError(mapError(e)));
    }

    /**
     * Marks a session as completed and records the completion timestamp.
     *
     * @param sessionId the session document ID
     * @param onSuccess callback invoked on success
     * @param onError   callback invoked with a friendly error on failure
     */
    public void completeSession(String sessionId,
                                OnSuccessListener<Void> onSuccess,
                                OnErrorListener onError) {
        completeSessionAndReleasePayment(sessionId)
                .addOnSuccessListener(session -> {
                    if (session != null && session.isPaid()) {
                        markPendingEarningStatus(session.getTutorId(), session.getSessionId(),
                                FirestoreConstants.STATUS_COMPLETED);
                        createTransactionRecord(session.getTutorId(),
                                FirestoreConstants.TX_SESSION_EARNING_AVAILABLE,
                                session.getTotalAmount(),
                                "Session earnings released",
                                session.getSessionId());
                    }
                    onSuccess.onSuccess(null);
                })
                .addOnFailureListener(e -> onError.onError(mapError(e)));
    }

    private Task<Session> completeSessionAndReleasePayment(String sessionId) {
        DocumentReference sessionRef = db.collection(FirestoreConstants.SESSIONS).document(sessionId);

        return db.runTransaction(transaction -> {
            DocumentSnapshot sessionDoc = transaction.get(sessionRef);
            if (!sessionDoc.exists()) {
                throw new FirebaseFirestoreException("Session not found", FirebaseFirestoreException.Code.NOT_FOUND);
            }

            Session session = sessionDoc.toObject(Session.class);
            if (session == null) {
                throw new FirebaseFirestoreException("Session not found", FirebaseFirestoreException.Code.NOT_FOUND);
            }
            if (session.getSessionId() == null || session.getSessionId().trim().isEmpty()) {
                session.setSessionId(sessionDoc.getId());
            }

            String currentStatus = safe(session.getStatus());
            if (FirestoreConstants.STATUS_COMPLETED.equals(currentStatus)) {
                throw new FirebaseFirestoreException("Session already completed", FirebaseFirestoreException.Code.ALREADY_EXISTS);
            }
            if (FirestoreConstants.STATUS_CANCELLED.equals(currentStatus)) {
                throw new FirebaseFirestoreException("Cancelled sessions cannot be completed", FirebaseFirestoreException.Code.ABORTED);
            }

            String paymentStatus = safe(session.getPaymentStatus());
            boolean shouldRelease = session.isPaid()
                    && session.getTotalAmount() > 0
                    && !FirestoreConstants.PAYMENT_RELEASED.equals(paymentStatus)
                    && !FirestoreConstants.PAYMENT_REFUNDED.equals(paymentStatus);

            Map<String, Object> updates = new HashMap<>();
            updates.put(FirestoreConstants.FIELD_STATUS, FirestoreConstants.STATUS_COMPLETED);
            updates.put(FirestoreConstants.FIELD_COMPLETED_AT, Timestamp.now());
            updates.put(FirestoreConstants.FIELD_UPDATED_AT, Timestamp.now());

            if (shouldRelease) {
                DocumentReference tutorRef = db.collection(FirestoreConstants.USERS)
                        .document(session.getTutorId());
                DocumentSnapshot tutorDoc = transaction.get(tutorRef);
                Double tutorBalance = tutorDoc.getDouble("walletBalance");
                double currentBalance = tutorBalance != null ? tutorBalance : 0.0;
                transaction.update(tutorRef, "walletBalance", currentBalance + session.getTotalAmount());
                updates.put(FirestoreConstants.FIELD_PAYMENT_STATUS, FirestoreConstants.PAYMENT_RELEASED);
                session.setPaymentStatus(FirestoreConstants.PAYMENT_RELEASED);
            } else if (paymentStatus.isEmpty()) {
                updates.put(FirestoreConstants.FIELD_PAYMENT_STATUS, FirestoreConstants.PAYMENT_UNPAID);
                session.setPaymentStatus(FirestoreConstants.PAYMENT_UNPAID);
                session.setPaid(false);
            } else if (!shouldRelease) {
                session.setPaid(false);
            }

            if (!safe(session.getTutorId()).isEmpty()) {
                DocumentReference profileRef = db.collection(FirestoreConstants.TUTOR_PROFILES)
                        .document(session.getTutorId());
                Map<String, Object> profileUpdates = new HashMap<>();
                profileUpdates.put(FirestoreConstants.FIELD_TOTAL_SESSIONS, FieldValue.increment(1));
                if (shouldRelease) {
                    profileUpdates.put(FirestoreConstants.FIELD_TOTAL_EARNINGS,
                            FieldValue.increment(session.getTotalAmount()));
                }
                profileUpdates.put(FirestoreConstants.FIELD_UPDATED_AT, Timestamp.now());
                transaction.set(profileRef, profileUpdates, SetOptions.merge());
            }

            transaction.update(sessionRef, updates);
            return session;
        });
    }

    private void prepareSessionForCreate(Session session) {
        if (session.getCreatedAt() == null) {
            session.setCreatedAt(Timestamp.now());
        }
        session.setUpdatedAt(Timestamp.now());
        if (safe(session.getStatus()).isEmpty()) {
            session.setStatus(FirestoreConstants.STATUS_PENDING);
        }
        if (safe(session.getPaymentStatus()).isEmpty()) {
            session.setPaymentStatus(FirestoreConstants.PAYMENT_UNPAID);
        }
    }

    private List<DocumentReference> slotLockRefs(Session session) {
        List<DocumentReference> refs = new ArrayList<>();
        if (session == null
                || session.getScheduledAt() == null
                || safe(session.getTutorId()).isEmpty()) {
            return refs;
        }
        Calendar start = Calendar.getInstance();
        start.setTime(session.getScheduledAt().toDate());
        start.set(Calendar.SECOND, 0);
        start.set(Calendar.MILLISECOND, 0);
        int duration = Math.max(30, session.getDurationMinutes());
        for (int offset = 0; offset < duration; offset += 30) {
            long bucketMs = start.getTimeInMillis() + offset * 60_000L;
            String lockId = session.getTutorId() + "_" + bucketMs;
            refs.add(db.collection(FirestoreConstants.SLOT_LOCKS).document(lockId));
        }
        return refs;
    }

    private Map<String, Object> buildSlotLock(Session session, String lockId) {
        Map<String, Object> lock = new HashMap<>();
        lock.put("slotLockId", lockId);
        lock.put(FirestoreConstants.FIELD_SESSION_ID, safe(session.getSessionId()));
        lock.put(FirestoreConstants.FIELD_TUTOR_ID, safe(session.getTutorId()));
        lock.put(FirestoreConstants.FIELD_STUDENT_ID, safe(session.getStudentId()));
        lock.put(FirestoreConstants.FIELD_SCHEDULED_AT, session.getScheduledAt());
        lock.put("durationMinutes", session.getDurationMinutes());
        lock.put(FirestoreConstants.FIELD_STATUS, safe(session.getStatus()));
        lock.put(FirestoreConstants.FIELD_CREATED_AT, Timestamp.now());
        return lock;
    }

    private void releaseSessionSlotLocks(Session session) {
        List<DocumentReference> refs = slotLockRefs(session);
        if (refs.isEmpty()) {
            return;
        }
        WriteBatch batch = db.batch();
        for (DocumentReference ref : refs) {
            batch.delete(ref);
        }
        batch.commit();
    }

    private void markPendingEarningStatus(String tutorId, String sessionId, String status) {
        if (safe(tutorId).isEmpty() || safe(sessionId).isEmpty()) {
            return;
        }
        db.collection(FirestoreConstants.TRANSACTIONS)
                .whereEqualTo(FirestoreConstants.FIELD_USER_ID, tutorId)
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot == null || snapshot.isEmpty()) {
                        return;
                    }
                    WriteBatch batch = db.batch();
                    int updates = 0;
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        if (!sessionId.equals(safe(doc.getString(FirestoreConstants.FIELD_SESSION_ID)))
                                || !FirestoreConstants.TX_SESSION_EARNING_PENDING.equals(
                                safe(doc.getString(FirestoreConstants.FIELD_TYPE)))) {
                            continue;
                        }
                        batch.update(doc.getReference(),
                                FirestoreConstants.FIELD_STATUS,
                                status != null ? status : FirestoreConstants.STATUS_COMPLETED);
                        updates++;
                    }
                    if (updates > 0) {
                        batch.commit();
                    }
                });
    }

    /**
     * Creates a transaction record in Firestore. Fire-and-forget — errors are silently ignored.
     *
     * @param userId      the user ID associated with the transaction
     * @param type        the transaction type (payment/deposit/refund/withdrawal)
     * @param amount      the transaction amount
     * @param description a human-readable description
     * @param sessionId   the related session ID, or null
     */
    private void createTransactionRecord(String userId, String type, double amount,
                                         String description, String sessionId) {
        createTransactionRecord(userId, type, amount, description, sessionId,
                FirestoreConstants.STATUS_COMPLETED, null);
    }

    private void createTransactionRecord(String userId, String type, double amount,
                                         String description, String sessionId,
                                         String status, String payoutRequestId) {
        Map<String, Object> tx = new HashMap<>();
        tx.put(FirestoreConstants.FIELD_USER_ID, userId);
        tx.put(FirestoreConstants.FIELD_TYPE, type);
        tx.put(FirestoreConstants.FIELD_AMOUNT, amount);
        tx.put("description", description);
        tx.put(FirestoreConstants.FIELD_STATUS,
                status != null && !status.trim().isEmpty() ? status : FirestoreConstants.STATUS_COMPLETED);
        tx.put(FirestoreConstants.FIELD_SESSION_ID, sessionId != null ? sessionId : "");
        if (payoutRequestId != null && !payoutRequestId.trim().isEmpty()) {
            tx.put(FirestoreConstants.FIELD_PAYOUT_REQUEST_ID, payoutRequestId);
        }
        tx.put(FirestoreConstants.FIELD_CREATED_AT, Timestamp.now());
        db.collection(FirestoreConstants.TRANSACTIONS)
                .add(tx)
                .addOnSuccessListener(ref -> {
                    String transactionId = ref.getId();
                    ref.update(FirestoreConstants.FIELD_TRANSACTION_ID, transactionId);
                    if (!FirestoreConstants.STATUS_PENDING.equals(tx.get(FirestoreConstants.FIELD_STATUS))) {
                        createReceiptForTransaction(transactionId, tx);
                    }
                });
    }

    private void createReceiptForTransaction(String transactionId, Map<String, Object> tx) {
        if (tx == null || transactionId == null || transactionId.trim().isEmpty()) return;
        String userId = safe(tx.get(FirestoreConstants.FIELD_USER_ID) != null
                ? String.valueOf(tx.get(FirestoreConstants.FIELD_USER_ID)) : "");
        if (userId.isEmpty()) return;

        Receipt receipt = new Receipt();
        receipt.setTransactionId(transactionId);
        receipt.setUserId(userId);
        receipt.setType(safe(tx.get(FirestoreConstants.FIELD_TYPE) != null
                ? String.valueOf(tx.get(FirestoreConstants.FIELD_TYPE)) : ""));
        Object amountObj = tx.get(FirestoreConstants.FIELD_AMOUNT);
        receipt.setAmount(amountObj instanceof Number ? ((Number) amountObj).doubleValue() : 0.0);
        receipt.setDescription(safe(tx.get("description") != null ? String.valueOf(tx.get("description")) : ""));
        receipt.setStatus(safe(tx.get(FirestoreConstants.FIELD_STATUS) != null
                ? String.valueOf(tx.get(FirestoreConstants.FIELD_STATUS)) : "completed"));
        receipt.setSessionId(safe(tx.get(FirestoreConstants.FIELD_SESSION_ID) != null
                ? String.valueOf(tx.get(FirestoreConstants.FIELD_SESSION_ID)) : ""));
        Object createdAt = tx.get(FirestoreConstants.FIELD_CREATED_AT);
        if (createdAt instanceof Timestamp) {
            receipt.setCreatedAt((Timestamp) createdAt);
        } else {
            receipt.setCreatedAt(Timestamp.now());
        }
        receiptRepository.createReceipt(receipt);

        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setTitle("Payment receipt available");
        notification.setBody("A receipt has been generated for your recent transaction.");
        notification.setType("payment");
        notification.setRead(false);
        notification.setCreatedAt(Timestamp.now());
        Map<String, String> data = new HashMap<>();
        data.put(FirestoreConstants.FIELD_TRANSACTION_ID, transactionId);
        data.put(FirestoreConstants.FIELD_TYPE, receipt.getType() != null ? receipt.getType() : "");
        data.put(FirestoreConstants.FIELD_SESSION_ID, receipt.getSessionId() != null ? receipt.getSessionId() : "");
        notification.setData(data);
        notificationRepository.createNotification(notification);
    }

    private void createBookingNotification(Session session) {
        if (session == null) return;
        String tutorId = safe(session.getTutorId());
        if (tutorId.isEmpty()) return;

        String studentName = displayName(session.getStudentName(), session.getStudentFirstName(), "A student");
        String subject = safe(session.getSubject());
        String body = studentName + " requested a session"
                + (subject.isEmpty() ? "." : " for " + subject + ".");
        createNotificationForUser(tutorId,
                "New session request",
                body,
                "session_request",
                session,
                null);
    }

    private void createSessionAcceptedNotification(Session session) {
        if (session == null) return;
        String studentId = safe(session.getStudentId());
        if (studentId.isEmpty()) return;

        String tutorName = displayName(session.getTutorName(), session.getTutorFirstName(), "Your tutor");
        String body = tutorName + " accepted your session request.";
        createNotificationForUser(studentId,
                "Session confirmed",
                body,
                "session_confirmed",
                session,
                null);

        markSessionReminderScheduled(session);
    }

    public void createSessionReminderNotifications(Session session) {
        if (session == null) return;

        String subject = safe(session.getSubject());
        String suffix = subject.isEmpty() ? "." : " for " + subject + ".";

        String studentId = safe(session.getStudentId());
        if (!studentId.isEmpty()) {
            String tutorName = displayName(session.getTutorName(), session.getTutorFirstName(), "Your tutor");
            createNotificationForUser(studentId,
                    "Session reminder",
                    "Reminder: your session with " + tutorName + suffix,
                    "session_reminder",
                    session,
                    null);
        }

        String tutorId = safe(session.getTutorId());
        if (!tutorId.isEmpty()) {
            String studentName = displayName(session.getStudentName(), session.getStudentFirstName(), "your student");
            createNotificationForUser(tutorId,
                    "Session reminder",
                    "Reminder: your session with " + studentName + suffix,
                    "session_reminder",
                    session,
                    null);
        }
    }

    private void markSessionReminderScheduled(Session session) {
        if (session == null || safe(session.getSessionId()).isEmpty()) {
            return;
        }
        Map<String, Object> updates = new HashMap<>();
        updates.put("reminderScheduledAt", Timestamp.now());
        updates.put(FirestoreConstants.FIELD_UPDATED_AT, Timestamp.now());
        db.collection(FirestoreConstants.SESSIONS)
                .document(session.getSessionId())
                .update(updates);
    }

    private void createSessionCancelledNotification(Session session, String cancelledBy, String reason) {
        if (session == null) return;
        String actor = safe(cancelledBy).toLowerCase();
        String recipientUserId;
        String title;
        String body;
        if ("tutor".equals(actor)) {
            recipientUserId = safe(session.getStudentId());
            String tutorName = displayName(session.getTutorName(), session.getTutorFirstName(), "Your tutor");
            title = "Session declined";
            body = tutorName + " declined your session request.";
        } else {
            recipientUserId = safe(session.getTutorId());
            String studentName = displayName(session.getStudentName(), session.getStudentFirstName(), "A student");
            title = "Session cancelled";
            body = studentName + " cancelled a session.";
        }
        if (recipientUserId.isEmpty()) return;

        Map<String, String> extra = new HashMap<>();
        extra.put("cancelledBy", actor);
        String safeReason = safe(reason);
        if (!safeReason.isEmpty()) {
            extra.put("reason", safeReason);
        }
        createNotificationForUser(
                recipientUserId,
                title,
                body,
                "session_cancelled",
                session,
                extra);
    }

    private void createNotificationForUser(String userId,
                                           String title,
                                           String body,
                                           String type,
                                           Session session,
                                           Map<String, String> extraData) {
        if (userId == null || userId.trim().isEmpty()) return;
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setTitle(title != null ? title : "");
        notification.setBody(body != null ? body : "");
        notification.setType(type != null ? type : "session");
        notification.setRead(false);
        notification.setCreatedAt(Timestamp.now());

        Map<String, String> data = new HashMap<>();
        if (session != null) {
            data.put("sessionId", safe(session.getSessionId()));
            data.put("status", safe(session.getStatus()));
            data.put("studentId", safe(session.getStudentId()));
            data.put("tutorId", safe(session.getTutorId()));
        }
        if (extraData != null && !extraData.isEmpty()) {
            data.putAll(extraData);
        }
        notification.setData(data);
        notificationRepository.createNotification(notification);
    }

    private String inferCancelledBy(Session session) {
        if (session == null) return "user";
        String uid = safe(getCurrentUserId());
        if (uid.isEmpty()) return "user";
        if (uid.equals(safe(session.getTutorId()))) return "tutor";
        if (uid.equals(safe(session.getStudentId()))) return "student";
        if (uid.equals(safe(session.getParentId()))) return "parent";
        return "user";
    }

    private String displayName(String fullName, String firstName, String fallback) {
        String full = safe(fullName);
        if (!full.isEmpty()) return full;
        String first = safe(firstName);
        if (!first.isEmpty()) return first;
        return fallback != null ? fallback : "";
    }

    private String safe(String value) {
        return value != null ? value.trim() : "";
    }

    /**
     * To sorted sessions and returns the result.
     *
     * @param snapshot the snapshot value
     * @return the List<Session> value
     */
    private List<Session> toSortedSessions(com.google.firebase.firestore.QuerySnapshot snapshot) {
        List<Session> sessions = snapshotToSessions(snapshot);
        sessions.sort((a, b) -> {
            Timestamp ta = a.getScheduledAt();
            Timestamp tb = b.getScheduledAt();
            if (tb == null && ta == null) return 0;
            if (tb == null) return -1;
            if (ta == null) return 1;
            return tb.compareTo(ta);
        });
        return sessions;
    }

    /**
     * Performs snapshot to sessions.
     * @param snapshot the snapshot value
     * @return the resulting value
     */
    private List<Session> snapshotToSessions(com.google.firebase.firestore.QuerySnapshot snapshot) {
        List<Session> list = new ArrayList<>();
        if (snapshot == null) {
            return list;
        }

        for (DocumentSnapshot doc : snapshot.getDocuments()) {
            Session session = doc.toObject(Session.class);
            if (session == null) {
                continue;
            }
            if (session.getSessionId() == null || session.getSessionId().trim().isEmpty()) {
                session.setSessionId(doc.getId());
            }
            normalizeSessionNames(session);
            list.add(session);
        }
        return list;
    }

    /**
     * Performs normalize session names.
     * @param session the session value
     */
    private void normalizeSessionNames(Session session) {
        if (session == null) {
            return;
        }

        String studentName = session.getStudentName();
        if ((studentName == null || studentName.trim().isEmpty())
                && session.getStudentFirstName() != null
                && !session.getStudentFirstName().trim().isEmpty()) {
            String first = session.getStudentFirstName().trim();
            String last = session.getStudentLastName() != null
                    ? session.getStudentLastName().trim() : "";
            session.setStudentName((first + " " + last).trim());
        }

        String tutorName = session.getTutorName();
        if ((tutorName == null || tutorName.trim().isEmpty())
                && session.getTutorFirstName() != null
                && !session.getTutorFirstName().trim().isEmpty()) {
            String first = session.getTutorFirstName().trim();
            String last = session.getTutorLastName() != null
                    ? session.getTutorLastName().trim() : "";
            session.setTutorName((first + " " + last).trim());
        }
    }

    /**
     * To sorted transactions and returns the result.
     *
     * @param snapshot the snapshot value
     * @return the List<Transaction> value
     */
    private List<Transaction> toSortedTransactions(com.google.firebase.firestore.QuerySnapshot snapshot) {
        List<Transaction> transactions = snapshot.toObjects(Transaction.class);
        List<DocumentSnapshot> docs = snapshot.getDocuments();
        for (int i = 0; i < docs.size() && i < transactions.size(); i++) {
            DocumentSnapshot doc = docs.get(i);
            Transaction item = transactions.get(i);
            if (item.getTransactionId() == null || item.getTransactionId().trim().isEmpty()) {
                item.setTransactionId(doc.getId());
            }
        }
        transactions.sort((a, b) -> {
            Timestamp ta = a.getCreatedAt();
            Timestamp tb = b.getCreatedAt();
            if (tb == null && ta == null) return 0;
            if (tb == null) return -1;
            if (ta == null) return 1;
            return tb.compareTo(ta);
        });
        return transactions;
    }

    private List<PayoutRequest> toSortedPayoutRequests(QuerySnapshot snapshot) {
        List<PayoutRequest> requests = snapshot.toObjects(PayoutRequest.class);
        List<DocumentSnapshot> docs = snapshot.getDocuments();
        for (int i = 0; i < docs.size() && i < requests.size(); i++) {
            PayoutRequest request = requests.get(i);
            if (request.getPayoutRequestId() == null
                    || request.getPayoutRequestId().trim().isEmpty()) {
                request.setPayoutRequestId(docs.get(i).getId());
            }
        }
        requests.sort((a, b) -> {
            Timestamp ta = a.getRequestedAt();
            Timestamp tb = b.getRequestedAt();
            if (tb == null && ta == null) return 0;
            if (tb == null) return -1;
            if (ta == null) return 1;
            return tb.compareTo(ta);
        });
        return requests;
    }
}
