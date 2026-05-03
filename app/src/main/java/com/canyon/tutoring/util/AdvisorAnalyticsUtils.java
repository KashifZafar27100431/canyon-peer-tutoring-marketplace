package com.canyon.tutoring.util;

import com.canyon.tutoring.model.Session;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class AdvisorAnalyticsUtils {
    private AdvisorAnalyticsUtils() {
    }

    public static Map<String, Integer> countSubjects(List<Session> sessions) {
        Map<String, Integer> subjects = new LinkedHashMap<>();
        if (sessions == null) {
            return subjects;
        }
        for (Session session : sessions) {
            if (session == null || session.getSubject() == null || session.getSubject().trim().isEmpty()) {
                continue;
            }
            String subject = session.getSubject().trim();
            subjects.put(subject, subjects.getOrDefault(subject, 0) + 1);
        }
        return subjects;
    }

    public static int countCompletedSessions(List<Session> sessions) {
        int count = 0;
        if (sessions == null) {
            return count;
        }
        for (Session session : sessions) {
            if (session != null && session.isCompleted()) {
                count++;
            }
        }
        return count;
    }

    public static int countUpcomingSessions(List<Session> sessions) {
        int count = 0;
        if (sessions == null) {
            return count;
        }
        for (Session session : sessions) {
            if (session != null && session.isUpcoming()) {
                count++;
            }
        }
        return count;
    }

    public static double totalTutoringHours(List<Session> sessions) {
        int minutes = 0;
        if (sessions != null) {
            for (Session session : sessions) {
                if (session != null && !session.isCancelled()) {
                    minutes += Math.max(0, session.getDurationMinutes());
                }
            }
        }
        return minutes / 60.0;
    }

    public static List<String> topSubjects(List<Session> sessions, int limit) {
        List<Map.Entry<String, Integer>> entries = new ArrayList<>(countSubjects(sessions).entrySet());
        entries.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));
        List<String> result = new ArrayList<>();
        int max = Math.max(0, limit);
        for (int i = 0; i < entries.size() && i < max; i++) {
            result.add(entries.get(i).getKey());
        }
        return result;
    }
}
