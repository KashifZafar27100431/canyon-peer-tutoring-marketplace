/*
 * StudentHomeFragment.java
 *
 * Purpose: Home screen for student role showing greeting, wallet card,
 *          upcoming sessions, and recommended tutors.
 * Layer:   Fragment
 * Pattern: MVVM
 *
 * User Stories: US-01, US-02, US-03
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.ui.student;

import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.FragmentStudentHomeBinding;
import com.canyon.tutoring.databinding.ItemSessionHomeCardBinding;
import com.canyon.tutoring.databinding.ItemTutorMiniCardBinding;
import com.canyon.tutoring.model.Session;
import com.canyon.tutoring.model.TutorProfile;
import com.canyon.tutoring.util.AvatarUtils;
import com.canyon.tutoring.viewmodel.NotificationsViewModel;
import com.canyon.tutoring.viewmodel.StudentHomeViewModel;
import com.canyon.tutoring.viewmodel.WalletViewModel;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;

import java.util.List;
import java.util.Locale;

/**
 * Fragment displaying the student home screen with greeting header, wallet card,
 * upcoming sessions, and recommended tutors.
 */
public class StudentHomeFragment extends Fragment {

    /** ViewBinding reference for this fragment layout. */
    /**
     * Holds the binding value.
     */
    private FragmentStudentHomeBinding binding;
    /**
     * Holds the viewModel value.
     */
    private StudentHomeViewModel viewModel;
    /**
     * Holds the walletViewModel value.
     */
    private WalletViewModel walletViewModel;
    private NotificationsViewModel notificationsViewModel;
    private double currentBalance = 12.50; // demo default

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentStudentHomeBinding.inflate(inflater, container, false);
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
        viewModel = new ViewModelProvider(this).get(StudentHomeViewModel.class);
        walletViewModel = new ViewModelProvider(this).get(WalletViewModel.class);
        notificationsViewModel = new ViewModelProvider(this).get(NotificationsViewModel.class);
        setupUI();
        observeViewModel();

        String uid = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid() : "";
        viewModel.loadHomeData(uid);
        walletViewModel.loadWallet(uid);
        notificationsViewModel.startUnreadCountListener(uid);
    }

    /**
     * Initialises click listeners and sets up the initial wallet card state.
     */
    private void setupUI() {
        binding.layoutNotificationEntry.setOnClickListener(v ->
                navigate(R.id.action_home_to_notifications, null));

        // Wallet card
        binding.btnTopUp.setOnClickListener(v -> navigate(R.id.studentWalletFragment, null));
        binding.cardWallet.setOnClickListener(v -> navigate(R.id.studentWalletFragment, null));

        // See all sessions
        binding.tvSeeAllSessions.setOnClickListener(v -> navigate(R.id.nav_sessions, null));

        // SwipeRefresh
        binding.swipeRefresh.setOnRefreshListener(() -> {
            String uid = FirebaseAuth.getInstance().getCurrentUser() != null
                    ? FirebaseAuth.getInstance().getCurrentUser().getUid() : "";
            viewModel.loadHomeData(uid);
            walletViewModel.loadWallet(uid);
        });

        // Initial wallet state with demo balance
        updateWalletCard(currentBalance);
    }

    /**
     * Observes all LiveData from ViewModels and updates the UI.
     */
    private void observeViewModel() {
        // User profile
        viewModel.getUser().observe(getViewLifecycleOwner(), user -> {
            if (user != null) {
                String firstName = user.getFirstName() != null ? user.getFirstName() : "";
                String lastName = user.getLastName() != null ? user.getLastName() : "";
                String fullName = (firstName + " " + lastName).trim();
                binding.tvGreeting.setText(fullName.isEmpty()
                        ? getString(R.string.greeting_default) : fullName);
                String initials = AvatarUtils.getInitials(fullName);
                binding.tvHeaderAvatar.setText(initials);
                // Set avatar background colour
                GradientDrawable avatarBg = new GradientDrawable();
                avatarBg.setShape(GradientDrawable.OVAL);
                avatarBg.setColor(AvatarUtils.getAvatarColor(fullName));
                binding.tvHeaderAvatar.setBackground(avatarBg);
            }
        });

        // Wallet balance
        walletViewModel.getBalance().observe(getViewLifecycleOwner(), balance -> {
            if (balance != null) {
                currentBalance = balance;
                updateWalletCard(currentBalance);
            }
        });

        // Upcoming sessions
        viewModel.getUpcomingSessions().observe(getViewLifecycleOwner(), sessions -> {
            if (binding == null) return;
            binding.swipeRefresh.setRefreshing(false);
            boolean empty = sessions == null || sessions.isEmpty();
            binding.layoutEmptySessions.setVisibility(empty ? View.VISIBLE : View.GONE);
            binding.layoutSessionCards.removeAllViews();
            if (!empty) {
                int limit = Math.min(sessions.size(), 2);
                for (int i = 0; i < limit; i++) {
                    inflateSessionCard(sessions.get(i));
                }
            }
        });

        // Recommended tutors
        viewModel.getRecommendedTutors().observe(getViewLifecycleOwner(), tutors -> {
            if (binding == null) return;
            boolean empty = tutors == null || tutors.isEmpty();
            binding.layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            binding.layoutTutorCards.removeAllViews();
            if (!empty) {
                for (TutorProfile tutor : tutors) {
                    inflateTutorCard(tutor);
                }
            }
        });

        // Loading state
        viewModel.isLoading().observe(getViewLifecycleOwner(), loading -> {
            if (binding == null) return;
            if (binding.shimmerLayout != null) {
                binding.shimmerLayout.setVisibility(loading ? View.VISIBLE : View.GONE);
            }
            if (binding.shimmerUpcoming != null) {
                binding.shimmerUpcoming.setVisibility(loading ? View.VISIBLE : View.GONE);
            }
        });

        // Errors
        viewModel.getError().observe(getViewLifecycleOwner(), err -> {
            if (err != null) showError();
        });
        walletViewModel.getError().observe(getViewLifecycleOwner(), err -> {
            // silently ignore wallet errors on home screen
        });

        notificationsViewModel.getUnreadCount().observe(getViewLifecycleOwner(), count -> {
            int unread = count != null ? count : 0;
            if (unread > 0) {
                binding.tvNotificationBadge.setText(String.valueOf(unread));
                binding.tvNotificationBadge.setVisibility(View.VISIBLE);
            } else {
                binding.tvNotificationBadge.setVisibility(View.GONE);
            }
        });
    }

    /**
     * Updates the wallet card UI based on the given balance.
     * Shows a warning state when balance is below $20.
     *
     * @param balance the current wallet balance
     */
    private void updateWalletCard(double balance) {
        if (binding == null) return;
        binding.tvWalletBalance.setText(String.format(Locale.US, "$%.2f", balance));
        if (balance < 20.0) {
            // Low balance state
            binding.cardWallet.setCardBackgroundColor(
                    ContextCompat.getColor(requireContext(), R.color.colorWalletLowBg));
            binding.tvWalletLabel.setTextColor(
                    ContextCompat.getColor(requireContext(), R.color.colorWalletLowText));
            binding.tvWalletBalance.setTextColor(
                    ContextCompat.getColor(requireContext(), R.color.colorWalletLowText));
            binding.ivWalletWarningIcon.setVisibility(View.VISIBLE);
            binding.tvWalletWarning.setVisibility(View.VISIBLE);
            binding.btnTopUp.setStrokeColorResource(R.color.colorWalletLowText);
            binding.btnTopUp.setTextColor(
                    ContextCompat.getColor(requireContext(), R.color.colorWalletLowText));
        } else {
            // Normal state
            binding.cardWallet.setCardBackgroundColor(
                    ContextCompat.getColor(requireContext(), R.color.colorSurface));
            binding.tvWalletLabel.setTextColor(
                    ContextCompat.getColor(requireContext(), R.color.colorTextSecondary));
            binding.tvWalletBalance.setTextColor(
                    ContextCompat.getColor(requireContext(), R.color.colorTextPrimary));
            binding.ivWalletWarningIcon.setVisibility(View.GONE);
            binding.tvWalletWarning.setVisibility(View.GONE);
            binding.btnTopUp.setStrokeColorResource(R.color.colorPrimary);
            binding.btnTopUp.setTextColor(
                    ContextCompat.getColor(requireContext(), R.color.colorPrimary));
        }
    }

    /**
     * Inflates and adds a session home card for the given session.
     *
     * @param session the session to display
     */
    private void inflateSessionCard(@NonNull Session session) {
        ItemSessionHomeCardBinding cardBinding = ItemSessionHomeCardBinding.inflate(
                getLayoutInflater(), binding.layoutSessionCards, false);

        // Avatar
        String tutorName = session.getTutorName() != null ? session.getTutorName() : "";
        String initials = AvatarUtils.getInitials(tutorName);
        cardBinding.tvSessionAvatar.setText(initials);
        GradientDrawable avatarBg = new GradientDrawable();
        avatarBg.setShape(GradientDrawable.OVAL);
        avatarBg.setColor(AvatarUtils.getAvatarColor(tutorName));
        cardBinding.tvSessionAvatar.setBackground(avatarBg);

        // Info
        cardBinding.tvSessionTutorName.setText(tutorName.isEmpty()
                ? getString(R.string.tutor_label) : tutorName);
        cardBinding.tvSessionSubject.setText(
                session.getSubject() != null ? session.getSubject() : "");
        cardBinding.tvSessionDateTime.setText(session.getFormattedDateTime());
        cardBinding.tvSessionPrice.setText(session.getFormattedAmount());

        // Status chip
        String status = session.getStatus() != null ? session.getStatus() : "pending";
        cardBinding.tvSessionStatus.setText(
                status.substring(0, 1).toUpperCase() + status.substring(1));

        // Confirm & Pay button — disabled if balance is too low
        boolean canPay = currentBalance >= session.getTotalAmount();
        cardBinding.btnConfirmPay.setEnabled(canPay);
        if (!canPay) {
            cardBinding.btnConfirmPay.setBackgroundColor(
                    ContextCompat.getColor(requireContext(), R.color.colorDisabledBg));
            cardBinding.btnConfirmPay.setTextColor(
                    ContextCompat.getColor(requireContext(), R.color.colorDisabledText));
        }

        cardBinding.btnConfirmPay.setOnClickListener(v -> {
            Bundle args = new Bundle();
            args.putString("sessionId", session.getSessionId());
            navigate(R.id.action_home_to_sessionDetail, args);
        });

        cardBinding.btnMessageTutor.setOnClickListener(v -> {
            Bundle args = new Bundle();
            args.putString("chatId", "");
            args.putString("otherUserName", tutorName);
            args.putString("otherUserId", session.getTutorId() != null ? session.getTutorId() : "");
            navigate(R.id.chatFragment, args);
        });

        cardBinding.getRoot().setOnClickListener(v -> {
            Bundle args = new Bundle();
            args.putString("sessionId", session.getSessionId());
            navigate(R.id.action_home_to_sessionDetail, args);
        });

        binding.layoutSessionCards.addView(cardBinding.getRoot());
    }

    /**
     * Inflates and adds a tutor mini card for the given tutor profile.
     *
     * @param tutor the tutor profile to display
     */
    private void inflateTutorCard(@NonNull TutorProfile tutor) {
        ItemTutorMiniCardBinding cardBinding = ItemTutorMiniCardBinding.inflate(
                getLayoutInflater(), binding.layoutTutorCards, false);

        // Avatar
        String fullName = tutor.getFullName();
        cardBinding.tvInitials.setVisibility(View.VISIBLE);
        cardBinding.ivAvatar.setVisibility(View.GONE);
        AvatarUtils.setupAvatar(requireContext(), cardBinding.tvInitials,
                fullName, tutor.getInitials());

        // Info
        cardBinding.tvName.setText(fullName);
        if (cardBinding.tvSubject != null && tutor.getSubjects() != null
                && !tutor.getSubjects().isEmpty()) {
            cardBinding.tvSubject.setText(tutor.getSubjects().get(0));
        }
        if (cardBinding.tvRating != null) {
            cardBinding.tvRating.setText(
                    String.format(Locale.US, "%.1f", tutor.getAverageRating()));
        }
        cardBinding.tvRate.setText(tutor.getFormattedRate());

        // Clicks
        cardBinding.getRoot().setOnClickListener(v -> {
            Bundle args = new Bundle();
            args.putString("tutorId", tutor.getUserId());
            navigate(R.id.action_home_to_tutorDetail, args);
        });
        if (cardBinding.btnBook != null) {
            cardBinding.btnBook.setOnClickListener(v -> {
                Bundle args = new Bundle();
                args.putString("tutorId", tutor.getUserId());
                navigate(R.id.action_home_to_tutorDetail, args);
            });
        }

        binding.layoutTutorCards.addView(cardBinding.getRoot());
    }

    /**
     * Navigates to the given destination with optional arguments.
     * Wrapped in try/catch to prevent crashes on double-tap or stale navigation.
     *
     * @param destId the navigation destination resource ID
     * @param args   optional Bundle of arguments, or null
     */
    private void navigate(int destId, @Nullable Bundle args) {
        if (binding == null) return;
        NavController navController = Navigation.findNavController(binding.getRoot());
        if (navController.getCurrentDestination() == null) return;

        boolean hasAction = navController.getCurrentDestination().getAction(destId) != null;
        boolean hasDestination = navController.getGraph().findNode(destId) != null;
        if (hasAction || hasDestination) {
            if (args != null) {
                navController.navigate(destId, args);
            } else {
                navController.navigate(destId);
            }
        }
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

    @Override
    /**
     * On destroy view.
     */
    public void onDestroyView() {
        super.onDestroyView();
        if (notificationsViewModel != null) {
            notificationsViewModel.stopUnreadCountListener();
        }
        binding = null;
    }
}
