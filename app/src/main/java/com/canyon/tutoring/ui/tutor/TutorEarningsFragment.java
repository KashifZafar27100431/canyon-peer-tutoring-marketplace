/*
 * TutorEarningsFragment.java
 *
 * Purpose: Displays tutor earnings summary and transaction history
 * Layer:   Fragment
 * Pattern: MVVM
 *
 * User Stories: US-21, US-22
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
import com.canyon.tutoring.databinding.FragmentTutorEarningsBinding;
import com.canyon.tutoring.ui.adapter.TransactionAdapter;
import com.canyon.tutoring.util.CurrencyUtils;
import com.canyon.tutoring.viewmodel.TutorEarningsViewModel;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * Fragment displaying tutor earnings overview (total, weekly, monthly)
 * and a transaction history list.
 */
public class TutorEarningsFragment extends Fragment {

    /** ViewBinding reference for this fragment layout. */
    /**
     * Holds the binding value.
     */
    private FragmentTutorEarningsBinding binding;
    /**
     * Holds the viewModel value.
     */
    private TutorEarningsViewModel viewModel;
    /**
     * Stores the adapter instance.
     */
    private TransactionAdapter adapter;

    /** {@inheritDoc} */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentTutorEarningsBinding.inflate(inflater, container, false);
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
        viewModel = new ViewModelProvider(this).get(TutorEarningsViewModel.class);

        setupRecyclerView();
        observeViewModel();

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            viewModel.loadEarnings(user.getUid());
            viewModel.listenToBalance(user.getUid());
        }
    }

    /**
     * Sets up the transactions RecyclerView.
     */
    private void setupRecyclerView() {
        adapter = new TransactionAdapter();
        binding.rvTransactions.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvTransactions.setAdapter(adapter);
    }

    /**
     * Observes ViewModel LiveData and updates the UI.
     */
    private void observeViewModel() {
        viewModel.getTransactions().observe(getViewLifecycleOwner(), transactions -> {
            boolean empty = transactions == null || transactions.isEmpty();
            binding.rvTransactions.setVisibility(empty ? View.GONE : View.VISIBLE);
            binding.layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            if (!empty) {
                adapter.submitList(transactions);
            }
        });

        viewModel.getLiveWalletBalance().observe(getViewLifecycleOwner(), balance ->
                binding.tvTotalEarnings.setText(formatCurrency(balance)));

        viewModel.getThisWeekEarnings().observe(getViewLifecycleOwner(), week ->
                binding.tvThisWeek.setText(formatCurrency(week)));

        viewModel.getThisMonthEarnings().observe(getViewLifecycleOwner(), month ->
                binding.tvThisMonth.setText(formatCurrency(month)));

        viewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                Snackbar.make(binding.getRoot(),
                        getString(R.string.error_generic), Snackbar.LENGTH_LONG).show();
            }
        });
    }

    /**
     * Formats a double value as a USD currency string using CurrencyUtils.
     *
     * @param amount the amount to format
     * @return formatted currency string
     */
    private String formatCurrency(Double amount) {
        if (amount == null) return CurrencyUtils.formatCurrency(0.0);
        return CurrencyUtils.formatCurrency(amount);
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
