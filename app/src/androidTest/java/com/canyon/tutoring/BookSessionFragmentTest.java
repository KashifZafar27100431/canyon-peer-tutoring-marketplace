package com.canyon.tutoring;

import static androidx.fragment.app.testing.FragmentScenario.launchInContainer;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.Visibility;
import static androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.fragment.app.FragmentFactory;

import com.canyon.tutoring.ui.student.BookSessionFragment;

import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class BookSessionFragmentTest {

    @Test
    public void dateSelectionSection_isDisplayed() {
        launchInContainer(BookSessionFragment.class, null, R.style.Theme_Canyon, (FragmentFactory) null);
        onView(withId(R.id.rvDates)).check(matches(isDisplayed()));
    }

    @Test
    public void timeSelectionSection_isDisplayed() {
        launchInContainer(BookSessionFragment.class, null, R.style.Theme_Canyon, (FragmentFactory) null);
        onView(withId(R.id.rvTimeSlots)).check(matches(withEffectiveVisibility(Visibility.VISIBLE)));
    }

    @Test
    public void continueButton_isDisplayed() {
        launchInContainer(BookSessionFragment.class, null, R.style.Theme_Canyon, (FragmentFactory) null);
        onView(withId(R.id.btnContinue)).check(matches(isDisplayed()));
    }
}
