/*
 * RegisterActivity.java
 *
 * Purpose: Multi-step registration flow with ViewPager2
 * Layer:   Activity
 * Pattern: MVVM
 *
 * User Stories: US-02
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.canyon.tutoring.MainActivity;
import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.ActivityRegisterBinding;
import com.canyon.tutoring.viewmodel.AuthViewModel;
import com.google.android.material.snackbar.Snackbar;

/**
 * Registration activity that uses a ViewPager2 with three steps:
 * role selection, personal info, and role-specific setup.
 */
public class RegisterActivity extends AppCompatActivity {

    /**
     * Holds the STEP_COUNT value.
     */
    private static final int STEP_COUNT = 3;

    /** ViewBinding reference for this activity layout. */
    /**
     * Holds the binding value.
     */
    private ActivityRegisterBinding binding;
    /**
     * Holds the viewModel value.
     */
    private AuthViewModel viewModel;

    /**
     * Initializes the registration UI with ViewPager2 and ViewModel.
     *
     * @param savedInstanceState the saved instance state bundle
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        getWindow().setStatusBarColor(android.graphics.Color.parseColor("#F5F2FA"));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        setupViewPager();
        setupClickListeners();
        observeViewModel();
        updateStepIndicator(0);
    }

    /**
     * Sets up the ViewPager2 with the registration step adapter.
     */
    private void setupViewPager() {
        binding.viewPager.setAdapter(new FragmentStateAdapter(this) {
            @Override
            /**
             * Returns the item count.
             *
             * @return the int value
             */
            public int getItemCount() {
                return STEP_COUNT;
            }

            @NonNull
            @Override
            /**
             * Create fragment and returns the result.
             *
             * @param position the position value
             * @return the Fragment value
             */
            public Fragment createFragment(int position) {
                switch (position) {
                    case 0:
                        return new RegisterStep1Fragment();
                    case 1:
                        return new RegisterStep2Fragment();
                    case 2:
                        return new RegisterStep3Fragment();
                    default:
                        return new RegisterStep1Fragment();
                }
            }
        });

        // Disable user swiping — navigation is controlled by buttons
        binding.viewPager.setUserInputEnabled(false);
    }

    /**
     * Sets up click listeners for the back button.
     */
    private void setupClickListeners() {
        binding.btnBack.setOnClickListener(v -> {
            int current = binding.viewPager.getCurrentItem();
            if (current > 0) {
                binding.viewPager.setCurrentItem(current - 1);
                updateStepIndicator(current - 1);
            } else {
                finish();
            }
        });
    }

    /**
     * Observes ViewModel LiveData for authentication, loading, and error states.
     */
    private void observeViewModel() {
        viewModel.isAuthenticated().observe(this, isAuthenticated -> {
            if (Boolean.TRUE.equals(isAuthenticated)) {
                navigateToMain();
            }
        });

        viewModel.isLoading().observe(this, isLoading -> {
            binding.progressBar.setVisibility(
                    Boolean.TRUE.equals(isLoading) ? View.VISIBLE : View.GONE);
        });

        viewModel.getError().observe(this, error -> {
            if (error != null) {
                Snackbar.make(binding.getRoot(), error, Snackbar.LENGTH_LONG).show();
            }
        });

        viewModel.getRegistrationStep().observe(this, step -> {
            if (step != null) {
                binding.viewPager.setCurrentItem(step);
                updateStepIndicator(step);
            }
        });
    }

    /**
     * Updates the step progress indicator text.
     *
     * @param step the current step index (0-based)
     */
    private void updateStepIndicator(int step) {
        binding.progressBar.setProgress(step + 1);
    }

    /**
     * Advances the ViewPager to the next step.
     */
    public void goToNextStep() {
        int current = binding.viewPager.getCurrentItem();
        if (current < STEP_COUNT - 1) {
            int next = current + 1;
            binding.viewPager.setCurrentItem(next);
            updateStepIndicator(next);
            viewModel.setRegistrationStep(next);
        }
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
