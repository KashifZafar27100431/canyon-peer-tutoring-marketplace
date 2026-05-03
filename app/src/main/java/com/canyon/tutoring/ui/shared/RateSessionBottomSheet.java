/*
 * RateSessionBottomSheet.java
 *
 * Purpose: Bottom sheet dialog for rating and reviewing a completed session
 * Layer:   Fragment
 * Pattern: BottomSheetDialogFragment
 *
 * User Stories: US-15, US-16
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.ui.shared;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.BottomSheetRateSessionBinding;
import com.canyon.tutoring.model.Review;
import com.canyon.tutoring.repository.ReviewRepository;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import com.google.firebase.Timestamp;

/**
 * Bottom sheet dialog allowing a student to rate and review a completed session.
 */
public class RateSessionBottomSheet extends BottomSheetDialogFragment {

    private static final String ARG_SESSION_ID = "sessionId";
    private static final String ARG_TUTOR_ID = "tutorId";

    private BottomSheetRateSessionBinding binding;
    private final ReviewRepository reviewRepository = new ReviewRepository();

    /**
     * Creates a new instance of RateSessionBottomSheet.
     *
     * @param sessionId the session to rate
     * @param tutorId   the tutor being reviewed
     * @return a configured instance
     */
    public static RateSessionBottomSheet newInstance(String sessionId, String tutorId) {
        RateSessionBottomSheet sheet = new RateSessionBottomSheet();
        Bundle args = new Bundle();
        args.putString(ARG_SESSION_ID, sessionId);
        args.putString(ARG_TUTOR_ID, tutorId != null ? tutorId : "");
        sheet.setArguments(args);
        return sheet;
    }

    /** {@inheritDoc} */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = BottomSheetRateSessionBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    /** {@inheritDoc} */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.btnCancel.setOnClickListener(v -> dismiss());
        binding.btnSubmit.setOnClickListener(v -> submitReview());
    }

    /**
     * Submits the review to Firestore.
     */
    private void submitReview() {
        float rating = binding.ratingBar.getRating();
        if (rating == 0) {
            Snackbar.make(binding.getRoot(),
                    getString(R.string.error_generic), Snackbar.LENGTH_SHORT).show();
            return;
        }

        String sessionId = getArguments() != null
                ? getArguments().getString(ARG_SESSION_ID) : null;
        String tutorId = getArguments() != null
                ? getArguments().getString(ARG_TUTOR_ID) : null;
        if (sessionId == null) {
            dismiss();
            return;
        }
        if (tutorId == null || tutorId.isEmpty()) {
            Snackbar.make(binding.getRoot(),
                    getString(R.string.error_generic), Snackbar.LENGTH_SHORT).show();
            return;
        }

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            dismiss();
            return;
        }

        String comment = binding.etComment.getText() != null
                ? binding.etComment.getText().toString().trim() : "";

        Review review = new Review();
        review.setSessionId(sessionId);
        review.setTutorId(tutorId);
        review.setStudentId(user.getUid());
        review.setRating((int) rating);
        review.setComment(comment);
        review.setCreatedAt(Timestamp.now());

        binding.btnSubmit.setEnabled(false);

        reviewRepository.addReview(review,
                aVoid -> {
                    if (getView() != null) {
                        Snackbar.make(requireActivity().findViewById(android.R.id.content),
                                getString(R.string.submit_review), Snackbar.LENGTH_SHORT).show();
                    }
                    dismiss();
                },
                error -> {
                    if (binding != null) {
                        binding.btnSubmit.setEnabled(true);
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
