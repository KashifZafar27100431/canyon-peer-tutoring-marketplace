/*
 * StudentWalletFragment.java
 *
 * Purpose: Display student wallet balance and transaction history
 * Layer:   Fragment
 * Pattern: MVVM
 *
 * User Stories: US-10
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
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.FragmentStudentWalletBinding;
import com.canyon.tutoring.ui.adapter.TransactionAdapter;
import com.canyon.tutoring.util.CurrencyUtils;
import com.canyon.tutoring.viewmodel.WalletViewModel;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * Fragment displaying the student wallet with current balance
 * and a scrollable list of recent transactions.
 */
public class StudentWalletFragment extends Fragment {

    /** ViewBinding reference for this fragment layout. */
    /**
     * Holds the binding value.
     */
    private FragmentStudentWalletBinding binding;
    /**
     * Holds the viewModel value.
     */
    private WalletViewModel viewModel;
    /**
     * Stores the transactionAdapter instance.
     */
    private TransactionAdapter transactionAdapter;
    /**
     * Holds the currentUserId value.
     */
    private String currentUserId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentStudentWalletBinding.inflate(inflater, container, false);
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
        viewModel = new ViewModelProvider(this).get(WalletViewModel.class);
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        currentUserId = currentUser != null ? currentUser.getUid() : "";
        setupUI();
        observeViewModel();
        if (!currentUserId.isEmpty()) {
            viewModel.listenToBalance(currentUserId);
            viewModel.loadWallet(currentUserId);
        }
    }

    /**
     * Initializes the transaction RecyclerView, adapter, and top-up button.
     */
    private void setupUI() {
        transactionAdapter = new TransactionAdapter(transaction -> {
            if (transaction == null || transaction.getTransactionId() == null) return;
            Bundle args = new Bundle();
            args.putString("transactionId", transaction.getTransactionId());
            Navigation.findNavController(binding.getRoot())
                    .navigate(R.id.receiptDetailFragment, args);
        });
        binding.rvTransactions.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvTransactions.setAdapter(transactionAdapter);
        binding.btnAddFunds.setOnClickListener(v -> showTopUpDialog());
    }

    /**
     * Shows a dialog for the student to select a top-up amount.
     */
    private void showTopUpDialog() {
        String[] options = {"$10", "$25", "$50", "$100"};
        double[] amounts = {10.0, 25.0, 50.0, 100.0};
        new AlertDialog.Builder(requireContext())
                .setTitle(getString(R.string.top_up))
                .setItems(options, (dialog, which) -> {
                    if (!currentUserId.isEmpty()) {
                        viewModel.topUp(currentUserId, amounts[which]);
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    /**
     * Observes balance and transactions LiveData from the ViewModel.
     */
    private void observeViewModel() {
        viewModel.getBalance().observe(getViewLifecycleOwner(), balance -> {
            if (balance != null) {
                binding.tvBalance.setText(CurrencyUtils.formatCurrency(balance));
            }
        });

        viewModel.getTransactions().observe(getViewLifecycleOwner(), transactions -> {
            boolean empty = transactions == null || transactions.isEmpty();
            binding.rvTransactions.setVisibility(empty ? View.GONE : View.VISIBLE);
            binding.layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            if (!empty) {
                transactionAdapter.submitList(transactions);
            }
        });

        viewModel.isLoading().observe(getViewLifecycleOwner(), loading -> {
            // no shimmer view in this layout; loading state is implicit
        });

        viewModel.getError().observe(getViewLifecycleOwner(), err -> {
            if (err != null) {
                showError();
            }
        });

        viewModel.getActionSuccess().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null && binding != null) {
                Snackbar.make(binding.getRoot(), msg, Snackbar.LENGTH_SHORT).show();
            }
        });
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
