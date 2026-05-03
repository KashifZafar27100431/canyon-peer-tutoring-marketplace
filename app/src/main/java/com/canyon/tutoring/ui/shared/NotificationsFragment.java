/*
 * NotificationsFragment.java
 *
 * Purpose: Displays in-app notifications list with mark-all-read
 * Layer:   Fragment
 * Pattern: MVVM
 *
 * User Stories: US-39, US-40
 */
package com.canyon.tutoring.ui.shared;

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
import com.canyon.tutoring.databinding.FragmentNotificationsBinding;
import com.canyon.tutoring.model.Notification;
import com.canyon.tutoring.ui.adapter.NotificationAdapter;
import com.canyon.tutoring.viewmodel.NotificationsViewModel;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Shared notifications screen used by student and tutor flows.
 */
public class NotificationsFragment extends Fragment {

    private FragmentNotificationsBinding binding;
    private NotificationsViewModel viewModel;
    private NotificationAdapter adapter;
    private String currentUserId = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentNotificationsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(NotificationsViewModel.class);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            showError(getString(R.string.error_auth));
            return;
        }
        currentUserId = user.getUid();

        setupRecycler();
        setupActions();
        observeViewModel();
        viewModel.loadNotifications(currentUserId);
    }

    private void setupRecycler() {
        adapter = new NotificationAdapter();
        binding.rvNotifications.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvNotifications.setAdapter(adapter);
    }

    private void setupActions() {
        binding.btnMarkAllRead.setOnClickListener(v -> viewModel.markAllRead(currentUserId));
    }

    private void observeViewModel() {
        viewModel.getNotifications().observe(getViewLifecycleOwner(), rows -> {
            List<Notification> notifications = mapRows(rows);
            boolean empty = notifications.isEmpty();
            binding.layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            binding.rvNotifications.setVisibility(empty ? View.GONE : View.VISIBLE);
            adapter.submitList(notifications);
        });

        viewModel.isLoading().observe(getViewLifecycleOwner(), loading -> {
            boolean isLoading = loading != null && loading;
            binding.shimmerLayout.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });

        viewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null && !error.trim().isEmpty()) {
                showError(getString(R.string.error_generic));
            }
        });
    }

    private List<Notification> mapRows(List<Map<String, Object>> rows) {
        List<Notification> list = new ArrayList<>();
        if (rows == null) return list;
        for (Map<String, Object> row : rows) {
            if (row == null) continue;
            Notification notification = new Notification();
            notification.setNotificationId(asString(row.get("notificationId"), asString(row.get("id"), "")));
            notification.setUserId(asString(row.get("userId"), ""));
            notification.setTitle(asString(row.get("title"), ""));
            notification.setBody(asString(row.get("body"), ""));
            notification.setType(asString(row.get("type"), "session"));
            notification.setRead(Boolean.TRUE.equals(row.get("isRead")));
            notification.setCreatedAt(asTimestamp(row.get("createdAt")));
            notification.setData(asStringMap(row.get("data")));
            list.add(notification);
        }
        return list;
    }

    private Timestamp asTimestamp(Object value) {
        if (value instanceof Timestamp) {
            return (Timestamp) value;
        }
        if (value instanceof Date) {
            return new Timestamp((Date) value);
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private Map<String, String> asStringMap(Object value) {
        if (!(value instanceof Map)) {
            return new HashMap<>();
        }
        Map<?, ?> raw = (Map<?, ?>) value;
        Map<String, String> out = new HashMap<>();
        for (Map.Entry<?, ?> entry : raw.entrySet()) {
            String key = entry.getKey() != null ? String.valueOf(entry.getKey()) : "";
            if (key.isEmpty()) continue;
            out.put(key, entry.getValue() != null ? String.valueOf(entry.getValue()) : "");
        }
        return out;
    }

    private String asString(Object value, String fallback) {
        if (value == null) return fallback;
        String text = String.valueOf(value).trim();
        return text.isEmpty() ? fallback : text;
    }

    private void showError(String message) {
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
