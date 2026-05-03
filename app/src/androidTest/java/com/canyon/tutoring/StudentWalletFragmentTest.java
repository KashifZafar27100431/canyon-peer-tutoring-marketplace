package com.canyon.tutoring;

import static androidx.fragment.app.testing.FragmentScenario.launchInContainer;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.fragment.app.FragmentFactory;

import com.canyon.tutoring.ui.student.StudentWalletFragment;

import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class StudentWalletFragmentTest {

    @Test
    public void balanceAmount_isDisplayed() {
        launchInContainer(StudentWalletFragment.class, null, R.style.Theme_Canyon, (FragmentFactory) null);
        onView(withId(R.id.tvBalance)).check(matches(isDisplayed()));
    }

    @Test
    public void addFundsButton_isDisplayed() {
        launchInContainer(StudentWalletFragment.class, null, R.style.Theme_Canyon, (FragmentFactory) null);
        onView(withId(R.id.btnAddFunds)).check(matches(isDisplayed()));
    }

    @Test
    public void transactionList_isDisplayed() {
        launchInContainer(StudentWalletFragment.class, null, R.style.Theme_Canyon, (FragmentFactory) null);
        onView(withId(R.id.rvTransactions)).check(matches(isDisplayed()));
    }
}
