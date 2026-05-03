/*
 * BookingFlowTest.java
 *
 * Purpose: Instrumented tests for booking flow
 * Layer:   Test
 * Pattern: Espresso
 *
 * User Stories: US-05
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.action.ViewActions.click;

/**
 * Instrumented tests for the student booking flow.
 */
@RunWith(AndroidJUnit4.class)
@LargeTest
public class BookingFlowTest {
    private ActivityScenario<MainActivity> scenario;

    /**
     * Signs in as a student and launches MainActivity.
     */
    @Before
    public void signInThenLaunch() throws Exception {
        TestAuthHelper.setRoleOverride("student");
        TestAuthHelper.signInSync(TestAuthHelper.STUDENT_EMAIL);
        scenario = ActivityScenario.launch(MainActivity.class);
        Thread.sleep(3000);
    }

    /**
     * Cleans up test state.
     */
    @After
    public void tearDown() {
        TestAuthHelper.clearRoleOverride();
        if (scenario != null) scenario.close();
        TestAuthHelper.signOut();
    }

    /**
     * Tests that the Find Tutor navigation item is displayed.
     */
    @Test
    public void findTutorNav_isDisplayed() {
        onView(withId(R.id.nav_find_tutor)).check(matches(isDisplayed()));
    }

    /**
     * Tests that the sessions navigation item is accessible.
     */
    @Test
    public void sessionsList_isAccessible() throws InterruptedException {
        onView(withId(R.id.nav_sessions)).perform(click());
        Thread.sleep(1000);
        onView(withId(R.id.nav_sessions)).check(matches(isDisplayed()));
    }
}
