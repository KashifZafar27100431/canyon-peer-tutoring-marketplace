package com.canyon.tutoring.util;

import android.content.Context;

import androidx.work.Data;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.canyon.tutoring.model.Session;

import java.util.concurrent.TimeUnit;

public final class SessionReminderScheduler {
    private static final long REMINDER_LEAD_TIME_MS = 60 * 60_000L;

    private SessionReminderScheduler() {
    }

    public static void schedule(Context context, Session session) {
        if (context == null || session == null || session.getScheduledAt() == null
                || session.getSessionId() == null || session.getSessionId().trim().isEmpty()) {
            return;
        }
        long startMs = session.getScheduledAt().toDate().getTime();
        long delayMs = Math.max(0L, startMs - System.currentTimeMillis() - REMINDER_LEAD_TIME_MS);
        Data data = new Data.Builder()
                .putString(SessionReminderWorker.KEY_SESSION_ID, session.getSessionId())
                .build();
        OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(SessionReminderWorker.class)
                .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                .setInputData(data)
                .build();
        WorkManager.getInstance(context.getApplicationContext())
                .enqueueUniqueWork(workName(session.getSessionId()), ExistingWorkPolicy.REPLACE, request);
    }

    public static void cancel(Context context, String sessionId) {
        if (context == null || sessionId == null || sessionId.trim().isEmpty()) {
            return;
        }
        WorkManager.getInstance(context.getApplicationContext())
                .cancelUniqueWork(workName(sessionId));
    }

    private static String workName(String sessionId) {
        return "session-reminder-" + sessionId;
    }
}
