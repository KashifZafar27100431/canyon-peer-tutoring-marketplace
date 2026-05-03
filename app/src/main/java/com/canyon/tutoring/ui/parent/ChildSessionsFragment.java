/*
 * ChildSessionsFragment.java
 *
 * Purpose: Shows session history for a linked child student
 * Layer:   Fragment
 * Pattern: MVVM
 *
 * User Stories: US-24, US-25
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.ui.parent;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.FragmentChildSessionsBinding;
import com.canyon.tutoring.model.Session;
import com.canyon.tutoring.repository.UserRepository;
import com.canyon.tutoring.ui.adapter.SessionAdapter;
import com.canyon.tutoring.ui.adapter.SessionsAdapter;
import com.canyon.tutoring.util.AdvisorAnalyticsUtils;
import com.canyon.tutoring.viewmodel.SessionsListViewModel;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Fragment displaying a linked child's session list for the parent role.
 */
public class ChildSessionsFragment extends Fragment {

    private FragmentChildSessionsBinding binding;
    private SessionsListViewModel viewModel;
    private SessionAdapter adapter;
    private String childId;
    private String childName;
    private String childEmail;
    private String childGrade;
    private final UserRepository userRepository = new UserRepository();

    /** {@inheritDoc} */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentChildSessionsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    /** {@inheritDoc} */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(SessionsListViewModel.class);

        if (getArguments() != null) {
            childId = getArguments().getString("childId");
            childName = getArguments().getString("childName", "");
            childEmail = getArguments().getString("childEmail", "");
            childGrade = getArguments().getString("childGrade", "");
            if (!childName.isEmpty() && getActivity() != null) {
                getActivity().setTitle(childName);
            }
        }
        bindHeader();
        setupBackNavigation();
        updateActivitySummary(Collections.emptyList());
        renderSubjects(Collections.emptyMap());

        setupRecyclerView();
        observeViewModel();

        String parentUid = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid() : "";
        if (childId != null && !parentUid.isEmpty()) {
            validateAccessAndLoad(parentUid, childId);
        }
    }

    /**
     * Sets up the sessions RecyclerView with its adapter.
     */
    private void setupRecyclerView() {
        adapter = new SessionAdapter(SessionsAdapter.UserRole.READ_ONLY, new SessionAdapter.Listener() {
            @Override
            public void onClick(Session session) {
                // Parent view-only: no navigation on click
            }

            @Override
            public void onCancelClick(Session session) {
                // Parent cannot cancel child sessions
            }

            @Override
            public void onRateClick(Session session) {
                // Parent cannot rate sessions
            }
        });

        binding.rvSessions.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvSessions.setAdapter(adapter);
    }

    private void setupBackNavigation() {
        binding.btnBack.setOnClickListener(v -> {
            NavController navController = Navigation.findNavController(v);
            if (!navController.navigateUp()) {
                navController.popBackStack();
            }
        });
    }

    /**
     * Observes ViewModel LiveData and updates the UI.
     */
    private void observeViewModel() {
        viewModel.getSessions().observe(getViewLifecycleOwner(), sessions -> {
            boolean empty = sessions == null || sessions.isEmpty();
            binding.rvSessions.setVisibility(empty ? View.GONE : View.VISIBLE);
            binding.layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            List<Session> safeSessions = empty ? Collections.emptyList() : sessions;
            updateActivitySummary(safeSessions);
            renderSubjects(AdvisorAnalyticsUtils.countSubjects(safeSessions));
            adapter.submitList(safeSessions);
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

    private void validateAccessAndLoad(String parentUid, String requestedChildUid) {
        userRepository.getChildren(parentUid,
                children -> {
                    boolean allowed = false;
                    if (children != null) {
                        for (java.util.Map<String, Object> child : children) {
                            if (child == null) continue;
                            Object childUid = child.get("childUid");
                            Object uid = child.get("uid");
                            String value = childUid != null ? String.valueOf(childUid) :
                                    (uid != null ? String.valueOf(uid) : "");
                            if (requestedChildUid.equals(value)) {
                                allowed = true;
                                break;
                            }
                        }
                    }
                    if (allowed) {
                        viewModel.loadSessions(requestedChildUid);
                    } else if (binding != null) {
                        Snackbar.make(binding.getRoot(),
                                "You don't have permission to view this child's sessions.",
                                Snackbar.LENGTH_LONG).show();
                    }
                },
                error -> {
                    if (binding != null) {
                        Snackbar.make(binding.getRoot(),
                                getString(R.string.error_generic), Snackbar.LENGTH_LONG).show();
                    }
                });
    }

    private void bindHeader() {
        if (binding == null) return;
        binding.tvChildNameHeader.setText(
                (childName != null && !childName.trim().isEmpty()) ? childName : getString(R.string.child));
        StringBuilder meta = new StringBuilder();
        if (childEmail != null && !childEmail.trim().isEmpty()) {
            meta.append(childEmail.trim());
        }
        if (childGrade != null && !childGrade.trim().isEmpty()) {
            if (meta.length() > 0) {
                meta.append(" • ");
            }
            meta.append("Grade: ").append(childGrade.trim());
        }
        binding.tvChildMetaHeader.setText(meta.toString());
        binding.tvChildMetaHeader.setVisibility(meta.length() > 0 ? View.VISIBLE : View.GONE);
    }

    private void updateActivitySummary(List<Session> sessions) {
        if (binding == null) return;
        binding.tvTutoringHours.setText(String.format(Locale.US, "%.1f",
                AdvisorAnalyticsUtils.totalTutoringHours(sessions)));
        binding.tvCompletedSessions.setText(String.valueOf(
                AdvisorAnalyticsUtils.countCompletedSessions(sessions)));
        binding.tvUpcomingSessions.setText(String.valueOf(
                AdvisorAnalyticsUtils.countUpcomingSessions(sessions)));
    }

    private void renderSubjects(Map<String, Integer> subjectCounts) {
        if (binding == null) return;
        if (subjectCounts == null || subjectCounts.isEmpty()) {
            binding.tvSubjects.setText(getString(R.string.subjects_seeking_help,
                    getString(R.string.no_subjects_yet)));
            return;
        }

        StringBuilder builder = new StringBuilder();
        boolean first = true;
        for (Map.Entry<String, Integer> entry : subjectCounts.entrySet()) {
            if (!first) builder.append(", ");
            builder.append(entry.getKey()).append(" (").append(entry.getValue()).append(")");
            first = false;
        }
        binding.tvSubjects.setText(getString(R.string.subjects_seeking_help, builder.toString()));
    }

    /** {@inheritDoc} */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
