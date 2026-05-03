package com.canyon.tutoring;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.canyon.tutoring.ui.auth.RegisterActivity;

import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class RegisterFragmentTest {

    @Test
    public void createAccountButton_isDisplayed() {
        try (ActivityScenario<RegisterActivity> scenario = ActivityScenario.launch(RegisterActivity.class)) {
            onView(withId(R.id.viewPager)).check(matches(isDisplayed()));
        }
    }

    @Test
    public void firstStep_roleCards_areDisplayed() {
        try (ActivityScenario<RegisterActivity> scenario = ActivityScenario.launch(RegisterActivity.class)) {
            onView(withId(R.id.cardStudent)).check(matches(isDisplayed()));
            onView(withId(R.id.cardTutor)).check(matches(isDisplayed()));
        }
    }
}
