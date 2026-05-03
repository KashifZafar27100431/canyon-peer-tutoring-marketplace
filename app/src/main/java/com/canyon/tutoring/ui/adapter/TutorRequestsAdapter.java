/*
 * TutorRequestsAdapter.java
 *
 * Purpose: Displays tutor request cards with student details and actions
 * Layer:   Adapter
 * Pattern: ListAdapter + DiffUtil
 *
 * User Stories: US-15, US-16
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
import com.canyon.tutoring.databinding.ItemRequestCardBinding;
import com.canyon.tutoring.model.Session;
import com.canyon.tutoring.util.AvatarUtils;
import com.google.firebase.Timestamp;

import java.util.Locale;
import java.util.Objects;

/**
 * ListAdapter used by tutor requests screen.
 */
public class TutorRequestsAdapter extends ListAdapter<Session, TutorRequestsAdapter.ViewHolder> {

    /**
     * Listener for request interactions.
     */
    public interface RequestActionListener {
        /**
         * Called when a request is accepted.
         *
         * @param session selected session
         */
        void onAccept(Session session);

        /**
         * Called when a request is declined.
         *
         * @param session selected session
         */
        void onDecline(Session session);

        /**
         * Called when user taps the card body to view full details.
         *
         * @param session selected session
         */
        void onViewDetail(Session session);

        /**
         * Called when user wants to preview the student before deciding.
         *
         * @param session selected session
         */
        void onViewStudent(Session session);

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
                    return Objects.equals(oldItem.getStatus(), newItem.getStatus())
                            && Objects.equals(oldItem.getStudentDisplayName(), newItem.getStudentDisplayName())
                            && Objects.equals(oldItem.getSubject(), newItem.getSubject())
                            && Objects.equals(oldItem.getScheduledAt(), newItem.getScheduledAt())
                            && oldItem.getDurationMinutes() == newItem.getDurationMinutes()
                            && Objects.equals(oldItem.getNotes(), newItem.getNotes())
                            && oldItem.getTotalAmount() == newItem.getTotalAmount();
                }
            };

    /**
     * Holds the listener value.
     */
    private final RequestActionListener listener;

    /**
     * Creates adapter instance.
     *
     * @param listener callback listener
     */
    public TutorRequestsAdapter(@NonNull RequestActionListener listener) {
        super(DIFF);
        this.listener = listener;
    }

    /**
     * Creates a ViewHolder for tutor request cards.
     *
     * @param parent parent container for the card view
     * @param viewType adapter view type for the row
     * @return a new {@link ViewHolder}
     */
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemRequestCardBinding binding = ItemRequestCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    /**
     * Binds the request session at the given position.
     *
     * @param holder row holder to update
     * @param position adapter position of the request
     */
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    /**
     * View holder for tutor request card.
     */
    class ViewHolder extends RecyclerView.ViewHolder {
        /** Binding instance for tutor request item views. */
        /**
         * Holds the binding value.
         */
        private final ItemRequestCardBinding binding;

        ViewHolder(@NonNull ItemRequestCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull Session session) {
            String displayName = session.getStudentDisplayName();
            String initials = session.getStudentInitials();
            if (initials == null || initials.trim().isEmpty()) {
                initials = "S";
            }

            binding.tvStudentName.setText(displayName);
            binding.tvStudentInitials.setText(initials);
            int avatarColor = AvatarUtils.getAvatarColor(
                    session.getStudentFirstName() != null
                            ? session.getStudentFirstName()
                            : displayName);
            if (binding.tvStudentInitials.getBackground() != null) {
                binding.tvStudentInitials.getBackground().mutate().setTint(avatarColor);
            }

            binding.tvSubject.setText(session.getSubject() != null && !session.getSubject().trim().isEmpty()
                    ? session.getSubject() : binding.getRoot().getContext().getString(R.string.general_subject));
            binding.tvEarnings.setText(session.getFormattedAmount());
            binding.tvDate.setText(session.getFormattedShortDate());
            binding.tvTime.setText(session.getFormattedTime());
            binding.tvDuration.setText(binding.getRoot().getContext()
                    .getString(R.string.duration_minutes_format, session.getDurationMinutes()));
            binding.tvRequestTime.setText(getTimeAgo(session.getCreatedAt()));

            String notes = session.getNotes();
            if (notes != null && !notes.trim().isEmpty()) {
                binding.llNotes.setVisibility(View.VISIBLE);
                binding.tvNotes.setText(notes.trim());
            } else {
                binding.llNotes.setVisibility(View.GONE);
            }

            binding.cardRoot.setOnClickListener(v -> listener.onViewDetail(session));
            binding.btnViewStudent.setOnClickListener(v -> listener.onViewStudent(session));
            binding.btnAccept.setOnClickListener(v -> listener.onAccept(session));
            binding.btnDecline.setOnClickListener(v -> listener.onDecline(session));
        }

        /**
         * Returns time ago.
         * @param timestamp the timestamp value
         * @return the resulting value
         */
        private String getTimeAgo(Timestamp timestamp) {
            if (timestamp == null) {
                return binding.getRoot().getContext().getString(R.string.just_now);
            }
            long diffMs = System.currentTimeMillis() - timestamp.toDate().getTime();
            long diffMin = diffMs / 60000L;
            if (diffMin < 1L) {
                return binding.getRoot().getContext().getString(R.string.just_now);
            }
            if (diffMin < 60L) {
                return String.format(Locale.getDefault(),
                        binding.getRoot().getContext().getString(R.string.minutes_ago_short), diffMin);
            }
            long diffHr = diffMin / 60L;
            if (diffHr < 24L) {
                return String.format(Locale.getDefault(),
                        binding.getRoot().getContext().getString(R.string.hours_ago), (int) diffHr);
            }
            long diffDays = diffHr / 24L;
            return String.format(Locale.getDefault(),
                    binding.getRoot().getContext().getString(R.string.days_ago_short), diffDays);
        }
    }
}
