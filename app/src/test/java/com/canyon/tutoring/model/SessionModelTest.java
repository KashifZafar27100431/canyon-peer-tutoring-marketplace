package com.canyon.tutoring.model;

import static com.google.common.truth.Truth.assertThat;

import com.google.firebase.Timestamp;

import org.junit.Test;

import java.util.Calendar;

public class SessionModelTest {

    @Test
    public void isPending_statusPending_returnsTrue() {
        Session session = new Session();
        session.setStatus("pending");
        assertThat(session.isPending()).isTrue();
    }

    @Test
    public void isConfirmed_statusConfirmed_returnsTrue() {
        Session session = new Session();
        session.setStatus("confirmed");
        assertThat(session.isConfirmed()).isTrue();
    }

    @Test
    public void isCompleted_statusCompleted_returnsTrue() {
        Session session = new Session();
        session.setStatus("completed");
        assertThat(session.isCompleted()).isTrue();
    }

    @Test
    public void isCancelled_statusCancelled_returnsTrue() {
        Session session = new Session();
        session.setStatus("cancelled");
        assertThat(session.isCancelled()).isTrue();
    }

    @Test
    public void isConfirmedAndPaid_confirmedAndPaid_returnsTrue() {
        Session session = new Session();
        session.setStatus("confirmed");
        session.setPaid(true);
        assertThat(session.isConfirmedAndPaid()).isTrue();
    }

    @Test
    public void isToday_sameDayTimestamp_returnsTrue() {
        Session session = new Session();
        session.setScheduledAt(Timestamp.now());
        assertThat(session.isToday()).isTrue();
    }

    @Test
    public void getFormattedDate_validTimestamp_returnsNonEmpty() {
        Session session = new Session();
        session.setScheduledAt(Timestamp.now());
        assertThat(session.getFormattedDate()).isNotEmpty();
    }

    @Test
    public void getFormattedTime_validTimestamp_returnsNonEmpty() {
        Session session = new Session();
        session.setScheduledAt(Timestamp.now());
        assertThat(session.getFormattedTime()).isNotEmpty();
    }

    @Test
    public void getFormattedEndTime_duration60_advancesOneHour() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 9);
        calendar.set(Calendar.MINUTE, 0);
        Session session = new Session();
        session.setScheduledAt(new Timestamp(calendar.getTime()));
        session.setDurationMinutes(60);

        String start = session.getFormattedTime();
        String end = session.getFormattedEndTime();
        assertThat(end).isNotEqualTo(start);
        assertThat(end).isNotEmpty();
    }

    @Test
    public void getFormattedAmount_totalAmount_returnsCurrencyString() {
        Session session = new Session();
        session.setTotalAmount(45.5);
        assertThat(session.getFormattedAmount()).contains("45.50");
    }

    @Test
    public void getStudentDisplayName_nameMissing_returnsFallback() {
        Session session = new Session();
        session.setStudentName("");
        session.setStudentFirstName("");
        session.setStudentLastName("");
        assertThat(session.getStudentDisplayName()).isEqualTo("Student");
    }

    @Test
    public void getStudentInitials_firstAndLastName_returnsTwoLetters() {
        Session session = new Session();
        session.setStudentFirstName("John");
        session.setStudentLastName("Doe");
        assertThat(session.getStudentInitials()).isEqualTo("JD");
    }

    @Test
    public void getDurationLabel_90minutes_returnsFormattedDuration() {
        Session session = new Session();
        session.setDurationMinutes(90);
        assertThat(session.getDurationLabel()).isEqualTo("1 hr 30 min");
    }
}
