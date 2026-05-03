/*
 * StudentParentRequestsFragment.java
 *
 * Purpose: Lets students accept/reject pending parent link requests
 * Layer:   Fragment
 * Pattern: MVVM
 */
package com.canyon.tutoring.ui.student;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.FragmentStudentParentRequestsBinding;
import com.canyon.tutoring.ui.adapter.ParentLinkRequestAdapter;
import com.canyon.tutoring.viewmodel.ParentLinkRequestsViewModel;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * Student screen for parent-link approval flow.
 */
public class StudentParentRequestsFragment extends Fragment {

    private FragmentStudentParentRequestsBinding binding;
    private ParentLinkRequestsViewModel viewModel;
    private ParentLinkRequestAdapter adapter;
    private String studentUid = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentStudentParentRequestsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(ParentLinkRequestsViewModel.class);

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            showMessage(getString(R.string.error_auth));
            return;
        }
        studentUid = currentUser.getUid();

        setupRecycler();
        observeViewModel();
        viewModel.loadPending(studentUid);
    }

    private void setupRecycler() {
        adapter = new ParentLinkRequestAdapter(new ParentLinkRequestAdapter.Listener() {
            @Override
            public void onAccept(com.canyon.tutoring.model.ParentLinkRequest request) {
                if (request == null || request.getRequestId() == null) return;
                viewModel.acceptRequest(request.getRequestId(), studentUid);
            }

            @Override
            public void onReject(com.canyon.tutoring.model.ParentLinkRequest request) {
                if (request == null || request.getRequestId() == null) return;
                viewModel.rejectRequest(request.getRequestId(), studentUid);
            }
        });
        binding.rvRequests.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvRequests.setAdapter(adapter);
    }

    private void observeViewModel() {
        viewModel.getRequests().observe(getViewLifecycleOwner(), requests -> {
            boolean empty = requests == null || requests.isEmpty();
            binding.layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            binding.rvRequests.setVisibility(empty ? View.GONE : View.VISIBLE);
            if (adapter != null) {
                adapter.submitList(requests);
            }
        });

        viewModel.isLoading().observe(getViewLifecycleOwner(), loading ->
                binding.shimmerLayout.setVisibility(Boolean.TRUE.equals(loading) ? View.VISIBLE : View.GONE));

        viewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null && !error.trim().isEmpty()) {
                showMessage(error);
            }
        });

        viewModel.getAction().observe(getViewLifecycleOwner(), message -> {
            if (message != null && !message.trim().isEmpty()) {
                showMessage(message);
            }
        });
    }

    private void showMessage(String message) {
        if (binding != null) {
            Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_LONG).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
