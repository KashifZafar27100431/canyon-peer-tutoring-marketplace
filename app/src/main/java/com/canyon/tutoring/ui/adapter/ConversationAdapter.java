/*
 * ConversationAdapter.java
 *
 * Purpose: Displays conversation list items with other participant info and unread badge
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
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.ItemConversationBinding;
import com.canyon.tutoring.model.Conversation;
import com.canyon.tutoring.util.AvatarUtils;
import com.canyon.tutoring.util.DateUtils;

import java.util.Objects;

/**
 * ListAdapter for displaying conversation list items showing the other
 * participant's avatar, name, last message, timestamp, and unread badge.
 */
public class ConversationAdapter extends ListAdapter<Conversation, ConversationAdapter.ConversationViewHolder> {

    /** DiffUtil callback for comparing Conversation items by chatId. */
    private static final DiffUtil.ItemCallback<Conversation> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Conversation>() {
                @Override
                public boolean areItemsTheSame(@NonNull Conversation oldItem,
                                               @NonNull Conversation newItem) {
                    String oldKey = oldItem.getChatId();
                    String newKey = newItem.getChatId();
                    if (oldKey != null && !oldKey.trim().isEmpty()
                        && newKey != null && !newKey.trim().isEmpty()) {
                    return oldKey.equals(newKey);
                    }

                    return Objects.equals(oldItem.getParticipants(), newItem.getParticipants())
                        && Objects.equals(oldItem.getCreatedAt(), newItem.getCreatedAt());
                }

                @Override
                public boolean areContentsTheSame(@NonNull Conversation oldItem,
                                                  @NonNull Conversation newItem) {
                    return Objects.equals(oldItem.getLastMessage(), newItem.getLastMessage())
                        && Objects.equals(oldItem.getLastMessageAt(), newItem.getLastMessageAt())
                        && Objects.equals(oldItem.getLastMessageBy(), newItem.getLastMessageBy())
                        && Objects.equals(oldItem.getUnreadCount(), newItem.getUnreadCount())
                        && Objects.equals(oldItem.getParticipantNames(), newItem.getParticipantNames())
                        && Objects.equals(oldItem.getParticipantPhotos(), newItem.getParticipantPhotos());
                }
            };

    /** Listener interface for conversation item interactions. */
    /**
     * Defines the listener contract.
     */
    public interface Listener {
        /** Called when a conversation item is clicked. */
        void onClick(Conversation conversation);
    }

    /**
     * Holds the listener value.
     */
    private final Listener listener;
    /**
     * Holds the currentUserId value.
     */
    private final String currentUserId;

    /**
     * Constructs a ConversationAdapter with the given current user ID and listener.
     *
     * @param currentUserId the ID of the currently signed-in user
     * @param listener      the callback for conversation click events
     */
    public ConversationAdapter(@NonNull String currentUserId, @NonNull Listener listener) {
        super(DIFF_CALLBACK);
        this.currentUserId = currentUserId;
        this.listener = listener;
    }

    /**
     * Creates a new ViewHolder by inflating the conversation layout.
     *
     * @param parent   the parent ViewGroup
     * @param viewType the view type (unused)
     * @return a new ConversationViewHolder
     */
    @NonNull
    @Override
    public ConversationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemConversationBinding binding = ItemConversationBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ConversationViewHolder(binding);
    }

    /**
     * Binds conversation data to the ViewHolder at the given position.
     *
     * @param holder   the ViewHolder to bind
     * @param position the adapter position
     */
    @Override
    public void onBindViewHolder(@NonNull ConversationViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    /** ViewHolder for conversation items using ViewBinding. */
    /**
     * Represents the ConversationViewHolder component.
     */
    class ConversationViewHolder extends RecyclerView.ViewHolder {

        /** Binding instance for conversation list item views. */
        /**
         * Holds the binding value.
         */
        private final ItemConversationBinding binding;

        /**
         * Constructs a ConversationViewHolder with the given binding.
         *
         * @param binding the ViewBinding for the conversation layout
         */
        ConversationViewHolder(@NonNull ItemConversationBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        /**
         * Binds a Conversation to the views in this ViewHolder.
         *
         * @param conversation the conversation to display
         */
        void bind(@NonNull Conversation conversation) {
            String otherName = conversation.getOtherParticipantName(currentUserId);
            String otherId = conversation.getOtherParticipantId(currentUserId);
            if (otherName == null || otherName.trim().isEmpty()) {
                otherName = (otherId != null && !otherId.trim().isEmpty())
                        ? otherId : "Unknown User";
            }
            String otherPhoto = conversation.getOtherParticipantPhoto(currentUserId);

            // Avatar: use Glide if photo URL exists, otherwise show initials
            if (otherPhoto != null && !otherPhoto.isEmpty()) {
                binding.ivAvatar.setVisibility(View.VISIBLE);
                binding.tvInitials.setVisibility(View.GONE);
                Glide.with(binding.getRoot().getContext())
                        .load(otherPhoto)
                        .circleCrop()
                        .placeholder(R.drawable.ic_person)
                        .into(binding.ivAvatar);
            } else {
                binding.ivAvatar.setVisibility(View.GONE);
                binding.tvInitials.setVisibility(View.VISIBLE);
                String initials = getInitials(otherName);
                AvatarUtils.setupAvatar(
                        binding.getRoot().getContext(),
                        binding.tvInitials,
                        otherName,
                        initials);
            }

            // Name and last message
            binding.tvName.setText(otherName);
            binding.tvLastMessage.setText(conversation.getLastMessage() != null
                    ? conversation.getLastMessage() : "");

            // Timestamp
            binding.tvTimestamp.setText(
                    DateUtils.getRelativeTime(conversation.getLastMessageAt()));

            // Unread badge
            int unread = conversation.getUnreadCountForUser(currentUserId);
            if (unread > 0) {
                binding.tvBadge.setVisibility(View.VISIBLE);
                binding.tvBadge.setText(String.valueOf(unread));
            } else {
                binding.tvBadge.setVisibility(View.GONE);
            }

            // Click listener
            binding.getRoot().setOnClickListener(v -> listener.onClick(conversation));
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
