/*
 * ProfileFragment.java
 *
 * Purpose: User profile viewing and editing screen
 * Layer:   Fragment
 * Pattern: MVVM
 *
 * User Stories: US-37, US-38
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.ui.shared;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.ArrayAdapter;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.FragmentProfileBinding;
import com.canyon.tutoring.model.User;
import com.canyon.tutoring.ui.auth.LoginActivity;
import com.canyon.tutoring.util.AvatarUtils;
import com.canyon.tutoring.util.PrefsHelper;
import com.canyon.tutoring.viewmodel.AdvisorViewModel;
import com.canyon.tutoring.viewmodel.ParentViewModel;
import com.canyon.tutoring.viewmodel.ProfileViewModel;
import com.google.android.material.chip.Chip;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Fragment for viewing and editing the current user's profile.
 */
public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    private ProfileViewModel viewModel;
    private AdvisorViewModel advisorViewModel;
    private ParentViewModel parentViewModel;
    private User currentUser;
    private String currentUserRole;

    private final List<String> selectedSubjects = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(ProfileViewModel.class);
        advisorViewModel = new ViewModelProvider(this).get(AdvisorViewModel.class);
        parentViewModel = new ViewModelProvider(this).get(ParentViewModel.class);

        setupButtons();
        setupTutorSubjectsUi();
        observeViewModel();

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            viewModel.loadProfile(user.getUid());
        }
    }

    private void setupButtons() {
        binding.btnSave.setOnClickListener(v -> saveProfile());
        binding.btnSignOut.setOnClickListener(v -> signOut());
        binding.btnAdvisorRequestLink.setOnClickListener(v -> showRoleLinkDialog());
        binding.btnAdvisorEditProfile.setOnClickListener(this::navigateToRoleEditProfile);
    }

    private void setupTutorSubjectsUi() {
        if (binding == null) return;

        boolean isTutor = "tutor".equals(currentUserRole);
        binding.cardTutorSubjects.setVisibility(isTutor ? View.VISIBLE : View.GONE);
        if (!isTutor) return;

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                requireContext(), R.array.subjects, android.R.layout.simple_list_item_1);
        binding.actvSubjectInput.setAdapter(adapter);

        binding.btnAddSubject.setOnClickListener(v -> {
            String value = binding.actvSubjectInput.getText() != null
                    ? binding.actvSubjectInput.getText().toString().trim() : "";
            if (value.isEmpty()) return;
            if (selectedSubjects.contains(value)) {
                Snackbar.make(binding.getRoot(), R.string.subject_exists, Snackbar.LENGTH_SHORT).show();
                return;
            }
            selectedSubjects.add(value);
            renderSubjectChips();
            binding.actvSubjectInput.setText("");
        });

        binding.btnSaveSubjects.setOnClickListener(v -> {
            if (selectedSubjects.isEmpty()) {
                Snackbar.make(binding.getRoot(), R.string.error_no_subjects, Snackbar.LENGTH_LONG).show();
                return;
            }
            String uid = FirebaseAuth.getInstance().getUid();
            if (uid == null) return;
            viewModel.updateTutorSubjects(uid, selectedSubjects);
        });

        viewModel.getSubjectsSaved().observe(getViewLifecycleOwner(), ok -> {
            if (Boolean.TRUE.equals(ok)) {
                Snackbar.make(binding.getRoot(), R.string.subjects_saved, Snackbar.LENGTH_SHORT).show();
            }
        });
    }

    private void renderSubjectChips() {
        if (binding == null) return;
        binding.chipGroupSubjects.removeAllViews();
        for (String item : selectedSubjects) {
            Chip chip = new Chip(requireContext());
            chip.setText(item);
            chip.setCloseIconVisible(true);
            chip.setOnCloseIconClickListener(v -> {
                selectedSubjects.remove(item);
                renderSubjectChips();
            });
            binding.chipGroupSubjects.addView(chip);
        }
    }

    private void observeViewModel() {
        viewModel.getUser().observe(getViewLifecycleOwner(), user -> {
            if (user != null) {
                currentUser = user;
                currentUserRole = user.getPrimaryRole();
                populateProfile(user);
                applyRoleUi();
                setupTutorSubjectsUi();
            }
        });

        viewModel.isLoading().observe(getViewLifecycleOwner(), loading -> {
            binding.shimmerLayout.setVisibility(loading ? View.VISIBLE : View.GONE);
            binding.btnSave.setEnabled(!loading);
        });

        viewModel.getSaveResult().observe(getViewLifecycleOwner(), success -> {
            if (success != null && success) {
                Snackbar.make(binding.getRoot(), getString(R.string.profile_saved), Snackbar.LENGTH_SHORT).show();
            }
        });

        viewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                Snackbar.make(binding.getRoot(), getString(R.string.error_generic), Snackbar.LENGTH_LONG).show();
            }
        });

        advisorViewModel.getAction().observe(getViewLifecycleOwner(), action -> {
            if (action != null && !action.trim().isEmpty()) {
                Snackbar.make(binding.getRoot(), action, Snackbar.LENGTH_LONG).show();
            }
        });

        advisorViewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null && !error.trim().isEmpty()) {
                Snackbar.make(binding.getRoot(), error, Snackbar.LENGTH_LONG).show();
            }
        });

        parentViewModel.getAction().observe(getViewLifecycleOwner(), action -> {
            if (action != null && !action.trim().isEmpty()) {
                Snackbar.make(binding.getRoot(), action, Snackbar.LENGTH_LONG).show();
            }
        });

        parentViewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null && !error.trim().isEmpty()) {
                Snackbar.make(binding.getRoot(), error, Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void populateProfile(User user) {
        binding.tvName.setText(user.getFullName());
        binding.tvEmail.setText(user.getEmail() != null ? user.getEmail() : "");

        String role = user.getPrimaryRole() != null ? user.getPrimaryRole() : "";
        if (!role.isEmpty()) {
            binding.tvRole.setVisibility(View.VISIBLE);
            binding.tvRole.setText(role.substring(0, 1).toUpperCase() + role.substring(1));
        } else {
            binding.tvRole.setVisibility(View.GONE);
            binding.tvRole.setText("");
        }

        binding.etFirstName.setText(user.getFirstName() != null ? user.getFirstName() : "");
        binding.etLastName.setText(user.getLastName() != null ? user.getLastName() : "");
        binding.etPhone.setText(user.getPhone() != null ? user.getPhone() : "");

        AvatarUtils.setupAvatar(requireContext(), binding.tvInitials,
                user.getFullName(), user.getInitials() != null ? user.getInitials() : "");
    }

    private void saveProfile() {
        if (currentUser == null) return;

        String firstName = binding.etFirstName.getText() != null
                ? binding.etFirstName.getText().toString().trim() : "";
        String lastName = binding.etLastName.getText() != null
                ? binding.etLastName.getText().toString().trim() : "";
        String phone = binding.etPhone.getText() != null
                ? binding.etPhone.getText().toString().trim() : "";

        if (firstName.isEmpty() || lastName.isEmpty()) {
            Snackbar.make(binding.getRoot(), getString(R.string.error_required_fields), Snackbar.LENGTH_LONG).show();
            return;
        }

        currentUser.setFirstName(firstName);
        currentUser.setLastName(lastName);
        currentUser.setPhone(phone);
        viewModel.saveProfile(currentUser);
    }

    private void applyRoleUi() {
        boolean isAdvisor = "advisor".equalsIgnoreCase(currentUserRole);
        boolean isParent = "parent".equalsIgnoreCase(currentUserRole);
        boolean managedRole = isAdvisor || isParent;

        binding.cardAdvisorLinkCta.setVisibility(managedRole ? View.VISIBLE : View.GONE);
        binding.btnAdvisorEditProfile.setVisibility(managedRole ? View.VISIBLE : View.GONE);
        binding.tvPersonalInfoTitle.setVisibility(managedRole ? View.GONE : View.VISIBLE);
        binding.tilFirstName.setVisibility(managedRole ? View.GONE : View.VISIBLE);
        binding.tilLastName.setVisibility(managedRole ? View.GONE : View.VISIBLE);
        binding.tilPhone.setVisibility(managedRole ? View.GONE : View.VISIBLE);

        if (isParent) {
            binding.tvLinkCtaTitle.setText(R.string.add_another_child_title);
            binding.tvLinkCtaSubtitle.setText(R.string.add_another_child_subtitle);
            binding.btnAdvisorRequestLink.setText(R.string.request_child_link_title);
        } else {
            binding.tvLinkCtaTitle.setText(R.string.add_another_student_title);
            binding.tvLinkCtaSubtitle.setText(R.string.add_another_student_subtitle);
            binding.btnAdvisorRequestLink.setText(R.string.request_student_link_title);
        }

        if (managedRole) {
            binding.btnSave.setVisibility(View.GONE);
            binding.etFirstName.setEnabled(false);
            binding.etLastName.setEnabled(false);
            binding.etPhone.setEnabled(false);
            binding.etFirstName.setInputType(EditorInfo.TYPE_NULL);
            binding.etLastName.setInputType(EditorInfo.TYPE_NULL);
            binding.etPhone.setInputType(EditorInfo.TYPE_NULL);
        } else {
            binding.btnSave.setVisibility(View.VISIBLE);
            binding.etFirstName.setEnabled(true);
            binding.etLastName.setEnabled(true);
            binding.etPhone.setEnabled(true);
        }
    }

    private void showRoleLinkDialog() {
        boolean isAdvisor = "advisor".equalsIgnoreCase(currentUserRole);
        boolean isParent = "parent".equalsIgnoreCase(currentUserRole);
        String uid = FirebaseAuth.getInstance().getUid();
        if ((!isAdvisor && !isParent) || uid == null || uid.trim().isEmpty()) {
            Snackbar.make(binding.getRoot(), R.string.error_auth, Snackbar.LENGTH_LONG).show();
            return;
        }

        final EditText input = new EditText(requireContext());
        input.setHint(isParent ? R.string.child_email : R.string.student_email_hint);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(isParent ? R.string.request_child_link_title : R.string.request_student_link_title)
                .setMessage(isParent ? R.string.request_child_link_message : R.string.request_student_link_message)
                .setView(input)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.send_request, (dialog, which) -> {
                    String email = input.getText() != null ? input.getText().toString().trim() : "";
                    if (isParent) {
                        Map<String, Object> child = new HashMap<>();
                        child.put("email", email);
                        parentViewModel.addChild(uid, child);
                    } else {
                        advisorViewModel.requestStudentLink(uid, email);
                    }
                })
                .show();
    }

    private void navigateToRoleEditProfile(@NonNull View source) {
        NavController navController = Navigation.findNavController(source);
        if ("advisor".equalsIgnoreCase(currentUserRole)) {
            if (navController.getCurrentDestination() != null
                    && navController.getCurrentDestination().getAction(R.id.action_profile_to_advisorEditProfile) != null) {
                navController.navigate(R.id.action_profile_to_advisorEditProfile);
            }
        } else if ("parent".equalsIgnoreCase(currentUserRole)) {
            if (navController.getCurrentDestination() != null
                    && navController.getCurrentDestination().getAction(R.id.action_profile_to_parentEditProfile) != null) {
                navController.navigate(R.id.action_profile_to_parentEditProfile);
            }
        }
    }

    private void signOut() {
        PrefsHelper.setLastKnownRole(requireContext(), null);
        viewModel.signOut();
        Intent intent = new Intent(requireContext(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
