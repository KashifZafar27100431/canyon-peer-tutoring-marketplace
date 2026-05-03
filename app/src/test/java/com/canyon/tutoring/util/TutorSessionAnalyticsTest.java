package com.canyon.tutoring.util;

import static com.google.common.truth.Truth.assertThat;

import com.canyon.tutoring.model.Session;
import com.google.firebase.Timestamp;

import org.junit.Test;

import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class TutorSessionAnalyticsTest {

    @Test
    public void countCompletedSessions_onlyCompletedStatusesAreCounted() {
        List<Session> sessions = Arrays.asList(
                session("completed", "student-1", 25.0),
                session("confirmed", "student-2", 40.0),
                session("completed", "student-1", 30.0));

        assertThat(TutorSessionAnalytics.countCompletedSessions(sessions)).isEqualTo(2);
    }

    @Test
    public void estimateCompletedEarnings_usesCompletedSessionsOnly() {
        List<Session> sessions = Arrays.asList(
                session("completed", "student-1", 25.0),
                session("cancelled", "student-2", 40.0),
                session("completed", "student-3", 30.0));

        assertThat(TutorSessionAnalytics.estimateCompletedEarnings(sessions)).isEqualTo(55.0);
    }

    @Test
    public void countActiveStudents_deduplicatesAndIgnoresCancelled() {
        List<Session> sessions = Arrays.asList(
                session("completed", "student-1", 25.0),
                session("confirmed", "student-1", 30.0),
                session("cancelled", "student-2", 40.0),
                session("pending", "student-3", 20.0));

        assertThat(TutorSessionAnalytics.countActiveStudents(sessions)).isEqualTo(2);
    }

    @Test
    public void remindersDueAfterWake_includesSessionsMissedWhileAppSlept() {
        Calendar sleep = Calendar.getInstance();
        sleep.set(2026, Calendar.APRIL, 27, 9, 0, 0);
        Calendar wake = Calendar.getInstance();
        wake.set(2026, Calendar.APRIL, 27, 10, 0, 0);
        Session missed = paidConfirmedAt(2026, Calendar.APRIL, 27, 9, 30);

        List<Session> due = TutorSessionAnalytics.remindersDueAfterWake(
                Arrays.asList(missed), sleep.getTime(), wake.getTime(), 15);

        assertThat(due).containsExactly(missed);
    }

    @Test
    public void remindersDueAfterWake_includesSoonAfterWakeWindow() {
        Calendar sleep = Calendar.getInstance();
        sleep.set(2026, Calendar.APRIL, 27, 9, 0, 0);
        Calendar wake = Calendar.getInstance();
        wake.set(2026, Calendar.APRIL, 27, 10, 0, 0);
        Session soon = paidConfirmedAt(2026, Calendar.APRIL, 27, 10, 10);
        Session later = paidConfirmedAt(2026, Calendar.APRIL, 27, 10, 45);

        List<Session> due = TutorSessionAnalytics.remindersDueAfterWake(
                Arrays.asList(later, soon), sleep.getTime(), wake.getTime(), 15);

        assertThat(due).containsExactly(soon);
    }

    @Test
    public void remindersDueAfterWake_ignoresUnpaidAndCancelledSessions() {
        Calendar sleep = Calendar.getInstance();
        sleep.set(2026, Calendar.APRIL, 27, 9, 0, 0);
        Calendar wake = Calendar.getInstance();
        wake.set(2026, Calendar.APRIL, 27, 10, 0, 0);
        Session unpaid = paidConfirmedAt(2026, Calendar.APRIL, 27, 9, 30);
        unpaid.setPaid(false);
        Session cancelled = paidConfirmedAt(2026, Calendar.APRIL, 27, 9, 45);
        cancelled.setStatus("cancelled");

        List<Session> due = TutorSessionAnalytics.remindersDueAfterWake(
                Arrays.asList(unpaid, cancelled), sleep.getTime(), wake.getTime(), 15);

        assertThat(due).isEmpty();
    }

    private Session session(String status, String studentId, double totalAmount) {
        Session session = new Session();
        session.setStatus(status);
        session.setStudentId(studentId);
        session.setTotalAmount(totalAmount);
        return session;
    }

    private Session paidConfirmedAt(int year, int month, int day, int hour, int minute) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(year, month, day, hour, minute, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Session session = new Session();
        session.setStatus("confirmed");
        session.setPaid(true);
        session.setScheduledAt(new Timestamp(new Date(calendar.getTimeInMillis())));
        return session;
    }
}
