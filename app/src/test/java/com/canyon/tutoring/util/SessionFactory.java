package com.canyon.tutoring.util;

import com.canyon.tutoring.model.Session;
import com.google.firebase.Timestamp;

import java.util.Calendar;

public final class SessionFactory {

    private SessionFactory() {
    }

    public static Session createPendingSession() {
        Session session = baseSession();
        session.setStatus("pending");
        session.setPaid(false);
        return session;
    }

    public static Session createConfirmedUnpaidSession() {
        Session session = baseSession();
        session.setStatus("confirmed");
        session.setPaid(false);
        return session;
    }

    public static Session createConfirmedPaidSession() {
        Session session = baseSession();
        session.setStatus("confirmed");
        session.setPaid(true);
        return session;
    }

    public static Session createCompletedSession() {
        Session session = baseSession();
        session.setStatus("completed");
        session.setPaid(true);
        return session;
    }

    public static Session createCancelledSession() {
        Session session = baseSession();
        session.setStatus("cancelled");
        return session;
    }

    public static Session createSessionWithStudentName(String name) {
        Session session = baseSession();
        session.setStudentName(name);
        return session;
    }

    public static Session createSessionWithNotes(String notes) {
        Session session = baseSession();
        session.setNotes(notes);
        return session;
    }

    public static Session createSessionScheduledAt(Calendar cal) {
        Session session = baseSession();
        session.setScheduledAt(new Timestamp(cal.getTime()));
        return session;
    }

    private static Session baseSession() {
        Session session = new Session();
        session.setSessionId("session-1");
        session.setStudentId("student-1");
        session.setStudentFirstName("Alex");
        session.setStudentLastName("Rivera");
        session.setStudentName("Alex Rivera");
        session.setTutorId("tutor-1");
        session.setTutorFirstName("Mia");
        session.setTutorLastName("Lopez");
        session.setTutorName("Mia Lopez");
        session.setSubject("Math");
        session.setDurationMinutes(60);
        session.setHourlyRate(40.0);
        session.setTotalAmount(40.0);
        session.setPaymentStatus("unpaid");
        session.setNotes("");
        session.setCreatedAt(Timestamp.now());
        session.setUpdatedAt(Timestamp.now());

        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, 1);
        cal.set(Calendar.HOUR_OF_DAY, 10);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        session.setScheduledAt(new Timestamp(cal.getTime()));
        return session;
    }
}
