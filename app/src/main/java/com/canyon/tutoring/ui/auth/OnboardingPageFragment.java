/*
 * OnboardingPageFragment.java
 *
 * Purpose: Single onboarding page displaying image, title, and subtitle
 * Layer:   Fragment
 * Pattern: MVVM
 *
 * User Stories: US-01
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.ui.auth;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.canyon.tutoring.databinding.FragmentOnboardingPageBinding;

/**
 * Fragment that displays a single onboarding page with an image,
 * title, and subtitle. Created via {@link #newInstance(int, String, String)}.
 */
public class OnboardingPageFragment extends Fragment {

    /**
     * Holds the ARG_IMAGE_RES_ID value.
     */
    private static final String ARG_IMAGE_RES_ID = "imageResId";
    /**
     * Holds the ARG_TITLE value.
     */
    private static final String ARG_TITLE = "title";
    /**
     * Holds the ARG_SUBTITLE value.
     */
    private static final String ARG_SUBTITLE = "subtitle";

    /** ViewBinding reference for this fragment layout. */
    /**
     * Holds the binding value.
     */
    private FragmentOnboardingPageBinding binding;

    /**
     * Creates a new instance of OnboardingPageFragment with the given arguments.
     *
     * @param imageResId the drawable resource ID for the page image
     * @param title      the title text
     * @param subtitle   the subtitle text
     * @return a configured OnboardingPageFragment instance
     */
    public static OnboardingPageFragment newInstance(int imageResId, String title, String subtitle) {
        OnboardingPageFragment fragment = new OnboardingPageFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_IMAGE_RES_ID, imageResId);
        args.putString(ARG_TITLE, title);
        args.putString(ARG_SUBTITLE, subtitle);
        fragment.setArguments(args);
        return fragment;
    }

    /**
     * Inflates the onboarding page layout using ViewBinding.
     *
     * @param inflater  the layout inflater
     * @param container the parent view group
     * @param savedInstanceState the saved instance state bundle
     * @return the root view of the fragment
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentOnboardingPageBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    /**
     * Populates the page with image, title, and subtitle from arguments.
     *
     * @param view the fragment root view
     * @param savedInstanceState the saved instance state bundle
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Bundle args = getArguments();
        if (args != null) {
            binding.ivImage.setImageResource(args.getInt(ARG_IMAGE_RES_ID));
            binding.tvTitle.setText(args.getString(ARG_TITLE, ""));
            binding.tvSubtitle.setText(args.getString(ARG_SUBTITLE, ""));
        }
    }

    /**
     * Cleans up the binding reference to prevent memory leaks.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
