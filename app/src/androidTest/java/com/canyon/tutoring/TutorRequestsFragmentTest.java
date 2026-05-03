package com.canyon.tutoring;

import static androidx.fragment.app.testing.FragmentScenario.launchInContainer;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.fragment.app.FragmentFactory;

import com.canyon.tutoring.ui.tutor.TutorRequestsFragment;

import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class TutorRequestsFragmentTest {

    @Test
    public void requestCountSubtitle_isDisplayed() {
        launchInContainer(TutorRequestsFragment.class, null, R.style.Theme_Canyon, (FragmentFactory) null);
        onView(withId(R.id.tvRequestCount)).check(matches(isDisplayed()));
    }

    @Test
    public void requestList_isDisplayed() {
        launchInContainer(TutorRequestsFragment.class, null, R.style.Theme_Canyon, (FragmentFactory) null);
        onView(withId(R.id.rvRequests)).check(matches(isDisplayed()));
    }
}
