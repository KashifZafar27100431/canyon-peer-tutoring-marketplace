package com.canyon.tutoring.util;

import static com.google.common.truth.Truth.assertThat;

import com.canyon.tutoring.model.Session;

import org.junit.Test;

import java.util.Arrays;
import java.util.Map;

public class AdvisorAnalyticsUtilsTest {

    @Test
    public void countSubjects_groupsStudentTutoringSubjects() {
        Map<String, Integer> counts = AdvisorAnalyticsUtils.countSubjects(Arrays.asList(
                session("Math", "completed", 60),
                session("Chemistry", "confirmed", 30),
                session("Math", "cancelled", 60)));

        assertThat(counts).containsEntry("Math", 2);
        assertThat(counts).containsEntry("Chemistry", 1);
    }

    @Test
    public void totalTutoringHours_ignoresCancelledSessions() {
        double hours = AdvisorAnalyticsUtils.totalTutoringHours(Arrays.asList(
                session("Math", "completed", 60),
                session("Physics", "confirmed", 30),
                session("Chemistry", "cancelled", 120)));

        assertThat(hours).isEqualTo(1.5);
    }

    @Test
    public void topSubjects_ordersByFrequency() {
        assertThat(AdvisorAnalyticsUtils.topSubjects(Arrays.asList(
                session("Writing", "completed", 30),
                session("Math", "completed", 30),
                session("Math", "completed", 30)), 1))
                .containsExactly("Math");
    }

    private Session session(String subject, String status, int durationMinutes) {
        Session session = new Session();
        session.setSubject(subject);
        session.setStatus(status);
        session.setDurationMinutes(durationMinutes);
        return session;
    }
}
