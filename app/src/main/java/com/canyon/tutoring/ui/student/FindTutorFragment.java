/*
 * FindTutorFragment.java
 *
 * Purpose: Search and discover tutors with filtering, sorting, shimmer loading, and result count
 * Layer:   Fragment
 * Pattern: MVVM
 *
 * User Stories: US-03, US-04
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.ui.student;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.FragmentFindTutorBinding;
import com.canyon.tutoring.ui.adapter.TutorCardAdapter;
import com.canyon.tutoring.viewmodel.FindTutorViewModel;
import com.google.android.material.snackbar.Snackbar;

/**
 * Fragment for searching and discovering available tutors with subject filters,
 * real-time search, sorting, swipe-to-refresh, and a result count display.
 */
public class FindTutorFragment extends Fragment {

    /** ViewBinding reference for this fragment layout. */
    /**
     * Holds the binding value.
     */
    private FragmentFindTutorBinding binding;
    /**
     * Holds the viewModel value.
     */
    private FindTutorViewModel viewModel;
    /**
     * Stores the tutorAdapter instance.
     */
    private TutorCardAdapter tutorAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentFindTutorBinding.inflate(inflater, container, false);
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
        viewModel = new ViewModelProvider(this).get(FindTutorViewModel.class);
        setupUI();
        observeViewModel();
        viewModel.loadTutors();
    }

    /**
     * Initializes search view, filter chips, sort button, RecyclerView, clear-filters button,
     * and swipe refresh.
     */
    private void setupUI() {
        tutorAdapter = new TutorCardAdapter(new TutorCardAdapter.Listener() {
            @Override
            /**
             * On click.
             *
             * @param tutor the tutor value
             */
            public void onClick(com.canyon.tutoring.model.TutorProfile tutor) {
                Bundle args = new Bundle();
                args.putString("tutorId", tutor.getUserId());
                safeNavigate(R.id.action_findTutor_to_tutorDetail, args);
            }

            @Override
            /**
             * On book click.
             *
             * @param tutor the tutor value
             */
            public void onBookClick(com.canyon.tutoring.model.TutorProfile tutor) {
                Bundle args = new Bundle();
                args.putString("tutorId", tutor.getTutorId());
                safeNavigate(R.id.action_findTutor_to_tutorDetail, args);
            }
        });

        binding.rvTutors.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvTutors.setAdapter(tutorAdapter);

        setupSearchFilterVisibility();
        binding.searchView.setImeOptions(EditorInfo.IME_ACTION_SEARCH);

        // SearchView real-time listener
        binding.searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            /**
             * On query text submit and returns the result.
             *
             * @param query the query value
             * @return the boolean value
             */
            public boolean onQueryTextSubmit(String query) {
                submitSearchQuery(query);
                return true;
            }

            @Override
            /**
             * On query text change and returns the result.
             *
             * @param newText the newText value
             * @return the boolean value
             */
            public boolean onQueryTextChange(String newText) {
                if (newText != null && !newText.trim().isEmpty()) {
                    showTutorFilters();
                }
                viewModel.searchTutors(newText != null ? newText : "");
                return true;
            }
        });

        // Sort button
        binding.btnSort.setOnClickListener(v -> showSortMenu(v));

        // Clear filters button in empty state
        binding.btnClearFilters.setOnClickListener(v -> {
            binding.searchView.setQuery("", false);
            binding.chipAll.setChecked(true);
            binding.chipRatingAny.setChecked(true);
            binding.chipPriceAny.setChecked(true);
            binding.chipAvailableOnly.setChecked(false);
            hideTutorFilters();
            viewModel.clearFilters();
        });

        setupFilterChips();

        binding.swipeRefresh.setOnRefreshListener(() -> {
            viewModel.loadTutors();
            binding.swipeRefresh.setRefreshing(false);
        });
    }

    /**
     * Shows filter controls only after the student interacts with the search field.
     */
    private void setupSearchFilterVisibility() {
        binding.layoutFilters.setVisibility(View.GONE);
        binding.searchView.setOnClickListener(v -> showTutorFilters());
        binding.searchView.setOnQueryTextFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                showTutorFilters();
            }
        });

        View searchInput = binding.searchView.findViewById(androidx.appcompat.R.id.search_src_text);
        if (searchInput != null) {
            searchInput.setOnClickListener(v -> showTutorFilters());
            searchInput.setOnFocusChangeListener((v, hasFocus) -> {
                if (hasFocus) {
                    showTutorFilters();
                }
            });
            if (searchInput instanceof TextView) {
                ((TextView) searchInput).setOnEditorActionListener((v, actionId, event) -> {
                    boolean searchAction = actionId == EditorInfo.IME_ACTION_SEARCH
                            || actionId == EditorInfo.IME_ACTION_DONE;
                    boolean enterKey = event != null
                            && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                            && event.getAction() == KeyEvent.ACTION_UP;
                    if (searchAction || enterKey) {
                        submitSearchQuery(v.getText() != null ? v.getText().toString() : "");
                        return true;
                    }
                    return false;
                });
            }
        }
    }

    private void showTutorFilters() {
        if (binding != null && binding.layoutFilters.getVisibility() != View.VISIBLE) {
            binding.layoutFilters.setVisibility(View.VISIBLE);
        }
    }

    private void hideTutorFilters() {
        if (binding != null) {
            binding.layoutFilters.setVisibility(View.GONE);
        }
    }

    private void submitSearchQuery(@Nullable String query) {
        if (binding == null) return;
        viewModel.searchTutors(query != null ? query.trim() : "");
        finishSearchInput();
        hideTutorFilters();
    }

    private void finishSearchInput() {
        if (binding == null) return;
        binding.searchView.clearFocus();
        View focusedView = requireActivity().getCurrentFocus();
        View targetView = focusedView != null ? focusedView : binding.searchView;
        InputMethodManager imm = (InputMethodManager) requireContext()
                .getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(targetView.getWindowToken(), 0);
        }
    }

    /**
     * Sets up subject filter chip click listeners.
     */
    private void setupFilterChips() {
        binding.chipAll.setOnCheckedChangeListener((chip, isChecked) -> {
            if (isChecked) viewModel.filterBySubject(null);
        });
        binding.chipMath.setOnCheckedChangeListener((chip, isChecked) -> {
            if (isChecked) viewModel.filterBySubject("Math");
        });
        binding.chipScience.setOnCheckedChangeListener((chip, isChecked) -> {
            if (isChecked) viewModel.filterBySubject("Science");
        });
        binding.chipEnglish.setOnCheckedChangeListener((chip, isChecked) -> {
            if (isChecked) viewModel.filterBySubject("English");
        });
        binding.chipCS.setOnCheckedChangeListener((chip, isChecked) -> {
            if (isChecked) viewModel.filterBySubject("Computer Science");
        });
        binding.chipHistory.setOnCheckedChangeListener((chip, isChecked) -> {
            if (isChecked) viewModel.filterBySubject("History");
        });
        binding.chipPhysics.setOnCheckedChangeListener((chip, isChecked) -> {
            if (isChecked) viewModel.filterBySubject("Physics");
        });
        binding.chipChemistry.setOnCheckedChangeListener((chip, isChecked) -> {
            if (isChecked) viewModel.filterBySubject("Chemistry");
        });

        binding.chipRatingAny.setOnCheckedChangeListener((chip, isChecked) -> {
            if (isChecked) viewModel.filterByMinimumRating(null);
        });
        binding.chipRating4.setOnCheckedChangeListener((chip, isChecked) -> {
            if (isChecked) viewModel.filterByMinimumRating(4.0);
        });
        binding.chipRating45.setOnCheckedChangeListener((chip, isChecked) -> {
            if (isChecked) viewModel.filterByMinimumRating(4.5);
        });

        binding.chipPriceAny.setOnCheckedChangeListener((chip, isChecked) -> {
            if (isChecked) viewModel.filterByMaximumHourlyRate(null);
        });
        binding.chipPriceUnder25.setOnCheckedChangeListener((chip, isChecked) -> {
            if (isChecked) viewModel.filterByMaximumHourlyRate(25.0);
        });
        binding.chipPriceUnder50.setOnCheckedChangeListener((chip, isChecked) -> {
            if (isChecked) viewModel.filterByMaximumHourlyRate(50.0);
        });

        binding.chipAvailableOnly.setOnCheckedChangeListener((chip, isChecked) ->
                viewModel.filterByAvailability(isChecked));
    }

    /**
     * Displays the sort popup with options for rating and price.
     *
     * @param anchor the view to anchor the popup to
     */
    private void showSortMenu(View anchor) {
        int popupWidth = Math.min(dp(224), getResources().getDisplayMetrics().widthPixels - dp(32));

        LinearLayout content = new LinearLayout(requireContext());
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(0, dp(8), 0, dp(8));

        GradientDrawable background = new GradientDrawable();
        background.setColor(ContextCompat.getColor(requireContext(), R.color.colorSurface));
        background.setCornerRadius(dp(16));
        content.setBackground(background);

        PopupWindow popup = new PopupWindow(
                content,
                popupWidth,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                true);
        popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        popup.setOutsideTouchable(true);
        popup.setClippingEnabled(true);
        popup.setElevation(dp(8));

        content.addView(createSortMenuItem(getString(R.string.sort_rating), () -> {
            viewModel.sortByRating();
            popup.dismiss();
        }));
        content.addView(createSortMenuItem(getString(R.string.sort_price_low), () -> {
            viewModel.sortByPriceLowToHigh();
            popup.dismiss();
        }));
        content.addView(createSortMenuItem(getString(R.string.sort_price_high), () -> {
            viewModel.sortByPriceHighToLow();
            popup.dismiss();
        }));

        int xOffset = anchor.getWidth() - popupWidth;
        popup.showAsDropDown(anchor, xOffset, dp(6), Gravity.NO_GRAVITY);
    }

    /**
     * Creates one compact row for the sort popup.
     */
    private TextView createSortMenuItem(@NonNull String label, @NonNull Runnable onClick) {
        TextView item = new TextView(requireContext());
        item.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(44)));
        item.setGravity(Gravity.CENTER_VERTICAL);
        item.setPadding(dp(16), 0, dp(16), 0);
        item.setText(label);
        item.setTextColor(ContextCompat.getColor(requireContext(), R.color.colorTextPrimary));
        item.setTextSize(14);
        item.setOnClickListener(v -> onClick.run());
        return item;
    }

    /**
     * Converts density-independent pixels to physical pixels.
     */
    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    /**
     * Updates the result count label.
     *
     * @param count number of tutors currently displayed
     */
    private void updateResultCount(int count) {
        if (binding != null && binding.tvResultCount != null) {
            binding.tvResultCount.setText(getString(R.string.n_tutors_format, count));
        }
    }

    /**
     * Observes LiveData from ViewModel and updates UI state.
     */
    private void observeViewModel() {
        viewModel.getFilteredTutors().observe(getViewLifecycleOwner(), tutors -> {
            boolean empty = tutors == null || tutors.isEmpty();
            binding.rvTutors.setVisibility(empty ? View.GONE : View.VISIBLE);
            binding.layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            if (!empty) {
                tutorAdapter.submitList(tutors);
                updateResultCount(tutors.size());
            } else {
                updateResultCount(0);
            }
        });

        viewModel.isLoading().observe(getViewLifecycleOwner(), loading -> {
            binding.shimmerLayout.setVisibility(loading ? View.VISIBLE : View.GONE);
            binding.rvTutors.setVisibility(loading ? View.GONE : binding.rvTutors.getVisibility());
        });

        viewModel.getError().observe(getViewLifecycleOwner(), err -> {
            if (err != null) showError();
        });
    }

    /**
     * Displays a user-friendly error message via Snackbar.
     */
    private void showError() {
        Snackbar.make(binding.getRoot(),
                getString(R.string.error_generic), Snackbar.LENGTH_LONG).show();
    }

    /**
     * Safely navigates only when the current destination exposes the given action.
     *
     * @param actionId navigation action resource ID
     * @param args optional navigation args
     */
    private void safeNavigate(int actionId, @NonNull Bundle args) {
        if (binding == null) return;
        NavController navController = Navigation.findNavController(binding.getRoot());
        if (navController.getCurrentDestination() != null
                && navController.getCurrentDestination().getAction(actionId) != null) {
            navController.navigate(actionId, args);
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
