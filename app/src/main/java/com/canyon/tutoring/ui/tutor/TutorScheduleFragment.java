/*
 * TutorScheduleFragment.java
 *
 * Purpose: Displays tutor's weekly schedule with session cards
 * Layer:   Fragment
 * Pattern: MVVM
 *
 * User Stories: US-19, US-20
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
import com.canyon.tutoring.databinding.FragmentTutorScheduleBinding;
import com.canyon.tutoring.model.Session;
import com.canyon.tutoring.ui.adapter.TutorScheduleAdapter;
import com.canyon.tutoring.viewmodel.SessionsListViewModel;
import com.canyon.tutoring.viewmodel.TutorScheduleViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/**
 * Fragment displaying the tutor's weekly schedule with navigation
 * between weeks and session cards.
 */
public class TutorScheduleFragment extends Fragment {

    /** ViewBinding reference for this fragment layout. */
    /**
     * Holds the binding value.
     */
    private FragmentTutorScheduleBinding binding;
    /**
     * Holds the viewModel value.
     */
    private TutorScheduleViewModel viewModel;
    /**
     * Holds the sessionsListViewModel value.
     */
    private SessionsListViewModel sessionsListViewModel;
    /**
     * Stores the adapter instance.
     */
    private TutorScheduleAdapter adapter;
    /**
     * Holds the tutorId value.
     */
    private String tutorId;

    /** {@inheritDoc} */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentTutorScheduleBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    /** {@inheritDoc} */
    @Override
    /**
     * On view created.
     *
     * @param view the view value
     * @param savedInstanceState the savedInstanceState value
     */
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(TutorScheduleViewModel.class);
        sessionsListViewModel = new ViewModelProvider(requireActivity()).get(SessionsListViewModel.class);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;
        tutorId = user.getUid();

        setupRecyclerView();
        setupWeekNavigation();
        observeViewModel();
        viewModel.loadSchedule(tutorId);
    }

    /**
     * Sets up the schedule RecyclerView.
     */
    private void setupRecyclerView() {
        adapter = new TutorScheduleAdapter(new TutorScheduleAdapter.ScheduleActionListener() {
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
             * On mark complete.
             *
             * @param session the session value
             */
            public void onMarkComplete(Session session) {
                if (session != null && session.getSessionId() != null) {
                    showMarkCompleteDialog(session);
                }
            }

            @Override
            /**
             * On cancel session.
             *
             * @param session the session value
             */
            public void onCancelSession(Session session) {
                confirmCancel(session);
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
                if (!safeNavigate(R.id.action_tutorSchedule_to_sessionDetail, args)) {
                    Snackbar.make(binding.getRoot(),
                            getString(R.string.error_generic), Snackbar.LENGTH_LONG).show();
                }
            }
        });
        binding.rvSchedule.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvSchedule.setAdapter(adapter);

        binding.fabAvailability.setOnClickListener(v -> {
            safeNavigate(R.id.action_schedule_to_availability, null);
        });
    }

    /**
     * Sets up previous/next week navigation buttons.
     */
    private void setupWeekNavigation() {
        binding.btnPrevWeek.setOnClickListener(v -> {
            viewModel.previousWeek();
            viewModel.loadSchedule(tutorId);
        });

        binding.btnNextWeek.setOnClickListener(v -> {
            viewModel.nextWeek();
            viewModel.loadSchedule(tutorId);
        });
    }

    /**
     * Shows a confirmation dialog for marking a session as completed.
     *
     * @param session the session to mark complete
     */
    private void showMarkCompleteDialog(Session session) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(getString(R.string.mark_complete_title))
                .setMessage(getString(R.string.mark_complete_message))
                .setPositiveButton(getString(R.string.yes_complete), (dialog, which) ->
                        viewModel.completeSession(session.getSessionId()))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    /**
     * Performs confirm cancel.
     * @param session the session value
     */
    private void confirmCancel(Session session) {
        if (session == null) return;
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.cancel_session_title)
                .setMessage(R.string.cancel_session_message)
                .setPositiveButton(R.string.yes_cancel,
                        (dialog, which) -> sessionsListViewModel.cancelSession(session, "tutor"))
                .setNegativeButton(R.string.no_keep, null)
                .show();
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
            Snackbar.make(binding.getRoot(),
                    getString(R.string.error_generic), Snackbar.LENGTH_LONG).show();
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
     * Observes ViewModel LiveData and updates the UI.
     */
    private void observeViewModel() {
        viewModel.getSchedule().observe(getViewLifecycleOwner(), sessions -> {
            if (binding == null) return;
            boolean empty = sessions == null || sessions.isEmpty();
            adapter.submitList(sessions != null ? sessions : java.util.Collections.emptyList());
            binding.layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            binding.rvSchedule.setVisibility(empty ? View.GONE : View.VISIBLE);
        });

        viewModel.getCurrentWeekStart().observe(getViewLifecycleOwner(), this::updateWeekLabel);

        viewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                Snackbar.make(binding.getRoot(),
                        getString(R.string.error_generic), Snackbar.LENGTH_LONG).show();
            }
        });

        viewModel.isLoading().observe(getViewLifecycleOwner(), loading -> {
            if (binding == null) return;
            boolean isLoading = loading != null && loading;
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });

        viewModel.getActionResult().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null && binding != null) {
                Snackbar.make(binding.getRoot(), msg, Snackbar.LENGTH_SHORT).show();
            }
        });

        sessionsListViewModel.getActionResult().observe(getViewLifecycleOwner(), result -> {
            if (result == null || binding == null) return;
            String message = mapSharedActionResult(result);
            if (message != null) {
                Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_SHORT).show();
                viewModel.loadSchedule(tutorId);
            }
        });
    }

    /**
     * Map shared action result and returns the result.
     *
     * @param result the result value
     * @return the String value
     */
    private String mapSharedActionResult(@NonNull String result) {
        if ("accepted".equals(result)) {
            return getString(R.string.request_accepted_tutor);
        }
        if ("declined".equals(result)) {
            return getString(R.string.request_declined);
        }
        if ("completed".equals(result)) {
            return getString(R.string.session_marked_complete_success);
        }
        if ("cancelled_refund".equals(result)) {
            return getString(R.string.session_cancelled_refund);
        }
        if ("cancelled".equals(result)) {
            return getString(R.string.session_cancelled_msg);
        }
        if (result.startsWith("error:")) {
            return toFriendlyError(result.substring(6));
        }
        return null;
    }

    /**
     * Performs to friendly error.
     * @param message the message value
     * @return the resulting value
     */
    private String toFriendlyError(@Nullable String message) {
        if (message == null) return getString(R.string.error_generic);
        if (message.contains("FAILED_PRECONDITION") || message.contains("requires an index")) {
            return getString(R.string.error_generic);
        }
        if (message.contains("PERMISSION_DENIED")) return getString(R.string.error_permission);
        if (message.contains("NOT_FOUND")) return getString(R.string.error_not_found);
        if (message.contains("UNAVAILABLE") || message.contains("network")) {
            return getString(R.string.error_network);
        }
        if (message.contains("UNAUTHENTICATED")) return getString(R.string.error_auth);
        return getString(R.string.error_generic);
    }

    /**
     * Updates the week range label based on the current week start date.
     *
     * @param weekStart the start of the displayed week
     */
    private void updateWeekLabel(Calendar weekStart) {
        if (weekStart == null) return;
        SimpleDateFormat sdf = new SimpleDateFormat("MMM d", Locale.US);
        Calendar weekEnd = (Calendar) weekStart.clone();
        weekEnd.add(Calendar.DAY_OF_WEEK, 6);
        String label = sdf.format(weekStart.getTime()) + " - " + sdf.format(weekEnd.getTime());
        binding.tvWeekRange.setText(label);
    }

    /** {@inheritDoc} */
    @Override
    /**
     * On destroy view.
     */
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
