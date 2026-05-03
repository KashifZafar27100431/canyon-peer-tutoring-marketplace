/*
 * TutorHomeSessionsAdapter.java
 *
 * Purpose: Renders today's tutor sessions on tutor home screen
 * Layer:   Adapter
 * Pattern: ListAdapter + DiffUtil
 *
 * User Stories: US-15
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

import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.ItemTodaySessionCardBinding;
import com.canyon.tutoring.model.Session;
import com.canyon.tutoring.util.AvatarUtils;

import java.util.Objects;

/**
 * Adapter for tutor home today sessions cards.
 */
public class TutorHomeSessionsAdapter extends ListAdapter<Session, TutorHomeSessionsAdapter.ViewHolder> {

    /**
     * Listener for home session cards.
     */
    public interface HomeSessionListener {
        /**
         * Opens chat with student.
         *
         * @param session selected session
         */
        void onMessage(Session session);

        /**
         * Opens session detail.
         *
         * @param session selected session
         */
        void onViewDetail(Session session);
    }

    private static final DiffUtil.ItemCallback<Session> DIFF =
            new DiffUtil.ItemCallback<Session>() {
                @Override
                /**
                 * Are items the same and returns the result.
                 *
                 * @param oldItem the oldItem value
                 * @param newItem the newItem value
                 * @return the boolean value
                 */
                public boolean areItemsTheSame(@NonNull Session oldItem, @NonNull Session newItem) {
                    return Objects.equals(oldItem.getStableSessionIdentity(),
                            newItem.getStableSessionIdentity());
                }

                @Override
                /**
                 * Are contents the same and returns the result.
                 *
                 * @param oldItem the oldItem value
                 * @param newItem the newItem value
                 * @return the boolean value
                 */
                public boolean areContentsTheSame(@NonNull Session oldItem, @NonNull Session newItem) {
                    return Objects.equals(oldItem.getStudentDisplayName(), newItem.getStudentDisplayName())
                            && Objects.equals(oldItem.getScheduledAt(), newItem.getScheduledAt())
                            && oldItem.getDurationMinutes() == newItem.getDurationMinutes()
                            && Objects.equals(oldItem.getSubject(), newItem.getSubject())
                            && Objects.equals(oldItem.getStatus(), newItem.getStatus());
                }
            };

    /**
     * Holds the listener value.
     */
    private final HomeSessionListener listener;

    /**
     * Creates adapter instance.
     *
     * @param listener event listener
     */
    public TutorHomeSessionsAdapter(@NonNull HomeSessionListener listener) {
        super(DIFF);
        this.listener = listener;
    }

    /**
     * Creates a ViewHolder for the tutor home session card.
     *
     * @param parent parent container for the row
     * @param viewType adapter view type for the row
     * @return a new {@link ViewHolder}
     */
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTodaySessionCardBinding binding = ItemTodaySessionCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    /**
     * Binds a home session item for the given adapter position.
     *
     * @param holder row holder to update
     * @param position adapter position to bind
     */
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    /**
     * View holder for home today session card.
     */
    class ViewHolder extends RecyclerView.ViewHolder {
        /** Binding instance for tutor home session item views. */
        /**
         * Holds the binding value.
         */
        private final ItemTodaySessionCardBinding binding;

        ViewHolder(@NonNull ItemTodaySessionCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull Session session) {
            String displayName = session.getStudentDisplayName();
            String initials = session.getStudentInitials();
            if (initials == null || initials.trim().isEmpty()) {
                initials = "S";
            }

            binding.tvSessionStudentName.setText(displayName);
            binding.tvSessionAvatar.setText(initials);
            if (binding.tvSessionAvatar.getBackground() != null) {
                binding.tvSessionAvatar.getBackground().mutate().setTint(
                        AvatarUtils.getAvatarColor(displayName));
            }

            String subject = session.getSubject() != null
                    ? session.getSubject()
                    : binding.getRoot().getContext().getString(R.string.general_subject);
            binding.tvSessionSubject.setText(subject);

            String timeRange = binding.getRoot().getContext().getString(
                    R.string.session_time_range_format,
                    session.getFormattedTime(),
                    session.getFormattedEndTime());
            binding.tvSessionDateTime.setText(session.getFormattedDate() + " • " + timeRange);

            binding.getRoot().setOnClickListener(v -> listener.onViewDetail(session));
            binding.btnSessionChat.setOnClickListener(v -> listener.onMessage(session));
        }
    }
}
