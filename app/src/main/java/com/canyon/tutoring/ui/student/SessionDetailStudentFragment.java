/*
 * SessionDetailStudentFragment.java
 *
 * Purpose: Displays student session details with status-based payment, chat, cancel, and review actions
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
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.FragmentSessionDetailStudentBinding;
import com.canyon.tutoring.model.Session;
import com.canyon.tutoring.util.AvatarUtils;
import com.canyon.tutoring.util.CurrencyUtils;
import com.canyon.tutoring.util.DateUtils;
import com.canyon.tutoring.viewmodel.SessionsListViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.Date;

/**
 * Student-focused session detail screen.
 */
public class SessionDetailStudentFragment extends Fragment {

    /** ViewBinding reference for this fragment layout. */
    /**
     * Holds the binding value.
     */
    private FragmentSessionDetailStudentBinding binding;
    /**
     * Holds the viewModel value.
     */
    private SessionsListViewModel viewModel;

    /**
     * Holds the sessionId value.
     */
    private String sessionId = "";
    /**
     * Holds the currentUserId value.
     */
    private String currentUserId = "";
    /**
     * Holds the currentSession value.
     */
    private Session currentSession;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentSessionDetailStudentBinding.inflate(inflater, container, false);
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
            sessionId = getArguments().getString("sessionId", "");
        }

        setupUi();
        observeViewModel();

        if (!sessionId.isEmpty()) {
            viewModel.loadSessionDetail(sessionId);
        } else {
            renderEmpty();
        }
    }

    /**
     * Sets up ui.
     */
    private void setupUi() {
        binding.btnBack.setOnClickListener(v -> safeNavigateUp());
        binding.btnPay.setOnClickListener(v -> showPayDialog());
        binding.btnCancel.setOnClickListener(v -> showCancelDialog());
        binding.btnRate.setOnClickListener(v -> navigateToRateReview());
        binding.btnChat.setOnClickListener(v -> navigateToChat());
    }

    /**
     * Performs observe view model.
     */
    private void observeViewModel() {
        viewModel.getSessionDetail().observe(getViewLifecycleOwner(), session -> {
            currentSession = session;
            if (session == null) {
                renderEmpty();
                return;
            }
            renderContent(session);
        });

        viewModel.isLoading().observe(getViewLifecycleOwner(), loading -> {
            if (binding == null) return;
            boolean isLoading = loading != null && loading;
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.contentGroup.setVisibility(isLoading ? View.GONE : binding.contentGroup.getVisibility());
        });

        viewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null && binding != null) {
                if (error.contains("Insufficient")) {
                    showTopUpWalletDialog();
                    return;
                }
                Snackbar.make(binding.getRoot(), toFriendlyError(error), Snackbar.LENGTH_LONG).show();
            }
        });

        viewModel.getActionResult().observe(getViewLifecycleOwner(), message -> {
            if (message != null && binding != null) {
                Snackbar.make(binding.getRoot(), mapActionMessage(message), Snackbar.LENGTH_SHORT).show();
                if (!sessionId.isEmpty()) {
                    viewModel.loadSessionDetail(sessionId);
                }
            }
        });
    }

    /**
     * Render empty.
     */
    private void renderEmpty() {
        if (binding == null) return;
        binding.layoutEmpty.setVisibility(View.VISIBLE);
        binding.contentGroup.setVisibility(View.GONE);
    }

    /**
     * Performs render content.
     * @param session the session value
     */
    private void renderContent(@NonNull Session session) {
        if (binding == null) return;

        binding.layoutEmpty.setVisibility(View.GONE);
        binding.contentGroup.setVisibility(View.VISIBLE);

        String tutorName = session.getTutorName() != null ? session.getTutorName() : getString(R.string.tutor_label);
        binding.tvTutorName.setText(tutorName);
        binding.tvSubject.setText(session.getSubject() != null ? session.getSubject() : "");
        binding.tvAmount.setText(CurrencyUtils.formatCurrency(session.getTotalAmount()));
        binding.tvDuration.setText(getString(R.string.duration_format, session.getDurationMinutes()));

        if (session.getScheduledAt() != null) {
            binding.tvDate.setText(DateUtils.format(session.getScheduledAt(), "EEE, MMM d, yyyy"));
            binding.tvTime.setText(DateUtils.format(session.getScheduledAt(), "h:mm a"));
        } else {
            binding.tvDate.setText("—");
            binding.tvTime.setText("—");
        }

        if (session.getNotes() != null && !session.getNotes().trim().isEmpty()) {
            binding.tvNotes.setVisibility(View.VISIBLE);
            binding.tvNotes.setText(session.getNotes());
        } else {
            binding.tvNotes.setVisibility(View.GONE);
        }

        AvatarUtils.setupAvatar(requireContext(), binding.tvAvatar, tutorName, AvatarUtils.getInitials(tutorName));

        String status = session.getStatus() != null ? session.getStatus() : "pending";
        boolean isPending = "pending".equals(status);
        boolean isConfirmedUnpaid = "confirmed".equals(status) && !session.isPaid();
        boolean isConfirmedPaid = "confirmed".equals(status) && session.isPaid();
        boolean isCompleted = "completed".equals(status);
        boolean alreadyReviewed = session.hasStudentReview() || session.getStudentRating() != null;
        boolean canCancel = isPending || isConfirmedPaid;

        binding.tvStatus.setText(getStatusLabel(status, session.isPaid()));
        binding.btnPay.setVisibility(isConfirmedUnpaid ? View.VISIBLE : View.GONE);
        binding.btnCancel.setVisibility(canCancel ? View.VISIBLE : View.GONE);
        binding.btnRate.setVisibility(isCompleted && !alreadyReviewed ? View.VISIBLE : View.GONE);

        boolean canJoin = isConfirmedPaid && isWithinJoinWindow(session);
        binding.btnJoin.setVisibility(canJoin ? View.VISIBLE : View.GONE);
        binding.btnJoin.setOnClickListener(v -> Snackbar.make(binding.getRoot(),
                R.string.coming_soon, Snackbar.LENGTH_SHORT).show());
    }

    /**
     * Checks whether within join window.
     * @param session the session value
     * @return the resulting value
     */
    private boolean isWithinJoinWindow(@NonNull Session session) {
        if (session.getScheduledAt() == null) return false;
        long start = session.getScheduledAt().toDate().getTime();
        long now = new Date().getTime();
        long diffMinutes = (start - now) / (60 * 1000);
        return diffMinutes <= 15 && diffMinutes >= -30;
    }

    /**
     * Returns status label.
     * @param status the status value
     * @param isPaid the isPaid value
     * @return the resulting value
     */
    private String getStatusLabel(@NonNull String status, boolean isPaid) {
        if ("pending".equals(status)) {
            return getString(R.string.awaiting_tutor_acceptance);
        }
        if ("confirmed".equals(status) && !isPaid) {
            return getString(R.string.awaiting_payment);
        }
        if (status.isEmpty()) return "";
        return status.substring(0, 1).toUpperCase() + status.substring(1);
    }

    /**
     * Performs show pay dialog.
     */
    private void showPayDialog() {
        if (currentSession == null) return;
        String amount = CurrencyUtils.formatCurrency(currentSession.getTotalAmount());
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.pay_and_confirm)
                .setMessage(getString(R.string.pay_session_message, amount))
                .setPositiveButton(R.string.confirm_pay, (dialog, which) -> {
                    if (currentSession != null) {
                        viewModel.payForSession(currentSession.getSessionId(), currentUserId,
                                currentSession.getTutorId(), currentSession.getTotalAmount());
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    /**
     * Performs show cancel dialog.
     */
    private void showCancelDialog() {
        if (currentSession == null) return;
        boolean shouldRefund = currentSession.isPaid();
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.cancel_session_title)
                .setMessage(shouldRefund ? R.string.confirm_cancel_paid : R.string.confirm_cancel_unpaid)
                .setPositiveButton(R.string.yes_cancel, (dialog, which) -> {
                    if (currentSession != null) {
                        viewModel.cancelSession(currentSession, currentUserId);
                    }
                })
                .setNegativeButton(R.string.no_keep, null)
                .show();
    }

    /**
     * Performs show top up wallet dialog.
     */
    private void showTopUpWalletDialog() {
        if (binding == null) return;
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.top_up_wallet)
                .setMessage(R.string.insufficient_balance)
                .setPositiveButton(R.string.add_funds, (dialog, which) -> safeNavigate(
                        R.id.action_sessionDetail_to_wallet,
                        new Bundle()))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    /**
     * Map action message and returns the result.
     *
     * @param message the message value
     * @return the String value
     */
    private String mapActionMessage(@NonNull String message) {
        if ("paid".equals(message)) {
            return getString(R.string.payment_success);
        }
        if ("cancelled_refund".equals(message)) {
            return getString(R.string.session_cancelled_refund);
        }
        if ("cancelled".equals(message)) {
            return getString(R.string.session_cancelled_msg);
        }
        if ("completed".equals(message)) {
            return getString(R.string.session_completed_msg);
        }
        return message;
    }

    /**
     * Performs navigate to chat.
     */
    private void navigateToChat() {
        if (binding == null || currentSession == null) return;
        Bundle args = new Bundle();
        args.putString("chatId", "");
        args.putString("otherUserId", currentSession.getTutorId() != null ? currentSession.getTutorId() : "");
        args.putString("otherUserName", currentSession.getTutorName() != null ? currentSession.getTutorName() : "");
        safeNavigate(R.id.action_sessionDetail_to_chat, args);
    }

    /**
     * Performs navigate to rate review.
     */
    private void navigateToRateReview() {
        if (binding == null || currentSession == null) return;
        Bundle args = new Bundle();
        args.putString("sessionId", currentSession.getSessionId());
        args.putString("tutorId", currentSession.getTutorId());
        safeNavigate(R.id.rateReviewFragment, args);
    }

    /**
     * Performs to friendly error.
     * @param error the error value
     * @return the resulting value
     */
    private String toFriendlyError(@Nullable String error) {
        if (error == null) return getString(R.string.error_generic);
        if (error.contains("Insufficient")) return getString(R.string.insufficient_balance);
        if (error.contains("permission") || error.contains("PERMISSION_DENIED")) {
            return getString(R.string.error_permission);
        }
        if (error.contains("network") || error.contains("UNAVAILABLE")) {
            return getString(R.string.error_network);
        }
        return getString(R.string.error_generic);
    }

    /**
     * Displays a user-friendly error message via Snackbar.
     */
    private void showError() {
        if (binding != null) {
            Snackbar.make(binding.getRoot(),
                    getString(R.string.error_generic), Snackbar.LENGTH_LONG).show();
        }
    }

    /**
     * Safely navigates by validating either an action from current destination
     * or an existing destination node in graph.
     *
     * @param id action or destination ID
     * @param args optional args
     */
    private void safeNavigate(int id, @NonNull Bundle args) {
        if (binding == null) return;
        NavController navController = Navigation.findNavController(binding.getRoot());
        if (navController.getCurrentDestination() == null) return;

        boolean hasAction = navController.getCurrentDestination().getAction(id) != null;
        boolean hasDestination = navController.getGraph().findNode(id) != null;
        if (hasAction || hasDestination) {
            navController.navigate(id, args);
        }
    }

    /**
     * Navigates back to the session list or home card that opened this detail screen.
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
     * On resume.
     */
    public void onResume() {
        super.onResume();
        if (!sessionId.isEmpty()) {
            viewModel.loadSessionDetail(sessionId);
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
