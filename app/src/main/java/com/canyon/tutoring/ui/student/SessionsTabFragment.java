/*
 * SessionsTabFragment.java
 *
 * Purpose: One tab page of the sessions ViewPager2 showing filtered sessions
 * Layer:   Fragment
 * Pattern: MVVM
 *
 * User Stories: US-07, US-08, US-09
 *
 * Outstanding issues:
 *   - none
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
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.FragmentSessionsTabBinding;
import com.canyon.tutoring.model.Session;
import com.canyon.tutoring.ui.adapter.SessionAdapter;
import com.canyon.tutoring.viewmodel.SessionsListViewModel;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * A single tab fragment within the My Sessions ViewPager2.
 * Filters sessions by type: upcoming, completed, or cancelled.
 */
public class SessionsTabFragment extends Fragment {

    /**
     * Holds the ARG_TAB_TYPE value.
     */
    private static final String ARG_TAB_TYPE = "tab_type";

    /** Tab index for pending sessions (awaiting tutor acceptance). */
    /**
     * Holds the TAB_PENDING value.
     */
    public static final int TAB_PENDING = 0;
    /** Tab index for upcoming confirmed sessions. */
    /**
     * Holds the TAB_UPCOMING value.
     */
    public static final int TAB_UPCOMING = 1;
    /** Tab index for completed sessions. */
    /**
     * Holds the TAB_COMPLETED value.
     */
    public static final int TAB_COMPLETED = 2;
    /** Tab index for cancelled sessions. */
    /**
     * Holds the TAB_CANCELLED value.
     */
    public static final int TAB_CANCELLED = 3;

    /** ViewBinding reference for this fragment layout. */
    /**
     * Holds the binding value.
     */
    private FragmentSessionsTabBinding binding;
    /**
     * Holds the viewModel value.
     */
    private SessionsListViewModel viewModel;
    /**
     * Stores the adapter instance.
     */
    private SessionAdapter adapter;
    /**
     * Holds the tabType value.
     */
    private int tabType;

    /**
     * Creates a new instance of SessionsTabFragment for the given tab type.
     *
     * @param tabType one of TAB_UPCOMING, TAB_COMPLETED, or TAB_CANCELLED
     * @return a configured SessionsTabFragment instance
     */
    public static SessionsTabFragment newInstance(int tabType) {
        SessionsTabFragment fragment = new SessionsTabFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_TAB_TYPE, tabType);
        fragment.setArguments(args);
        return fragment;
    }

    /** {@inheritDoc} */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentSessionsTabBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    /** {@inheritDoc} */
    @Override
    /**
     * On view created.
     *
     * @param view the view value
     * @param savedInstanceState the savedInstanceState value
     */
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        tabType = getArguments() != null
                ? getArguments().getInt(ARG_TAB_TYPE, TAB_UPCOMING)
                : TAB_UPCOMING;
        viewModel = new ViewModelProvider(requireParentFragment())
                .get(SessionsListViewModel.class);
        setupRecyclerView();
        setupEmptyState();
        setupSwipeRefresh();
        observeViewModel();
    }

    /**
     * Initializes the RecyclerView and its adapter with click handlers.
     */
    private void setupRecyclerView() {
        adapter = new SessionAdapter(new SessionAdapter.Listener() {
            @Override
            /**
             * On click.
             *
             * @param session the session value
             */
            public void onClick(Session session) {
                Bundle args = new Bundle();
                args.putString("sessionId", session.getSessionId());
                safeNavigate(R.id.action_sessions_to_detail, args);
            }

            @Override
            /**
             * On cancel click.
             *
             * @param session the session value
             */
            public void onCancelClick(Session session) {
                String uid = FirebaseAuth.getInstance().getCurrentUser() != null
                        ? FirebaseAuth.getInstance().getCurrentUser().getUid() : "";
                viewModel.cancelSession(session.getSessionId(), uid);
            }

            @Override
            /**
             * On rate click.
             *
             * @param session the session value
             */
            public void onRateClick(Session session) {
                Bundle args = new Bundle();
                args.putString("sessionId", session.getSessionId());
                args.putString("tutorId", session.getTutorId());
                safeNavigate(R.id.rateReviewFragment, args);
            }
        });
        binding.rvSessions.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvSessions.setAdapter(adapter);
    }

    /**
     * Configures the empty state views (title, subtitle, CTA) for this tab type.
     */
    private void setupEmptyState() {
        switch (tabType) {
            case TAB_PENDING:
                binding.tvEmptyTitle.setText(R.string.no_pending_sessions);
                binding.tvEmptySubtitle.setText(R.string.book_first_session);
                binding.btnEmptyCta.setVisibility(View.VISIBLE);
                binding.btnEmptyCta.setOnClickListener(v -> safeNavigate(R.id.nav_find_tutor, null));
                break;
            case TAB_UPCOMING:
                binding.tvEmptyTitle.setText(R.string.no_upcoming_sessions);
                binding.tvEmptySubtitle.setText(R.string.book_first_session);
                binding.btnEmptyCta.setVisibility(View.VISIBLE);
                binding.btnEmptyCta.setOnClickListener(v -> safeNavigate(R.id.nav_find_tutor, null));
                break;
            case TAB_COMPLETED:
                binding.tvEmptyTitle.setText(R.string.no_completed_sessions);
                binding.tvEmptySubtitle.setText(R.string.no_completed_sessions);
                binding.ivEmptyIcon.setImageResource(R.drawable.ic_check_circle);
                break;
            case TAB_CANCELLED:
                binding.tvEmptyTitle.setText(R.string.no_cancelled_sessions);
                binding.tvEmptySubtitle.setText(R.string.no_cancelled_sessions);
                binding.ivEmptyIcon.setImageResource(R.drawable.ic_cancel);
                break;
            default:
                break;
        }
    }

    /**
     * Configures swipe-to-refresh to reload sessions from the shared ViewModel.
     */
    private void setupSwipeRefresh() {
        binding.swipeRefresh.setColorSchemeResources(R.color.colorPrimary);
        binding.swipeRefresh.setOnRefreshListener(() -> {
            String uid = FirebaseAuth.getInstance().getCurrentUser() != null
                    ? FirebaseAuth.getInstance().getCurrentUser().getUid() : "";
            viewModel.loadSessions(uid);
            binding.swipeRefresh.setRefreshing(false);
        });
    }

    /**
     * Safely navigates using either an explicit action from current destination
     * or a valid destination node in the current graph.
     *
     * @param id action or destination ID
     * @param args optional args
     */
    private void safeNavigate(int id, @Nullable Bundle args) {
        NavController navController = Navigation.findNavController(requireActivity(), R.id.navHostMain);
        if (navController.getCurrentDestination() == null) return;

        boolean hasAction = navController.getCurrentDestination().getAction(id) != null;
        boolean hasDestination = navController.getGraph().findNode(id) != null;
        if (hasAction || hasDestination) {
            if (args == null) {
                navController.navigate(id);
            } else {
                navController.navigate(id, args);
            }
        }
    }

    /**
     * Subscribes to ViewModel LiveData and updates list and empty state accordingly.
     */
    private void observeViewModel() {
        viewModel.getSessions().observe(getViewLifecycleOwner(), allSessions -> {
            List<Session> filtered = filterSessions(allSessions);
            boolean empty = filtered.isEmpty();
            binding.rvSessions.setVisibility(empty ? View.GONE : View.VISIBLE);
            binding.layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            if (!empty) {
                adapter.submitList(filtered);
            }
        });

        viewModel.isLoading().observe(getViewLifecycleOwner(), loading ->
                binding.shimmerLayout.setVisibility(
                        loading != null && loading ? View.VISIBLE : View.GONE));

        viewModel.getError().observe(getViewLifecycleOwner(), err -> {
            if (err != null && binding != null) {
                Snackbar.make(binding.getRoot(),
                        getString(R.string.error_generic), Snackbar.LENGTH_LONG).show();
            }
        });
    }

    /**
     * Filters the full session list to only those matching this tab's status category.
     *
     * @param sessions the full list of sessions from the ViewModel
     * @return filtered list appropriate for this tab
     */
    private List<Session> filterSessions(List<Session> sessions) {
        List<Session> result = new ArrayList<>();
        if (sessions == null) return result;
        Date now = new Date();
        for (Session s : sessions) {
            if (s.getStatus() == null) continue;
            switch (tabType) {
                case TAB_PENDING:
                    // Pending = waiting for tutor OR confirmed but not yet paid
                    if ("pending".equals(s.getStatus())
                            || ("confirmed".equals(s.getStatus()) && !s.isPaid())) {
                        result.add(s);
                    }
                    break;
                case TAB_UPCOMING:
                    // Upcoming = confirmed AND paid AND in the future
                    if ("confirmed".equals(s.getStatus()) && s.isPaid()
                            && s.getScheduledAt() != null
                            && s.getScheduledAt().toDate().after(now)) {
                        result.add(s);
                    }
                    break;
                case TAB_COMPLETED:
                    if ("completed".equals(s.getStatus())) {
                        result.add(s);
                    }
                    break;
                case TAB_CANCELLED:
                    if ("cancelled".equals(s.getStatus())) {
                        result.add(s);
                    }
                    break;
                default:
                    break;
            }
        }
        return result;
    }

    /** {@inheritDoc} */
    @Override
    /**
     * On destroy view.
     */
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
