/*
 * SessionDetailFragment.java
 *
 * Purpose: Display full session details with status-based action buttons
 * Layer:   Fragment
 * Pattern: MVVM
 *
 * User Stories: US-07, US-09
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
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.FragmentSessionDetailBinding;
import com.canyon.tutoring.ui.shared.RateSessionBottomSheet;
import com.canyon.tutoring.util.AvatarUtils;
import com.canyon.tutoring.util.CurrencyUtils;
import com.canyon.tutoring.util.DateUtils;
import com.canyon.tutoring.viewmodel.SessionsListViewModel;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * Fragment showing complete details of a single session with
 * context-sensitive action buttons (cancel for upcoming, rate for completed).
 */
public class SessionDetailFragment extends Fragment {

    /** ViewBinding reference for this fragment layout. */
    /**
     * Holds the binding value.
     */
    private FragmentSessionDetailBinding binding;
    /**
     * Holds the viewModel value.
     */
    private SessionsListViewModel viewModel;
    /**
     * Holds the sessionId value.
     */
    private String sessionId;
    /**
     * Holds the currentUserId value.
     */
    private String currentUserId;
    /**
     * Holds the tutorIdForReview value.
     */
    private String tutorIdForReview;
    /**
     * Holds the sessionAmount value.
     */
    private double sessionAmount;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentSessionDetailBinding.inflate(inflater, container, false);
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
        viewModel = new ViewModelProvider(this).get(SessionsListViewModel.class);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        currentUserId = user != null ? user.getUid() : "";

        if (getArguments() != null) {
            sessionId = getArguments().getString("sessionId");
        }

        setupUI();
        observeViewModel();

        if (sessionId != null) {
            viewModel.loadSessionDetail(sessionId);
        }
    }

    /**
     * Sets up navigation and action button click listeners.
     */
    private void setupUI() {
        binding.btnBack.setOnClickListener(v -> safeNavigateUp());

        binding.btnPay.setOnClickListener(v -> showPayDialog());

        binding.btnCancel.setOnClickListener(v -> showCancelDialog());

        binding.btnRate.setOnClickListener(v -> {
            RateSessionBottomSheet sheet = RateSessionBottomSheet.newInstance(
                    sessionId, tutorIdForReview);
            sheet.show(getChildFragmentManager(), "rate_session");
        });

        binding.btnChat.setOnClickListener(v -> {
            Bundle args = new Bundle();
            Object tag = binding.btnChat.getTag();
            String otherUserId = tag != null ? tag.toString() : "";
            String otherName = binding.tvName != null && binding.tvName.getText() != null
                    ? binding.tvName.getText().toString() : "";
            args.putString("chatId", "");
            args.putString("otherUserId", otherUserId);
            args.putString("otherUserName", otherName);
            safeNavigate(R.id.action_sessionDetail_to_chat, args);
        });

        binding.btnJoin.setVisibility(View.GONE);
    }

    /**
     * Shows a confirmation dialog for paying for the session.
     */
    private void showPayDialog() {
        String amountStr = com.canyon.tutoring.util.CurrencyUtils.formatCurrency(sessionAmount);
        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle(getString(R.string.pay_and_confirm))
                .setMessage(getString(R.string.pay_session_message, amountStr))
                .setPositiveButton(getString(R.string.confirm_pay), (dialog, which) -> {
                    if (tutorIdForReview != null && sessionId != null) {
                        viewModel.payForSession(sessionId, currentUserId,
                                tutorIdForReview, sessionAmount);
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    /**
     * Shows a confirmation dialog for cancelling the session.
     */
    private void showCancelDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.cancel_session_title)
                .setMessage(R.string.cancel_session_message)
                .setPositiveButton(R.string.yes_cancel, (dialog, which) ->
                        viewModel.cancelSession(sessionId, currentUserId))
                .setNegativeButton(R.string.no_keep, null)
                .show();
    }

    /**
     * Observes session detail LiveData and updates UI fields and button visibility.
     */
    private void observeViewModel() {
        viewModel.getSessionDetail().observe(getViewLifecycleOwner(), session -> {
            if (session == null) return;

            binding.tvName.setText(session.getTutorName());
            binding.tvRole.setText(R.string.tutor_label);
            binding.tvSubject.setText(session.getSubject());

            if (session.getScheduledAt() != null) {
                binding.tvDate.setText(DateUtils.format(session.getScheduledAt(), "EEE, MMM d yyyy"));
                binding.tvTime.setText(DateUtils.format(session.getScheduledAt(), "h:mm a"));
            }

            binding.tvDuration.setText(getString(R.string.duration_format,
                    session.getDurationMinutes()));
            binding.tvCost.setText(CurrencyUtils.formatCurrency(session.getTotalAmount()));

            if (session.getNotes() != null && !session.getNotes().isEmpty()) {
                binding.tvNotes.setText(session.getNotes());
                binding.cardNotes.setVisibility(View.VISIBLE);
            } else {
                binding.cardNotes.setVisibility(View.GONE);
            }

            String tutorName = session.getTutorName() != null ? session.getTutorName() : "";
            String initials = tutorName.isEmpty() ? "?" :
                    tutorName.substring(0, 1).toUpperCase();
            AvatarUtils.setupAvatar(requireContext(), binding.tvAvatar, tutorName, initials);

            tutorIdForReview = session.getTutorId();
            sessionAmount = session.getTotalAmount();
            binding.btnChat.setTag(session.getTutorId());

            String status = session.getStatus();
            boolean isPending = "pending".equals(status);
            boolean isConfirmedUnpaid = "confirmed".equals(status) && !session.isPaid();
            boolean isConfirmedPaid = "confirmed".equals(status) && session.isPaid();
            boolean isCompleted = "completed".equals(status);
            boolean isCancellable = isPending || isConfirmedPaid;

            binding.btnPay.setVisibility(isConfirmedUnpaid ? View.VISIBLE : View.GONE);
            binding.btnCancel.setVisibility(isCancellable ? View.VISIBLE : View.GONE);
            binding.btnRate.setVisibility(isCompleted ? View.VISIBLE : View.GONE);

            // Show status description
            if (isPending) {
                binding.tvStatus.setText(getString(R.string.awaiting_tutor_acceptance));
            } else if (isConfirmedUnpaid) {
                binding.tvStatus.setText(getString(R.string.awaiting_payment));
            } else {
                binding.tvStatus.setText(status != null
                        ? status.substring(0, 1).toUpperCase() + status.substring(1) : "");
            }
        });

        viewModel.isLoading().observe(getViewLifecycleOwner(), loading -> {
            // No progress bar in this layout
        });

        viewModel.getError().observe(getViewLifecycleOwner(), err -> {
            if (err != null) {
                Snackbar.make(binding.getRoot(), err, Snackbar.LENGTH_LONG).show();
            }
        });

        viewModel.getActionResult().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null && binding != null) {
                Snackbar.make(binding.getRoot(), msg, Snackbar.LENGTH_SHORT).show();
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

    /**
     * Safely navigates when current destination exposes the action.
     *
     * @param actionId action ID from nav graph
     * @param args args for destination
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
     * Navigates back to the session list that opened this detail screen.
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
