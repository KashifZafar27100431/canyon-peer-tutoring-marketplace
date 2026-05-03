/*
 * TutorHomeFragment.java
 *
 * Purpose: Home dashboard for tutor role with earnings, stats, today's sessions and chart
 * Layer:   Fragment
 * Pattern: MVVM
 *
 * User Stories: US-11, US-12, US-30
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.ui.tutor;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.NavDestination;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.FragmentTutorHomeBinding;
import com.canyon.tutoring.model.Session;
import com.canyon.tutoring.ui.adapter.TutorHomeSessionsAdapter;
import com.canyon.tutoring.util.AvatarUtils;
import com.canyon.tutoring.viewmodel.NotificationsViewModel;
import com.canyon.tutoring.viewmodel.TutorHomeViewModel;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;

import java.util.Locale;

/**
 * Fragment displaying the redesigned tutor home dashboard with earnings card,
 * pending count, stats grid, today's session cards, and weekly earnings bar chart.
 */
public class TutorHomeFragment extends Fragment {

    /** ViewBinding reference for this fragment layout. */
    /**
     * Holds the binding value.
     */
    private FragmentTutorHomeBinding binding;
    /**
     * Holds the viewModel value.
     */
    private TutorHomeViewModel viewModel;
    private NotificationsViewModel notificationsViewModel;
    /**
     * Stores the todaySessionsAdapter instance.
     */
    private TutorHomeSessionsAdapter todaySessionsAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentTutorHomeBinding.inflate(inflater, container, false);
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
        viewModel = new ViewModelProvider(this).get(TutorHomeViewModel.class);
        notificationsViewModel = new ViewModelProvider(this).get(NotificationsViewModel.class);
        setupTodaySessionsList();
        setupClickListeners();
        observeViewModel();
        viewModel.load();

        String uid = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid() : "";
        notificationsViewModel.startUnreadCountListener(uid);
    }

    /**
     * Sets up today sessions list.
     */
    private void setupTodaySessionsList() {
        todaySessionsAdapter = new TutorHomeSessionsAdapter(new TutorHomeSessionsAdapter.HomeSessionListener() {
            @Override
            /**
             * On message.
             *
             * @param session the session value
             */
            public void onMessage(Session session) {
                navigateToChat(session);
            }

            @Override
            /**
             * On view detail.
             *
             * @param session the session value
             */
            public void onViewDetail(Session session) {
                Bundle args = new Bundle();
                args.putString("sessionId", session.getSessionId());
                if (!safeNavigate(R.id.action_tutorHome_to_sessionDetail, args)) {
                    showError();
                }
            }
        });

        binding.rvTodaySessions.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvTodaySessions.setAdapter(todaySessionsAdapter);
    }

    /**
     * Sets up click listeners for navigation actions.
     */
    private void setupClickListeners() {
        binding.cardEarnings.setOnClickListener(v -> safeNavigate(R.id.nav_wallet, null));
        binding.cardPending.setOnClickListener(v -> safeNavigate(R.id.nav_requests, null));
        binding.tvFullSchedule.setOnClickListener(v -> safeNavigate(R.id.nav_schedule, null));
        binding.layoutNotificationEntry.setOnClickListener(
                v -> safeNavigate(R.id.action_home_to_notifications, null));
    }

    /**
     * Observes ViewModel LiveData and updates all UI sections accordingly.
     */
    private void observeViewModel() {
        viewModel.getUser().observe(getViewLifecycleOwner(), user -> {
            if (user == null) return;
            String firstName = user.getFirstName() != null ? user.getFirstName() : "";
            String lastName = user.getLastName() != null ? user.getLastName() : "";
            binding.tvTutorName.setText(firstName + " " + lastName);
            // Set avatar initials
            String fullName = firstName + " " + lastName;
            String initials = AvatarUtils.getInitials(fullName.trim());
            AvatarUtils.setupAvatar(requireContext(), binding.tvHeaderAvatar, fullName, initials);
        });

        viewModel.getTotalEarnings().observe(getViewLifecycleOwner(), earnings -> {
            if (earnings != null) {
                binding.tvEarningsAmount.setText(
                        com.canyon.tutoring.util.CurrencyUtils.formatCurrency(earnings));
            }
        });

        viewModel.getPendingRequests().observe(getViewLifecycleOwner(), requests -> {
            int count = requests != null ? requests.size() : 0;
            binding.tvPendingCount.setText(String.valueOf(count));
        });

        viewModel.getTodaySessions().observe(getViewLifecycleOwner(), sessions -> {
            boolean empty = sessions == null || sessions.isEmpty();
            binding.layoutEmptyToday.setVisibility(empty ? View.VISIBLE : View.GONE);
            binding.rvTodaySessions.setVisibility(empty ? View.GONE : View.VISIBLE);
            if (!empty) todaySessionsAdapter.submitList(sessions);
        });

        viewModel.getActiveStudentCount().observe(getViewLifecycleOwner(), count -> {
            if (count != null) {
                binding.tvStatStudentsValue.setText(String.valueOf(count));
            }
        });

        viewModel.getCompletionRate().observe(getViewLifecycleOwner(), rate -> {
            if (rate != null) {
                binding.tvStatCompletionValue.setText(
                        String.format(Locale.US, "%.0f%%", rate));
            }
        });

        // Sessions total count from stats map
        viewModel.getStats().observe(getViewLifecycleOwner(), stats -> {
            if (stats == null) return;
            Object completedObj = stats.get("completedCount");
            if (completedObj instanceof Integer) {
                binding.tvStatSessionsValue.setText(String.valueOf(completedObj));
            }
        });

        viewModel.getRating().observe(getViewLifecycleOwner(), rating -> {
            if (rating != null) {
                binding.tvStatRatingValue.setText(
                        String.format(java.util.Locale.US, "%.1f", rating));
            }
        });

        viewModel.isLoading().observe(getViewLifecycleOwner(), loading -> {
            // No shimmer in this screen — loading handled gracefully
        });

        viewModel.getError().observe(getViewLifecycleOwner(), err -> {
            if (err != null) {
                showError();
            }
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
     * Performs navigate to chat.
     * @param session the session value
     */
    private void navigateToChat(Session session) {
        if (session == null) return;
        Bundle args = new Bundle();
        args.putString("chatId", "");
        args.putString("otherUserId", session.getStudentId());
        args.putString("otherUserName", session.getStudentDisplayName());
        if (!safeNavigate(R.id.chatFragment, args)) {
            showError();
        }
    }

    /**
     * Performs guarded navigation to avoid crashes from stale destinations or duplicate taps.
     *
     * @param actionOrDestinationId action ID or destination ID
     * @param args                  optional arguments
     * @return true when navigation executed successfully, false otherwise
     */
    private boolean safeNavigate(int actionOrDestinationId, @Nullable Bundle args) {
        if (binding == null || !isAdded()) {
            return false;
        }
        try {
            NavController navController = Navigation.findNavController(binding.getRoot());
            NavDestination currentDestination = navController.getCurrentDestination();
            if (currentDestination == null) {
                return false;
            }

            if (currentDestination.getAction(actionOrDestinationId) != null) {
                navController.navigate(actionOrDestinationId, args);
                return true;
            }

            NavDestination destination = navController.getGraph().findNode(actionOrDestinationId);
            if (destination != null && currentDestination.getId() != actionOrDestinationId) {
                navController.navigate(actionOrDestinationId, args);
                return true;
            }
        } catch (IllegalArgumentException | IllegalStateException ignored) {
            return false;
        }
        return false;
    }

    /**
     * Displays a user-friendly error Snackbar.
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
