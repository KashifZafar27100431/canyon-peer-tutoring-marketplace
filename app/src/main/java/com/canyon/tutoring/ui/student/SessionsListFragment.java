/*
 * SessionsListFragment.java
 *
 * Purpose: Display student sessions organized by ViewPager2 tabs (Upcoming, Completed, Cancelled)
 * Layer:   Fragment
 * Pattern: MVVM
 *
 * User Stories: US-07, US-08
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
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.FragmentSessionsListBinding;
import com.canyon.tutoring.viewmodel.SessionsListViewModel;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.firebase.auth.FirebaseAuth;

/**
 * Fragment hosting a ViewPager2 with three session tabs:
 * Upcoming, Completed, and Cancelled.
 */
public class SessionsListFragment extends Fragment {

    /** ViewBinding reference for this fragment layout. */
    /**
     * Holds the binding value.
     */
    private FragmentSessionsListBinding binding;
    /**
     * Holds the viewModel value.
     */
    private SessionsListViewModel viewModel;

    /** {@inheritDoc} */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentSessionsListBinding.inflate(inflater, container, false);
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
        viewModel = new ViewModelProvider(this).get(SessionsListViewModel.class);

        setupViewPager();

        String uid = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid() : "";
        viewModel.loadSessions(uid);
    }

    /**
     * Sets up the ViewPager2 adapter and connects it to the TabLayout.
     */
    private void setupViewPager() {
        binding.viewPager.setAdapter(new SessionsPagerAdapter(getChildFragmentManager(),
                getViewLifecycleOwner().getLifecycle()));

        new TabLayoutMediator(binding.tabLayout, binding.viewPager, (tab, position) -> {
            switch (position) {
                case 0: tab.setText(getString(R.string.tab_pending));   break;
                case 1: tab.setText(getString(R.string.tab_upcoming));  break;
                case 2: tab.setText(getString(R.string.tab_completed)); break;
                case 3: tab.setText(getString(R.string.tab_cancelled)); break;
            }
        }).attach();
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

    // ── Pager adapter ────────────────────────────────────────────────────────

    /** FragmentStateAdapter providing one SessionsTabFragment per tab. */
    /**
     * Represents the SessionsPagerAdapter component.
     */
    private static class SessionsPagerAdapter extends FragmentStateAdapter {

        SessionsPagerAdapter(@NonNull FragmentManager fm,
                             @NonNull androidx.lifecycle.Lifecycle lifecycle) {
            super(fm, lifecycle);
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
            return SessionsTabFragment.newInstance(position);
        }

        @Override
        /**
         * Returns the item count.
         *
         * @return the int value
         */
        public int getItemCount() {
            return 4;
        }
    }
}
