package com.canyon.tutoring.util;

import static com.google.common.truth.Truth.assertThat;

import com.canyon.tutoring.model.Session;
import com.google.firebase.Timestamp;

import org.junit.Test;

import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;

public class SessionRecoveryTest {

    @Test
    public void stableSessionIdentity_survivesRecreationWhenFirestoreIdMissingAfterRestart() {
        Session beforeShutdown = sessionWithoutPersistedId();
        Session afterRestart = sessionWithoutPersistedId();

        assertThat(afterRestart.getStableSessionIdentity())
                .isEqualTo(beforeShutdown.getStableSessionIdentity());
    }

    @Test
    public void remindersDueAfterWake_catchesSessionMissedWhileAppWasForceQuit() {
        Calendar quitAt = time(2026, Calendar.MAY, 4, 8, 0);
        Calendar relaunchedAt = time(2026, Calendar.MAY, 4, 9, 20);
        Session missedDuringQuit = paidConfirmedAt(2026, Calendar.MAY, 4, 9, 0);
        Session alreadyCancelled = paidConfirmedAt(2026, Calendar.MAY, 4, 9, 10);
        alreadyCancelled.setStatus("cancelled");

        assertThat(TutorSessionAnalytics.remindersDueAfterWake(
                Arrays.asList(missedDuringQuit, alreadyCancelled),
                quitAt.getTime(),
                relaunchedAt.getTime(),
                15)).containsExactly(missedDuringQuit);
    }

    @Test
    public void remindersDueAfterWake_invalidLifecycleTimesReturnEmptyInsteadOfDuplicateReminder() {
        Calendar wake = time(2026, Calendar.MAY, 4, 9, 0);
        Calendar sleep = time(2026, Calendar.MAY, 4, 10, 0);

        assertThat(TutorSessionAnalytics.remindersDueAfterWake(
                Arrays.asList(paidConfirmedAt(2026, Calendar.MAY, 4, 9, 30)),
                sleep.getTime(),
                wake.getTime(),
                15)).isEmpty();
    }

    private Session sessionWithoutPersistedId() {
        Session session = new Session();
        session.setStudentId("student-1");
        session.setTutorId("tutor-1");
        session.setSubject("Physics");
        session.setDurationMinutes(60);
        session.setScheduledAt(new Timestamp(new Date(1_779_000_000_000L)));
        session.setCreatedAt(new Timestamp(new Date(1_778_900_000_000L)));
        return session;
    }

    private Session paidConfirmedAt(int year, int month, int day, int hour, int minute) {
        Calendar calendar = time(year, month, day, hour, minute);
        Session session = new Session();
        session.setStatus("confirmed");
        session.setPaid(true);
        session.setScheduledAt(new Timestamp(calendar.getTime()));
        return session;
    }

    private Calendar time(int year, int month, int day, int hour, int minute) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(year, month, day, hour, minute, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar;
    }
}
