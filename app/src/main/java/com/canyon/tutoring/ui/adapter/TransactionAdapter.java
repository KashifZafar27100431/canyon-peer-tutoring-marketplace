/*
 * TransactionAdapter.java
 *
 * Purpose: Displays financial transaction items with type-based color coding
 * Layer:   Adapter
 * Pattern: ListAdapter with DiffUtil
 *
 * User Stories: US-08
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.ItemTransactionBinding;
import com.canyon.tutoring.model.Transaction;

/**
 * ListAdapter for displaying transaction items with colored icon circles,
 * description, date, and signed amount text.
 */
public class TransactionAdapter extends ListAdapter<Transaction, TransactionAdapter.TransactionViewHolder> {
    public interface Listener {
        void onTransactionClick(@NonNull Transaction transaction);
    }

    private final Listener listener;

    /** DiffUtil callback for comparing Transaction items by transactionId. */
    private static final DiffUtil.ItemCallback<Transaction> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Transaction>() {
                @Override
                public boolean areItemsTheSame(@NonNull Transaction oldItem,
                                               @NonNull Transaction newItem) {
                    return oldItem.getTransactionId() != null
                            && oldItem.getTransactionId().equals(newItem.getTransactionId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull Transaction oldItem,
                                                  @NonNull Transaction newItem) {
                    return oldItem.equals(newItem);
                }
            };

    /**
     * Constructs a TransactionAdapter.
     */
    public TransactionAdapter() {
        this(null);
    }

    public TransactionAdapter(Listener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    /**
     * Creates a new ViewHolder by inflating the transaction layout.
     *
     * @param parent   the parent ViewGroup
     * @param viewType the view type (unused)
     * @return a new TransactionViewHolder
     */
    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTransactionBinding binding = ItemTransactionBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new TransactionViewHolder(binding);
    }

    /**
     * Binds transaction data to the ViewHolder at the given position.
     *
     * @param holder   the ViewHolder to bind
     * @param position the adapter position
     */
    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        Transaction item = getItem(position);
        holder.bind(item);
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onTransactionClick(item);
            }
        });
    }

    /** ViewHolder for transaction items using ViewBinding. */
    /**
     * Represents the TransactionViewHolder component.
     */
    static class TransactionViewHolder extends RecyclerView.ViewHolder {

        /** Binding instance for `item_transaction.xml` views. */
        /**
         * Holds the binding value.
         */
        private final ItemTransactionBinding binding;

        /**
         * Constructs a TransactionViewHolder with the given binding.
         *
         * @param binding the ViewBinding for the transaction layout
         */
        TransactionViewHolder(@NonNull ItemTransactionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        /**
         * Binds a Transaction to the views in this ViewHolder.
         *
         * @param transaction the transaction to display
         */
        void bind(@NonNull Transaction transaction) {
            boolean isCredit = transaction.isCredit();

            // Icon circle color
            int iconBgColor = isCredit ? R.color.colorSuccessBg : R.color.colorErrorBg;
            int iconColor = isCredit ? R.color.colorSuccess : R.color.colorError;
            binding.ivIcon.setBackgroundTintList(
                    ContextCompat.getColorStateList(binding.getRoot().getContext(), iconBgColor));
            binding.ivIcon.setImageTintList(
                    ContextCompat.getColorStateList(binding.getRoot().getContext(), iconColor));

            // Icon drawable based on type
            int iconRes = isCredit ? R.drawable.ic_credit : R.drawable.ic_debit;
            binding.ivIcon.setImageResource(iconRes);

            // Description and date
            binding.tvDescription.setText(transaction.getDescription() != null
                    ? transaction.getDescription() : "");
            binding.tvDate.setText(transaction.getFormattedDate());

            // Amount with color
            binding.tvAmount.setText(transaction.getFormattedAmount());
            int amountColor = isCredit ? R.color.colorSuccess : R.color.colorError;
            binding.tvAmount.setTextColor(
                    ContextCompat.getColor(binding.getRoot().getContext(), amountColor));
        }
    }
}
