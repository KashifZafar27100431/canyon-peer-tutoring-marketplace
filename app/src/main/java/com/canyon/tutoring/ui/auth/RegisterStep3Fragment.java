/*
 * RegisterStep3Fragment.java
 *
 * Purpose: Role-specific setup step in the registration flow
 * Layer:   Fragment
 * Pattern: MVVM
 *
 * User Stories: US-02
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.ui.auth;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.FragmentRegisterRoleSetupBinding;
import com.canyon.tutoring.viewmodel.AuthViewModel;
import com.google.android.material.snackbar.Snackbar;

/**
 * Third step of registration: role-specific setup.
 * Displays different input fields depending on the selected role
 * (student, tutor, parent, or admin) and triggers account creation.
 */
public class RegisterStep3Fragment extends Fragment {

    /**
     * Holds the ADMIN_ACCESS_CODE value.
     */
    private static final String ADMIN_ACCESS_CODE = "CANYON2024";

    /** ViewBinding reference for this fragment layout. */
    /**
     * Holds the binding value.
     */
    private FragmentRegisterRoleSetupBinding binding;
    /**
     * Holds the viewModel value.
     */
    private AuthViewModel viewModel;

    /**
     * Inflates the role setup layout using ViewBinding.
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
        binding = FragmentRegisterRoleSetupBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    /**
     * Sets up role-specific UI and the create account button.
     *
     * @param view the fragment root view
     * @param savedInstanceState the saved instance state bundle
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(AuthViewModel.class);

        setupAcademicYearDropdown();
        observeSelectedRole();
        setupCreateAccountButton();
    }

    /**
     * Configures the student academic year dropdown.
     */
    private void setupAcademicYearDropdown() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                requireContext(), R.array.academic_years, R.layout.item_academic_year_dropdown);
        binding.actvAcademicYear.setAdapter(adapter);
        binding.actvAcademicYear.setKeyListener(null);
        binding.actvAcademicYear.setOnClickListener(v -> binding.actvAcademicYear.showDropDown());
    }

    /**
     * Observes the selected role and shows/hides the appropriate setup layout.
     */
    private void observeSelectedRole() {
        viewModel.getSelectedRole().observe(getViewLifecycleOwner(), role -> {
            if (role == null) return;

            // Hide all role-specific layouts
            binding.layoutStudentSetup.setVisibility(View.GONE);
            binding.layoutTutorSetup.setVisibility(View.GONE);
            binding.layoutParentSetup.setVisibility(View.GONE);
            binding.layoutAdminSetup.setVisibility(View.GONE);

            // Show the layout matching the selected role
            switch (role) {
                case "student":
                    binding.layoutStudentSetup.setVisibility(View.VISIBLE);
                    break;
                case "tutor":
                    binding.layoutTutorSetup.setVisibility(View.VISIBLE);
                    break;
                case "parent":
                    binding.layoutParentSetup.setVisibility(View.VISIBLE);
                    break;
                case "admin":
                    binding.layoutAdminSetup.setVisibility(View.VISIBLE);
                    break;
                default:
                    break;
            }
        });
    }

    /**
     * Sets up the create account button with role-specific validation.
     */
    private void setupCreateAccountButton() {
        binding.btnCreateAccount.setOnClickListener(v -> {
            String role = viewModel.getSelectedRole().getValue();
            if (role == null) {
                Snackbar.make(binding.getRoot(),
                        getString(R.string.error_select_role), Snackbar.LENGTH_SHORT).show();
                return;
            }

            if (!validateRoleSetup(role)) {
                return;
            }

            // Retrieve personal info from Step 2 via the parent activity's ViewPager
            RegisterStep2Fragment step2 = getStep2Fragment();
            if (step2 == null) {
                Snackbar.make(binding.getRoot(),
                        getString(R.string.error_generic), Snackbar.LENGTH_SHORT).show();
                return;
            }

            String email = step2.getEmail();
            String password = step2.getPassword();
            String firstName = step2.getFirstName();
            String lastName = step2.getLastName();

            if ("tutor".equals(role)) {
                String rateStr = binding.etHourlyRate.getText() != null
                        ? binding.etHourlyRate.getText().toString().trim() : "0";
                double hourlyRate = 0.0;
                try {
                    hourlyRate = Double.parseDouble(rateStr);
                } catch (NumberFormatException ignored) {
                    hourlyRate = 0.0;
                }
                viewModel.registerWithProfile(email, password, firstName, lastName, hourlyRate);
            } else if ("student".equals(role)) {
                String academicYear = binding.actvAcademicYear.getText() != null
                        ? binding.actvAcademicYear.getText().toString().trim() : "";
                viewModel.register(email, password, firstName, lastName, role, academicYear);
            } else {
                viewModel.register(email, password, firstName, lastName, role);
            }
        });
    }

    /**
     * Validates role-specific fields before account creation.
     *
     * @param role the selected role
     * @return true if validation passes
     */
    private boolean validateRoleSetup(String role) {
        switch (role) {
            case "admin":
                String accessCode = binding.etAccessCode.getText() != null
                        ? binding.etAccessCode.getText().toString().trim() : "";
                if (!ADMIN_ACCESS_CODE.equals(accessCode)) {
                    binding.tilAccessCode.setError(
                            getString(R.string.error_invalid_access_code));
                    Snackbar.make(binding.getRoot(),
                            getString(R.string.error_invalid_access_code),
                            Snackbar.LENGTH_SHORT).show();
                    return false;
                }
                binding.tilAccessCode.setError(null);
                return true;

            case "tutor":
                String rate = binding.etHourlyRate.getText() != null
                        ? binding.etHourlyRate.getText().toString().trim() : "";
                if (rate.isEmpty()) {
                    binding.tilHourlyRate.setError(getString(R.string.error_field_required));
                    return false;
                }
                binding.tilHourlyRate.setError(null);
                return true;

            case "student":
                String academicYear = binding.actvAcademicYear.getText() != null
                        ? binding.actvAcademicYear.getText().toString().trim() : "";
                if (academicYear.isEmpty()) {
                    binding.tilAcademicYear.setError(getString(R.string.error_select_academic_year));
                    return false;
                }
                binding.tilAcademicYear.setError(null);
                return true;

            case "parent":
            default:
                return true;
        }
    }

    /**
     * Retrieves the Step 2 fragment from the parent activity's ViewPager.
     *
     * @return the RegisterStep2Fragment instance, or null if not found
     */
    @Nullable
    private RegisterStep2Fragment getStep2Fragment() {
        if (getActivity() instanceof RegisterActivity) {
            for (Fragment fragment : getActivity().getSupportFragmentManager().getFragments()) {
                if (fragment instanceof RegisterStep2Fragment) {
                    return (RegisterStep2Fragment) fragment;
                }
                // Check nested fragments within ViewPager host
                for (Fragment child : fragment.getChildFragmentManager().getFragments()) {
                    if (child instanceof RegisterStep2Fragment) {
                        return (RegisterStep2Fragment) child;
                    }
                }
            }
        }
        return null;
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
