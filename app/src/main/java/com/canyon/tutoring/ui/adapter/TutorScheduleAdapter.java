/*
 * TutorScheduleAdapter.java
 *
 * Purpose: Displays tutor schedule sessions with contextual actions
 * Layer:   Adapter
 * Pattern: ListAdapter + DiffUtil
 *
 * User Stories: US-19, US-20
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
import com.canyon.tutoring.databinding.ItemSessionCardBinding;
import com.canyon.tutoring.model.Session;
import com.canyon.tutoring.util.CurrencyUtils;
import com.canyon.tutoring.util.StatusChipHelper;

import java.util.Date;
import java.util.Locale;
import java.util.Objects;

/**
 * Adapter for tutor schedule cards.
 */
public class TutorScheduleAdapter extends ListAdapter<Session, TutorScheduleAdapter.ViewHolder> {

    /**
     * Listener for schedule card actions.
     */
    public interface ScheduleActionListener {
        /**
         * Opens chat with student.
         *
         * @param session selected session
         */
        void onMessage(Session session);

        /**
         * Marks selected session complete.
         *
         * @param session selected session
         */
        void onMarkComplete(Session session);

        /**
         * Cancels selected session.
         *
         * @param session selected session
         */
        void onCancelSession(Session session);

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
                    return Objects.equals(oldItem.getStatus(), newItem.getStatus())
                            && Objects.equals(oldItem.getStudentDisplayName(), newItem.getStudentDisplayName())
                            && Objects.equals(oldItem.getSubject(), newItem.getSubject())
                            && Objects.equals(oldItem.getScheduledAt(), newItem.getScheduledAt())
                            && oldItem.getDurationMinutes() == newItem.getDurationMinutes()
                            && Double.compare(oldItem.getTotalAmount(), newItem.getTotalAmount()) == 0
                            && oldItem.isPaid() == newItem.isPaid()
                            && Objects.equals(oldItem.getStudentRating(), newItem.getStudentRating())
                            && oldItem.hasStudentReview() == newItem.hasStudentReview();
                }
            };

    /**
     * Holds the listener value.
     */
    private final ScheduleActionListener listener;

    /**
     * Creates adapter instance.
     *
     * @param listener action listener
     */
    public TutorScheduleAdapter(@NonNull ScheduleActionListener listener) {
        super(DIFF);
        this.listener = listener;
    }

    /**
     * Creates a ViewHolder for tutor schedule session cards.
     *
     * @param parent parent container for schedule rows
     * @param viewType adapter view type for the row
     * @return a new {@link ViewHolder}
     */
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemSessionCardBinding binding = ItemSessionCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    /**
     * Binds the schedule session at the requested adapter position.
     *
     * @param holder row holder to update
     * @param position adapter position to bind
     */
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    /**
     * View holder for schedule cards.
     */
    class ViewHolder extends RecyclerView.ViewHolder {
        /** Binding instance for schedule session item views. */
        /**
         * Holds the binding value.
         */
        private final ItemSessionCardBinding binding;

        ViewHolder(@NonNull ItemSessionCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull Session session) {
            binding.tvSessionName.setText(session.getStudentDisplayName());
            binding.tvSubject.setText(session.getSubject() != null ? session.getSubject() : "");
            binding.tvDateTime.setText(session.getFormattedShortDate() + " • " +
                    session.getFormattedTime() + " - " + session.getFormattedEndTime());
            binding.tvDuration.setText(binding.getRoot().getContext()
                    .getString(R.string.duration_minutes_format, session.getDurationMinutes()));
            binding.tvAmount.setText(CurrencyUtils.formatCurrency(session.getTotalAmount()));
            boolean hasReview = session.hasStudentReview() || session.getStudentRating() != null;
            boolean showBanner = session.isPaid() || (session.isCompleted() && hasReview);
            binding.layoutPaymentBanner.setVisibility(showBanner ? View.VISIBLE : View.GONE);
            if (session.isCompleted() && hasReview) {
                if (session.getStudentRating() != null) {
                    binding.tvPaymentBanner.setText(binding.getRoot().getContext().getString(
                            R.string.student_review_rating_format,
                            session.getStudentRating()));
                } else {
                    binding.tvPaymentBanner.setText(R.string.student_review_received);
                }
            } else if (session.isPaid()) {
                binding.tvPaymentBanner.setText(R.string.payment_received);
            }

            bindStatusChip(session);
            bindButtons(session);

            binding.getRoot().setOnClickListener(v -> listener.onViewDetail(session));
        }

        /**
         * Performs bind status chip.
         * @param session the session value
         */
        private void bindStatusChip(@NonNull Session session) {
            String status = session.getStatus() != null
                    ? session.getStatus().toLowerCase(Locale.US)
                    : "";
            if ("active".equals(status)) {
                status = "confirmed";
            }
            StatusChipHelper.applyStatus(binding.tvStatusChip, null, binding.tvStatusChip, status);
        }

        /**
         * Performs bind buttons.
         * @param session the session value
         */
        private void bindButtons(@NonNull Session session) {
            boolean isFuture = session.getScheduledAt() != null
                    && session.getScheduledAt().toDate().after(new Date());

            if (session.isCompleted() || session.isCancelled()) {
                binding.btnPrimaryAction.setText(R.string.view_details);
                binding.btnSecondaryAction.setVisibility(View.GONE);
                binding.btnPrimaryAction.setOnClickListener(v -> listener.onViewDetail(session));
                return;
            }

            if (isFuture) {
                binding.btnPrimaryAction.setText(R.string.messages);
                binding.btnPrimaryAction.setOnClickListener(v -> listener.onMessage(session));
                binding.btnSecondaryAction.setVisibility(View.VISIBLE);
                binding.btnSecondaryAction.setText(R.string.cancel_session);
                binding.btnSecondaryAction.setOnClickListener(v -> listener.onCancelSession(session));
            } else {
                binding.btnPrimaryAction.setText(R.string.mark_complete);
                binding.btnPrimaryAction.setOnClickListener(v -> listener.onMarkComplete(session));
                binding.btnSecondaryAction.setVisibility(View.GONE);
            }
        }
    }
}
