package com.canyon.tutoring.util;

import static com.google.common.truth.Truth.assertThat;

import com.canyon.tutoring.model.Session;
import com.canyon.tutoring.model.TutorProfile;
import com.google.firebase.Timestamp;

import org.junit.Test;

import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TutorAvailabilityPlannerTest {

    @Test
    public void normalizeAvailability_trimsDaysSlotsAndRemovesDuplicates() {
        Map<String, List<String>> availability = new HashMap<>();
        availability.put(" monday ", Arrays.asList(" 9:00 AM", "9:00 AM ", "", null, "10:00  AM"));

        Map<String, List<String>> normalized = TutorAvailabilityPlanner.normalizeAvailability(availability);

        assertThat(normalized).containsKey("Mon");
        assertThat(normalized.get("Mon")).containsExactly("9:00 AM", "10:00 AM").inOrder();
    }

    @Test
    public void openSlotsForDay_confirmedSessionBlocksMatchingSlot() {
        Map<String, List<String>> availability = new HashMap<>();
        availability.put("Monday", Arrays.asList("9:00 AM", "10:00 AM"));
        Session booked = sessionOn(Calendar.MONDAY, 9, 0, "confirmed");

        List<String> openSlots = TutorAvailabilityPlanner.openSlotsForDay(
                "monday", availability, Arrays.asList(booked));

        assertThat(openSlots).containsExactly("10:00 AM");
    }

    @Test
    public void openSlotsForDay_cancelledSessionDoesNotBlockSlot() {
        Map<String, List<String>> availability = new HashMap<>();
        availability.put("Monday", Arrays.asList("9:00 AM"));
        Session cancelled = sessionOn(Calendar.MONDAY, 9, 0, "cancelled");

        List<String> openSlots = TutorAvailabilityPlanner.openSlotsForDay(
                "Monday", availability, Arrays.asList(cancelled));

        assertThat(openSlots).containsExactly("9:00 AM");
    }

    @Test
    public void openSlotsForDate_overlappingConfirmedSessionBlocksCoveredStartTimes() {
        Calendar date = future(Calendar.MONDAY, 9, 0);
        TutorProfile tutor = new TutorProfile();
        Map<String, List<String>> availability = new HashMap<>();
        availability.put("Mon", Arrays.asList("9:00 AM", "9:30 AM", "10:00 AM", "10:30 AM"));
        tutor.setAvailability(availability);

        Session booked = new Session();
        Calendar bookedAt = (Calendar) date.clone();
        bookedAt.set(Calendar.HOUR_OF_DAY, 9);
        bookedAt.set(Calendar.MINUTE, 30);
        booked.setScheduledAt(new Timestamp(bookedAt.getTime()));
        booked.setDurationMinutes(60);
        booked.setStatus("confirmed");

        List<String> openSlots = TutorAvailabilityPlanner.openSlotsForDate(
                date, tutor, Arrays.asList(booked), 60);

        assertThat(openSlots).containsExactly("10:30 AM");
    }

    @Test
    public void openSlotsForDate_availabilityExceptionBlocksSpecificCalendarDateOnly() {
        Calendar monday = future(Calendar.MONDAY, 11, 0);
        Calendar nextMonday = (Calendar) monday.clone();
        nextMonday.add(Calendar.DAY_OF_YEAR, 7);

        TutorProfile tutor = new TutorProfile();
        Map<String, List<String>> availability = new HashMap<>();
        availability.put("Mon", Arrays.asList("11:00 AM"));
        tutor.setAvailability(availability);

        Map<String, List<String>> exceptions = new HashMap<>();
        exceptions.put(TutorAvailabilityPlanner.dateKey(monday), Arrays.asList("11:00 AM"));
        tutor.setAvailabilityExceptions(exceptions);

        assertThat(TutorAvailabilityPlanner.openSlotsForDate(monday, tutor, null, 60)).isEmpty();
        assertThat(TutorAvailabilityPlanner.openSlotsForDate(nextMonday, tutor, null, 60))
                .containsExactly("11:00 AM");
    }

    @Test
    public void openSlotsForDate_completedAndCancelledSessionsDoNotBlockFutureBooking() {
        Calendar date = future(Calendar.TUESDAY, 13, 0);
        TutorProfile tutor = new TutorProfile();
        Map<String, List<String>> availability = new HashMap<>();
        availability.put("Tue", Arrays.asList("1:00 PM"));
        tutor.setAvailability(availability);

        Session completed = sessionAt(date, "completed");
        Session cancelled = sessionAt(date, "cancelled");

        List<String> openSlots = TutorAvailabilityPlanner.openSlotsForDate(
                date, tutor, Arrays.asList(completed, cancelled), 60);

        assertThat(openSlots).containsExactly("1:00 PM");
    }

    private Session sessionOn(int dayOfWeek, int hour, int minute, String status) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_WEEK, dayOfWeek);
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        Session session = new Session();
        session.setScheduledAt(new Timestamp(calendar.getTime()));
        session.setStatus(status);
        return session;
    }

    private Session sessionAt(Calendar calendar, String status) {
        Session session = new Session();
        session.setScheduledAt(new Timestamp(calendar.getTime()));
        session.setDurationMinutes(60);
        session.setStatus(status);
        return session;
    }

    private Calendar future(int dayOfWeek, int hour, int minute) {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_YEAR, 7);
        while (calendar.get(Calendar.DAY_OF_WEEK) != dayOfWeek) {
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar;
    }
}
