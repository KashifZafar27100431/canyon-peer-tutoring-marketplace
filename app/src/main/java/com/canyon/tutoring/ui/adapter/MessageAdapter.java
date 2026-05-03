/*
 * MessageAdapter.java
 *
 * Purpose: Displays chat messages with distinct sent/received bubble layouts
 * Layer:   Adapter
 * Pattern: ListAdapter with DiffUtil
 *
 * User Stories: US-09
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

import com.canyon.tutoring.databinding.ItemMessageReceivedBinding;
import com.canyon.tutoring.databinding.ItemMessageSentBinding;
import com.canyon.tutoring.model.Message;

import java.util.Objects;

/**
 * ListAdapter for displaying chat messages with two view types:
 * sent messages (right-aligned) and received messages (left-aligned).
 */
public class MessageAdapter extends ListAdapter<Message, RecyclerView.ViewHolder> {
    /**
     * Listener for message long-press interactions.
     */
    public interface Listener {
        void onMessageLongPress(@NonNull Message message);
    }

    /** View type constant for sent messages. */
    /**
     * Holds the VIEW_TYPE_SENT value.
     */
    public static final int VIEW_TYPE_SENT = 0;

    /** View type constant for received messages. */
    /**
     * Holds the VIEW_TYPE_RECEIVED value.
     */
    public static final int VIEW_TYPE_RECEIVED = 1;

    /** DiffUtil callback for comparing Message items by messageId. */
    private static final DiffUtil.ItemCallback<Message> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Message>() {
                @Override
                public boolean areItemsTheSame(@NonNull Message oldItem,
                                               @NonNull Message newItem) {
                    String oldKey = oldItem.getMessageId();
                    String newKey = newItem.getMessageId();
                    if (oldKey != null && !oldKey.trim().isEmpty()
                        && newKey != null && !newKey.trim().isEmpty()) {
                    return oldKey.equals(newKey);
                    }

                    return Objects.equals(oldItem.getSenderId(), newItem.getSenderId())
                        && Objects.equals(oldItem.getSentAt(), newItem.getSentAt())
                        && Objects.equals(oldItem.getContent(), newItem.getContent());
                }

                @Override
                public boolean areContentsTheSame(@NonNull Message oldItem,
                                                  @NonNull Message newItem) {
                    return Objects.equals(oldItem.getSenderId(), newItem.getSenderId())
                        && Objects.equals(oldItem.getSenderName(), newItem.getSenderName())
                        && Objects.equals(oldItem.getContent(), newItem.getContent())
                        && Objects.equals(oldItem.getType(), newItem.getType())
                        && Objects.equals(oldItem.getImageUrl(), newItem.getImageUrl())
                        && Objects.equals(oldItem.getSentAt(), newItem.getSentAt())
                        && oldItem.isRead() == newItem.isRead();
                }
            };

    /**
     * Holds the currentUserId value.
     */
    private final String currentUserId;
    private final Listener listener;

    /**
     * Constructs a MessageAdapter with the given current user ID.
     *
     * @param currentUserId the ID of the currently signed-in user,
     *                      used to determine sent vs. received view type
     */
    public MessageAdapter(@NonNull String currentUserId) {
        this(currentUserId, null);
    }

    /**
     * Constructs a MessageAdapter with optional message interaction listener.
     *
     * @param currentUserId the ID of the currently signed-in user
     * @param listener optional listener for long-press actions
     */
    public MessageAdapter(@NonNull String currentUserId, Listener listener) {
        super(DIFF_CALLBACK);
        this.currentUserId = currentUserId;
        this.listener = listener;
    }

    /**
     * Returns the view type for the message at the given position.
     *
     * @param position the adapter position
     * @return VIEW_TYPE_SENT if the message sender matches currentUserId,
     *         VIEW_TYPE_RECEIVED otherwise
     */
    @Override
    public int getItemViewType(int position) {
        Message message = getItem(position);
        if (message.getSenderId() != null
                && message.getSenderId().equals(currentUserId)) {
            return VIEW_TYPE_SENT;
        }
        return VIEW_TYPE_RECEIVED;
    }

    /**
     * Creates a new ViewHolder by inflating the appropriate sent or received layout.
     *
     * @param parent   the parent ViewGroup
     * @param viewType VIEW_TYPE_SENT or VIEW_TYPE_RECEIVED
     * @return a new SentViewHolder or ReceivedViewHolder
     */
    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == VIEW_TYPE_SENT) {
            ItemMessageSentBinding binding =
                    ItemMessageSentBinding.inflate(inflater, parent, false);
            return new SentViewHolder(binding);
        } else {
            ItemMessageReceivedBinding binding =
                    ItemMessageReceivedBinding.inflate(inflater, parent, false);
            return new ReceivedViewHolder(binding);
        }
    }

    /**
     * Binds message data to the appropriate ViewHolder type.
     *
     * @param holder   the ViewHolder to bind
     * @param position the adapter position
     */
    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Message message = getItem(position);
        if (holder instanceof SentViewHolder) {
            ((SentViewHolder) holder).bind(message);
        } else if (holder instanceof ReceivedViewHolder) {
            ((ReceivedViewHolder) holder).bind(message);
        }
        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                listener.onMessageLongPress(message);
                return true;
            }
            return false;
        });
    }

    /** ViewHolder for sent message bubbles using ViewBinding. */
    /**
     * Represents the SentViewHolder component.
     */
    static class SentViewHolder extends RecyclerView.ViewHolder {

        /** Binding instance for sent message bubble views. */
        /**
         * Holds the binding value.
         */
        private final ItemMessageSentBinding binding;

        /**
         * Constructs a SentViewHolder with the given binding.
         *
         * @param binding the ViewBinding for the sent message layout
         */
        SentViewHolder(@NonNull ItemMessageSentBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        /**
         * Binds a sent Message to the views in this ViewHolder.
         *
         * @param message the message to display
         */
        void bind(@NonNull Message message) {
            binding.tvMessage.setText(message.getContent() != null
                    ? message.getContent() : "");
            binding.tvTime.setText(message.getFormattedTime());
        }
    }

    /** ViewHolder for received message bubbles using ViewBinding. */
    /**
     * Represents the ReceivedViewHolder component.
     */
    static class ReceivedViewHolder extends RecyclerView.ViewHolder {

        /** Binding instance for received message bubble views. */
        /**
         * Holds the binding value.
         */
        private final ItemMessageReceivedBinding binding;

        /**
         * Constructs a ReceivedViewHolder with the given binding.
         *
         * @param binding the ViewBinding for the received message layout
         */
        ReceivedViewHolder(@NonNull ItemMessageReceivedBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        /**
         * Binds a received Message to the views in this ViewHolder.
         *
         * @param message the message to display
         */
        void bind(@NonNull Message message) {
            binding.tvMessage.setText(message.getContent() != null
                    ? message.getContent() : "");
            binding.tvTime.setText(message.getFormattedTime());
        }
    }
}
