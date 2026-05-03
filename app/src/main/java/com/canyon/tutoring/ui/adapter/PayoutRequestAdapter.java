package com.canyon.tutoring.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.canyon.tutoring.databinding.ItemPayoutRequestBinding;
import com.canyon.tutoring.model.PayoutRequest;

import java.util.Objects;

public class PayoutRequestAdapter
        extends ListAdapter<PayoutRequest, PayoutRequestAdapter.ViewHolder> {

    private static final DiffUtil.ItemCallback<PayoutRequest> DIFF =
            new DiffUtil.ItemCallback<PayoutRequest>() {
                @Override
                public boolean areItemsTheSame(@NonNull PayoutRequest oldItem,
                                               @NonNull PayoutRequest newItem) {
                    return Objects.equals(oldItem.getPayoutRequestId(),
                            newItem.getPayoutRequestId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull PayoutRequest oldItem,
                                                  @NonNull PayoutRequest newItem) {
                    return oldItem.equals(newItem)
                            && Objects.equals(oldItem.getStatus(), newItem.getStatus())
                            && oldItem.getAmount() == newItem.getAmount();
                }
            };

    public PayoutRequestAdapter() {
        super(DIFF);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPayoutRequestBinding binding = ItemPayoutRequestBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemPayoutRequestBinding binding;

        ViewHolder(ItemPayoutRequestBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(PayoutRequest request) {
            binding.tvPayoutAmount.setText(request.getFormattedAmount());
            String method = request.getPayoutMethodLabel() != null
                    ? request.getPayoutMethodLabel() : "Saved payout method";
            String date = request.getFormattedDate();
            binding.tvPayoutMeta.setText(date.isEmpty() ? method : method + " - " + date);
            binding.tvPayoutStatus.setText(request.getDisplayStatus());
        }
    }
}
