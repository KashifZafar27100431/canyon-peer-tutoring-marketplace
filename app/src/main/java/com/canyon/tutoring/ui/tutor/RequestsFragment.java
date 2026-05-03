/*
 * RequestsFragment.java
 *
 * Purpose: Display and manage session requests with Pending/Accepted/Declined tabs
 * Layer:   Fragment
 * Pattern: MVVM
 *
 * User Stories: US-12, US-13
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.ui.tutor;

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
import com.canyon.tutoring.databinding.FragmentRequestsBinding;
import com.canyon.tutoring.model.Session;
import com.canyon.tutoring.ui.adapter.RequestAdapter;
import com.canyon.tutoring.viewmodel.RequestsViewModel;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;
import java.util.List;

/**
 * Fragment displaying session requests organized by status tabs
 * (Pending, Accepted, Declined) with accept/decline actions on pending items.
 */
public class RequestsFragment extends Fragment {

    /** ViewBinding reference for this fragment layout. */
    /**
     * Holds the binding value.
     */
    private FragmentRequestsBinding binding;
    /**
     * Holds the viewModel value.
     */
    private RequestsViewModel viewModel;
    /**
     * Stores the requestAdapter instance.
     */
    private RequestAdapter requestAdapter;
    /**
     * Holds the currentFilter value.
     */
    private String currentFilter = "pending";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentRequestsBinding.inflate(inflater, container, false);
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
        viewModel = new ViewModelProvider(this).get(RequestsViewModel.class);
        setupUI();
        observeViewModel();
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            viewModel.loadRequests(currentUser.getUid());
        }
    }

    /**
     * Initializes tabs, RecyclerView, and request adapter with accept/decline listeners.
     */
    private void setupUI() {
        requestAdapter = new RequestAdapter(new RequestAdapter.Listener() {
            @Override
            /**
             * On accept click.
             *
             * @param session the session value
             */
            public void onAcceptClick(Session session) {
                if (session != null && session.getSessionId() != null) {
                    viewModel.acceptRequest(session.getSessionId());
                }
            }

            @Override
            /**
             * On decline click.
             *
             * @param session the session value
             */
            public void onDeclineClick(Session session) {
                if (session != null && session.getSessionId() != null) {
                    viewModel.declineRequest(session.getSessionId());
                }
            }
        });

        binding.rvRequests.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvRequests.setAdapter(requestAdapter);

        // Tabs are defined in XML (fragment_requests.xml TabItem entries) — do not add programmatically.
        binding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            /**
             * On tab selected.
             *
             * @param tab the tab value
             */
            public void onTabSelected(TabLayout.Tab tab) {
                switch (tab.getPosition()) {
                    case 0:
                        currentFilter = "pending";
                        break;
                    case 1:
                        currentFilter = "accepted";
                        break;
                    case 2:
                        currentFilter = "declined";
                        break;
                }
                filterRequests();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) { }

            @Override
            public void onTabReselected(TabLayout.Tab tab) { }
        });
    }

    /**
     * Filters requests based on the currently selected tab.
     */
    // private void filterRequests() {
    //     List<Session> allRequests = viewModel.getRequests().getValue();
    //     if (allRequests == null) {
    //         requestAdapter.submitList(new ArrayList<>());
    //         updateEmptyState(true);
    //         return;
    //     }

    //     List<Session> filtered = new ArrayList<>();
    //     for (Session request : allRequests) {
    //         if (currentFilter.equals(request.getStatus())) {
    //             filtered.add(request);
    //         }
    //     }

    //     requestAdapter.submitList(filtered);
    //     updateEmptyState(filtered.isEmpty());
    // }

    /**
     * Filter requests.
     */
    private void filterRequests() {
        List<Session> allRequests = viewModel.getRequests().getValue();
        if (allRequests == null) {
            requestAdapter.submitList(new ArrayList<>());
            updateEmptyState(true);
            return;
        }

        List<Session> filtered = new ArrayList<>();
        for (Session request : allRequests) {
            if (request == null || request.getStatus() == null) continue;
            String s = request.getStatus();

            switch (currentFilter) {
                case "pending":
                    if ("pending".equals(s)) filtered.add(request);
                    break;
                case "accepted":
                    // accept flow writes confirmed
                    if ("confirmed".equals(s) || "accepted".equals(s)) filtered.add(request);
                    break;
                case "declined":
                    // decline flow writes cancelled
                    if ("cancelled".equals(s) || "declined".equals(s)) filtered.add(request);
                    break;
                default:
                    break;
            }
        }

        requestAdapter.submitList(filtered);
        updateEmptyState(filtered.isEmpty());
    }

    /**
     * Shows or hides the empty state layout.
     *
     * @param isEmpty whether the filtered list is empty
     */
    private void updateEmptyState(boolean isEmpty) {
        binding.rvRequests.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        binding.layoutEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
    }

    /**
     * Observes ViewModel LiveData for requests, loading, and error states.
     */
    private void observeViewModel() {
        viewModel.getRequests().observe(getViewLifecycleOwner(), requests -> filterRequests());

        viewModel.isLoading().observe(getViewLifecycleOwner(), loading -> {
            binding.shimmerLayout.setVisibility(loading ? View.VISIBLE : View.GONE);
        });

        viewModel.getError().observe(getViewLifecycleOwner(), err -> {
            if (err != null) {
                showError();
            }
        });

        /* Action success is handled by the ViewModel re-loading requests automatically */
    }

    /**
     * Displays a user-friendly error message via Snackbar.
     */
    private void showError() {
        Snackbar.make(binding.getRoot(),
                getString(R.string.error_generic), Snackbar.LENGTH_LONG).show();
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
