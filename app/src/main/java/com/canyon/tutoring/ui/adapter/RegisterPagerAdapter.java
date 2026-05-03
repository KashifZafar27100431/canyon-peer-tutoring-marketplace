/*
 * RegisterPagerAdapter.java
 *
 * Purpose: ViewPager2 adapter for multi-step registration flow
 * Layer:   Adapter
 * Pattern: FragmentStateAdapter
 *
 * User Stories: US-02
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.ui.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.canyon.tutoring.ui.auth.RegisterStep1Fragment;
import com.canyon.tutoring.ui.auth.RegisterStep2Fragment;
import com.canyon.tutoring.ui.auth.RegisterStep3Fragment;

/**
 * FragmentStateAdapter for the registration ViewPager2 that creates three
 * step fragments: role selection, personal info, and role-specific setup.
 */
public class RegisterPagerAdapter extends FragmentStateAdapter {

    /** Total number of registration steps. */
    /**
     * Holds the STEP_COUNT value.
     */
    private static final int STEP_COUNT = 3;

    /**
     * Constructs a RegisterPagerAdapter with the given FragmentActivity.
     *
     * @param activity the hosting FragmentActivity
     */
    public RegisterPagerAdapter(@NonNull FragmentActivity activity) {
        super(activity);
    }

    /**
     * Creates the registration step fragment for the given position.
     *
     * @param position the step index (0-based)
     * @return the appropriate registration step Fragment
     */
    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return new RegisterStep1Fragment();
            case 1:
                return new RegisterStep2Fragment();
            case 2:
                return new RegisterStep3Fragment();
            default:
                return new RegisterStep1Fragment();
        }
    }

    /**
     * Returns the total number of registration steps.
     *
     * @return the step count (3)
     */
    @Override
    public int getItemCount() {
        return STEP_COUNT;
    }
}
