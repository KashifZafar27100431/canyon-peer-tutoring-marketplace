/*
 * UserAdminAdapter.java
 *
 * Purpose: Displays user items in the admin user management screen
 * Layer:   Adapter
 * Pattern: ListAdapter with DiffUtil
 *
 * User Stories: US-12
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

import com.canyon.tutoring.databinding.ItemAdminUserBinding;
import com.canyon.tutoring.model.User;
import com.canyon.tutoring.util.AvatarUtils;

/**
 * ListAdapter for displaying user items in the admin management screen
 * with avatar initials, name, email, role chip, and options button.
 */
public class UserAdminAdapter extends ListAdapter<User, UserAdminAdapter.UserViewHolder> {

    /** DiffUtil callback for comparing User items by uid. */
    private static final DiffUtil.ItemCallback<User> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<User>() {
                @Override
                public boolean areItemsTheSame(@NonNull User oldItem,
                                               @NonNull User newItem) {
                    return oldItem.getUid() != null
                            && oldItem.getUid().equals(newItem.getUid());
                }

                @Override
                public boolean areContentsTheSame(@NonNull User oldItem,
                                                  @NonNull User newItem) {
                    return safeEquals(oldItem.getFullName(), newItem.getFullName())
                            && safeEquals(oldItem.getEmail(), newItem.getEmail())
                            && safeEquals(oldItem.getPrimaryRole(), newItem.getPrimaryRole())
                            && oldItem.isActive() == newItem.isActive();
                }

                /**
                 * Safe equals and returns the result.
                 *
                 * @param a the a value
                 * @param b the b value
                 * @return the boolean value
                 */
                private boolean safeEquals(String a, String b) {
                    if (a == null) return b == null;
                    return a.equals(b);
                }
            };

    /** Listener interface for admin user item interactions. */
    /**
     * Defines the listener contract.
     */
    public interface Listener {
        /**
         * Called when the options button is clicked on a user item.
         *
         * @param user       the user whose options were clicked
         * @param anchorView the view to anchor a popup menu to
         */
        void onOptionsClick(User user, View anchorView);
    }

    /**
     * Holds the listener value.
     */
    private final Listener listener;

    /**
     * Constructs a UserAdminAdapter with the given listener.
     *
     * @param listener the callback for options click events
     */
    public UserAdminAdapter(@NonNull Listener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    /**
     * Creates a new ViewHolder by inflating the admin user layout.
     *
     * @param parent   the parent ViewGroup
     * @param viewType the view type (unused)
     * @return a new UserViewHolder
     */
    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemAdminUserBinding binding = ItemAdminUserBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new UserViewHolder(binding);
    }

    /**
     * Binds user data to the ViewHolder at the given position.
     *
     * @param holder   the ViewHolder to bind
     * @param position the adapter position
     */
    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    /** ViewHolder for admin user items using ViewBinding. */
    /**
     * Represents the UserViewHolder component.
     */
    class UserViewHolder extends RecyclerView.ViewHolder {

        /** Binding instance for admin user item views. */
        /**
         * Holds the binding value.
         */
        private final ItemAdminUserBinding binding;

        /**
         * Constructs a UserViewHolder with the given binding.
         *
         * @param binding the ViewBinding for the admin user layout
         */
        UserViewHolder(@NonNull ItemAdminUserBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        /**
         * Binds a User to the views in this ViewHolder.
         *
         * @param user the user to display
         */
        void bind(@NonNull User user) {
            // Avatar initials
            AvatarUtils.setupAvatar(
                    binding.getRoot().getContext(),
                    binding.tvUserInitials,
                    user.getFullName(),
                    user.getInitials());

            // Name and email
            binding.tvUserName.setText(user.getFullName());
            binding.tvUserEmail.setText(user.getEmail() != null ? user.getEmail() : "");

            // Role chip
            String role = user.getPrimaryRole() != null ? user.getPrimaryRole() : "";
            binding.tvRole.setText(capitalizeFirst(role));

            // Options button
            binding.btnOptions.setOnClickListener(v ->
                    listener.onOptionsClick(user, binding.btnOptions));
        }

        /**
         * Capitalizes the first letter of the given string.
         *
         * @param text the input string
         * @return the string with first letter capitalized
         */
        private String capitalizeFirst(String text) {
            if (text == null || text.isEmpty()) return "";
            return text.substring(0, 1).toUpperCase() + text.substring(1);
        }
    }
}
