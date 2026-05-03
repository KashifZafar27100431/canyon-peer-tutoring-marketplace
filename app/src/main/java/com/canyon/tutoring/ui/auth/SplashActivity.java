/*
 * SplashActivity.java
 *
 * Purpose: Splash screen with logo, routes to login or main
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
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Window;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.canyon.tutoring.MainActivity;
import com.canyon.tutoring.databinding.ActivitySplashBinding;
import com.canyon.tutoring.util.PrefsHelper;
import com.google.firebase.auth.FirebaseAuth;

/**
 * Splash screen activity displayed at app launch.
 * Routes to onboarding, login, or main activity depending on user state.
 */
public class SplashActivity extends AppCompatActivity {

    /**
     * Holds the SPLASH_DELAY_MS value.
     */
    private static final long SPLASH_DELAY_MS = 1500;

    /** ViewBinding reference for this activity layout. */
    /**
     * Holds the binding value.
     */
    private ActivitySplashBinding binding;

    /**
     * Sets up the splash screen and schedules navigation after a delay.
     *
     * @param savedInstanceState the saved instance state bundle
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setupEdgeToEdge();
        binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (FirebaseAuth.getInstance().getCurrentUser() != null) {
                startActivity(new Intent(this, MainActivity.class));
            } else if (!PrefsHelper.isOnboardingComplete(this)) {
                startActivity(new Intent(this, OnboardingActivity.class));
            } else {
                startActivity(new Intent(this, LoginActivity.class));
            }
            finish();
        }, SPLASH_DELAY_MS);
    }

    /**
     * Sets up edge to edge.
     */
    private void setupEdgeToEdge() {
        Window window = getWindow();
        WindowCompat.setDecorFitsSystemWindows(window, false);
        window.setStatusBarColor(Color.TRANSPARENT);
        window.setNavigationBarColor(Color.TRANSPARENT);

        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(window, window.getDecorView());
        if (controller != null) {
            controller.setAppearanceLightStatusBars(true);
            controller.setAppearanceLightNavigationBars(true);
        }
    }
}
