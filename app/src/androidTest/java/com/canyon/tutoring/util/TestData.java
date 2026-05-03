package com.canyon.tutoring.util;

import java.util.Calendar;

public final class TestData {
    public static final String STUDENT_NAME = "Alex Rivera";
    public static final String TUTOR_NAME = "Mia Lopez";
    public static final String SUBJECT = "Math";
    public static final String SESSION_ID = "session-123";
    public static final String TUTOR_ID = "tutor-123";
    public static final String STUDENT_ID = "student-123";
    public static final double HOURLY_RATE = 40.0;
    public static final int DURATION_MINUTES = 60;
    public static final double TOTAL_AMOUNT = 40.0;

    public static final long TODAY_MILLIS;
    public static final long TOMORROW_MILLIS;

    static {
        Calendar today = Calendar.getInstance();
        TODAY_MILLIS = today.getTimeInMillis();
        Calendar tomorrow = Calendar.getInstance();
        tomorrow.add(Calendar.DAY_OF_YEAR, 1);
        TOMORROW_MILLIS = tomorrow.getTimeInMillis();
    }

    private TestData() {
    }
}
