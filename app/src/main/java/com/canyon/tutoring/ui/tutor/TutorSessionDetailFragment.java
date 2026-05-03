/*
 * TutorSessionDetailFragment.java
 *
 * Purpose: Displays complete tutor-side session details and status actions
 * Layer:   Fragment
 * Pattern: MVVM
 *
 * User Stories: US-16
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

import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.DialogDeclineReasonBinding;
import com.canyon.tutoring.databinding.FragmentTutorSessionDetailBinding;
import com.canyon.tutoring.model.Session;
import com.canyon.tutoring.util.AvatarUtils;
import com.canyon.tutoring.viewmodel.SessionsListViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;

import java.util.List;
import java.util.Locale;

/**
 * Tutor-side session detail fragment.
 */
public class TutorSessionDetailFragment extends Fragment {

	/** ViewBinding reference for this fragment layout. */
	/**
	 * Holds the binding value.
	 */
	private FragmentTutorSessionDetailBinding binding;
	/**
	 * Holds the viewModel value.
	 */
	private SessionsListViewModel viewModel;
	/**
	 * Holds the currentSession value.
	 */
	private Session currentSession;
	/**
	 * Holds the tutorId value.
	 */
	private String tutorId = "";
	/**
	 * Holds the sessionId value.
	 */
	private String sessionId = "";

	@Nullable
	@Override
	public View onCreateView(@NonNull LayoutInflater inflater,
							 @Nullable ViewGroup container,
							 @Nullable Bundle savedInstanceState) {
		binding = FragmentTutorSessionDetailBinding.inflate(inflater, container, false);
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

		if (FirebaseAuth.getInstance().getCurrentUser() != null) {
			tutorId = FirebaseAuth.getInstance().getCurrentUser().getUid();
		}
		if (getArguments() != null) {
			sessionId = getArguments().getString("sessionId", "");
		}

		setupToolbar();
		setupViewModel();
		setupStaticActions();
		if (sessionId.isEmpty()) {
			showSnackbar(getString(R.string.error_not_found));
			safeNavigateUp();
			return;
		}
		if (!tutorId.isEmpty()) {
			viewModel.startListening(tutorId, true);
		}
	}

	/**
	 * Sets up toolbar.
	 */
	private void setupToolbar() {
		binding.toolbar.setNavigationOnClickListener(v -> safeNavigateUp());
	}

	/**
	 * Sets up static actions.
	 */
	private void setupStaticActions() {
		binding.btnMessageStudent.setOnClickListener(v -> {
			if (currentSession != null) {
				navigateToChat(currentSession);
			}
		});
	}

	/**
	 * Sets up view model.
	 */
	private void setupViewModel() {
		binding.progressBar.setVisibility(View.VISIBLE);
		binding.contentContainer.setVisibility(View.GONE);

		viewModel.getAllSessions().observe(getViewLifecycleOwner(), sessions -> {
			if (sessions == null || sessionId.isEmpty()) return;
			Session selected = findSessionById(sessions, sessionId);
			if (selected != null) {
				currentSession = selected;
				bindSession(selected);
				if (binding != null) {
					binding.progressBar.setVisibility(View.GONE);
					binding.contentContainer.setVisibility(View.VISIBLE);
				}
			}
		});

		viewModel.getActionResult().observe(getViewLifecycleOwner(), result -> {
			if (binding == null || result == null) return;
			binding.progressBar.setVisibility(View.GONE);
			if (result.startsWith("error:")) {
				showSnackbar(toFriendlyError(result.substring(6)));
				return;
			}
			if ("accepted".equals(result)) {
				showSnackbar(getString(R.string.request_accepted_tutor));
			} else if ("declined".equals(result)) {
				showSnackbar(getString(R.string.request_declined));
				safeNavigateUp();
			} else if ("completed".equals(result)) {
				showSnackbar(getString(R.string.session_marked_complete_success));
			} else if (result.contains("cancelled")) {
				showSnackbar(getString(R.string.session_cancelled));
			}
		});

		viewModel.getError().observe(getViewLifecycleOwner(), error -> {
			if (error != null) {
				if (binding != null) {
					binding.progressBar.setVisibility(View.GONE);
				}
				showSnackbar(toFriendlyError(error));
			}
		});
	}

	/**
	 * Performs find session by id.
	 * @param sessions the sessions value
	 * @param id the id value
	 * @return the resulting value
	 */
	private Session findSessionById(List<Session> sessions, String id) {
		for (Session session : sessions) {
			if (session != null && id.equals(session.getSessionId())) {
				return session;
			}
		}
		return null;
	}

	/**
	 * Performs bind session.
	 * @param session the session value
	 */
	private void bindSession(@NonNull Session session) {
		binding.tvHeaderSubject.setText(session.getSubject() != null
				? session.getSubject() : getString(R.string.session_details));

		String displayName = session.getStudentDisplayName();
		String initials = session.getStudentInitials();
		if (initials == null || initials.trim().isEmpty()) {
			initials = "S";
		}
		binding.tvStudentName.setText(displayName);
		binding.tvStudentInitials.setText(initials);
		if (binding.tvStudentInitials.getBackground() != null) {
			binding.tvStudentInitials.getBackground().mutate().setTint(
					AvatarUtils.getAvatarColor(displayName));
		}

		binding.tvDetailDate.setText(session.getFormattedDate());
		binding.tvDetailTime.setText(getString(R.string.session_time_range_format,
				session.getFormattedTime(), session.getFormattedEndTime()));
		binding.tvDetailDuration.setText(getString(R.string.duration_minutes_format,
				session.getDurationMinutes()));
		binding.tvDetailSubject.setText(session.getSubject() != null
				? session.getSubject() : getString(R.string.general_subject));

		if (session.getNotes() != null && !session.getNotes().trim().isEmpty()) {
			binding.llNotesSection.setVisibility(View.VISIBLE);
			binding.tvDetailNotes.setText(session.getNotes());
		} else {
			binding.llNotesSection.setVisibility(View.GONE);
		}

		binding.tvDetailRate.setText(String.format(Locale.getDefault(),
				getString(R.string.hourly_rate_format), session.getHourlyRate()));
		binding.tvDetailDurationCost.setText(getString(R.string.duration_minutes_format,
				session.getDurationMinutes()));
		binding.tvDetailTotal.setText(session.getFormattedAmount());

		if (session.isPaid()) {
			binding.tvPaymentStatus.setText(R.string.payment_received_detail);
			binding.tvPaymentStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.colorSuccess));
		} else {
			binding.tvPaymentStatus.setText(R.string.payment_awaiting_detail);
			binding.tvPaymentStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.colorWarning));
		}

		bindStatusChip(session);
		renderActionButtons(session);
	}

	/**
	 * Performs render action buttons.
	 * @param session the session value
	 */
	private void renderActionButtons(@NonNull Session session) {
		binding.btnAccept.setVisibility(View.GONE);
		binding.btnDecline.setVisibility(View.GONE);
		binding.btnMarkComplete.setVisibility(View.GONE);
		binding.btnCancelSession.setVisibility(View.GONE);
		binding.tvActionInfo.setVisibility(View.GONE);

		String status = session.getStatus() != null ? session.getStatus() : "";
		switch (status) {
			case "pending":
				binding.btnAccept.setVisibility(View.VISIBLE);
				binding.btnDecline.setVisibility(View.VISIBLE);
				binding.btnAccept.setOnClickListener(v -> confirmAccept(session));
				binding.btnDecline.setOnClickListener(v -> showDeclineDialog(session));
				break;
			case "confirmed":
			case "active":
				if (!session.isPaid()) {
					binding.tvActionInfo.setVisibility(View.VISIBLE);
					binding.tvActionInfo.setText(R.string.awaiting_payment_info);
					binding.btnCancelSession.setVisibility(View.VISIBLE);
					binding.btnCancelSession.setText(R.string.cancel_session);
					binding.btnCancelSession.setOnClickListener(v -> confirmCancel(session));
				} else {
					binding.btnMarkComplete.setVisibility(View.VISIBLE);
					binding.btnCancelSession.setVisibility(View.VISIBLE);
					binding.btnCancelSession.setText(R.string.cancel_with_refund);
					binding.btnMarkComplete.setOnClickListener(v -> confirmMarkComplete(session));
					binding.btnCancelSession.setOnClickListener(v -> confirmCancel(session));
				}
				break;
			case "completed":
				binding.tvActionInfo.setVisibility(View.VISIBLE);
				binding.tvActionInfo.setText(buildCompletedInfo(session));
				break;
			case "cancelled":
				binding.tvActionInfo.setVisibility(View.VISIBLE);
				String cancelReason = session.getCancelReason();
				if (cancelReason == null || cancelReason.trim().isEmpty()) {
					binding.tvActionInfo.setText(getString(R.string.cancelled));
				} else {
					binding.tvActionInfo.setText(getString(R.string.cancelled_with_reason, cancelReason));
				}
				break;
			default:
				break;
		}
	}

	/**
	 * Build completed info and returns the result.
	 *
	 * @param session the session value
	 * @return the String value
	 */
	private String buildCompletedInfo(@NonNull Session session) {
		String completed = getString(R.string.session_completed_info, session.getFormattedDate());
		Double rating = session.getStudentRating();
		boolean hasReview = session.hasStudentReview() || rating != null;
		if (!hasReview) {
			return completed + "\n" + getString(R.string.student_review_not_submitted);
		}

		String reviewState = rating != null
				? getString(R.string.student_review_rating_format, rating)
				: getString(R.string.student_review_received);
		String comment = session.getStudentReview();
		if (comment != null && !comment.trim().isEmpty()) {
			return completed + "\n" + reviewState + "\n\"" + comment.trim() + "\"";
		}
		return completed + "\n" + reviewState;
	}

	/**
	 * Performs bind status chip.
	 * @param session the session value
	 */
	private void bindStatusChip(@NonNull Session session) {
		String status = session.getStatus() != null ? session.getStatus() : "";
		int bgColor;
		int textColor;
		int dotColor;
		int label;

		switch (status) {
			case "pending":
				label = R.string.status_pending_with_icon;
				bgColor = R.color.colorWarningBg;
				textColor = R.color.colorStatusPendingText;
				dotColor = R.color.colorWarning;
				break;
			case "confirmed":
			case "active":
				if (session.isPaid()) {
					label = R.string.status_confirmed_with_icon;
					bgColor = R.color.colorSuccessBg;
					textColor = R.color.colorStatusConfirmedText;
					dotColor = R.color.colorSuccess;
				} else {
					label = R.string.status_awaiting_payment;
					bgColor = R.color.colorInfoBg;
					textColor = R.color.colorInfo;
					dotColor = R.color.colorInfo;
				}
				break;
			case "completed":
				label = R.string.status_completed_with_icon;
				bgColor = R.color.colorSurfaceVariant;
				textColor = R.color.colorTextSecondary;
				dotColor = R.color.colorTextHint;
				break;
			case "cancelled":
				label = R.string.status_cancelled_with_icon;
				bgColor = R.color.colorErrorBg;
				textColor = R.color.colorStatusCancelledText;
				dotColor = R.color.colorError;
				break;
			default:
				label = R.string.pending;
				bgColor = R.color.colorSurfaceVariant;
				textColor = R.color.colorTextSecondary;
				dotColor = R.color.colorTextHint;
				break;
		}

		binding.tvStatus.setText(label);
		binding.tvStatus.setTextColor(ContextCompat.getColor(requireContext(), textColor));
		if (binding.statusChip.getBackground() != null) {
			binding.statusChip.getBackground().mutate().setTint(
					ContextCompat.getColor(requireContext(), bgColor));
		}
		if (binding.statusDot.getBackground() != null) {
			binding.statusDot.getBackground().mutate().setTint(
					ContextCompat.getColor(requireContext(), dotColor));
		}
	}

	/**
	 * Performs confirm accept.
	 * @param session the session value
	 */
	private void confirmAccept(@NonNull Session session) {
		new MaterialAlertDialogBuilder(requireContext())
				.setTitle(R.string.accept_session)
				.setMessage(getString(R.string.accept_session_detail_message,
						session.getStudentDisplayName(),
						session.getSubject() != null ? session.getSubject() : getString(R.string.general_subject),
						session.getFormattedDate(),
						session.getFormattedTime(),
						session.getDurationMinutes(),
						session.getFormattedAmount()))
				.setPositiveButton(R.string.accept, (dialog, which) -> {
					binding.progressBar.setVisibility(View.VISIBLE);
					viewModel.acceptSession(session.getSessionId());
				})
				.setNegativeButton(R.string.cancel, null)
				.show();
	}

	/**
	 * Performs show decline dialog.
	 * @param session the session value
	 */
	private void showDeclineDialog(@NonNull Session session) {
		DialogDeclineReasonBinding dialogBinding = DialogDeclineReasonBinding.inflate(
				LayoutInflater.from(requireContext()));

		new MaterialAlertDialogBuilder(requireContext())
				.setTitle(R.string.decline_request)
				.setMessage(getString(R.string.decline_request_message, session.getStudentDisplayName()))
				.setView(dialogBinding.getRoot())
				.setPositiveButton(R.string.decline, (dialog, which) -> {
					String reason = dialogBinding.etDeclineReason.getText() != null
							? dialogBinding.etDeclineReason.getText().toString().trim() : "";
					binding.progressBar.setVisibility(View.VISIBLE);
					viewModel.declineSession(session.getSessionId(), reason);
				})
				.setNegativeButton(R.string.cancel, null)
				.show();
	}

	/**
	 * Performs confirm mark complete.
	 * @param session the session value
	 */
	private void confirmMarkComplete(@NonNull Session session) {
		new MaterialAlertDialogBuilder(requireContext())
				.setTitle(R.string.mark_complete_title)
				.setMessage(getString(R.string.mark_complete_detail_message,
						session.getStudentDisplayName()))
				.setPositiveButton(R.string.yes_complete, (dialog, which) -> {
					binding.progressBar.setVisibility(View.VISIBLE);
					viewModel.completeSession(session.getSessionId());
				})
				.setNegativeButton(R.string.cancel, null)
				.show();
	}

	/**
	 * Performs confirm cancel.
	 * @param session the session value
	 */
	private void confirmCancel(@NonNull Session session) {
		int messageId = session.isPaid()
				? R.string.cancel_with_refund_message
				: R.string.cancel_session_message;
		new MaterialAlertDialogBuilder(requireContext())
				.setTitle(R.string.cancel_session_title)
				.setMessage(getString(messageId, session.getFormattedAmount()))
				.setPositiveButton(R.string.yes_cancel, (dialog, which) -> {
					binding.progressBar.setVisibility(View.VISIBLE);
					viewModel.cancelSession(session, "tutor");
				})
				.setNegativeButton(R.string.no_keep, null)
				.show();
	}

	/**
	 * Performs navigate to chat.
	 * @param session the session value
	 */
	private void navigateToChat(@NonNull Session session) {
		Bundle args = new Bundle();
		args.putString("chatId", "");
		args.putString("otherUserId", session.getStudentId());
		args.putString("otherUserName", session.getStudentDisplayName());
		if (!safeNavigate(R.id.action_tutor_session_to_chat, args)) {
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
	 * Safely navigates up in the current navigation stack.
	 */
	private void safeNavigateUp() {
		if (binding == null || !isAdded()) {
			return;
		}
		try {
			Navigation.findNavController(binding.getRoot()).navigateUp();
		} catch (IllegalArgumentException | IllegalStateException ignored) {
		}
	}

	/**
	 * Performs show snackbar.
	 * @param message the message value
	 */
	private void showSnackbar(String message) {
		if (binding != null) {
			Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_LONG).show();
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
		viewModel.stopListening();
		binding = null;
	}
}
