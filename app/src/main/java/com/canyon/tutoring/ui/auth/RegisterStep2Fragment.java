/*
 * RegisterStep2Fragment.java
 *
 * Purpose: Personal information step in the registration flow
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
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.FragmentRegisterPersonalBinding;
import com.canyon.tutoring.repository.AdvisorRepository;
import com.canyon.tutoring.util.ValidationUtils;
import com.canyon.tutoring.viewmodel.AuthViewModel;
import com.google.android.material.snackbar.Snackbar;

/**
 * Second step of registration: collecting personal information
 * including name, email, password, and terms acceptance.
 */
public class RegisterStep2Fragment extends Fragment {

    /** ViewBinding reference for this fragment layout. */
    /**
     * Holds the binding value.
     */
    private FragmentRegisterPersonalBinding binding;
    /**
     * Holds the viewModel value.
     */
    private AuthViewModel viewModel;

    /**
     * Inflates the personal info layout using ViewBinding.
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
        binding = FragmentRegisterPersonalBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    /**
     * Sets up form validation, password strength indicator, and next button.
     *
     * @param view the fragment root view
     * @param savedInstanceState the saved instance state bundle
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(AuthViewModel.class);

        setupAdvisorEmailStatus();
        setupPasswordStrengthIndicator();
        setupNextButton();
    }

    /**
     * Keeps advisor domain feedback hidden until form submission fails that rule.
     */
    private void setupAdvisorEmailStatus() {
        viewModel.getSelectedRole().observe(getViewLifecycleOwner(), role -> hideAdvisorEmailStatus());
        binding.etEmail.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // no-op
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // no-op
            }

            @Override
            public void afterTextChanged(Editable s) {
                hideAdvisorEmailStatus();
            }
        });
    }

    /**
     * Sets up a TextWatcher to update the password strength indicator.
     */
    private void setupPasswordStrengthIndicator() {
        binding.etPassword.addTextChangedListener(new TextWatcher() {
            @Override
            /**
             * Before text changed.
             *
             * @param s the s value
             * @param start the start value
             * @param count the count value
             * @param after the after value
             */
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // no-op
            }

            @Override
            /**
             * On text changed.
             *
             * @param s the s value
             * @param start the start value
             * @param before the before value
             * @param count the count value
             */
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // no-op
            }

            @Override
            /**
             * After text changed.
             *
             * @param s the s value
             */
            public void afterTextChanged(Editable s) {
                updatePasswordStrength(s.toString());
            }
        });
    }

    /**
     * Updates the password strength indicator UI based on the current password.
     *
     * @param password the current password text
     */
    private void updatePasswordStrength(String password) {
        if (password.isEmpty()) {
            binding.tvPasswordStrength.setVisibility(View.GONE);
            return;
        }

        binding.tvPasswordStrength.setVisibility(View.VISIBLE);

        int strength = ValidationUtils.getPasswordStrength(password);
        switch (strength) {
            case 0:
                binding.tvPasswordStrength.setText(R.string.password_strength_weak);
                binding.tvPasswordStrength.setTextColor(
                        ContextCompat.getColor(requireContext(), R.color.colorError));
                break;
            case 1:
                binding.tvPasswordStrength.setText(R.string.password_strength_medium);
                binding.tvPasswordStrength.setTextColor(
                        ContextCompat.getColor(requireContext(), R.color.colorWarning));
                break;
            case 2:
                binding.tvPasswordStrength.setText(R.string.password_strength_strong);
                binding.tvPasswordStrength.setTextColor(
                        ContextCompat.getColor(requireContext(), R.color.colorSuccess));
                break;
            default:
                break;
        }
    }

    /**
     * Hides the advisor email requirement text until the user submits an invalid advisor email.
     */
    private void hideAdvisorEmailStatus() {
        if (binding == null) return;
        binding.tvAdvisorEmailStatus.setVisibility(View.GONE);
    }

    /**
     * Shows the advisor domain requirement after a failed submit attempt.
     */
    private void showAdvisorEmailError() {
        if (binding == null) return;
        binding.tvAdvisorEmailStatus.setText(R.string.advisor_email_requirement);
        binding.tvAdvisorEmailStatus.setTextColor(
                ContextCompat.getColor(requireContext(), R.color.colorError));
        binding.tvAdvisorEmailStatus.setVisibility(View.VISIBLE);
    }

    /**
     * Sets up the next button to validate all fields before advancing.
     */
    private void setupNextButton() {
        binding.btnNext.setOnClickListener(v -> {
            if (validateFields()) {
                String role = viewModel.getSelectedRole().getValue();
                if ("advisor".equalsIgnoreCase(role)) {
                    viewModel.register(getEmail(), getPassword(), getFirstName(), getLastName(), role);
                } else if (getActivity() instanceof RegisterActivity) {
                    ((RegisterActivity) getActivity()).goToNextStep();
                }
            }
        });
    }

    /**
     * Validates all personal information fields.
     *
     * @return true if all fields are valid
     */
    private boolean validateFields() {
        boolean valid = true;

        // Clear previous errors
        binding.tilFirstName.setError(null);
        binding.tilLastName.setError(null);
        binding.tilEmail.setError(null);
        binding.tilPassword.setError(null);
        binding.tilConfirmPassword.setError(null);
        hideAdvisorEmailStatus();

        String firstName = getTextFromField(binding.etFirstName);
        String lastName = getTextFromField(binding.etLastName);
        String email = getTextFromField(binding.etEmail);
        String password = getTextFromField(binding.etPassword);
        String confirmPassword = getTextFromField(binding.etConfirmPassword);

        if (!ValidationUtils.isValidName(firstName)) {
            binding.tilFirstName.setError(getString(R.string.error_field_required));
            valid = false;
        }

        if (!ValidationUtils.isValidName(lastName)) {
            binding.tilLastName.setError(getString(R.string.error_field_required));
            valid = false;
        }

        boolean isEmailFormatValid = ValidationUtils.isValidEmail(email);
        if (!isEmailFormatValid) {
            binding.tilEmail.setError(getString(R.string.error_invalid_email));
            valid = false;
        }
        String role = viewModel.getSelectedRole().getValue();
        if (isEmailFormatValid && "advisor".equalsIgnoreCase(role)
                && !AdvisorRepository.isValidAdvisorEmail(email)) {
            showAdvisorEmailError();
            valid = false;
        }

        if (!ValidationUtils.isValidPassword(password)) {
            binding.tilPassword.setError(getString(R.string.error_password_short));
            valid = false;
        }

        if (!password.equals(confirmPassword)) {
            binding.tilConfirmPassword.setError(getString(R.string.error_passwords_dont_match));
            valid = false;
        }

        if (!binding.cbTerms.isChecked()) {
            Snackbar.make(binding.getRoot(),
                    getString(R.string.error_accept_terms), Snackbar.LENGTH_SHORT).show();
            valid = false;
        }

        return valid;
    }

    /**
     * Safely extracts trimmed text from an EditText.
     *
     * @param editText the EditText view
     * @return the trimmed text or empty string if null
     */
    private String getTextFromField(android.widget.EditText editText) {
        return editText.getText() != null ? editText.getText().toString().trim() : "";
    }

    /**
     * Returns the entered first name.
     *
     * @return the first name string
     */
    public String getFirstName() {
        return binding != null ? getTextFromField(binding.etFirstName) : "";
    }

    /**
     * Returns the entered last name.
     *
     * @return the last name string
     */
    public String getLastName() {
        return binding != null ? getTextFromField(binding.etLastName) : "";
    }

    /**
     * Returns the entered email.
     *
     * @return the email string
     */
    public String getEmail() {
        return binding != null ? getTextFromField(binding.etEmail) : "";
    }

    /**
     * Returns the entered password.
     *
     * @return the password string
     */
    public String getPassword() {
        return binding != null ? getTextFromField(binding.etPassword) : "";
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
