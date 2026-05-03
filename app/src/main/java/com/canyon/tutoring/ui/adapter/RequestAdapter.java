/*
 * RequestAdapter.java
 *
 * Purpose: Displays pending session requests with accept/decline actions
 * Layer:   Adapter
 * Pattern: ListAdapter with DiffUtil
 *
 * User Stories: US-06
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.canyon.tutoring.databinding.ItemRequestPendingBinding;
import com.canyon.tutoring.model.Session;
import com.canyon.tutoring.util.AvatarUtils;

import java.util.Locale;

/**
 * ListAdapter for displaying pending session requests with student details,
 * proposed schedule, offered rate, and accept/decline action buttons.
 */
public class RequestAdapter extends ListAdapter<Session, RequestAdapter.RequestViewHolder> {

    /** DiffUtil callback for comparing Session items by sessionId. */
    private static final DiffUtil.ItemCallback<Session> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Session>() {
                @Override
                public boolean areItemsTheSame(@NonNull Session oldItem,
                                               @NonNull Session newItem) {
                    return oldItem.getSessionId() != null
                            && oldItem.getSessionId().equals(newItem.getSessionId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull Session oldItem,
                                                  @NonNull Session newItem) {
                    return oldItem.equals(newItem);
                }
            };

    /** Listener interface for request card interactions. */
    /**
     * Defines the listener contract.
     */
    public interface Listener {
        /** Called when the accept button is clicked. */
        void onAcceptClick(Session session);

        /** Called when the decline button is clicked. */
        void onDeclineClick(Session session);
    }

    /**
     * Holds the listener value.
     */
    private final Listener listener;

    /**
     * Constructs a RequestAdapter with the given listener.
     *
     * @param listener the callback for accept/decline actions
     */
    public RequestAdapter(@NonNull Listener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    /**
     * Creates a new ViewHolder by inflating the request pending layout.
     *
     * @param parent   the parent ViewGroup
     * @param viewType the view type (unused)
     * @return a new RequestViewHolder
     */
    @NonNull
    @Override
    public RequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemRequestPendingBinding binding = ItemRequestPendingBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new RequestViewHolder(binding);
    }

    /**
     * Binds request data to the ViewHolder at the given position.
     *
     * @param holder   the ViewHolder to bind
     * @param position the adapter position
     */
    @Override
    public void onBindViewHolder(@NonNull RequestViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    /** ViewHolder for request card items using ViewBinding. */
    /**
     * Represents the RequestViewHolder component.
     */
    class RequestViewHolder extends RecyclerView.ViewHolder {

        /** Binding instance for `item_request_pending.xml` views. */
        /**
         * Holds the binding value.
         */
        private final ItemRequestPendingBinding binding;

        /**
         * Constructs a RequestViewHolder with the given binding.
         *
         * @param binding the ViewBinding for the request pending layout
         */
        RequestViewHolder(@NonNull ItemRequestPendingBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        /**
         * Binds a Session request to the views in this ViewHolder.
         *
         * @param session the session request to display
         */
        void bind(@NonNull Session session) {
            // Student avatar initials
            String studentName = session.getStudentName() != null
                    ? session.getStudentName() : "";
            String initials = getInitials(studentName);
            AvatarUtils.setupAvatar(
                    binding.getRoot().getContext(),
                    binding.tvStudentInitials,
                    studentName,
                    initials);

            // Student name and subject
            binding.tvStudentName.setText(studentName);
            binding.tvSubject.setText(session.getSubject());

            // Date and time
            binding.tvDateTime.setText(session.getFormattedDateTime());

            // Rate
            binding.tvRate.setText(String.format(Locale.US, "$%.0f/hr",
                    session.getHourlyRate()));

            // Notes (if available)
            if (session.getNotes() != null && !session.getNotes().isEmpty()) {
                binding.tvNotes.setVisibility(View.VISIBLE);
                binding.tvNotes.setText(session.getNotes());
            } else {
                binding.tvNotes.setVisibility(View.GONE);
            }

            // Action buttons
            // binding.btnAccept.setOnClickListener(v -> listener.onAcceptClick(session));
            // binding.btnDecline.setOnClickListener(v -> listener.onDeclineClick(session));

            boolean isPending = "pending".equals(session.getStatus());
            binding.btnAccept.setVisibility(isPending ? View.VISIBLE : View.GONE);
            binding.btnDecline.setVisibility(isPending ? View.VISIBLE : View.GONE);

            binding.btnAccept.setOnClickListener(v -> {
                if (isPending && listener != null) listener.onAcceptClick(session);
            });
            binding.btnDecline.setOnClickListener(v -> {
                if (isPending && listener != null) listener.onDeclineClick(session);
            });
        }

        /**
         * Extracts initials from a full name string.
         *
         * @param name the full name
         * @return uppercase initials
         */
        private String getInitials(String name) {
            if (name == null || name.isEmpty()) return "";
            String[] parts = name.trim().split("\\s+");
            StringBuilder sb = new StringBuilder();
            if (parts.length > 0 && !parts[0].isEmpty()) {
                sb.append(parts[0].charAt(0));
            }
            if (parts.length > 1 && !parts[parts.length - 1].isEmpty()) {
                sb.append(parts[parts.length - 1].charAt(0));
            }
            return sb.toString().toUpperCase();
        }
    }
}
