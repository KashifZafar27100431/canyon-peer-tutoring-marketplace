/*
 * ParentHomeFragment.java
 *
 * Purpose: Parent dashboard showing linked children and recent activity
 * Layer:   Fragment
 * Pattern: MVVM
 *
 * User Stories: US-23, US-24
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.ui.parent;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.FragmentParentHomeBinding;
import com.canyon.tutoring.model.Session;
import com.canyon.tutoring.ui.adapter.SessionAdapter;
import com.canyon.tutoring.ui.adapter.SessionsAdapter;
import com.canyon.tutoring.viewmodel.ParentHomeViewModel;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;
import java.util.List;

/**
 * Fragment displaying the parent home dashboard with linked children
 * and recent session activity.
 */
public class ParentHomeFragment extends Fragment {

    private static final int RANGE_LAST_24_HOURS = 0;
    private static final int RANGE_LAST_30_DAYS = 1;
    private static final int RANGE_LAST_12_MONTHS = 2;
    private static final int RANGE_ALL_ACTIVITY = 3;

    private FragmentParentHomeBinding binding;
    private ParentHomeViewModel viewModel;
    private SessionAdapter activityAdapter;
    private List<Session> allRecentActivity = new ArrayList<>();
    private int selectedActivityRange = RANGE_LAST_30_DAYS;

    /** {@inheritDoc} */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentParentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    /** {@inheritDoc} */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(ParentHomeViewModel.class);

        setupRecyclerViews();
        setupActivityRangeDropdown();
        observeViewModel();

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            viewModel.loadHomeData(user.getUid());
        }
    }

    /**
     * Sets up the RecyclerViews for children and recent activity.
     */
    private void setupRecyclerViews() {
        activityAdapter = new SessionAdapter(SessionsAdapter.UserRole.PARENT, new SessionAdapter.Listener() {
            @Override
            public void onClick(com.canyon.tutoring.model.Session session) {
                openChildActivity(session);
            }

            @Override
            public void onCancelClick(com.canyon.tutoring.model.Session session) {}

            @Override
            public void onRateClick(com.canyon.tutoring.model.Session session) {}
        });
        binding.rvRecentActivity.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvRecentActivity.setAdapter(activityAdapter);
    }

    private void openChildActivity(@NonNull Session session) {
        if (binding == null || session.getStudentId() == null
                || session.getStudentId().trim().isEmpty()) {
            return;
        }
        Bundle args = new Bundle();
        args.putString("childId", session.getStudentId());
        args.putString("childName", session.getStudentDisplayName());
        args.putString("childEmail", "");
        args.putString("childGrade", "");
        safeNavigate(R.id.action_parentHome_to_childSessions, args);
    }

    /**
     * Configures the recent activity timeframe dropdown.
     */
    private void setupActivityRangeDropdown() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                requireContext(), R.array.activity_ranges, R.layout.item_academic_year_dropdown);
        binding.actvActivityRange.setAdapter(adapter);
        binding.actvActivityRange.setText(adapter.getItem(selectedActivityRange), false);
        binding.actvActivityRange.setOnItemClickListener((parent, view, position, id) -> {
            selectedActivityRange = position;
            renderRecentActivity();
        });
    }

    /**
     * Observes ViewModel LiveData and updates the UI.
     */
    private void observeViewModel() {
        viewModel.getRecentActivity().observe(getViewLifecycleOwner(), sessions -> {
            allRecentActivity = sessions != null ? new ArrayList<>(sessions) : new ArrayList<>();
            renderRecentActivity();
        });

        viewModel.isLoading().observe(getViewLifecycleOwner(), loading ->
                binding.shimmerLayout.setVisibility(loading ? View.VISIBLE : View.GONE));

        viewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                Snackbar.make(binding.getRoot(),
                        getString(R.string.error_generic), Snackbar.LENGTH_LONG).show();
            }
        });
    }

    /**
     * Applies the selected timeframe and updates the recent activity list.
     */
    private void renderRecentActivity() {
        if (binding == null) return;

        List<Session> filtered = filterActivityBySelectedRange();
        boolean empty = filtered.isEmpty();
        binding.layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        binding.rvRecentActivity.setVisibility(empty ? View.GONE : View.VISIBLE);
        activityAdapter.submitList(filtered);
    }

    /**
     * Returns sessions that fall within the currently selected timeframe.
     */
    @NonNull
    private List<Session> filterActivityBySelectedRange() {
        if (selectedActivityRange == RANGE_ALL_ACTIVITY) {
            return new ArrayList<>(allRecentActivity);
        }

        long now = System.currentTimeMillis();
        long cutoff = now - getSelectedRangeDurationMs();
        List<Session> filtered = new ArrayList<>();
        for (Session session : allRecentActivity) {
            if (session == null || session.getScheduledAt() == null) {
                continue;
            }
            long scheduledAt = session.getScheduledAt().toDate().getTime();
            if (scheduledAt >= cutoff && scheduledAt <= now) {
                filtered.add(session);
            }
        }
        return filtered;
    }

    /**
     * Returns the selected timeframe duration in milliseconds.
     */
    private long getSelectedRangeDurationMs() {
        long dayMs = 24L * 60L * 60L * 1000L;
        if (selectedActivityRange == RANGE_LAST_24_HOURS) {
            return dayMs;
        }
        if (selectedActivityRange == RANGE_LAST_12_MONTHS) {
            return 365L * dayMs;
        }
        return 30L * dayMs;
    }

    private void safeNavigate(int actionId, @NonNull Bundle args) {
        if (binding == null || !isAdded()) return;
        try {
            NavController navController = Navigation.findNavController(binding.getRoot());
            if (navController.getCurrentDestination() != null
                    && navController.getCurrentDestination().getAction(actionId) != null) {
                navController.navigate(actionId, args);
            }
        } catch (IllegalArgumentException | IllegalStateException ignored) {
        }
    }

    /** {@inheritDoc} */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
