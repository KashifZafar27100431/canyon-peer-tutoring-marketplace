/*
 * NotificationAdapter.java
 *
 * Purpose: Displays in-app notification items with unread indicators
 * Layer:   Adapter
 * Pattern: ListAdapter with DiffUtil
 *
 * User Stories: US-10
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

import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.ItemNotificationBinding;
import com.canyon.tutoring.model.Notification;

/**
 * ListAdapter for displaying notification items with icon, title,
 * body, timestamp, and an unread indicator dot.
 */
public class NotificationAdapter extends ListAdapter<Notification, NotificationAdapter.NotificationViewHolder> {

    /** DiffUtil callback for comparing Notification items by notificationId. */
    private static final DiffUtil.ItemCallback<Notification> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Notification>() {
                @Override
                public boolean areItemsTheSame(@NonNull Notification oldItem,
                                               @NonNull Notification newItem) {
                    return oldItem.getNotificationId() != null
                            && oldItem.getNotificationId().equals(newItem.getNotificationId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull Notification oldItem,
                                                  @NonNull Notification newItem) {
                    return oldItem.equals(newItem);
                }
            };

    /**
     * Constructs a NotificationAdapter.
     */
    public NotificationAdapter() {
        super(DIFF_CALLBACK);
    }

    /**
     * Creates a new ViewHolder by inflating the notification layout.
     *
     * @param parent   the parent ViewGroup
     * @param viewType the view type (unused)
     * @return a new NotificationViewHolder
     */
    @NonNull
    @Override
    public NotificationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemNotificationBinding binding = ItemNotificationBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new NotificationViewHolder(binding);
    }

    /**
     * Binds notification data to the ViewHolder at the given position.
     *
     * @param holder   the ViewHolder to bind
     * @param position the adapter position
     */
    @Override
    public void onBindViewHolder(@NonNull NotificationViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    /** ViewHolder for notification items using ViewBinding. */
    /**
     * Represents the NotificationViewHolder component.
     */
    static class NotificationViewHolder extends RecyclerView.ViewHolder {

        /** Binding instance for `item_notification.xml` views. */
        /**
         * Holds the binding value.
         */
        private final ItemNotificationBinding binding;

        /**
         * Constructs a NotificationViewHolder with the given binding.
         *
         * @param binding the ViewBinding for the notification layout
         */
        NotificationViewHolder(@NonNull ItemNotificationBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        /**
         * Binds a Notification to the views in this ViewHolder.
         *
         * @param notification the notification to display
         */
        void bind(@NonNull Notification notification) {
            // Icon based on notification type
            int iconRes = getIconForType(notification.getType());
            binding.ivNotificationIcon.setImageResource(iconRes);

            // Title and body
            binding.tvTitle.setText(notification.getTitle() != null
                    ? notification.getTitle() : "");
            binding.tvBody.setText(notification.getBody() != null
                    ? notification.getBody() : "");

            // Timestamp
            binding.tvTimestamp.setText(notification.getFormattedDate());

            // Unread indicator dot
            binding.viewUnreadDot.setVisibility(
                    notification.isRead() ? View.GONE : View.VISIBLE);
        }

        /**
         * Returns the appropriate icon resource for a notification type.
         *
         * @param type the notification type string
         * @return the drawable resource ID
         */
        private int getIconForType(String type) {
            if (type == null) return R.drawable.ic_notification;
            switch (type) {
                case "session":
                case "session_request":
                case "session_confirmed":
                case "session_cancelled":
                case "session_reminder":
                    return R.drawable.ic_calendar;
                case "message":
                    return R.drawable.ic_message;
                case "payment":
                    return R.drawable.ic_wallet;
                case "review":
                    return R.drawable.ic_star;
                default:
                    return R.drawable.ic_notification;
            }
        }
    }
}
