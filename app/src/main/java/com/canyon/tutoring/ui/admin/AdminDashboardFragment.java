/*
 * AdminDashboardFragment.java
 *
 * Purpose: Display admin dashboard with platform statistics and demo data seeding
 * Layer:   Fragment
 * Pattern: MVVM
 *
 * User Stories: US-27, US-28
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.ui.admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.FragmentAdminDashboardBinding;
import com.canyon.tutoring.model.Session;
import com.canyon.tutoring.ui.adapter.SessionAdapter;
import com.canyon.tutoring.ui.adapter.SessionsAdapter;
import com.canyon.tutoring.ui.auth.LoginActivity;
import com.canyon.tutoring.util.DataSeeder;
import com.canyon.tutoring.util.PrefsHelper;
import com.canyon.tutoring.viewmodel.AdminDashboardViewModel;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;

/**
 * Fragment displaying the admin dashboard with platform statistics
 * (total users, active sessions, pending verifications), a seed demo
 * data button, and a RecyclerView of recent activity.
 */
public class AdminDashboardFragment extends Fragment {

    private FragmentAdminDashboardBinding binding;
    private AdminDashboardViewModel viewModel;
    private SessionAdapter sessionAdapter;

    /**
     * Inflates the admin dashboard layout using ViewBinding.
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
        binding = FragmentAdminDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    /**
     * Initializes the ViewModel, sets up the UI, observes LiveData,
     * and triggers the initial dashboard data load.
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
     * Initializes the RecyclerView for recent activity and sets up
     * the seed demo data button click listener.
     */
    private void setupUI() {
        sessionAdapter = new SessionAdapter(SessionsAdapter.UserRole.READ_ONLY, new SessionAdapter.Listener() {
            @Override
            public void onClick(Session session) {
                /* Session detail navigation not implemented for admin */
            }

            @Override
            public void onCancelClick(Session session) {
                /* Cancel not applicable from admin dashboard */
            }

            @Override
            public void onRateClick(Session session) {
                /* Rate not applicable from admin dashboard */
            }
        });

        binding.rvRecentActivity.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvRecentActivity.setAdapter(sessionAdapter);

        binding.btnSeedData.setOnClickListener(v -> {
            binding.btnSeedData.setEnabled(false);
            viewModel.seedDemoData(new DataSeeder.OnCompleteListener() {
                @Override
                public void onComplete(boolean success, String message) {
                    if (binding == null) return;
                    binding.btnSeedData.setEnabled(true);
                    if (success) {
                        Snackbar.make(binding.getRoot(),
                                getString(R.string.data_seeded), Snackbar.LENGTH_SHORT).show();
                        viewModel.loadDashboard();
                    } else {
                        showError();
                    }
                }
            });
        });

        binding.btnSignOut.setOnClickListener(v -> {
            PrefsHelper.setLastKnownRole(requireContext(), null);
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(requireContext(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    /**
     * Observes ViewModel LiveData for dashboard statistics, recent activity,
     * loading state, and errors.
     */
    private void observeViewModel() {
        viewModel.getTotalUsers().observe(getViewLifecycleOwner(), count ->
                binding.tvTotalUsers.setText(String.valueOf(count)));

        viewModel.getActiveSessions().observe(getViewLifecycleOwner(), count ->
                binding.tvActiveSessions.setText(String.valueOf(count)));

        viewModel.getPendingVerifications().observe(getViewLifecycleOwner(), count ->
                binding.tvPendingVerifications.setText(String.valueOf(count)));

        viewModel.getRecentActivity().observe(getViewLifecycleOwner(), sessions -> {
            if (sessions != null) {
                sessionAdapter.submitList(sessions);
            }
        });

        viewModel.isLoading().observe(getViewLifecycleOwner(), loading ->
                binding.shimmerLayout.setVisibility(loading ? View.VISIBLE : View.GONE));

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
