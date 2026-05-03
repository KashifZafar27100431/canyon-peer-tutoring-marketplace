package com.canyon.tutoring.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.canyon.tutoring.databinding.ItemAdvisorLinkRequestBinding;
import com.canyon.tutoring.model.AdvisorLinkRequest;

import java.util.ArrayList;
import java.util.List;

public class AdvisorLinkRequestAdapter extends RecyclerView.Adapter<AdvisorLinkRequestAdapter.ViewHolder> {

    public interface Listener {
        void onAccept(AdvisorLinkRequest request);

        void onReject(AdvisorLinkRequest request);
    }

    private final Listener listener;
    private List<AdvisorLinkRequest> items = new ArrayList<>();

    public AdvisorLinkRequestAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submitList(List<AdvisorLinkRequest> requests) {
        items = requests != null ? new ArrayList<>(requests) : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemAdvisorLinkRequestBinding binding = ItemAdvisorLinkRequestBinding.inflate(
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
        private final ItemAdvisorLinkRequestBinding binding;

        ViewHolder(@NonNull ItemAdvisorLinkRequestBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull AdvisorLinkRequest item, Listener listener) {
            binding.tvAdvisorName.setText(item.getAdvisorName() != null ? item.getAdvisorName() : "");
            binding.tvAdvisorEmail.setText(item.getAdvisorEmail() != null ? item.getAdvisorEmail() : "");
            binding.btnAccept.setOnClickListener(v -> {
                if (listener != null) listener.onAccept(item);
            });
            binding.btnReject.setOnClickListener(v -> {
                if (listener != null) listener.onReject(item);
            });
        }
    }
}
