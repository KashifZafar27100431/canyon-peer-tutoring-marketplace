/*
 * StudentAdvisorRecsFragment.java
 *
 * Purpose: Stub screen for advisor-based tutor recommendations
 * Layer:   Fragment
 * Pattern: MVVM
 *
 * User Stories: US-03
 *
 * Outstanding issues:
 *   - Advisor recommendation feed is coming soon
 */
package com.canyon.tutoring.ui.student;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.canyon.tutoring.databinding.FragmentStudentAdvisorRecsBinding;

/**
 * Placeholder destination for advisor recommendations.
 */
public class StudentAdvisorRecsFragment extends Fragment {

    /** ViewBinding reference for this fragment layout. */
    /**
     * Holds the binding value.
     */
    private FragmentStudentAdvisorRecsBinding binding;

    /**
     * Creates and returns the fragment view hierarchy.
     *
     * @param inflater layout inflater
     * @param container parent view group
     * @param savedInstanceState saved state
     * @return root view
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentStudentAdvisorRecsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    /**
     * Called after view creation to attach listeners.
     *
     * @param view root view
     * @param savedInstanceState saved state
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding.btnBack.setOnClickListener(v -> safeNavigateUp());
    }

    /**
     * Navigates up only when a previous entry exists.
     */
    private void safeNavigateUp() {
        if (binding == null) return;
        NavController navController = Navigation.findNavController(binding.getRoot());
        if (navController.getPreviousBackStackEntry() != null) {
            navController.navigateUp();
        }
    }

    /**
     * Clears view binding when the view is destroyed.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
