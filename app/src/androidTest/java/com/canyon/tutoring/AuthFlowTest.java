/*
 * AuthFlowTest.java
 *
 * Purpose: Instrumented tests for authentication flow
 * Layer:   Test
 * Pattern: Espresso
 *
 * User Stories: US-01, US-02
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;

import com.canyon.tutoring.ui.auth.LoginActivity;

import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.Visibility;

/**
 * Instrumented tests for authentication flow.
 */
@RunWith(AndroidJUnit4.class)
@LargeTest
public class AuthFlowTest {

    /**
     * Tests that the login screen loads with email field visible.
     */
    @Test
    public void testLoginScreenLoads() {
        try (ActivityScenario<LoginActivity> scenario = ActivityScenario.launch(LoginActivity.class)) {
            onView(withId(R.id.etEmail)).check(matches(isDisplayed()));
        }
    }

    /**
     * Tests that the Sign Up control is visible on login.
     */
    @Test
    public void testRegisterOpens() {
        try (ActivityScenario<LoginActivity> scenario = ActivityScenario.launch(LoginActivity.class)) {
            onView(withId(R.id.tvSignUp)).check(matches(withEffectiveVisibility(Visibility.VISIBLE)));
        }
    }
}
