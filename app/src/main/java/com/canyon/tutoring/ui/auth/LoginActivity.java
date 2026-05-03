/*
 * LoginActivity.java
 *
 * Purpose: User sign-in screen with email and password
 * Layer:   Activity
 * Pattern: MVVM
 *
 * User Stories: US-01, US-02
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

import com.canyon.tutoring.MainActivity;
import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.ActivityLoginBinding;
import com.canyon.tutoring.util.ValidationUtils;
import com.canyon.tutoring.viewmodel.AuthViewModel;
import com.google.android.material.snackbar.Snackbar;

/**
 * Login activity that handles user authentication via email and password.
 * Provides navigation to registration and forgot password flows.
 */
public class LoginActivity extends AppCompatActivity {

    /** ViewBinding reference for this activity layout. */
    /**
     * Holds the binding value.
     */
    private ActivityLoginBinding binding;
    /**
     * Holds the viewModel value.
     */
    private AuthViewModel viewModel;

    /**
     * Initializes the login UI, ViewModel, and observers.
     *
     * @param savedInstanceState the saved instance state bundle
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        getWindow().setStatusBarColor(android.graphics.Color.parseColor("#F5F2FA"));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        setupClickListeners();
        observeViewModel();
    }

    /**
     * Sets up click listeners for sign in, forgot password, and sign up.
     */
    private void setupClickListeners() {
        binding.btnSignIn.setOnClickListener(v -> attemptSignIn());

        binding.tvForgotPassword.setOnClickListener(v ->
                startActivity(new Intent(this, ForgotPasswordActivity.class)));

        binding.tvSignUp.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    /**
     * Validates input fields and initiates sign in via the ViewModel.
     */
    private void attemptSignIn() {
        String email = binding.etEmail.getText() != null
                ? binding.etEmail.getText().toString().trim() : "";
        String password = binding.etPassword.getText() != null
                ? binding.etPassword.getText().toString().trim() : "";

        // Clear previous errors
        binding.tilEmail.setError(null);
        binding.tilPassword.setError(null);

        boolean hasError = false;

        if (!ValidationUtils.isValidEmail(email)) {
            binding.tilEmail.setError(getString(R.string.error_invalid_email));
            hasError = true;
        }

        if (!ValidationUtils.isValidPassword(password)) {
            binding.tilPassword.setError(getString(R.string.error_password_short));
            hasError = true;
        }

        if (!hasError) {
            viewModel.signIn(email, password);
        }
    }

    /**
     * Observes ViewModel LiveData for authentication state, loading, and errors.
     */
    private void observeViewModel() {
        viewModel.isAuthenticated().observe(this, isAuthenticated -> {
            if (Boolean.TRUE.equals(isAuthenticated) && !isFinishing() && !isDestroyed()) {
                navigateToMain();
            }
        });

        viewModel.isLoading().observe(this, isLoading -> {
            binding.progressBar.setVisibility(
                    Boolean.TRUE.equals(isLoading) ? View.VISIBLE : View.GONE);
            binding.btnSignIn.setEnabled(!Boolean.TRUE.equals(isLoading));
        });

        viewModel.getError().observe(this, error -> {
            if (error != null) {
                Snackbar.make(binding.getRoot(), error, Snackbar.LENGTH_LONG).show();
            }
        });
    }

    /**
     * Navigates to MainActivity and clears the back stack.
     */
    private void navigateToMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
