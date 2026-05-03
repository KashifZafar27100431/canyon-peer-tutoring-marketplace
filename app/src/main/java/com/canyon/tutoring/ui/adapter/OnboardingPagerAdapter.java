/*
 * OnboardingPagerAdapter.java
 *
 * Purpose: ViewPager2 adapter for onboarding screens with image, title, and subtitle
 * Layer:   Adapter
 * Pattern: FragmentStateAdapter
 *
 * User Stories: US-01
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.ui.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.canyon.tutoring.R;
import com.canyon.tutoring.ui.auth.OnboardingPageFragment;

/**
 * FragmentStateAdapter for the onboarding ViewPager2 that creates three
 * pages with image, title, and subtitle content for the app introduction.
 */
public class OnboardingPagerAdapter extends FragmentStateAdapter {

    /** Total number of onboarding pages. */
    /**
     * Holds the PAGE_COUNT value.
     */
    private static final int PAGE_COUNT = 3;

    /**
     * Constructs an OnboardingPagerAdapter with the given FragmentActivity.
     *
     * @param activity the hosting FragmentActivity
     */
    public OnboardingPagerAdapter(@NonNull FragmentActivity activity) {
        super(activity);
    }

    /**
     * Creates the onboarding page fragment for the given position.
     *
     * @param position the page index (0-based)
     * @return a configured OnboardingPageFragment instance
     */
    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return OnboardingPageFragment.newInstance(
                        R.drawable.ic_onboarding_1,
                        "Find Expert Tutors",
                        "Browse top-rated tutors in any subject and find the perfect match for your learning needs.");
            case 1:
                return OnboardingPageFragment.newInstance(
                        R.drawable.ic_onboarding_2,
                        "Book Sessions Easily",
                        "Schedule tutoring sessions at times that work for you with just a few taps.");
            case 2:
                return OnboardingPageFragment.newInstance(
                        R.drawable.ic_onboarding_3,
                        "Track Your Progress",
                        "Monitor your learning journey with session history, ratings, and performance analytics.");
            default:
                return OnboardingPageFragment.newInstance(
                        R.drawable.ic_onboarding_1,
                        "Find Expert Tutors",
                        "Browse top-rated tutors in any subject and find the perfect match for your learning needs.");
        }
    }

    /**
     * Returns the total number of onboarding pages.
     *
     * @return the page count (3)
     */
    @Override
    public int getItemCount() {
        return PAGE_COUNT;
    }
}
