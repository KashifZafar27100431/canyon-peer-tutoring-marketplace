package com.canyon.tutoring.ui.advisor;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.FragmentAdvisorStudentDetailBinding;
import com.canyon.tutoring.model.Session;
import com.canyon.tutoring.ui.adapter.SessionAdapter;
import com.canyon.tutoring.ui.adapter.SessionsAdapter;
import com.canyon.tutoring.viewmodel.AdvisorViewModel;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AdvisorStudentDetailFragment extends Fragment {
    private FragmentAdvisorStudentDetailBinding binding;
    private AdvisorViewModel viewModel;
    private SessionAdapter adapter;
    private String studentId;
    private String studentName;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdvisorStudentDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(AdvisorViewModel.class);

        if (getArguments() != null) {
            studentId = getArguments().getString("studentId", "");
            studentName = getArguments().getString("studentName", getString(R.string.student));
        }

        bindHeader();
        setupRecyclerView();
        setupActions();
        observe();

        if (studentId != null && !studentId.isEmpty()) {
            viewModel.loadStudentActivity(studentId);
        }
    }

    private void bindHeader() {
        String displayName = studentName != null && !studentName.trim().isEmpty()
                ? studentName.trim() : getString(R.string.student);
        binding.tvStudentNameHeader.setText(displayName);
        binding.tvStudentMetaHeader.setText(R.string.student_activity);
        updateSummary();
        binding.tvSubjects.setText(getString(R.string.subjects_seeking_help,
                getString(R.string.no_subjects_yet)));
    }

    private void setupRecyclerView() {
        adapter = new SessionAdapter(SessionsAdapter.UserRole.READ_ONLY, new SessionAdapter.Listener() {
            @Override
            public void onClick(Session session) {
                // Advisor activity is read-only from this screen.
            }

            @Override
            public void onCancelClick(Session session) {
                // Advisor activity is read-only from this screen.
            }

            @Override
            public void onRateClick(Session session) {
                // Advisor activity is read-only from this screen.
            }
        });

        binding.rvSessions.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvSessions.setAdapter(adapter);
    }

    private void setupActions() {
        binding.btnRecommendTutor.setOnClickListener(v -> {
            Bundle args = new Bundle();
            args.putString("studentId", studentId);
            args.putString("studentName", studentName);
            Navigation.findNavController(requireView())
                    .navigate(R.id.action_student_detail_to_recommendations, args);
        });
    }

    private void observe() {
        viewModel.getSessions().observe(getViewLifecycleOwner(), this::renderSessions);
        viewModel.getSubjects().observe(getViewLifecycleOwner(), this::renderSubjects);
        viewModel.getHours().observe(getViewLifecycleOwner(), value -> updateSummary());
        viewModel.getCompleted().observe(getViewLifecycleOwner(), value -> updateSummary());
        viewModel.getUpcoming().observe(getViewLifecycleOwner(), value -> updateSummary());
        viewModel.isLoading().observe(getViewLifecycleOwner(), loading -> {
            boolean isLoading = Boolean.TRUE.equals(loading);
            binding.shimmerLayout.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.rvSessions.setVisibility(isLoading ? View.GONE : binding.rvSessions.getVisibility());
        });
        viewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                Snackbar.make(binding.getRoot(), error, Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void updateSummary() {
        if (binding == null || viewModel == null) return;
        Double hours = viewModel.getHours().getValue();
        Integer completed = viewModel.getCompleted().getValue();
        Integer upcoming = viewModel.getUpcoming().getValue();

        binding.tvTutoringHours.setText(String.format(Locale.US, "%.1f", hours != null ? hours : 0.0));
        binding.tvCompletedSessions.setText(String.valueOf(completed != null ? completed : 0));
        binding.tvUpcomingSessions.setText(String.valueOf(upcoming != null ? upcoming : 0));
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

    private void renderSessions(List<Session> sessions) {
        if (binding == null) return;
        boolean empty = sessions == null || sessions.isEmpty();
        binding.rvSessions.setVisibility(empty ? View.GONE : View.VISIBLE);
        binding.layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        adapter.submitList(empty ? java.util.Collections.emptyList() : sessions);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
