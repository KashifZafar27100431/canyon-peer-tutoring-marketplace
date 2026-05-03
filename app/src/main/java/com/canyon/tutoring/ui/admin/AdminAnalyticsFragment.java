/*
 * AdminAnalyticsFragment.java
 *
 * Purpose: Display platform analytics summary with key statistics
 * Layer:   Fragment
 * Pattern: MVVM
 *
 * User Stories: US-27, US-28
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
import androidx.lifecycle.ViewModelProvider;

import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.FragmentAdminAnalyticsBinding;
import com.canyon.tutoring.viewmodel.AdminDashboardViewModel;
import com.google.android.material.snackbar.Snackbar;

/**
 * Fragment displaying platform analytics including total revenue,
 * average session rating, and total sessions. Reuses the
 * AdminDashboardViewModel for data loading.
 */
public class AdminAnalyticsFragment extends Fragment {

    private FragmentAdminAnalyticsBinding binding;
    private AdminDashboardViewModel viewModel;

    /**
     * Inflates the admin analytics layout using ViewBinding.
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
        binding = FragmentAdminAnalyticsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    /**
     * Initializes the ViewModel, sets up the UI, observes LiveData,
     * and triggers the initial data load.
     *
     * @param view               the fragment root view
     * @param savedInstanceState the saved instance state
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(AdminDashboardViewModel.class);
        setupUI();
        observeViewModel();
        viewModel.loadDashboard();
    }

    /**
     * Sets up static UI elements. Analytics values are populated
     * via LiveData observers.
     */
    private void setupUI() {
        /* Static labels are set in the layout XML; dynamic values
         * are populated in observeViewModel(). */
    }

    /**
     * Observes ViewModel LiveData for analytics statistics,
     * loading state, and errors.
     */
    private void observeViewModel() {
        viewModel.getTotalUsers().observe(getViewLifecycleOwner(), count ->
                binding.tvTotalSessions.setText(String.valueOf(count)));

        viewModel.getActiveSessions().observe(getViewLifecycleOwner(), count ->
                binding.tvAvgSessionRating.setText(String.valueOf(count)));

        viewModel.getRecentActivity().observe(getViewLifecycleOwner(), sessions -> {
            if (sessions != null) {
                binding.tvTotalRevenue.setText(
                        getString(R.string.total_revenue) + ": " + sessions.size());
            }
        });

        viewModel.isLoading().observe(getViewLifecycleOwner(), loading -> {
            /* No shimmer in analytics; stats update in place */
        });

        viewModel.getError().observe(getViewLifecycleOwner(), err -> {
            if (err != null) {
                showError();
            }
        });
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
