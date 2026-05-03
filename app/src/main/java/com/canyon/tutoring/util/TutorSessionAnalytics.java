package com.canyon.tutoring.util;

import com.canyon.tutoring.model.Session;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class TutorSessionAnalytics {
    private TutorSessionAnalytics() {
    }

    public static int countCompletedSessions(List<Session> sessions) {
        int count = 0;
        for (Session session : safe(sessions)) {
            if (session != null && session.isCompleted()) {
                count++;
            }
        }
        return count;
    }

    public static double estimateCompletedEarnings(List<Session> sessions) {
        double total = 0.0;
        for (Session session : safe(sessions)) {
            if (session != null && session.isCompleted()) {
                total += session.getTotalAmount();
            }
        }
        return total;
    }

    public static int countActiveStudents(List<Session> sessions) {
        Set<String> studentIds = new HashSet<>();
        for (Session session : safe(sessions)) {
            if (session != null && !session.isCancelled()
                    && session.getStudentId() != null
                    && !session.getStudentId().trim().isEmpty()) {
                studentIds.add(session.getStudentId());
            }
        }
        return studentIds.size();
    }

    public static List<Session> remindersDueAfterWake(List<Session> sessions,
                                                       Date sleptAt,
                                                       Date wokeAt,
                                                       int reminderWindowMinutes) {
        List<Session> due = new ArrayList<>();
        if (sleptAt == null || wokeAt == null || !wokeAt.after(sleptAt)) {
            return due;
        }
        Calendar wakeWindowEnd = Calendar.getInstance();
        wakeWindowEnd.setTime(wokeAt);
        wakeWindowEnd.add(Calendar.MINUTE, reminderWindowMinutes);

        for (Session session : safe(sessions)) {
            if (session == null || session.getScheduledAt() == null || !session.isConfirmedAndPaid()) {
                continue;
            }
            Date scheduledAt = session.getScheduledAt().toDate();
            boolean becameDueWhileAsleep = !scheduledAt.before(sleptAt) && !scheduledAt.after(wokeAt);
            boolean dueSoonAfterWake = scheduledAt.after(wokeAt) && !scheduledAt.after(wakeWindowEnd.getTime());
            if (becameDueWhileAsleep || dueSoonAfterWake) {
                due.add(session);
            }
        }
        due.sort((a, b) -> a.getScheduledAt().compareTo(b.getScheduledAt()));
        return due;
    }

    private static List<Session> safe(List<Session> sessions) {
        return sessions != null ? sessions : new ArrayList<>();
    }
}
