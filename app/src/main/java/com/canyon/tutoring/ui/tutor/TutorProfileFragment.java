/*
 * TutorProfileFragment.java
 *
 * Purpose: Tutor profile destination for tutor navigation graph
 * Layer:   Fragment
 * Pattern: MVVM
 *
 * User Stories: US-18
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.ui.tutor;

import android.content.Intent;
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
import com.canyon.tutoring.databinding.FragmentTutorProfileBinding;
import com.canyon.tutoring.model.TutorProfile;
import com.canyon.tutoring.ui.auth.LoginActivity;
import com.canyon.tutoring.util.AvatarUtils;
import com.canyon.tutoring.util.CurrencyUtils;
import com.canyon.tutoring.util.PrefsHelper;
import com.canyon.tutoring.viewmodel.ProfileViewModel;
import com.canyon.tutoring.viewmodel.TutorHomeViewModel;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.Locale;

/**
 * Tutor-specific profile screen with stats and action shortcuts.
 */
public class TutorProfileFragment extends Fragment {

	/** ViewBinding reference for this fragment layout. */
	/**
	 * Holds the binding value.
	 */
	private FragmentTutorProfileBinding binding;
	/**
	 * Holds the profileViewModel value.
	 */
	private ProfileViewModel profileViewModel;
	/**
	 * Holds the homeViewModel value.
	 */
	private TutorHomeViewModel homeViewModel;
	/**
	 * Holds the currentUserId value.
	 */
	private String currentUserId = "";

	@Nullable
	@Override
	public View onCreateView(@NonNull LayoutInflater inflater,
							 @Nullable ViewGroup container,
							 @Nullable Bundle savedInstanceState) {
		binding = FragmentTutorProfileBinding.inflate(inflater, container, false);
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
		profileViewModel = new ViewModelProvider(this).get(ProfileViewModel.class);
		homeViewModel = new ViewModelProvider(this).get(TutorHomeViewModel.class);

		setupClicks();
		observe();

		FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
		if (user != null) {
			currentUserId = user.getUid();
			profileViewModel.loadProfile(currentUserId);
			homeViewModel.loadDashboard(currentUserId);
		}
	}

	/**
	 * Sets up clicks.
	 */
	private void setupClicks() {
		binding.btnEditProfile.setOnClickListener(v -> safeNavigate(R.id.tutorEditProfileFragment));
		binding.btnSetAvailability.setOnClickListener(v -> safeNavigate(R.id.availabilityFragment));
		binding.btnSignOut.setOnClickListener(v -> signOut());
	}

	/**
	 * Observe.
	 */
	private void observe() {
		profileViewModel.getUser().observe(getViewLifecycleOwner(), user -> {
			if (user == null || binding == null) return;
			binding.tvName.setText(user.getFullName());
			binding.tvEmail.setText(user.getEmail() != null ? user.getEmail() : "");
			AvatarUtils.setupAvatar(requireContext(), binding.tvInitials,
					user.getFullName(), user.getInitials());
		});

		homeViewModel.getTutorProfile().observe(getViewLifecycleOwner(), this::bindTutorProfile);

		homeViewModel.getCompletionRate().observe(getViewLifecycleOwner(), value -> {
			if (binding == null || value == null) return;
			binding.tvStatCompletion.setText(String.format(Locale.getDefault(), "%.0f%%", value));
		});

		homeViewModel.getActiveStudentCount().observe(getViewLifecycleOwner(), count -> {
			if (binding == null || count == null) return;
			binding.tvStatStudents.setText(String.valueOf(count));
		});

		profileViewModel.getError().observe(getViewLifecycleOwner(), error -> {
			if (error != null && binding != null) {
				Snackbar.make(binding.getRoot(), R.string.error_generic, Snackbar.LENGTH_LONG).show();
			}
		});
	}

	/**
	 * Performs bind tutor profile.
	 * @param profile the profile value
	 */
	private void bindTutorProfile(TutorProfile profile) {
		if (profile == null || binding == null) return;
		binding.chipVerified.setVisibility(View.VISIBLE);
		binding.tvStatRating.setText(String.format(Locale.getDefault(), "%.1f", profile.getAverageRating()));
		binding.tvStatSessions.setText(String.valueOf(profile.getTotalSessions()));
		binding.tvBio.setText(profile.getBio() != null && !profile.getBio().isEmpty()
				? profile.getBio() : getString(R.string.bio_hint));
		binding.tvSubjects.setText(getString(R.string.subjects) + ": " + profile.getSubjectsString());
		binding.tvHourlyRate.setText(getString(R.string.hourly_rate) + ": "
				+ CurrencyUtils.formatCurrency(profile.getHourlyRate()) + getString(R.string.per_hour_suffix));
	}

	/**
	 * Safe navigate.
	 *
	 * @param destinationId the destinationId value
	 */
	private void safeNavigate(int destinationId) {
		if (binding == null) return;
		try {
			NavController navController = Navigation.findNavController(binding.getRoot());
			if (navController.getCurrentDestination() != null) {
				navController.navigate(destinationId);
			}
		} catch (IllegalArgumentException | IllegalStateException ignored) {
		}
	}

	/**
	 * Sign out.
	 */
	private void signOut() {
		profileViewModel.signOut();
		PrefsHelper.setLastKnownRole(requireContext(), null);
		Intent intent = new Intent(requireContext(), LoginActivity.class);
		intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
		startActivity(intent);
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
