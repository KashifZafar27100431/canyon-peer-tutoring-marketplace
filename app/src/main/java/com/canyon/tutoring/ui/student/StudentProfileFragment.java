/*
 * StudentProfileFragment.java
 *
 * Purpose: Displays student profile summary and routes to edit profile and wallet
 * Layer:   Fragment
 * Pattern: MVVM
 *
 * User Stories: US-37, US-38
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.ui.student;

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
import com.canyon.tutoring.databinding.FragmentStudentProfileBinding;
import com.canyon.tutoring.model.User;
import com.canyon.tutoring.ui.auth.LoginActivity;
import com.canyon.tutoring.util.AvatarUtils;
import com.canyon.tutoring.util.PrefsHelper;
import com.canyon.tutoring.viewmodel.ProfileViewModel;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * Student profile landing screen.
 */
public class StudentProfileFragment extends Fragment {

    /** ViewBinding reference for this fragment layout. */
    /**
     * Holds the binding value.
     */
    private FragmentStudentProfileBinding binding;
    /**
     * Holds the profileViewModel value.
     */
    private ProfileViewModel profileViewModel;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentStudentProfileBinding.inflate(inflater, container, false);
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

        setupUi();
        observeViewModels();

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            String uid = user.getUid();
            profileViewModel.loadProfile(uid);
        }
    }

    /**
     * Sets up ui.
     */
    private void setupUi() {
        binding.btnEditProfile.setOnClickListener(v ->
                safeNavigate(v, R.id.action_profile_to_editProfile));

        binding.btnParentRequests.setOnClickListener(v ->
                safeNavigate(v, R.id.action_studentProfile_to_parentRequests));

        binding.btnAdvisorRequests.setOnClickListener(v ->
                safeNavigate(v, R.id.action_studentProfile_to_advisorRequests));

        binding.btnSignOut.setOnClickListener(v -> signOut());
    }

    /**
     * Performs observe view models.
     */
    private void observeViewModels() {
        profileViewModel.getUser().observe(getViewLifecycleOwner(), this::renderUser);

        profileViewModel.isLoading().observe(getViewLifecycleOwner(), loading -> {
            if (binding == null) return;
            boolean isLoading = loading != null && loading;
            binding.shimmerLayout.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.contentGroup.setVisibility(isLoading ? View.GONE : View.VISIBLE);
        });

        profileViewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null && binding != null) {
                Snackbar.make(binding.getRoot(), R.string.error_generic, Snackbar.LENGTH_LONG).show();
            }
        });

    }

    /**
     * Performs render user.
     * @param user the user value
     */
    private void renderUser(@Nullable User user) {
        if (binding == null || user == null) return;
        String fullName = user.getFullName() != null ? user.getFullName() : "";
        binding.tvName.setText(fullName);
        binding.tvEmail.setText(user.getEmail() != null ? user.getEmail() : "");
        binding.chipStudentRole.setText(R.string.student);

        AvatarUtils.setupAvatar(requireContext(), binding.tvAvatarInitials,
                fullName, user.getInitials());
    }

    /**
     * Sign out.
     */
    private void signOut() {
        PrefsHelper.setLastKnownRole(requireContext(), null);
        profileViewModel.signOut();
        Intent intent = new Intent(requireContext(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    /**
     * Performs safe navigation by checking that the current destination exposes the action.
     *
     * @param source source view attached to NavController
     * @param actionId navigation action ID
     */
    private void safeNavigate(@NonNull View source, int actionId) {
        NavController navController = Navigation.findNavController(source);
        if (navController.getCurrentDestination() != null
                && navController.getCurrentDestination().getAction(actionId) != null) {
            navController.navigate(actionId);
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
