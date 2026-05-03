/*
 * RateReviewFragment.java
 *
 * Purpose: Allows students to submit a rating and optional review comment
 * Layer:   Fragment
 * Pattern: MVVM
 *
 * User Stories: US-09, US-15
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

import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.FragmentRateReviewBinding;
import com.canyon.tutoring.model.Review;
import com.canyon.tutoring.viewmodel.RateReviewViewModel;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * Student rating and review screen for completed sessions.
 */
public class RateReviewFragment extends Fragment {

    /** ViewBinding reference for this fragment layout. */
    /**
     * Holds the binding value.
     */
    private FragmentRateReviewBinding binding;
    /**
     * Holds the viewModel value.
     */
    private RateReviewViewModel viewModel;
    /**
     * Holds the sessionId value.
     */
    private String sessionId = "";
    /**
     * Holds the tutorId value.
     */
    private String tutorId = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentRateReviewBinding.inflate(inflater, container, false);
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
        viewModel = new ViewModelProvider(this).get(RateReviewViewModel.class);

        if (getArguments() != null) {
            sessionId = getArguments().getString("sessionId", "");
            tutorId = getArguments().getString("tutorId", "");
        }

        setupUi();
        observeViewModel();
    }

    /**
     * Sets up ui.
     */
    private void setupUi() {
        binding.btnCancel.setOnClickListener(v -> safePopBackStack(v));
        binding.btnSubmit.setOnClickListener(v -> submit());
    }

    /**
     * Performs observe view model.
     */
    private void observeViewModel() {
        viewModel.isLoading().observe(getViewLifecycleOwner(), loading -> {
            if (binding == null) return;
            boolean isLoading = loading != null && loading;
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.btnSubmit.setEnabled(!isLoading);
        });

        viewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null && binding != null) {
                Snackbar.make(binding.getRoot(), error, Snackbar.LENGTH_LONG).show();
            }
        });

        viewModel.getSubmitSuccess().observe(getViewLifecycleOwner(), success -> {
            if (Boolean.TRUE.equals(success) && binding != null) {
                Snackbar.make(binding.getRoot(), R.string.review_submitted, Snackbar.LENGTH_SHORT).show();
                safePopBackStack(binding.getRoot());
            }
        });
    }

    /**
     * Performs submit.
     */
    private void submit() {
        if (binding == null) return;

        if (sessionId.isEmpty() || tutorId.isEmpty()) {
            Snackbar.make(binding.getRoot(), R.string.error_generic, Snackbar.LENGTH_LONG).show();
            return;
        }

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Snackbar.make(binding.getRoot(), R.string.error_auth, Snackbar.LENGTH_LONG).show();
            return;
        }

        float rating = binding.ratingBar.getRating();
        if (rating <= 0f) {
            Snackbar.make(binding.getRoot(), R.string.please_select_rating, Snackbar.LENGTH_SHORT).show();
            return;
        }

        String comment = binding.etReviewComment.getText() != null
                ? binding.etReviewComment.getText().toString().trim() : "";

        Review review = new Review();
        review.setSessionId(sessionId);
        review.setTutorId(tutorId);
        review.setStudentId(user.getUid());
        review.setRating(Math.round(rating));
        review.setComment(comment);
        review.setCreatedAt(Timestamp.now());

        viewModel.submitReview(review);
    }

    /**
     * Pops back stack only when there is a valid previous destination.
     *
     * @param source source view attached to NavController
     */
    private void safePopBackStack(@NonNull View source) {
        NavController navController = Navigation.findNavController(source);
        if (navController.getPreviousBackStackEntry() != null) {
            navController.popBackStack();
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
