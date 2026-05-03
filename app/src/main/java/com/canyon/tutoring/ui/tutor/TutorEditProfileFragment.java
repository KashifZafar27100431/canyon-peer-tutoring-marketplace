/*
 * TutorEditProfileFragment.java
 *
 * Purpose: Tutor profile edit destination for tutor navigation graph
 * Layer:   Fragment
 * Pattern: MVVM
 *
 * User Stories: US-18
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
import androidx.navigation.Navigation;

import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.FragmentTutorEditProfileBinding;
import com.canyon.tutoring.model.TutorProfile;
import com.canyon.tutoring.model.User;
import com.canyon.tutoring.repository.TutorRepository;
import com.canyon.tutoring.viewmodel.ProfileViewModel;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.Timestamp;

import java.util.ArrayList;
import java.util.List;

/**
 * Tutor edit profile screen with tutor-specific fields.
 */
public class TutorEditProfileFragment extends Fragment {

	/** ViewBinding reference for this fragment layout. */
	/**
	 * Holds the binding value.
	 */
	private FragmentTutorEditProfileBinding binding;
	/**
	 * Holds the profileViewModel value.
	 */
	private ProfileViewModel profileViewModel;
	/**
	 * Stores the tutorRepository instance.
	 */
	private final TutorRepository tutorRepository = new TutorRepository();
	/**
	 * Holds the currentUser value.
	 */
	private User currentUser;
	/**
	 * Holds the currentTutorProfile value.
	 */
	private TutorProfile currentTutorProfile;

	@Nullable
	@Override
	public View onCreateView(@NonNull LayoutInflater inflater,
							 @Nullable ViewGroup container,
							 @Nullable Bundle savedInstanceState) {
		binding = FragmentTutorEditProfileBinding.inflate(inflater, container, false);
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

		setupClicks();
		observe();
		loadData();
	}

	/**
	 * Sets up clicks.
	 */
	private void setupClicks() {
		binding.btnSaveChanges.setOnClickListener(v -> saveChanges());
		binding.btnCancelChanges.setOnClickListener(v -> safePopBackStack());
	}

	/**
	 * Performs load data.
	 */
	private void loadData() {
		FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
		if (user == null) return;
		profileViewModel.loadProfile(user.getUid());
		tutorRepository.getTutorProfileByUserId(user.getUid(), profile -> {
			currentTutorProfile = profile;
			if (binding == null || profile == null) return;
			binding.etBio.setText(profile.getBio() != null ? profile.getBio() : "");
			binding.etHourlyRate.setText(String.valueOf(profile.getHourlyRate()));
			binding.etSubjects.setText(profile.getSubjectsString());
		}, error -> {
			if (binding != null) {
				Snackbar.make(binding.getRoot(), R.string.error_generic, Snackbar.LENGTH_LONG).show();
			}
		});
	}

	/**
	 * Observe.
	 */
	private void observe() {
		profileViewModel.getUser().observe(getViewLifecycleOwner(), user -> {
			currentUser = user;
			if (binding == null || user == null) return;
			binding.etFirstName.setText(user.getFirstName() != null ? user.getFirstName() : "");
			binding.etLastName.setText(user.getLastName() != null ? user.getLastName() : "");
			binding.etPhone.setText(user.getPhone() != null ? user.getPhone() : "");
		});

		profileViewModel.isLoading().observe(getViewLifecycleOwner(), loading -> {
			if (binding == null) return;
			boolean isLoading = loading != null && loading;
			binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
			binding.btnSaveChanges.setEnabled(!isLoading);
		});

		profileViewModel.getSaveResult().observe(getViewLifecycleOwner(), success -> {
			if (binding == null || success == null) return;
			if (success) {
				Snackbar.make(binding.getRoot(), R.string.save_profile_success, Snackbar.LENGTH_SHORT).show();
				safePopBackStack();
			}
		});
	}

	/**
	 * Safely pops the current destination from the back stack.
	 */
	private void safePopBackStack() {
		if (binding == null || !isAdded()) {
			return;
		}
		try {
			Navigation.findNavController(binding.getRoot()).popBackStack();
		} catch (IllegalArgumentException | IllegalStateException ignored) {
		}
	}

	/**
	 * Performs save changes.
	 */
	private void saveChanges() {
		if (binding == null || currentUser == null) return;

		String firstName = getField(binding.etFirstName.getText() != null ? binding.etFirstName.getText().toString() : "");
		String lastName = getField(binding.etLastName.getText() != null ? binding.etLastName.getText().toString() : "");
		String phone = getField(binding.etPhone.getText() != null ? binding.etPhone.getText().toString() : "");
		String bio = getField(binding.etBio.getText() != null ? binding.etBio.getText().toString() : "");
		String hourlyRateText = getField(binding.etHourlyRate.getText() != null ? binding.etHourlyRate.getText().toString() : "");
		String subjectsText = getField(binding.etSubjects.getText() != null ? binding.etSubjects.getText().toString() : "");

		if (firstName.isEmpty() || lastName.isEmpty()) {
			Snackbar.make(binding.getRoot(), R.string.error_required_fields, Snackbar.LENGTH_LONG).show();
			return;
		}

		currentUser.setFirstName(firstName);
		currentUser.setLastName(lastName);
		currentUser.setPhone(phone);
		profileViewModel.saveProfile(currentUser);

		if (currentTutorProfile == null) {
			currentTutorProfile = new TutorProfile();
			currentTutorProfile.setTutorId(currentUser.getUid());
			currentTutorProfile.setUserId(currentUser.getUid());
			currentTutorProfile.setCreatedAt(Timestamp.now());
		}

		currentTutorProfile.setFirstName(firstName);
		currentTutorProfile.setLastName(lastName);
		currentTutorProfile.setDisplayName(firstName + " " + lastName);
		currentTutorProfile.setBio(bio);

		try {
			currentTutorProfile.setHourlyRate(hourlyRateText.isEmpty() ? 0.0 : Double.parseDouble(hourlyRateText));
		} catch (NumberFormatException ignored) {
			currentTutorProfile.setHourlyRate(0.0);
		}

		List<String> subjects = new ArrayList<>();
		if (!subjectsText.isEmpty()) {
			String[] split = subjectsText.split(",");
			for (String value : split) {
				String trimmed = value.trim();
				if (!trimmed.isEmpty()) subjects.add(trimmed);
			}
		}
		currentTutorProfile.setSubjects(subjects);
		currentTutorProfile.setUpdatedAt(Timestamp.now());

		tutorRepository.updateProfile(currentTutorProfile,
				v -> {
				},
				error -> {
					if (binding != null) {
						Snackbar.make(binding.getRoot(), R.string.error_generic, Snackbar.LENGTH_LONG).show();
					}
				});
	}

	/**
	 * Returns the field.
	 *
	 * @param value the value value
	 * @return the String value
	 */
	private String getField(String value) {
		return value != null ? value.trim() : "";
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
