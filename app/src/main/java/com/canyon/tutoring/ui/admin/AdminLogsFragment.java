/*
 * AdminLogsFragment.java
 *
 * Purpose: Placeholder screen for displaying system activity logs
 * Layer:   Fragment
 * Pattern: MVVM
 *
 * User Stories: US-27
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.ui.admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.FragmentAdminLogsBinding;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;

/**
 * Placeholder fragment for the system logs screen. Displays an empty
 * state message indicating no activity logs are available.
 */
public class AdminLogsFragment extends Fragment {

    private FragmentAdminLogsBinding binding;

    /**
     * Inflates the admin logs layout using ViewBinding.
     *
     * @param inflater           the layout inflater
     * @param container          the parent container
     * @param savedInstanceState the saved instance state
     * @return the root view of the fragment
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminLogsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    /**
     * Sets up the UI and shows the empty state since this is a
     * placeholder screen.
     *
     * @param view               the fragment root view
     * @param savedInstanceState the saved instance state
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupUI();
        observeViewModel();
    }

    /**
     * Initializes the RecyclerView and immediately shows the empty state
     * since no log data source is implemented yet.
     */
    private void setupUI() {
        binding.rvLogs.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.shimmerLayout.setVisibility(View.GONE);
        binding.rvLogs.setVisibility(View.GONE);
        binding.layoutEmpty.setVisibility(View.VISIBLE);
    }

    /**
     * Placeholder for future ViewModel observation. Currently no
     * ViewModel is needed for this placeholder screen.
     */
    private void observeViewModel() {
        /* No ViewModel observers needed for placeholder screen */
    }

    /**
     * Displays a user-friendly error message via Snackbar.
     */
    private void showError() {
        Snackbar.make(binding.getRoot(),
                getString(R.string.error_generic), Snackbar.LENGTH_LONG).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
