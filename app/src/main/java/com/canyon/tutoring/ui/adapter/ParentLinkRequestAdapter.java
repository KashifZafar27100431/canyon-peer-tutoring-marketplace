/*
 * ParentLinkRequestAdapter.java
 *
 * Purpose: Displays pending parent link requests for students
 * Layer:   Adapter
 * Pattern: RecyclerView Adapter
 */
package com.canyon.tutoring.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.canyon.tutoring.databinding.ItemParentLinkRequestBinding;
import com.canyon.tutoring.model.ParentLinkRequest;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for student parent-link request rows.
 */
public class ParentLinkRequestAdapter extends RecyclerView.Adapter<ParentLinkRequestAdapter.ViewHolder> {

    public interface Listener {
        void onAccept(ParentLinkRequest request);

        void onReject(ParentLinkRequest request);
    }

    private final Listener listener;
    private List<ParentLinkRequest> items = new ArrayList<>();

    public ParentLinkRequestAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submitList(List<ParentLinkRequest> requests) {
        items = requests != null ? new ArrayList<>(requests) : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemParentLinkRequestBinding binding = ItemParentLinkRequestBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(items.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemParentLinkRequestBinding binding;

        ViewHolder(@NonNull ItemParentLinkRequestBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull ParentLinkRequest item, Listener listener) {
            binding.tvParentName.setText(item.getParentName() != null ? item.getParentName() : "");
            binding.tvParentEmail.setText(item.getParentEmail() != null ? item.getParentEmail() : "");
            binding.btnAccept.setOnClickListener(v -> {
                if (listener != null) listener.onAccept(item);
            });
            binding.btnReject.setOnClickListener(v -> {
                if (listener != null) listener.onReject(item);
            });
        }
    }
}
