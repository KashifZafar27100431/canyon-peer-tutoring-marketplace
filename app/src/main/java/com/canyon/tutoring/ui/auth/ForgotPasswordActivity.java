/*
 * ForgotPasswordActivity.java
 *
 * Purpose: Password reset screen that sends a reset email
 * Layer:   Activity
 * Pattern: MVVM
 *
 * User Stories: US-01
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.ActivityForgotPasswordBinding;
import com.canyon.tutoring.util.ValidationUtils;
import com.canyon.tutoring.viewmodel.AuthViewModel;
import com.google.android.material.snackbar.Snackbar;

/**
 * Activity that handles password reset by sending a reset link via email.
 * Shows a success confirmation after the email is sent.
 */
public class ForgotPasswordActivity extends AppCompatActivity {

    /** ViewBinding reference for this activity layout. */
    /**
     * Holds the binding value.
     */
    private ActivityForgotPasswordBinding binding;
    /**
     * Holds the viewModel value.
     */
    private AuthViewModel viewModel;
    /**
     * Holds the resetSent value.
     */
    private boolean resetSent = false;

    /**
     * Initializes the forgot password UI, ViewModel, and observers.
     *
     * @param savedInstanceState the saved instance state bundle
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityForgotPasswordBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        getWindow().setStatusBarColor(android.graphics.Color.parseColor("#F5F2FA"));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        setupClickListeners();
        observeViewModel();
    }

    /**
     * Sets up click listeners for the send reset and back to login buttons.
     */
    private void setupClickListeners() {
        binding.btnSendReset.setOnClickListener(v -> attemptPasswordReset());

        binding.btnBackToLogin.setOnClickListener(v -> navigateToLogin());

        binding.btnBack.setOnClickListener(v -> finish());
    }

    /**
     * Validates the email field and requests a password reset.
     */
    private void attemptPasswordReset() {
        String email = binding.etEmail.getText() != null
                ? binding.etEmail.getText().toString().trim() : "";

        binding.tilEmail.setError(null);

        if (!ValidationUtils.isValidEmail(email)) {
            binding.tilEmail.setError(getString(R.string.error_invalid_email));
            return;
        }

        viewModel.resetPassword(email);
    }

    /**
     * Observes ViewModel LiveData for loading and error states.
     */
    private void observeViewModel() {
        viewModel.isLoading().observe(this, isLoading -> {
            binding.progressBar.setVisibility(
                    Boolean.TRUE.equals(isLoading) ? View.VISIBLE : View.GONE);
            binding.btnSendReset.setEnabled(!Boolean.TRUE.equals(isLoading));

            // When loading finishes and no error was posted, show success
            if (Boolean.FALSE.equals(isLoading) && !resetSent) {
                // Check if we actually triggered a reset (email field is not empty)
                String email = binding.etEmail.getText() != null
                        ? binding.etEmail.getText().toString().trim() : "";
                if (!email.isEmpty() && ValidationUtils.isValidEmail(email)) {
                    showSuccessState();
                }
            }
        });

        viewModel.getError().observe(this, error -> {
            if (error != null) {
                Snackbar.make(binding.getRoot(), error, Snackbar.LENGTH_LONG).show();
            }
        });
    }

    /**
     * Switches the UI to show the success confirmation layout.
     */
    private void showSuccessState() {
        resetSent = true;
        binding.tilEmail.setVisibility(View.GONE);
        binding.btnSendReset.setVisibility(View.GONE);
        binding.layoutSuccess.setVisibility(View.VISIBLE);
    }

    /**
     * Navigates back to the LoginActivity.
     */
    private void navigateToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }
}
