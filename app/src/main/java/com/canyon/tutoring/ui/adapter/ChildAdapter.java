/*
 * ChildAdapter.java
 *
 * Purpose: Displays child items for the parent's linked children list
 * Layer:   Adapter
 * Pattern: ListAdapter with DiffUtil
 *
 * User Stories: US-11
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.canyon.tutoring.databinding.ItemChildBinding;
import com.canyon.tutoring.model.Child;

/**
 * ListAdapter for displaying child items with name, email, and activity action.
 */
public class ChildAdapter extends ListAdapter<Child, ChildAdapter.ChildViewHolder> {
    /** Optional click callback for row taps. */
    public interface OnChildClickListener {
        void onClick(Child child);
    }

    private final OnChildClickListener listener;

    /** DiffUtil callback for comparing Child items by childId. */
    private static final DiffUtil.ItemCallback<Child> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Child>() {
                @Override
                public boolean areItemsTheSame(@NonNull Child oldItem,
                                               @NonNull Child newItem) {
                    return oldItem.getChildId() != null
                            && oldItem.getChildId().equals(newItem.getChildId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull Child oldItem,
                                                  @NonNull Child newItem) {
                    return oldItem.equals(newItem);
                }
            };

    /**
     * Constructs a ChildAdapter.
     */
    public ChildAdapter() {
        this(null);
    }

    /**
     * Constructs a ChildAdapter with optional click listener.
     */
    public ChildAdapter(OnChildClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    /**
     * Creates a new ViewHolder by inflating the child layout.
     *
     * @param parent   the parent ViewGroup
     * @param viewType the view type (unused)
     * @return a new ChildViewHolder
     */
    @NonNull
    @Override
    public ChildViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemChildBinding binding = ItemChildBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ChildViewHolder(binding);
    }

    /**
     * Binds child data to the ViewHolder at the given position.
     *
     * @param holder   the ViewHolder to bind
     * @param position the adapter position
     */
    @Override
    public void onBindViewHolder(@NonNull ChildViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    /** ViewHolder for child items using ViewBinding. */
    /**
     * Represents the ChildViewHolder component.
     */
    static class ChildViewHolder extends RecyclerView.ViewHolder {

        /** Binding instance for `item_child.xml` views. */
        /**
         * Holds the binding value.
         */
        private final ItemChildBinding binding;

        /**
         * Constructs a ChildViewHolder with the given binding.
         *
         * @param binding the ViewBinding for the child layout
         */
        ChildViewHolder(@NonNull ItemChildBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        /**
         * Binds a Child to the views in this ViewHolder.
         *
         * @param child the child to display
         */
        void bind(@NonNull Child child, OnChildClickListener listener) {
            // Name and email
            binding.tvChildName.setText(child.getFullName());
            String email = child.getEmail() != null ? child.getEmail().trim() : "";
            binding.tvChildEmail.setText(email);

            binding.btnViewActivity.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onClick(child);
                }
            });
        }
    }
}
