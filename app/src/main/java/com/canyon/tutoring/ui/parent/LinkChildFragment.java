/*
 * LinkChildFragment.java
 *
 * Purpose: Manages parent's linked children list and add child functionality
 * Layer:   Fragment
 * Pattern: MVVM
 *
 * User Stories: US-25, US-26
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
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.FragmentLinkChildBinding;
import com.canyon.tutoring.model.Child;
import com.canyon.tutoring.ui.adapter.ChildAdapter;
import com.canyon.tutoring.viewmodel.ParentViewModel;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Fragment for managing the parent's linked children list.
 */
public class LinkChildFragment extends Fragment {

    private FragmentLinkChildBinding binding;
    private ParentViewModel viewModel;
    private String parentId;
    private ChildAdapter childAdapter;

    /** {@inheritDoc} */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentLinkChildBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    /** {@inheritDoc} */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(ParentViewModel.class);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;
        parentId = user.getUid();

        setupUI();
        observeViewModel();
        viewModel.loadChildren(parentId);
    }

    /**
     * Sets up the RecyclerView.
     */
    private void setupUI() {
        childAdapter = new ChildAdapter(child -> {
            if (child == null || child.getChildId() == null || child.getChildId().isEmpty()) return;
            Bundle args = new Bundle();
            args.putString("childId", child.getChildId());
            args.putString("childName", child.getFullName());
            args.putString("childEmail", child.getEmail() != null ? child.getEmail() : "");
            args.putString("childGrade", child.getGrade() != null ? child.getGrade() : "");
            if (binding != null) {
                Navigation.findNavController(binding.getRoot())
                        .navigate(R.id.action_linkChildren_to_childSessions, args);
            }
        });
        binding.rvChildren.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvChildren.setAdapter(childAdapter);
    }

    /**
     * Observes ViewModel LiveData and updates the UI.
     */
    private void observeViewModel() {
        viewModel.getChildren().observe(getViewLifecycleOwner(), children -> {
            boolean empty = children == null || children.isEmpty();
            binding.rvChildren.setVisibility(empty ? View.GONE : View.VISIBLE);
            binding.layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            if (childAdapter != null) {
                childAdapter.submitList(toChildren(children));
            }
        });

        viewModel.isLoading().observe(getViewLifecycleOwner(), loading ->
                binding.shimmerLayout.setVisibility(loading ? View.VISIBLE : View.GONE));

        viewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                Snackbar.make(binding.getRoot(), error, Snackbar.LENGTH_LONG).show();
            }
        });

        viewModel.getAction().observe(getViewLifecycleOwner(), message -> {
            if (message != null) {
                Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private List<Child> toChildren(List<Map<String, Object>> rows) {
        List<Child> children = new ArrayList<>();
        if (rows == null) return children;
        for (Map<String, Object> row : rows) {
            if (row == null) continue;
            Child child = new Child();
            child.setChildId(asString(row.get("childUid"), asString(row.get("uid"), "")));
            String firstName = asString(row.get("firstName"), "");
            String lastName = asString(row.get("lastName"), "");
            String fullName = asString(row.get("childName"), "");
            if (!fullName.isEmpty() && firstName.isEmpty() && lastName.isEmpty()) {
                String[] parts = fullName.split(" ", 2);
                firstName = parts[0];
                lastName = parts.length > 1 ? parts[1] : "";
            }
            child.setFirstName(firstName);
            child.setLastName(lastName);
            child.setGrade(asString(row.get("grade"), ""));
            String email = asString(row.get("childEmail"), asString(row.get("email"), ""));
            child.setEmail(email);
            if ((child.getFullName() == null || child.getFullName().trim().isEmpty()) && !email.isEmpty()) {
                String local = email.contains("@") ? email.substring(0, email.indexOf('@')) : email;
                if (!local.trim().isEmpty()) {
                    child.setFirstName(local.trim());
                }
            }
            children.add(child);
        }
        return children;
    }

    private String asString(Object value, String fallback) {
        if (value == null) return fallback;
        String text = String.valueOf(value).trim();
        return text.isEmpty() ? fallback : text;
    }

    /** {@inheritDoc} */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
