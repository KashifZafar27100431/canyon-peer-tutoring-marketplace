/*
 * OnboardingActivity.java
 *
 * Purpose: Onboarding flow with ViewPager2 showing 3 intro pages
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
import android.view.View;
import android.view.Window;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.ActivityOnboardingBinding;
import com.canyon.tutoring.util.PrefsHelper;

/**
 * Onboarding activity that displays three introductory pages
 * via ViewPager2 with dot indicators, skip, and next buttons.
 */
public class OnboardingActivity extends AppCompatActivity {

    /** ViewBinding reference for this activity layout. */
    /**
     * Holds the binding value.
     */
    private ActivityOnboardingBinding binding;

    /**
     * Holds the PAGE_COUNT value.
     */
    private static final int PAGE_COUNT = 3;

    private final int[] titles = {
            R.string.onboarding_title_1,
            R.string.onboarding_title_2,
            R.string.onboarding_title_3
    };

    private final int[] subtitles = {
            R.string.onboarding_subtitle_1,
            R.string.onboarding_subtitle_2,
            R.string.onboarding_subtitle_3
    };

    private final int[] images = {
            R.drawable.ic_onboarding_1,
            R.drawable.ic_onboarding_2,
            R.drawable.ic_onboarding_3
    };

    /**
     * Initializes the onboarding UI with ViewPager2 and navigation controls.
     *
     * @param savedInstanceState the saved instance state bundle
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setupEdgeToEdge();
        binding = ActivityOnboardingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        applyWindowInsets();
        setupViewPager();
        setupDotIndicators();
        updateDotIndicators(0);
        setupClickListeners();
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

    /**
     * Performs apply window insets.
     */
    private void applyWindowInsets() {
        final int skipBaseTop = binding.layoutSkipContainer.getPaddingTop();
        final int skipBaseBottom = binding.layoutSkipContainer.getPaddingBottom();
        final int bottomBaseBottom = binding.layoutBottomControls.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(binding.layoutSkipContainer, (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(
                    view.getPaddingLeft(),
                    skipBaseTop + bars.top,
                    view.getPaddingRight(),
                    skipBaseBottom
            );
            return insets;
        });

        ViewCompat.setOnApplyWindowInsetsListener(binding.layoutBottomControls, (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(
                    view.getPaddingLeft(),
                    view.getPaddingTop(),
                    view.getPaddingRight(),
                    bottomBaseBottom + bars.bottom
            );
            return insets;
        });

        ViewCompat.requestApplyInsets(binding.getRoot());
    }

    /**
     * Sets up the ViewPager2 with the onboarding page adapter.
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
                return PAGE_COUNT;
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
                return OnboardingPageFragment.newInstance(
                        images[position],
                        getString(titles[position]),
                        getString(subtitles[position])
                );
            }
        });

        binding.viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            /**
             * On page selected.
             *
             * @param position the position value
             */
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                updateDotIndicators(position);
                updateButtons(position);
            }
        });
    }

    /**
     * Creates the dot indicator views in the indicator layout.
     */
    private void setupDotIndicators() {
        binding.dotsLayout.removeAllViews();
        for (int i = 0; i < PAGE_COUNT; i++) {
            ImageView dot = new ImageView(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    getResources().getDimensionPixelSize(R.dimen.spacing_sm),
                    getResources().getDimensionPixelSize(R.dimen.spacing_sm)
            );
            params.setMarginStart(getResources().getDimensionPixelSize(R.dimen.spacing_xs));
            params.setMarginEnd(getResources().getDimensionPixelSize(R.dimen.spacing_xs));
            dot.setLayoutParams(params);
            dot.setImageResource(R.drawable.dot_inactive);
            binding.dotsLayout.addView(dot);
        }
    }

    /**
     * Updates the dot indicators to highlight the current page.
     *
     * @param position the current page position
     */
    private void updateDotIndicators(int position) {
        for (int i = 0; i < binding.dotsLayout.getChildCount(); i++) {
            ImageView dot = (ImageView) binding.dotsLayout.getChildAt(i);
            dot.setImageResource(i == position ? R.drawable.dot_active : R.drawable.dot_inactive);
        }
    }

    /**
     * Updates button text and visibility based on current page.
     *
     * @param position the current page position
     */
    private void updateButtons(int position) {
        if (position == PAGE_COUNT - 1) {
            binding.btnNext.setText(R.string.get_started);
            binding.tvSkip.setVisibility(View.INVISIBLE);
        } else {
            binding.btnNext.setText(R.string.next);
            binding.tvSkip.setVisibility(View.VISIBLE);
        }
    }

    /**
     * Sets up click listeners for skip and next buttons.
     */
    private void setupClickListeners() {
        binding.tvSkip.setOnClickListener(v -> completeOnboarding());

        binding.btnNext.setOnClickListener(v -> {
            int current = binding.viewPager.getCurrentItem();
            if (current < PAGE_COUNT - 1) {
                binding.viewPager.setCurrentItem(current + 1);
            } else {
                completeOnboarding();
            }
        });
    }

    /**
     * Marks onboarding as complete and navigates to LoginActivity.
     */
    private void completeOnboarding() {
        PrefsHelper.setOnboardingComplete(this, true);
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}
