/*
 * TutorVerificationFragment.java
 *
 * Purpose: Admin screen for verifying or rejecting tutor applications
 * Layer:   Fragment
 * Pattern: MVVM
 *
 * User Stories: US-31, US-32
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
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.FragmentTutorVerificationBinding;
import com.canyon.tutoring.model.TutorProfile;
import com.canyon.tutoring.ui.adapter.TutorCardAdapter;
import com.canyon.tutoring.viewmodel.AdminVerificationViewModel;
import com.google.android.material.snackbar.Snackbar;

/**
 * Fragment displaying a list of unverified tutors for admin review,
 * with approve and reject actions.
 */
public class TutorVerificationFragment extends Fragment {

    private FragmentTutorVerificationBinding binding;
    private AdminVerificationViewModel viewModel;
    private TutorCardAdapter adapter;

    /** {@inheritDoc} */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentTutorVerificationBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    /** {@inheritDoc} */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(AdminVerificationViewModel.class);

        setupRecyclerView();
        observeViewModel();
        viewModel.loadUnverifiedTutors();
    }

    /**
     * Sets up the tutor list RecyclerView.
     */
    private void setupRecyclerView() {
        adapter = new TutorCardAdapter(new TutorCardAdapter.Listener() {
            @Override
            public void onClick(TutorProfile tutor) {
                showVerificationDialog(tutor);
            }

            @Override
            public void onBookClick(TutorProfile tutor) {
                // Not applicable for admin verification
            }
        });
        binding.rvTutors.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvTutors.setAdapter(adapter);
    }

    /**
     * Shows a dialog to verify or reject a tutor.
     *
     * @param tutor the tutor profile to review
     */
    private void showVerificationDialog(TutorProfile tutor) {
        if (tutor == null || tutor.getTutorId() == null) return;

        String name = tutor.getDisplayName() != null ? tutor.getDisplayName() : "";
        new AlertDialog.Builder(requireContext())
                .setTitle(getString(R.string.tutor_verification))
                .setMessage(getString(R.string.verify_tutor_prompt, name))
                .setPositiveButton(R.string.approve, (dialog, which) ->
                        viewModel.verifyTutor(tutor.getTutorId()))
                .setNegativeButton(R.string.reject, (dialog, which) ->
                        viewModel.rejectTutor(tutor.getTutorId()))
                .setNeutralButton(R.string.cancel, null)
                .show();
    }

    /**
     * Observes ViewModel LiveData and updates the UI.
     */
    private void observeViewModel() {
        viewModel.getUnverifiedTutors().observe(getViewLifecycleOwner(), tutors -> {
            boolean empty = tutors == null || tutors.isEmpty();
            binding.rvTutors.setVisibility(empty ? View.GONE : View.VISIBLE);
            binding.layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            if (!empty) {
                adapter.submitList(tutors);
            }
        });

        viewModel.isLoading().observe(getViewLifecycleOwner(), loading ->
                binding.shimmerLayout.setVisibility(loading ? View.VISIBLE : View.GONE));

        viewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                Snackbar.make(binding.getRoot(),
                        getString(R.string.error_generic), Snackbar.LENGTH_LONG).show();
            }
        });
    }

    /** {@inheritDoc} */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
