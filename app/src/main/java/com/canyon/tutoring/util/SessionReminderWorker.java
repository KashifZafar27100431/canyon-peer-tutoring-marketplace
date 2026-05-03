package com.canyon.tutoring.util;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.google.android.gms.tasks.Tasks;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;

import java.util.HashMap;
import java.util.Map;

public class SessionReminderWorker extends Worker {
    public static final String KEY_SESSION_ID = "sessionId";

    public SessionReminderWorker(@NonNull Context context,
                                 @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        String sessionId = getInputData().getString(KEY_SESSION_ID);
        if (sessionId == null || sessionId.trim().isEmpty()) {
            return Result.failure();
        }

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        DocumentReference sessionRef = db.collection(FirestoreConstants.SESSIONS).document(sessionId);
        try {
            DocumentSnapshot session = Tasks.await(sessionRef.get());
            if (!session.exists() || !shouldSendReminder(session)) {
                return Result.success();
            }

            WriteBatch batch = db.batch();
            String subject = safe(session.getString("subject"));
            String suffix = subject.isEmpty() ? "." : " for " + subject + ".";
            String studentId = safe(session.getString(FirestoreConstants.FIELD_STUDENT_ID));
            String tutorId = safe(session.getString(FirestoreConstants.FIELD_TUTOR_ID));
            String studentName = safe(session.getString("studentName"), "your student");
            String tutorName = safe(session.getString("tutorName"), "your tutor");
            Map<String, Object> sessionUpdates = new HashMap<>();

            if (!studentId.isEmpty() && session.get("studentReminderSentAt") == null) {
                batch.set(db.collection(FirestoreConstants.NOTIFICATIONS).document(),
                        notification(studentId,
                                "Session reminder",
                                "Reminder: your session with " + tutorName + suffix,
                                sessionId,
                                tutorId,
                                studentId));
                sessionUpdates.put("studentReminderSentAt", Timestamp.now());
            }

            if (!tutorId.isEmpty() && session.get("tutorReminderSentAt") == null) {
                batch.set(db.collection(FirestoreConstants.NOTIFICATIONS).document(),
                        notification(tutorId,
                                "Session reminder",
                                "Reminder: your session with " + studentName + suffix,
                                sessionId,
                                tutorId,
                                studentId));
                sessionUpdates.put("tutorReminderSentAt", Timestamp.now());
            }

            sessionUpdates.put("reminderLastCheckedAt", Timestamp.now());
            batch.update(sessionRef, sessionUpdates);
            Tasks.await(batch.commit());
            return Result.success();
        } catch (Exception e) {
            return Result.retry();
        }
    }

    private boolean shouldSendReminder(DocumentSnapshot session) {
        String status = safe(session.getString(FirestoreConstants.FIELD_STATUS));
        if (!FirestoreConstants.STATUS_CONFIRMED.equals(status)
                && !FirestoreConstants.STATUS_ACTIVE.equals(status)) {
            return false;
        }
        Boolean paid = session.getBoolean(FirestoreConstants.FIELD_IS_PAID);
        if (!Boolean.TRUE.equals(paid)) {
            return false;
        }
        Timestamp scheduledAt = session.getTimestamp(FirestoreConstants.FIELD_SCHEDULED_AT);
        if (scheduledAt == null) {
            return false;
        }
        long startMs = scheduledAt.toDate().getTime();
        long nowMs = System.currentTimeMillis();
        return startMs >= nowMs - 15 * 60_000L;
    }

    private Map<String, Object> notification(String userId,
                                             String title,
                                             String body,
                                             String sessionId,
                                             String tutorId,
                                             String studentId) {
        Map<String, Object> notification = new HashMap<>();
        notification.put(FirestoreConstants.FIELD_USER_ID, userId);
        notification.put("title", title);
        notification.put("body", body);
        notification.put(FirestoreConstants.FIELD_TYPE, "session_reminder");
        notification.put(FirestoreConstants.FIELD_IS_READ, false);
        notification.put(FirestoreConstants.FIELD_CREATED_AT, Timestamp.now());

        Map<String, String> data = new HashMap<>();
        data.put(FirestoreConstants.FIELD_SESSION_ID, sessionId);
        data.put(FirestoreConstants.FIELD_TUTOR_ID, tutorId);
        data.put(FirestoreConstants.FIELD_STUDENT_ID, studentId);
        notification.put("data", data);
        return notification;
    }

    private String safe(String value) {
        return value != null ? value.trim() : "";
    }

    private String safe(String value, String fallback) {
        String trimmed = safe(value);
        return trimmed.isEmpty() ? fallback : trimmed;
    }
}
