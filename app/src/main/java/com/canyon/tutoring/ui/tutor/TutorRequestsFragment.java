/*
 * TutorRequestsFragment.java
 *
 * Purpose: Displays pending tutor session requests with full student context and actions
 * Layer:   Fragment
 * Pattern: MVVM
 *
 * User Stories: US-15, US-16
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
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.NavDestination;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.DialogDeclineReasonBinding;
import com.canyon.tutoring.databinding.FragmentTutorRequestsBinding;
import com.canyon.tutoring.model.Session;
import com.canyon.tutoring.ui.adapter.TutorRequestsAdapter;
import com.canyon.tutoring.viewmodel.SessionsListViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.List;

/**
 * Tutor request inbox fragment.
 */
public class TutorRequestsFragment extends Fragment implements TutorRequestsAdapter.RequestActionListener {

	/** ViewBinding reference for this fragment layout. */
	/**
	 * Holds the binding value.
	 */
	private FragmentTutorRequestsBinding binding;
	/**
	 * Holds the viewModel value.
	 */
	private SessionsListViewModel viewModel;
	/**
	 * Stores the adapter instance.
	 */
	private TutorRequestsAdapter adapter;
	/**
	 * Holds the currentTutorId value.
	 */
	private String currentTutorId;

	@Nullable
	@Override
	public View onCreateView(@NonNull LayoutInflater inflater,
							 @Nullable ViewGroup container,
							 @Nullable Bundle savedInstanceState) {
		binding = FragmentTutorRequestsBinding.inflate(inflater, container, false);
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

		if (FirebaseAuth.getInstance().getCurrentUser() == null) {
			showSnackbar(getString(R.string.error_auth));
			return;
		}
		currentTutorId = FirebaseAuth.getInstance().getCurrentUser().getUid();

		setupRecyclerView();
		setupViewModel();
		setupSwipeRefresh();
	}

	/**
	 * Sets up recycler view.
	 */
	private void setupRecyclerView() {
		adapter = new TutorRequestsAdapter(this);
		binding.rvRequests.setLayoutManager(new LinearLayoutManager(requireContext()));
		binding.rvRequests.setAdapter(adapter);
	}

	/**
	 * Sets up view model.
	 */
	private void setupViewModel() {
		viewModel = new ViewModelProvider(this).get(SessionsListViewModel.class);
		viewModel.startListening(currentTutorId, true);

		viewModel.getAllSessions().observe(getViewLifecycleOwner(), sessions -> {
			List<Session> pending = viewModel.getTutorPendingRequests(sessions);

			if (pending.isEmpty()) {
				showEmptyState();
			} else {
				hideEmptyState();
				adapter.submitList(new ArrayList<>(pending));
			}

			binding.tvRequestCount.setText(getResources().getQuantityString(
					R.plurals.pending_requests_count, pending.size(), pending.size()));
		});

		viewModel.getActionResult().observe(getViewLifecycleOwner(), result -> {
			if (result == null) {
				return;
			}
			if ("accepted".equals(result)) {
				showSnackbar(getString(R.string.request_accepted_tutor));
			} else if ("declined".equals(result)) {
				showSnackbar(getString(R.string.request_declined));
			} else if (result.startsWith("error:")) {
				showSnackbar(toFriendlyError(result.substring(6)));
			}
		});

		viewModel.getError().observe(getViewLifecycleOwner(), error -> {
			if (error != null) {
				showSnackbar(toFriendlyError(error));
			}
		});
	}

	/**
	 * Sets up swipe refresh.
	 */
	private void setupSwipeRefresh() {
		binding.swipeRefresh.setColorSchemeColors(
				ContextCompat.getColor(requireContext(), R.color.colorPrimary));
		binding.swipeRefresh.setOnRefreshListener(() -> {
			viewModel.startListening(currentTutorId, true);
			binding.swipeRefresh.setRefreshing(false);
		});
	}

	@Override
	/**
	 * On accept.
	 *
	 * @param session the session value
	 */
	public void onAccept(Session session) {
		new MaterialAlertDialogBuilder(requireContext())
				.setTitle(R.string.accept_session_request_title)
				.setMessage(getString(R.string.accept_session_request_message,
						session.getStudentDisplayName(),
						session.getSubject() != null ? session.getSubject() : getString(R.string.general_subject),
						session.getFormattedShortDate(),
						session.getFormattedTime()))
				.setPositiveButton(R.string.accept, (dialog, which) ->
						viewModel.acceptSession(session.getSessionId()))
				.setNegativeButton(R.string.cancel, null)
				.show();
	}

	@Override
	/**
	 * On decline.
	 *
	 * @param session the session value
	 */
	public void onDecline(Session session) {
		DialogDeclineReasonBinding dialogBinding = DialogDeclineReasonBinding.inflate(
				LayoutInflater.from(requireContext()));

		new MaterialAlertDialogBuilder(requireContext())
				.setTitle(R.string.decline_request)
				.setMessage(getString(R.string.decline_request_message, session.getStudentDisplayName()))
				.setView(dialogBinding.getRoot())
				.setPositiveButton(R.string.decline, (dialog, which) -> {
					String reason = dialogBinding.etDeclineReason.getText() != null
							? dialogBinding.etDeclineReason.getText().toString().trim() : "";
					viewModel.declineSession(session.getSessionId(), reason);
				})
				.setNegativeButton(R.string.cancel, null)
				.show();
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
		if (!safeNavigate(R.id.action_tutorRequests_to_sessionDetail, args)) {
			showSnackbar(getString(R.string.error_generic));
		}
	}

	@Override
	public void onViewStudent(Session session) {
		Bundle args = new Bundle();
		args.putString("sessionId", session.getSessionId());
		args.putString("studentId", session.getStudentId());
		if (!safeNavigate(R.id.action_tutorRequests_to_studentProfile, args)) {
			showSnackbar(getString(R.string.error_generic));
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
	 * Performs show empty state.
	 */
	private void showEmptyState() {
		binding.layoutEmptyState.setVisibility(View.VISIBLE);
		binding.rvRequests.setVisibility(View.GONE);
	}

	/**
	 * Performs hide empty state.
	 */
	private void hideEmptyState() {
		binding.layoutEmptyState.setVisibility(View.GONE);
		binding.rvRequests.setVisibility(View.VISIBLE);
	}

	/**
	 * Performs show snackbar.
	 * @param msg the msg value
	 */
	private void showSnackbar(String msg) {
		if (binding != null) {
			Snackbar.make(binding.getRoot(), msg, Snackbar.LENGTH_LONG).show();
		}
	}

	/**
	 * Performs to friendly error.
	 * @param message the message value
	 * @return the resulting value
	 */
	private String toFriendlyError(String message) {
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

	@Override
	/**
	 * On destroy view.
	 */
	public void onDestroyView() {
		super.onDestroyView();
		if (viewModel != null) {
			viewModel.stopListening();
		}
		binding = null;
	}
}
