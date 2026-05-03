/*
 * RegisterStep1Fragment.java
 *
 * Purpose: Role selection step in the registration flow
 * Layer:   Fragment
 * Pattern: MVVM
 *
 * User Stories: US-02
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.ui.auth;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.FragmentRegisterRoleBinding;
import com.canyon.tutoring.viewmodel.AuthViewModel;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.snackbar.Snackbar;

/**
 * First step of registration: role selection.
 * Presents four role cards (Student, Tutor, Parent, Admin) and
 * stores the selection in the shared AuthViewModel.
 */
public class RegisterStep1Fragment extends Fragment {

    /** ViewBinding reference for this fragment layout. */
    /**
     * Holds the binding value.
     */
    private FragmentRegisterRoleBinding binding;
    /**
     * Holds the viewModel value.
     */
    private AuthViewModel viewModel;
    /**
     * Holds the selectedRole value.
     */
    private String selectedRole = null;

    /**
     * Inflates the role selection layout using ViewBinding.
     *
     * @param inflater  the layout inflater
     * @param container the parent view group
     * @param savedInstanceState the saved instance state bundle
     * @return the root view of the fragment
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentRegisterRoleBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    /**
     * Sets up role card click listeners and the next button.
     *
     * @param view the fragment root view
     * @param savedInstanceState the saved instance state bundle
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(AuthViewModel.class);

        setupRoleCards();
        setupNextButton();

        // Restore previously selected role if any
        viewModel.getSelectedRole().observe(getViewLifecycleOwner(), role -> {
            if (role != null) {
                selectedRole = role;
                highlightSelectedCard(role);
            }
        });
    }

    /**
     * Sets up click listeners on each role card.
     */
    private void setupRoleCards() {
        binding.cardStudent.setOnClickListener(v -> selectRole("student", binding.cardStudent));
        binding.cardTutor.setOnClickListener(v -> selectRole("tutor", binding.cardTutor));
        binding.cardParent.setOnClickListener(v -> selectRole("parent", binding.cardParent));
        binding.cardAdvisor.setOnClickListener(v -> selectRole("advisor", binding.cardAdvisor));
        // cardAdmin is hidden — admin accounts are created via Firebase Console only
    }

    /**
     * Handles role selection by updating UI and ViewModel.
     *
     * @param role the selected role string
     * @param card the tapped MaterialCardView
     */
    private void selectRole(String role, MaterialCardView card) {
        selectedRole = role;
        viewModel.setSelectedRole(role);

        // Reset all card borders
        resetCardBorders();

        // Highlight selected card
        int primaryColor = ContextCompat.getColor(requireContext(), R.color.colorPrimary);
        card.setStrokeColor(primaryColor);
        card.setStrokeWidth(
                getResources().getDimensionPixelSize(R.dimen.spacing_xs));
    }

    /**
     * Resets all role card borders to default state.
     */
    private void resetCardBorders() {
        int borderColor = ContextCompat.getColor(requireContext(), R.color.colorBorder);
        int defaultStrokeWidth = 1;

        binding.cardStudent.setStrokeColor(borderColor);
        binding.cardStudent.setStrokeWidth(defaultStrokeWidth);
        binding.cardTutor.setStrokeColor(borderColor);
        binding.cardTutor.setStrokeWidth(defaultStrokeWidth);
        binding.cardParent.setStrokeColor(borderColor);
        binding.cardParent.setStrokeWidth(defaultStrokeWidth);
        binding.cardAdvisor.setStrokeColor(borderColor);
        binding.cardAdvisor.setStrokeWidth(defaultStrokeWidth);
        binding.cardAdmin.setStrokeColor(borderColor);
        binding.cardAdmin.setStrokeWidth(defaultStrokeWidth);
    }

    /**
     * Highlights the card matching the given role.
     *
     * @param role the role to highlight
     */
    private void highlightSelectedCard(String role) {
        resetCardBorders();
        MaterialCardView targetCard;
        switch (role) {
            case "student":
                targetCard = binding.cardStudent;
                break;
            case "tutor":
                targetCard = binding.cardTutor;
                break;
            case "parent":
                targetCard = binding.cardParent;
                break;
            case "admin":
                targetCard = binding.cardAdmin;
                break;
            case "advisor":
                targetCard = binding.cardAdvisor;
                break;
            default:
                return;
        }
        int primaryColor = ContextCompat.getColor(requireContext(), R.color.colorPrimary);
        targetCard.setStrokeColor(primaryColor);
        targetCard.setStrokeWidth(
                getResources().getDimensionPixelSize(R.dimen.spacing_xs));
    }

    /**
     * Sets up the next button to validate selection and advance the step.
     */
    private void setupNextButton() {
        binding.btnNext.setOnClickListener(v -> {
            if (selectedRole == null) {
                Snackbar.make(binding.getRoot(),
                        getString(R.string.error_select_role), Snackbar.LENGTH_SHORT).show();
                return;
            }

            if (getActivity() instanceof RegisterActivity) {
                ((RegisterActivity) getActivity()).goToNextStep();
            }
        });
    }

    /**
     * Cleans up the binding reference to prevent memory leaks.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
