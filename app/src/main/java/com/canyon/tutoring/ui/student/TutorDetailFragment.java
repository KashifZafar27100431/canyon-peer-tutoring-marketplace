/*
 * TutorDetailFragment.java
 *
 * Purpose: Display detailed tutor profile with reviews and booking action
 * Layer:   Fragment
 * Pattern: MVVM
 *
 * User Stories: US-04, US-05
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.ui.student;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;
import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.FragmentTutorDetailBinding;
import com.canyon.tutoring.ui.adapter.ReviewAdapter;
import com.canyon.tutoring.util.AvatarUtils;
import com.canyon.tutoring.util.CurrencyUtils;
import com.canyon.tutoring.viewmodel.TutorDetailViewModel;
import com.google.android.material.chip.Chip;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;
import java.util.Locale;

/**
 * Fragment displaying detailed information about a tutor including
 * profile, subjects, rating, bio, availability, and reviews.
 */
public class TutorDetailFragment extends Fragment {

    /** ViewBinding reference for this fragment layout. */
    /**
     * Holds the binding value.
     */
    private FragmentTutorDetailBinding binding;
    /**
     * Holds the viewModel value.
     */
    private TutorDetailViewModel viewModel;
    /**
     * Stores the reviewAdapter instance.
     */
    private ReviewAdapter reviewAdapter;
    /**
     * Holds the tutorId value.
     */
    private String tutorId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentTutorDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    /**
     * On view created.
     *
     * @param view the view value
     * @param savedInstanceState the savedInstanceState value
     */
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(TutorDetailViewModel.class);

        if (getArguments() != null) {
            tutorId = getArguments().getString("tutorId");
        }

        setupUI();
        observeViewModel();

        if (tutorId != null) {
            viewModel.loadTutor(tutorId);
            viewModel.loadReviews(tutorId);
        }
    }

    /**
     * Initializes the reviews RecyclerView and book session button.
     */
    private void setupUI() {
        reviewAdapter = new ReviewAdapter();
        binding.rvReviews.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvReviews.setAdapter(reviewAdapter);

        binding.btnBack.setOnClickListener(v -> safeNavigateUp());

        binding.btnBookSession.setOnClickListener(v -> {
            Bundle args = new Bundle();
            args.putString("tutorId", tutorId);
            safeNavigate(R.id.action_tutorDetail_to_bookSession, args);
        });
    }

    /**
     * Observes tutor profile and reviews LiveData to update the UI.
     */
    private void observeViewModel() {
        viewModel.getTutor().observe(getViewLifecycleOwner(), profile -> {
            if (profile != null) {
                binding.tvName.setText(profile.getDisplayName());
                binding.tvRating.setText(String.format(Locale.US, "%.1f", profile.getAverageRating()));
                binding.tvReviewCount.setText(getString(R.string.review_count_format,
                        profile.getTotalSessions()));
                binding.tvRate.setText(CurrencyUtils.formatCurrency(profile.getHourlyRate()));
                binding.tvBio.setText(profile.getBio());

                if (profile.isAvailable()) {
                    binding.tvAvailability.setText(R.string.available_now);
                } else {
                    binding.tvAvailability.setText(R.string.not_available);
                }

                populateSubjectChips(profile.getSubjects());

                if (profile.getPhotoUrl() != null && !profile.getPhotoUrl().isEmpty()) {
                    binding.ivAvatar.setVisibility(View.VISIBLE);
                    binding.tvAvatar.setVisibility(View.GONE);
                    Glide.with(requireContext())
                            .load(profile.getPhotoUrl())
                            .circleCrop()
                            .into(binding.ivAvatar);
                } else {
                    binding.ivAvatar.setVisibility(View.GONE);
                    binding.tvAvatar.setVisibility(View.VISIBLE);
                    AvatarUtils.setupAvatar(requireContext(), binding.tvAvatar,
                            profile.getDisplayName(), profile.getInitials());
                }
            }
        });

        viewModel.getReviews().observe(getViewLifecycleOwner(), reviews -> {
            boolean empty = reviews == null || reviews.isEmpty();
            binding.rvReviews.setVisibility(empty ? View.GONE : View.VISIBLE);
            if (!empty) {
                reviewAdapter.submitList(reviews);
            }
        });

        viewModel.isLoading().observe(getViewLifecycleOwner(), loading -> {
            // No shimmer in this layout; handled by CoordinatorLayout
        });

        viewModel.getError().observe(getViewLifecycleOwner(), err -> {
            if (err != null) {
                showError();
            }
        });
    }

    /**
     * Populates the subject chip group with chips for each subject.
     *
     * @param subjects the list of subject strings
     */
    private void populateSubjectChips(List<String> subjects) {
        binding.chipGroupSubjects.removeAllViews();
        if (subjects == null) return;
        for (String subject : subjects) {
            Chip chip = new Chip(requireContext());
            chip.setText(subject);
            chip.setClickable(false);
            binding.chipGroupSubjects.addView(chip);
        }
    }

    /**
     * Displays a user-friendly error message via Snackbar.
     */
    private void showError() {
        Snackbar.make(binding.getRoot(),
                getString(R.string.error_generic), Snackbar.LENGTH_LONG).show();
    }

    /**
     * Navigates only when action is available on current destination.
     *
     * @param actionId navigation action ID
     * @param args navigation arguments
     */
    private void safeNavigate(int actionId, @NonNull Bundle args) {
        if (binding == null) return;
        NavController navController = Navigation.findNavController(binding.getRoot());
        if (navController.getCurrentDestination() != null
                && navController.getCurrentDestination().getAction(actionId) != null) {
            navController.navigate(actionId, args);
        }
    }

    /**
     * Navigates back to the tutor list or home entry point that opened the profile.
     */
    private void safeNavigateUp() {
        if (binding == null || !isAdded()) return;
        try {
            NavController navController = Navigation.findNavController(binding.getRoot());
            if (!navController.navigateUp()) {
                navController.popBackStack();
            }
        } catch (IllegalArgumentException | IllegalStateException ignored) {
        }
    }

    @Override
    /**
     * On destroy view.
     */
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
