package com.canyon.tutoring;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.After;
import org.junit.Before;

import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class StudentHomeFragmentTest {
    private ActivityScenario<MainActivity> scenario;

    @Before
    public void signInThenLaunch() throws Exception {
        TestAuthHelper.setRoleOverride("student");
        TestAuthHelper.signInSync(TestAuthHelper.STUDENT_EMAIL);
        scenario = ActivityScenario.launch(MainActivity.class);
        Thread.sleep(3000);
    }

    @After
    public void tearDown() {
        TestAuthHelper.clearRoleOverride();
        if (scenario != null) scenario.close();
        TestAuthHelper.signOut();
    }

    @Test
    public void greetingText_isDisplayed() {
        onView(withId(R.id.tvGreeting)).check(matches(isDisplayed()));
    }

    @Test
    public void walletCard_isDisplayed() {
        onView(withId(R.id.cardWallet)).check(matches(isDisplayed()));
    }

    @Test
    public void findTutorQuickAction_isDisplayed() {
        onView(withId(R.id.layoutTutorCards)).check(matches(isDisplayed()));
    }

    @Test
    public void sessionsQuickAction_isDisplayed() {
        onView(withId(R.id.tvSeeAllSessions)).check(matches(isDisplayed()));
    }
}
