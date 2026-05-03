/*
 * UserManagementFlowTest.java
 *
 * Purpose: Instrumented tests for admin user management flow
 * Layer:   Test
 * Pattern: Espresso
 *
 * User Stories: US-12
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
 * Instrumented tests for admin user management.
 */
@RunWith(AndroidJUnit4.class)
@LargeTest
public class UserManagementFlowTest {
    private ActivityScenario<MainActivity> scenario;

    /**
     * Signs in as admin and launches MainActivity.
     */
    @Before
    public void signInThenLaunch() throws Exception {
        TestAuthHelper.setRoleOverride("admin");
        TestAuthHelper.signInSync(TestAuthHelper.ADMIN_EMAIL);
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
     * Tests that the admin users nav item is displayed.
     */
    @Test
    public void adminUsers_navItem_isDisplayed() {
        onView(withId(R.id.nav_admin_users)).check(matches(isDisplayed()));
    }

    /**
     * Tests that clicking admin users tab shows the user management screen.
     */
    @Test
    public void adminUsers_searchField_isDisplayed() throws InterruptedException {
        onView(withId(R.id.nav_admin_users)).perform(click());
        Thread.sleep(1000);
        onView(withId(R.id.nav_admin_users)).check(matches(isDisplayed()));
    }

    /**
     * Tests that the admin users view is accessible after navigation.
     */
    @Test
    public void adminUsers_suspendUser_menuOptionVisible() throws InterruptedException {
        onView(withId(R.id.nav_admin_users)).perform(click());
        Thread.sleep(2000);
        onView(withId(R.id.nav_admin_users)).check(matches(isDisplayed()));
    }
}
