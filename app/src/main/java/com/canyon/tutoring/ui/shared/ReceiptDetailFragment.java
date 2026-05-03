package com.canyon.tutoring.ui.shared;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.FragmentReceiptDetailBinding;
import com.canyon.tutoring.model.Receipt;
import com.canyon.tutoring.util.CurrencyUtils;
import com.canyon.tutoring.viewmodel.ReceiptViewModel;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;

import java.text.SimpleDateFormat;
import java.util.Locale;

/**
 * Shared receipt details screen used by student and tutor wallets.
 */
public class ReceiptDetailFragment extends Fragment {

    private FragmentReceiptDetailBinding binding;
    private ReceiptViewModel viewModel;
    private String transactionId = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentReceiptDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(ReceiptViewModel.class);
        resetPlaceholders();

        if (getArguments() != null) {
            transactionId = getArguments().getString("transactionId", "");
        }
        observe();

        String uid = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid() : "";
        if (uid.isEmpty() || transactionId.isEmpty()) {
            showError(getString(R.string.error_not_found));
            return;
        }
        viewModel.loadReceipt(uid, transactionId);
    }

    private void observe() {
        viewModel.getReceipt().observe(getViewLifecycleOwner(), this::bindReceipt);
        viewModel.isLoading().observe(getViewLifecycleOwner(), loading -> {
            boolean isLoading = loading != null && loading;
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.contentGroup.setVisibility(isLoading ? View.GONE : View.VISIBLE);
        });
        viewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null && !error.trim().isEmpty()) {
                showError(error);
            }
        });
    }

    private void bindReceipt(@Nullable Receipt receipt) {
        if (receipt == null || binding == null) return;
        binding.tvReceiptId.setText(notNull(receipt.getReceiptId()));
        binding.tvTransactionId.setText(notNull(receipt.getTransactionId()));
        binding.tvType.setText(notNull(receipt.getType()));
        binding.tvStatus.setText(notNull(receipt.getStatus()));
        binding.tvAmount.setText(CurrencyUtils.formatCurrency(receipt.getAmount()));
        binding.tvDescription.setText(notNull(receipt.getDescription()));
        binding.tvSessionId.setText(notNull(receipt.getSessionId()));
        if (receipt.getCreatedAt() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("MMM d, yyyy h:mm a", Locale.getDefault());
            binding.tvCreatedAt.setText(sdf.format(receipt.getCreatedAt().toDate()));
        } else {
            binding.tvCreatedAt.setText("-");
        }
    }

    private String notNull(String value) {
        if (value == null) return "-";
        String trimmed = value.trim();
        return trimmed.isEmpty() ? "-" : trimmed;
    }

    private void resetPlaceholders() {
        if (binding == null) return;
        binding.tvReceiptId.setText("-");
        binding.tvTransactionId.setText("-");
        binding.tvType.setText("-");
        binding.tvStatus.setText("-");
        binding.tvAmount.setText("-");
        binding.tvDescription.setText("-");
        binding.tvSessionId.setText("-");
        binding.tvCreatedAt.setText("-");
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
